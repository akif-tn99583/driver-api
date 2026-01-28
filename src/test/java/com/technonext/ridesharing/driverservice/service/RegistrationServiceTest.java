//package com.technonext.ridesharing.driverservice.service;
//
//import com.technonext.ridesharing.driverservice.constant.statusdictionary.RegistrationStatusDictionary;
//import com.technonext.ridesharing.driverservice.exception.RegistrationException;
//import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationRequest;
//import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationStepRequest;
//import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
//import com.technonext.ridesharing.driverservice.model.entity.DriverRegistration;
//import com.technonext.ridesharing.driverservice.model.mapper.DriverRegistrationMapper;
//import com.technonext.ridesharing.driverservice.repository.DriverRegistrationRepository;
//import com.technonext.ridesharing.driverservice.service.impl.RegistrationServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
//
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RegistrationServiceTest {
//
//    @Mock
//    private DriverRegistrationRepository driverRegistrationRepository;
//
//    @Mock
//    private IdGeneratorService idGeneratorService;
//
//    @Mock
//    private DriverRegistrationMapper driverRegistrationMapper;
//
//    @Mock
//    private SecurityContext securityContext;
//
//    @Mock
//    private Authentication authentication;
//
//    @InjectMocks
//    private RegistrationServiceImpl registrationService;
//
//    private final String TEST_DRIVER_ID = "driver-123";
//    private final String TEST_REGISTRATION_ID = "reg-123";
//    private final String TEST_STEP_ID = "step-123";
//
//    @BeforeEach
//    void setUp() {
//        // Setup security context mock to return test driver ID
//        when(securityContext.getAuthentication()).thenReturn(authentication);
//        when(authentication.getName()).thenReturn(TEST_DRIVER_ID);
//        SecurityContextHolder.setContext(securityContext);
//
//        // We will set up ID generator specifically in each test where needed
//    }
//
//    @Test
//    @DisplayName("Should successfully start registration with valid steps")
//    void startRegistration_withValidSteps_shouldSucceed() throws RegistrationException {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>(Comparator.comparing(RegistrationStepRequest::getStepOrder));
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//        steps.add(new RegistrationStepRequest(2, "Vehicle Info"));
//        steps.add(new RegistrationStepRequest(3, "Document Upload"));
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        // Setup mocks specifically for this test
//        when(idGeneratorService.generateDriverRegistrationId()).thenReturn(TEST_REGISTRATION_ID);
//        when(idGeneratorService.generateDriverRegistrationStepId()).thenReturn(TEST_STEP_ID);
//        when(driverRegistrationRepository.findByDriverId(TEST_DRIVER_ID)).thenReturn(Optional.empty());
//
//        DriverRegistration savedRegistration = DriverRegistration.builder()
//            .driverId(TEST_DRIVER_ID)
//            .currentStep(1)
//            .build();
//
//        when(driverRegistrationRepository.save(any(DriverRegistration.class))).thenReturn(savedRegistration);
//
//        DriverRegistrationDTO expectedResponse = new DriverRegistrationDTO();
//        expectedResponse.setRegistrationId(TEST_REGISTRATION_ID);
//        when(driverRegistrationMapper.toDriverRegistrationDTO(any(DriverRegistration.class))).thenReturn(expectedResponse);
//
//        // Act
//        DriverRegistrationDTO result = registrationService.startRegistration(registrationRequest);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(TEST_REGISTRATION_ID, result.getRegistrationId());
//        verify(driverRegistrationRepository).findByDriverId(TEST_DRIVER_ID);
//        verify(driverRegistrationRepository).save(any(DriverRegistration.class));
//        verify(driverRegistrationMapper).toDriverRegistrationDTO(any(DriverRegistration.class));
//    }
//
//    @Test
//    @DisplayName("Should throw exception when registration already exists")
//    void startRegistration_whenRegistrationExists_shouldThrowException() {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>(Comparator.comparing(RegistrationStepRequest::getStepOrder));
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        DriverRegistration existingRegistration = DriverRegistration.builder()
//            .driverId(TEST_DRIVER_ID)
//            .build();
//
//        when(driverRegistrationRepository.findByDriverId(TEST_DRIVER_ID)).thenReturn(Optional.of(existingRegistration));
//
//        // Act & Assert
//        RegistrationException exception = assertThrows(RegistrationException.class,
//            () -> registrationService.startRegistration(registrationRequest));
//
//        assertEquals(RegistrationStatusDictionary.REGISTRATION_EXISTS.getStatusCode(), exception.getErrorCode());
//        verify(driverRegistrationRepository).findByDriverId(TEST_DRIVER_ID);
//        verify(driverRegistrationRepository, never()).save(any(DriverRegistration.class));
//
//        // Verify unused mocks are not called
//        verifyNoInteractions(idGeneratorService);
//        verifyNoInteractions(driverRegistrationMapper);
//    }
//
//    @Test
//    @DisplayName("Should throw exception when steps are empty")
//    void startRegistration_withEmptySteps_shouldThrowException() {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>();
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//        when(driverRegistrationRepository.findByDriverId(TEST_DRIVER_ID)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        RegistrationException exception = assertThrows(RegistrationException.class,
//            () -> registrationService.startRegistration(registrationRequest));
//
//        assertEquals(RegistrationStatusDictionary.EMPTY_STEPS.getStatusCode(), exception.getErrorCode());
//
//        // Verify unused mocks are not called
//        verify(driverRegistrationRepository).findByDriverId(TEST_DRIVER_ID);
//        verifyNoInteractions(idGeneratorService);
//        verifyNoInteractions(driverRegistrationMapper);
//    }
//
//    @Test
//    @DisplayName("Should throw exception when first step doesn't have order 1")
//    void startRegistration_withInvalidFirstStep_shouldThrowException() {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>(Comparator.comparing(RegistrationStepRequest::getStepOrder));
//        steps.add(new RegistrationStepRequest(2, "Personal Info"));  // First step has order 2 instead of 1
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        when(driverRegistrationRepository.findByDriverId(TEST_DRIVER_ID)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        RegistrationException exception = assertThrows(RegistrationException.class,
//            () -> registrationService.startRegistration(registrationRequest));
//
//        assertEquals(RegistrationStatusDictionary.INVALID_START_ORDER.getStatusCode(), exception.getErrorCode());
//
//        // Verify unused mocks are not called
//        verify(driverRegistrationRepository).findByDriverId(TEST_DRIVER_ID);
//        verifyNoInteractions(idGeneratorService);
//        verifyNoInteractions(driverRegistrationMapper);
//    }
//
//    @Test
//    @DisplayName("Should throw exception when steps have gaps")
//    void startRegistration_withStepGaps_shouldThrowException() {
//        // Arrange
//        SortedSet<RegistrationStepRequest> steps = new TreeSet<>(Comparator.comparing(RegistrationStepRequest::getStepOrder));
//        steps.add(new RegistrationStepRequest(1, "Personal Info"));
//        steps.add(new RegistrationStepRequest(3, "Document Upload"));  // Missing step 2
//        RegistrationRequest registrationRequest = new RegistrationRequest();
//        registrationRequest.setSteps(steps);
//
//        when(driverRegistrationRepository.findByDriverId(TEST_DRIVER_ID)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        RegistrationException exception = assertThrows(RegistrationException.class,
//            () -> registrationService.startRegistration(registrationRequest));
//
//        assertEquals(RegistrationStatusDictionary.STEP_GAP.getStatusCode(), exception.getErrorCode());
//
//        // Verify unused mocks are not called
//        verify(driverRegistrationRepository).findByDriverId(TEST_DRIVER_ID);
//        verifyNoInteractions(idGeneratorService);
//        verifyNoInteractions(driverRegistrationMapper);
//    }
//}