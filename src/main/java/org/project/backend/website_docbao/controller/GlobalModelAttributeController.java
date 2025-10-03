package org.project.backend.website_docbao.controller;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.service.CategoryService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributeController {

    private final CategoryService categoryService;

    @ModelAttribute("categories")
    public List<Category> categories() {
        return categoryService.findAll();
    }
}