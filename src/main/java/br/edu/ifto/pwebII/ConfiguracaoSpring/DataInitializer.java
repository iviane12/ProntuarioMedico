package br.edu.ifto.pwebII.ConfiguracaoSpring;

import br.edu.ifto.pwebII.model.entity.*;
import br.edu.ifto.pwebII.model.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer implements CommandLineRunner {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final ConsultaRepository consultaRepository;
    private final ValorConsultaRepository valorConsultaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(PerfilRepository perfilRepository,
                           UsuarioRepository usuarioRepository,
                           PacienteRepository pacienteRepository,
                           MedicoRepository medicoRepository,
                           ConsultaRepository consultaRepository,
                           ValorConsultaRepository valorConsultaRepository,
                           PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.consultaRepository = consultaRepository;
        this.valorConsultaRepository = valorConsultaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (perfilRepository.count() == 0) {
            Perfil pAdmin = perfilRepository.save(new Perfil("ADMIN"));
            Perfil pGerente = perfilRepository.save(new Perfil("GERENTE"));
            Perfil pMedico = perfilRepository.save(new Perfil("MEDICO"));
            Perfil pPaciente = perfilRepository.save(new Perfil("PACIENTE"));

            // 1. Admin
            Usuario uAdmin = new Usuario("admin", passwordEncoder.encode("123456"));
            uAdmin.adicionarPerfil(pAdmin);
            usuarioRepository.save(uAdmin);

            // 2. Gerente (Secretaria)
            Usuario uGerente = new Usuario("gerente", passwordEncoder.encode("123456"));
            uGerente.adicionarPerfil(pGerente);
            usuarioRepository.save(uGerente);

            // 3. Médico vinculado a Usuario
            Usuario uMedico = new Usuario("medico", passwordEncoder.encode("123456"));
            uMedico.adicionarPerfil(pMedico);
            Medico medico = new Medico();
            medico.setNome("Dr. Carlos Médico");
            medico.setCpf("22222222222");
            medico.setEmail("medico@email.com");
            medico.setTelefone("63888888888");
            medico.setCrm("CRM-TO-1234");
            medico.setUsuario(uMedico);
            medicoRepository.save(medico);

            // Valor vigente inicial do Dr. Carlos
            ValorConsulta valorInicial = new ValorConsulta();
            valorInicial.setMedico(medico);
            valorInicial.setValor(150.0);
            valorInicial.setDataInicio(LocalDate.of(2026, 1, 1));
            valorInicial.setDataFim(null);
            valorConsultaRepository.save(valorInicial);

            // 4. Paciente vinculado a Usuario
            Usuario uPaciente = new Usuario("paciente", passwordEncoder.encode("123456"));
            uPaciente.adicionarPerfil(pPaciente);
            Paciente paciente = new Paciente();
            paciente.setNome("João Paciente");
            paciente.setCpf("11111111111");
            paciente.setEmail("paciente@email.com");
            paciente.setTelefone("63999999999");
            paciente.setUsuario(uPaciente);
            pacienteRepository.save(paciente);

            // 5. Consulta inicial
            Consulta consulta = new Consulta();
            consulta.setData(LocalDateTime.of(2026, 12, 20, 14, 30));
            consulta.setValor(150.0);
            consulta.setObservacao("Primeira consulta de check-up geral");
            consulta.setPaciente(paciente);
            consulta.setMedico(medico);
            consultaRepository.save(consulta);
        }
    }
}