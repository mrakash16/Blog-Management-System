package com.blog.management.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.blog.management.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = {"author", "post" })
    @Query("SELECT c FROM Comment c WHERE c.id = :id")
    Optional<Comment> findWithAuthorAndPostById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"author" })
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId")
    List<Comment> findAllByPostId(@Param("postId") Long postId);
    
}
