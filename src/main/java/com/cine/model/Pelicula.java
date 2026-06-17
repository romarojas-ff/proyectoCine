package com.cine.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "peliculas")
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String genero;
    private int capacidadSala;
    private int entradasVendidas;

    // Constructor vacío requerido por JPA
    public Pelicula() {
    }

    // Constructor completo
    public Pelicula(String titulo, String genero, int capacidadSala, int entradasVendidas) {
        this.titulo = titulo;
        this.genero = genero;
        this.capacidadSala = capacidadSala;
        this.entradasVendidas = entradasVendidas;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getCapacidadSala() {
        return capacidadSala;
    }

    public void setCapacidadSala(int capacidadSala) {
        this.capacidadSala = capacidadSala;
    }

    public int getEntradasVendidas() {
        return entradasVendidas;
    }

    public void setEntradasVendidas(int entradasVendidas) {
        this.entradasVendidas = entradasVendidas;
    }

    /**
     * Método calculado que retorna la cantidad de asientos disponibles.
     * Capacidad de la sala menos las entradas vendidas.
     */
    public int getAsientosDisponibles() {
        return capacidadSala - entradasVendidas;
    }
}
