package org.cloudpay.taxiserviceoperations.ride.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideEventView;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideSummaryView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase
class QueryControllerIntegrationTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  private static final String PASSENGER_ID = "passenger";
  private static final String DRIVER_ID = "driver";

  private RideTestClient rideTestClient;

  @BeforeEach
  void setUp() {
    rideTestClient = new RideTestClient(mockMvc, objectMapper);
  }

  @Test
  @DisplayName("GET /rides returns paged ride summaries with correct statuses")
  void getAllRides_returnsPagedSummaries() throws Exception {
    String ride1 = rideTestClient.createRide(PASSENGER_ID);
    String ride2 = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(ride2, DRIVER_ID).andExpect(status().isOk());

    var summary1 = findRideSummary(ride1);
    var summary2 = findRideSummary(ride2);

    assertThat(summary1.status()).isEqualTo("PENDING");
    assertThat(summary2.status()).isEqualTo("ACCEPTED");
  }

  @Test
  @DisplayName("GET /rides/{id} returns chronological events within date range")
  void getRideEvents_byDateRange_returnsChronologicalEvents() throws Exception {
    var from = Instant.now();
    var rideId = rideTestClient.createRide(PASSENGER_ID);

    rideTestClient.acceptRide(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.startWaiting(rideId, DRIVER_ID).andExpect(status().isOk());
    var middle = Instant.now();
    rideTestClient.pickupPassenger(rideId, DRIVER_ID).andExpect(status().isOk());
    rideTestClient.finishRide(rideId, DRIVER_ID).andExpect(status().isOk());
    var to = Instant.now();

    var events = getOrderedRideEvets(rideId, from, to);
    var types = events.stream().map(RideEventView::type).toList();
    // Expect the full lifecycle events in order
    assertThat(types)
        .containsExactly(
            "RideCreatedEvent",
            "RideAcceptedEvent",
            "RideWaitingEvent",
            "RideDrivingEvent",
            "RideFinishedEvent");

    events = getOrderedRideEvets(rideId, from, middle);
    types = events.stream().map(RideEventView::type).toList();
    // Expect the first half of events in order
    assertThat(types).containsExactly("RideCreatedEvent", "RideAcceptedEvent", "RideWaitingEvent");

    events = getOrderedRideEvets(rideId, middle, to);
    types = events.stream().map(RideEventView::type).toList();
    // Expect the second half of events in order
    assertThat(types).containsExactly("RideDrivingEvent", "RideFinishedEvent");
  }

  private List<RideEventView> getOrderedRideEvets(String rideId, Instant from, Instant to)
      throws Exception {
    var mvcResult =
        mockMvc
            .perform(
                get("/rides/{id}", rideId)
                    .param("from", from.toString())
                    .param("to", to.toString()))
            .andExpect(request().asyncStarted())
            .andReturn();

    var body =
        mockMvc
            .perform(asyncDispatch(mvcResult))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    return objectMapper.readValue(body, new TypeReference<>() {});
  }

  // Helpers
  private RideSummaryView findRideSummary(String rideId) throws Exception {
    var page = getAllRidesPage();
    return page.getContent().stream()
        .filter(rideSummaryView -> rideSummaryView.rideId().equals(rideId))
        .findAny()
        .orElseThrow();
  }

  private PageResponse<RideSummaryView> getAllRidesPage() throws Exception {
    var mvcResult =
        mockMvc
            .perform(get("/rides").param("page", "0").param("size", "10"))
            .andExpect(request().asyncStarted())
            .andReturn();
    String body =
        mockMvc
            .perform(asyncDispatch(mvcResult))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return objectMapper.readValue(body, new TypeReference<>() {});
  }

  private static class PageResponse<T> extends PageImpl<T> {
    @JsonCreator
    public PageResponse(List<T> content) {
      super(content);
    }
  }
}
