package com.duoc.esfocar.evaluaciones;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "evaluaciones")
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El aspirante es obligatorio")
    private String aspirante;

    @NotBlank(message = "La rúbrica es obligatoria")
    private String rubricaId;

    @NotBlank(message = "El título de la rúbrica es obligatorio")
    private String rubricaTitulo;

    @DecimalMin(value = "1.0", message = "La nota mínima es 1.0")
    @DecimalMax(value = "7.0", message = "La nota máxima es 7.0")
    private double nota;

    @NotBlank(message = "La retroalimentación es obligatoria")
    @Column(length = 2000)
    private String observaciones;

    private long fecha = System.currentTimeMillis();

    public Evaluacion() {
    }

    public Evaluacion(String aspirante, String rubricaId, String rubricaTitulo, double nota, String observaciones) {
        this.aspirante = aspirante;
        this.rubricaId = rubricaId;
        this.rubricaTitulo = rubricaTitulo;
        this.nota = nota;
        this.observaciones = observaciones;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAspirante() { return aspirante; }
    public void setAspirante(String aspirante) { this.aspirante = aspirante; }
    public String getRubricaId() { return rubricaId; }
    public void setRubricaId(String rubricaId) { this.rubricaId = rubricaId; }
    public String getRubricaTitulo() { return rubricaTitulo; }
    public void setRubricaTitulo(String rubricaTitulo) { this.rubricaTitulo = rubricaTitulo; }
    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public long getFecha() { return fecha; }
    public void setFecha(long fecha) { this.fecha = fecha; }
}
