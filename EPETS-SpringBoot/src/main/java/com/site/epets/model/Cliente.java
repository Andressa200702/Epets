package com.site.epets.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 100)
    private String senha;

    @Column(unique = true, length = 14)
    private String cpf;

    @Column(length = 20)
    private String celular;

    @Column(length = 9)
    private String cep;

    @Column(length = 150)
    private String rua;

    @Column(length = 10)
    private String numero;

    @Column(length = 80)
    private String complemento;

    @Column(length = 80)
    private String bairro;

    @Column(length = 80)
    private String cidade;

    @Column(length = 2)
    private String uf;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    public Cliente(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senha = senhaHash;
    }

    @PrePersist
    private void aoCriar() {
        if (criadoEm == null) criadoEm = LocalDateTime.now();
    }
}
