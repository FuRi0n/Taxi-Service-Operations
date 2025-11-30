package org.cloudpay.taxiserviceoperations.ride.event;

public record RideCanceledEvent(String rideId, String userId, String reason) {}
