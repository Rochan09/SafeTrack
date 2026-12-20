package com.safetrack.service;

import com.safetrack.dto.request.CreateCorrectiveActionRequest;
import com.safetrack.dto.request.UpdateCorrectiveActionRequest;
import com.safetrack.dto.response.CorrectiveActionResponse;

import java.util.List;

public interface CorrectiveActionService {

    CorrectiveActionResponse createAction(CreateCorrectiveActionRequest request);

    CorrectiveActionResponse getActionById(Long id);

    List<CorrectiveActionResponse> getActionsByIncident(Long incidentId);

    List<CorrectiveActionResponse> getMyActions();

    CorrectiveActionResponse updateAction(Long id, UpdateCorrectiveActionRequest request);

    CorrectiveActionResponse completeAction(Long id);

    void deleteAction(Long id);
}
