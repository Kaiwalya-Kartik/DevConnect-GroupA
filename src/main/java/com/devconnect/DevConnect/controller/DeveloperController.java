package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        return ResponseEntity.ok(service.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDeveloperById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(service.getDevelopersBySkill(skill));
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDeveloper(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(@PathVariable Long id, @Valid @RequestBody CreateDeveloperRequestDTO request) {
        return ResponseEntity.ok(service.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(@PathVariable Long id, @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        return ResponseEntity.ok(service.updateDeveloper(id, request));
    }
}
