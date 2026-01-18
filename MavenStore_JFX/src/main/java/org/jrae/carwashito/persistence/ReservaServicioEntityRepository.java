package org.jrae.carwashito.persistence;

import org.jrae.carwashito.dominio.dto.ModReservaServicioDto;
import org.jrae.carwashito.dominio.dto.ReservaServicioDto;
import org.jrae.carwashito.dominio.exception.ReservaServicioNoExisteException;
import org.jrae.carwashito.dominio.repository.ReservaServicioRepository;
import org.jrae.carwashito.persistence.crud.CrudReservaEntity;
import org.jrae.carwashito.persistence.crud.CrudReservaServicioEntity;
import org.jrae.carwashito.persistence.crud.CrudServicioEntity;
import org.jrae.carwashito.persistence.entity.ReservaEntity;
import org.jrae.carwashito.persistence.entity.ReservaServicioEntity;
import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.jrae.carwashito.web.mapper.ReservaServicioMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ReservaServicioEntityRepository implements ReservaServicioRepository {
    private final CrudReservaServicioEntity crudReservaServicio;
    private final CrudReservaEntity crudReserva;
    private final CrudServicioEntity crudServicio;
    private final ReservaServicioMapper reservaServicioMapper;

    public ReservaServicioEntityRepository(
            CrudReservaServicioEntity crudReservaServicio,
            CrudReservaEntity crudReserva,
            CrudServicioEntity crudServicio,
            ReservaServicioMapper reservaServicioMapper
    ){
        this.crudReservaServicio = crudReservaServicio;
        this.crudReserva = crudReserva;
        this.crudServicio = crudServicio;
        this.reservaServicioMapper = reservaServicioMapper;
    }

    @Override
    public List<ReservaServicioDto> obtenerTodo() {
        return this.reservaServicioMapper.toDto(this.crudReservaServicio.findAll());
    }

    @Override
    public ReservaServicioDto obtenerReservaServicioPorCodigo(Long codigoReservaServicio) {
        ReservaServicioEntity reservaServicio = this.crudReservaServicio.findById(codigoReservaServicio).orElse(null);
        if (reservaServicio == null) {
            // Asumimos que esta excepción ha sido creada
            throw new ReservaServicioNoExisteException(codigoReservaServicio);
        }else {
            return this.reservaServicioMapper.toDto(reservaServicio);
        }
    }

    @Override
    public ReservaServicioDto guardarReservaServicio(ReservaServicioDto reservaServicioDto) {
        ReservaServicioEntity reservaServicioEntity = this.reservaServicioMapper.toEntity(reservaServicioDto);

        if (reservaServicioDto.codigoReserva() != null) {
            ReservaEntity reservaEntity = new ReservaEntity();
            reservaEntity.setCodigoReserva(reservaServicioDto.codigoReserva().longValue());
            reservaServicioEntity.setReserva(reservaEntity);
        }
        if (reservaServicioDto.codigoServicio() != null) {
            ServicioEntity servicioEntity = new ServicioEntity();
            servicioEntity.setCodigoServicio(reservaServicioDto.codigoServicio());
            reservaServicioEntity.setServicio(servicioEntity);
        }

        ReservaServicioEntity guardado = this.crudReservaServicio.save(reservaServicioEntity);
        return reservaServicioMapper.toDto(guardado);
    }

    @Override
    public ReservaServicioDto modificarReservaServicio(Long codigoReservaServicio, ModReservaServicioDto modReservaServicioDto) {
        ReservaServicioEntity reservaServicioEntity = this.crudReservaServicio.findById(codigoReservaServicio).orElse(null);

        if (reservaServicioEntity == null) {
            throw new ReservaServicioNoExisteException(codigoReservaServicio);
        }

        // Obtener entidades gestionadas desde la base de datos
        ReservaEntity reserva = this.crudReserva.findById(modReservaServicioDto.codigoReserva()).orElse(null);
        ServicioEntity servicio = this.crudServicio.findById(modReservaServicioDto.codigoServicio()).orElse(null);

        reservaServicioEntity.setReserva(reserva);
        reservaServicioEntity.setServicio(servicio);

        ReservaServicioEntity guardado = this.crudReservaServicio.save(reservaServicioEntity);
        return this.reservaServicioMapper.toDto(guardado);
        /*if (reservaServicioEntity == null) {
            throw new ReservaServicioNoExisteException(codigoReservaServicio);
        } else {
            this.reservaServicioMapper.updateEntityFromDto(modReservaServicioDto, reservaServicioEntity);

            if (modReservaServicioDto.codigoReserva() != null) {
                ReservaEntity reserva = new ReservaEntity();
                reserva.setCodigoReserva(modReservaServicioDto.codigoReserva());
                reservaServicioEntity.setReserva(reserva);
            }
            // No se modifica el códigoServicio en este ejemplo simplificado, pero la lógica sería similar
            if (modReservaServicioDto.codigoServicio() != null) {
                ServicioEntity servicio = new ServicioEntity();
                servicio.setCodigoServicio(modReservaServicioDto.codigoServicio());
                reservaServicioEntity.setServicio(servicio);
            }

            ReservaServicioEntity guardado = this.crudReservaServicio.save(reservaServicioEntity);
            return this.reservaServicioMapper.toDto(guardado);
        }*/
    }

    @Override
    public void eliminarReservaServicio(Long codigoReservaServicio){
        ReservaServicioEntity reservaServicio = this.crudReservaServicio.findById(codigoReservaServicio).orElse(null);

        if (reservaServicio == null) {
            throw new ReservaServicioNoExisteException(codigoReservaServicio);
        }else{
            this.crudReservaServicio.deleteById(codigoReservaServicio);
        }
    }
}
