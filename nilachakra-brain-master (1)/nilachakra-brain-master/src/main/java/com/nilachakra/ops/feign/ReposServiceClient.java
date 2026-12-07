package com.nilachakra.ops.feign;

import com.nilachakra.ops.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(
        name = "reposServiceClient",
        url = "${repos.service.base-url}"
)
public interface ReposServiceClient {
    //Model Details
    @GetMapping("/models")
    ResponseEntity<List<ModelInfoDTO>> getAllModels(@RequestParam(name = "active", required = false, defaultValue = "true") Boolean active);

    @GetMapping("/models/{modelId}")
    ResponseEntity<ModelInfoDTO> getModelById(@PathVariable Integer modelId);

    //conversation
    @GetMapping("/conversations")
    ResponseEntity<List<ConversationHistoryDTO>> getConversationByUserName(@RequestParam(name = "userName") String userName);

    @PutMapping(value = "/conversations/rename", params = {"conversationId", "newTitle"})
    ResponseEntity<Boolean> renameTitle(@RequestParam Long conversationId, @RequestParam String newTitle);

    //Chat message
    @PostMapping("/chats")
    ResponseEntity<ChatMessageResponseDTO> addMessage(@RequestBody ChatMessageRequestDTO chatMessageRequestDTO);

    @GetMapping("/chats/{conversationId}")
    ResponseEntity<List<ChatHistoryDTO>> getChatMessageByConversationId(@PathVariable Long conversationId);

    @PostMapping("/chats/messages")
    ResponseEntity<List<QuestionAnswerResponseDTO>> getConversationHistory(@RequestBody QuestionAnswerRequestDTO questionAnswerRequestDTO);

    @DeleteMapping("/chats/delete/{conversationId}")
    ResponseEntity<Boolean> deleteChatByConversationId(@PathVariable Long conversationId);


    //user details apis
    @PostMapping("/users/register")
    ResponseEntity<NewUserResponseDTO> registerUser(@RequestBody NewUserRequestDTO newUserRequestDTO);

    @GetMapping("/users/check-username")
    ResponseEntity<Map<String, Boolean>> checkUsername(@RequestParam String userName);

    @GetMapping("/users/check-email")
    ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String mailId);

    @GetMapping("/users/check-phone")
    ResponseEntity<Map<String, Boolean>> checkPhone(@RequestParam Long phoneNo);
}
