package com.umg.Biblioteca_virtual.services;

import com.umg.Biblioteca_virtual.entities.PoliticaPrestamo;
import com.umg.Biblioteca_virtual.Repositories.PoliticaPrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class PoliticaPrestamoService {
    @Autowired
    private PoliticaPrestamoRepository politicaRepository;

    public List<PoliticaPrestamo> listarTodas() {
        return politicaRepository.findAll();
    }

    public Optional<PoliticaPrestamo> obtenerActiva() {
        return politicaRepository.findByActivaTrue();
    }

    public Optional<PoliticaPrestamo> buscarPorId(Long id) {
        return politicaRepository.findById(id);
    }

    @Transactional
    public PoliticaPrestamo guardar(PoliticaPrestamo politica) {
        // Si la nueva política debe estar activa, desactivar las demás
        if (politica.getActiva()) {
            List<PoliticaPrestamo> todasPoliticas = politicaRepository.findAll();
            for (PoliticaPrestamo p : todasPoliticas) {
                if (!p.getIdPolitica().equals(politica.getIdPolitica())) {
                    p.setActiva(false);
                    politicaRepository.save(p);
                }
            }
        }

        return politicaRepository.save(politica);
    }

    @Transactional
    public PoliticaPrestamo activar(Long id) {
        // Desactivar todas las políticas
        List<PoliticaPrestamo> todasPoliticas = politicaRepository.findAll();
        for (PoliticaPrestamo p : todasPoliticas) {
            p.setActiva(false);
            politicaRepository.save(p);
        }

        // Activar la seleccionada
        PoliticaPrestamo politica = politicaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Política no encontrada"));
        politica.setActiva(true);
        return politicaRepository.save(politica);
    }

    @Transactional
    public void eliminar(Long id) {
        PoliticaPrestamo politica = politicaRepository.findById(id).orElse(null);
        if (politica != null && politica.getActiva()) {
            throw new RuntimeException("No se puede eliminar la política activa");
        }
        politicaRepository.deleteById(id);
    }
}