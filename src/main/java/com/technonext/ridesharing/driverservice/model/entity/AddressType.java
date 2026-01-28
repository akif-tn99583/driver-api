package com.technonext.ridesharing.driverservice.model.entity;

import com.technonext.ridesharing.driverservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "address_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "use_type_as_display_name")
    private boolean useTypeAsDisplayName;

    @Column(name = "is_system_type")
    private boolean isSystemType;

    @Column(name = "max_limit", nullable = false)
    private Integer maxLimit;

}