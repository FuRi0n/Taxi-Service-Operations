package org.cloudpay.taxiserviceoperations.ride.aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import org.cloudpay.taxiserviceoperations.ride.command.AcceptRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.CancelRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.CreateRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.FinishRideCommand;
import org.cloudpay.taxiserviceoperations.ride.command.PickUpPassengerCommand;
import org.cloudpay.taxiserviceoperations.ride.command.StartWaitingCommand;
import org.cloudpay.taxiserviceoperations.ride.event.RideAcceptedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideCanceledEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideCreatedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideDrivingEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideFinishedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideWaitingEvent;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideTransitionException;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideUserException;
import org.springframework.lang.Nullable;

@Aggregate
@NoArgsConstructor
@Getter
public class Ride {

  @AggregateIdentifier private String id;
  private RideStatus status;
  private String passengerId;
  @Nullable private String driverId;
  @Nullable private String canceledBy;
  @Nullable private String cancelReason;

  @CommandHandler
  public Ride(CreateRideCommand command) {
    apply(new RideCreatedEvent(command.rideId(), command.passengerId()));
  }

  @CommandHandler
  public void on(AcceptRideCommand command) {
    if (status != RideStatus.PENDING) {
      throw new InvalidRideTransitionException("Can't accept ride. Ride is not pending");
    }
    apply(new RideAcceptedEvent(command.rideId(), command.driverId()));
  }

  @CommandHandler
  public void on(StartWaitingCommand command) {
    if (status != RideStatus.ACCEPTED) {
      throw new InvalidRideTransitionException("Can't start waiting. Ride is not accepted");
    }
    if (!Objects.equals(command.driverId(), driverId)) {
      throw new InvalidRideUserException("Can't start waiting. User is not the ride driver");
    }
    apply(new RideWaitingEvent(command.rideId(), command.driverId()));
  }

  @CommandHandler
  public void on(PickUpPassengerCommand command) {
    if (status != RideStatus.WAITING) {
      throw new InvalidRideTransitionException("Can't pick up passenger. Ride is not waiting");
    }
    if (!Objects.equals(command.driverId(), driverId)) {
      throw new InvalidRideUserException("Can't pick up passenger. User is not the ride driver");
    }
    apply(new RideDrivingEvent(command.rideId(), command.driverId()));
  }

  @CommandHandler
  public void on(FinishRideCommand command) {
    if (status != RideStatus.DRIVING) {
      throw new InvalidRideTransitionException("Can't finish ride. Ride is not driving");
    }
    if (!Objects.equals(command.driverId(), driverId)) {
      throw new InvalidRideUserException("Can't finish ride. User is not the ride driver");
    }
    apply(new RideFinishedEvent(command.rideId(), command.driverId()));
  }

  @CommandHandler
  public void on(CancelRideCommand command) {
    if (status == RideStatus.FINISHED || status == RideStatus.CANCELED) {
      throw new InvalidRideTransitionException("Can't cancel ride. Ride is already finished");
    }
    if (!Objects.equals(command.userId(), driverId)
        && !Objects.equals(command.userId(), passengerId)) {
      throw new InvalidRideUserException("Can't cancel ride. User is not driver or passenger");
    }
    apply(new RideCanceledEvent(command.rideId(), command.userId(), command.reason()));
  }

  @EventSourcingHandler
  protected void on(RideCreatedEvent event) {
    this.id = event.rideId();
    this.status = RideStatus.PENDING;
    this.passengerId = event.passengerId();
  }

  @EventSourcingHandler
  protected void on(RideAcceptedEvent event) {
    this.status = RideStatus.ACCEPTED;
    this.driverId = event.driverId();
  }

  @EventSourcingHandler
  protected void on(RideWaitingEvent event) {
    this.status = RideStatus.WAITING;
  }

  @EventSourcingHandler
  protected void on(RideDrivingEvent event) {
    this.status = RideStatus.DRIVING;
  }

  @EventSourcingHandler
  protected void on(RideFinishedEvent event) {
    this.status = RideStatus.FINISHED;
  }

  @EventSourcingHandler
  protected void on(RideCanceledEvent event) {
    this.status = RideStatus.CANCELED;
    this.canceledBy = event.userId();
    this.cancelReason = event.reason();
  }
}
