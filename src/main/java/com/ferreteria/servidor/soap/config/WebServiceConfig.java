package com.ferreteria.servidor.soap.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

@EnableWs // Activa Spring Web Services
@Configuration
public class WebServiceConfig {

    // 1. Define el Servlet de Spring WS
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        // Mapea el servlet a la ruta /ws/* (definida en application.properties)
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    // 2. Define el publicador del WSDL (RNF5)
    // El nombre del Bean ("articulos") define el nombre del archivo WSDL
    // Ej: http://localhost:8080/ws/articulos.wsdl
    @Bean(name = "articulos")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema articulosSchema) {
        DefaultWsdl11Definition wsdl11Definition = new DefaultWsdl11Definition();
        wsdl11Definition.setPortTypeName("ArticulosPort");
        wsdl11Definition.setLocationUri("/ws");
        wsdl11Definition.setTargetNamespace("http://www.ferreteria.com/servidor/gen");
        wsdl11Definition.setSchema(articulosSchema);
        return wsdl11Definition;
    }

    // 3. Define el Schema XSD que se usará
    @Bean
    public XsdSchema articulosSchema() {
        return new SimpleXsdSchema(new ClassPathResource("schemas/articulos.xsd"));
    }
}