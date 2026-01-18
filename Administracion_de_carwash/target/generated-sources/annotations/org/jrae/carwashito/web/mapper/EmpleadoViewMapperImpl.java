package org.jrae.carwashito.web.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jrae.carwashito.dominio.dto.EmpleadoDto;
import org.jrae.carwashito.web.view.EmpleadoView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-17T18:32:45-0600",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Oracle Corporation)"
)
@Component
public class EmpleadoViewMapperImpl implements EmpleadoViewMapper {

    @Autowired
    private AdministradorViewMapper administradorViewMapper;

    @Override
    public EmpleadoView fromDto(EmpleadoDto dto) {
        if ( dto == null ) {
            return null;
        }

        EmpleadoView empleadoView = new EmpleadoView();

        empleadoView.setCodigoAdministrador( dto.codigoAdministrador() );
        empleadoView.setCodigo( dto.codigo() );
        empleadoView.setName( dto.name() );
        empleadoView.setLastName( dto.lastName() );
        empleadoView.setAge( dto.age() );
        empleadoView.setAvailability( dto.availability() );
        empleadoView.setSalary( dto.salary() );
        empleadoView.setHireDate( dto.hireDate() );
        empleadoView.setEmail( dto.email() );
        empleadoView.setPhoneNumber( dto.phoneNumber() );
        empleadoView.setPosition( dto.position() );

        return empleadoView;
    }

    @Override
    public List<EmpleadoView> fromDto(Iterable<EmpleadoDto> dtos) {
        if ( dtos == null ) {
            return null;
        }

        List<EmpleadoView> list = new ArrayList<EmpleadoView>();
        for ( EmpleadoDto empleadoDto : dtos ) {
            list.add( fromDto( empleadoDto ) );
        }

        return list;
    }

    @Override
    public EmpleadoDto toDto(EmpleadoView view) {
        if ( view == null ) {
            return null;
        }

        Long codigoAdministrador = null;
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

        codigoAdministrador = administradorViewMapper.map( view.getAdministrador() );
        codigo = view.getCodigo();
        name = view.getName();
        lastName = view.getLastName();
        if ( view.getAge() != null ) {
            age = view.getAge();
        }
        availability = view.isAvailability();
        salary = view.getSalary();
        hireDate = view.getHireDate();
        email = view.getEmail();
        phoneNumber = view.getPhoneNumber();
        position = view.getPosition();

        EmpleadoDto empleadoDto = new EmpleadoDto( codigo, name, lastName, age, availability, salary, hireDate, email, phoneNumber, position, codigoAdministrador );

        return empleadoDto;
    }
}
