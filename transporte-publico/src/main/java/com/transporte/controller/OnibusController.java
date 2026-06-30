package com.transporte.controller;

import com.transporte.dto.OnibusDTO;
import com.transporte.service.OnibusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/onibus")
@RequiredArgsConstructor
@Tag(name = "Ônibus", description = "Gerenciamento de ônibus")
public class OnibusController {

    private final OnibusService onibusService;

    @GetMapping
    @Operation(summary = "Listar todos os ônibus")
    public ResponseEntity<List<OnibusDTO>> listarTodos() {
        return ResponseEntity.ok(onibusService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ônibus por ID")
    public ResponseEntity<OnibusDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(onibusService.buscarPorId(id));
    }

    @GetMapping("/linha/{linhaId}")
    @Operation(summary = "Listar ônibus por linha")
    public ResponseEntity<List<OnibusDTO>> listarPorLinha(@PathVariable Long linhaId) {
        return ResponseEntity.ok(onibusService.listarPorLinha(linhaId));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo ônibus")
    public ResponseEntity<OnibusDTO> criar(@Valid @RequestBody OnibusDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(onibusService.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar ônibus")
    public ResponseEntity<OnibusDTO> atualizar(@PathVariable Long id, @Valid @RequestBody OnibusDTO dto) {
        return ResponseEntity.ok(onibusService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar ônibus")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        onibusService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
