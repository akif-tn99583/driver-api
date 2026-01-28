package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.ridesharing.driverservice.config.properties.ApplicationProperties;
import com.technonext.ridesharing.driverservice.model.dto.response.QuestionnaireResponse;
import com.technonext.ridesharing.driverservice.model.entity.Questionnaire;
import com.technonext.ridesharing.driverservice.repository.QuestionnaireRepository;
import com.technonext.ridesharing.driverservice.service.QuestionnaireService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
@Transactional
public class QuestionnaireServiceImpl implements QuestionnaireService {

    private final ApplicationProperties applicationProperties;

    private final QuestionnaireRepository questionnaireRepository;

    /**
     * Retrieves all active questionnaire items, groups them by question type,
     * and returns them as a randomized list of {@link QuestionnaireResponse} objects.
     * <p>
     * This method checks whether the questionnaire feature is enabled through
     * {@link ApplicationProperties.Verification.Questionnaire#isEnabled()} before querying the database.
     * If enabled, it fetches all active questionnaire entries from the repository,
     * ordered by question type and display order. The resulting list is then
     * converted into response DTOs and shuffled to introduce random ordering.
     * </p>
     *
     * @return a shuffled list of active {@link QuestionnaireResponse} objects,
     *         or an empty list if the questionnaire feature is disabled
     */
    @Override
    public List<QuestionnaireResponse> getAllQuestionnaireGrouped() {

        if (applicationProperties.getVerification().getQuestionnaire().isEnabled()) {
            List<Questionnaire> questions = questionnaireRepository.findAllByIsActiveTrueOrderByQuestionTypeAscOrderIndexAsc();

            List<QuestionnaireResponse> responses = questions.stream()
                    .map(QuestionnaireResponse::fromEntity)
                    .collect(Collectors.toList());

            // Shuffle list randomly
            Collections.shuffle(responses);

            return responses;
        }
        return new ArrayList<>();
    }
}