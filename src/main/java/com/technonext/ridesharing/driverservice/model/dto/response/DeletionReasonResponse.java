package com.technonext.ridesharing.driverservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeletionReasonResponse {
    private List<DeletionReasonItem> reasons;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeletionReasonItem {
        private String id;
        private String displayText;
    }
}

