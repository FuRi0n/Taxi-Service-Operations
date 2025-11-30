package org.cloudpay.taxiserviceoperations.ride.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class CommandControllerIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  private static final String PASSENGER_ID = "passenger";
  private static final String DRIVER_ID = "driver";
  private static final String OTHER_USER = "other";

  private RideTestClient rideTestClient;

  @BeforeEach
  void setUp() {
    rideTestClient = new RideTestClient(mockMvc, objectMapper);
  }

  @Test
  @DisplayName("Create ride returns a ride id")
  void createRide_returnsId() throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);
    assertThat(rideId).isNotBlank();
  }

  @Test
  @DisplayName("Happy path: accept → wait → pickup → finish")
  void happyPath() throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.startWaiting(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.pickupPassenger(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.finishRide(rideId, DRIVER_ID).andExpect(status().isOk());
  }

  @Test
  @DisplayName("Invalid transition: accepting an already accepted ride returns 400")
  void acceptTwice_badRequest() throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isBadRequest());
  }

  @ParameterizedTest
  @ValueSource(strings = {PASSENGER_ID, OTHER_USER})
  @DisplayName("Forbidden: start waiting by a non-driver returns 403")
  void startWaitingByNonDriver_forbidden(String userId) throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.startWaiting(rideId, userId).andExpect(status().isForbidden());
  }

  @Test
  @DisplayName("Cancel after finish is not allowed (400)")
  void cancelAfterFinish_badRequest() throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.startWaiting(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.pickupPassenger(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.finishRide(rideId, DRIVER_ID).andExpect(status().isOk());

    rideTestClient.cancelRide(rideId, PASSENGER_ID, "Too late").andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("Cancel by third party is forbidden (403)")
  void cancelByThirdParty_forbidden() throws Exception {
    String rideId = rideTestClient.createRide(PASSENGER_ID);
    rideTestClient.cancelRide(rideId, OTHER_USER, "Not me").andExpect(status().isForbidden());
  }
}
