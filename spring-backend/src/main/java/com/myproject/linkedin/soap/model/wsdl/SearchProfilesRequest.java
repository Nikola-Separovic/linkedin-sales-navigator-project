package com.myproject.linkedin.soap.model.wsdl;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.myproject.linkedin.config.SoapConfig.NAMESPACE_URI;
import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlRootElement(name = "SearchProfilesRequest", namespace = NAMESPACE_URI)
@XmlAccessorType(FIELD)
public class SearchProfilesRequest {

    @XmlElement(namespace = NAMESPACE_URI, required = true)
    private String searchTerm;
}
