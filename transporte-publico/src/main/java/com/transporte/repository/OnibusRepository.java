package com.transporte.repository;

import com.transporte.model.Onibus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OnibusRepository extends JpaRepository<Onibus, Long> {
    Optional<Onibus> findByPlaca(String placa);
    List<Onibus> findByLinhaId(Long linhaId);
    List<Onibus> findByAtivo(boolean ativo);
    boolean existsByPlaca(String placa);
}
