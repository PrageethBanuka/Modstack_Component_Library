package com.modstack.backend.service;

import com.modstack.backend.model.UIComponent;
import com.modstack.backend.model.User;
import com.modstack.backend.repository.UIComponentRepository;
import com.modstack.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class LibraryService {
    private static final Logger logger = LoggerFactory.getLogger(LibraryService.class);
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UIComponentRepository componentRepository;

    // Get all saved components for the user
    public List<UIComponent> getSavedComponents(String username) {
        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) return Collections.emptyList();
        Set<String> savedIds = userOpt.get().getSavedComponentIds();
        if (savedIds.isEmpty()) return Collections.emptyList();
        List<UIComponent> items = componentRepository.findByIdIn(savedIds.stream().toList());
        // Exclude private components from saved section
        return items.stream()
                .filter(c -> c.getVisibility() == null || "public".equalsIgnoreCase(c.getVisibility()))
                .toList();
    }

    // Get all private components for the user
    public List<UIComponent> getPrivateComponents(String username) {
        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) return Collections.emptyList();
        User user = userOpt.get();
        return componentRepository.findByCreatorIdAndVisibility(user.getId(), "private");
    }

    // Save a public component to the user's library
    public void saveComponent(String username, String componentId) {
        logger.info("Attempting to save component. username(email): {} componentId: {}", username, componentId);
        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) {
            logger.warn("User not found for email: {}", username);
            return;
        }
        User user = userOpt.get();
        logger.info("User found: id={} email={}", user.getId(), user.getEmail());
        // Only allow saving public components
        Optional<UIComponent> compOpt = componentRepository.findById(componentId);
        if (compOpt.isEmpty()) {
            logger.warn("Component {} not found; cannot save", componentId);
            return;
        }
        UIComponent comp = compOpt.get();
        String vis = comp.getVisibility();
        if (vis == null || "public".equalsIgnoreCase(vis)) {
            user.getSavedComponentIds().add(componentId);
            userRepository.save(user);
            logger.info("Component {} saved for user {}", componentId, username);
        } else {
            logger.info("Component {} has visibility '{}'; skipping save", componentId, vis);
        }
    }

    // Remove a saved component from the user's library
    public void deleteSavedComponent(String username, String componentId) {
        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) return;
        User user = userOpt.get();
        user.getSavedComponentIds().remove(componentId);
        userRepository.save(user);
    }

    // Delete a private component created by the user
    public void deletePrivateComponent(String username, String componentId) {
        Optional<User> userOpt = userRepository.findByEmail(username);
        if (userOpt.isEmpty()) return;
        User user = userOpt.get();
        Optional<UIComponent> compOpt = componentRepository.findById(componentId);
        if (compOpt.isPresent()) {
            UIComponent comp = compOpt.get();
            if (comp.getCreatorId().equals(user.getId()) && "private".equals(comp.getVisibility())) {
                componentRepository.delete(comp);
                user.getOwnedComponentIds().remove(componentId);
                userRepository.save(user);
            }
        }
    }
}
