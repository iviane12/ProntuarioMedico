package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.*;
import br.edu.ifto.pwebII.model.repository.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("agendamento")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final AgendaRepository agendaRepository;
    private final PacienteRepository pacienteRepository;
    private final ConsultaRepository consultaRepository;
    private final ValorConsultaRepository valorConsultaRepository;

    public AgendamentoController(AgendamentoRepository agendamentoRepository,
                                 AgendaRepository agendaRepository,
                                 PacienteRepository pacienteRepository,
                                 ConsultaRepository consultaRepository,
                                 ValorConsultaRepository valorConsultaRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.agendaRepository = agendaRepository;
        this.pacienteRepository = pacienteRepository;
        this.consultaRepository = consultaRepository;
        this.valorConsultaRepository = valorConsultaRepository;
    }

    @GetMapping("/form/{agendaId}")
    public ModelAndView form(@PathVariable("agendaId") Long agendaId, ModelMap model,
                             @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes attr) {
        if (isApenasMedico(userDetails)) {
            attr.addFlashAttribute("erro", "Médicos não têm permissão para realizar agendamentos em nome de pacientes.");
            return new ModelAndView("redirect:/agenda/list");
        }

        Agenda agenda = agendaRepository.findById(agendaId).orElse(null);
        if (agenda == null || agenda.getStatus() != StatusAgenda.DISPONIVEL) {
            attr.addFlashAttribute("erro", "Este horário não está mais disponível.");
            return new ModelAndView("redirect:/agenda/disponiveis");
        }

        Paciente pacienteLogado = pacienteRepository.buscarPorUsuario(userDetails.getUsername());
        model.addAttribute("agenda", agenda);
        model.addAttribute("pacienteLogado", pacienteLogado);
        model.addAttribute("pacientes", pacienteRepository.listar());
        return new ModelAndView("agendamento/form", model);
    }

    @PostMapping("/save")
    @Transactional
    public ModelAndView save(@RequestParam("agendaId") Long agendaId,
                             @RequestParam(value = "pacienteId", required = false) Long pacienteId,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes attr) {
        if (isApenasMedico(userDetails)) {
            attr.addFlashAttribute("erro", "Médicos não têm permissão para realizar agendamentos em nome de pacientes.");
            return new ModelAndView("redirect:/agenda/list");
        }

        Agenda agenda = agendaRepository.findById(agendaId).orElse(null);
        if (agenda == null || agenda.getStatus() != StatusAgenda.DISPONIVEL) {
            attr.addFlashAttribute("erro", "Horário indisponível ou já reservado por outro paciente.");
            return new ModelAndView("redirect:/agenda/disponiveis");
        }

        Paciente paciente = (pacienteId != null)
                ? pacienteRepository.buscar(pacienteId)
                : pacienteRepository.buscarPorUsuario(userDetails.getUsername());

        if (paciente == null) {
            attr.addFlashAttribute("erro", "Selecione um paciente válido para concluir o agendamento.");
            return new ModelAndView("redirect:/agenda/disponiveis");
        }

        Agendamento agendamento = new Agendamento();
        agendamento.setAgenda(agenda);
        agendamento.setPaciente(paciente);
        agendamento.setStatus(StatusAgendamento.AGENDADO);
        agendamentoRepository.save(agendamento);

        agenda.setStatus(StatusAgenda.AGENDADO);
        agendaRepository.save(agenda);

        attr.addFlashAttribute("sucesso", "Agendamento realizado com sucesso! Aguarde a confirmação no dia da consulta.");
        return new ModelAndView("redirect:/agendamento/list");
    }

    @GetMapping("/list")
    public ModelAndView list(ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        boolean isPaciente = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PACIENTE"));

        if (isPaciente) {
            model.addAttribute("agendamentos",
                    agendamentoRepository.findByPacienteUsuarioUsuarioOrderByAgendaDataAscAgendaHorarioAsc(userDetails.getUsername()));
        } else if (isApenasMedico(userDetails)) {
            model.addAttribute("agendamentos",
                    agendamentoRepository.findByAgendaMedicoUsuarioUsuarioOrderByAgendaDataAscAgendaHorarioAsc(userDetails.getUsername()));
        } else {
            model.addAttribute("agendamentos",
                    agendamentoRepository.findAllByOrderByAgendaDataAscAgendaHorarioAsc());
        }
        return new ModelAndView("agendamento/list", model);
    }

    @PostMapping("/confirmar/{id}")
    @Transactional
    public ModelAndView confirmarPresenca(@PathVariable("id") Long id,
                                          @RequestParam(value = "observacao", required = false) String observacao,
                                          RedirectAttributes attr) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElse(null);
        if (agendamento == null || agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            attr.addFlashAttribute("erro", "Agendamento inválido ou já processado.");
            return new ModelAndView("redirect:/agendamento/list");
        }

        LocalDate dataConsulta = agendamento.getAgenda().getData();
        Long medicoId = agendamento.getAgenda().getMedico().getId();

        List<ValorConsulta> vigentes = valorConsultaRepository.buscarVigenteNaData(medicoId, dataConsulta);
        if (vigentes.isEmpty()) {
            attr.addFlashAttribute("erro", "Não há valor de consulta cadastrado/vigente para este médico na data " + dataConsulta + ". Cadastre o valor antes de confirmar.");
            return new ModelAndView("redirect:/valores/form");
        }

        Double valorVigente = vigentes.get(0).getValor();

        agendamento.setStatus(StatusAgendamento.REALIZADO);
        agendamentoRepository.save(agendamento);

        Consulta consulta = new Consulta();
        consulta.setAgendamento(agendamento);
        consulta.setPaciente(agendamento.getPaciente());
        consulta.setMedico(agendamento.getAgenda().getMedico());
        consulta.setData(LocalDateTime.of(dataConsulta, agendamento.getAgenda().getHorario()));
        consulta.setValor(valorVigente);
        consulta.setObservacao(observacao != null && !observacao.isBlank() ? observacao : "Consulta confirmada via agendamento");
        consultaRepository.save(consulta);

        attr.addFlashAttribute("sucesso", "Presença confirmada e Consulta registrada com o valor vigente de R$ " + String.format("%.2f", valorVigente) + "!");
        return new ModelAndView("redirect:/consulta/list");
    }

    @PostMapping("/cancelar/{id}")
    @Transactional
    public ModelAndView cancelar(@PathVariable("id") Long id, RedirectAttributes attr) {
        Agendamento agendamento = agendamentoRepository.findById(id).orElse(null);
        if (agendamento == null || agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            attr.addFlashAttribute("erro", "Não é possível cancelar este agendamento.");
            return new ModelAndView("redirect:/agendamento/list");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        agendamentoRepository.save(agendamento);

        Agenda agenda = agendamento.getAgenda();
        agenda.setStatus(StatusAgenda.DISPONIVEL);
        agendaRepository.save(agenda);

        attr.addFlashAttribute("sucesso", "Agendamento cancelado e horário liberado novamente na agenda.");
        return new ModelAndView("redirect:/agendamento/list");
    }

    private boolean isApenasMedico(UserDetails userDetails) {
        boolean isMedico = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("MEDICO"));
        boolean isAdminOuGerente = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("ADMIN") || a.getAuthority().contains("GERENTE"));
        return isMedico && !isAdminOuGerente;
    }
}