package com.duoc.esfocar.rubricas;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga las seis rúbricas oficiales la primera vez que arranca el servicio. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final RubricaRepository repository;

    public DatosIniciales(RubricaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(rubrica("RUB-PP-01", "Control y Detención de Personas", "Procedimientos Policiales",
                "Evalúa la correcta aplicación de técnicas de control, identificación y detención en escenarios simulados.", "2025.1",
                "Identificación verbal y control inicial del sujeto", 0.20,
                "Posicionamiento táctico y seguridad del entorno", 0.25,
                "Aplicación de técnicas de inmovilización y esposamiento", 0.30,
                "Comunicación y uso de fuerza proporcional", 0.15,
                "Registro de persona y resguardo de evidencias", 0.10));
        repository.save(rubrica("RUB-PP-02", "Inspección y Registro Vehicular", "Procedimientos Policiales",
                "Mide el cumplimiento del protocolo de inspección, seguridad perimetral y registro de vehículos.", "2025.1",
                "Aproximación y control perimetral del vehículo", 0.20,
                "Orden de salida de ocupantes y control de personas", 0.25,
                "Inspección sistemática del habitáculo y maletero", 0.30,
                "Identificación de elementos de riesgo o ilícitos", 0.15,
                "Documentación del procedimiento y cierre seguro", 0.10));
        repository.save(rubrica("RUB-IF-01", "Condición Física Operativa", "Instrucción Física",
                "Evalúa resistencia, fuerza y agilidad según estándares mínimos de aptitud física.", "2025.2",
                "Resistencia aeróbica (carrera / circuito)", 0.30,
                "Fuerza de tren superior (flexiones / tracciones)", 0.25,
                "Fuerza de tren inferior y core", 0.20,
                "Agilidad y cambio de dirección", 0.15,
                "Recuperación y control de respiración post-esfuerzo", 0.10));
        repository.save(rubrica("RUB-IF-02", "Técnicas de Defensa Personal", "Instrucción Física",
                "Valora la ejecución de técnicas de defensa, control de agresor y uso proporcional de la fuerza.", "2025.1",
                "Postura de guardia y desplazamiento base", 0.15,
                "Técnicas de bloqueo y esquiva", 0.20,
                "Control de agarres y proyección del agresor", 0.30,
                "Uso proporcional de la fuerza y desescalada", 0.20,
                "Seguridad propia y de terceros durante la intervención", 0.15));
        repository.save(rubrica("RUB-PT-01", "Tiro Estático con Arma de Servicio", "Práctica de Tiro",
                "Evalúa precisión, seguridad en el manejo del arma y cumplimiento de normas de polígono.", "2025.3",
                "Manejo seguro del arma (reglas de oro del polígono)", 0.25,
                "Postura, empuñe y alineación de miras", 0.20,
                "Precisión en serie de tiro estático", 0.30,
                "Control de gatillo y respiración", 0.15,
                "Recarga y continuidad del ejercicio", 0.10));
        repository.save(rubrica("RUB-PT-02", "Tiro en Movimiento y Transiciones", "Práctica de Tiro",
                "Mide disparo en desplazamiento, cambio de cargador y transición de posturas bajo estrés controlado.", "2025.2",
                "Desplazamiento seguro con arma en posición de alerta", 0.20,
                "Precisión en disparos en movimiento", 0.25,
                "Cambio de cargador bajo estrés controlado", 0.20,
                "Transición de posturas (de pie / rodilla / tendido)", 0.20,
                "Cumplimiento de normas de seguridad en todo el recorrido", 0.15));
    }

    private Rubrica rubrica(String codigo, String nombre, String materia, String descripcion, String version,
                            Object... criterios) {
        Rubrica r = new Rubrica(codigo, nombre, materia, descripcion, version);
        for (int i = 0; i < criterios.length; i += 2) {
            r.getCriterios().add(new Criterio((String) criterios[i], (Double) criterios[i + 1], i / 2 + 1));
        }
        return r;
    }
}
