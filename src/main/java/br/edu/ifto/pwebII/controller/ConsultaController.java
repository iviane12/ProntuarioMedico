package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.Consulta;
import br.edu.ifto.pwebII.model.repository.ConsultaRepository;
import br.edu.ifto.pwebII.model.repository.MedicoRepository;
import br.edu.ifto.pwebII.model.repository.PacienteRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Transactional
@Controller
@RequestMapping("consulta")
public class ConsultaController {

    private final ConsultaRepository repository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public ConsultaController(ConsultaRepository repository,
                              PacienteRepository pacienteRepository,
                              MedicoRepository medicoRepository) {
        this.repository = repository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    @GetMapping("/form")
    public ModelAndView form(Consulta consulta, ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        if (isPaciente(userDetails)) {
            return new ModelAndView("redirect:/consulta/list");
        }
        model.addAttribute("pacientes", pacienteRepository.listar());
        model.addAttribute("medicos", medicoRepository.listar());
        return new ModelAndView("consulta/form", model);
    }

    @GetMapping("/list")
    public ModelAndView list(ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        boolean isPac = isPaciente(userDetails);
        boolean isMed = isApenasMedico(userDetails);

        if (isPac) {
            model.addAttribute("consultas", repository.listarPorPacienteUsuario(userDetails.getUsername()));
        } else if (isMed) {
            model.addAttribute("consultas", repository.listarPorMedicoUsuario(userDetails.getUsername()));
        } else {
            model.addAttribute("consultas", repository.listar());
        }

        model.addAttribute("isPaciente", isPac);
        return new ModelAndView("consulta/list", model);
    }

    @PostMapping("/save")
    public ModelAndView save(@Valid Consulta consulta, BindingResult result, ModelMap model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        if (isPaciente(userDetails)) {
            return new ModelAndView("redirect:/consulta/list");
        }
        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteRepository.listar());
            model.addAttribute("medicos", medicoRepository.listar());
            return new ModelAndView("consulta/form", model);
        }
        repository.save(consulta);
        return new ModelAndView("redirect:/consulta/list");
    }

    @GetMapping("/remove/{id}")
    public ModelAndView remove(@PathVariable("id") Long id, @AuthenticationPrincipal UserDetails userDetails) {
        if (isPaciente(userDetails)) {
            return new ModelAndView("redirect:/consulta/list");
        }
        repository.remove(id);
        return new ModelAndView("redirect:/consulta/list");
    }

    @GetMapping("/edit/{id}")
    public ModelAndView edit(@PathVariable("id") Long id, ModelMap model, @AuthenticationPrincipal UserDetails userDetails) {
        if (isPaciente(userDetails)) {
            return new ModelAndView("redirect:/consulta/list");
        }
        model.addAttribute("consulta", repository.buscar(id));
        model.addAttribute("pacientes", pacienteRepository.listar());
        model.addAttribute("medicos", medicoRepository.listar());
        return new ModelAndView("consulta/form", model);
    }

    @PostMapping("/update")
    public ModelAndView update(@Valid Consulta consulta, BindingResult result, ModelMap model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        if (isPaciente(userDetails)) {
            return new ModelAndView("redirect:/consulta/list");
        }
        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteRepository.listar());
            model.addAttribute("medicos", medicoRepository.listar());
            return new ModelAndView("consulta/form", model);
        }
        repository.update(consulta);
        return new ModelAndView("redirect:/consulta/list");
    }

    private boolean isPaciente(UserDetails userDetails) {
        return userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("PACIENTE"));
    }

    private boolean isApenasMedico(UserDetails userDetails) {
        boolean isMedico = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("MEDICO"));
        boolean isAdminOuGerente = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().contains("ADMIN") || a.getAuthority().contains("GERENTE"));
        return isMedico && !isAdminOuGerente;
    }
}