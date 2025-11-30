package org.cloudpay.taxiserviceoperations.ride.query.dto;

import org.springframework.data.domain.Page;

public record RideSummaryPageResponse(Page<RideSummaryView> page) {}
