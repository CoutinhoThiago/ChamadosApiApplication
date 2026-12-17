package com.ChamadosApiApplication.exception;

public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado com ID " + id + " não encontrado.");
    }
}
