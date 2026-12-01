package com.duoc.esfocar.rubricas;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RubricaRepository extends JpaRepository<Rubrica, Long> {

    List<Rubrica> findByActivaTrueOrderByCodigoAsc();

    boolean existsByCodigoIgnoreCase(String codigo);
}
