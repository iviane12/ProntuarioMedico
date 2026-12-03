package br.edu.ifto.pwebII.model.repository;

import br.edu.ifto.pwebII.model.entity.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findAllByOrderByAgendaDataAscAgendaHorarioAsc();

    List<Agendamento> findByPacienteUsuarioUsuarioOrderByAgendaDataAscAgendaHorarioAsc(String usuario);

    List<Agendamento> findByAgendaMedicoUsuarioUsuarioOrderByAgendaDataAscAgendaHorarioAsc(String usuario);
}