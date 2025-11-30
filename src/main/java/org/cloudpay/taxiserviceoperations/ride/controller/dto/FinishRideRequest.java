package org.cloudpay.taxiserviceoperations.ride.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record FinishRideRequest(@NotBlank String userId) {}
