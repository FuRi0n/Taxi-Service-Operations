package org.cloudpay.taxiserviceoperations.ride.query.dto;

import java.time.Instant;

public record RideEventView(String type, Instant timestamp, Object payload) {}
