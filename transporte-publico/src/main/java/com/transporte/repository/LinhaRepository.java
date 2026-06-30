package com.transporte.repository;

import com.transporte.model.Linha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LinhaRepository extends JpaRepository<Linha, Long> {
    Optional<Linha> findByNumero(String numero);
    List<Linha> findByAtiva(boolean ativa);
    boolean existsByNumero(String numero);
}
