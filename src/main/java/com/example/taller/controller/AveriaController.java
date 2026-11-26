package com.example.taller.controller;

import com.example.taller.model.Averia;
import com.example.taller.model.Vehiculo;
import com.example.taller.repository.AveriaRepository;
import com.example.taller.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AveriaController {

    @Autowired
    private AveriaRepository averiaRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    // GET /api/averias - Listar averías (200)
    @GetMapping("/averias")
    public ResponseEntity<List<Averia>> listarAverias() {
        List<Averia> averias = averiaRepository.findAll();
        return ResponseEntity.ok(averias);
    }

    // GET /api/averias/{id} - Obtener una avería por su ID (200, 404)
    @GetMapping("/averias/{id}")
    public ResponseEntity<Averia> obtenerAveriaPorId(@PathVariable Long id) {
        Optional<Averia> averia = averiaRepository.findById(id);
        if (averia.isPresent()) {
            return ResponseEntity.ok(averia.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // POST /api/averias - Crear una avería para un vehículo (201, 400, 404)
    @PostMapping("/averias")
    public ResponseEntity<Averia> crearAveria(@RequestBody Averia averia) {
        // Si no se indica ningún vehículo o viene sin ID -> 400 Bad Request
        if (averia.getVehiculo() == null || averia.getVehiculo().getId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        // Buscar si el vehículo existe
        Optional<Vehiculo> optionalVehiculo = vehiculoRepository.findById(averia.getVehiculo().getId());
        if (!optionalVehiculo.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 si el vehículo no existe
        }

        Vehiculo vehiculo = optionalVehiculo.get();

        // Sincronización bidireccional usando el método del Vehículo
        vehiculo.addAveria(averia);

        // Guardar la avería
        Averia nuevaAveria = averiaRepository.save(averia);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaAveria);
    }

    // PUT /api/averias/{id} - Modificar una avería (200, 404) -> Solo descripcion y estado
    @PutMapping("/averias/{id}")
    public ResponseEntity<Averia> modificarAveria(@PathVariable Long id, @RequestBody Averia averiaDetalles) {
        Optional<Averia> optionalAveria = averiaRepository.findById(id);
        if (!optionalAveria.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Averia averia = optionalAveria.get();
        if (averiaDetalles.getDescripcion() != null) {
            averia.setDescripcion(averiaDetalles.getDescripcion());
        }
        if (averiaDetalles.getEstado() != null) {
            averia.setEstado(averiaDetalles.getEstado());
        }

        Averia averiaActualizada = averiaRepository.save(averia);
        return ResponseEntity.ok(averiaActualizada);
    }

    // DELETE /api/averias/{id} - Borrar una avería (204, 404)
    @DeleteMapping("/averias/{id}")
    public ResponseEntity<Void> borrarAveria(@PathVariable Long id) {
        Optional<Averia> optionalAveria = averiaRepository.findById(id);
        if (!optionalAveria.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Averia averia = optionalAveria.get();

        // Sincronización bidireccional al quitar la avería del vehículo
        if (averia.getVehiculo() != null) {
            averia.getVehiculo().removeAveria(averia);
        }

        averiaRepository.delete(averia);
        return ResponseEntity.noContent().build();
    }
}