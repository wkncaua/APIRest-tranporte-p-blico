package com.transporte.service;

import com.transporte.dto.HorarioDTO;
import com.transporte.exception.ResourceNotFoundException;
import com.transporte.model.Horario;
import com.transporte.model.Linha;
import com.transporte.repository.HorarioRepository;
import com.transporte.repository.LinhaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final LinhaRepository linhaRepository;

    public List<HorarioDTO> listarTodos() {
        return horarioRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<HorarioDTO> listarPorLinha(Long linhaId) {
        return horarioRepository.findByLinhaId(linhaId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<HorarioDTO> listarPorDia(String diaSemana) {
        return horarioRepository.findByDiaSemana(diaSemana)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public HorarioDTO buscarPorId(Long id) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horário não encontrado com id: " + id));
        return toDTO(horario);
    }

    public HorarioDTO criar(HorarioDTO dto) {
        Linha linha = linhaRepository.findById(dto.getLinhaId())
                .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + dto.getLinhaId()));
        Horario horario = toEntity(dto, linha);
        return toDTO(horarioRepository.save(horario));
    }

    public HorarioDTO atualizar(Long id, HorarioDTO dto) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Horário não encontrado com id: " + id));
        Linha linha = linhaRepository.findById(dto.getLinhaId())
                .orElseThrow(() -> new ResourceNotFoundException("Linha não encontrada com id: " + dto.getLinhaId()));

        horario.setHorarioSaida(dto.getHorarioSaida());
        horario.setHorarioChegada(dto.getHorarioChegada());
        horario.setDiaSemana(dto.getDiaSemana());
        horario.setLinha(linha);
        return toDTO(horarioRepository.save(horario));
    }

    public void deletar(Long id) {
        if (!horarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Horário não encontrado com id: " + id);
        }
        horarioRepository.deleteById(id);
    }

    public HorarioDTO toDTO(Horario horario) {
        return HorarioDTO.builder()
                .id(horario.getId())
                .horarioSaida(horario.getHorarioSaida())
                .horarioChegada(horario.getHorarioChegada())
                .diaSemana(horario.getDiaSemana())
                .linhaId(horario.getLinha().getId())
                .linhaNome(horario.getLinha().getNome())
                .build();
    }

    public Horario toEntity(HorarioDTO dto, Linha linha) {
        return Horario.builder()
                .horarioSaida(dto.getHorarioSaida())
                .horarioChegada(dto.getHorarioChegada())
                .diaSemana(dto.getDiaSemana())
                .linha(linha)
                .build();
    }
}
