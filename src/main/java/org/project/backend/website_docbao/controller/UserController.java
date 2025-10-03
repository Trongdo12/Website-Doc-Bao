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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // User Dashboard
    @GetMapping("")
    public String userDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            model.addAttribute("user", user);
            model.addAttribute("currentSection", "dashboard");

            // Get user's recent articles
            Pageable pageable = PageRequest.of(0, 5);
            Page<Article> recentArticles = articleService.findByAuthor(user, pageable);
            model.addAttribute("recentArticles", recentArticles);
        }
        return "user/dashboard";
    }

    // User Article Management
    @GetMapping("/articles")
    public String listUserArticles(@RequestParam(defaultValue = "0") int page,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        if (userOpt.isEmpty()) {
            return "redirect:/login";
        }

        User user = userOpt.get();
        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.findByAuthor(user, pageable);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());
        model.addAttribute("currentSection", "articles");

        return "user/articles/list";
    }

    @GetMapping("/articles/new")
    public String newUserArticle(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("article", new Article());
        model.addAttribute("categories", categories);
        model.addAttribute("currentSection", "articles");
        return "user/articles/form";
    }

    @PostMapping("/articles")
    public String createUserArticle(@Valid @ModelAttribute Article article,
                                   BindingResult result,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            List<Category> categories = categoryService.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("currentSection", "articles");
            return "user/articles/form";
        }

        try {
            Optional<User> authorOpt = userService.findByEmail(userDetails.getUsername());
            if (authorOpt.isPresent()) {
                article.setAuthor(authorOpt.get());
                // User articles start as draft by default
                article.setIsPublished(false);
                articleService.save(article);
                redirectAttributes.addFlashAttribute("success", "Bài viết đã được tạo thành công và đang chờ duyệt");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/user/articles";
    }

    @GetMapping("/articles/{id}/edit")
    public String editUserArticle(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        Optional<Article> articleOpt = articleService.findById(id);

        if (userOpt.isEmpty() || articleOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết");
            return "redirect:/user/articles";
        }

        User user = userOpt.get();
        Article article = articleOpt.get();

        // Check if user owns this article
        if (!article.getAuthor().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Bạn không có quyền chỉnh sửa bài viết này");
            return "redirect:/user/articles";
        }

        List<Category> categories = categoryService.findAll();
        model.addAttribute("article", article);
        model.addAttribute("categories", categories);
        model.addAttribute("currentSection", "articles");
        return "user/articles/form";
    }

    @PostMapping("/articles/{id}/update")
    public String updateUserArticle(@PathVariable Long id,
                                   @Valid @ModelAttribute Article article,
                                   BindingResult result,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        Optional<Article> existingOpt = articleService.findById(id);

        if (userOpt.isEmpty() || existingOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết");
            return "redirect:/user/articles";
        }

        User user = userOpt.get();
        Article existing = existingOpt.get();

        // Check ownership
        if (!existing.getAuthor().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Bạn không có quyền chỉnh sửa bài viết này");
            return "redirect:/user/articles";
        }

        if (result.hasErrors()) {
            List<Category> categories = categoryService.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("currentSection", "articles");
            return "user/articles/form";
        }

        try {
            existing.setTitle(article.getTitle());
            existing.setSlug(article.getSlug());
            existing.setSummary(article.getSummary());
            existing.setContent(article.getContent());
            existing.setImageUrl(article.getImageUrl());
            existing.setCategory(article.getCategory());

            // Users can only set to draft, not publish directly
            existing.setIsPublished(false);

            articleService.save(existing);
            redirectAttributes.addFlashAttribute("success", "Bài viết đã được cập nhật thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/user/articles";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteUserArticle(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        Optional<Article> articleOpt = articleService.findById(id);

        if (userOpt.isEmpty() || articleOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy bài viết");
            return "redirect:/user/articles";
        }

        User user = userOpt.get();
        Article article = articleOpt.get();

        // Check ownership
        if (!article.getAuthor().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Bạn không có quyền xóa bài viết này");
            return "redirect:/user/articles";
        }

        try {
            articleService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Bài viết đã được xóa thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa bài viết");
        }
        return "redirect:/user/articles";
    }

    // User Profile Management
    @GetMapping("/profile")
    public String userProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
        if (userOpt.isPresent()) {
            model.addAttribute("user", userOpt.get());
            model.addAttribute("currentSection", "profile");
        }
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                               @RequestParam String email,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                // Check if email is being changed and if new email already exists
                if (!user.getEmail().equals(email) && userService.findByEmail(email).isPresent()) {
                    redirectAttributes.addFlashAttribute("error", "Email này đã được sử dụng");
                    return "redirect:/user/profile";
                }

                user.setName(name);
                user.setEmail(email);
                userService.save(user);

                redirectAttributes.addFlashAttribute("success", "Thông tin cá nhân đã được cập nhật thành công");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/user/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng");
                return "redirect:/user/profile";
            }

            User user = userOpt.get();

            // Check current password
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu hiện tại không đúng");
                return "redirect:/user/profile";
            }

            // Check new password confirmation
            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu mới và xác nhận không khớp");
                return "redirect:/user/profile";
            }

            // Validate new password length
            if (newPassword.length() < 6) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự");
                return "redirect:/user/profile";
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            userService.save(user);

            redirectAttributes.addFlashAttribute("success", "Mật khẩu đã được thay đổi thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
        }
        return "redirect:/user/profile";
    }

    @PostMapping("/profile/delete-account")
    public String deleteAccount(@RequestParam String password,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng");
                return "redirect:/user/profile";
            }

            User user = userOpt.get();

            // Check password
            if (!passwordEncoder.matches(password, user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu không đúng");
                return "redirect:/user/profile";
            }

            // Delete user account
            userService.deleteById(user.getId());

            redirectAttributes.addFlashAttribute("success", "Tài khoản đã được xóa thành công");
            return "redirect:/logout";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi xóa tài khoản");
            return "redirect:/user/profile";
        }
    }
}