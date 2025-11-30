package org.cloudpay.taxiserviceoperations.ride.exception;

public class InvalidRideTransitionException extends RuntimeException {
  public InvalidRideTransitionException(String message) {
    super(message);
  }
}
