package com.transporte.controller;

import com.transporte.dto.HorarioDTO;
import com.transporte.service.HorarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
@Tag(name = "Horários", description = "Gerenciamento de horários das linhas")
public class HorarioController {

    private final HorarioService horarioService;

    @GetMapping
    @Operation(summary = "Listar todos os horários")
    public ResponseEntity<List<HorarioDTO>> listarTodos() {
        return ResponseEntity.ok(horarioService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar horário por ID")
    public ResponseEntity<HorarioDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(horarioService.buscarPorId(id));
    }

    @GetMapping("/linha/{linhaId}")
    @Operation(summary = "Listar horários por linha")
    public ResponseEntity<List<HorarioDTO>> listarPorLinha(@PathVariable Long linhaId) {
        return ResponseEntity.ok(horarioService.listarPorLinha(linhaId));
    }

    @GetMapping("/dia/{diaSemana}")
    @Operation(summary = "Listar horários por dia da semana (ex: SEG-SEX, SAB, DOM)")
    public ResponseEntity<List<HorarioDTO>> listarPorDia(@PathVariable String diaSemana) {
        return ResponseEntity.ok(horarioService.listarPorDia(diaSemana));
    }

    @PostMapping
    @Operation(summary = "Criar novo horário")
    public ResponseEntity<HorarioDTO> criar(@Valid @RequestBody HorarioDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(horarioService.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar horário")
    public ResponseEntity<HorarioDTO> atualizar(@PathVariable Long id, @Valid @RequestBody HorarioDTO dto) {
        return ResponseEntity.ok(horarioService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar horário")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        horarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
