package com.technonext.ridesharing.driverservice.model.mapper;

import com.technonext.ridesharing.driverservice.model.dto.internal.PaymentMethodDTO;
import com.technonext.ridesharing.driverservice.model.entity.PaymentMethod;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMethodMapper {
    @Mapping(source = "pid", target = "paymentMethodId")
    PaymentMethodDTO toPaymentMethodDTO(PaymentMethod paymentMethod);
}
