package org.cloudpay.taxiserviceoperations.ride.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CancelRideCommand(
    @TargetAggregateIdentifier String rideId, String userId, String reason) {}
