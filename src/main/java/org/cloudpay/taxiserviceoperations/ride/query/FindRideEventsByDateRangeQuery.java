package org.cloudpay.taxiserviceoperations.ride.query;

import java.time.Instant;

public record FindRideEventsByDateRangeQuery(String rideId, Instant from, Instant to) {}
