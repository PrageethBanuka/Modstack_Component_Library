package com.modstack.backend.controller;

import com.modstack.backend.dto.SaveRequest;
import com.modstack.backend.model.UIComponent;
import com.modstack.backend.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/library")
@CrossOrigin(origins = "*")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    @GetMapping("/saved")
    public ResponseEntity<List<UIComponent>> getSaved(Authentication authentication) {
        String email = (String) authentication.getPrincipal();
        List<UIComponent> items = libraryService.getSavedComponents(email);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/private")
    public ResponseEntity<List<UIComponent>> getPrivate(Authentication authentication) {
        String email = (String) authentication.getPrincipal();
        List<UIComponent> items = libraryService.getPrivateComponents(email);
        return ResponseEntity.ok(items);
    }

    @PostMapping("/save")
    public ResponseEntity<Void> save(Authentication authentication, @RequestBody SaveRequest req) {
        if (req == null || req.getComponentId() == null || req.getComponentId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String email = (String) authentication.getPrincipal();
        libraryService.saveComponent(email, req.getComponentId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/saved/{componentId}")
    public ResponseEntity<Void> deleteSaved(Authentication authentication, @PathVariable String componentId) {
        String email = (String) authentication.getPrincipal();
        libraryService.deleteSavedComponent(email, componentId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/private/{componentId}")
    public ResponseEntity<Void> deletePrivate(Authentication authentication, @PathVariable String componentId) {
        String email = (String) authentication.getPrincipal();
        libraryService.deletePrivateComponent(email, componentId);
        return ResponseEntity.noContent().build();
    }
}
