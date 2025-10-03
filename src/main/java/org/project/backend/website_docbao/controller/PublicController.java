package org.project.backend.website_docbao.controller;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.dto.CommentDto;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.Comment;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.service.ArticleService;
import org.project.backend.website_docbao.service.CategoryService;
import org.project.backend.website_docbao.service.CommentService;
import org.project.backend.website_docbao.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final CommentService commentService;
    private final UserService userService;

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.findLatestPublished(pageable);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());

        return "index";
    }

    @GetMapping("/category/{slug}")
    public String categoryArticles(@PathVariable String slug,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model) {
        Optional<Category> categoryOpt = categoryService.findBySlug(slug);
        if (categoryOpt.isEmpty()) {
            return "redirect:/";
        }

        Category category = categoryOpt.get();
        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.findByCategory(category, pageable);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());

        return "category_list";
    }

    @GetMapping("/article/{slug}")
    public String articleDetail(@PathVariable String slug,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        Optional<Article> articleOpt = articleService.findBySlug(slug);
        if (articleOpt.isEmpty()) {
            return "redirect:/";
        }

        Article article = articleOpt.get();
        List<Comment> comments = commentService.findByArticle(article);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("article", article);
        model.addAttribute("comments", comments);
        model.addAttribute("categories", categories);
        model.addAttribute("commentDto", new CommentDto());
        model.addAttribute("isLoggedIn", userDetails != null);

        return "article_detail";
    }

    @GetMapping("/search")
    public String search(@RequestParam String q,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        if (q == null || q.trim().isEmpty()) {
            return "redirect:/";
        }

        Pageable pageable = PageRequest.of(page, 10);
        Page<Article> articles = articleService.searchByTitleOrContent(q.trim(), pageable);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("articles", articles);
        model.addAttribute("categories", categories);
        model.addAttribute("searchQuery", q);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", articles.getTotalPages());

        return "search";
    }

    @PostMapping("/article/{slug}/comments")
    public String addComment(@PathVariable String slug,
                           @Valid @ModelAttribute CommentDto commentDto,
                           BindingResult result,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            redirectAttributes.addFlashAttribute("error", "Bạn cần đăng nhập để bình luận");
            return "redirect:/article/" + slug;
        }

        Optional<Article> articleOpt = articleService.findBySlug(slug);
        if (articleOpt.isEmpty()) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung bình luận không hợp lệ");
            return "redirect:/article/" + slug;
        }

        Article article = articleOpt.get();
        Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());

        if (userOpt.isPresent()) {
            commentService.createComment(commentDto, article, userOpt.get());
            redirectAttributes.addFlashAttribute("success", "Bình luận đã được thêm thành công");
        }

        return "redirect:/article/" + slug;
    }
}