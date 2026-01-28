package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.model.dto.response.QuestionnaireResponse;

import java.util.List;

public interface QuestionnaireService {
    List<QuestionnaireResponse> getAllQuestionnaireGrouped();
}
