package org.cloudpay.taxiserviceoperations.ride.controller;

import java.util.stream.Collectors;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.ErrorResponse;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideTransitionException;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideUserException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
class GlobalControllerExceptionHandler {

  @ExceptionHandler(InvalidRideTransitionException.class)
  public ResponseEntity<ErrorResponse> handle(InvalidRideTransitionException ex) {
    var error = new ErrorResponse("Invalid Ride Transition", ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  @ExceptionHandler(InvalidRideUserException.class)
  public ResponseEntity<ErrorResponse> handle(InvalidRideUserException ex) {
    var error = new ErrorResponse("Invalid Ride User", ex.getMessage());
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
  }

  @ExceptionHandler(AggregateNotFoundException.class)
  public ResponseEntity<ErrorResponse> handle(AggregateNotFoundException ex) {
    var error = new ErrorResponse("Aggregate Not Found", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handle(MethodArgumentNotValidException ex) {
    var errors =
        ex.getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining("; "));
    var error = new ErrorResponse("Validation error", errors);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }
}
