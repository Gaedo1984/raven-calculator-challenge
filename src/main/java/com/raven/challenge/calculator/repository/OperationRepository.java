package com.raven.challenge.calculator.repository;

import com.raven.challenge.calculator.entity.Operation;
import com.raven.challenge.calculator.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OperationRepository extends JpaRepository<Operation, Long> {

    /**
     * Permite obtener el historial de operaciones de un usuario específico.
     */
    Page<Operation> findByUserUsername(String username, Pageable pageable);

    Operation findById(UUID id);
}
