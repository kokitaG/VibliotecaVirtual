package com.umg.Biblioteca_virtual.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat; // <--- Importar esta

@Entity
@Table(name = "reservas")
@Data
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReserva;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_libro", nullable = false)
    private Libro libro;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva = LocalDateTime.now();

    // ====================================================================
    // 💡 CORRECCIÓN CLAVE: Indica el formato que espera del frontend
    // El formato 'dd/MM/yyyy HH:mm' coincide con '16/10/2025 00:00'
    // ====================================================================
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(nullable = false)
    private Integer prioridad = 1;

    @Column(nullable = false, length = 20)
    private String estado = "activa"; // activa, cumplida, expirada, cancelada
}