package org.cloudpay.taxiserviceoperations.ride.projection;

import lombok.RequiredArgsConstructor;
import org.axonframework.eventhandling.EventHandler;
import org.cloudpay.taxiserviceoperations.ride.aggregate.RideStatus;
import org.cloudpay.taxiserviceoperations.ride.event.RideAcceptedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideCanceledEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideCreatedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideDrivingEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideFinishedEvent;
import org.cloudpay.taxiserviceoperations.ride.event.RideWaitingEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideProjection {

  private final RideSummaryJpaRepository repository;

  @EventHandler
  public void on(RideCreatedEvent event) {
    repository.save(new RideSummary(event.rideId(), RideStatus.PENDING));
  }

  @EventHandler
  public void on(RideAcceptedEvent event) {
    upsertStatus(event.rideId(), RideStatus.ACCEPTED);
  }

  @EventHandler
  public void on(RideWaitingEvent event) {
    upsertStatus(event.rideId(), RideStatus.WAITING);
  }

  @EventHandler
  public void on(RideDrivingEvent event) {
    upsertStatus(event.rideId(), RideStatus.DRIVING);
  }

  @EventHandler
  public void on(RideFinishedEvent event) {
    upsertStatus(event.rideId(), RideStatus.FINISHED);
  }

  @EventHandler
  public void on(RideCanceledEvent event) {
    upsertStatus(event.rideId(), RideStatus.CANCELED);
  }

  private void upsertStatus(String rideId, RideStatus status) {
    RideSummary summary =
        repository
            .findById(rideId)
            .orElseThrow(() -> new IllegalArgumentException("Ride not found"));
    summary.setStatus(status);
    repository.save(summary);
  }
}
