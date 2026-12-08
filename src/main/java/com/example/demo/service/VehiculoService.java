package com.example.demo.service;

import com.example.demo.entity.VehiculoEntity;
import com.example.demo.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehiculoService {

    public static final List<String> ENCARGADOS_DISPONIBLES = List.of(
            "Garay Llaja, Leonardo",
            "Aquino Ramirez, Richard",
            "Magariño Raymondi, Kevin",
            "Ortiz Gonzales, Derek ",
            "Vivanco Mercado, Joel"
    );

    public static final List<String> TIPOS_VEHICULO = List.of(
            "Moto",
            "Carro",
            "Furgoneta"
    );

    private final VehiculoRepository vehiculoRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<VehiculoEntity> listarTodos() {
        return vehiculoRepository.findAllByOrderByIdDesc();
    }

    @Transactional(readOnly = true)
    public List<VehiculoEntity> listarActivos() {
        return vehiculoRepository.findByActivoTrueOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public VehiculoEntity buscarPorId(Long id) {
        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehículo no encontrado: " + id));
    }

    @Transactional
    public String guardarVehiculo(String nombre,
                                  String placa,
                                  String tipoVehiculo,
                                  String tamano,
                                  String clasificacion,
                                  String encargado) {
        if (nombre == null || nombre.isBlank()) {
            return "Ingresa un nombre para el vehículo";
        }
        if (placa == null || placa.isBlank()) {
            return "Ingresa la placa del vehículo";
        }
        String placaLimpia = placa.trim().toUpperCase();
        if (vehiculoRepository.existsByPlacaIgnoreCase(placaLimpia)) {
            return "Ya existe un vehículo registrado con la placa " + placaLimpia;
        }
        if (tipoVehiculo == null || !TIPOS_VEHICULO.contains(tipoVehiculo)) {
            return "Selecciona un tipo de vehículo válido";
        }
        if (tamano == null || tamano.isBlank()) {
            return "Ingresa el tamaño del vehículo";
        }
        if (clasificacion == null || clasificacion.isBlank()) {
            return "Ingresa la clasificación del vehículo";
        }
        if (encargado == null || !ENCARGADOS_DISPONIBLES.contains(encargado)) {
            return "Selecciona un encargado válido";
        }

        VehiculoEntity vehiculo = new VehiculoEntity();
        vehiculo.setNombre(nombre.trim());
        vehiculo.setPlaca(placaLimpia);
        vehiculo.setTipoVehiculo(tipoVehiculo);
        vehiculo.setTamano(tamano.trim());
        vehiculo.setClasificacion(clasificacion.trim());
        vehiculo.setEncargado(encargado);
        vehiculo.setActivo(true);

        vehiculoRepository.save(vehiculo);
        return null;
    }

    @Transactional
    public void cambiarEstadoActivo(Long id) {
        VehiculoEntity vehiculo = buscarPorId(id);
        vehiculo.setActivo(!Boolean.TRUE.equals(vehiculo.getActivo()));
        vehiculoRepository.save(vehiculo);
    }
}