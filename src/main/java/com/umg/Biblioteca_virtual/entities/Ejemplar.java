package com.umg.Biblioteca_virtual.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ejemplares")
@Data
public class Ejemplar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEjemplar;

    // CAMBIO CLAVE: Cambiar a EAGER para que el objeto Libro se cargue inmediatamente.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_libro", nullable = false)
    private Libro libro;

    @Column(name = "codigo_interno", nullable = false, unique = true, length = 50)
    private String codigoInterno;

    @Column(nullable = false, length = 20)
    private String estado = "disponible"; // disponible, prestado, mantenimiento
}
