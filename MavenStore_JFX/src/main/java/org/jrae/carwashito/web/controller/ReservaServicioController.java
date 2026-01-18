package org.jrae.carwashito.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.dominio.service.ReservaServicioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/reservaServicios")
@Tag(name = "ReservaServicios", description = "Opciones (CRUD) sobre las asociaciones Reserva-Servicio")
public class ReservaServicioController {
    private final ReservaServicioService reservaServicioService;

    public ReservaServicioController(ReservaServicioService reservaServicioService) {
        this.reservaServicioService = reservaServicioService;
    }

    @GetMapping
    @Operation(description = "Retorna todas las Asociaciones Reserva-Servicio")
    public ResponseEntity<List<ReservaServicioDto>> obtenerTodo() {
        return ResponseEntity.ok(this.reservaServicioService.obtenerTodo());
    }

    @GetMapping("{codigo}")
    @Operation(
            summary = "Obtener una Asociación Reserva-Servicio a travez de su identificador",
            description = "Retorna la Asociación que conincida con el identificador envido",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Asociación fue encontrada con exito "),
                    @ApiResponse(responseCode = "404", description = "Asociación no encontrada", content = @Content)
            }
    )
    public ResponseEntity<ReservaServicioDto> obtenerReservaServicioPorCodigo
            (@Parameter(description = "Identificador de la Asociación a buscar", example = "10")
             @PathVariable Long codigo){
        return  ResponseEntity.ok(this.reservaServicioService.obtenerReservaServicioPorCodigo(codigo));
    }

    @PostMapping
    @Operation(description = "Guarda una nueva Asociación Reserva-Servicio")
    public ResponseEntity<ReservaServicioDto>guardarReservaServicio
            (@RequestBody @Valid ReservaServicioDto reservaServicioDto){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.reservaServicioService.guardarReservaServicio(reservaServicioDto));
    }

    @PutMapping("{codigo}")
    @Operation(description = "Modifica los metadatos de la Asociación Reserva-Servicio")
    public ResponseEntity<ReservaServicioDto> modificarReservaServicio
            (@Parameter(description = "Id de la Asociación a modificar", example = "10")@PathVariable Long codigo, @RequestBody @Valid ModReservaServicioDto modReservaServicioDto){
        return ResponseEntity.ok(this.reservaServicioService.modificarReservaServicio(codigo, modReservaServicioDto));
    }

    @DeleteMapping("{codigo}")
    @Operation(description = "Elimina la Asociación Reserva-Servicio")
    public ResponseEntity<ReservaServicioDto> eliminarReservaServicio (@Parameter(description = "Id de la Asociación a eliminar", example = "10")@PathVariable Long codigo) {
        reservaServicioService.eliminarReservaServicio(codigo);
        return ResponseEntity.noContent().build();
    }
}