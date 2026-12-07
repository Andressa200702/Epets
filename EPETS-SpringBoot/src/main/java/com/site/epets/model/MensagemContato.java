package com.site.epets.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensagem_contato")
@Getter
@NoArgsConstructor
public class MensagemContato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80)
    private String nomePet;

    @Column(length = 40)
    private String especie;

    @Column(length = 1000)
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime recebidaEm;

    public MensagemContato(String nomePet, String especie, String mensagem) {
        this.nomePet = nomePet;
        this.especie = especie;
        this.mensagem = mensagem;
        this.recebidaEm = LocalDateTime.now();
    }
}
