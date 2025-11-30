package org.cloudpay.taxiserviceoperations.ride.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@RequiredArgsConstructor
public class RideTestClient {

  private final MockMvc mockMvc;
  private final ObjectMapper objectMapper;

  public String createRide(String userId) throws Exception {
    var mvcResult =
        mockMvc
            .perform(
                post("/rides")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("userId", userId))))
            .andExpect(request().asyncStarted())
            .andReturn();

    return mockMvc
        .perform(asyncDispatch(mvcResult))
        .andExpect(status().isCreated())
        .andReturn()
        .getResponse()
        .getContentAsString();
  }

  public ResultActions acceptRide(String id, String userId) throws Exception {
    return sendCommand(put("/rides/{id}/accept", id), Map.of("userId", userId));
  }

  public ResultActions startWaiting(String id, String userId) throws Exception {
    return sendCommand(put("/rides/{id}/wait", id), Map.of("userId", userId));
  }

  public ResultActions pickupPassenger(String id, String userId) throws Exception {
    return sendCommand(put("/rides/{id}/pickup", id), Map.of("userId", userId));
  }

  public ResultActions finishRide(String id, String userId) throws Exception {
    return sendCommand(put("/rides/{id}/finish", id), Map.of("userId", userId));
  }

  public ResultActions cancelRide(String id, String userId, String reason) throws Exception {
    return sendCommand(put("/rides/{id}/cancel", id), Map.of("userId", userId, "reason", reason));
  }

  private ResultActions sendCommand(
      org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder,
      Object body)
      throws Exception {
    MvcResult mvcResult =
        mockMvc
            .perform(
                builder
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(body)))
            .andExpect(request().asyncStarted())
            .andReturn();
    return mockMvc.perform(asyncDispatch(mvcResult));
  }
}
