package com.duoc.esfocar.rubricas;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RubricaService {

    private static final double TOLERANCIA = 0.001;

    private final RubricaRepository repository;

    public RubricaService(RubricaRepository repository) {
        this.repository = repository;
    }

    public List<Rubrica> listarActivas() {
        return repository.findByActivaTrueOrderByCodigoAsc();
    }

    public Rubrica obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new RubricaNoEncontradaException(id));
    }

    public Rubrica crear(Rubrica rubrica) {
        validarPonderaciones(rubrica);
        if (repository.existsByCodigoIgnoreCase(rubrica.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una rúbrica con el código " + rubrica.getCodigo());
        }
        rubrica.setId(null);
        return repository.save(rubrica);
    }

    public Rubrica actualizar(Long id, Rubrica datos) {
        validarPonderaciones(datos);
        Rubrica existente = obtener(id);
        existente.setCodigo(datos.getCodigo());
        existente.setNombre(datos.getNombre());
        existente.setMateria(datos.getMateria());
        existente.setDescripcion(datos.getDescripcion());
        existente.setVersion(datos.getVersion());
        existente.setActiva(datos.isActiva());
        existente.getCriterios().clear();
        existente.getCriterios().addAll(datos.getCriterios());
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new RubricaNoEncontradaException(id);
        }
        repository.deleteById(id);
    }

    /** Las ponderaciones de los criterios de una rúbrica deben sumar 100%. */
    static void validarPonderaciones(Rubrica rubrica) {
        if (rubrica.getCriterios() == null || rubrica.getCriterios().isEmpty()) {
            return;
        }
        double suma = rubrica.getCriterios().stream().mapToDouble(Criterio::getPonderacion).sum();
        if (Math.abs(suma - 1.0) > TOLERANCIA) {
            throw new IllegalArgumentException("Las ponderaciones deben sumar 1.0 (suman " + suma + ")");
        }
    }
}
