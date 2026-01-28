//package com.technonext.ridesharing.driverservice.integration.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.technonext.ridesharing.driverservice.constant.statusdictionary.AddressStatusDictionary;
//import com.technonext.ridesharing.driverservice.controller.AddressController;
//import com.technonext.ridesharing.driverservice.constant.ApiRoutes;
//import com.technonext.ridesharing.driverservice.exception.GlobalExceptionHandler;
//import com.technonext.ridesharing.driverservice.model.dto.request.CreateAddressRequest;
//import com.technonext.ridesharing.driverservice.model.entity.Address;
//import com.technonext.ridesharing.driverservice.model.entity.AddressType;
//import com.technonext.ridesharing.driverservice.model.enums.response.InternalResponseStatus;
//import com.technonext.ridesharing.driverservice.repository.AddressRepository;
//import com.technonext.ridesharing.driverservice.repository.AddressTypeRepository;
//import com.technonext.ridesharing.driverservice.security.util.SecurityUtils;
//import com.technonext.ridesharing.driverservice.service.AddressService;
//import jakarta.transaction.Transactional;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.context.annotation.Import;
//import org.springframework.http.MediaType;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.math.BigDecimal;
//import java.util.Collections;
//import java.util.List;
//
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@SpringBootTest(
//        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
//)
//@AutoConfigureMockMvc
////@TestPropertySource(locations = "classpath:application-test.properties")
//@Transactional
//@Import(GlobalExceptionHandler.class)
//public class AddressControllerIT {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Mock
//    private AddressService addressService;
//
//    @Autowired
//    private AddressRepository addressRepository;
//
//    @Autowired
//    private AddressTypeRepository addressTypeRepository;
//
//    @InjectMocks
//    private AddressController addressController;
//
//    @BeforeEach
//    void setUp() {
//
//        MockitoAnnotations.openMocks(this);
//        mockMvc = MockMvcBuilders
//                .standaloneSetup(addressController)
//                .setControllerAdvice(new GlobalExceptionHandler())
//                .build();
//        objectMapper = new ObjectMapper();
//        Authentication auth = new UsernamePasswordAuthenticationToken("testUser", null, Collections.emptyList());
//        SecurityContextHolder.getContext().setAuthentication(auth);
//
//        // Prepare required address types in DB if not already present
//        if (addressTypeRepository.findByName("HOME").isEmpty()) {
//            addressTypeRepository.save(AddressType.builder()
//                    .name("HOME")
//                    .maxLimit(1)
//                    .build());
//        }
//        if (addressTypeRepository.findByName("WORK").isEmpty()) {
//            addressTypeRepository.save(AddressType.builder()
//                    .name("WORK")
//                    .maxLimit(1)
//                    .build());
//        }
//        if (addressTypeRepository.findByName("SAVED").isEmpty()) {
//            addressTypeRepository.save(AddressType.builder()
//                    .name("SAVED")
//                    .maxLimit(20) // unlimited or as per your logic
//                    .build());
//        }
//    }
//
//    @WithMockUser(username = "testUser")
//    @Test
//    void saveDriverAddress_ShouldReturnCreated_andPersist() throws Exception {
//        CreateAddressRequest request = CreateAddressRequest.builder()
//                .addressType("HOME")
//                .displayName("Home")
//                .geocodeName("Zigatala")
//                .formattedAddress("42/D Monesshar Road")
//                .lat(BigDecimal.valueOf(23.8103))
//                .lng(BigDecimal.valueOf(90.4125))
//                .streetNumber("12345")
//                .streetName("ZIGO")
//                .state("Dhaka")
//                .city("Dhaka")
//                .postalCode("1209")
//                .country("Bangladesh")
//                .build();
//
//        mockMvc.perform(post(ApiRoutes.API_VERSION_V1 + ApiRoutes.AddressController.ADDRESSES)
//                        .with(user("testUser"))
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(InternalResponseStatus.SUCCESS.name()))
//                .andExpect(jsonPath("$.message").value(AddressStatusDictionary.ADDRESS_SAVED_SUCCESS.getMessage()))
//                .andDo(print());
//
//        List<String> types = addressTypeRepository.findAllByNameIn(List.of("HOME", "WORK", "SAVED"))
//                .stream()
//                .map(AddressType::getName)
//                .toList();
//
//        List<Address> addresses = addressRepository.findAddressesByUserIdAndAddressTypes(
//                SecurityUtils.getCurrentDriverId(),
//                types
//        );
//
//        System.out.println("Address output : " + addresses);
//        //assertFalse(addresses.isEmpty(), "Address should be persisted");
//        //assertEquals("Home", addresses.getFirst().getDisplayName());
//    }
//}
