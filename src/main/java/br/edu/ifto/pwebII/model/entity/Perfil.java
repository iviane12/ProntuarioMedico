package br.edu.ifto.pwebII.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// Avisa ao JPA que esta classe é uma entidade e deve virar uma tabela no banco de dados.
@Entity
public class Perfil {

    //Cria a tabela perfil com auto-incrementável (primária)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Garata que não tenha perfil duplicados no atributo nome
    @Column(nullable = false, unique = true, length = 30)
    private String nome;

    //Relacionamento Muitos-para-muitos onde o lado fraco é o perfis
    @ManyToMany(mappedBy = "perfis")
    private List<Usuario> usuarios = new ArrayList<>();

    public Perfil() {}

    public Perfil(String nome) {
        this.nome = nome;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public List<Usuario> getUsuarios() { return usuarios; }
    public void setUsuarios(List<Usuario> usuarios) { this.usuarios = usuarios; }
}