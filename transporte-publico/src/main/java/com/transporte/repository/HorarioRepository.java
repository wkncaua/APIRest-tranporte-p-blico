package com.transporte.repository;

import com.transporte.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    List<Horario> findByLinhaId(Long linhaId);
    List<Horario> findByDiaSemana(String diaSemana);
    List<Horario> findByLinhaIdAndDiaSemana(Long linhaId, String diaSemana);
}
