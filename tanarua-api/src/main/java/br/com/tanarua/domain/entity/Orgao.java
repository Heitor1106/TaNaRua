package br.com.tanarua.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "orgaos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Orgao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(nullable = false, unique = true, length = 20)
    private String sigla;

    @Builder.Default
    @Column(nullable = false)
    private Boolean ativo = true;
}