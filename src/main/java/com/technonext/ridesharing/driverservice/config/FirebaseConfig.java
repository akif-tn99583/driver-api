package com.technonext.ridesharing.driverservice.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Configuration
@Log4j2
public class FirebaseConfig {

    @Value("${firebase.credentials.path}")
    private String firebaseCredentialsPath;

    @PostConstruct
    public void init() {
        try {
            // First try loading from classpath
            InputStream serviceAccount = getClass().getResourceAsStream(firebaseCredentialsPath);

            // If not found in classpath, try as a resource
            if (serviceAccount == null) {
                log.info("Firebase credentials not found in classpath, trying as resource...");
                Resource resource = new ClassPathResource(firebaseCredentialsPath);
                if (resource.exists()) {
                    serviceAccount = resource.getInputStream();
                }
            }

            // If still not found, try as an external file
            if (serviceAccount == null) {
                log.info("Firebase credentials not found as resource, trying as file...");
                try {
                    serviceAccount = new FileInputStream(firebaseCredentialsPath);
                } catch (IOException e) {
                    log.warn("Failed to load Firebase credentials from file: {}", firebaseCredentialsPath);
                    throw new RuntimeException("Firebase credentials not found. Please check the path: " + firebaseCredentialsPath, e);
                }
            }

            if (serviceAccount == null) {
                throw new RuntimeException("Firebase credentials not found. Please check the path: " + firebaseCredentialsPath);
            }

            FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                log.info("Firebase has been initialized successfully");
            }
        } catch (IOException e) {
            log.warn("Failed to initialize Firebase", e);
            throw new RuntimeException("Failed to initialize Firebase", e);
        }
    }
}