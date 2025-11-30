package org.cloudpay.taxiserviceoperations.ride.query;

import org.springframework.data.domain.Pageable;

public record FindAllRidesPaginatedQuery(Pageable pageable) {}
