package br.com.tanarua.domain.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categorias")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // Define para qual órgão a ocorrência vai automaticamente (null = vai para triagem)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orgao_padrao_id")
    private Orgao orgaoPadrao;
}

