package org.project.backend.website_docbao.repository;

import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT c FROM Comment c WHERE c.article = :article AND c.parent IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findByArticleAndParentIsNullOrderByCreatedAtAsc(@Param("article") Article article);

    List<Comment> findByParentOrderByCreatedAtAsc(Comment parent);
}