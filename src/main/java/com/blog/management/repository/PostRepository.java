package com.blog.management.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.blog.management.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = {"author" })
    @Query("SELECT p FROM Post p WHERE p.id = :id")
    Optional<Post> findWithAuthorById(@Param("id") Long id);

    /**
     * Find all posts and fetch author eagerly (used by non-paginated endpoints)
     */
    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT p FROM Post p")
    java.util.List<Post> findAllWithAuthor();

    /**
     * Find all posts with pagination and sorting
     */
    @EntityGraph(attributePaths = {"author"})
    Page<Post> findAll(Pageable pageable);

    /**
     * Search posts by title or content with pagination
     */
    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT p FROM Post p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Post> searchByTitleOrContent(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find all posts by author with pagination
     */
    @EntityGraph(attributePaths = {"author"})
    Page<Post> findByAuthorId(@Param("authorId") Long authorId, Pageable pageable);
}
