package org.cloudpay.taxiserviceoperations.ride.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.cloudpay.taxiserviceoperations.ride.aggregate.RideStatus;

@Entity
@Data
@NoArgsConstructor
public class RideSummary {

  @Id private String rideId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private RideStatus status;

  @Column(nullable = false)
  @Version
  @Setter(AccessLevel.PROTECTED)
  private Long version;

  public RideSummary(String rideId, RideStatus status) {
    this.rideId = rideId;
    this.status = status;
  }
}
