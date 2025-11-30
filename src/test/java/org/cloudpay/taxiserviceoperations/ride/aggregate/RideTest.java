package org.cloudpay.taxiserviceoperations.ride.aggregate;

import java.util.List;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.cloudpay.taxiserviceoperations.ride.command.*;
import org.cloudpay.taxiserviceoperations.ride.event.*;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideTransitionException;
import org.cloudpay.taxiserviceoperations.ride.exception.InvalidRideUserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.ValueSource;

class RideTest {

  private FixtureConfiguration<Ride> fixture;

  private static final String RIDE_ID = "ride";
  private static final String PASSENGER_ID = "passenger";
  private static final String DRIVER_ID = "driver";
  private static final String OTHER_USER = "other";

  private static final List<Object> INVALID_TRANSITIONS_FROM_PENDING =
      List.of(
          new StartWaitingCommand(RIDE_ID, DRIVER_ID),
          new PickUpPassengerCommand(RIDE_ID, DRIVER_ID),
          new FinishRideCommand(RIDE_ID, DRIVER_ID));
  private static final List<Object> INVALID_TRANSITIONS_FROM_ACCEPTED =
      List.of(
          new AcceptRideCommand(RIDE_ID, DRIVER_ID),
          new PickUpPassengerCommand(RIDE_ID, DRIVER_ID),
          new FinishRideCommand(RIDE_ID, DRIVER_ID));
  private static final List<Object> INVALID_TRANSITIONS_FROM_WAITING =
      List.of(
          new AcceptRideCommand(RIDE_ID, DRIVER_ID),
          new StartWaitingCommand(RIDE_ID, DRIVER_ID),
          new FinishRideCommand(RIDE_ID, DRIVER_ID));
  private static final List<Object> INVALID_TRANSITIONS_FROM_DRIVING =
      List.of(
          new AcceptRideCommand(RIDE_ID, DRIVER_ID),
          new StartWaitingCommand(RIDE_ID, DRIVER_ID),
          new PickUpPassengerCommand(RIDE_ID, DRIVER_ID));
  private static final List<Object> ALL_TRANSITIONS =
      List.of(
          new AcceptRideCommand(RIDE_ID, DRIVER_ID),
          new StartWaitingCommand(RIDE_ID, DRIVER_ID),
          new PickUpPassengerCommand(RIDE_ID, DRIVER_ID),
          new FinishRideCommand(RIDE_ID, DRIVER_ID),
          new CancelRideCommand(RIDE_ID, DRIVER_ID, "driver-cancel"));

  @BeforeEach
  void setUp() {
    fixture = new AggregateTestFixture<>(Ride.class);
  }

