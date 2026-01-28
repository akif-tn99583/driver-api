package com.technonext.ridesharing.driverservice.service;

import com.technonext.ridesharing.driverservice.annotation.ValidMobileNumber;
import com.technonext.ridesharing.driverservice.constant.MessageConstants;
import com.technonext.ridesharing.driverservice.exception.DriverException;
import com.technonext.ridesharing.driverservice.model.dto.internal.DriverDTO;
import com.technonext.ridesharing.driverservice.model.dto.request.AccountDeletionRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.DriverListFilterRequest;
import com.technonext.ridesharing.driverservice.model.dto.request.SocialAccountConnectOrDisconnectRequest;
import com.technonext.ridesharing.driverservice.model.dto.response.*;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.entity.DriverLoginRecord;
import com.technonext.ridesharing.driverservice.model.entity.PendingRegistration;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

public interface DriverService {

    /**
     * Finds a driver by mobile number
     *
     * @param mobileNumber The mobile number to search for
     * @return Optional containing the driver DTO if found, empty otherwise
     * @throws DriverException if database error occurs or invalid input
     */
    Optional<DriverDTO> findByMobileNumber(@NotNull @ValidMobileNumber String mobileNumber) throws DriverException;

    /**
     * Finds a driver by mobile number
     *
     * @param mobileNumber The mobile number to search for
     * @return Optional containing the driver DTO if found, empty otherwise
     * @throws DriverException if database error occurs or invalid input
     */
    Optional<Driver> findDriverByMobileNumber(@NotNull @ValidMobileNumber String mobileNumber) throws DriverException;

    /**
     * Finds a driver by email
     *
     * @param email The email to search for
     * @return Optional containing the driver DTO if found, empty otherwise
     * @throws DriverException if database error occurs or invalid input
     */
    Optional<DriverDTO> findByEmail(@NotNull @Email String email) throws DriverException;

    /**
     * Creates a new driver with the given mobile number
     *
     * @param mobileNumber The mobile number for the new driver
     * @return The created driver DTO
     * @throws DriverException if creation fails or mobile already exists
     */
    DriverDTO createDriverByMobileNumber(@NotNull @ValidMobileNumber String mobileNumber) throws DriverException;

    /**
     * Links a mobile number to the specified driver account.
     * Fails if the mobile number is already linked to another driver or if the driver does not exist.
     *
     * @param driverId     the ID of the driver to update
     * @param mobileNumber the mobile number to be linked
     * @return the updated {@link DriverDTO} after linking the mobile number
     * @throws DriverException if the driver is not found, the mobile number already exists,
     *                         or an error occurs during the update
     */
    DriverDTO linkMobileNumber(String driverId, String mobileNumber) throws DriverException;

    /**
     * Retrieves a driver profile by its unique identifier
     *
     * @param driverId The unique identifier of the driver
     * @return The driver profile response if found, null otherwise
     */
    DriverResponse getDriverProfileById(@NotNull String driverId) throws DriverException;

    /**
     * Retrieves the driver profile for the currently authenticated driver.
     * <p>
     * Extracts driver ID from security context and returns profile information
     * including name, rating, and profile picture path and more data will add
     * </p>
     *
     * @return {@link DriverProfileResponse} containing driver's profile data
     * @throws DriverException if driver not found or profile retrieval fails
     */
    DriverProfileResponse getDriverProfileById() throws DriverException;

    /**
     * Checks if a driver exists by the given driver ID
     *
     * @param driverId The unique identifier of the driver
     * @return true if the driver exists, false otherwise
     */
    boolean existsByDriverId(@NotNull String driverId);

    /**
     * Finds a driver entity by its unique identifier
     *
     * @param driverId The unique identifier of the driver
     * @return Optional containing the driver if found, empty otherwise
     */
    Optional<DriverDTO> findByDriverId(@NotNull String driverId) throws DriverException;

    /**
     * updates a driver entity
     *
     * @param driver The driver dto to update
     * @return The saved driver dto
     */
    DriverDTO update(DriverDTO driver) throws DriverException;

    /**
     *
     * @return InputStream image blob
     * @throws DriverException throws when error happens
     */
    InputStream getProfileImage() throws DriverException;

    /**
     * Get verification and account-related status of the authenticated driver"
     * @return driver account & other related status of a driver
     */
    DriverAccountStatusResponse getCurrentDriverStatus() throws DriverException;

    /**
     * Retrieves the current account status and profile details of a specific driver by their unique identifier.
     * <p>
     * This method determines the driver's registration and verification progress based on
     * their registration record, document verification results, and overall registration status.
     * It returns a {@link DriverAccountStatusResponse} containing all relevant information.
     * </p>
     * @return a {@link DriverAccountStatusResponse} containing the driver's account status,
     *         registration progress, and profile details
     * @throws DriverException if the driver is not found or if an error occurs while determining the status
     */
    DriverAccountStatusResponse getDriverStatusById(@NotBlank String driverId) throws DriverException;

