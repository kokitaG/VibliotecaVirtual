package com.umg.Biblioteca_virtual.services;

import com.umg.Biblioteca_virtual.entities.Reserva;
import com.umg.Biblioteca_virtual.entities.Libro;
import com.umg.Biblioteca_virtual.Repositories.ReservaRepository;
import com.umg.Biblioteca_virtual.Repositories.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {
    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private LibroRepository libroRepository;

    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    public List<Reserva> listarPorEstado(String estado) {
        return reservaRepository.findByEstado(estado);
    }

    public Optional<Reserva> buscarPorId(Long id) {
        return reservaRepository.findById(id);
    }

    @Transactional
    public Reserva crear(Reserva reserva) {
        // Calcular prioridad basándose en reservas existentes
        Libro libro = reserva.getLibro();
        List<Reserva> reservasActivas = reservaRepository
                .findByLibroAndEstadoOrderByPrioridadAscFechaReservaAsc(libro, "activa");

        reserva.setPrioridad(reservasActivas.size() + 1);
        // Establecer la fecha de reserva al momento de la creación
        reserva.setFechaReserva(LocalDateTime.now());
        // Establecer estado inicial si no viene especificado
        if (reserva.getEstado() == null || reserva.getEstado().isEmpty()) {
            reserva.setEstado("activa");
        }
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cumplir(Long idReserva) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        reserva.setEstado("cumplida");
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva cancelar(Long idReserva) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        reserva.setEstado("cancelada");
        return reservaRepository.save(reserva);
    }

    /**
     * Elimina una reserva por ID, lanzando una excepción si no existe.
     */
    @Transactional
    public void eliminar(Long idReserva) {
        if (!reservaRepository.existsById(idReserva)) {
            throw new RuntimeException("Reserva con ID " + idReserva + " no encontrada para eliminar");
        }
        reservaRepository.deleteById(idReserva);
    }

    public List<Reserva> obtenerExpiradas() {
        return reservaRepository.findReservasExpiradas(LocalDateTime.now());
    }

    public Long contarPorEstado(String estado) {
        return reservaRepository.countByEstado(estado);
    }
}