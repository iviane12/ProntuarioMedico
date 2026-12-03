package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.Paciente;
import br.edu.ifto.pwebII.model.entity.Perfil;
import br.edu.ifto.pwebII.model.repository.PacienteRepository;
import br.edu.ifto.pwebII.model.repository.PerfilRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("paciente")
public class PacienteController {

    private final PacienteRepository repository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public PacienteController(PacienteRepository repository,
                              PerfilRepository perfilRepository,
                              PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/form")
    public ModelAndView form(Paciente paciente) {
        return new ModelAndView("paciente/form");
    }

    @GetMapping("/list")
    public ModelAndView list(ModelMap model) {
        model.addAttribute("pacientes", repository.listar());
        return new ModelAndView("paciente/list", model);
    }

    @PostMapping("/save")
    public ModelAndView save(@Valid Paciente paciente, BindingResult result) {
        if (result.hasErrors()) {
            return new ModelAndView("paciente/form");
        }

        if (paciente.getUsuario() != null) {
            paciente.getUsuario().setSenha(passwordEncoder.encode(paciente.getUsuario().getSenha()));
            Perfil perfil = perfilRepository.findByNome("PACIENTE")
                    .orElseThrow(() -> new RuntimeException("Perfil PACIENTE não encontrado"));
            paciente.getUsuario().adicionarPerfil(perfil);
        }

        repository.save(paciente);
        return new ModelAndView("redirect:/login");
    }

    @GetMapping("/edit/{id}")
    public ModelAndView edit(@PathVariable("id") Long id, ModelMap model) {
        model.addAttribute("paciente", repository.buscar(id));
        return new ModelAndView("paciente/form", model);
    }

    @PostMapping("/update")
    public ModelAndView update(@Valid Paciente paciente, BindingResult result) {
        if (result.hasErrors()) {
            return new ModelAndView("paciente/form");
        }
        Paciente existente = repository.buscar(paciente.getId());
        paciente.setUsuario(existente.getUsuario());
        repository.update(paciente);
        return new ModelAndView("redirect:/paciente/list");
    }

    @GetMapping("/remove/{id}")
    public ModelAndView remove(@PathVariable("id") Long id) {
        repository.remove(id);
        return new ModelAndView("redirect:/paciente/list");
    }
}