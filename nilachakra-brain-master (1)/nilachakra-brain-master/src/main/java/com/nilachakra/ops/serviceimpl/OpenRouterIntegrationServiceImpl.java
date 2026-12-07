package com.nilachakra.ops.serviceimpl;

import com.nilachakra.ops.dto.*;
import com.nilachakra.ops.feign.ReposServiceClient;
import com.nilachakra.ops.service.ChatMessageService;
import com.nilachakra.ops.service.OpenRouterIntegrationService;
import com.nilachakra.ops.service.OpenRouterService;
import com.nilachakra.ops.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class OpenRouterIntegrationServiceImpl implements OpenRouterIntegrationService {

    private final OpenRouterService openRouterService;
    private final ChatMessageService chatMessageService;
    private final ReposServiceClient reposServiceClient;

    @Override
    public Mono<OpenRouterIntegrationResponseDTO> processQuery(OpenRouterIntegrationRequestDTO requestDTO) {
        long startTime = System.currentTimeMillis();
        requestDTO.setIsStreaming(false);

        log.info("Processing non-streaming query for user='{}', model='{}'",
                requestDTO.getUserName(), requestDTO.getModelName());

        return callOpenRouter(requestDTO)
                .flatMap(responseDTO -> persistChatMessage(requestDTO, responseDTO))
                .doOnSuccess(responseDTO -> log.info(
                        "Query processed successfully for user='{}' | time={}ms | tokens: in={}, out={}, total={}",
                        requestDTO.getUserName(),
                        System.currentTimeMillis() - startTime,
                        responseDTO.getInputToken(),
                        responseDTO.getOutPutToken(),
                        responseDTO.getTotalToken()))
                .doOnError(e -> log.error("Failed to process query='{}'", requestDTO.getQuery(), e))
                .onErrorResume(e -> handleError(requestDTO, e));
    }

    private Mono<OpenRouterIntegrationResponseDTO> callOpenRouter(OpenRouterIntegrationRequestDTO requestDTO) {
        Map<String, Object> payload = buildQueryPayload(requestDTO);
        log.debug("📤 Sending OpenRouter request for model='{}', query='{}'",
                requestDTO.getModelName(), requestDTO.getQuery());

        return openRouterService.getModelResponse(payload, OpenRouterIntegrationMapper.class)
                .map(responseMapper -> mapToResponseDTO(requestDTO, responseMapper))
                .doOnSuccess(r -> log.debug("Received OpenRouter response for query='{}'", requestDTO.getQuery()));
    }

    private OpenRouterIntegrationResponseDTO mapToResponseDTO(OpenRouterIntegrationRequestDTO requestDTO,
                                                              OpenRouterIntegrationMapper responseMapper) {
        var choices = responseMapper.getChoices();
        String answer = (choices != null && !choices.isEmpty())
                ? choices.get(0).getMessage().getContent()
                : Constants.AI_FAILED_TO_GIVE_RESPONSE;

        Map<String, Object> titleAndFollowUpsMap = extractTitleAndFollowUps(answer);
        List<String> followUps = Collections.singletonList(titleAndFollowUpsMap.get("followUps").toString());
        String title = titleAndFollowUpsMap.get("title").toString();

        var usage = responseMapper.getUsage();

        return OpenRouterIntegrationResponseDTO.builder()
                .query(requestDTO.getQuery())
                .modelName(responseMapper.getModel())
                .answer(cleanAiResponse(answer))
                .inputToken(usage != null ? usage.getPromptTokens() : null)
                .outPutToken(usage != null ? usage.getCompletionTokens() : null)
                .totalToken(usage != null ? usage.getTotalTokens() : null)
                .title(title)
                .followUps(followUps)
                .build();
    }

    private Mono<OpenRouterIntegrationResponseDTO> persistChatMessage(OpenRouterIntegrationRequestDTO requestDTO,
                                                                      OpenRouterIntegrationResponseDTO responseDTO) {
        ChatMessageRequestDTO chatMessage = toChatMessage(requestDTO, responseDTO);

        log.debug("Persisting chat message for user='{}', conversationId='{}', title='{}'",
                requestDTO.getUserName(),
                chatMessage.getConversationId(),
                chatMessage.getTitle());

        return chatMessageService.addMessage(chatMessage)
                .map(chatResponse -> OpenRouterIntegrationResponseDTO.builder()
                        .query(responseDTO.getQuery())
                        .answer(cleanAiResponse(responseDTO.getAnswer()))
                        .modelName(responseDTO.getModelName())
                        .inputToken(responseDTO.getInputToken())
                        .outPutToken(responseDTO.getOutPutToken())
                        .totalToken(responseDTO.getTotalToken())
                        .title(responseDTO.getTitle())
                        .conversationId(chatResponse.getConversationId())
                        .followUps(responseDTO.getFollowUps())
                        .build())
                .doOnSuccess(r -> log.info("Chat message stored successfully for conversationId='{}'",
                        r.getConversationId()))
                .doOnError(e -> log.error(" Failed to store chat message for conversationId='{}'",
                        chatMessage.getConversationId(), e));
    }

    private ChatMessageRequestDTO toChatMessage(OpenRouterIntegrationRequestDTO requestDTO,
                                                OpenRouterIntegrationResponseDTO responseDTO) {
        return ChatMessageRequestDTO.builder()
                .query(responseDTO.getQuery())
                .answer(cleanAiResponse(responseDTO.getAnswer()))
                .conversationId(requestDTO.getConversationId())
                .modelFamily(responseDTO.getModelName())
                .modelId(requestDTO.getModelId())
                .inputToken(responseDTO.getInputToken())
                .outPutToken(responseDTO.getOutPutToken())
                .totalToken(responseDTO.getTotalToken())
                .userName(requestDTO.getUserName())
                .title(responseDTO.getTitle())
                .build();
    }

    private Mono<OpenRouterIntegrationResponseDTO> handleError(OpenRouterIntegrationRequestDTO requestDTO, Throwable e) {
        log.error("Error while processing AI query='{}' for user='{}': {}",
                requestDTO.getQuery(), requestDTO.getUserName(), e.getMessage());
        return Mono.just(OpenRouterIntegrationResponseDTO.builder()
                .query(requestDTO.getQuery())
                .answer(Constants.AI_FAILED_TO_GIVE_RESPONSE)
                .error(e.getMessage())
                .build());
    }

    @Override
    public Map<String, Object> buildQueryPayload(OpenRouterIntegrationRequestDTO requestDTO) {
        List<Map<String, Object>> messages = new ArrayList<>();
        boolean isNewConversation = (requestDTO.getConversationId() == null);

        messages.add(Map.of(
                "role", "system",
                "content", buildSystemPrompt(isNewConversation)
        ));

        if (!isNewConversation) {
            QuestionAnswerRequestDTO questionAnswerRequest = QuestionAnswerRequestDTO.builder()
                    .modelName(requestDTO.getModelName())
                    .conversationId(requestDTO.getConversationId())
                    .userName(requestDTO.getUserName())
                    .build();

            List<QuestionAnswerResponseDTO> conversationHistory =
                    reposServiceClient.getConversationHistory(questionAnswerRequest).getBody();

            if (conversationHistory != null && !conversationHistory.isEmpty()) {
                conversationHistory.stream()
                        .filter(qa -> qa.getRole() != null && qa.getContent() != null)
                        .forEach(qa -> messages.add(Map.of(
                                "role", qa.getRole(),
                                "content", qa.getContent()
                        )));
            }
        }

        messages.add(Map.of("role", "user", "content", requestDTO.getQuery()));

        return Map.of(
                "model", requestDTO.getModelName(),
                "messages", messages,
                "stream", requestDTO.getIsStreaming()
        );
    }

    private String buildSystemPrompt(boolean includeTitle) {
        StringBuilder prompt = new StringBuilder("""
                You are a helpful and professional AI assistant.
                Always provide clear, concise, and accurate answers.
                
                After your main answer, ALWAYS include:
                """);

        if (includeTitle) {
            prompt.append("<TITLE: short and descriptive title (max 8–10 words)>\n");
        }

        prompt.append("<NEXT: 2–3 short follow-up suggestions separated by |>\n\n")
                .append("Example format:\nMain answer text...");

        if (includeTitle) {
            prompt.append("\n<TITLE: Key Idea Title>");
        }

        prompt.append("\n<NEXT: Option 1 | Option 2 | Option 3>\n\n")
                .append("Keep your tone natural, confident, and structured. Do not explain or repeat the format.");

        return prompt.toString();
    }

    @Override
    public Flux<OpenRouterIntegrationResponseDTO> processStreamingQuery(OpenRouterIntegrationRequestDTO requestDTO) {
        requestDTO.setIsStreaming(true);
        Map<String, Object> streamPayload = buildQueryPayload(requestDTO);
        String streamId = UUID.randomUUID().toString();

        StringBuilder fullAnswer = new StringBuilder();
        final long[] inputToken = {0};
        final long[] outputToken = {0};
        final long[] totalToken = {0};

        log.info("Starting streaming session: streamId='{}', model='{}'",
                streamId, requestDTO.getModelName());

        Flux<OpenRouterIntegrationResponseDTO> liveStream = openRouterService.streamQuery(streamPayload, streamId)
                .map(chunk -> {
                    if (chunk.getAnswer() != null && !chunk.getAnswer().equalsIgnoreCase("[DONE]")) {
                        fullAnswer.append(chunk.getAnswer());
                    }
                    if (chunk.getInputToken() != null && chunk.getInputToken() > 0) {
                        inputToken[0] = chunk.getInputToken();
                    }
                    if (chunk.getOutPutToken() != null && chunk.getOutPutToken() > 0) {
                        outputToken[0] = chunk.getOutPutToken();
                    }
                    if (chunk.getTotalToken() != null && chunk.getTotalToken() > 0) {
                        totalToken[0] = chunk.getTotalToken();
                    }
                    return OpenRouterIntegrationResponseDTO.builder()
                            .answer(chunk.getAnswer())
                            .modelName(requestDTO.getModelName())
                            .conversationId(requestDTO.getConversationId())
                            .title(chunk.getTitle())
                            .followUps(chunk.getFollowUps())
                            .error(chunk.getError())
                            .streamId(chunk.getStreamId())
                            .build();
                })
                .doOnNext(dto -> log.trace("[{}] Stream chunk emitted: {}", streamId, dto.getAnswer()))
                .doOnError(e -> log.error("[{}] Stream error: {}", streamId, e.getMessage()))
                .doOnComplete(() -> log.info("[{}] Stream completed successfully", streamId));

        Mono<OpenRouterIntegrationResponseDTO> finalRecord = Mono.defer(() -> {
            log.info("[{}] Persisting final chat record after streaming", streamId);
            Map<String, Object> titleAndFollowUpsMap = extractTitleAndFollowUps(fullAnswer.toString().trim());
            List<String> followUps = Collections.singletonList(titleAndFollowUpsMap.get("followUps").toString());

            OpenRouterIntegrationResponseDTO finalResponse = OpenRouterIntegrationResponseDTO.builder()
                    .query(requestDTO.getQuery())
                    .answer(cleanAiResponse(fullAnswer.toString().trim()))
                    .modelName(requestDTO.getModelName())
                    .inputToken(inputToken[0])
                    .outPutToken(outputToken[0])
                    .totalToken(totalToken[0])
                    .title(titleAndFollowUpsMap.get("title").toString())
                    .streamId(streamId)
                    .followUps(followUps)
                    .build();

            return persistChatMessage(requestDTO, finalResponse)
                    .doOnSuccess(saved -> log.info("[{}] Chat saved successfully: conversationId='{}', title='{}'",
                            streamId, saved.getConversationId(), saved.getTitle()))
                    .doOnError(e -> log.error("[{}] Failed to persist chat: {}", streamId, e.getMessage()));
        });

        return liveStream.concatWith(finalRecord.flux())
                .doFinally(signal -> log.debug("[{}] Stream closed with signal={}", streamId, signal));
    }

    @Override
    public void stopStreaming(String streamId) {
        openRouterService.stopStream(streamId);
    }

    public static Map<String, Object> extractTitleAndFollowUps(String content) {
        Map<String, Object> result = new HashMap<>();
        String title = "";
        List<String> followUps = new ArrayList<>();

        Matcher titleMatcher = Pattern.compile("<TITLE:\\s*(.*?)>").matcher(content);
        if (titleMatcher.find()) title = titleMatcher.group(1).trim();

        Matcher nextMatcher = Pattern.compile("<NEXT:\\s*(.*?)>").matcher(content);
        if (nextMatcher.find()) {
            String[] items = nextMatcher.group(1).split("\\|");
            for (String item : items) followUps.add(item.trim());
        }

        result.put("title", title);
        result.put("followUps", followUps);
        return result;
    }

    public static String cleanAiResponse(String response) {
        if (response == null || response.isBlank()) return "";

        String cleaned = Pattern.compile("<TITLE:.*?>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(response)
                .replaceAll("");

        cleaned = Pattern.compile("<NEXT:.*?>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL)
                .matcher(cleaned)
                .replaceAll("");

        return cleaned.replaceAll("(?m)^[ \t]*\r?\n", "").trim();
    }
}
