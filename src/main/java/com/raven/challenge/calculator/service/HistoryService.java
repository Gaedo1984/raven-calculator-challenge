package com.raven.challenge.calculator.service;

import com.raven.challenge.calculator.dto.operation.OperationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

public interface HistoryService {
    Page<OperationResponse> getHistory(String username,
                                       Pageable pageable);

    OperationResponse getDetail(UUID id, String username);

    void deleteOperation(UUID id, String username);
}
