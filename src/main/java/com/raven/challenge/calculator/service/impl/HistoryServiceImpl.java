package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.mapper.OperationMapper;
import com.raven.challenge.calculator.repository.OperationRepository;
import com.raven.challenge.calculator.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HistoryServiceImpl implements HistoryService {

    private final OperationRepository operationRepository;
    private final OperationMapper operationMapper;

    public Page<OperationResponse> getHistory(String username,
                                              Pageable pageable) {
        return operationRepository.findByUserUsername(username, pageable)
                .map(operationMapper::toResponse);
    }

    public OperationResponse getDetail(UUID id, String username) {
        Operation op = operationRepository.findById(id);

        if(op == null){
            throw new RuntimeException("Operacion no encontrada");
        }

        if (!op.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        return operationMapper.toResponse(op);
    }

    public void deleteOperation(UUID id, String username) {
        Operation op = operationRepository.findById(id);

        if(op == null){
            throw new RuntimeException("Operacion no encontrada");
        }
        if (!op.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        operationRepository.delete(op);
    }
}
