package com.duoc.esfocar.evaluaciones;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EvaluacionService {

    private final EvaluacionRepository repository;

    public EvaluacionService(EvaluacionRepository repository) {
        this.repository = repository;
    }

    public List<Evaluacion> listar(String aspirante) {
        if (aspirante == null || aspirante.isBlank()) {
            return repository.findAllByOrderByFechaDesc();
        }
        return repository.findByAspiranteIgnoreCaseOrderByFechaDesc(aspirante.trim());
    }

    public Evaluacion obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new EvaluacionNoEncontradaException(id));
    }

    public Evaluacion crear(Evaluacion evaluacion) {
        evaluacion.setId(null);
        evaluacion.setAspirante(evaluacion.getAspirante().trim());
        evaluacion.setNota(truncar(evaluacion.getNota()));
        return repository.save(evaluacion);
    }

    public Evaluacion actualizar(Long id, Evaluacion datos) {
        Evaluacion existente = obtener(id);
        existente.setAspirante(datos.getAspirante().trim());
        existente.setRubricaId(datos.getRubricaId());
        existente.setRubricaTitulo(datos.getRubricaTitulo());
        existente.setNota(truncar(datos.getNota()));
        existente.setObservaciones(datos.getObservaciones());
        return repository.save(existente);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new EvaluacionNoEncontradaException(id);
        }
        repository.deleteById(id);
    }

    /** La escala ESFOCAR trunca a dos decimales, no redondea. */
    static double truncar(double nota) {
        return BigDecimal.valueOf(nota).setScale(2, RoundingMode.DOWN).doubleValue();
    }
}
