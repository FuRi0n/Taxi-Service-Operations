package org.cloudpay.taxiserviceoperations.ride.controller;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.cloudpay.taxiserviceoperations.ride.query.FindAllRidesPaginatedQuery;
import org.cloudpay.taxiserviceoperations.ride.query.FindRideEventsByDateRangeQuery;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideEventView;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideSummaryPageResponse;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideSummaryView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rides")
public class QueryController {

  private final QueryGateway queryGateway;

  @GetMapping
  public CompletableFuture<Page<RideSummaryView>> getAllRides(Pageable pageable) {
    return queryGateway
        .query(
            new FindAllRidesPaginatedQuery(pageable),
            ResponseTypes.instanceOf(RideSummaryPageResponse.class))
        .thenApply(RideSummaryPageResponse::page);
  }

  @GetMapping("/{rideId}")
  public CompletableFuture<List<RideEventView>> getRideEvents(
      @PathVariable String rideId,
      @RequestParam("from") Instant from,
      @RequestParam("to") Instant to) {
    return queryGateway.query(
        new FindRideEventsByDateRangeQuery(rideId, from, to),
        ResponseTypes.multipleInstancesOf(RideEventView.class));
  }
}
