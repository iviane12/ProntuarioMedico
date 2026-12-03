package br.edu.ifto.pwebII.ConfiguracaoSpring;

import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. Recursos estáticos públicos
                        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()

                        // 2. Cadastro público de paciente
                        .requestMatchers("/paciente/form").permitAll()
                        .requestMatchers(HttpMethod.POST, "/paciente/save").permitAll()

                        // 3. Exclusivo ADMIN: gestão completa de Médicos e exclusão de Pacientes
                        .requestMatchers("/medico/**", "/paciente/remove/**").hasRole("ADMIN")

                        // 4. ADMIN e GERENTE: listar e editar Pacientes
                        .requestMatchers("/paciente/list", "/paciente/edit/**", "/paciente/update").hasAnyRole("ADMIN", "GERENTE")

                        // 5. Valores das Consultas: ADMIN, GERENTE (secretaria) e MEDICO
                        .requestMatchers("/valores/**").hasAnyRole("ADMIN", "GERENTE", "MEDICO")

                        // 6. Agenda: visualizar disponíveis é liberado para PACIENTE, ADMIN e GERENTE; cadastrar/gerenciar agenda é para MEDICO, ADMIN, GERENTE
                        .requestMatchers("/agenda/disponiveis").hasAnyRole("PACIENTE", "ADMIN", "GERENTE", "MEDICO")
                        .requestMatchers("/agenda/form", "/agenda/save", "/agenda/list", "/agenda/remove/**").hasAnyRole("MEDICO", "ADMIN", "GERENTE")

                        // 7. Agendamentos: apenas PACIENTE, ADMIN e GERENTE reservam horário; MEDICO apenas visualiza e confirma os seus
                        .requestMatchers("/agendamento/form/**", "/agendamento/save").hasAnyRole("PACIENTE", "ADMIN", "GERENTE")
                        .requestMatchers("/agendamento/confirmar/**").hasAnyRole("ADMIN", "GERENTE", "MEDICO")
                        .requestMatchers("/agendamento/**").hasAnyRole("PACIENTE", "ADMIN", "GERENTE", "MEDICO")

                        // 8. Consultas: PACIENTE pode apenas visualizar suas próprias consultas (/consulta/list); gestão completa apenas pela clínica
                        .requestMatchers(HttpMethod.GET, "/consulta/list").hasAnyRole("PACIENTE", "ADMIN", "GERENTE", "MEDICO")
                        .requestMatchers("/consulta/**").hasAnyRole("ADMIN", "GERENTE", "MEDICO")

                        // 9. Qualquer outra rota exige autenticação
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .rememberMe(withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}