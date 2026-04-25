package com.project.datarouting.controller;

import com.project.datarouting.entity.UrlMapping;
import com.project.datarouting.repository.UrlMappingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TestController {

    private final UrlMappingRepository urlMappingRepository;

    public TestController(UrlMappingRepository urlMappingRepository) {
        this.urlMappingRepository = urlMappingRepository;
    }

    @GetMapping("/list")
    public ResponseEntity<List<UrlMapping>> getAll() {
        List<UrlMapping> urlMappings = urlMappingRepository.findAll();
        return ResponseEntity.ok(urlMappings);
    }

}
