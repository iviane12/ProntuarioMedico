package br.edu.ifto.pwebII.model.repository;

import br.edu.ifto.pwebII.model.entity.Agenda;
import br.edu.ifto.pwebII.model.entity.StatusAgenda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AgendaRepository extends JpaRepository<Agenda, Long> {

    List<Agenda> findByStatusOrderByDataAscHorarioAsc(StatusAgenda status);

    List<Agenda> findByMedicoIdAndStatusOrderByDataAscHorarioAsc(Long medicoId, StatusAgenda status);

    List<Agenda> findAllByOrderByDataAscHorarioAsc();

    List<Agenda> findByMedicoIdOrderByDataAscHorarioAsc(Long medicoId);

    boolean existsByMedicoIdAndDataAndHorario(Long medicoId, LocalDate data, LocalTime horario);
}