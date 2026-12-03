package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.ValorConsulta;
import br.edu.ifto.pwebII.model.repository.MedicoRepository;
import br.edu.ifto.pwebII.model.repository.ValorConsultaRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("valores")
public class ValorConsultaController {

    private final ValorConsultaRepository valorConsultaRepository;
    private final MedicoRepository medicoRepository;

    public ValorConsultaController(ValorConsultaRepository valorConsultaRepository,
                                   MedicoRepository medicoRepository) {
        this.valorConsultaRepository = valorConsultaRepository;
        this.medicoRepository = medicoRepository;
    }

    @GetMapping("/list")
    public ModelAndView list(@RequestParam(value = "medicoId", required = false) Long medicoId,
                             @RequestParam(value = "inicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                             @RequestParam(value = "fim", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim,
                             ModelMap model,
                             @AuthenticationPrincipal UserDetails userDetails) {

        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        boolean apenasMedico = isApenasMedico(userDetails, medicoLogado);

        Long filtroMedicoId = (apenasMedico && medicoLogado != null) ? medicoLogado.getId() : medicoId;

        if (apenasMedico && medicoLogado != null) {
            List<ValorConsulta> vigentesMedico = valorConsultaRepository
                    .findFirstByMedicoIdAndDataFimIsNullOrderByDataInicioDesc(medicoLogado.getId())
                    .map(List::of)
                    .orElse(List.of());
            model.addAttribute("vigentes", vigentesMedico);
        } else {
            model.addAttribute("vigentes", valorConsultaRepository.findByDataFimIsNullOrderByMedicoNomeAsc());
        }

        model.addAttribute("historico", valorConsultaRepository.filtrarHistorico(filtroMedicoId, inicio, fim));
        model.addAttribute("medicos", medicoRepository.listar());
        model.addAttribute("medicoId", filtroMedicoId);
        model.addAttribute("inicio", inicio);
        model.addAttribute("fim", fim);
        model.addAttribute("apenasMedico", apenasMedico);
        return new ModelAndView("valores/list", model);
    }

    @GetMapping("/form")
    public ModelAndView form(ValorConsulta valorConsulta, ModelMap model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        boolean apenasMedico = isApenasMedico(userDetails, medicoLogado);

        if (apenasMedico && medicoLogado != null) {
            valorConsulta.setMedico(medicoLogado);
        } else {
            model.addAttribute("medicos", medicoRepository.listar());
        }

        valorConsulta.setDataInicio(LocalDate.now());
        model.addAttribute("medicoLogado", medicoLogado);
        model.addAttribute("apenasMedico", apenasMedico);
        return new ModelAndView("valores/form", model);
    }

    @PostMapping("/save")
    @Transactional
    public ModelAndView save(@Valid ValorConsulta novoValor, BindingResult result, ModelMap model,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes attr) {
        Medico medicoLogado = medicoRepository.buscarPorUsuario(userDetails.getUsername());
        boolean apenasMedico = isApenasMedico(userDetails, medicoLogado);

        if (apenasMedico && medicoLogado != null) {
            novoValor.setMedico(medicoLogado);
        }

        if (novoValor.getMedico() == null || novoValor.getMedico().getId() == null) {
            result.rejectValue("medico.id", "error.medico", "Selecione um médico.");
        }

        if (result.hasErrors()) {
            model.addAttribute("medicoLogado", medicoLogado);
            model.addAttribute("apenasMedico", apenasMedico);
            if (!apenasMedico) {
                model.addAttribute("medicos", medicoRepository.listar());
            }
            return new ModelAndView("valores/form", model);
        }

        Long medicoId = novoValor.getMedico().getId();
        Medico medico = medicoRepository.buscar(medicoId);

        ValorConsulta vigenteAtual = valorConsultaRepository
                .findFirstByMedicoIdAndDataFimIsNullOrderByDataInicioDesc(medicoId)
                .orElse(null);

        if (vigenteAtual != null) {
            if (!novoValor.getDataInicio().isAfter(vigenteAtual.getDataInicio())) {
                model.addAttribute("erro", "A nova data de início deve ser posterior à vigência atual (" + vigenteAtual.getDataInicio() + ").");
                model.addAttribute("medicoLogado", medicoLogado);
                model.addAttribute("apenasMedico", apenasMedico);
                if (!apenasMedico) {
                    model.addAttribute("medicos", medicoRepository.listar());
                }
                return new ModelAndView("valores/form", model);
            }
            vigenteAtual.setDataFim(novoValor.getDataInicio().minusDays(1));
            valorConsultaRepository.save(vigenteAtual);
        }

        novoValor.setMedico(medico);
        novoValor.setDataFim(null);
        valorConsultaRepository.save(novoValor);

        attr.addFlashAttribute("sucesso", "Valor da consulta cadastrado e histórico atualizado com sucesso!");
        return new ModelAndView("redirect:/valores/list");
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