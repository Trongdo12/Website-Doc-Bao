package org.project.backend.website_docbao.controller;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.service.ArticleService;
import org.project.backend.website_docbao.service.CategoryService;
import org.project.backend.website_docbao.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping("")
    public String adminHome(Model model) {
        model.addAttribute("currentSection", "dashboard");
        model.addAttribute("pendingArticlesCount", articleService.countPendingUserArticles());
        return "admin/dashboard";
    }

    // Article Management
    @GetMapping("/articles")
    public String listArticles(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.findAllForAdmin(pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("currentSection", "articles");

        return "admin/articles/list";
    }

    @GetMapping("/articles/pending")
    public String listPendingArticles(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.findPendingUserArticles(pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("currentSection", "articles");
        model.addAttribute("pageTitle", "Bài viết chờ phê duyệt");

        return "admin/articles/list";
    }

    @GetMapping("/articles/new")
    public String newArticle(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("article", new Article());
        model.addAttribute("categories", categories);
        model.addAttribute("currentSection", "articles");
        return "admin/articles/form";
    }

    @PostMapping("/articles")
    public String createArticle(@ModelAttribute Article article,
                              @RequestParam("category.id") Long categoryId,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        try {
            Optional<User> authorOpt = userService.findByEmail(userDetails.getUsername());
            Optional<Category> categoryOpt = categoryService.findById(categoryId);

            if (authorOpt.isPresent() && categoryOpt.isPresent()) {
                article.setAuthor(authorOpt.get());
                article.setCategory(categoryOpt.get());
                articleService.save(article);
                redirectAttributes.addFlashAttribute("success", "Bài viết đã được tạo thành công");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy tác giả hoặc danh mục");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/articles";
    }

    @GetMapping("/articles/{id}/edit")
    public String editArticle(@PathVariable Long id, Model model) {
        Optional<Article> articleOpt = articleService.findById(id);
        if (articleOpt.isEmpty()) {
            return "redirect:/admin/articles";
        }

        List<Category> categories = categoryService.findAll();
        model.addAttribute("article", articleOpt.get());
        model.addAttribute("categories", categories);
        return "admin/articles/form";
    }

    @PostMapping("/articles/{id}/update")
    public String updateArticle(@PathVariable Long id,
                               @ModelAttribute Article article,
                               @RequestParam("category.id") Long categoryId,
                               RedirectAttributes redirectAttributes) {
        try {
            Optional<Article> existingOpt = articleService.findById(id);
            Optional<Category> categoryOpt = categoryService.findById(categoryId);

            if (existingOpt.isPresent() && categoryOpt.isPresent()) {
                Article existing = existingOpt.get();
                existing.setTitle(article.getTitle());
                existing.setSlug(article.getSlug());
                existing.setSummary(article.getSummary());
                existing.setContent(article.getContent());
                existing.setImageUrl(article.getImageUrl());
                existing.setCategory(categoryOpt.get());
                existing.setIsPublished(article.getIsPublished());

                if (article.getIsPublished() && existing.getPublishedAt() == null) {
                    existing.setPublishedAt(LocalDateTime.now());
                }

                articleService.save(existing);
                redirectAttributes.addFlashAttribute("success", "Bài viết đã được cập nhật thành công");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết hoặc danh mục");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/articles";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            articleService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Bài viết đã được xóa thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa bài viết");
        }
        return "redirect:/admin/articles";
    }

    @PostMapping("/articles/{id}/toggle-publish")
    public String togglePublishArticle(@PathVariable Long id,
                                     @RequestParam(value = "returnTo", defaultValue = "list") String returnTo,
                                     RedirectAttributes redirectAttributes) {
        try {
            Optional<Article> articleOpt = articleService.findById(id);
            if (articleOpt.isPresent()) {
                Article article = articleOpt.get();
                boolean wasPublished = article.getIsPublished();
                article.setIsPublished(!article.getIsPublished());

                if (article.getIsPublished()) {
                    article.setPublishedAt(LocalDateTime.now());
                    if (article.getAuthor().getRole() == User.Role.USER) {
                        redirectAttributes.addFlashAttribute("success",
                            "Bài viết của " + article.getAuthor().getName() + " đã được phê duyệt và xuất bản");
                    } else {
                        redirectAttributes.addFlashAttribute("success", "Bài viết đã được xuất bản thành công");
                    }
                } else {
                    article.setPublishedAt(null);
                    redirectAttributes.addFlashAttribute("success", "Bài viết đã được chuyển thành bản nháp");
                }

                articleService.save(article);
            } else {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }

        if ("edit".equals(returnTo)) {
            return "redirect:/admin/articles/" + id + "/edit";
        } else {
            return "redirect:/admin/articles";
        }
    }

    // Category Management
    @GetMapping("/categories")
    public String listCategories(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("currentSection", "categories");
        return "admin/categories/list";
    }

    @GetMapping("/categories/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new Category());
        return "admin/categories/form";
    }

    @PostMapping("/categories")
    public String createCategory(@ModelAttribute Category category, RedirectAttributes redirectAttributes) {
        try {
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("success", "Danh mục đã được tạo thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        Optional<Category> categoryOpt = categoryService.findById(id);
        if (categoryOpt.isEmpty()) {
            return "redirect:/admin/categories";
        }
        model.addAttribute("category", categoryOpt.get());
        return "admin/categories/form";
    }

    @PostMapping("/categories/{id}/update")
    public String updateCategory(@PathVariable Long id,
                                @ModelAttribute Category category,
                                RedirectAttributes redirectAttributes) {
        try {
            Optional<Category> existingOpt = categoryService.findById(id);
            if (existingOpt.isPresent()) {
                Category existing = existingOpt.get();
                existing.setName(category.getName());
                existing.setSlug(category.getSlug());
                existing.setDescription(category.getDescription());
                categoryService.save(existing);
                redirectAttributes.addFlashAttribute("success", "Danh mục đã được cập nhật thành công");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Danh mục đã được xóa thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa danh mục");
        }
        return "redirect:/admin/categories";
    }

    // User Management
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("currentSection", "users");
        return "admin/users/list";
    }
}