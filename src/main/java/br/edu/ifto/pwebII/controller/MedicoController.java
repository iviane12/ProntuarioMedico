package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.Perfil;
import br.edu.ifto.pwebII.model.repository.MedicoRepository;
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
@RequestMapping("medico")
public class MedicoController {

    private final MedicoRepository repository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public MedicoController(MedicoRepository repository,
                            PerfilRepository perfilRepository,
                            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/form")
    public ModelAndView form(Medico medico) {
        return new ModelAndView("medico/form");
    }

    @GetMapping("/list")
    public ModelAndView list(ModelMap model) {
        model.addAttribute("medicos", repository.listar());
        return new ModelAndView("medico/list", model);
    }

    @PostMapping("/save")
    public ModelAndView save(@Valid Medico medico, BindingResult result) {
        if (result.hasErrors()) {
            return new ModelAndView("medico/form");
        }

        if (medico.getUsuario() != null) {
            medico.getUsuario().setSenha(passwordEncoder.encode(medico.getUsuario().getSenha()));
            Perfil perfil = perfilRepository.findByNome("MEDICO")
                    .orElseThrow(() -> new RuntimeException("Perfil MEDICO não encontrado"));
            medico.getUsuario().adicionarPerfil(perfil);
        }

        repository.save(medico);
        return new ModelAndView("redirect:/medico/list");
    }

    @GetMapping("/edit/{id}")
    public ModelAndView edit(@PathVariable("id") Long id, ModelMap model) {
        model.addAttribute("medico", repository.buscar(id));
        return new ModelAndView("medico/form", model);
    }

    @PostMapping("/update")
    public ModelAndView update(@Valid Medico medico, BindingResult result) {
        if (result.hasErrors()) {
            return new ModelAndView("medico/form");
        }
        Medico existente = repository.buscar(medico.getId());
        medico.setUsuario(existente.getUsuario());
        repository.update(medico);
        return new ModelAndView("redirect:/medico/list");
    }

    @GetMapping("/remove/{id}")
    public ModelAndView remove(@PathVariable("id") Long id) {
        repository.remove(id);
        return new ModelAndView("redirect:/medico/list");
    }
}