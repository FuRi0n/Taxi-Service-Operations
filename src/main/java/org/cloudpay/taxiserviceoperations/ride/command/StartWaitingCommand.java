package org.cloudpay.taxiserviceoperations.ride.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record StartWaitingCommand(@TargetAggregateIdentifier String rideId, String driverId) {}
