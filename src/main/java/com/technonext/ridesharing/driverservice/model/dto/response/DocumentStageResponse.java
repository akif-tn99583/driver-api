package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentStageResponse {
    private String documentStatus;
    private Long createdBy;
    private ZonedDateTime createdAt;
}