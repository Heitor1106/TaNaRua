package br.com.tanarua.repository;

import br.com.tanarua.domain.entity.Orgao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrgaoRepository extends JpaRepository<Orgao, Long> {
    List<Orgao> findByAtivoTrueOrderBySiglaAsc();
}
