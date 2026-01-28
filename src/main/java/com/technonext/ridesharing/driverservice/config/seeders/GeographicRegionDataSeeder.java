package com.technonext.ridesharing.driverservice.config.seeders;

import com.technonext.ridesharing.driverservice.model.entity.GeographicRegion;
import com.technonext.ridesharing.driverservice.repository.GeographicRegionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeographicRegionDataSeeder {

    private final GeographicRegionRepository repository;

    public GeographicRegionDataSeeder(GeographicRegionRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void seed() {
        if (repository.count() == 0) {
            List<GeographicRegion> regions = List.of(
                    GeographicRegion.builder()
                            .regionCode("BD-DAC")
                            .regionName("Dhaka Division")
                            .regionType("DIVISION")
                            .countryCode("BD")
                            .isActive(true)
                            .build(),
                    GeographicRegion.builder()
                            .regionCode("BD-CTG")
                            .regionName("Chattogram Division")
                            .regionType("DIVISION")
                            .countryCode("BD")
                            .isActive(true)
                            .build(),
                    GeographicRegion.builder()
                            .regionCode("BD-KHL")
                            .regionName("Khulna Division")
                            .regionType("DIVISION")
                            .countryCode("BD")
                            .isActive(true)
                            .build(),
                    GeographicRegion.builder()
                            .regionCode("BD-RJS")
                            .regionName("Rajshahi Division")
                            .regionType("DIVISION")
                            .countryCode("BD")
                            .isActive(true)
                            .build(),
                    GeographicRegion.builder()
                            .regionCode("BD-SYL")
                            .regionName("Sylhet Division")
                            .regionType("DIVISION")
                            .countryCode("BD")
                            .isActive(true)
                            .build()
            );

            repository.saveAll(regions);
        }
    }
}
