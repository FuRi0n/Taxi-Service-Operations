package org.cloudpay.taxiserviceoperations.ride.projection.mapper;

import org.axonframework.eventhandling.DomainEventMessage;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideEventView;
import org.mapstruct.Mapper;

@Mapper
public interface RideEventMapper {

  default RideEventView toDto(DomainEventMessage<?> message) {
    return new RideEventView(
        message.getPayloadType().getSimpleName(), message.getTimestamp(), message.getPayload());
  }
}
