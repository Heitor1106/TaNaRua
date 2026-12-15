package br.com.tanarua.repository;

import br.com.tanarua.domain.entity.HistoricoOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoricoOcorrenciaRepository extends JpaRepository<HistoricoOcorrencia, Long> {
    List<HistoricoOcorrencia> findByOcorrenciaIdOrderByDataHoraAsc(Long ocorrenciaId);
}
