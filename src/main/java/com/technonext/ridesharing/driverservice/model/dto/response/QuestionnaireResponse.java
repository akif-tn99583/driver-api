package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.entity.Questionnaire;
import lombok.*;
import java.util.List;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionnaireResponse {

    private Long questionnaireId;
    private String questionType;
    private String questionKey;
    private String questionText;
    private boolean required;
    private List<String> options;

    public static QuestionnaireResponse fromEntity(Questionnaire entity) {
        ObjectMapper mapper = new ObjectMapper();
        List<String> optionList = List.of();

        try {
            if (entity.getOptions() != null) {
                optionList = mapper.readValue(entity.getOptions(), new TypeReference<>() {});
            }
        } catch (Exception ignored) {}

        return QuestionnaireResponse.builder()
                .questionnaireId(entity.getId())
                .questionType(entity.getQuestionType())
                .questionKey(entity.getQuestionKey())
                .questionText(entity.getQuestionText())
                .required(Boolean.TRUE.equals(entity.getRequired()))
                .options(optionList)
                .build();
    }
}