package org.cloudpay.taxiserviceoperations.ride.aggregate;

public enum RideStatus {
  PENDING, // Ride created
  ACCEPTED, // Driver on the way
  WAITING, // Driver arrived
  DRIVING, // Passenger picked up
  CANCELED, // Ride canceled
  FINISHED // Ride completed
}
