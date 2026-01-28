package com.technonext.ridesharing.driverservice.config.seeders;

import com.technonext.ridesharing.driverservice.model.entity.FinancialInstitution;
import com.technonext.ridesharing.driverservice.model.enums.InstitutionType;
import com.technonext.ridesharing.driverservice.repository.FinancialInstitutionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FinancialInstitutionDataSeeder {

    private final FinancialInstitutionRepository repository;

    public FinancialInstitutionDataSeeder(FinancialInstitutionRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void seed() {
        if (repository.count() == 0) {
            List<FinancialInstitution> institutions = List.of(
                    FinancialInstitution.builder()
                            .institutionName("Dutch-Bangla Bank Limited")
                            .legalName("Dutch-Bangla Bank Limited")
                            .bicCode("DBBLBDDH")
                            .nationalId("9")
                            .institutionType(InstitutionType.COMMERCIAL_BANK)
                            .countryCode("BD")
                            .primaryRegulator("Bangladesh Bank")
                            .licenseNumber("DBBL/2024")
                            .supportsSwift(true)
                            .build(),
                    FinancialInstitution.builder()
                            .institutionName("BRAC Bank Limited")
                            .legalName("BRAC Bank Limited")
                            .bicCode("BRACBDDH")
                            .nationalId("16")
                            .institutionType(InstitutionType.COMMERCIAL_BANK)
                            .countryCode("BD")
                            .primaryRegulator("Bangladesh Bank")
                            .licenseNumber("BRAC/2024")
                            .supportsSwift(true)
                            .build(),
                    FinancialInstitution.builder()
                            .institutionName("Islami Bank Bangladesh Limited")
                            .legalName("Islami Bank Bangladesh Limited")
                            .bicCode("IBBLBDDH")
                            .nationalId("7")
                            .institutionType(InstitutionType.COMMERCIAL_BANK)
                            .countryCode("BD")
                            .primaryRegulator("Bangladesh Bank")
                            .licenseNumber("IBBL/2024")
                            .supportsSwift(true)
                            .build(),
                    FinancialInstitution.builder()
                            .institutionName("City Bank Limited")
                            .legalName("City Bank Limited")
                            .bicCode("CITIBDDH")
                            .nationalId("18")
                            .institutionType(InstitutionType.COMMERCIAL_BANK)
                            .countryCode("BD")
                            .primaryRegulator("Bangladesh Bank")
                            .licenseNumber("CITY/2024")
                            .supportsSwift(true)
                            .build(),
                    FinancialInstitution.builder()
                            .institutionName("Standard Chartered Bank")
                            .legalName("Standard Chartered Bank")
                            .bicCode("SCBLBDDH")
                            .nationalId("2")
                            .institutionType(InstitutionType.COMMERCIAL_BANK)
                            .countryCode("BD")
                            .primaryRegulator("Bangladesh Bank")
                            .licenseNumber("SCB/2024")
                            .supportsSwift(true)
                            .build()
            );

            repository.saveAll(institutions);
        }
    }
}
