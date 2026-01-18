package org.jrae.carwashito.web.mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.EstadoReserva;
import org.jrae.carwashito.dominio.MetodoPago;
import org.jrae.carwashito.dominio.dto.ReservaDto;
import org.jrae.carwashito.persistence.entity.ClienteEntity;
import org.jrae.carwashito.persistence.entity.EmpleadoEntity;
import org.jrae.carwashito.persistence.entity.PrecioVehiculo;
import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:44-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class ReservaMapperImpl implements ReservaMapper {

    @Override
    public ReservaDto toDto(ReservaEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long codigo = null;
        Long vehicleId = null;
        Long employeeId = null;
        Long clientId = null;
        MetodoPago payMethod = null;
        EstadoReserva status = null;
        LocalDate date = null;
        Integer hour = null;
        String description = null;
        LocalDateTime inicioServicio = null;

        codigo = entity.getCodigoReserva();
        vehicleId = entityPrecioVehiculoCodigoVehiculo( entity );
        employeeId = entityEmpleadosCodigoEmpleado( entity );
        clientId = entityClientesCodigoCliente( entity );
        payMethod = MetodoPagoMapper.generarMetodoPago( entity.getMetodoPago() );
        status = EstadoReservaMapper.generarEstadoReserva( entity.getEstado() );
        date = entity.getFecha();
        hour = entity.getHora();
        description = entity.getDescripcion();
        inicioServicio = entity.getInicioServicio();

        ReservaDto reservaDto = new ReservaDto( codigo, vehicleId, clientId, employeeId, payMethod, status, date, hour, description, inicioServicio );

        return reservaDto;
    }

    @Override
    public List<ReservaDto> toDto(Iterable<ReservaEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<ReservaDto> list = new ArrayList<ReservaDto>();
        for ( ReservaEntity reservaEntity : entities ) {
            list.add( toDto( reservaEntity ) );
        }

        return list;
    }

    @Override
    public ReservaEntity toEntity(ReservaDto reservaDto) {
        if ( reservaDto == null ) {
            return null;
        }

        ReservaEntity reservaEntity = new ReservaEntity();

        reservaEntity.setPrecioVehiculo( reservaDtoToPrecioVehiculo( reservaDto ) );
        reservaEntity.setEmpleados( reservaDtoToEmpleadoEntity( reservaDto ) );
        reservaEntity.setClientes( reservaDtoToClienteEntity( reservaDto ) );
        reservaEntity.setMetodoPago( MetodoPagoMapper.generarPayMethod( reservaDto.payMethod() ) );
        reservaEntity.setEstado( EstadoReservaMapper.generarEstadoString( reservaDto.status() ) );
        reservaEntity.setCodigoReserva( reservaDto.codigo() );
        reservaEntity.setFecha( reservaDto.date() );
        reservaEntity.setHora( reservaDto.hour() );
        reservaEntity.setDescripcion( reservaDto.description() );
        reservaEntity.setInicioServicio( reservaDto.inicioServicio() );

        return reservaEntity;
    }

    @Override
    public void updateEntityFromDto(ReservaDto reservaDto, ReservaEntity reservaEntity) {
        if ( reservaDto == null ) {
            return;
        }

        reservaEntity.setInicioServicio( reservaDto.inicioServicio() );
    }

    private Long entityPrecioVehiculoCodigoVehiculo(ReservaEntity reservaEntity) {
        PrecioVehiculo precioVehiculo = reservaEntity.getPrecioVehiculo();
        if ( precioVehiculo == null ) {
            return null;
        }
        return precioVehiculo.getCodigoVehiculo();
    }

    private Long entityEmpleadosCodigoEmpleado(ReservaEntity reservaEntity) {
        EmpleadoEntity empleados = reservaEntity.getEmpleados();
        if ( empleados == null ) {
            return null;
        }
        return empleados.getCodigoEmpleado();
    }

    private Long entityClientesCodigoCliente(ReservaEntity reservaEntity) {
        ClienteEntity clientes = reservaEntity.getClientes();
        if ( clientes == null ) {
            return null;
        }
        return clientes.getCodigoCliente();
    }

    protected PrecioVehiculo reservaDtoToPrecioVehiculo(ReservaDto reservaDto) {
        if ( reservaDto == null ) {
            return null;
        }

        PrecioVehiculo precioVehiculo = new PrecioVehiculo();

        precioVehiculo.setCodigoVehiculo( reservaDto.vehicleId() );

        return precioVehiculo;
    }

    protected EmpleadoEntity reservaDtoToEmpleadoEntity(ReservaDto reservaDto) {
        if ( reservaDto == null ) {
            return null;
        }

        EmpleadoEntity empleadoEntity = new EmpleadoEntity();

        empleadoEntity.setCodigoEmpleado( reservaDto.employeeId() );

        return empleadoEntity;
    }

    protected ClienteEntity reservaDtoToClienteEntity(ReservaDto reservaDto) {
        if ( reservaDto == null ) {
            return null;
        }

        ClienteEntity clienteEntity = new ClienteEntity();

        if ( reservaDto.clientId() != null ) {
            clienteEntity.setCodigoCliente( reservaDto.clientId() );
        }

        return clienteEntity;
    }
}
