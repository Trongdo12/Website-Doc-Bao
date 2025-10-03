package org.project.backend.website_docbao.repository;

import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Optional<Article> findBySlug(String slug);

    Page<Article> findByIsPublishedTrueOrderByPublishedAtDesc(Pageable pageable);

    Page<Article> findByCategoryAndIsPublishedTrueOrderByPublishedAtDesc(Category category, Pageable pageable);

    @Query("SELECT a FROM Article a WHERE a.isPublished = true AND " +
           "(LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.content) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY a.publishedAt DESC")
    Page<Article> searchByTitleOrContent(@Param("query") String query, Pageable pageable);

    boolean existsBySlug(String slug);

    Page<Article> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Article> findByAuthorOrderByCreatedAtDesc(User author, Pageable pageable);

    Page<Article> findByAuthorRoleAndIsPublishedFalseOrderByCreatedAtDesc(User.Role role, Pageable pageable);

    long countByAuthorRoleAndIsPublishedFalse(User.Role role);
}