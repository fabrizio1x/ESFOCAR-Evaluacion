package com.duoc.esfocar.rubricas;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "criterios")
public class Criterio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La descripción del criterio es obligatoria")
    private String descripcion;

    @DecimalMin(value = "0.01", message = "La ponderación debe ser mayor a 0")
    @DecimalMax(value = "1.0", message = "La ponderación no puede superar 1")
    private double ponderacion;

    private int orden;

    public Criterio() {
    }

    public Criterio(String descripcion, double ponderacion, int orden) {
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPonderacion() { return ponderacion; }
    public void setPonderacion(double ponderacion) { this.ponderacion = ponderacion; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
}
