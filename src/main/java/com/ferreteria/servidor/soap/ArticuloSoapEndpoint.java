package com.ferreteria.servidor.soap;

import com.ferreteria.servidor.domain.Articulo;
import com.ferreteria.servidor.gen.*; // Importa las clases generadas por JAXB
import com.ferreteria.servidor.service.IArticuloService;
import com.ferreteria.servidor.service.exception.ValidacionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;


@Endpoint
public class ArticuloSoapEndpoint {

    // Namespace definido en el XSD
    private static final String NAMESPACE_URI = "http://www.ferreteria.com/servidor/gen";

    @Autowired
    private IArticuloService articuloService;

    /**
     * RF6: Servicio SOAP: consultar artículo
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "ConsultarArticuloRequest")
    @ResponsePayload
    public ConsultarArticuloResponse consultarArticulo(@RequestPayload ConsultarArticuloRequest request) {
        // 1. Llama a la capa de negocio (que ya lanza ArticuloNoEncontradoException)
        Articulo articuloJPA = articuloService.consultarPorCodigo(request.getCodigo());

        // 2. Mapea la Entidad JPA al Tipo JAXB
        ArticuloType articuloXML = mapJPAtoXML(articuloJPA);

        // 3. Prepara la respuesta SOAP
        ConsultarArticuloResponse response = new ConsultarArticuloResponse();
        response.setArticulo(articuloXML);
        return response;
    }

    /**
     * RF5: Servicio SOAP: insertar artículo
     */
    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "InsertarArticuloRequest")
    @ResponsePayload
    public InsertarArticuloResponse insertarArticulo(@RequestPayload InsertarArticuloRequest request) {

        // 1. Mapea el Tipo JAXB a la Entidad JPA
        Articulo articuloJPA = mapXMLtoJPA(request.getArticulo());

        // 2. Llama a la capa de negocio (que ya implementa RF3)
        // Lanza ValidacionException si algo falla
        Articulo articuloGuardado = articuloService.registrarArticulo(articuloJPA);

        // 3. Prepara la respuesta SOAP
        InsertarArticuloResponse response = new InsertarArticuloResponse();
        response.setArticulo(mapJPAtoXML(articuloGuardado));
        return response;
    }


    // --- Métodos de Mapeo (Helpers) ---

    // Convierte Entidad JPA (Base de Datos) a Tipo JAXB (XML)
    // Convierte Entidad JPA (Base de Datos) a Tipo JAXB (XML)
    private ArticuloType mapJPAtoXML(Articulo jpa) {
        ArticuloType xml = new ArticuloType();

        // Los campos de tipo Objeto (como Long o String) pueden ser nulos
        xml.setId(jpa.getId());
        xml.setCodigo(jpa.getCodigo());
        xml.setNombre(jpa.getNombre());
        xml.setCategoria(jpa.getCategoria());

        // Los campos primitivos (double, int) no pueden ser nulos en el XSD.
        // Debemos darles un valor por defecto si la BD trae null.

        xml.setPrecioCompra(jpa.getPrecioCompra() != null ? jpa.getPrecioCompra() : 0.0);
        xml.setPrecioVenta(jpa.getPrecioVenta() != null ? jpa.getPrecioVenta() : 0.0);
        xml.setStock(jpa.getStock() != null ? jpa.getStock() : 0);
        xml.setStockMinimo(jpa.getStockMinimo() != null ? jpa.getStockMinimo() : 0);


        if (jpa.getProveedor() != null) {
            xml.setProveedor(jpa.getProveedor().getNombre());
        } else {
            xml.setProveedor("N/A"); // Opcional: enviar un valor por defecto
        }

        return xml;
    }
    // Convierte Tipo JAXB (XML) a Entidad JPA (Base de Datos)
    private Articulo mapXMLtoJPA(ArticuloType xml) {
        Articulo jpa = new Articulo();
        // Ignoramos el ID al insertar, la BD lo genera
        jpa.setCodigo(xml.getCodigo());
        jpa.setNombre(xml.getNombre());
        jpa.setCategoria(xml.getCategoria());
        jpa.setPrecioCompra(xml.getPrecioCompra());
        jpa.setPrecioVenta(xml.getPrecioVenta());
        jpa.setStock(xml.getStock());
        jpa.setStockMinimo(xml.getStockMinimo());

        return jpa;
    }
}