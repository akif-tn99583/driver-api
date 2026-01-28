package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {

    /**
     * Retrieves all active questionnaire entities from the database,
     * ordered first by question type and then by their display order index.
     * <p>
     * This method is typically used to fetch questionnaire items that are marked as active
     * (i.e., where {@code isActive = true}) and should be displayed to users during
     * verification or onboarding flows.
     * </p>
     * @return a list of all active {@link Questionnaire} entities,
     *         sorted by question type and order index
     */
    List<Questionnaire> findAllByIsActiveTrueOrderByQuestionTypeAscOrderIndexAsc();

    /**
     * Find a questionnaire by its unique question key.
     *
     * @param questionKey the unique key for the questionnaire item
     * @return Optional containing the Questionnaire if found, empty otherwise
     */
    Optional<Questionnaire> findByQuestionKey(String questionKey);
}