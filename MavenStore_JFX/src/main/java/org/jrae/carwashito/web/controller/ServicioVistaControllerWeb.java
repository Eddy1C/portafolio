package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.EstadoServicio;
import org.jrae.carwashito.dominio.repository.ServicioRepository;
import org.jrae.carwashito.web.mapper.ServicioViewMapper;
import org.jrae.carwashito.web.view.ServicioView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequestScoped
@Data
public class ServicioVistaControllerWeb {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ServicioViewMapper servicioViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(ServicioVistaControllerWeb.class);

    private List<ServicioView> serviciosDisponibles;
    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        cargarServiciosDisponibles();
    }

    public void cargarServiciosDisponibles() {
        List<ServicioView> todosLosServicios = servicioViewMapper.fromDto(servicioRepository.obtenerTodo());

        // Filtrar solo los servicios disponibles
        this.serviciosDisponibles = todosLosServicios.stream()
                .filter(servicio -> servicio.getStatus() == EstadoServicio.DISPONIBLE)
                .collect(Collectors.toList());

        logger.info("Servicios disponibles cargados: " + this.serviciosDisponibles.size() + sl);
        this.serviciosDisponibles.forEach(srv -> logger.info(srv.toString() + sl));
    }
}