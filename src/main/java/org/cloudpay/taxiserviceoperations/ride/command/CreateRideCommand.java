package org.cloudpay.taxiserviceoperations.ride.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateRideCommand(@TargetAggregateIdentifier String rideId, String passengerId) {}
