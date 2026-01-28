package com.technonext.ridesharing.driverservice.service.impl;

import com.technonext.filemanager.model.FileMetaData;
import com.technonext.filemanager.service.FileManagerService;
import com.technonext.ridesharing.driverservice.config.properties.DriverRegistrationProperties;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.DriverStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.driverservice.constant.statusdictionary.RegistrationStatusDictionary;
import com.technonext.ridesharing.driverservice.exception.*;
import com.technonext.ridesharing.driverservice.config.properties.StorageFileConfigProperties;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverAdditionalIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverIdentityDTO;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverLicenseDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverLicenseRequest;
import com.technonext.ridesharing.driverservice.model.dto.internal.PayoutDestinationDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverAdditionalIdentityRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.PayoutDestinationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.RegistrationStepRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.DriverRegistrationDTO;
import com.technonext.ridesharing.driverservice.model.dto.response.RegistrationStepUpdateResponse;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverRegistration;
import com.technonext.ridesharing.driverservice.model.entity.RegistrationStep;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import com.technonext.ridesharing.driverservice.model.enums.VerificationStatus;
import com.technonext.ridesharing.driverservice.model.mapper.DriverRegistrationMapper;
import com.technonext.ridesharing.driverservice.repository.DriverIdentityRepository;
import com.technonext.ridesharing.driverservice.repository.DriverRegistrationRepository;
import com.technonext.ridesharing.driverservice.repository.DriverRepository;
import com.technonext.ridesharing.driverservice.repository.RegistrationStepRepository;
import com.technonext.ridesharing.driverservice.service.*;
import com.technonext.ridesharing.driverservice.util.StorageUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Log4j2
public class RegistrationServiceImpl implements RegistrationService {
    private static final String DRIVER_PROFILE_PICTURE_PATH = "/profile-pictures";
    private static final String DRIVER_IDENTITY_PICTURE_PATH = "/identity-pictures";
    private static final String DRIVER_LICENSE_PICTURE_PATH = "/license-pictures";
    private static final String DRIVER_ADDITIONAL_IDENTITY_PICTURE_PATH = "/additional-identity-pictures";

    private final DriverRegistrationRepository driverRegistrationRepository;
    private final RegistrationStepRepository registrationStepRepository;
    private final DriverRegistrationMapper driverRegistrationMapper;
    private final DriverRegistrationProperties driverRegistrationProperties;

    private final DriverService driverService;
    private final FileManagerService fileManagerService;
    private final StorageFileConfigProperties storageConfig;

    private final DriverIdentityService driverIdentityService;
    private final DriverLicenseService driverLicenseService;

    private final PayoutDestinationService payoutDestinationService;
    private final DriverRepository driverRepository;
    private final DriverIdentityRepository driverIdentityRepository;
    //private final PayoutDestinationService payoutDestinationService;
    private final DriverEventProducer driverEventProducer;

    /**
     * @param request Steps list for driver's registration process
     * @return registration entity
     * @throws RegistrationException if problem arises
     */
    @Override
    public DriverRegistrationDTO startRegistration(@Valid RegistrationRequest request) throws RegistrationException {
        try {
            // Get driver ID from security context
            String driverId = getCurrentDriverId();
            if (driverRegistrationRepository.findByDriverId(driverId).isPresent()) {
                throw new RegistrationException(
                        RegistrationStatusDictionary.REGISTRATION_EXISTS.getMessage(),
                        RegistrationStatusDictionary.REGISTRATION_EXISTS.getStatusCode()
                );
            }
            log.debug("Starting registration for driver ID: {}", driverId);

            validateRegistrationSteps(request.getSteps());

            DriverRegistration registration = DriverRegistration.builder()
                    .driverId(driverId)
                    .currentStep(getCurrentStep(request.getSteps()))
                    .build();

            // Convert DTOs to entities using Stream API
            HashSet<RegistrationStep> stepEntities = request.getSteps().stream().map(dto -> RegistrationStep.builder()
                    .stepName(dto.getStepName())
                    .stepOrder(dto.getStepOrder())
                    .driverRegistration(registration)
                    .build()).collect(Collectors.toCollection(HashSet::new));

            // Set registration steps
            registration.setRegistrationSteps(stepEntities);

            // Persist entity
            DriverRegistration savedRegistration = driverRegistrationRepository.save(registration);
            log.info("Successfully created driver registration with ID: {}", savedRegistration.getPid());
            //Update driver
            updateDriver(driverId, request);

            return driverRegistrationMapper.toDriverRegistrationDTO(savedRegistration);

        } catch (InvalidRegistrationStepsException e) {
            log.warn("Registration step validation failed for driver: {}, code: {}", getCurrentDriverId(), e.getErrorCode());
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        }
    }

