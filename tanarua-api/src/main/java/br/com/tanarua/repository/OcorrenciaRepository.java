package br.com.tanarua.repository;

import br.com.tanarua.domain.entity.Ocorrencia;
import br.com.tanarua.domain.enums.StatusOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {
    boolean existsByProtocolo(String protocolo);
    List<Ocorrencia> findAllByOrderByCriadoEmDesc();
    List<Ocorrencia> findByCategoriaIdOrderByCriadoEmDesc(Long categoriaId);
    List<Ocorrencia> findByCidadaoIdOrderByCriadoEmDesc(Long cidadaoId);
    List<Ocorrencia> findByCidadaoIdAndStatusInOrderByCriadoEmDesc(Long cidadaoId, Collection<StatusOcorrencia> statuses);
    List<Ocorrencia> findByOrgaoResponsavelIdOrderByCriadoEmDesc(Long orgaoId);

}