  @Test
  @DisplayName("Create ride emits RideCreatedEvent")
  void createRide() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateRideCommand(RIDE_ID, PASSENGER_ID))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideCreatedEvent(RIDE_ID, PASSENGER_ID));
  }

  @Test
  @DisplayName("Accept on PENDING emits RideAcceptedEvent")
  void acceptRideFromPending() {
    fixture
        .given(new RideCreatedEvent(RIDE_ID, PASSENGER_ID))
        .when(new AcceptRideCommand(RIDE_ID, DRIVER_ID))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideAcceptedEvent(RIDE_ID, DRIVER_ID));
  }

  @ParameterizedTest
  @FieldSource("INVALID_TRANSITIONS_FROM_PENDING")
  @DisplayName("Invalid commands on PENDING ride are rejected")
  void rejectCommandsOnCreatedRide(Object command) {
    fixture
        .given(new RideCreatedEvent(RIDE_ID, PASSENGER_ID))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }

  @Test
  @DisplayName("Start waiting by driver after ACCEPTED emits RideWaitingEvent")
  void startWaitingByDriver() {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID), new RideAcceptedEvent(RIDE_ID, DRIVER_ID))
        .when(new StartWaitingCommand(RIDE_ID, DRIVER_ID))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideWaitingEvent(RIDE_ID, DRIVER_ID));
  }

  @ParameterizedTest
  @ValueSource(strings = {PASSENGER_ID, OTHER_USER})
  @DisplayName("Start waiting by non-driver is rejected")
  void startWaitingByNonDriver(String userId) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID), new RideAcceptedEvent(RIDE_ID, DRIVER_ID))
        .when(new StartWaitingCommand(RIDE_ID, userId))
        .expectException(InvalidRideUserException.class);
  }

  @ParameterizedTest
  @FieldSource("INVALID_TRANSITIONS_FROM_ACCEPTED")
  @DisplayName("Invalid commands on PENDING ride are rejected")
  void rejectCommandsOnAcceptedRide(Object command) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID), new RideAcceptedEvent(RIDE_ID, DRIVER_ID))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }

  @Test
  @DisplayName("Pick up passenger by driver after WAITING emits RideDrivingEvent")
  void pickUpPassenger() {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID))
        .when(new PickUpPassengerCommand(RIDE_ID, DRIVER_ID))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideDrivingEvent(RIDE_ID, DRIVER_ID));
  }

  @ParameterizedTest
  @ValueSource(strings = {PASSENGER_ID, OTHER_USER})
  @DisplayName("Pick up passenger by non-driver is rejected")
  void pickUpPassengerByNonDriver(String userId) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID))
        .when(new PickUpPassengerCommand(RIDE_ID, userId))
        .expectException(InvalidRideUserException.class);
  }

  @ParameterizedTest
  @FieldSource("INVALID_TRANSITIONS_FROM_WAITING")
  @DisplayName("Invalid commands on WAITING ride are rejected")
  void rejectCommandsOnWaitingRide(Object command) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }

  @Test
  @DisplayName("Finish ride by driver after DRIVING emits RideFinishedEvent")
  void finishRide() {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID),
            new RideDrivingEvent(RIDE_ID, DRIVER_ID))
        .when(new FinishRideCommand(RIDE_ID, DRIVER_ID))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideFinishedEvent(RIDE_ID, DRIVER_ID));
  }

  @ParameterizedTest
  @ValueSource(strings = {PASSENGER_ID, OTHER_USER})
  @DisplayName("Finish ride by non-driver is rejected")
  void finishRideByNonDriver(String userId) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID),
            new RideDrivingEvent(RIDE_ID, DRIVER_ID))
        .when(new FinishRideCommand(RIDE_ID, userId))
        .expectException(InvalidRideUserException.class);
  }

  @ParameterizedTest
  @FieldSource("INVALID_TRANSITIONS_FROM_DRIVING")
  @DisplayName("Invalid commands on DRIVING ride are rejected")
  void rejectCommandsOnDrivingRide(Object command) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID),
            new RideDrivingEvent(RIDE_ID, DRIVER_ID))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {DRIVER_ID, PASSENGER_ID})
  @DisplayName("Cancel by driver or passenger before finish emits RideCanceledEvent")
  void cancelByDriver(String userId) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID), new RideAcceptedEvent(RIDE_ID, DRIVER_ID))
        .when(new CancelRideCommand(RIDE_ID, userId, "user-cancel"))
        .expectSuccessfulHandlerExecution()
        .expectEvents(new RideCanceledEvent(RIDE_ID, userId, "user-cancel"));
  }

  @Test
  @DisplayName("Cancel by non participant is rejected")
  void cancelByNonParticipant() {
    fixture
        .given(new RideCreatedEvent(RIDE_ID, PASSENGER_ID))
        .when(new CancelRideCommand(RIDE_ID, OTHER_USER, "nope"))
        .expectException(InvalidRideUserException.class);
  }

  @ParameterizedTest
  @FieldSource("ALL_TRANSITIONS")
  @DisplayName("Invalid commands on FINISHED ride are rejected")
  void rejectCommandsOnFinishedRide(Object command) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideAcceptedEvent(RIDE_ID, DRIVER_ID),
            new RideWaitingEvent(RIDE_ID, DRIVER_ID),
            new RideDrivingEvent(RIDE_ID, DRIVER_ID),
            new RideFinishedEvent(RIDE_ID, DRIVER_ID))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }

  @ParameterizedTest
  @FieldSource("ALL_TRANSITIONS")
  @DisplayName("Invalid commands on CANCELED ride are rejected")
  void rejectCommandsOnCanceledRide(Object command) {
    fixture
        .given(
            new RideCreatedEvent(RIDE_ID, PASSENGER_ID),
            new RideCanceledEvent(RIDE_ID, DRIVER_ID, "driver-cancel"))
        .when(command)
        .expectException(InvalidRideTransitionException.class);
  }
}
