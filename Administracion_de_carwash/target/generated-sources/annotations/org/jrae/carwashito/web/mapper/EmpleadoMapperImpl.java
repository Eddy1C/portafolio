package org.jrae.carwashito.web.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.EmpleadoDto;
import org.jrae.carwashito.dominio.dto.ModEmpleadoDto;
import org.jrae.carwashito.persistence.entity.AdministradorEntity;
import org.jrae.carwashito.persistence.entity.EmpleadoEntity;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:44-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class EmpleadoMapperImpl implements EmpleadoMapper {

    @Override
    public EmpleadoDto toDto(EmpleadoEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long codigo = null;
        String name = null;
        String lastName = null;
        int age = 0;
        boolean availability = false;
        BigDecimal salary = null;
        LocalDate hireDate = null;
        String email = null;
        String phoneNumber = null;
        String position = null;
        Long codigoAdministrador = null;

        codigo = entity.getCodigoEmpleado();
        name = entity.getNombre();
        lastName = entity.getApellido();
        if ( entity.getEdad() != null ) {
            age = entity.getEdad();
        }
        availability = entity.isDisponibilidad();
        salary = entity.getSueldo();
        hireDate = entity.getFechaContratacion();
        email = entity.getCorreo();
        phoneNumber = entity.getTelefono();
        position = entity.getCargo();
        codigoAdministrador = entityAdministradorCodigoAdministrador( entity );

        EmpleadoDto empleadoDto = new EmpleadoDto( codigo, name, lastName, age, availability, salary, hireDate, email, phoneNumber, position, codigoAdministrador );

        return empleadoDto;
    }

    @Override
    public List<EmpleadoDto> toDto(Iterable<EmpleadoEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<EmpleadoDto> list = new ArrayList<EmpleadoDto>();
        for ( EmpleadoEntity empleadoEntity : entities ) {
            list.add( toDto( empleadoEntity ) );
        }

        return list;
    }

    @Override
    public EmpleadoEntity toEntity(EmpleadoDto dto) {
        if ( dto == null ) {
            return null;
        }

        EmpleadoEntity empleadoEntity = new EmpleadoEntity();

        empleadoEntity.setAdministrador( empleadoDtoToAdministradorEntity( dto ) );
        empleadoEntity.setCodigoEmpleado( dto.codigo() );
        empleadoEntity.setNombre( dto.name() );
        empleadoEntity.setApellido( dto.lastName() );
        empleadoEntity.setEdad( dto.age() );
        empleadoEntity.setDisponibilidad( dto.availability() );
        empleadoEntity.setSueldo( dto.salary() );
        empleadoEntity.setFechaContratacion( dto.hireDate() );
        empleadoEntity.setCorreo( dto.email() );
        empleadoEntity.setTelefono( dto.phoneNumber() );
        empleadoEntity.setCargo( dto.position() );

        return empleadoEntity;
    }

    @Override
    public void updateEntityFromDto(ModEmpleadoDto modEmpleadoDto, EmpleadoEntity entity) {
        if ( modEmpleadoDto == null ) {
            return;
        }

        entity.setNombre( modEmpleadoDto.name() );
        entity.setApellido( modEmpleadoDto.lastName() );
        entity.setEdad( modEmpleadoDto.age() );
        if ( modEmpleadoDto.availability() != null ) {
            entity.setDisponibilidad( modEmpleadoDto.availability() );
        }
        entity.setSueldo( modEmpleadoDto.salary() );
        entity.setFechaContratacion( modEmpleadoDto.hireDate() );
        entity.setCorreo( modEmpleadoDto.email() );
        entity.setTelefono( modEmpleadoDto.phoneNumber() );
        entity.setCargo( modEmpleadoDto.position() );
    }

    private Long entityAdministradorCodigoAdministrador(EmpleadoEntity empleadoEntity) {
        AdministradorEntity administrador = empleadoEntity.getAdministrador();
        if ( administrador == null ) {
            return null;
        }
        return administrador.getCodigoAdministrador();
    }

    protected AdministradorEntity empleadoDtoToAdministradorEntity(EmpleadoDto empleadoDto) {
        if ( empleadoDto == null ) {
            return null;
        }

        AdministradorEntity administradorEntity = new AdministradorEntity();

        administradorEntity.setCodigoAdministrador( empleadoDto.codigoAdministrador() );

        return administradorEntity;
    }
}
