package com.transporte.service;

import com.transporte.dto.LinhaDTO;
import com.transporte.exception.ResourceNotFoundException;
import com.transporte.model.Linha;
import com.transporte.repository.LinhaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LinhaService {

    private final LinhaRepository linhaRepository;

    public List<LinhaDTO> listarTodas() {
        return linhaRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<LinhaDTO> listarAtivas() {
        return linhaRepository.findByAtiva(true)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public LinhaDTO buscarPorId(Long id) {
        Linha linha = linhaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + id));
        return toDTO(linha);
    }

    public LinhaDTO criar(LinhaDTO dto) {
        if (linhaRepository.existsByNumero(dto.getNumero())) {
            throw new IllegalArgumentException("Já existe uma linha com o número: " + dto.getNumero());
        }
        Linha linha = toEntity(dto);
        return toDTO(linhaRepository.save(linha));
    }

    public LinhaDTO atualizar(Long id, LinhaDTO dto) {
        Linha linha = linhaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + id));

        if (!linha.getNumero().equals(dto.getNumero()) && linhaRepository.existsByNumero(dto.getNumero())) {
            throw new IllegalArgumentException("Já existe uma linha com o número: " + dto.getNumero());
        }

        linha.setNumero(dto.getNumero());
        linha.setNome(dto.getNome());
        linha.setOrigem(dto.getOrigem());
        linha.setDestino(dto.getDestino());
        linha.setAtiva(dto.isAtiva());
        return toDTO(linhaRepository.save(linha));
    }

    public void deletar(Long id) {
        if (!linhaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Linha não encontrada com id: " + id);
        }
        linhaRepository.deleteById(id);
    }

    public LinhaDTO toDTO(Linha linha) {
        return LinhaDTO.builder()
                .id(linha.getId())
                .numero(linha.getNumero())
                .nome(linha.getNome())
                .origem(linha.getOrigem())
                .destino(linha.getDestino())
                .ativa(linha.isAtiva())
                .build();
    }

    public Linha toEntity(LinhaDTO dto) {
        return Linha.builder()
                .numero(dto.getNumero())
                .nome(dto.getNome())
                .origem(dto.getOrigem())
                .destino(dto.getDestino())
                .ativa(dto.isAtiva())
                .build();
    }
}
