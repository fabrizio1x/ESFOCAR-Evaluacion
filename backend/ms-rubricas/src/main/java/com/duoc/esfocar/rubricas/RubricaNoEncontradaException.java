package com.duoc.esfocar.rubricas;

public class RubricaNoEncontradaException extends RuntimeException {
    public RubricaNoEncontradaException(Long id) {
        super("No existe la rúbrica con id " + id);
    }
}
