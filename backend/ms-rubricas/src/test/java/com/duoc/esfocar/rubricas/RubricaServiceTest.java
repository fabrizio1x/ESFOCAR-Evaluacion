package com.duoc.esfocar.rubricas;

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
class RubricaServiceTest {

    @Mock
    RubricaRepository repository;

    @InjectMocks
    RubricaService service;

    private Rubrica ejemplo(double a, double b) {
        Rubrica r = new Rubrica("RUB-X-01", "Prueba", "Materia", "Descripción", "2025.1");
        r.getCriterios().add(new Criterio("Primero", a, 1));
        r.getCriterios().add(new Criterio("Segundo", b, 2));
        return r;
    }

    @Test
    void listarDevuelveSoloActivas() {
        when(repository.findByActivaTrueOrderByCodigoAsc()).thenReturn(List.of(ejemplo(0.5, 0.5)));
        assertEquals(1, service.listarActivas().size());
    }

    @Test
    void crearGuardaCuandoLasPonderacionesSumanUno() {
        when(repository.existsByCodigoIgnoreCase("RUB-X-01")).thenReturn(false);
        when(repository.save(any(Rubrica.class))).thenAnswer(i -> i.getArgument(0));
        assertEquals("RUB-X-01", service.crear(ejemplo(0.4, 0.6)).getCodigo());
    }

    @Test
    void crearRechazaPonderacionesQueNoSumanUno() {
        assertThrows(IllegalArgumentException.class, () -> service.crear(ejemplo(0.4, 0.4)));
        verify(repository, never()).save(any());
    }

    @Test
    void crearRechazaCodigoRepetido() {
        when(repository.existsByCodigoIgnoreCase("RUB-X-01")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.crear(ejemplo(0.5, 0.5)));
    }

    @Test
    void obtenerInexistenteLanzaExcepcion() {
        when(repository.findById(4L)).thenReturn(Optional.empty());
        assertThrows(RubricaNoEncontradaException.class, () -> service.obtener(4L));
    }

    @Test
    void actualizarReemplazaLosCriterios() {
        Rubrica existente = ejemplo(0.5, 0.5);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Rubrica.class))).thenAnswer(i -> i.getArgument(0));
        Rubrica datos = ejemplo(0.3, 0.7);
        datos.setNombre("Nombre nuevo");
        Rubrica resultado = service.actualizar(1L, datos);
        assertEquals("Nombre nuevo", resultado.getNombre());
        assertEquals(0.7, resultado.getCriterios().get(1).getPonderacion());
    }

    @Test
    void eliminarInexistenteLanzaExcepcion() {
        when(repository.existsById(2L)).thenReturn(false);
        assertThrows(RubricaNoEncontradaException.class, () -> service.eliminar(2L));
    }

    @Test
    void eliminarExistenteBorra() {
        when(repository.existsById(1L)).thenReturn(true);
        service.eliminar(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void rubricaSinCriteriosNoFallaLaValidacion() {
        RubricaService.validarPonderaciones(new Rubrica("A", "B", "C", "D", "1"));
    }
}
