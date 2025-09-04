package com.myproject.linkedin.soap.endpoint;

import com.myproject.linkedin.soap.service.LinkedInProfileSearchService;
import com.myproject.linkedin.soap.model.wsdl.SearchProfilesRequest;
import com.myproject.linkedin.soap.model.wsdl.SearchProfilesResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import static com.myproject.linkedin.config.SoapConfig.NAMESPACE_URI;

@Endpoint
@RequiredArgsConstructor
public class LinkedInProfileSearchEndpoint {

    private final LinkedInProfileSearchService linkedInProfileSearchService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "SearchProfilesRequest")
    @ResponsePayload
    public SearchProfilesResponse searchProfiles(@RequestPayload SearchProfilesRequest request) {
        return linkedInProfileSearchService.searchProfiles(request.getSearchTerm());
    }
}
