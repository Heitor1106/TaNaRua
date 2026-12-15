package br.com.tanarua.repository;

import br.com.tanarua.domain.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    @Query("SELECT c FROM Categoria c LEFT JOIN FETCH c.orgaoPadrao ORDER BY c.id ASC")
    List<Categoria> findAllComOrgaoOrderByIdAsc();
}