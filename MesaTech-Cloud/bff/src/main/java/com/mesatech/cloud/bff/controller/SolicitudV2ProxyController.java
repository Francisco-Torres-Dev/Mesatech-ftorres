package com.mesatech.cloud.bff.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/v2")
public class SolicitudV2ProxyController {

    private final RestClient restClient;

    public SolicitudV2ProxyController(@Value("${mesatech.api.solicitudes-url:http://localhost:8081}") String solicitudesUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(solicitudesUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @GetMapping("/solicitudes/{id}")
    public Object getSolicitudV2(@PathVariable Long id) {
        return restClient.get()
                .uri("/v2/solicitudes/{id}", id)
                .retrieve()
                .body(Object.class);
    }
}
