package com.umg.Biblioteca_virtual.Repositories;

import com.umg.Biblioteca_virtual.entities.PoliticaPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PoliticaPrestamoRepository extends JpaRepository<PoliticaPrestamo, Long> {
    Optional<PoliticaPrestamo> findByActivaTrue();
}