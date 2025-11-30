package org.cloudpay.taxiserviceoperations.ride.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.cloudpay.taxiserviceoperations.ride.command.AcceptRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.CancelRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.CreateRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.FinishRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.PickUpPassengerCommand;
import org.cloudpay.taxiserviceoperations.ride.command.StartWaitingCommand;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.AcceptRideRequest;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.CancelRideRequest;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.CreateRideRequest;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.FinishRideRequest;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.PickUpPassengerRequest;
import org.cloudpay.taxiserviceoperations.ride.controller.dto.StartWaitingRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rides")
public class CommandController {

  private final CommandGateway commandGateway;

  public CommandController(CommandGateway commandGateway) {
    this.commandGateway = commandGateway;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CompletableFuture<String> create(@Valid @RequestBody CreateRideRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(
        new CreateRideCommand(UUID.randomUUID().toString(), request.userId()));
  }

  @PutMapping("/{id}/accept")
  public CompletableFuture<Void> accept(
      @PathVariable String id, @Valid @RequestBody AcceptRideRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(new AcceptRideCommand(id, request.userId()));
  }

  @PutMapping("/{id}/wait")
  public CompletableFuture<Void> wait(
      @PathVariable String id, @Valid @RequestBody StartWaitingRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(new StartWaitingCommand(id, request.userId()));
  }

  @PutMapping("/{id}/pickup")
  public CompletableFuture<Void> pickup(
      @PathVariable String id, @Valid @RequestBody PickUpPassengerRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(new PickUpPassengerCommand(id, request.userId()));
  }

  @PutMapping("/{id}/finish")
  public CompletableFuture<Void> finish(
      @PathVariable String id, @Valid @RequestBody FinishRideRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(new FinishRideCommand(id, request.userId()));
  }

  @PutMapping("/{id}/cancel")
  public CompletableFuture<Void> cancel(
      @PathVariable String id, @Valid @RequestBody CancelRideRequest request) {
    // User ID should be read from a JWT token or similar
    return commandGateway.send(new CancelRideCommand(id, request.userId(), request.reason()));
  }
}
