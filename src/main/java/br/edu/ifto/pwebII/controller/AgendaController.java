package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.Agenda;
import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.StatusAgenda;
import br.edu.ifto.pwebII.model.repository.AgendaRepository;
import br.edu.ifto.pwebII.model.repository.MedicoRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("agenda")
public class AgendaController {

    private final AgendaRepository agendaRepository;
    private final MedicoRepository medicoRepository;

    public AgendaController(AgendaRepository agendaRepository, MedicoRepository medicoRepository) {
        this.agendaRepository = agendaRepository;
        this.medicoRepository = medicoRepository;
    }

    @GetMapping("/form")
    public ModelAndView form(ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        boolean apenasMedico = isApenasMedico(userDetails, medicoLogado);

        model.addAttribute("medicoLogado", medicoLogado);
        model.addAttribute("apenasMedico", apenasMedico);
        if (!apenasMedico) {
            model.addAttribute("medicos", medicoRepository.listar());
        }
        return new ModelAndView("agenda/form", model);
    }

    @PostMapping("/save")
    @Transactional
    public ModelAndView save(@RequestParam(value = "medicoId", required = false) Long medicoId,
                             @RequestParam("data") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                             @RequestParam("horaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
                             @RequestParam("horaFim") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFim,
                             @RequestParam(value = "intervaloMinutos", defaultValue = "30") Integer intervaloMinutos,
                             @AuthenticationPrincipal UserDetails userDetails,
                             ModelMap model,
                             RedirectAttributes attr) {

        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        boolean apenasMedico = isApenasMedico(userDetails, medicoLogado);

        // Se for MEDICO logado, usa sempre o próprio cadastro dele automaticamente
        Medico medico = (apenasMedico && medicoLogado != null)
                ? medicoLogado
                : (medicoId != null ? medicoRepository.buscar(medicoId) : null);

        if (medico == null || data == null || horaInicio == null || horaFim == null) {
            return voltarComErro("Preencha todos os campos obrigatórios.", model, medicoLogado, apenasMedico);
        }

        if (data.isBefore(LocalDate.now())) {
            return voltarComErro("A data não pode estar no passado.", model, medicoLogado, apenasMedico);
        }

        if (horaFim.isBefore(horaInicio) || intervaloMinutos == null || intervaloMinutos < 10) {
            return voltarComErro("O horário final deve ser maior ou igual ao inicial e o intervalo mínimo é 10 minutos.", model, medicoLogado, apenasMedico);
        }

        int criados = 0;
        int ignorados = 0;
        LocalTime atual = horaInicio;

        while (!atual.isAfter(horaFim)) {
            boolean jaExiste = agendaRepository.existsByMedicoIdAndDataAndHorario(medico.getId(), data, atual);
            if (!jaExiste) {
                Agenda agenda = new Agenda();
                agenda.setMedico(medico);
                agenda.setData(data);
                agenda.setHorario(atual);
                agenda.setStatus(StatusAgenda.DISPONIVEL);
                agendaRepository.save(agenda);
                criados++;
            } else {
                ignorados++;
            }
            if (atual.plusMinutes(intervaloMinutos).isBefore(atual)) {
                break;
            }
            atual = atual.plusMinutes(intervaloMinutos);
        }

        if (criados == 0) {
            return voltarComErro("Nenhum horário novo criado: todos os horários desse intervalo já estavam cadastrados.", model, medicoLogado, apenasMedico);
        }

        String msg = criados + " horário(s) disponibilizado(s) com sucesso!";
        if (ignorados > 0) {
            msg += " (" + ignorados + " horário(s) já existente(s) foram ignorados).";
        }
        attr.addFlashAttribute("sucesso", msg);
        return new ModelAndView("redirect:/agenda/list");
    }

    @GetMapping("/list")
    public ModelAndView list(ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        if (isApenasMedico(userDetails, medicoLogado) && medicoLogado != null) {
            model.addAttribute("agendas", agendaRepository.findByMedicoIdOrderByDataAscHorarioAsc(medicoLogado.getId()));
        } else {
            model.addAttribute("agendas", agendaRepository.findAllByOrderByDataAscHorarioAsc());
        }
        return new ModelAndView("agenda/list", model);
    }

    @GetMapping("/disponiveis")
    public ModelAndView disponiveis(ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        if (isApenasMedico(userDetails, medicoLogado) && medicoLogado != null) {
            model.addAttribute("agendas",
                    agendaRepository.findByMedicoIdAndStatusOrderByDataAscHorarioAsc(medicoLogado.getId(), StatusAgenda.DISPONIVEL));
        } else {
            model.addAttribute("agendas",
                    agendaRepository.findByStatusOrderByDataAscHorarioAsc(StatusAgenda.DISPONIVEL));
        }
        return new ModelAndView("agenda/disponiveis", model);
    }

    @GetMapping("/remove/{id}")
    public ModelAndView remove(@PathVariable("id") Long id, RedirectAttributes attr) {
        Agenda agenda = agendaRepository.findById(id).orElse(null);
        if (agenda != null && agenda.getStatus() == StatusAgenda.DISPONIVEL) {
            agendaRepository.delete(agenda);
            attr.addFlashAttribute("sucesso", "Horário removido da agenda.");
        } else {
            attr.addFlashAttribute("erro", "Não é possível remover um horário que já está agendado.");
        }
        return new ModelAndView("redirect:/agenda/list");
    }

    private ModelAndView voltarComErro(String erro, ModelMap model, Medico medicoLogado, boolean apenasMedico) {
        model.addAttribute("erro", erro);
        model.addAttribute("medicoLogado", medicoLogado);
        model.addAttribute("apenasMedico", apenasMedico);
        if (!apenasMedico) {
            model.addAttribute("medicos", medicoRepository.listar());
        }
        return new ModelAndView("agenda/form", model);
    }

    private boolean isApenasMedico(UserDetails userDetails, Medico medicoLogado) {
        boolean isAdminOuGerente = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("ADMIN") || a.getAuthority().contains("GERENTE"));
        if (isAdminOuGerente) {
            return false;
        }
        boolean isMedicoRole = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("MEDICO"));
        return isMedicoRole || medicoLogado != null;
    }
}