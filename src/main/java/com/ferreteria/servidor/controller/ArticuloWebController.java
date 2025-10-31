package com.ferreteria.servidor.controller;

import com.ferreteria.servidor.domain.Articulo;
import com.ferreteria.servidor.domain.Proveedor;
import com.ferreteria.servidor.repository.IProveedorRepository;
import com.ferreteria.servidor.service.IArticuloService;
import com.ferreteria.servidor.service.exception.ArticuloNoEncontradoException;
import com.ferreteria.servidor.service.exception.ValidacionException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/articulos") // RF9: Interfaz web
public class ArticuloWebController {

    @Autowired
    private IArticuloService articuloService;

    @Autowired
    private IProveedorRepository proveedorRepository; // Para el dropdown

    // RF1, RF4: Consultar todos
    @GetMapping
    public String listarArticulos(@RequestParam(required = false) String busqueda, Model model) {

        List<Articulo> articulos;

        if (busqueda != null && !busqueda.isBlank()) {
            // Si hay un término de búsqueda, usamos el nuevo servicio RF4
            articulos = articuloService.buscarPorCodigoONombre(busqueda);
            // Devolvemos el término de búsqueda a la vista (para rellenar el input)
            model.addAttribute("busquedaActual", busqueda);
        } else {
            // Si no hay búsqueda, mostramos todos
            articulos = articuloService.consultarTodos();
        }

        model.addAttribute("articulos", articulos);
        return "lista-articulos"; // templates/lista-articulos.html
    }

    // RF2: Mostrar formulario de registro
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("articulo", new Articulo());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        model.addAttribute("titulo", "Registrar Nuevo Artículo");
        return "form-articulo"; // templates/form-articulo.html
    }

    // RF1: Mostrar formulario de actualización
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model) {
        model.addAttribute("articulo", articuloService.consultarPorId(id));
        model.addAttribute("proveedores", proveedorRepository.findAll());
        model.addAttribute("titulo", "Actualizar Artículo");
        return "form-articulo";
    }

    // RF1, RF2, RF3: Guardar (Insertar o Actualizar)
    @PostMapping("/guardar")
    public String guardarArticulo(@Valid @ModelAttribute("articulo") Articulo articulo,
                                  BindingResult result, Model model, RedirectAttributes flash) {

        // RF3: Validación básica de campos (anotaciones en Articulo.java)
        if (result.hasErrors()) {
            model.addAttribute("titulo", (articulo.getId() == null) ? "Registrar Nuevo Artículo" : "Actualizar Artículo");
            model.addAttribute("proveedores", proveedorRepository.findAll());
            return "form-articulo";
        }

        try {
            // Asignar el proveedor (el formulario envía solo el ID)
            if (articulo.getProveedor() != null && articulo.getProveedor().getId() != null) {
                Proveedor prov = proveedorRepository.findById(articulo.getProveedor().getId()).orElse(null);
                articulo.setProveedor(prov);
            }

            String msg;
            if (articulo.getId() == null) {
                // RF2: Registro
                articuloService.registrarArticulo(articulo);
                msg = "Artículo registrado con éxito.";
            } else {
                // RF1: Actualización
                articuloService.actualizarArticulo(articulo);
                msg = "Artículo actualizado con éxito.";
            }
            flash.addFlashAttribute("success", msg);
            return "redirect:/articulos";

        } catch (ValidacionException | ArticuloNoEncontradoException e) {
            // RF3, RF10: Errores de negocio
            model.addAttribute("error", e.getMessage());
            model.addAttribute("titulo", (articulo.getId() == null) ? "Registrar Nuevo Artículo" : "Actualizar Artículo");
            model.addAttribute("proveedores", proveedorRepository.findAll());
            return "form-articulo";
        }
    }
    @GetMapping("/eliminar/{id}")
    public String eliminarArticulo(@PathVariable Long id, RedirectAttributes flash) {
        try {
            articuloService.eliminarArticulo(id);
            flash.addFlashAttribute("success", "Artículo eliminado con éxito.");
        } catch (ArticuloNoEncontradoException e) {
            flash.addFlashAttribute("error", "Error: El artículo que intentas eliminar no existe.");
        } catch (Exception e) {
            // Captura de otros errores (ej. si el artículo está en uso por otra tabla)
            flash.addFlashAttribute("error", "Error: No se pudo eliminar el artículo.");
        }

        return "redirect:/articulos";
    }
}