package com.transporte.service;

import com.transporte.dto.OnibusDTO;
import com.transporte.exception.ResourceNotFoundException;
import com.transporte.model.Linha;
import com.transporte.model.Onibus;
import com.transporte.repository.LinhaRepository;
import com.transporte.repository.OnibusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OnibusService {

    private final OnibusRepository onibusRepository;
    private final LinhaRepository linhaRepository;

    public List<OnibusDTO> listarTodos() {
        return onibusRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<OnibusDTO> listarPorLinha(Long linhaId) {
        return onibusRepository.findByLinhaId(linhaId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public OnibusDTO buscarPorId(Long id) {
        Onibus onibus = onibusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ônibus não encontrado com id: " + id));
        return toDTO(onibus);
    }

    public OnibusDTO criar(OnibusDTO dto) {
        if (onibusRepository.existsByPlaca(dto.getPlaca())) {
            throw new IllegalArgumentException("Já existe um ônibus com a placa: " + dto.getPlaca());
        }
        Linha linha = null;
        if (dto.getLinhaId() != null) {
            linha = linhaRepository.findById(dto.getLinhaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + dto.getLinhaId()));
        }
        Onibus onibus = toEntity(dto, linha);
        return toDTO(onibusRepository.save(onibus));
    }

    public OnibusDTO atualizar(Long id, OnibusDTO dto) {
        Onibus onibus = onibusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ônibus não encontrado com id: " + id));

        if (!onibus.getPlaca().equals(dto.getPlaca()) && onibusRepository.existsByPlaca(dto.getPlaca())) {
            throw new IllegalArgumentException("Já existe um ônibus com a placa: " + dto.getPlaca());
        }

        Linha linha = null;
        if (dto.getLinhaId() != null) {
            linha = linhaRepository.findById(dto.getLinhaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + dto.getLinhaId()));
        }

        onibus.setPlaca(dto.getPlaca());
        onibus.setCapacidade(dto.getCapacidade());
        onibus.setModelo(dto.getModelo());
        onibus.setAnoFabricacao(dto.getAnoFabricacao());
        onibus.setAtivo(dto.isAtivo());
        onibus.setLinha(linha);
        return toDTO(onibusRepository.save(onibus));
    }

    public void deletar(Long id) {
        if (!onibusRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ônibus não encontrado com id: " + id);
        }
        onibusRepository.deleteById(id);
    }

    public OnibusDTO toDTO(Onibus onibus) {
        return OnibusDTO.builder()
                .id(onibus.getId())
                .placa(onibus.getPlaca())
                .capacidade(onibus.getCapacidade())
                .modelo(onibus.getModelo())
                .anoFabricacao(onibus.getAnoFabricacao())
                .ativo(onibus.isAtivo())
                .linhaId(onibus.getLinha() != null ? onibus.getLinha().getId() : null)
                .linhaNome(onibus.getLinha() != null ? onibus.getLinha().getNome() : null)
                .build();
    }

    public Onibus toEntity(OnibusDTO dto, Linha linha) {
        return Onibus.builder()
                .placa(dto.getPlaca())
                .capacidade(dto.getCapacidade())
                .modelo(dto.getModelo())
                .anoFabricacao(dto.getAnoFabricacao())
                .ativo(dto.isAtivo())
                .linha(linha)
                .build();
    }
}
