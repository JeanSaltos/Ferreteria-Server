package com.ferreteria.servidor.repository;

import com.ferreteria.servidor.domain.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository // RF8
public interface IArticuloRepository extends JpaRepository<Articulo, Long> {

    // RF4, RF6
    Optional<Articulo> findByCodigo(String codigo);

    // RF4
    List<Articulo> findByNombreContainingIgnoreCase(String nombre);

    List<Articulo> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(String codigo, String nombre);
}