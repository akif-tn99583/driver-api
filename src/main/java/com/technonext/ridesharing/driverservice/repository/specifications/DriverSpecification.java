package com.technonext.ridesharing.driverservice.repository.specifications;

import com.technonext.ridesharing.driverservice.model.dto.request.DriverListFilterRequest;
import com.technonext.ridesharing.driverservice.model.entity.Driver;
import com.technonext.ridesharing.driverservice.model.enums.AccountStatus;
import com.technonext.ridesharing.driverservice.model.enums.RegistrationStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class DriverSpecification {

    public static Specification<Driver> withFilters(DriverListFilterRequest request) {
        return Specification.where(mobileNumberContains(request.mobileNumber()))
                .and(fullNameContains(request.name()))
                .and(accountStatusEquals(request.accountStatus()))
                .and(registrationStatusEquals(request.registrationStatus()))
                .and(cityEquals(request.city()));
    }

    private static Specification<Driver> mobileNumberContains(String mobileNumber) {
        return (root, query, cb) -> {
            if (StringUtils.hasText(mobileNumber)) {
                return cb.like(cb.lower(root.get("mobileNumber")), "%" + mobileNumber.toLowerCase() + "%");
            }
            return null;
        };
    }

    private static Specification<Driver> fullNameContains(String name) {
        return (root, query, cb) -> {
            if (StringUtils.hasText(name)) {
                return cb.like(cb.lower(root.get("fullName")), "%" + name.toLowerCase() + "%");
            }
            return null;
        };
    }

    private static Specification<Driver> accountStatusEquals(AccountStatus status) {
        return (root, query, cb) -> {
            if (status != null) {
                return cb.equal(root.get("accountStatus"), status);
            }
            return null;
        };
    }

    private static Specification<Driver> registrationStatusEquals(RegistrationStatus status) {
        return (root, query, cb) -> {
            if (status != null) {
                return cb.equal(root.get("registrationStatus"), status);
            }
            return null;
        };
    }

    private static Specification<Driver> cityEquals(String city) {
        return (root, query, cb) -> {
            if (StringUtils.hasText(city)) {
                return cb.like(cb.lower(root.get("city")), "%" + city.toLowerCase() + "%");
            }
            return null;
        };
    }
}