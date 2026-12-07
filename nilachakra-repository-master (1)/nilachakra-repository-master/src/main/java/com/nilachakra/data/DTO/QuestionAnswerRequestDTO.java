package com.nilachakra.data.DTO;

import lombok.Data;

@Data
public class QuestionAnswerRequestDTO {
    String modelName;
    Long conversationId;
    String userName;
}
