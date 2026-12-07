package com.nilachakra.ops.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuestionAnswerRequestDTO {
    String modelName;
    Long conversationId;
    String userName;
}
