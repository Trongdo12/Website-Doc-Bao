package org.project.backend.website_docbao.service;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Category> findBySlug(String slug) {
        return categoryRepository.findBySlug(slug);
    }

    public Category save(Category category) {
        if (category.getId() == null && categoryRepository.existsBySlug(category.getSlug())) {
            throw new RuntimeException("Slug đã tồn tại");
        }
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    public boolean existsBySlug(String slug) {
        return categoryRepository.existsBySlug(slug);
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}