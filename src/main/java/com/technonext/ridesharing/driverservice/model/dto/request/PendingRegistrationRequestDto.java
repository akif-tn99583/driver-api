package com.technonext.ridesharing.driverservice.model.dto.request;

import com.technonext.ridesharing.driverservice.model.enums.PendingRegistrationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRegistrationRequestDto {
    @Size(max = 255)
    private String socialId;

    @Size(max = 30)
    private String socialAuthProvider;

    @Email
    @Size(max = 100)
    private String email;

    @Builder.Default
    private boolean emailLogin = false;

    @NotBlank
    @Size(max = 30)
    private PendingRegistrationStatus status;
}
