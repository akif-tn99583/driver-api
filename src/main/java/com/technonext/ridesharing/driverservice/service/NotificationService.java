package com.technonext.ridesharing.driverservice.service;

public interface NotificationService {
    void publishOtpToMobile(String mobile, String otp);

    void publishOtpToEmail(String email, String otp);
}
