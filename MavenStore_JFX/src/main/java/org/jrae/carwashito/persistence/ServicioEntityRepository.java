package org.jrae.carwashito.persistence;

import org.jrae.carwashito.dominio.dto.ModServicioDto;
import org.jrae.carwashito.dominio.dto.ServicioDto;
import org.jrae.carwashito.dominio.exception.ServicioNoExisteException;
import org.jrae.carwashito.dominio.exception.ServicioYaExisteException;
import org.jrae.carwashito.dominio.repository.ServicioRepository;
import org.jrae.carwashito.persistence.crud.CrudServicioEntity;
import org.jrae.carwashito.persistence.entity.ServicioEntity;
import org.jrae.carwashito.web.mapper.ServicioMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ServicioEntityRepository implements ServicioRepository {

    private final CrudServicioEntity crudServicioEntity;
    private final ServicioMapper servicioMapper;

    public ServicioEntityRepository(CrudServicioEntity crudServicioEntity, ServicioMapper servicioMapper) {
        this.crudServicioEntity = crudServicioEntity;
        this.servicioMapper = servicioMapper;
    }

    @Override
    public List<ServicioDto> obtenerTodo() {
        return this.servicioMapper.toDto(this.crudServicioEntity.findAll());
    }

    @Override
    public ServicioDto obtenerServicioPorCodigo(Long codigoServicio) {
        ServicioEntity servicioEntity = this.crudServicioEntity.findById(codigoServicio).orElse(null);
        if (servicioEntity == null) {
            throw new ServicioNoExisteException(codigoServicio);
        }
        return this.servicioMapper.toDto(servicioEntity);
    }

    @Override
    public ServicioDto guardarServicio(ServicioDto servicioDto) {
        // Si tiene código, es una actualización
        if (servicioDto.codigoServicio() != null) {
            ServicioEntity servicioEntity = this.crudServicioEntity.findById(servicioDto.codigoServicio()).orElse(null);
            if (servicioEntity == null) {
                throw new ServicioNoExisteException(servicioDto.codigoServicio());
            }

            // Verificar si el nuevo nombre ya existe en OTRO servicio
            ServicioEntity existeOtro = this.crudServicioEntity.findFirstByNombre(servicioDto.name());
            if (existeOtro != null && !existeOtro.getCodigoServicio().equals(servicioDto.codigoServicio())) {
                throw new ServicioYaExisteException(servicioDto.name());
            }

            // Actualizar la entidad existente
            servicioEntity.setNombre(servicioDto.name());
            servicioEntity.setDescripcion(servicioDto.description());
            servicioEntity.setPrecio(java.math.BigDecimal.valueOf(servicioDto.price()));
            servicioEntity.setEstado(servicioDto.status());

            this.crudServicioEntity.save(servicioEntity);
            return this.servicioMapper.toDto(servicioEntity);
        } else {
            // Es un nuevo servicio
            if (this.crudServicioEntity.findFirstByNombre(servicioDto.name()) != null) {
                throw new ServicioYaExisteException(servicioDto.name());
            }

            ServicioEntity servicioEntity = this.servicioMapper.toEntity(servicioDto);
            this.crudServicioEntity.save(servicioEntity);
            return this.servicioMapper.toDto(servicioEntity);
        }
    }

    @Override
    public ServicioDto modificarServicio(Long codigoServicio, ModServicioDto modServicioDto) {
        ServicioEntity servicioEntity = this.crudServicioEntity.findById(codigoServicio).orElse(null);
        if (servicioEntity == null) {
            throw new ServicioNoExisteException(codigoServicio);
        }

        // Verificar si el nuevo nombre ya existe en OTRO servicio
        ServicioEntity existeOtro = this.crudServicioEntity.findFirstByNombre(modServicioDto.name());
        if (existeOtro != null && !existeOtro.getCodigoServicio().equals(codigoServicio)) {
            throw new ServicioYaExisteException(modServicioDto.name());
        }

        this.servicioMapper.updateEntityFromDto(modServicioDto, servicioEntity);
        return this.servicioMapper.toDto(this.crudServicioEntity.save(servicioEntity));
    }

    @Override
    public void eliminarServicio(Long codigoServicio) {
        ServicioEntity servicioEntity = this.crudServicioEntity.findById(codigoServicio).orElse(null);
        if (servicioEntity == null) {
            throw new ServicioNoExisteException(codigoServicio);
        } else {
            this.crudServicioEntity.deleteById(codigoServicio);
        }
    }
}