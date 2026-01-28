package com.technonext.ridesharing.driverservice.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class FinalVerificationRequest {

    @NotBlank
    private String driverId;

    private List<QuestionnaireItem> questionnaire;

    @Data
    public static class QuestionnaireItem {

        private String question;
        private String answer;
        private String comment;
    }
}
