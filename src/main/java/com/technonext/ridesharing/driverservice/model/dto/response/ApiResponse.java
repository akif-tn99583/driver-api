package com.technonext.ridesharing.driverservice.model.dto.response;

import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> {
    private String status;
    private String message;
    private T data;
    private ErrorResponse errors;
    private MetaData meta;
}