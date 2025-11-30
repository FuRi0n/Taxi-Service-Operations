package org.cloudpay.taxiserviceoperations.ride.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRideRequest(@NotBlank String userId) {}
