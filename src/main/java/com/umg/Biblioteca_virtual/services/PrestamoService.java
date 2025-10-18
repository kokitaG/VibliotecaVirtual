package com.umg.Biblioteca_virtual.services;

import com.umg.Biblioteca_virtual.entities.*;
import com.umg.Biblioteca_virtual.Repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class PrestamoService {
    @Autowired private PrestamoRepository prestamoRepository;
    @Autowired private EjemplarRepository ejemplarRepository;
    @Autowired private PoliticaPrestamoRepository politicaRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    /**
     * Implementa la lógica de búsqueda general, llamando al método del repositorio.
     * Es esencial para que el controlador pueda filtrar por ID, usuario o título del libro.
     * @param termino El término de búsqueda (ID, usuario o título del libro).
     * @return Lista de préstamos filtrada.
     */
    public List<Prestamo> buscarPorTermino(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return listarTodos();
        }
        // Llamada al método @Query definido en PrestamoRepository
        return prestamoRepository.buscarPrestamos(termino.trim());
    }

    public List<Prestamo> listarTodos() {
        return prestamoRepository.findAll();
    }

    public List<Prestamo> listarPorEstado(String estado) {
        return prestamoRepository.findByEstado(estado);
    }

    public Optional<Prestamo> buscarPorId(Long id) {
        return prestamoRepository.findById(id);
    }

    @Transactional
    public Prestamo crear(Prestamo prestamo) {
        // 1. VALIDACIÓN Y ASIGNACIÓN DE ENTIDADES RELACIONADAS
        Usuario usuario = usuarioRepository.findById(prestamo.getUsuario().getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado con ID " + prestamo.getUsuario().getIdUsuario()));
        prestamo.setUsuario(usuario);

        PoliticaPrestamo politica = politicaRepository.findById(prestamo.getPolitica().getIdPolitica())
                .orElseThrow(() -> new RuntimeException("Error: Política no encontrada con ID " + prestamo.getPolitica().getIdPolitica()));
        prestamo.setPolitica(politica);

        Ejemplar ejemplar = ejemplarRepository.findById(prestamo.getEjemplar().getIdEjemplar())
                .orElseThrow(() -> new RuntimeException("Error: Ejemplar no encontrado con ID " + prestamo.getEjemplar().getIdEjemplar()));

        if (!"disponible".equals(ejemplar.getEstado())) {
            throw new RuntimeException("El ejemplar no está disponible para préstamo");
        }
        prestamo.setEjemplar(ejemplar);

        // 2. ESTABLECER FECHAS Y ESTADO INICIAL
        if (prestamo.getFechaPrestamo() == null) {
            prestamo.setFechaPrestamo(LocalDateTime.now());
        }
        if (prestamo.getFechaVencimiento() == null) {
            LocalDateTime vencimiento = prestamo.getFechaPrestamo().plusDays(politica.getDiasMaxPrestamo());
            prestamo.setFechaVencimiento(vencimiento);
        }

        // 3. ASIGNAR CUOTA (CORRECCIÓN CLAVE)
        if (prestamo.getCuota() == null || prestamo.getCuota().compareTo(BigDecimal.ZERO) <= 0) {
            // Se utiliza el campo 'costoBase' de la entidad PoliticaPrestamo para establecer la cuota.
            // Esto soluciona el problema de usar BigDecimal. ZERO.
            prestamo.setCuota(politica.getCostoBase());
        }

        // 4. CAMBIAR ESTADO DEL EJEMPLAR
        ejemplar.setEstado("prestado");
        ejemplarRepository.save(ejemplar);

        // 5. GUARDAR PRÉSTAMO
        prestamo.setEstado("activo");
        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public Prestamo actualizar(Long id, Prestamo prestamoDetails) {
        Prestamo prestamoExistente = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado con ID: " + id));

        // ***********************************************
        // AÑADIR LÓGICA DE RECONSTRUCCIÓN DE ENTIDADES RELACIONADAS
        // ***********************************************

        // 1. Reconstruir Usuario
        if (prestamoDetails.getUsuario() != null && prestamoDetails.getUsuario().getIdUsuario() != null) {
            Usuario usuario = usuarioRepository.findById(prestamoDetails.getUsuario().getIdUsuario())
                    .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado con ID " + prestamoDetails.getUsuario().getIdUsuario()));
            prestamoExistente.setUsuario(usuario);
        }

        // 2. Reconstruir Ejemplar
        if (prestamoDetails.getEjemplar() != null && prestamoDetails.getEjemplar().getIdEjemplar() != null) {
            Ejemplar nuevoEjemplar = ejemplarRepository.findById(prestamoDetails.getEjemplar().getIdEjemplar())
                    .orElseThrow(() -> new RuntimeException("Error: Ejemplar no encontrado con ID " + prestamoDetails.getEjemplar().getIdEjemplar()));

            // NOTA: Si el ID del ejemplar está cambiando, esto implica una reasignación.
            // Para simplicidad en un PUT, se asume que solo se reasigna si es necesario.
            prestamoExistente.setEjemplar(nuevoEjemplar);
        }

        // 3. Reconstruir Política
        if (prestamoDetails.getPolitica() != null && prestamoDetails.getPolitica().getIdPolitica() != null) {
            PoliticaPrestamo politica = politicaRepository.findById(prestamoDetails.getPolitica().getIdPolitica())
                    .orElseThrow(() -> new RuntimeException("Error: Política no encontrada con ID " + prestamoDetails.getPolitica().getIdPolitica()));
            prestamoExistente.setPolitica(politica);
        }

        // ***********************************************
        // FIN DE LÓGICA DE RECONSTRUCCIÓN
        // ***********************************************

        // 4. ACTUALIZAR CAMPOS DE DATOS SIMPLES
        if (prestamoDetails.getFechaPrestamo() != null) prestamoExistente.setFechaPrestamo(prestamoDetails.getFechaPrestamo());
        if (prestamoDetails.getFechaVencimiento() != null) prestamoExistente.setFechaVencimiento(prestamoDetails.getFechaVencimiento());
        if (prestamoDetails.getFechaDevolucion() != null) prestamoExistente.setFechaDevolucion(prestamoDetails.getFechaDevolucion());

        if (prestamoDetails.getMora() != null) prestamoExistente.setMora(prestamoDetails.getMora());
        if (prestamoDetails.getCuota() != null) prestamoExistente.setCuota(prestamoDetails.getCuota());

        // 5. LÓGICA DE CAMBIO DE ESTADO
        if (prestamoDetails.getEstado() != null && !prestamoDetails.getEstado().equalsIgnoreCase(prestamoExistente.getEstado())) {
            Ejemplar ejemplar = prestamoExistente.getEjemplar();

            // Si pasa a 'devuelto', liberamos el ejemplar (si no estaba ya devuelto)
            if ("devuelto".equalsIgnoreCase(prestamoDetails.getEstado()) && !"devuelto".equalsIgnoreCase(prestamoExistente.getEstado())) {
                ejemplar.setEstado("disponible");
                ejemplarRepository.save(ejemplar);
            }
            // Si pasa a 'activo' o 'vencido' y el ejemplar estaba disponible, lo ponemos en prestado
            else if (("activo".equalsIgnoreCase(prestamoDetails.getEstado()) || "vencido".equalsIgnoreCase(prestamoDetails.getEstado()))
                    && "disponible".equalsIgnoreCase(ejemplar.getEstado())) {
                ejemplar.setEstado("prestado");
                ejemplarRepository.save(ejemplar);
            }
            // Si pasa a cancelado, también liberamos el ejemplar
            else if ("cancelado".equalsIgnoreCase(prestamoDetails.getEstado())
                    && ("activo".equalsIgnoreCase(prestamoExistente.getEstado()) || "vencido".equalsIgnoreCase(prestamoExistente.getEstado()))) {
                ejemplar.setEstado("disponible");
                ejemplarRepository.save(ejemplar);
            }

            prestamoExistente.setEstado(prestamoDetails.getEstado());
        }

        return prestamoRepository.save(prestamoExistente);
    }

    @Transactional
    public void eliminar(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado con ID: " + id));

        // Si el préstamo estaba activo o vencido, liberamos el ejemplar antes de borrar
        if ("activo".equalsIgnoreCase(prestamo.getEstado()) || "vencido".equalsIgnoreCase(prestamo.getEstado())) {
            Ejemplar ejemplar = prestamo.getEjemplar();
            ejemplar.setEstado("disponible");
            ejemplarRepository.save(ejemplar);
        }

        prestamoRepository.delete(prestamo);
    }


    @Transactional
    public Prestamo registrarDevolucion(Long idPrestamo, LocalDateTime fechaDevolucion) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new RuntimeException("Préstamo no encontrado"));

        if ("devuelto".equalsIgnoreCase(prestamo.getEstado())) {
            throw new RuntimeException("El préstamo ya ha sido devuelto anteriormente.");
        }

        // Calcular mora si hay retraso
        if (fechaDevolucion.isAfter(prestamo.getFechaVencimiento())) {
            long diasRetraso = ChronoUnit.DAYS.between(prestamo.getFechaVencimiento().toLocalDate(), fechaDevolucion.toLocalDate());

            // Usamos la política del préstamo registrado
            PoliticaPrestamo politica = prestamo.getPolitica();

            if (diasRetraso > 0) {
                BigDecimal moraCalculada = politica.getMoraDiaria()
                        .multiply(BigDecimal.valueOf(diasRetraso));

                // Aplicar el límite de multa máxima
                if (moraCalculada.compareTo(politica.getMultaMaxima()) > 0) {
                    moraCalculada = politica.getMultaMaxima();
                }

                prestamo.setMora(moraCalculada);
            } else {
                prestamo.setMora(BigDecimal.ZERO);
            }
        } else {
            prestamo.setMora(BigDecimal.ZERO);
        }

        // Actualizar préstamo
        prestamo.setFechaDevolucion(fechaDevolucion);
        prestamo.setEstado("devuelto");

        // Liberar ejemplar
        Ejemplar ejemplar = prestamo.getEjemplar();
        ejemplar.setEstado("disponible");
        ejemplarRepository.save(ejemplar);

        return prestamoRepository.save(prestamo);
    }

    public List<Prestamo> obtenerVencidos() {
        // En un entorno de producción, esta llamada debería ser precedida por una rutina
        // de actualización de estados vencidos si no se maneja en el query.
        return prestamoRepository.findPrestamosVencidos(LocalDateTime.now());
    }

    public List<Prestamo> obtenerPorVencer(int dias) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime limite = ahora.plusDays(dias);
        return prestamoRepository.findPrestamosPorVencer(ahora, limite);
    }

    public Long contarPorEstado(String estado) {
        return prestamoRepository.countByEstado(estado);
    }
}