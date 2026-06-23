package com.blog.management.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.blog.management.dto.post.PostRequest;
import com.blog.management.dto.post.PostResponse;
import com.blog.management.entity.Post;
import com.blog.management.entity.Role;
import com.blog.management.entity.User;
import com.blog.management.exception.ForbiddenOperationException;
import com.blog.management.exception.ResourceNotFoundException;
import com.blog.management.repository.PostRepository;
import com.blog.management.repository.UserRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
    @Caching(evict = {
            @CacheEvict(cacheNames = "posts", key = "'all'"),
            @CacheEvict(cacheNames = "posts", key = "#result.id", condition = "#result != null")
    })
    public PostResponse createPost(PostRequest request, String userEmail) {
        User author = getUserByEmail(userEmail);
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setAuthor(author);

        return toResponse(postRepository.save(post));

    }

    @Cacheable(cacheNames = "posts", key = "'all'")
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllWithAuthor().stream()
            .map(this::toResponse)
            .toList();
    }

    
    // Get all posts with pagination and sorting
   
    public Page<PostResponse> getAllPostsPaginated(Pageable pageable) {
        return postRepository.findAll(pageable)
                .map(this::toResponse);
    }

    
    //  Search posts by title or content with pagination
     
    public Page<PostResponse> searchPosts(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllPostsPaginated(pageable);
        }
        return postRepository.searchByTitleOrContent(keyword.trim(), pageable)
                .map(this::toResponse);
    }

    
    //  Get posts by author with pagination
    
    public Page<PostResponse> getPostsByAuthor(Long authorId, Pageable pageable) {
        return postRepository.findByAuthorId(authorId, pageable)
                .map(this::toResponse);
    }
    
    @Cacheable(cacheNames = "posts", key = "#id")
    public PostResponse getPostById(Long id) {
        Post post = postRepository.findWithAuthorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        return toResponse(post);

    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "posts", key = "'all'"),
            @CacheEvict(cacheNames = "posts", key = "#id")
    })
    public PostResponse updatePost(Long id, PostRequest request, String userEmail) {
        Post post = postRepository.findWithAuthorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        User user = getUserByEmail(userEmail);
        if (!isOwner(post.getAuthor().getId(), user)) {
            throw new ForbiddenOperationException("You can only update your own posts");
        }

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        return toResponse(postRepository.save(post));
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "posts", key = "'all'"),
            @CacheEvict(cacheNames = "posts", key = "#id")
    })
    public void deletePost(Long id, String userEmail) {
        Post post = postRepository.findWithAuthorById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + id));

        User user = getUserByEmail(userEmail);
        if (!isOwnerOrAdmin(post.getAuthor().getId(), user)) {
            throw new ForbiddenOperationException("Only owner or admin can delete this post");
        }

        postRepository.delete(post);
    }

    private boolean isOwnerOrAdmin(Long ownerID, User user) {
        return ownerID.equals(user.getId()) || user.getRole() == Role.ROLE_ADMIN;
    }

    private boolean isOwner(Long ownerID, User user) {
        return ownerID.equals(user.getId());
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getUsername(),
                post.getCreatedAt(),
                post.getUpdatedAt());

 
    }

}
