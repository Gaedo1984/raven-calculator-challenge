package com.raven.challenge.calculator.service.impl;

import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.entity.User;
import com.raven.challenge.calculator.mapper.OperationMapper;
import com.raven.challenge.calculator.repository.OperationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceImplTest {

    @Mock
    private OperationRepository operationRepository;

    @Mock
    private OperationMapper operationMapper;

    @InjectMocks
    private HistoryServiceImpl historyService;

    @Test
    void getHistory_ShouldReturnPageOfOperations() {
        // Given
        String username = "testuser";
        Pageable pageable = PageRequest.of(0, 10);
        Operation operation = new Operation();
        Page<Operation> page = new PageImpl<>(Collections.singletonList(operation));
        OperationResponse operationResponse = new OperationResponse(
                UUID.randomUUID(), "ADDITION", BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(11), "timestamp", "userId"
        );

        when(operationRepository.findByUserUsername(username, pageable)).thenReturn(page);
        when(operationMapper.toResponse(operation)).thenReturn(operationResponse);

        // When
        Page<OperationResponse> result = historyService.getHistory(username, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(operationResponse, result.getContent().get(0));
        verify(operationRepository).findByUserUsername(username, pageable);
    }

    @Test
    void getDetail_ShouldReturnOperationDetail_WhenUserIsOwner() {
        // Given
        String username = "testuser";
        UUID operationId = UUID.randomUUID();
        User user = new User();
        user.setUsername(username);
        Operation operation = new Operation();
        operation.setUser(user);
        OperationResponse operationResponse = new OperationResponse(
                operationId, "ADDITION", BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(11), "timestamp", "userId"
        );

        when(operationRepository.findById(operationId)).thenReturn(operation);
        when(operationMapper.toResponse(operation)).thenReturn(operationResponse);

        // When
        OperationResponse result = historyService.getDetail(operationId, username);

        // Then
        assertNotNull(result);
        assertEquals(operationResponse, result);
        verify(operationRepository).findById(operationId);
    }

    @Test
    void getDetail_ShouldThrowException_WhenOperationNotFound() {
        // Given
        String username = "testuser";
        UUID operationId = UUID.randomUUID();

        when(operationRepository.findById(operationId)).thenReturn(null);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            historyService.getDetail(operationId, username)
        );
        assertEquals("Operacion no encontrada", exception.getMessage());
    }

    @Test
    void getDetail_ShouldThrowException_WhenUserIsNotOwner() {
        // Given
        String username = "testuser";
        String otherUser = "otheruser";
        UUID operationId = UUID.randomUUID();
        User user = new User();
        user.setUsername(otherUser);
        Operation operation = new Operation();
        operation.setUser(user);

        when(operationRepository.findById(operationId)).thenReturn(operation);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            historyService.getDetail(operationId, username)
        );
        assertEquals("Access denied", exception.getMessage());
    }

    @Test
    void deleteOperation_ShouldDelete_WhenUserIsOwner() {
        // Given
        String username = "testuser";
        UUID operationId = UUID.randomUUID();
        User user = new User();
        user.setUsername(username);
        Operation operation = new Operation();
        operation.setUser(user);

        when(operationRepository.findById(operationId)).thenReturn(operation);

        // When
        historyService.deleteOperation(operationId, username);

        // Then
        verify(operationRepository).delete(operation);
    }

    @Test
    void deleteOperation_ShouldThrowException_WhenOperationNotFound() {
        // Given
        String username = "testuser";
        UUID operationId = UUID.randomUUID();

        when(operationRepository.findById(operationId)).thenReturn(null);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            historyService.deleteOperation(operationId, username)
        );
        assertEquals("Operacion no encontrada", exception.getMessage());
    }

    @Test
    void deleteOperation_ShouldThrowException_WhenUserIsNotOwner() {
        // Given
        String username = "testuser";
        String otherUser = "otheruser";
        UUID operationId = UUID.randomUUID();
        User user = new User();
        user.setUsername(otherUser);
        Operation operation = new Operation();
        operation.setUser(user);

        when(operationRepository.findById(operationId)).thenReturn(operation);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            historyService.deleteOperation(operationId, username)
        );
        assertEquals("Access denied", exception.getMessage());
    }
}
