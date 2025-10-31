package com.ferreteria.servidor.service;

import com.ferreteria.servidor.domain.Articulo;
import java.util.List;

public interface IArticuloService {

    // RF1, RF2
    Articulo registrarArticulo(Articulo articulo);

    // RF1
    Articulo actualizarArticulo(Articulo articulo);

    // RF4
    List<Articulo> consultarTodos();
    Articulo consultarPorId(Long id);
    Articulo consultarPorCodigo(String codigo); // RF4 y RF6
    List<Articulo> consultarPorNombre(String nombre); // RF4
    void eliminarArticulo(Long id);
    List<Articulo> buscarPorCodigoONombre(String busqueda);
}