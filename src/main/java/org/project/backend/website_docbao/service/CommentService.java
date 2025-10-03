package org.project.backend.website_docbao.service;

import lombok.RequiredArgsConstructor;
import org.project.backend.website_docbao.dto.CommentDto;
import org.project.backend.website_docbao.entity.Article;
import org.project.backend.website_docbao.entity.Comment;
import org.project.backend.website_docbao.entity.User;
import org.project.backend.website_docbao.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public List<Comment> findByArticle(Article article) {
        return commentRepository.findByArticleAndParentIsNullOrderByCreatedAtAsc(article);
    }

    @Transactional(readOnly = true)
    public List<Comment> findReplies(Comment parent) {
        return commentRepository.findByParentOrderByCreatedAtAsc(parent);
    }

    public Comment createComment(CommentDto commentDto, Article article, User user) {
        Comment comment = new Comment();
        comment.setContent(commentDto.getContent());
        comment.setArticle(article);
        comment.setUser(user);

        if (commentDto.getParentId() != null) {
            Optional<Comment> parent = commentRepository.findById(commentDto.getParentId());
            parent.ifPresent(comment::setParent);
        }

        return commentRepository.save(comment);
    }

    public void deleteById(Long id) {
        commentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Comment> findById(Long id) {
        return commentRepository.findById(id);
    }
}