    private void updateDriver(String driverId, RegistrationRequest request) {
        // Update Driver entity with registration city and service type info
        Optional<Driver> optionalDriver = driverRepository.findByPid(driverId);
        if (optionalDriver.isPresent()) {
            Driver driver = optionalDriver.get();
            driver.setCityCode(request.getCityCode());
            driver.setCityName(request.getCityName());
            driver.setServiceTypeCode(request.getServiceTypeCode());
            driver.setServiceTypeName(request.getServiceTypeName());

            driverRepository.save(driver);
            log.info("Updated driver {} with city and service type info", driverId);
        } else {
            log.warn("Driver with ID {} not found to update city/serviceType info", driverId);
        }
    }

    /**
     * Uploads and processes a profile picture for a driver.
     * <p>
     * This method handles the full profile picture upload workflow including:
     * <ul>
     *   <li>Extracting the current driver ID from the security context</li>
     *   <li>Validating the uploaded file</li>
     *   <li>Checking if the driver exists in the system</li>
     *   <li>Managing existing profile pictures (deleting if present)</li>
     *   <li>Storing the new profile picture</li>
     *   <li>Updating the driver record with the new profile picture path</li>
     * </ul>
     *
     * @param file The profile picture file to be uploaded
     * @throws RegistrationException If:
     *                               <ul>
     *                                 <li>The file validation fails</li>
     *                                 <li>The driver with the provided ID does not exist</li>
     *                                 <li>There is an issue with the file upload process</li>
     *                               </ul>
     * @see RegistrationException
     * @see DriverDTO
     * @see FileMetaData
     */
    @Override
    public void uploadProfilePicture(MultipartFile file) throws RegistrationException, DriverException {

        String driverId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Validate file
//        validateFile(file);

        // Check if driver exists
        Optional<DriverDTO> driverOpt = driverService.findByDriverId(driverId);
        if (driverOpt.isEmpty()) {
            throw new RegistrationException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }
        DriverDTO driver = driverOpt.get();
        try {
            // Get original filename
            String originalFilename = getOriginalFilename(file);

            String profilePicturePath = StorageUtils.getStoragePath(originalFilename, DRIVER_PROFILE_PICTURE_PATH);

            // Check if driver already has a profile picture and delete it
            if (StringUtils.hasText(driver.getProfilePicturePath())) {
                fileManagerService.delete(driver.getProfilePicturePath());
            }
            FileMetaData fileData = fileManagerService.upload(file, profilePicturePath, false);

            // Increment version
            Integer newVersion = (driver.getProfilePictureVersion() == null ? 1 : driver.getProfilePictureVersion() + 1);


            // Update driver profile picture path
            driver.setProfilePicturePath(fileData.getPath());
            driver.setProfilePictureVersion(newVersion);
            driverService.update(driver);

        } catch (IOException ex) {
            throw new RegistrationException(
                    RegistrationStatusDictionary.INVALID_FILE_UPLOAD.getMessage() + " " + ex,
                    RegistrationStatusDictionary.INVALID_FILE_UPLOAD.getStatusCode());
        } catch (DriverException e) {
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        }
    }

    private static String getOriginalFilename(MultipartFile file) {
        return Optional.ofNullable(file.getOriginalFilename()).map(StringUtils::cleanPath).orElse("");
    }

