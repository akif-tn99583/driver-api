package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import com.technonext.ridesharing.driverservice.model.enums.DeviceAccessPermission;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "device_permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class DevicePermission extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "driver_id", nullable = false)
    private String driverId;

    /**
     * Stores user permission items in a separate table linked through access_permission_id (PK).
     * This is the correct JPA mapping.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "device_permission_items",
            joinColumns = @JoinColumn(name = "device_permission_id", referencedColumnName = "id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "permission", nullable = false, length = 30)
    @Builder.Default
    private Set<DeviceAccessPermission> permissions = new HashSet<>();
}