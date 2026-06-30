package com.transporte.controller;

import com.transporte.dto.LinhaDTO;
import com.transporte.service.LinhaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/linhas")
@RequiredArgsConstructor
@Tag(name = "Linhas", description = "Gerenciamento de linhas de transporte público")
public class LinhaController {

    private final LinhaService linhaService;

    @GetMapping
    @Operation(summary = "Listar todas as linhas")
    public ResponseEntity<List<LinhaDTO>> listarTodas() {
        return ResponseEntity.ok(linhaService.listarTodas());
    }

    @GetMapping("/ativas")
    @Operation(summary = "Listar apenas linhas ativas")
    public ResponseEntity<List<LinhaDTO>> listarAtivas() {
        return ResponseEntity.ok(linhaService.listarAtivas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar linha por ID")
    public ResponseEntity<LinhaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(linhaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova linha")
    public ResponseEntity<LinhaDTO> criar(@Valid @RequestBody LinhaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(linhaService.criar(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar linha")
    public ResponseEntity<LinhaDTO> atualizar(@PathVariable Long id, @Valid @RequestBody LinhaDTO dto) {
        return ResponseEntity.ok(linhaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar linha")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        linhaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
