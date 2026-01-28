package com.technonext.ridesharing.driverservice.config;

import com.technonext.filemanager.config.FileManagerServiceFactory;
import com.technonext.filemanager.config.StorageConfigProperties;
import com.technonext.filemanager.model.ServiceName;
import com.technonext.filemanager.service.FileManagerService;
import com.technonext.ridesharing.driverservice.config.properties.StorageFileConfigProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class StorageConfig {

    private final StorageFileConfigProperties storageFileConfigProperties;

    @Bean
    public FileManagerService storageClientManager() {
        StorageConfigProperties config = new StorageConfigProperties();
        config.setUrl(storageFileConfigProperties.getUrl());
        config.setAccessKey(storageFileConfigProperties.getAccessKey());
        config.setSecretKey(storageFileConfigProperties.getSecretKey());
        config.setBucketName(storageFileConfigProperties.getBucketName());
        config.setServiceName(storageFileConfigProperties.getServiceName());
        config.setAllowedContentTypes(storageFileConfigProperties.getAllowedExtensions());
        config.setMaxSize(storageFileConfigProperties.getMaxFileSize());

        return FileManagerServiceFactory.create(config);
    }

}

