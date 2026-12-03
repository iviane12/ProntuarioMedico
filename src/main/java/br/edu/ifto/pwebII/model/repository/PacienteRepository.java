package br.edu.ifto.pwebII.model.repository;

import br.edu.ifto.pwebII.model.entity.Paciente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class PacienteRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(Paciente paciente) {
        em.persist(paciente);
    }

    public Paciente buscar(Long id) {
        return em.find(Paciente.class, id);
    }

    public Paciente buscarPorUsuario(String login) {
        List<Paciente> lista = em.createQuery("from Paciente p where p.usuario.usuario = :login", Paciente.class)
                .setParameter("login", login)
                .getResultList();
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<Paciente> listar() {
        Query query = em.createQuery("from Paciente");
        return query.getResultList();
    }

    public void update(Paciente paciente) {
        em.merge(paciente);
    }

    public void remove(Long id) {
        Paciente p = em.find(Paciente.class, id);
        em.remove(p);
    }
}