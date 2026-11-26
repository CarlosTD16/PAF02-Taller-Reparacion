package com.example.taller.repository;

import com.example.taller.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    Optional<Vehiculo> findByMatriculaIgnoreCase(String matricula);
    boolean existsByMatriculaIgnoreCase(String matricula);
}