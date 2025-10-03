package org.project.backend.website_docbao.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Category;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.repository.ArticleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleService articleService;

    private Article article1;
    private Article article2;
    private Article article3;
    private Category category;
    private User author;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        // Setup test data
        category = new Category();
        category.setId(1L);
        category.setName("Technology");
        category.setSlug("technology");

        author = new User();
        author.setId(1L);
        author.setName("John Doe");
        author.setEmail("john@example.com");
        author.setRole(User.Role.USER);

        article1 = createArticle(1L, "Java Programming Guide", "java-programming-guide",
                "A comprehensive guide to Java programming", "This article covers Java basics...", true);

        article2 = createArticle(2L, "Spring Boot Tutorial", "spring-boot-tutorial",
                "Learn Spring Boot framework", "Spring Boot is a powerful Java framework...", true);

        article3 = createArticle(3L, "Python vs Java", "python-vs-java",
                "Comparison between Python and Java", "Both Python and Java are popular programming languages...", true);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void searchByTitleOrContent_ShouldReturnMatchingArticles_WhenSearchingByTitle() {
        // Given
        String query = "Java";
        List<Article> matchingArticles = Arrays.asList(article1, article3);
        Page<Article> expectedPage = new PageImpl<>(matchingArticles, pageable, matchingArticles.size());

        when(articleRepository.searchByTitleOrContent(eq(query), any(Pageable.class)))
                .thenReturn(expectedPage);

        // When
        Page<Article> result = articleService.searchByTitleOrContent(query, pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertTrue(result.getContent().contains(article1));
        assertTrue(result.getContent().contains(article3));
        verify(articleRepository).searchByTitleOrContent(query, pageable);
    }

    @Test
    void searchByTitleOrContent_ShouldReturnMatchingArticles_WhenSearchingByContent() {
        // Given
        String query = "framework";
        List<Article> matchingArticles = Arrays.asList(article2);
        Page<Article> expectedPage = new PageImpl<>(matchingArticles, pageable, matchingArticles.size());

        when(articleRepository.searchByTitleOrContent(eq(query), any(Pageable.class)))
                .thenReturn(expectedPage);

        // When
        Page<Article> result = articleService.searchByTitleOrContent(query, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(article2, result.getContent().get(0));
        verify(articleRepository).searchByTitleOrContent(query, pageable);
    }

    @Test
    void searchByTitleOrContent_ShouldReturnEmptyPage_WhenNoMatchingArticles() {
        // Given
        String query = "nonexistent";
        Page<Article> emptyPage = new PageImpl<>(Arrays.asList(), pageable, 0);

        when(articleRepository.searchByTitleOrContent(eq(query), any(Pageable.class)))
                .thenReturn(emptyPage);

        // When
        Page<Article> result = articleService.searchByTitleOrContent(query, pageable);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(articleRepository).searchByTitleOrContent(query, pageable);
    }

    @Test
    void searchByTitleOrContent_ShouldHandleCaseInsensitiveSearch() {
        // Given
        String query = "SPRING";
        List<Article> matchingArticles = Arrays.asList(article2);
        Page<Article> expectedPage = new PageImpl<>(matchingArticles, pageable, matchingArticles.size());

        when(articleRepository.searchByTitleOrContent(eq(query), any(Pageable.class)))
                .thenReturn(expectedPage);

        // When
        Page<Article> result = articleService.searchByTitleOrContent(query, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(article2, result.getContent().get(0));
        verify(articleRepository).searchByTitleOrContent(query, pageable);
    }

    @Test
    void findLatestPublished_ShouldReturnPublishedArticles() {
        // Given
        List<Article> publishedArticles = Arrays.asList(article1, article2, article3);
        Page<Article> expectedPage = new PageImpl<>(publishedArticles, pageable, publishedArticles.size());

        when(articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(any(Pageable.class)))
                .thenReturn(expectedPage);

        // When
        Page<Article> result = articleService.findLatestPublished(pageable);

        // Then
        assertNotNull(result);
        assertEquals(3, result.getContent().size());
        verify(articleRepository).findByIsPublishedTrueOrderByPublishedAtDesc(pageable);
    }

    @Test
    void findByCategory_ShouldReturnArticlesInCategory() {
        // Given
        List<Article> categoryArticles = Arrays.asList(article1, article2);
        Page<Article> expectedPage = new PageImpl<>(categoryArticles, pageable, categoryArticles.size());

        when(articleRepository.findByCategoryAndIsPublishedTrueOrderByPublishedAtDesc(eq(category), any(Pageable.class)))
                .thenReturn(expectedPage);

        // When
        Page<Article> result = articleService.findByCategory(category, pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(articleRepository).findByCategoryAndIsPublishedTrueOrderByPublishedAtDesc(category, pageable);
    }

    @Test
    void findBySlug_ShouldReturnArticle_WhenSlugExists() {
        // Given
        String slug = "java-programming-guide";
        when(articleRepository.findBySlug(slug)).thenReturn(Optional.of(article1));

        // When
        Optional<Article> result = articleService.findBySlug(slug);

        // Then
        assertTrue(result.isPresent());
        assertEquals(article1, result.get());
        verify(articleRepository).findBySlug(slug);
    }

    @Test
    void findBySlug_ShouldReturnEmpty_WhenSlugDoesNotExist() {
        // Given
        String slug = "nonexistent-slug";
        when(articleRepository.findBySlug(slug)).thenReturn(Optional.empty());

        // When
        Optional<Article> result = articleService.findBySlug(slug);

        // Then
        assertTrue(result.isEmpty());
        verify(articleRepository).findBySlug(slug);
    }

    @Test
    void save_ShouldSetPublishedAt_WhenArticleIsPublishedForFirstTime() {
        // Given
        Article newArticle = createArticle(null, "New Article", "new-article",
                "Summary", "Content", true);
        newArticle.setPublishedAt(null);

        when(articleRepository.existsBySlug(newArticle.getSlug())).thenReturn(false);
        when(articleRepository.save(any(Article.class))).thenReturn(newArticle);

        // When
        Article result = articleService.save(newArticle);

        // Then
        assertNotNull(result.getPublishedAt());
        verify(articleRepository).save(newArticle);
    }

    @Test
    void save_ShouldThrowException_WhenSlugAlreadyExists() {
        // Given
        Article newArticle = createArticle(null, "New Article", "java-programming-guide",
                "Summary", "Content", true);

        when(articleRepository.existsBySlug(newArticle.getSlug())).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            articleService.save(newArticle);
        });

        assertEquals("Slug đã tồn tại", exception.getMessage());
        verify(articleRepository, never()).save(any());
    }

    @Test
    void existsBySlug_ShouldReturnTrue_WhenSlugExists() {
        // Given
        String slug = "existing-slug";
        when(articleRepository.existsBySlug(slug)).thenReturn(true);

        // When
        boolean result = articleService.existsBySlug(slug);

        // Then
        assertTrue(result);
        verify(articleRepository).existsBySlug(slug);
    }

    @Test
    void existsBySlug_ShouldReturnFalse_WhenSlugDoesNotExist() {
        // Given
        String slug = "nonexistent-slug";
        when(articleRepository.existsBySlug(slug)).thenReturn(false);

        // When
        boolean result = articleService.existsBySlug(slug);

        // Then
        assertFalse(result);
        verify(articleRepository).existsBySlug(slug);
    }

    private Article createArticle(Long id, String title, String slug, String summary, String content, boolean isPublished) {
        Article article = new Article();
        article.setId(id);
        article.setTitle(title);
        article.setSlug(slug);
        article.setSummary(summary);
        article.setContent(content);
        article.setCategory(category);
        article.setAuthor(author);
        article.setIsPublished(isPublished);

        if (isPublished) {
            article.setPublishedAt(LocalDateTime.now());
        }

        return article;
    }
}