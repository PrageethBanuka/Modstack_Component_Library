package com.modstack.backend.controller;

import com.modstack.backend.model.UIComponent;
import com.modstack.backend.service.UIComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
@CrossOrigin(origins = "*")
public class UIComponentController {

    @Autowired
    private UIComponentService service;

    @GetMapping
    public List<UIComponent> getAll(Authentication authentication,
                                    @RequestParam(value = "category", required = false) String category){
        if (authentication != null && authentication.getPrincipal() != null) {
            String email = (String) authentication.getPrincipal();
            return service.getAllIncludingOwnPrivate(email, category);
        }
        if (category != null && !category.isBlank()) {
            return service.getByCategory(category);
        }
        return service.getAll();
    }

    @PostMapping
    public UIComponent create(Authentication authentication, @RequestBody UIComponent component){
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthorized");
        }
        String email = (String) authentication.getPrincipal();
        return service.createForUser(email, component);
    }

    @PutMapping("/{id}")
    public UIComponent update(Authentication authentication, @PathVariable String id,@RequestBody UIComponent component){
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthorized");
        }
        String email = (String) authentication.getPrincipal();
        return service.updateForUser(email, id, component);
    }

    // Admin-only: publish a private component to public
    @PostMapping("/{id}/publish")
    public UIComponent publish(Authentication authentication, @PathVariable String id) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new RuntimeException("Unauthorized");
        }
        String email = (String) authentication.getPrincipal();
        return service.publishToPublic(email, id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        service.delete(id);
    }

    @GetMapping("/{id}")
    public UIComponent getById(@PathVariable String id) {
        return service.getById(id);
    }
}
