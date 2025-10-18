package com.umg.Biblioteca_virtual.entities;

//import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "prestamos")
@Data
public class Prestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrestamo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    //@JsonManagedReference // Permite serialización
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ejemplar", nullable = false)
   //@JsonManagedReference // Permite serialización
    private Ejemplar ejemplar;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_politica", nullable = false)
   // @JsonManagedReference // Permite serialización
    private PoliticaPrestamo politica;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDateTime fechaPrestamo;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDateTime fechaVencimiento;

    @Column(name = "fecha_devolucion")
    private LocalDateTime fechaDevolucion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cuota;

    @Column(precision = 10, scale = 2)
    private BigDecimal mora = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String estado = "activo";
}