package com.ferreteria.servidor.service.impl;

import com.ferreteria.servidor.domain.Articulo;
import com.ferreteria.servidor.repository.IArticuloRepository;
import com.ferreteria.servidor.service.IArticuloService;
import com.ferreteria.servidor.service.exception.ArticuloNoEncontradoException;
import com.ferreteria.servidor.service.exception.ValidacionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class ArticuloServiceImpl implements IArticuloService {

    @Autowired
    private IArticuloRepository articuloRepository;

    @Override
    @Transactional
    public Articulo registrarArticulo(Articulo articulo) {
        // Validaciones (RF3) antes de guardar
        validarArticulo(articulo);

        // RF7: Alerta de stock (ejemplo simple)
        if (articulo.getStock() < articulo.getStockMinimo()) {
            System.out.println("ALERTA (RF7): El artículo " + articulo.getCodigo() + " se registra con stock bajo.");
        }
        return articuloRepository.save(articulo);
    }

    @Override
    @Transactional
    public Articulo actualizarArticulo(Articulo articulo) {
        // Busca el artículo existente
        Articulo existente = consultarPorId(articulo.getId());

        // Validaciones (RF3)
        // Si el código cambió, verificar que el nuevo no exista en OTRO artículo
        if (!Objects.equals(articulo.getCodigo(), existente.getCodigo())) {
            if (articuloRepository.findByCodigo(articulo.getCodigo()).isPresent()) {
                throw new ValidacionException("RF3 Error: El nuevo código '" + articulo.getCodigo() + "' ya existe.");
            }
        }
        validarPrecios(articulo); // Validar precios siempre

        // Actualizar campos
        existente.setCodigo(articulo.getCodigo());
        existente.setNombre(articulo.getNombre());
        existente.setCategoria(articulo.getCategoria());
        existente.setPrecioCompra(articulo.getPrecioCompra());
        existente.setPrecioVenta(articulo.getPrecioVenta());
        existente.setStock(articulo.getStock());
        existente.setStockMinimo(articulo.getStockMinimo());
        existente.setProveedor(articulo.getProveedor());

        // RF7: Alerta de stock
        if (existente.getStock() < existente.getStockMinimo()) {
            System.out.println("ALERTA (RF7): El artículo " + existente.getCodigo() + " tiene stock bajo.");
        }

        return articuloRepository.save(existente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Articulo> consultarTodos() {
        return articuloRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Articulo consultarPorId(Long id) {
        return articuloRepository.findById(id)
                .orElseThrow(() -> new ArticuloNoEncontradoException("RF4 Error: Artículo no encontrado con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Articulo consultarPorCodigo(String codigo) { // RF4 y RF6
        return articuloRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ArticuloNoEncontradoException("RF6 Error: Artículo no encontrado con código: " + codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Articulo> consultarPorNombre(String nombre) { // RF4
        return articuloRepository.findByNombreContainingIgnoreCase(nombre);
    }

    @Override
    @Transactional
    public void eliminarArticulo(Long id) {
        // Verificamos si existe antes de intentar borrar
        Articulo articulo = consultarPorId(id); // Reutilizamos el método que ya lanza ArticuloNoEncontradoException
        articuloRepository.deleteById(articulo.getId());
    }

    // --- Métodos privados de validación (RF3) ---

    private void validarArticulo(Articulo articulo) {
        // 1. Unicidad de código
        if (articulo.getCodigo() == null || articulo.getCodigo().trim().isEmpty()) {
            throw new ValidacionException("RF3 Error: El código no puede estar vacío.");
        }
        if (articuloRepository.findByCodigo(articulo.getCodigo()).isPresent()) {
            throw new ValidacionException("RF3 Error: El código '" + articulo.getCodigo() + "' ya existe.");
        }
        // 2. Coherencia de precios
        validarPrecios(articulo);
    }

    private void validarPrecios(Articulo articulo) {
        // 2. Precios positivos
        if (articulo.getPrecioCompra() == null || articulo.getPrecioCompra() <= 0) {
            throw new ValidacionException("RF3 Error: El precio de compra debe ser positivo.");
        }
        if (articulo.getPrecioVenta() == null || articulo.getPrecioVenta() <= 0) {
            throw new ValidacionException("RF3 Error: El precio de venta debe ser positivo.");
        }
        // 3. Coherencia compra/venta
        if (articulo.getPrecioVenta() <= articulo.getPrecioCompra()) {
            throw new ValidacionException("RF3 Error: El precio de venta debe ser mayor al precio de compra.");
        }
    }

    /**
     *(RF4): Implementación de la búsqueda.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Articulo> buscarPorCodigoONombre(String busqueda) {
        // Llama al nuevo método del repositorio, pasando el término de búsqueda para ambos campos
        return articuloRepository.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(busqueda, busqueda);
    }
}