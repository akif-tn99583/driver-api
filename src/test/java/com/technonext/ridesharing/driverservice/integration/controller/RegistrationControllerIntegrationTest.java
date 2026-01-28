//package com.technonext.ridesharing.driverservice.integration.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.technonext.ridesharing.driverservice.controller.RegistrationController;
//import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationStepRequest;
//import com.technonext.ridesharing.driverservice.repository.DriverRegistrationRepository;
//import com.technonext.ridesharing.driverservice.service.RegistrationService;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.hamcrest.Matchers.is;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.mock;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(RegistrationController.class)
//@ActiveProfiles("test")
//class RegistrationControllerIntegrationTest {
//
//    @Configuration
//    static class TestConfig {
//        @Bean
//        @Primary
//        public RegistrationService registrationService() {
//            return mock(RegistrationService.class);
//        }
//
//        @Bean
//        @Primary
//        public DriverRegistrationRepository driverRegistrationRepository() {
//            return mock(DriverRegistrationRepository.class);
//        }
//    }
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private RegistrationService registrationService;
//
////    @Test
////    // IMPORTANT: Remove the ROLE_ prefix - Spring Security will add it automatically
////    @WithMockUser(authorities = AuthorityConstants.ROLE_DRIVER)
////    @DisplayName("POST /api/v1/registration/start - Success")
////    void startRegistration_withValidInput_shouldReturnSuccess() throws Exception {
////        // Arrange
////        List<RegistrationStepRequest> steps = new ArrayList<>();
////        steps.add(new RegistrationStepRequest(1, "Personal Info"));
////        steps.add(new RegistrationStepRequest(2, "Vehicle Info"));
////
////        DriverRegistrationResponse response = new DriverRegistrationResponse();
////        response.setRegistrationId("reg-123");
////        response.setCurrentStep(1);
////
////        when(registrationService.startRegistration(any())).thenReturn(response);
////
////        // Act & Assert
////        mockMvc.perform(post("/api/v1/registration/start")
////                .contentType(MediaType.APPLICATION_JSON)
////                .content(objectMapper.writeValueAsString(steps)))
////            .andDo(print())
////            .andExpect(status().isOk())
////            .andExpect(jsonPath("$.status", is("SUCCESS")))
////            .andExpect(jsonPath("$.message", is("Registration started successfully")))
////            .andExpect(jsonPath("$.data.registrationId", is("reg-123")))
////            .andExpect(jsonPath("$.data.currentStep", is(1)));
////    }
//
//    @Test
//    @DisplayName("POST /api/v1/registration/start - Unauthorized access")
//    void startRegistration_withoutAuthentication_shouldReturnUnauthorized() throws Exception {
//        // Arrange
//        List<RegistrationStepRequest> steps = new ArrayList<>();
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//
//        // Act & Assert
//        mockMvc.perform(post("/api/v1/registration/start")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(steps)))
//            // Update to expect 403 - Spring Security default is to return 403 for unauthenticated requests
//            .andExpect(status().isForbidden());
//    }
//
//    @Test
//    @WithMockUser(roles = "USER") // Using a role that doesn't have driver permissions
//    @DisplayName("POST /api/v1/registration/start - Forbidden access")
//    void startRegistration_withWrongRole_shouldReturnForbidden() throws Exception {
//        // Arrange
//        List<RegistrationStepRequest> steps = new ArrayList<>();
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//
//        // Act & Assert
//        mockMvc.perform(post("/api/v1/registration/start")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(steps)))
//            .andExpect(status().isForbidden());
//    }
//}