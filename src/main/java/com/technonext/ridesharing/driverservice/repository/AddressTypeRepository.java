package com.technonext.ridesharing.driverservice.repository;

import com.technonext.ridesharing.driverservice.model.entity.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface AddressTypeRepository extends JpaRepository<AddressType, Long> {
    Optional<AddressType> findByName(String name);

    List<AddressType> findAllByNameIn(List<String> names);
}
