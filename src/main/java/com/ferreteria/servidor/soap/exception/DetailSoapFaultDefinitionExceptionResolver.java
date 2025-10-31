package com.ferreteria.servidor.soap.exception;

import com.ferreteria.servidor.service.exception.ArticuloNoEncontradoException;
import com.ferreteria.servidor.service.exception.ValidacionException;
import org.springframework.context.annotation.Configuration; // Sigue siendo una configuración
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

import java.util.Properties;

@Configuration
public class DetailSoapFaultDefinitionExceptionResolver extends SoapFaultMappingExceptionResolver {


    public DetailSoapFaultDefinitionExceptionResolver() {
        super(); // Llama al constructor de la clase padre

        // Define el SoapFault por defecto
        SoapFaultDefinition faultDefinition = new SoapFaultDefinition();
        faultDefinition.setFaultCode(SoapFaultDefinition.SERVER);

        // Usamos 'this' para configurar la instancia actual
        this.setDefaultFault(faultDefinition);

        // Mapea excepciones específicas a SOAP Faults (RF10)
        Properties exceptionMappings = new Properties();

        // Errores de validación (RF3) -> Culpa del CLIENTE
        exceptionMappings.setProperty(ValidacionException.class.getName(), SoapFaultDefinition.CLIENT + ", Error de Validación");

        // Errores de búsqueda (RF6) -> Culpa del CLIENTE
        exceptionMappings.setProperty(ArticuloNoEncontradoException.class.getName(), SoapFaultDefinition.CLIENT + ", Artículo No Encontrado");

        // Errores genéricos -> Culpa del SERVIDOR
        exceptionMappings.setProperty(Exception.class.getName(), SoapFaultDefinition.SERVER + ", Error Interno del Servidor");

        this.setExceptionMappings(exceptionMappings);
        this.setOrder(1); // Prioridad
    }

}