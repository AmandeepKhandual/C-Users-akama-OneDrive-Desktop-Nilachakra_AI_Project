package com.nilachakra.ops.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuestionAnswerResponseDTO {
    private String role;
    private String content;
}