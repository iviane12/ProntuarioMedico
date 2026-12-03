package br.edu.ifto.pwebII.ConfiguracaoSpring;

import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.Paciente;
import br.edu.ifto.pwebII.model.repository.MedicoRepository;
import br.edu.ifto.pwebII.model.repository.PacienteRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalUserModelAdvice {

    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;

    public GlobalUserModelAdvice(MedicoRepository medicoRepository,
                                 PacienteRepository pacienteRepository) {
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @ModelAttribute("nomeUsuarioLogado")
    public String getNomeUsuarioLogado(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return null;
        }
        String login = userDetails.getUsername();

        Medico medico = medicoRepository.buscarPorUsuario(login);
        if (medico != null) {
            return medico.getNome();
        }

        Paciente paciente = pacienteRepository.buscarPorUsuario(login);
        if (paciente != null) {
            return paciente.getNome();
        }

        return login;
    }
}