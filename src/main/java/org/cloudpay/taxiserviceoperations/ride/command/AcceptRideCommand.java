package org.cloudpay.taxiserviceoperations.ride.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record AcceptRideCommand(@TargetAggregateIdentifier String rideId, String driverId) {}
