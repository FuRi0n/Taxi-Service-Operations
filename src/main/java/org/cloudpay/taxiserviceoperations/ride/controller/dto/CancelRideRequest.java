package org.cloudpay.taxiserviceoperations.ride.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelRideRequest(@NotBlank String userId, @NotBlank String reason) {}
