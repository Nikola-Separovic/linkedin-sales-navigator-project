package com.myproject.linkedin.soap.resolver;

import org.springframework.ws.soap.SoapFault;
import org.springframework.ws.soap.SoapFaultDetail;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

import javax.xml.namespace.QName;

public class SoapExceptionResolver extends SoapFaultMappingExceptionResolver {

    private static final QName CODE = new QName("http://myproject.linkedin.com/ws", "code");
    private static final QName MESSAGE = new QName("http://myproject.linkedin.com/ws", "message");

    @Override
    protected void customizeFault(Object endpoint, Exception ex, SoapFault fault) {
        SoapFaultDetail detail = fault.addFaultDetail();
        detail.addFaultDetailElement(CODE).addText("500");
        detail.addFaultDetailElement(MESSAGE).addText(ex.getMessage());
    }
}
