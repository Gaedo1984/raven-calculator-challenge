package com.raven.challenge.calculator.controller;

import com.raven.challenge.calculator.dto.operation.OperationResponse;
import com.raven.challenge.calculator.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
@Tag(name = "Historial", description = "Gestión de operaciones guardadas")
@SecurityRequirement(name = "Bearer Authentication")
public class HistoryController {

    private final HistoryService historyService;

    @Operation(summary = "Listado paginado",
            description = "Retorna el historial del usuario con soporte para page, size y sort")
    @GetMapping
    public ResponseEntity<Page<OperationResponse>> getHistory(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "timestamp",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            Authentication auth) {

        return ResponseEntity.ok(historyService.getHistory(auth.getName(), pageable));
    }
    @Operation(summary = "Trae registro por ID", description = "Trae un registro de la tabla filtrando por ID de la operación")
    @ApiResponse(responseCode = "200", description = "Mensaje: Registro borrado")
    @GetMapping("/{id}")
    public ResponseEntity<OperationResponse> getDetail(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(historyService.getDetail(id, auth.getName()));
    }
    @Operation(summary = "Eliminar operación", description = "Borra físicamente un registro del historial")
    @ApiResponse(responseCode = "200", description = "Mensaje: Registro borrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable UUID id, Authentication auth) {
        historyService.deleteOperation(id, auth.getName());
        return ResponseEntity.ok(Map.of("message", "Registro borrado"));
    }
}
