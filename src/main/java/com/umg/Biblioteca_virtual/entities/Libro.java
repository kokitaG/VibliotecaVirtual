package com.umg.Biblioteca_virtual.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "libros")
@Data
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idLibro;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 100)
    private String autor;

    @Column(length = 100)
    private String editorial;

    @Column(length = 20)
    private String isbn;

    @Column(length = 50)
    private String categoria;

    @Column(name = "total_ejemplares", nullable = false)
    private Integer totalEjemplares; // ¡CORREGIDO! Ya no se inicializa a 0 aquí
}