package com.duoc.esfocar.evaluaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {

    @Mock
    EvaluacionRepository repository;

    @InjectMocks
    EvaluacionService service;

    private Evaluacion ejemplo() {
        return new Evaluacion("Ana Rojas", "RUB-PP-01", "Control y Detención", 5.759, "Buen desempeño general");
    }

    @Test
    void crearTruncaLaNotaADosDecimales() {
        when(repository.save(any(Evaluacion.class))).thenAnswer(i -> i.getArgument(0));
        Evaluacion creada = service.crear(ejemplo());
        assertEquals(5.75, creada.getNota());
    }

    @Test
    void crearLimpiaEspaciosDelAspirante() {
        when(repository.save(any(Evaluacion.class))).thenAnswer(i -> i.getArgument(0));
        Evaluacion e = ejemplo();
        e.setAspirante("  Ana Rojas  ");
        assertEquals("Ana Rojas", service.crear(e).getAspirante());
    }

    @Test
    void listarSinFiltroTraeTodas() {
        when(repository.findAllByOrderByFechaDesc()).thenReturn(List.of(ejemplo()));
        assertEquals(1, service.listar(null).size());
        assertEquals(1, service.listar("  ").size());
    }

    @Test
    void listarConFiltroBuscaPorAspirante() {
        when(repository.findByAspiranteIgnoreCaseOrderByFechaDesc("Ana Rojas")).thenReturn(List.of(ejemplo()));
        assertEquals(1, service.listar(" Ana Rojas ").size());
    }

    @Test
    void obtenerInexistenteLanzaExcepcion() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(EvaluacionNoEncontradaException.class, () -> service.obtener(9L));
    }

    @Test
    void actualizarCambiaLosDatos() {
        Evaluacion existente = ejemplo();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Evaluacion.class))).thenAnswer(i -> i.getArgument(0));
        Evaluacion datos = new Evaluacion("Luis Soto", "RUB-IF-01", "Condición Física", 6.5, "Excelente resistencia");
        Evaluacion resultado = service.actualizar(1L, datos);
        assertEquals("Luis Soto", resultado.getAspirante());
        assertEquals(6.5, resultado.getNota());
    }

    @Test
    void eliminarInexistenteLanzaExcepcion() {
        when(repository.existsById(5L)).thenReturn(false);
        assertThrows(EvaluacionNoEncontradaException.class, () -> service.eliminar(5L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void eliminarExistenteBorra() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }
}
