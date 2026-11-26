package com.example.taller.controller;

import com.example.taller.model.Averia;
import com.example.taller.model.EstadoReparacion;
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
public class VehiculoController {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private AveriaRepository averiaRepository;

    // GET /api/vehiculos - Listar vehículos (200)
    @GetMapping("/vehiculos")
    public ResponseEntity<List<Vehiculo>> listarVehiculos() {
        List<Vehiculo> vehiculos = vehiculoRepository.findAll();
        return ResponseEntity.ok(vehiculos);
    }

    // GET /api/vehiculos/{id} - Obtener un vehículo por su ID (200, 404)
    @GetMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> obtenerVehiculoPorId(@PathVariable Long id) {
        Optional<Vehiculo> vehiculo = vehiculoRepository.findById(id);
        if (vehiculo.isPresent()) {
            return ResponseEntity.ok(vehiculo.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // POST /api/vehiculos - Crear un vehículo (201)
    @PostMapping("/vehiculos")
    public ResponseEntity<Vehiculo> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        Vehiculo nuevoVehiculo = vehiculoRepository.save(vehiculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoVehiculo);
    }

    // PUT /api/vehiculos/{id} - Modificar un vehículo (200, 404)
    @PutMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> modificarVehiculo(@PathVariable Long id, @RequestBody Vehiculo vehiculoDetalles) {
        Optional<Vehiculo> optionalVehiculo = vehiculoRepository.findById(id);
        if (!optionalVehiculo.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Vehiculo vehiculo = optionalVehiculo.get();
        if (vehiculoDetalles.getMatricula() != null) {
            vehiculo.setMatricula(vehiculoDetalles.getMatricula());
        }
        if (vehiculoDetalles.getMarca() != null) {
            vehiculo.setMarca(vehiculoDetalles.getMarca());
        }
        if (vehiculoDetalles.getModelo() != null) {
            vehiculo.setModelo(vehiculoDetalles.getModelo());
        }
        if (vehiculoDetalles.getAnio() != null) {
            vehiculo.setAnio(vehiculoDetalles.getAnio());
        }

        Vehiculo vehiculoActualizado = vehiculoRepository.save(vehiculo);
        return ResponseEntity.ok(vehiculoActualizado);
    }

    // DELETE /api/vehiculos/{id} - Borrar un vehículo (204, 404, 409)
    @DeleteMapping("/vehiculos/{id}")
    public ResponseEntity<Void> borrarVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> optionalVehiculo = vehiculoRepository.findById(id);
        if (!optionalVehiculo.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        boolean tieneAveriasPendientesOEnReparacion = averiaRepository.existsByVehiculoIdAndEstadoNot(id, EstadoReparacion.TERMINADO);

        if (tieneAveriasPendientesOEnReparacion) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build(); // 409 Conflict
        }

        vehiculoRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // GET /api/vehiculos/{id}/averias - Listar las averías de un vehículo (200, 404)
    @GetMapping("/vehiculos/{id}/averias")
    public ResponseEntity<List<Averia>> listarAveriasDeVehiculo(@PathVariable Long id) {
        Optional<Vehiculo> optionalVehiculo = vehiculoRepository.findById(id);
        if (!optionalVehiculo.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        List<Averia> averias = averiaRepository.findByVehiculoId(id);
        return ResponseEntity.ok(averias);
    }
}