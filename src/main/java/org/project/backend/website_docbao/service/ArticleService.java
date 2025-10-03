package org.project.backend.website_docbao.service;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.repository.ArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    @Transactional(readOnly = true)
    public Page<Article> findLatestPublished(Pageable pageable) {
        return articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Article> findByCategory(Category category, Pageable pageable) {
        return articleRepository.findByCategoryAndIsPublishedTrueOrderByPublishedAtDesc(category, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Article> findBySlug(String slug) {
        return articleRepository.findBySlug(slug);
    }

    @Transactional(readOnly = true)
    public Page<Article> searchByTitleOrContent(String query, Pageable pageable) {
        return articleRepository.searchByTitleOrContent(query, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Article> findAllForAdmin(Pageable pageable) {
        return articleRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Article> findByAuthor(User author, Pageable pageable) {
        return articleRepository.findByAuthorOrderByCreatedAtDesc(author, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    public Article save(Article article) {
        if (article.getId() == null && articleRepository.existsBySlug(article.getSlug())) {
            throw new RuntimeException("Slug đã tồn tại");
        }

        if (article.getIsPublished() && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }

        return articleRepository.save(article);
    }

    public void deleteById(Long id) {
        articleRepository.deleteById(id);
    }

    public boolean existsBySlug(String slug) {
        return articleRepository.existsBySlug(slug);
    }

    @Transactional(readOnly = true)
    public Page<Article> findPendingUserArticles(Pageable pageable) {
        return articleRepository.findByAuthorRoleAndIsPublishedFalseOrderByCreatedAtDesc(User.Role.USER, pageable);
    }

    @Transactional(readOnly = true)
    public long countPendingUserArticles() {
        return articleRepository.countByAuthorRoleAndIsPublishedFalse(User.Role.USER);
    }
}