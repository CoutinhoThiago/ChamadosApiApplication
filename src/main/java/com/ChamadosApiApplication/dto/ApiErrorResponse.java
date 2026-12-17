package com.ChamadosApiApplication.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta padronizada para erros da API")
public record ApiErrorResponse(
        @Schema(description = "Descrição do erro", example = "Chamado com ID 99999 não encontrado.")
        String erro
) {
}
