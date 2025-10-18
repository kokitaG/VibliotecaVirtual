package com.umg.Biblioteca_virtual.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "politicas") // <-- AJUSTADO: Apunta a la tabla 'politicas' de tu script DDL
@Data
public class PoliticaPrestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPolitica;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "dias_max_prestamo", nullable = false)
    private Integer diasMaxPrestamo;

    // CAMPO AÑADIDO: Requerido por PrestamoService.java para establecer la cuota base.
    @Column(name = "costo_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoBase;

    @Column(name = "mora_diaria", nullable = false, precision = 10, scale = 2)
    private BigDecimal moraDiaria;

    @Column(name = "multa_maxima", nullable = false, precision = 10, scale = 2)
    private BigDecimal multaMaxima;

    @Column(nullable = false)
    private Boolean activa = false;
}
