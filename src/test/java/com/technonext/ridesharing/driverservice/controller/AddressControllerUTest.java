//package com.technonext.ridesharing.driverservice.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
//import com.technonext.ridesharing.driverservice.constant.statusdictionary.AddressStatusDictionary;
//import com.technonext.ridesharing.driverservice.exception.AddressException;
//import com.technonext.ridesharing.driverservice.exception.GlobalExceptionHandler;
//import com.technonext.ridesharing.driverservice.model.dto.internal.AddressDTO;
//import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
//import com.technonext.ridesharing.driverservice.model.dto.response.AddressResponseDTO;
//import com.technonext.ridesharing.driverservice.model.entity.AddressType;
//import com.technonext.ridesharing.driverservice.model.enums.response.ErrorCategory;
//import com.technonext.ridesharing.driverservice.model.enums.response.InternalResponseStatus;
//import com.technonext.ridesharing.driverservice.repository.AddressRepository;
//import com.technonext.ridesharing.driverservice.repository.AddressTypeRepository;
//import com.technonext.ridesharing.driverservice.service.AddressService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.MockitoAnnotations;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Import;
//import org.springframework.http.MediaType;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.math.BigDecimal;
//import java.util.Collections;
//import java.util.List;
//
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@Import(GlobalExceptionHandler.class)
//class AddressControllerUTest {
//
//    private MockMvc mockMvc;
//
//    @Mock
//    private AddressService addressService;
//
//    @Mock
//    private AddressRepository addressRepository;
//
//    @Mock
//    private AddressTypeRepository addressTypeRepository;
//
//    @InjectMocks
//    private AddressController addressController;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private List<String> types;
//
//    @BeforeEach
//    public void setup() {
//        MockitoAnnotations.openMocks(this);
//        mockMvc = MockMvcBuilders
//                .standaloneSetup(addressController)
//                .setControllerAdvice(new GlobalExceptionHandler())
//                .build();
//        objectMapper = new ObjectMapper();
//        Authentication auth = new UsernamePasswordAuthenticationToken("testUser", null, Collections.emptyList());
//        SecurityContextHolder.getContext().setAuthentication(auth);
//
//        types = addressTypeRepository.findAllByNameIn(List.of("HOME", "WORK", "SAVED"))
//                .stream()
//                .map(AddressType::getName)
//                .toList();
//    }
//
//    @Test
//    public void saveAddressWhenPayloadIsValidThenReturnStatusCreated() throws Exception {
//        // Arrange: Build request DTO (HOME type → no displayName)
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("HOME")
//                .displayName("Home")
//                .geocodeName("Zigatala")
//                .formattedAddress("42/D Monesshar Road")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .streetNumber("123")
//                .streetName("ZIGO")
//                .state("Dhaka")
//                .city("Dhaka")
//                .postalCode("1209")
//                .country("Bangladesh")
//                .build();
//
//        // Mock service return object using builder or constructor
//        AddressDTO savedAddress = AddressDTO.builder()
//                .id(1L)
//                // .addressType("HOME")
//                .displayName("Home")
//                .geocodeName("Zigatala")
//                .formattedAddress("42/D Monesshar Road")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .city("Dhaka")
//                .country("Bangladesh")
//                .active(true)
//                .build();
//
//        when(addressService.saveAddress(any(CreateAddressRequest.class)))
//                .thenReturn(savedAddress);
//
//        // Act & Assert
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andDo(print())
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(InternalResponseStatus.SUCCESS.name()))
//                .andExpect(jsonPath("$.data").exists())
//                // .andExpect(jsonPath("$.data.type").value("HOME"))
//                .andExpect(jsonPath("$.data.displayName").value("Home"))
//                .andExpect(jsonPath("$.data.geocodeName").value("Zigatala"));
//    }
//
//    @Test
//    void shouldFailWhenAddressTypeMissing() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .displayName("My Home")
//                .build();
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").exists())
//                .andExpect(jsonPath("$.message").value(ErrorCategory.VALIDATION.getDescription()))
//                .andExpect(jsonPath("$.errors.addressType").value("Address type is required"));
//    }
//
//    @Test
//    void saveAddress_ShouldReturn400_WhenInvalidLatLng() throws Exception {
//        CreateAddressRequest request = new CreateAddressRequest();
//        request.setAddressType("WORK");
//        request.setLat(BigDecimal.valueOf(200)); // Invalid
//        request.setLng(BigDecimal.valueOf(90.4125));
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value(ErrorCategory.VALIDATION.getDescription()))
//                .andExpect(jsonPath("$.errors.lat").value("Latitude must be less than or equal to 90.0"));
//    }
//
//    //Fail when longitude missing (null) — validation error
//    @Test
//    void saveAddress_ShouldReturn400_WhenLongitudeMissing() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("SAVED")
//                .lat(BigDecimal.valueOf(23.8103))
//                .displayName("Office")
//                .build();
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value(ErrorCategory.VALIDATION.getDescription()))
//                .andExpect(jsonPath("$.errors.lng").value("Longitude is required"));
//    }
//
//    //Fail when displayName missing for SAVED type (which requires it)
//    @Test
//    void saveAddress_ShouldReturn400_WhenDisplayNameMissingForSavedType() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("SAVED")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .build();
//
//        // Assuming your service throws AddressException with error code for this case
//        when(addressService.saveAddress(any(CreateAddressRequest.class)))
//                .thenThrow(new AddressException(
//                        AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getMessage(),
//                        AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getStatusCode()
//                ));
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.DISPLAY_NAME_REQUIRED.getMessage()));
//    }
//
//    //Fail when user exceeds max allowed saved addresses
//    @Test
//    void saveAddress_ShouldReturn400_WhenExceedsMaxSavedAddressLimit() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("SAVED")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .displayName("New Saved Address")
//                .build();
//
//        when(addressService.saveAddress(any(CreateAddressRequest.class)))
//                .thenThrow(new AddressException(
//                        AddressStatusDictionary.EXCEEDS_MAX_SAVED_ADDRESS_LIMIT.getMessage(),
//                        AddressStatusDictionary.EXCEEDS_MAX_SAVED_ADDRESS_LIMIT.getStatusCode()
//                ));
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.EXCEEDS_MAX_SAVED_ADDRESS_LIMIT.getMessage()));
//    }
//
//    //Fail when address type not found
//    @Test
//    void saveAddress_ShouldReturn400_WhenAddressTypeNotFound() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("UNKNOWN_TYPE")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .build();
//
//        when(addressService.saveAddress(any(CreateAddressRequest.class)))
//                .thenThrow(new AddressException(
//                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getMessage(),
//                        AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getStatusCode()
//                ));
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.ADDRESS_TYPE_NOT_FOUND.getMessage()));
//    }
//
//    // Unit Test for GET /addresses
//    @Test
//    void getAddresses_ShouldReturnGroupedAddressesByType() throws Exception {
//        AddressDTO address1 = AddressDTO.builder()
//                .displayName("Home")
//                .city("Dhaka")
//                .country("Bangladesh")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .build();
//
//        AddressDTO address2 = AddressDTO.builder()
//                .displayName("Office")
//                .city("Dhaka")
//                .country("Bangladesh")
//                .lat(BigDecimal.valueOf(23.8133))
//                .lng(BigDecimal.valueOf(90.4235))
//                .build();
//
//        AddressDTO address3 = AddressDTO.builder()
//                .displayName("District")
//                .city("Brahmanbaria")
//                .country("Bangladesh")
//                .lat(BigDecimal.valueOf(23.8140))
//                .lng(BigDecimal.valueOf(90.4035))
//                .build();
//
//        AddressDTO address4 = AddressDTO.builder()
//                .displayName("Shoshur Bari")
//                .city("TG")
//                .country("Bangladesh")
//                .lat(BigDecimal.valueOf(23.7140))
//                .lng(BigDecimal.valueOf(91.4035))
//                .build();
//
//        List<AddressResponseDTO> mockResponse = List.of(
//                AddressResponseDTO.builder()
//                        .addressType("HOME")
//                        .addresses(List.of(address1))
//                        .build(),
//                AddressResponseDTO.builder()
//                        .addressType("WORK")
//                        .addresses(List.of(address2))
//                        .build(),
//                AddressResponseDTO.builder()
//                        .addressType("SAVED")
//                        .addresses(List.of(address3, address4))
//                        .build()
//        );
//
//        Mockito.when(addressService.getUserAddressesByAddressTypes(Mockito.anyList()))
//                .thenReturn(mockResponse);
//
//        mockMvc.perform(get(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.data").isArray())
//                .andExpect(jsonPath("$.data[0].addressType").value("HOME"))
//                .andExpect(jsonPath("$.data[0].addresses[0].displayName").value("Home"))
//                .andExpect(jsonPath("$.data[1].addressType").value("WORK"))
//                .andExpect(jsonPath("$.data[1].addresses[0].displayName").value("Office"));
//    }
//
//    //Unit Test for PUT /addresses/{id}
//    @Test
//    void updateAddress_ShouldReturnOk() throws Exception {
//        Long addressId = 3L;
//
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("SAVED")
//                .displayName("Updated Saved")
//                .geocodeName("Zigatala")
//                .formattedAddress("42/D Monesshar Road")
//                .lat(BigDecimal.valueOf(23.8113))
//                .lng(BigDecimal.valueOf(90.4135))
//                .streetNumber("123")
//                .streetName("ZIGO")
//                .state("Dhaka")
//                .city("Dhaka")
//                .postalCode("1209")
//                .country("Bangladesh")
//                .build();
//
//        AddressDTO updatedAddress = AddressDTO.builder()
//                .displayName("Updated Saved")
//                .city("Dhaka")
//                .country("Bangladesh")
//                .build();
//
//        Mockito.when(addressService.updateAddress(eq(addressId), any(CreateAddressRequest.class)))
//                .thenReturn(updatedAddress);
//
//        mockMvc.perform(put(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES_BY_ID, addressId)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andDo(print())
//                .andExpect(jsonPath("$.status").value(InternalResponseStatus.SUCCESS.name()))
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.ADDRESS_UPDATE_SUCCESS.getMessage()))
//                .andDo(print());
//    }
//
//    // Unit Test for DELETE /addresses/{id}
//    @Test
//    void deleteAddress_ShouldReturnOk() throws Exception {
//        Long addressId = 1L;
//
//        Mockito.doNothing().when(addressService).deleteAddress(addressId);
//
//        mockMvc.perform(delete(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES_BY_ID, addressId))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(InternalResponseStatus.SUCCESS.name()))
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.ADDRESS_DELETE_SUCCESS.getMessage()));
//    }
//
//}
