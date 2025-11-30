package org.cloudpay.taxiserviceoperations;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class TaxiServiceOperationsApplication {

  static void main(String[] args) {
    SpringApplication.run(TaxiServiceOperationsApplication.class, args);
  }
}
