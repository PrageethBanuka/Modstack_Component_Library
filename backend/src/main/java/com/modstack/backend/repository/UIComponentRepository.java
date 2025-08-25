package com.modstack.backend.repository;

import com.modstack.backend.model.UIComponent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UIComponentRepository extends MongoRepository<UIComponent, String> {
    // Find all components by a list of IDs
    List<UIComponent> findByIdIn(List<String> ids);

    // Find all private components for a user
    List<UIComponent> findByCreatorIdAndVisibility(String creatorId, String visibility);

    // Find by category (case-insensitive)
    List<UIComponent> findByCategoryIgnoreCase(String category);

    // Find all components by visibility (e.g., public)
    List<UIComponent> findByVisibility(String visibility);

    // Find components where visibility is null (legacy documents)
    List<UIComponent> findByVisibilityIsNull();

    // Find by category and visibility
    List<UIComponent> findByCategoryIgnoreCaseAndVisibility(String category, String visibility);

    // Find by category where visibility is null (legacy documents)
    List<UIComponent> findByCategoryIgnoreCaseAndVisibilityIsNull(String category);
}
