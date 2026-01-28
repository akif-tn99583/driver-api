package com.technonext.ridesharing.driverservice.model.enums;

public enum DeviceAccessPermission {
    // Location
    LOCATION,                 // Real-time GPS tracking
    BACKGROUND_LOCATION,      // Track drivers even when the app is in background
    LOCATION_HISTORY,         // Save past routes for analytics, disputes, or loyalty features

    // Notifications
    NOTIFICATION,             // Push notifications for ride updates, alerts, promotions

    // Media
    CAMERA,                   // Profile picture, document verification, QR code scanning
    MICROPHONE,               // Voice commands, in-app support calls
    SOUND,                    // Alerts, in-car notifications, haptic/audio feedback
    STORAGE,                  // Save receipts, ride details, photos, or documents

    // Communication
    CONTACTS,                 // Emergency contacts, invite friends
    SMS,                      // OTP verification
    PHONE_STATE,              // Detect call/network state for analytics
    EMAIL_ACCESS,             // Optional: invite friends via email, support contact

    // Calendar & Scheduling
    CALENDAR,                 // Schedule rides, reminders, or promotions

    // Sensors & Device Info
    SENSORS,                  // Accelerometer, gyroscope for ride safety & analytics
    ACTIVITY_RECOGNITION,     // Detect walking, driving, cycling for UX improvements
    BLUETOOTH,                // Connect to car devices, e.g., smart locks, sensors
    WIFI_STATE,               // Detect network state for seamless tracking
    BATTERY_STATS,            // Monitor device battery for critical driver notifications
    PROXIMITY_SENSOR,         // Detect device proximity for app features (optional)
    NFC,                      // Optional: in-car payments or device pairing
    MAGNETOMETER,             // Optional: compass for better routing/maps

    // Optional Location/Context
    NEARBY_DEVICES,           // Detect nearby devices for ride-sharing or fleet management
    ENVIRONMENT_SENSORS,      // Light, temperature sensors (optional for in-car UX)
    MOTION_SENSORS,           // Detect sudden movements, crashes, or harsh driving
    BAROMETER,                // Optional: altitude detection for ride optimization

    // Security & Device Info
    DEVICE_ID,                // Unique device identification for security, fraud prevention
    BIOMETRICS,               // Face/Touch ID for login or sensitive operations
    NETWORK_INFO             // Monitor network connectivity for analytics and reliability

}
