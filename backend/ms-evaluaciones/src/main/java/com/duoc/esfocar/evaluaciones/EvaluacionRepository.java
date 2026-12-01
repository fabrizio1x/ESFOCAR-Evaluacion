package com.duoc.esfocar.evaluaciones;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findByAspiranteIgnoreCaseOrderByFechaDesc(String aspirante);

    List<Evaluacion> findAllByOrderByFechaDesc();
}
