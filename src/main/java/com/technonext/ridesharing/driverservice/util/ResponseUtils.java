package com.technonext.ridesharing.driverservice.util;

import com.technonext.ridesharing.driverservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.driverservice.model.dto.response.base.MetaData;

public class ResponseUtils {
    private ResponseUtils() {}

    public static <T> ApiResponse<T> buildResponse(String status, String message, T data) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .data(data)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
    }

    public static <T> ApiResponse<T> buildErrorResponse(String status, String message) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                .build();
    }
}

