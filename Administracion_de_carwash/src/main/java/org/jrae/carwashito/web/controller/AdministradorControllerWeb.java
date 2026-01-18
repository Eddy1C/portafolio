package org.jrae.carwashito.web.controller;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import lombok.Data;
import org.jrae.carwashito.dominio.dto.AdministradorDto;
import org.jrae.carwashito.dominio.dto.ModAdministradorDto; // Importar ModAdministradorDto
import org.jrae.carwashito.dominio.repository.AdministradorRepository;
import org.jrae.carwashito.web.mapper.AdministradorViewMapper;
import org.jrae.carwashito.web.view.AdministradorView;
import org.primefaces.PrimeFaces;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
@Data
@ViewScoped
public class AdministradorControllerWeb implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private AdministradorViewMapper administradorViewMapper;

    private static final Logger logger = LoggerFactory.getLogger(AdministradorControllerWeb.class);

    private List<AdministradorView> administradores;
    private AdministradorView administradorSeleccionado;
    private final String sl = System.lineSeparator();

    @PostConstruct
    public void init() {
        cargarDatos();
    }

    public void cargarDatos() {
        try {
            this.administradores = administradorViewMapper.fromDto(administradorRepository.obtenerTodo());
            this.administradores.forEach(adm -> logger.info(adm.toString() + sl));
        } catch (Exception e) {
            logger.error("Error al cargar datos de administradores: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar los datos."));
        }
    }

    public void agregarAdministrador() {
        this.administradorSeleccionado = new AdministradorView();
        logger.info("Preparando nuevo administrador");
    }

    // Método setter para crear copia profunda y manejar la edición
    public void setAdministradorSeleccionado(AdministradorView admin) {
        logger.info("========== SETTER ADMINISTRADOR SELECCIONADO ==========");
        if (admin == null) {
            this.administradorSeleccionado = new AdministradorView();
            return;
        }

        // Crear una copia profunda para evitar modificar la tabla directamente
        this.administradorSeleccionado = new AdministradorView();
        this.administradorSeleccionado.setCodigoAdministrador(admin.getCodigoAdministrador());
        this.administradorSeleccionado.setName(admin.getName());
        this.administradorSeleccionado.setLastName(admin.getLastName());
        this.administradorSeleccionado.setPassword(admin.getPassword());
        this.administradorSeleccionado.setEmail(admin.getEmail());
        this.administradorSeleccionado.setPhoneNumber(admin.getPhoneNumber());
        this.administradorSeleccionado.setEstado(admin.getEstado()); // Copiar el estado

        logger.info("Administrador seleccionado FINAL: " + this.administradorSeleccionado);
        logger.info("========== FIN SETTER ==========");
    }

    public void guardarAdministrador() {
        logger.info("========== INICIANDO GUARDADO ==========");

        if (this.administradorSeleccionado == null) {
            logger.error("ERROR: administradorSeleccionado es NULL");
            return;
        }

        try {
            // 1. Convertir la View a DTO
            var dto = administradorViewMapper.toDto(this.administradorSeleccionado);

            // Lógica de validación de contraseña simple (si el ID es null, debe ser nueva)
            if (dto.codigoAdministrador() == null && (dto.password() == null || dto.password().isEmpty())) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "La contraseña es obligatoria para un nuevo registro."));
                return;
            }

            if (dto.codigoAdministrador() == null) {
                // CREAR nuevo administrador
                AdministradorDto guardado = administradorRepository.guardarAdministradores(dto);
                this.administradorSeleccionado.setCodigoAdministrador(guardado.codigoAdministrador());
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Administrador agregado."));
            } else {
                // ACTUALIZAR administrador existente
                // Nota: Usamos ModAdministradorDto para la modificación
                var modDto = convertirAModAdministradorDto(dto);
                administradorRepository.modificarAdministradores(dto.codigoAdministrador(), modDto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Administrador actualizado."));
            }

            // Recargar datos y cerrar modal
            this.cargarDatos();

            PrimeFaces.current().executeScript("PF('ventanaModalAdministrador').hide()");
            PrimeFaces.current().ajax().update(
                    "formulario-administradores:mensaje_emergente",
                    "formulario-administradores:tabla-administrador"
            );

            this.administradorSeleccionado = null;
            logger.info("========== GUARDADO EXITOSO ==========");

        } catch (Exception e) {
            logger.error("Error al guardar administrador: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al guardar el administrador: " + e.getMessage()));
        }
    }

    /**
     * Convierte un AdministradorDto (completo) a ModAdministradorDto (para edición)
     * @param dto El DTO completo obtenido de la vista.
     * @return ModAdministradorDto
     */
    private ModAdministradorDto convertirAModAdministradorDto(AdministradorDto dto) {
        return new ModAdministradorDto(
                dto.name(),
                dto.lastName(),
                dto.email(),
                dto.password(),
                dto.phoneNumber(),
                dto.status() // Asegurar que el estado se incluye
        );
    }

    public void eliminarAdministrador() {
        if (this.administradorSeleccionado == null) return;

        try {
            var dto = administradorViewMapper.toDto(this.administradorSeleccionado);
            logger.info("Administrador a eliminar: " + dto + sl);

            administradorRepository.eliminarAdministradores(dto.codigoAdministrador());
            this.administradores.remove(this.administradorSeleccionado);

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Administrador eliminado correctamente."));

            PrimeFaces.current().ajax().update(
                    "formulario-administradores:mensaje_emergente",
                    "formulario-administradores:tabla-administrador"
            );

            this.administradorSeleccionado = null;

        } catch (Exception e) {
            logger.error("Error al eliminar administrador: " + e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
                            "Ocurrió un error al eliminar: " + e.getMessage()));
        }
    }
}