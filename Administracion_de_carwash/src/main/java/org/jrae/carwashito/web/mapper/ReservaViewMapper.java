package org.jrae.carwashito.web.mapper;

import org.jrae.carwashito.dominio.MetodoPago;
import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.web.view.ClienteView;
import org.jrae.carwashito.web.view.EmpleadoView;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
import org.jrae.carwashito.web.view.ReservaView;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {MetodoPagoMapper.class, EstadoReservaMapper.class})
public interface ReservaViewMapper {

    default ReservaView fromDto(ReservaDto dto, EmpleadoView empleadoView,
                                ClienteView clienteView, PrecioVehiculoView precioVehiculoView) {
        ReservaView view = new ReservaView();
        view.setCodigoReserva(dto.codigo());

        // Usar el MetodoPagoMapper existente para convertir
        if (dto.payMethod() != null) {
            view.setMetodoPago(MetodoPagoMapper.generarPayMethod(dto.payMethod()));
        }

        // Usar el EstadoReservaMapper para convertir
        if (dto.status() != null) {
            view.setEstado(EstadoReservaMapper.generarEstadoString(dto.status()));
        }

        view.setFecha(dto.date());
        view.setHora(dto.hour());
        view.setDescripcion(dto.description());
        view.setInicioServicio(dto.inicioServicio());  // NUEVO
        view.setEmpleado(empleadoView);
        view.setCliente(clienteView);
        view.setPrecioVehiculo(precioVehiculoView);
        return view;
    }

    List<ReservaView> fromDto(Iterable<ReservaDto> dtos);

    @Mapping(source = "codigoReserva", target = "codigo")
    @Mapping(source = "empleado.codigo", target = "employeeId")
    @Mapping(source = "cliente.codigoCliente", target = "clientId")
    @Mapping(source = "precioVehiculo.codigoVehiculo", target = "vehicleId")
    @Mapping(source = "metodoPago", target = "payMethod", qualifiedByName = "generarMetodoPago")
    @Mapping(source = "estado", target = "status", qualifiedByName = "generarEstadoReserva")
    @Mapping(source = "fecha", target = "date")
    @Mapping(source = "hora", target = "hour")
    @Mapping(source = "descripcion", target = "description")
    @Mapping(source = "inicioServicio", target = "inicioServicio")  // NUEVO
    ReservaDto toDto(ReservaView view);
}