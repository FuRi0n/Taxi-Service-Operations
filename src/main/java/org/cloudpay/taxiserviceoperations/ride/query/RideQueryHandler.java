package org.cloudpay.taxiserviceoperations.ride.query;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.queryhandling.QueryHandler;
import org.cloudpay.taxiserviceoperations.ride.projection.RideSummaryJpaRepository;
import org.cloudpay.taxiserviceoperations.ride.projection.mapper.RideEventMapper;
import org.cloudpay.taxiserviceoperations.ride.projection.mapper.RideSummaryMapper;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideEventView;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideSummaryPageResponse;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RideQueryHandler {

  private final RideSummaryJpaRepository repository;
  private final EventStore eventStore;
  private final RideSummaryMapper rideSummaryMapper;
  private final RideEventMapper rideEventMapper;

  @QueryHandler
  public RideSummaryPageResponse handle(FindAllRidesPaginatedQuery query) {
    return new RideSummaryPageResponse(
        repository.findAll(query.pageable()).map(rideSummaryMapper::toDto));
  }

  @QueryHandler
  public List<RideEventView> handle(FindRideEventsByDateRangeQuery query) {
    return eventStore
        .readEvents(query.rideId())
        .filter(m -> !m.getTimestamp().isBefore(query.from()))
        .filter(m -> !m.getTimestamp().isAfter(query.to()))
        .asStream()
        .map(rideEventMapper::toDto)
        .toList();
  }
}
