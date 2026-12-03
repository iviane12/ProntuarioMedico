package br.edu.ifto.pwebII.model.repository;

import br.edu.ifto.pwebII.model.entity.ValorConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ValorConsultaRepository extends JpaRepository<ValorConsulta, Long> {

    // Busca o valor vigente atual (onde dataFim é null) de um médico
    Optional<ValorConsulta> findFirstByMedicoIdAndDataFimIsNullOrderByDataInicioDesc(Long medicoId);

    // Busca todos os valores vigentes atuais de todos os médicos
    List<ValorConsulta> findByDataFimIsNullOrderByMedicoNomeAsc();

    // Recupera o valor vigente na data exata da consulta (respeitando histórico de vigência)
    @Query("SELECT v FROM ValorConsulta v WHERE v.medico.id = :medicoId " +
            "AND v.dataInicio <= :dataConsulta " +
            "AND (v.dataFim IS NULL OR v.dataFim >= :dataConsulta) " +
            "ORDER BY v.dataInicio DESC")
    List<ValorConsulta> buscarVigenteNaData(@Param("medicoId") Long medicoId,
                                            @Param("dataConsulta") LocalDate dataConsulta);

    // Consulta histórico com filtros opcionais de médico e período
    @Query("SELECT v FROM ValorConsulta v WHERE " +
            "(:medicoId IS NULL OR v.medico.id = :medicoId) AND " +
            "(:inicio IS NULL OR v.dataFim IS NULL OR v.dataFim >= :inicio) AND " +
            "(:fim IS NULL OR v.dataInicio <= :fim) " +
            "ORDER BY v.medico.nome ASC, v.dataInicio DESC")
    List<ValorConsulta> filtrarHistorico(@Param("medicoId") Long medicoId,
                                         @Param("inicio") LocalDate inicio,
                                         @Param("fim") LocalDate fim);
}