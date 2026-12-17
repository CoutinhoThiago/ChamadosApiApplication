package com.ChamadosApiApplication.repository;

import com.ChamadosApiApplication.model.Chamado;
import com.ChamadosApiApplication.model.Prioridade;
import com.ChamadosApiApplication.model.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ChamadoRepository extends
        JpaRepository<Chamado, Long>,
        JpaSpecificationExecutor<Chamado> {

    List<Chamado> findAllByOrderByIdAsc();

    List<Chamado> findBySetorIgnoreCaseOrderByIdAsc(String setor);

    List<Chamado> findByPrioridadeOrderByIdAsc(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCaseOrderByIdAsc(String texto);

    List<Chamado> findByPrioridadeAndStatusNotOrderByIdAsc(
            Prioridade prioridade,
            StatusChamado status
    );

    long countByStatus(StatusChamado status);
}
