//package com.technonext.ridesharing.driverservice.controller;
//
//import com.technonext.ridesharing.driverservice.exception.BadRequestAlertException;
//import com.technonext.ridesharing.driverservice.exception.RegistrationException;
//import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationRequest;
//import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationStepRequest;
//import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
//import com.technonext.ridesharing.driverservice.service.RegistrationService;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.ResponseEntity;
//
//import java.util.SortedSet;
//import java.util.TreeSet;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RegistrationControllerTest {
//
//    @Mock
//    private RegistrationService registrationService;
//
//    @InjectMocks
//    private RegistrationController registrationController;
//
//    @Test
//    @DisplayName("Should successfully start registration and return 200 OK")
//    void startRegistration_withValidInput_shouldReturnOk() throws RegistrationException {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>();
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        DriverRegistrationDTO mockResponse = new DriverRegistrationDTO();
//        mockResponse.setRegistrationId("reg-123");
//
//        when(registrationService.startRegistration(any())).thenReturn(mockResponse);
//
//        // Act
//        ResponseEntity<?> response = registrationController.startRegistration(registrationRequest);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(200, response.getStatusCode().value());
//        verify(registrationService).startRegistration(registrationRequest);
//    }
//
//    @Test
//    @DisplayName("Should throw BadRequestAlertException when registration service throws RegistrationException")
//    void startRegistration_whenServiceThrowsException_shouldThrowBadRequestAlertException() throws RegistrationException {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>();
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        when(registrationService.startRegistration(any()))
//            .thenThrow(new RegistrationException("Registration already exists", "REG_EXISTS"));
//
//        // Act & Assert
//        BadRequestAlertException exception = assertThrows(BadRequestAlertException.class,
//            () -> registrationController.startRegistration(registrationRequest));
//
//        assertEquals("REG_EXISTS", exception.getErrorKey());
//        assertEquals("REGISTRATION", exception.getEntityName());
//    }
//}