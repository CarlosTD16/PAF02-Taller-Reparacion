package com.example.taller.repository;

import com.example.taller.model.Averia;
import com.example.taller.model.EstadoReparacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AveriaRepository extends JpaRepository<Averia, Long> {
    List<Averia> findByVehiculoId(Long vehiculoId);
    List<Averia> findByEstado(EstadoReparacion estado);
    boolean existsByVehiculoIdAndEstadoNot(Long vehiculoId, EstadoReparacion estado);
}