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
@XmlRootElement(name = "SearchProfilesResponse", namespace = NAMESPACE_URI)
@XmlAccessorType(FIELD)
public class SearchProfilesResponse {

    @XmlElement(namespace = NAMESPACE_URI)
    private String serviceType;

    @XmlElement(namespace = NAMESPACE_URI)
    private Integer resultCount;

    @XmlElement(namespace = NAMESPACE_URI)
    private String searchTerm;

    @XmlElement(namespace = NAMESPACE_URI)
    private String xmlGenerated;

    @XmlElement(namespace = NAMESPACE_URI)
    private ProfileResultsType results;

    @XmlElement(namespace = NAMESPACE_URI)
    private Long timestamp;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProfileResultsType {
        @XmlElement(namespace = NAMESPACE_URI)
        private java.util.List<ProfileType> profile;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProfileType {
        @XmlElement(namespace = NAMESPACE_URI)
        private Long id;

        @XmlElement(namespace = NAMESPACE_URI)
        private String fullName;

        @XmlElement(namespace = NAMESPACE_URI)
        private String headline;

        @XmlElement(namespace = NAMESPACE_URI)
        private String company;

        @XmlElement(namespace = NAMESPACE_URI)
        private String location;

        @XmlElement(namespace = NAMESPACE_URI)
        private String industry;
    }
}
