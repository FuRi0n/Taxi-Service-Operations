package org.cloudpay.taxiserviceoperations.ride.projection.mapper;

import org.cloudpay.taxiserviceoperations.ride.projection.RideSummary;
import org.cloudpay.taxiserviceoperations.ride.query.dto.RideSummaryView;
import org.mapstruct.Mapper;

@Mapper
public interface RideSummaryMapper {

  RideSummaryView toDto(RideSummary rideSummary);
}
