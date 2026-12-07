package com.nilachakra.data.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuestionAnswerResponseDTO {
    private String role;
    private String content;
}