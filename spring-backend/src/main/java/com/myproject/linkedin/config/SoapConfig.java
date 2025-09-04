package com.myproject.linkedin.config;

import com.myproject.linkedin.soap.resolver.SoapExceptionResolver;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointExceptionResolver;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;

/**
 * SOAP Web Services Configuration
 * Configures SOAP endpoints and WSDL generation
 */
@Configuration
@EnableWs
public class SoapConfig extends WsConfigurerAdapter {

    public static final String NAMESPACE_URI = "http://myproject.com/linkedin/soap";

    /**
     * Message dispatcher servlet for SOAP requests
     */
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    /**
     * WSDL definition for LinkedIn Profile service
     */
    @Bean(name = "linkedinProfiles")
    public DefaultWsdl11Definition defaultWsdl11Definition(XsdSchema linkedinProfileSchema) {
        DefaultWsdl11Definition wsdl11Definition = new DefaultWsdl11Definition();
        wsdl11Definition.setPortTypeName("LinkedInProfilePort");
        wsdl11Definition.setLocationUri("/ws");
        wsdl11Definition.setTargetNamespace(NAMESPACE_URI);
        wsdl11Definition.setSchema(linkedinProfileSchema);
        return wsdl11Definition;
    }

    /**
     * XSD schema for SOAP service
     */
    @Bean
    public XsdSchema linkedinProfileSchema() {
        return new SimpleXsdSchema(new ClassPathResource("xsd/linkedinProfileSearchService.xsd"));
    }

    /**
     * SOAP exception resolver for proper error handling
     */
    @Bean
    public EndpointExceptionResolver soapExceptionResolver() {
        SoapExceptionResolver resolver = new SoapExceptionResolver();
        resolver.setOrder(HIGHEST_PRECEDENCE);
        return resolver;
    }
} 