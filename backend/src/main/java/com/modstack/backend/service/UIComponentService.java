package com.modstack.backend.service;

import com.modstack.backend.exceptions.ResourceNotFoundException;
import com.modstack.backend.model.UIComponent;
import com.modstack.backend.repository.UIComponentRepository;
import com.modstack.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UIComponentService {

    @Autowired
    private UIComponentRepository repository;
    @Autowired
    private UserRepository userRepository;

    public List<UIComponent> getAll() {
        // Return public + legacy (null visibility) components
        List<UIComponent> publics = repository.findByVisibility("public");
        List<UIComponent> legacy = repository.findByVisibilityIsNull();
        if (legacy == null || legacy.isEmpty()) return publics;
        java.util.ArrayList<UIComponent> out = new java.util.ArrayList<>(publics);
        out.addAll(legacy);
        return out;
    }

    public UIComponent create(UIComponent component) {
        if (component.getCategory() == null || component.getCategory().isBlank()) {
            component.setCategory("Misc");
        }
        if (component.getVisibility() == null || component.getVisibility().isBlank()) {
            component.setVisibility("public");
        }
        long now = System.currentTimeMillis();
        if (component.getCreatedAt() == 0) component.setCreatedAt(now);
        component.setUpdatedAt(now);
        return repository.save(component);
    }

    public UIComponent createForUser(String email, UIComponent component) {
        // derive creatorId from email
        java.util.Optional<com.modstack.backend.model.User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User not found for email: " + email);
        }
        com.modstack.backend.model.User user = userOpt.get();
        if (component.getCategory() == null || component.getCategory().isBlank()) {
            component.setCategory("Misc");
        }
        component.setCreatorId(user.getId());
        // Enforce visibility based on role: non-admins can only create private components
        boolean isAdmin = user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN");
        if (!isAdmin) {
            component.setVisibility("private");
        } else {
            // Admin defaults to public when not specified
            if (component.getVisibility() == null || component.getVisibility().isBlank()) {
                component.setVisibility("public");
            }
        }
        long now = System.currentTimeMillis();
        component.setCreatedAt(now);
        component.setUpdatedAt(now);
        UIComponent saved = repository.save(component);
        // track ownership
        user.getOwnedComponentIds().add(saved.getId());
        userRepository.save(user);
        return saved;
    }

    public UIComponent update(String id, UIComponent component) {
        return repository.findById(id)
                .map(existing -> {
                    component.setId(id); // Overwrite the ID to ensure consistency
                    if (component.getCategory() == null || component.getCategory().isBlank()) {
                        component.setCategory("Misc");
                    }
                    // preserve creator and createdAt if missing in payload
                    if (component.getCreatorId() == null) component.setCreatorId(existing.getCreatorId());
                    if (component.getCreatedAt() == 0) component.setCreatedAt(existing.getCreatedAt());
                    if (component.getVisibility() == null || component.getVisibility().isBlank()) {
                        component.setVisibility(existing.getVisibility());
                    }
                    component.setUpdatedAt(System.currentTimeMillis());
                    return repository.save(component);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));
    }

    public UIComponent updateForUser(String email, String id, UIComponent component) {
        java.util.Optional<com.modstack.backend.model.User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User not found for email: " + email);
        }
        com.modstack.backend.model.User user = userOpt.get();
        return repository.findById(id)
                .map(existing -> {
                    // Only allow editing own private components or public ones (assuming admins elsewhere)
                    if (existing.getCreatorId() != null && !existing.getCreatorId().equals(user.getId())) {
                        throw new ResourceNotFoundException("Not allowed to update this component");
                    }
                    component.setId(id);
                    if (component.getCategory() == null || component.getCategory().isBlank()) {
                        component.setCategory("Misc");
                    }
                    // keep ownership and timestamps
                    component.setCreatorId(existing.getCreatorId() != null ? existing.getCreatorId() : user.getId());
                    component.setCreatedAt(existing.getCreatedAt() != 0 ? existing.getCreatedAt() : System.currentTimeMillis());
                    // Enforce non-admin cannot change to public
                    boolean isAdmin = user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN");
                    if (!isAdmin) {
                        component.setVisibility("private");
                    } else {
                        if (component.getVisibility() == null || component.getVisibility().isBlank()) {
                            component.setVisibility(existing.getVisibility());
                        }
                    }
                    component.setUpdatedAt(System.currentTimeMillis());
                    return repository.save(component);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Component not found with ID: " + id);
        }
        repository.deleteById(id);
    }
    public UIComponent getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));    
    }

    public List<UIComponent> getByCategory(String category) {
        // public + legacy (null visibility) for category
        List<UIComponent> publics = repository.findByCategoryIgnoreCaseAndVisibility(category, "public");
        List<UIComponent> legacy = repository.findByCategoryIgnoreCaseAndVisibilityIsNull(category);
        if (legacy == null || legacy.isEmpty()) return publics;
        java.util.ArrayList<UIComponent> out = new java.util.ArrayList<>(publics);
        out.addAll(legacy);
        return out;
    }

    public List<UIComponent> getAllIncludingOwnPrivate(String email, String category) {
        java.util.Optional<com.modstack.backend.model.User> userOpt = userRepository.findByEmail(email);
        List<UIComponent> base;
        if (category != null && !category.isBlank()) {
            base = getByCategory(category);
        } else {
            base = getAll();
        }
        if (userOpt.isEmpty()) return base;
        String userId = userOpt.get().getId();
        List<UIComponent> privs;
        if (category != null && !category.isBlank()) {
            // Filter user's private by category manually if necessary
            privs = repository.findByCreatorIdAndVisibility(userId, "private")
                    .stream()
                    .filter(c -> category.equalsIgnoreCase(c.getCategory()))
                    .toList();
        } else {
            privs = repository.findByCreatorIdAndVisibility(userId, "private");
        }
        java.util.LinkedHashMap<String, UIComponent> map = new java.util.LinkedHashMap<>();
        for (UIComponent c : base) map.put(c.getId(), c);
        for (UIComponent c : privs) map.put(c.getId(), c);
        return new java.util.ArrayList<>(map.values());
    }

    public UIComponent publishToPublic(String email, String id) {
        var userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new ResourceNotFoundException("User not found for email: " + email);
        }
        var user = userOpt.get();
        boolean isAdmin = user.getRole() != null && user.getRole().equalsIgnoreCase("ADMIN");
        if (!isAdmin) {
            throw new ResourceNotFoundException("Not allowed to publish this component");
        }
        return repository.findById(id)
                .map(existing -> {
                    if (existing.getCreatorId() == null || !existing.getCreatorId().equals(user.getId())) {
                        throw new ResourceNotFoundException("Not allowed to publish this component");
                    }
                    existing.setVisibility("public");
                    existing.setUpdatedAt(System.currentTimeMillis());
                    return repository.save(existing);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with ID: " + id));
    }
}