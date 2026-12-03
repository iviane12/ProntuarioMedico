package br.edu.ifto.pwebII.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

// Avisa ao JPA que esta classe é uma entidade e deve virar uma tabela no banco de dados.
@Entity
public class Usuario {

    //Cria a tabela usuario com auto-incrementável (primária)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Garanta que cada login seja único no atributo úsuario
    @Column(nullable = false, unique = true, length = 50)
    private String usuario;

    //Amazenar a senha criptografada
    @Column(nullable = false, length = 100)
    private String senha;

    private boolean ativo = true;


// Cria a tabela associativa 'usuario_perfil' ligando 'usuario_id' (esta classe) e 'perfil_id' (Perfil)
    @ManyToMany
    @JoinTable(name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "perfil_id"))
    private List<Perfil> perfis = new ArrayList<>();

    public Usuario() {
    }

    public Usuario(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }


    public void adicionarPerfil(Perfil perfil) {
        perfis.add(perfil);
        perfil.getUsuarios().add(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public List<Perfil> getPerfis() { return perfis; }
}