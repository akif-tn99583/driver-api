package com.technonext.ridesharing.driverservice.service;

public interface DriverEventProducer {
    void publishDriver(String driverId, String mobileNumber, String fullName);
}