    /**
     * Retrieves detailed profile information for a specific driver by their unique identifier.
     * <p>
     * This method fetches the driver’s complete details, including personal information,
     * account metadata, and other relevant attributes. The visibility or scope of certain
     * fields may vary based on the roles of the user requesting the information.
     * </p>
     *
     * @param driverId the unique identifier (PID) of the driver; must not be {@code null}
     * @param requestingUserRoles an array of roles associated with the user requesting the details;
     *                            used to control which information is returned
     * @return a {@link DriverDetailResponse} containing the driver's full profile information
     * @throws DriverException if the driver is not found or if a business rule violation occurs
     * @throws IOException if an error occurs while generating file links or accessing external resources
     */
    DriverDetailResponse getDriverDetailsById(@NotNull String driverId, String[] requestingUserRoles) throws DriverException, IOException;

    /**
     * Gets a list of driver details by driver IDs
     *
     * @param driverIds list of driver IDs
     * @param requestingUserRoles roles of the requesting user
     * @return list of driver detail responses
     * @throws DriverException if any driver is not found or other error occurs
     */
    List<DriverDetailResponse> getDriverDetailsList(@NotEmpty List<String> driverIds, String[] requestingUserRoles) throws DriverException;

    PaginatedResponse<DriverDetailResponse> getDriverDetailsListPaginated(
            @NotEmpty List<String> driverIds, 
            String[] requestingUserRoles, 
            int page, 
            int size, 
            boolean includeAssignedVehicle,
            boolean includePreference) throws DriverException;

    /**
     * Updates the registration status of the specified driver.
     *
     * @param driverId the unique identifier of the driver
     * @param status the new registration status to set
     * @throws IllegalArgumentException if the driverId or status is invalid
     */
    void updateRegistrationStatus(String driverId, RegistrationStatus status) throws DriverException;

    void deleteMobileNumberForDriver(String driverId);

    void saveLoginRecordAsync(DriverLoginRecord loginRecord);

    Driver findById(@NotNull(message = MessageConstants.Validation.DRIVER_ID_REQUIRED) Long driverId) throws DriverException;

    Driver updateDriverByConfirmedLinked(Driver driver, PendingRegistration pendingRegistration) throws DriverException;

    Driver createNewDriver(String mobileNumber, PendingRegistration pendingRegistration) throws DriverException;

    Driver createDriverByMobile(String mobileNumber) throws DriverException;

    PaginatedResponse<DriverListResponse> getDriverPaginatedList(int page, int size) throws DriverException;

    PaginatedResponse<DriverListResponse> getDriverPaginatedList(DriverListFilterRequest filterRequest, Pageable pageable);

    /**
     * Store driver information for which fleet creation failed.
     *
     * @param driverId     Driver identifier
     * @param mobileNumber Driver mobile number
     * @param reason       Reason fleet creation failed
     */
    void createPendingFleetCreation(String driverId, String mobileNumber, String reason);

    /**
     * Connects a driver's existing account with an external social authentication provider
     * (e.g., Google, Facebook, Apple) using a Firebase ID token.
     *
     * <p>
     * This method verifies the Firebase token, validates the sign-in provider,
     * extracts the provider-specific user identifier, and then links the social
     * account to the currently authenticated driver in the system.
     * </p>
     *
     * <p><b>Workflow:</b></p>
     * <ol>
     *     <li>Verify and decode the Firebase ID token.</li>
     *     <li>Validate the sign-in provider from Firebase claims.</li>
     *     <li>Extract the provider-specific UID from Firebase identities.</li>
     *     <li>Fetch the current authenticated driver from the database.</li>
     *     <li>Ensure the provider exists and is configured in the system.</li>
     *     <li>Check if the driver already linked this provider.</li>
     *     <li>Persist the new social account linkage and return the DTO.</li>
     * </ol>
     *
     * @param request the social connect request containing the Firebase ID token and provider information
     * @return a {@link DriverSocialAppDTO} representing the linked social account details
     * @throws DriverException if validation fails, the driver or provider is not found, or the account is already linked
     */
    DriverSocialAppDTO connectSocialAccount(@Valid SocialAccountConnectOrDisconnectRequest request) throws DriverException;

    /**
     * Disconnects a driver's linked social authentication provider
     * (e.g., Google, Facebook, Apple) from their account.
     * Validates the request, verifies the driver's authorization,
     * and removes the corresponding social account link from the system.
     */
    void disconnectSocialAccount(String socialAuthProviderName) throws DriverException;

    void incrementTripsCompleted(String driverId);


    boolean areAllOngoingRidesComplete(String driverId);

    boolean areAllScheduledRidesCancelled(String driverId);

//    DeletionConditionCheckResponse checkDeletionConditions() throws DriverException;
//
//    DeletionReasonResponse getDeletionReasonQuestions();

    void requestAccountDeletion(AccountDeletionRequest request) throws DriverException;

    void permanentlyDeleteDriver(String driverId) throws DriverException;

    void updatedDriverForReLogin(String driverId) throws DriverException;
}