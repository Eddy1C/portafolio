package org.jrae.carwashito.persistence;

import org.jrae.carwashito.dominio.dto.ModInventarioDto;
import org.jrae.carwashito.dominio.dto.InventarioDto;
import org.jrae.carwashito.dominio.exception.InventarioNoExisteException;
import org.jrae.carwashito.dominio.exception.InventarioYaExisteException;
import org.jrae.carwashito.dominio.repository.InventarioRepository;
import org.jrae.carwashito.persistence.crud.CrudInventarioEntity;
import org.jrae.carwashito.persistence.crud.CrudAdministradorEntity;
import org.jrae.carwashito.persistence.crud.CrudProveedorEntity;
import org.jrae.carwashito.persistence.entity.InventarioEntity;
import org.jrae.carwashito.persistence.entity.AdministradorEntity;
import org.jrae.carwashito.persistence.entity.ProveedorEntity;
import org.jrae.carwashito.web.mapper.InventarioMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InventarioEntityRepository implements InventarioRepository {
    private final CrudInventarioEntity crudInventario;
    private final CrudAdministradorEntity crudAdministrador;
    private final CrudProveedorEntity crudProveedor;
    private final InventarioMapper inventarioMapper;

    public InventarioEntityRepository(
            CrudInventarioEntity crudInventario,
            CrudAdministradorEntity crudAdministrador,
            CrudProveedorEntity crudProveedor,
            InventarioMapper inventarioMapper) {
        this.crudInventario = crudInventario;
        this.crudAdministrador = crudAdministrador;
        this.crudProveedor = crudProveedor;
        this.inventarioMapper = inventarioMapper;
    }

    @Override
    public List<InventarioDto> obtenerTodo() {
        return this.inventarioMapper.toDto(this.crudInventario.findAll());
    }

    @Override
    public InventarioDto obtenerInventarioPorCodigo(Long codigo) {
        InventarioEntity inventario = this.crudInventario.findById(codigo).orElse(null);
        if (inventario == null) {
            throw new InventarioNoExisteException(codigo);
        } else {
            return this.inventarioMapper.toDto(inventario);
        }
    }

    @Override
    public InventarioDto guardarInventario(InventarioDto inventarioDto) {
        // Buscar si existe un inventario con el mismo nombre
        InventarioEntity inventarioExistente = this.crudInventario.findFirstByNombre(inventarioDto.name());

        if (inventarioExistente != null) {
            // Si estamos actualizando (tiene ID)
            if (inventarioDto.inventoryId() != null) {
                // Verificar que el inventario existente NO sea el mismo que estamos actualizando
                if (!inventarioExistente.getCodigoInventario().equals(inventarioDto.inventoryId())) {
                    throw new InventarioYaExisteException(inventarioDto.name());
                }
                // Si es el mismo, continuar con la actualización
            } else {
                // Si estamos creando uno nuevo (sin ID) y ya existe, lanzar excepción
                throw new InventarioYaExisteException(inventarioDto.name());
            }
        }

        InventarioEntity inventario;

        // Si tiene ID, es una actualización
        if (inventarioDto.inventoryId() != null) {
            inventario = this.crudInventario.findById(inventarioDto.inventoryId()).orElse(null);
            if (inventario == null) {
                throw new InventarioNoExisteException(inventarioDto.inventoryId());
            }

            // ========== SOLUCIÓN: Actualizar manualmente en lugar de usar updateEntityFromDto ==========
            // Actualizar campos simples
            inventario.setNombre(inventarioDto.name());
            inventario.setCosto(inventarioDto.cost());
            inventario.setStock(inventarioDto.stock());
            inventario.setFechaCaducidad(inventarioDto.expirationDate());

            // IMPORTANTE: Para las relaciones, buscar las entidades y reemplazar las referencias
            // NO usar el mapper que intenta modificar los IDs

            if (inventarioDto.administratorId() != null) {
                AdministradorEntity administrador = this.crudAdministrador.findById(inventarioDto.administratorId())
                        .orElseThrow(() -> new RuntimeException("Administrador no encontrado con ID: " + inventarioDto.administratorId()));
                inventario.setAdministrador(administrador);
            } else {
                inventario.setAdministrador(null);
            }

            if (inventarioDto.providerId() != null) {
                ProveedorEntity proveedor = this.crudProveedor.findById(inventarioDto.providerId())
                        .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + inventarioDto.providerId()));
                inventario.setProveedor(proveedor);
            } else {
                inventario.setProveedor(null);
            }

        } else {
            // Si no tiene ID, es una creación
            inventario = this.inventarioMapper.toEntity(inventarioDto);

            // Para creación también necesitamos buscar las entidades relacionadas
            if (inventarioDto.administratorId() != null) {
                AdministradorEntity administrador = this.crudAdministrador.findById(inventarioDto.administratorId())
                        .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
                inventario.setAdministrador(administrador);
            }

            if (inventarioDto.providerId() != null) {
                ProveedorEntity proveedor = this.crudProveedor.findById(inventarioDto.providerId())
                        .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
                inventario.setProveedor(proveedor);
            }
        }

        this.crudInventario.save(inventario);
        return this.inventarioMapper.toDto(inventario);
    }

    @Override
    public InventarioDto modificarInventario(Long id, ModInventarioDto modInventarioDto) {
        InventarioEntity inventario = this.crudInventario.findById(id).orElse(null);
        if (inventario == null) {
            throw new InventarioNoExisteException(id);
        } else {
            this.inventarioMapper.modificarEntityFromDto(modInventarioDto, inventario);
            return this.inventarioMapper.toDto(this.crudInventario.save(inventario));
        }
    }

    @Override
    public void eliminarInventario(Long id) {
        InventarioEntity inventario = this.crudInventario.findById(id).orElse(null);
        if (inventario == null) {
            throw new InventarioNoExisteException(id);
        } else {
            this.crudInventario.deleteById(id);
        }
    }
}