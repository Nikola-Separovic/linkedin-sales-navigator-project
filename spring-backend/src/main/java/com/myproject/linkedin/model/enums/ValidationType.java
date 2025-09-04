package com.myproject.linkedin.model.enums;

/**
 * Enum representing the type of XML validation used
 * XSD - XML Schema Definition validation
 * RNG - RelaxNG validation
 */
public enum ValidationType {
    XSD("XML Schema Definition"),
    RNG("RelaxNG");

    private final String description;

    ValidationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
} 