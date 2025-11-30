package org.cloudpay.taxiserviceoperations.ride.projection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RideSummaryJpaRepository extends JpaRepository<RideSummary, String> {

  Page<RideSummary> findAll(Pageable pageable);
}
