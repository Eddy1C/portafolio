package org.jrae.carwashito.web.mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoReserva;
import org.jrae.carwashito.dominio.MetodoPago;
import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.web.view.ClienteView;
import org.jrae.carwashito.web.view.EmpleadoView;
import org.jrae.carwashito.web.view.PrecioVehiculoView;
import org.jrae.carwashito.web.view.ReservaView;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:44-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ReservaViewMapperImpl implements ReservaViewMapper {

    @Override
    public List<ReservaView> fromDto(Iterable<ReservaDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<ReservaView> list = new ArrayList<ReservaView>();
        for ( ReservaDto reservaDto : dtos ) {
            list.add( reservaDtoToReservaView( reservaDto ) );
        }

        return list;
    }

    @Override
    public ReservaDto toDto(ReservaView view) {
        if ( view == null ) {
            return null;
        }

        Long codigo = null;
        Long employeeId = null;
        Long clientId = null;
        Long vehicleId = null;
        MetodoPago payMethod = null;
        EstadoReserva status = null;
        LocalDate date = null;
        Integer hour = null;
        String description = null;
        LocalDateTime inicioServicio = null;

        codigo = view.getCodigoReserva();
        employeeId = viewEmpleadoCodigo( view );
        clientId = viewClienteCodigoCliente( view );
        vehicleId = viewPrecioVehiculoCodigoVehiculo( view );
        payMethod = MetodoPagoMapper.generarMetodoPago( view.getMetodoPago() );
        status = EstadoReservaMapper.generarEstadoReserva( view.getEstado() );
        date = view.getFecha();
        hour = view.getHora();
        description = view.getDescripcion();
        inicioServicio = view.getInicioServicio();

        ReservaDto reservaDto = new ReservaDto( codigo, vehicleId, clientId, employeeId, payMethod, status, date, hour, description, inicioServicio );

        return reservaDto;
    }

    protected ReservaView reservaDtoToReservaView(ReservaDto reservaDto) {
        if ( reservaDto == null ) {
            return null;
        }

        ReservaView reservaView = new ReservaView();

        reservaView.setInicioServicio( reservaDto.inicioServicio() );

        return reservaView;
    }

    private Long viewEmpleadoCodigo(ReservaView reservaView) {
        EmpleadoView empleado = reservaView.getEmpleado();
        if ( empleado == null ) {
            return null;
        }
        return empleado.getCodigo();
    }

    private Long viewClienteCodigoCliente(ReservaView reservaView) {
        ClienteView cliente = reservaView.getCliente();
        if ( cliente == null ) {
            return null;
        }
        return cliente.getCodigoCliente();
    }

    private Long viewPrecioVehiculoCodigoVehiculo(ReservaView reservaView) {
        PrecioVehiculoView precioVehiculo = reservaView.getPrecioVehiculo();
        if ( precioVehiculo == null ) {
            return null;
        }
        return precioVehiculo.getCodigoVehiculo();
    }
}
