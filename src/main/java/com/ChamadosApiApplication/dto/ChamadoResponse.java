package com.ChamadosApiApplication.dto;

import com.ChamadosApiApplication.model.Prioridade;
import com.ChamadosApiApplication.model.StatusChamado;

public record ChamadoResponse(
        Long id,
        String titulo,
        String solicitante,
        String setor,
        Prioridade prioridade,
        StatusChamado status
) {
}