package com.safetrack.service;

import com.safetrack.dto.request.CreateObservationRequest;
import com.safetrack.dto.response.ObservationResponse;

import java.util.List;

public interface ObservationService {

    ObservationResponse createObservation(CreateObservationRequest request);

    ObservationResponse getObservationById(Long id);

    List<ObservationResponse> getAllObservations();

    List<ObservationResponse> getObservationsByCurrentUser();

    void deleteObservation(Long id);
}