    @Override
    public void storeIdentityInfo(DriverIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException, DriverException {
        log.debug("Received successfully request to store identity info");
        String driverId = getCurrentDriverId();
        // Check if driver exists
        Optional<DriverDTO> driver = driverService.findByDriverId(driverId);
        if (driver.isEmpty()) {
            throw new RegistrationException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }

        createNewDriverIdentity(driver.get(), request, identityFrontImage, identityBackImage);
    }

    @Override
    public PayoutDestinationDTO addPayoutDestination(PayoutDestinationRequest request) throws PayoutDestinationException {
        try {
            return payoutDestinationService.addPayoutDestination(request);
        } catch (ValidationException e) {
            throw new PayoutDestinationException(e.getMessage(), e.getErrorCode());
        }
    }


    @Override
    public void storeAdditionalIdentityInfo(DriverAdditionalIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException, DriverException {
        log.debug("Received successfully request to store additional identity info");
        String driverId = getCurrentDriverId();
        // Check if driver exists
        Optional<DriverDTO> driver = driverService.findByDriverId(driverId);
        if (driver.isEmpty()) {
            throw new RegistrationException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }
        createNewDriverAdditionalIdentity(driver.get(), request, identityFrontImage, identityBackImage);
    }

    private void createNewDriverAdditionalIdentity(DriverDTO driver, DriverAdditionalIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException {
        try {
            FileMetaData frontImageMetaData = uploadFile(identityFrontImage, DRIVER_ADDITIONAL_IDENTITY_PICTURE_PATH, false);
            FileMetaData backImageMetaData = null;
            if (identityBackImage != null && !identityBackImage.isEmpty()) {
                backImageMetaData = uploadFile(identityBackImage, DRIVER_ADDITIONAL_IDENTITY_PICTURE_PATH, false);
            }
            Integer nextVersion = driverIdentityService.getNextVersionForAdditionalIdentity(driver.getDriverId());

            DriverAdditionalIdentityDTO driverAdditionalIdentityDTO = DriverAdditionalIdentityDTO.builder()
                    .name(request.getName())
                    .mobileNumber(request.getPhoneNumber())
                    .identityNumber(request.getIdentityNumber())
                    .identityType(request.getIdentityType())
                    .relationType(request.getRelationType())
                    .driverId(driver.getDriverId())
                    .identityFrontPath(frontImageMetaData.getPath())
                    .identityBackPath(backImageMetaData != null ? backImageMetaData.getPath() : null)
                    .issueDate(LocalDate.now())
                    .verificationStatus(VerificationStatus.NOT_VERIFIED)
                    .version(nextVersion) // ✅ New version
                    .build();

            driverIdentityService.createDriverAdditionalIdentity(driverAdditionalIdentityDTO);
        } catch (FileException e) {
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        }
    }

    private void createNewDriverIdentity(DriverDTO driver, DriverIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) throws RegistrationException {
        try {
            FileMetaData frontImageMetaData = uploadFile(identityFrontImage, DRIVER_IDENTITY_PICTURE_PATH, false);
            FileMetaData backImageMetaData = null;
            if (identityBackImage != null && !identityBackImage.isEmpty()) {
                backImageMetaData = uploadFile(identityBackImage, DRIVER_IDENTITY_PICTURE_PATH, false);
            }
            Integer nextVersion = driverIdentityService.getNextVersionForDriver(driver.getDriverId());
            DriverIdentityDTO driverIdentityDTO = DriverIdentityDTO.builder()
                    .identityNumber(request.getIdentityNumber())
                    .identityType(request.getIdentityType())
                    .driverId(driver.getDriverId())
                    .identityFrontPath(frontImageMetaData.getPath())
                    .identityBackPath(backImageMetaData != null ? backImageMetaData.getPath() : null)
                    .issueDate(LocalDate.now())
                    .verificationStatus(VerificationStatus.NOT_VERIFIED)
                    .version(nextVersion) // ✅ Set new version
                    .build();

            driverIdentityService.createDriverIdentity(driverIdentityDTO);
            driver.setName(request.getName());
//            driver.setUsedReferralCode(request.getReferralCode());
            DriverDTO updatedDriver = driverService.update(driver);
            driverEventProducer.publishDriver(updatedDriver.getDriverId(), updatedDriver.getMobileNumber(), updatedDriver.getName());
        } catch (FileException | DriverException e) {
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        }
    }

    private FileMetaData uploadFile(MultipartFile file, String baseFilePath, boolean enableReplacing) throws FileException {
        try {
            String originalFilename = getOriginalFilename(file);
            String filePath = StorageUtils.getStoragePath(originalFilename, baseFilePath);
            return fileManagerService.upload(file, filePath, enableReplacing);
        } catch (IOException e) {
            throw new FileException(
                    RegistrationStatusDictionary.FILE_UPLOAD_FAILED.getMessage(),
                    RegistrationStatusDictionary.FILE_UPLOAD_FAILED.getStatusCode()
            );
        }
    }

    private void updateExistingDriverIdentity(DriverIdentityDTO driverIdentityDTO, DriverDTO driver, DriverIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) {
        // TODO
        // State check whether we can update them or not
    }

    private void updateExistingDriverAdditionalIdentity(DriverAdditionalIdentityDTO driverAdditionalIdentityDTO, DriverDTO driver, DriverAdditionalIdentityRequest request, MultipartFile identityFrontImage, MultipartFile identityBackImage) {
        // TODO
        // State check whether we can update them or not
    }


    private void validateFile(MultipartFile file) throws RegistrationException {
        // Check if file is empty
        if (file.isEmpty()) {
            throw new RegistrationException(
                    RegistrationStatusDictionary.PROFILE_PICTURE_REQUIRED.getMessage(),
                    RegistrationStatusDictionary.PROFILE_PICTURE_REQUIRED.getStatusCode()
            );
        }
        // Check max file size
        if (file.getSize() > storageConfig.getMaxFileSize()) {
            throw new RegistrationException(
                    RegistrationStatusDictionary.FILE_SIZE_MAX_LIMIT.getMessage(),
                    RegistrationStatusDictionary.FILE_SIZE_MAX_LIMIT.getStatusCode()
            );
        }
    }

    /**
     * Gets the current (initial) step order from the set of steps.
     *
     * @param steps The set of registration steps
     * @return The order of the first step (or 1 if empty)
     */
    private Integer getCurrentStep(SortedSet<RegistrationStepRequest> steps) {
        // First element in the sorted set is the smallest
        return steps.isEmpty() ? 1 : steps.first().getStepOrder();
    }

    /**
     * Validates a collection of registration steps to ensure they meet required criteria.
     * Performs three validations: checks if steps are not empty, verifies first step has order 1,
     * and confirms there are no gaps in the step order sequence.
     *
     * @param steps the sorted set of registration steps to validate
     * @throws InvalidRegistrationStepsException if any validation fails
     */
    private void validateRegistrationSteps(SortedSet<RegistrationStepRequest> steps) throws InvalidRegistrationStepsException {
        validateNotEmpty(steps);
        validateFirstStep(steps);
        validateNoGaps(steps);
    }

    /**
     * Validates that the registration steps collection is not null or empty.
     *
     * @param steps the sorted set of registration steps to validate
     * @throws InvalidRegistrationStepsException with code EMPTY_STEPS if the collection is null or empty
     */
    private void validateNotEmpty(SortedSet<RegistrationStepRequest> steps) throws InvalidRegistrationStepsException {
        if (steps == null || steps.isEmpty()) {
            throw new InvalidRegistrationStepsException(
                    RegistrationStatusDictionary.EMPTY_STEPS.getMessage(),
                    RegistrationStatusDictionary.EMPTY_STEPS.getStatusCode()
            );
        }
    }

    /**
     * Validates that the first step in the collection has an order value of 1.
     *
     * @param steps the sorted set of registration steps to validate
     * @throws InvalidRegistrationStepsException with code INVALID_START_ORDER if the first step's order isn't 1
     */
    private void validateFirstStep(SortedSet<RegistrationStepRequest> steps) throws InvalidRegistrationStepsException {
        if (steps.first().getStepOrder() != 1) {
            throw new InvalidRegistrationStepsException(
                    RegistrationStatusDictionary.INVALID_START_ORDER.getMessage(),
                    RegistrationStatusDictionary.INVALID_START_ORDER.getStatusCode()
            );
        }
    }

    /**
     * Validates that there are no gaps in the step order sequence.
     * First performs a quick check by comparing the last step order with the collection size.
     * If that check fails, calculates the expected and actual sum of all step orders to detect gaps.
     *
     * @param steps the sorted set of registration steps to validate
     * @throws InvalidRegistrationStepsException with code STEP_GAP if there are gaps in the sequence
     */
    private void validateNoGaps(SortedSet<RegistrationStepRequest> steps) throws InvalidRegistrationStepsException {
        int lastStep = steps.last().getStepOrder();

        // Quick check: if lastStep equals size, there are no gaps
        if (lastStep == steps.size()) {
            return;
        }

        // Calculate expected and actual sum to find potential gaps
        int expectedSum = (lastStep * (lastStep + 1)) / 2;
        int actualSum = steps.stream().mapToInt(RegistrationStepRequest::getStepOrder).sum();

        if (expectedSum != actualSum) {
            int missingSum = expectedSum - actualSum;

            if (missingSum > 0 && missingSum <= lastStep) {
                throw new InvalidRegistrationStepsException(
                        String.format(RegistrationStatusDictionary.STEP_GAP.getMessage() + "%d", missingSum),
                        RegistrationStatusDictionary.STEP_GAP.getStatusCode()
                );
            } else {
                throw new InvalidRegistrationStepsException(
                        String.format(RegistrationStatusDictionary.STEP_GAP.getMessage() + "%d", findMissingStep(steps)),
                        RegistrationStatusDictionary.STEP_GAP.getStatusCode()
                );
            }
        }
    }

    /**
     * Finds the first missing step order in a sequence of registration steps.
     * Iterates through the steps to identify the first gap in the sequence.
     * If no gap is found, returns the next step order after the last one.
     *
     * @param steps the sorted set of registration steps to check
     * @return the first missing step order value
     */
    private int findMissingStep(SortedSet<RegistrationStepRequest> steps) {
        // Handle empty set case
        if (steps.isEmpty()) {
            return 1;
        }

        // Create a list for easier indexed access
        List<RegistrationStepRequest> stepsList = new ArrayList<>(steps);


        // Check for a gap in the sequence
        for (int i = 0; i < stepsList.size(); i++) {
            int expectedStep = i + 1;
            int actualStep = stepsList.get(i).getStepOrder();

            if (actualStep > expectedStep) {
                return expectedStep;
            }
        }

        // If no gap found, return next step after the sequence
        return stepsList.getLast().getStepOrder() + 1;
    }

    /**
     * Retrieves the current driver ID from the security context.
     *
     * @return the current authenticated driver's ID as a String
     */
    private String getCurrentDriverId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @Override
    public void storeLicenseInfo(DriverLicenseRequest request, MultipartFile licenseFrontImage, MultipartFile licenseBackImage) throws RegistrationException, DriverException {
        log.debug("Received successfully request to store license info");
        String driverId = getCurrentDriverId();
        // Check if driver exists
        Optional<DriverDTO> driver = driverService.findByDriverId(driverId);
        if (driver.isEmpty()) {
            throw new RegistrationException(
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getMessage(),
                    DriverStatusDictionary.DRIVER_NOT_FOUND.getStatusCode()
            );
        }
        createNewDriverLicense(driver.get(), request, licenseFrontImage, licenseBackImage);
    }

    private void createNewDriverLicense(DriverDTO driver, DriverLicenseRequest request, MultipartFile licenseFrontImage, MultipartFile licenseBackImage) throws RegistrationException {
        try {
            FileMetaData frontImageMetaData = uploadFile(licenseFrontImage, DRIVER_LICENSE_PICTURE_PATH, false);
            FileMetaData backImageMetaData = null;
            if (licenseBackImage != null && !licenseBackImage.isEmpty()) {
                backImageMetaData = uploadFile(licenseBackImage, DRIVER_LICENSE_PICTURE_PATH, false);
            }
            Integer nextVersion = driverLicenseService.getNextVersionForDriverLicense(driver.getDriverId());

            DriverLicenseDTO driverLicenseDTO = DriverLicenseDTO.builder()
                    .licenseType(request.getLicenseType())
                    .driverId(driver.getDriverId())
                    .licenseNumber(request.getLicenseNumber())
                    .licenseFrontPath(frontImageMetaData.getPath())
                    .licenseBackPath(backImageMetaData != null ? backImageMetaData.getPath() : null)
                    .issueDate(LocalDate.now())
                    .expiryDate(request.getExpiryDate())
                    .verificationStatus(VerificationStatus.NOT_VERIFIED)
                    .version(nextVersion) // ✅ Set version
                    .build();
            driverLicenseService.createDriverLicense(driverLicenseDTO);

        } catch (FileException e) {
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        }
    }

    private void updateExistingDriverLicense(DriverLicenseDTO existingDriverLicense, DriverDTO driver, DriverLicenseRequest request, MultipartFile licenseFrontImage, MultipartFile licenseBackImage) throws RegistrationException {
        log.debug("Updating existing driver license for driver: {}", driver.getDriverId());

        try {
            // Check if the license can be updated based on verification status
            if (!canUpdateLicense(existingDriverLicense)) {
                throw new RegistrationException(
                        RegistrationStatusDictionary.DRIVER_LICENSE_NOT_UPDATE.getMessage(),
                        RegistrationStatusDictionary.DRIVER_LICENSE_NOT_UPDATE.getStatusCode()
                );
            }

            // Create updated DTO with new information
            DriverLicenseDTO updatedLicense = DriverLicenseDTO.builder()
                    .licenseId(existingDriverLicense.getLicenseId()) // Keep existing ID
                    .driverId(existingDriverLicense.getDriverId())   // Keep existing driver ID
                    .licenseNumber(request.getLicenseNumber())       // Update with new license number
                    .licenseType(request.getLicenseType())           // Update with new license type
                    .expiryDate(request.getExpiryDate())            // Update with new expiry date
                    .licenseFrontPath(existingDriverLicense.getLicenseFrontPath()) // Will be updated below if new file provided
                    .licenseBackPath(existingDriverLicense.getLicenseBackPath())   // Will be updated below if new file provided
                    .issueDate(existingDriverLicense.getIssueDate()) // Keep existing issue date
                    .issuingAuthority(existingDriverLicense.getIssuingAuthority()) // Keep existing authority
                    .verificationStatus(VerificationStatus.NOT_VERIFIED) // Reset to not verified when updated
                    .verificationNotes(null) // Clear previous verification notes
                    .verifiedBy(null)        // Clear previous verifier
                    .verifiedAt(null)        // Clear previous verification time
                    .build();

            // Handle front image update
            if (licenseFrontImage != null && !licenseFrontImage.isEmpty()) {
                // Delete old front image if exists
                if (StringUtils.hasText(existingDriverLicense.getLicenseFrontPath())) {
                    try {
                        fileManagerService.delete(existingDriverLicense.getLicenseFrontPath());
                        log.debug("Deleted old license front image: {}", existingDriverLicense.getLicenseFrontPath());
                    } catch (Exception e) {
                        log.warn("Failed to delete old license front image: {}", e.getMessage());
                    }
                }
                // Upload new front image
                FileMetaData frontImageMetaData = uploadFile(licenseFrontImage, DRIVER_LICENSE_PICTURE_PATH, false);
                updatedLicense.setLicenseFrontPath(frontImageMetaData.getPath());
                log.debug("Updated license front image path: {}", frontImageMetaData.getPath());
            }

            // Handle back image update
            if (licenseBackImage != null && !licenseBackImage.isEmpty()) {
                // Delete old back image if exists
                if (StringUtils.hasText(existingDriverLicense.getLicenseBackPath())) {
                    try {
                        fileManagerService.delete(existingDriverLicense.getLicenseBackPath());
                        log.debug("Deleted old license back image: {}", existingDriverLicense.getLicenseBackPath());
                    } catch (Exception e) {
                        log.warn("Failed to delete old license back image: {}", e.getMessage());
                    }
                }
                // Upload new back image
                FileMetaData backImageMetaData = uploadFile(licenseBackImage, DRIVER_LICENSE_PICTURE_PATH, false);
                updatedLicense.setLicenseBackPath(backImageMetaData.getPath());
                log.debug("Updated license back image path: {}", backImageMetaData.getPath());
            }


            // Update the license in the database
            driverLicenseService.updateDriverLicense(updatedLicense);

            log.info("Successfully updated driver license for driver: {}", driver.getDriverId());

        } catch (FileException | DriverLicenseException e) {
            log.error("Error updating driver license for driver {}: {}", driver.getDriverId(), e.getMessage());
            throw new RegistrationException(e.getMessage(), e.getErrorCode());
        } catch (Exception e) {
            log.error("Unexpected error updating driver license for driver {}: {}", driver.getDriverId(), e.getMessage());
            throw new RegistrationException(
                    RegistrationStatusDictionary.LICENSE_UPDATE_FAILED.getMessage(),
                    RegistrationStatusDictionary.LICENSE_UPDATE_FAILED.getStatusCode()
            );
        }
    }


    /**
     * Checks if a driver license can be updated based on its current verification status
     *
     * @param existingLicense The existing driver license
     * @return true if the license can be updated, false otherwise
     */
    private boolean canUpdateLicense(DriverLicenseDTO existingLicense) {
        if (existingLicense == null) {
            return false;
        }

        VerificationStatus status = existingLicense.getVerificationStatus();

        // Allow updates based on verification status
        switch (status) {
            case NOT_VERIFIED:
            case PENDING:
            case REJECTED:
                return true; // Can update when not verified, pending, or rejected
            case VERIFIED:
                return false; // Don't allow updates for verified licenses
            default:
                return false;
        }
    }


    /**
     * Updates the registration step for the current driver by step order.
     * Marks the step as completed, evaluates the new registration status,
     * and updates the driver's registration record accordingly.
     *
     * @param stepOrder the step order to be marked as completed
     * @return response containing the updated registration information
     * @throws RegistrationException if the step is not found or processing fails
     */
    @Override
    public RegistrationStepUpdateResponse updateRegistrationStep(int stepOrder) throws RegistrationException, DriverException {
        String driverId = getCurrentDriverId();
        log.debug("Fetched current driverId={}", driverId);

        DriverRegistration registration = findDriverRegistrationByDriverId(driverId);
        String registrationId = registration.getPid();
        Set<RegistrationStep> allSteps = registration.getRegistrationSteps();
        log.debug("Found registrationId={} with {} steps for driverId={}", registrationId, allSteps.size(), driverId);

        validateAllPreviousStepsCompleted(allSteps, stepOrder);

        RegistrationStep targetStep = findTargetStep(allSteps, stepOrder);
        log.debug("Located stepId={} for stepOrder={}", targetStep.getPid(), stepOrder);

        boolean newlyCompleted = completeStep(targetStep);

        RegistrationStatus newStatus = determineRegistrationStatus(allSteps);
        log.debug("Evaluated registrationStatus={} for driverId={}", newStatus, driverId);

        // Update registration state only if newly completed
        if (newlyCompleted) {
            updateDriverRegistrationState(registration, newStatus);
            driverService.updateRegistrationStatus(driverId, newStatus);
        }

        // Build the response
        RegistrationStepUpdateResponse response = RegistrationStepUpdateResponse.builder()
                .registrationId(registration.getPid())
                .stepId(targetStep.getPid())
                .registrationStatus(newStatus)
                .build();

        // Set the flag to indicate whether the step was newly completed
        response.setNewlyCompleted(newlyCompleted);

        return response;
    }


    /**
     * Finds the target step based on step order.
     *
     * @param allSteps  set of all registration steps
     * @param stepOrder step order to search for
     * @return found RegistrationStep
     * @throws RegistrationException if no matching step is found
     */
    private RegistrationStep findTargetStep(Set<RegistrationStep> allSteps, int stepOrder) throws RegistrationException {
        return allSteps.stream()
                .filter(step -> step.getStepOrder() != null && step.getStepOrder() == stepOrder)
                .findFirst()
                .orElseThrow(() -> new RegistrationException(
                        RegistrationStatusDictionary.REGISTRATION_STEP_NOT_FOUND.getMessage(),
                        RegistrationStatusDictionary.REGISTRATION_STEP_NOT_FOUND.getStatusCode()
                ));
    }

    private void validateAllPreviousStepsCompleted(Set<RegistrationStep> allSteps, int stepOrder)
            throws RegistrationException {

        List<Integer> incompleteSteps = allSteps.stream()
                .filter(step -> step.getStepOrder() < stepOrder && !step.isCompleted())
                .map(RegistrationStep::getStepOrder)
                .sorted()
                .toList();

        if (!incompleteSteps.isEmpty()) {
            log.warn("Cannot complete stepOrder={} because previous steps {} are not completed", stepOrder, incompleteSteps);
            throw new RegistrationException(
                    RegistrationStatusDictionary.PREVIOUS_STEP_NOT_COMPLETED.getMessage(),
                    RegistrationStatusDictionary.PREVIOUS_STEP_NOT_COMPLETED.getStatusCode()
            );
        }
    }

    /**
     * Retrieves the driver registration by driver ID.
     *
     * @param driverId driver's unique identifier
     * @return the driver's registration
     * @throws RegistrationException if not found or DB error
     */
    private DriverRegistration findDriverRegistrationByDriverId(String driverId) throws RegistrationException {
        try {
            Optional<DriverRegistration> registrationOpt = driverRegistrationRepository.findByDriverId(driverId);

            if (!registrationOpt.isPresent()) {
                log.debug("No registration found for driverId={}", driverId);
                throw new RegistrationException(
                        RegistrationStatusDictionary.REGISTRATION_NOT_FOUND.getMessage(),
                        RegistrationStatusDictionary.REGISTRATION_NOT_FOUND.getStatusCode()
                );
            }

            log.debug("Driver registration found for driverId={}", driverId);
            return registrationOpt.get();

        } catch (DataAccessException e) {
            throw new RegistrationException(
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode()
            );
        } catch (Exception e) {
            throw new RegistrationException(
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                    GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode()
            );
        }
    }

    /**
     * Marks the given registration step as completed if not already.
     * If the step is already completed, the method returns an exception.
     *
     * @param step the registration step to complete
     */
    private boolean completeStep(RegistrationStep step) throws RegistrationException {
        if (!step.isCompleted()) {
            step.setCompleted(true);
            step.setCompletedAt(Instant.now());
            registrationStepRepository.save(step);
            log.debug("Marked stepId={} as completed at {}", step.getPid(), step.getCompletedAt());
            return true;
        } else {
            log.debug("StepId={} was already completed at {} ", step.getPid(), step.getCompletedAt());
            return false;
        }
    }

    /**
     * Determines the overall registration status based on completion of steps.
     *
     * @param registrationSteps the set of registration steps
     * @return the resolved registration status
     */
    private RegistrationStatus determineRegistrationStatus(Set<RegistrationStep> registrationSteps) {
        if (registrationSteps.isEmpty()) {
            log.debug("No registration steps present. Registration Status NOT_STARTED");
            return RegistrationStatus.NOT_STARTED;
        }

        int totalSteps = registrationSteps.size();
        boolean allCompleted = registrationSteps.stream().allMatch(RegistrationStep::isCompleted);

        RegistrationStatus status = (totalSteps == driverRegistrationProperties.getStepSize() && allCompleted)
                ? RegistrationStatus.PENDING
                : RegistrationStatus.IN_PROGRESS;

        log.debug("Total steps: {}, All completed: {}, Resolved status: {}", totalSteps, allCompleted, status);
        return status;
    }

    /**
     * Updates the driver registration state based on the registration status.
     * If status is PENDING, it finalizes the registration.
     * If status is IN_PROGRESS, it increments the current step.
     * Then saves the updated registration.
     *
     * @param driverRegistration the {@link DriverRegistration} entity
     * @param registrationStatus the resolved {@link RegistrationStatus}
     */
    private void updateDriverRegistrationState(DriverRegistration driverRegistration, RegistrationStatus registrationStatus) {
        if (registrationStatus == RegistrationStatus.PENDING) {
            driverRegistration.setCurrentStep(null);
            driverRegistration.setCompletedAt(Instant.now());
            log.debug("Finalized registration: cleared currentStep and set completedAt={}", driverRegistration.getCompletedAt());
        } else if (registrationStatus == RegistrationStatus.IN_PROGRESS) {
            Integer currentStep = driverRegistration.getCurrentStep();
            driverRegistration.setCurrentStep(currentStep != null ? currentStep + 1 : 1);
            log.debug("Registration in progress: incremented currentStep to {}", driverRegistration.getCurrentStep());
        }

        driverRegistrationRepository.save(driverRegistration);
        log.debug("Saved updated driver registration state for driverId={}", driverRegistration.getDriverId());
    }
}