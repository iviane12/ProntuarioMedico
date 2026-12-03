package br.edu.ifto.pwebII.model.repository;

import br.edu.ifto.pwebII.model.entity.Consulta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class ConsultaRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(Consulta consulta) {
        em.persist(consulta);
    }

    public Consulta buscar(Long id) {
        return em.find(Consulta.class, id);
    }

    public List<Consulta> listar() {
        Query query = em.createQuery("from Consulta c order by c.data desc");
        return query.getResultList();
    }

    public List<Consulta> listarPorMedicoUsuario(String usuario) {
        Query query = em.createQuery("from Consulta c where c.medico.usuario.usuario = :usuario order by c.data desc");
        query.setParameter("usuario", usuario);
        return query.getResultList();
    }

    public List<Consulta> listarPorPacienteUsuario(String usuario) {
        Query query = em.createQuery("from Consulta c where c.paciente.usuario.usuario = :usuario order by c.data desc");
        query.setParameter("usuario", usuario);
        return query.getResultList();
    }

    public void remove(Long id) {
        Consulta c = em.find(Consulta.class, id);
        if (c != null) {
            em.remove(c);
        }
    }

    public void update(Consulta consulta) {
        em.merge(consulta);
    }
}