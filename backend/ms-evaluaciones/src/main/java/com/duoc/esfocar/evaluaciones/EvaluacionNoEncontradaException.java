package com.duoc.esfocar.evaluaciones;

public class EvaluacionNoEncontradaException extends RuntimeException {
    public EvaluacionNoEncontradaException(Long id) {
        super("No existe la evaluación con id " + id);
    }
}
