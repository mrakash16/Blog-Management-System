package com.blog.management.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.management.dto.ApiResponse;
import com.blog.management.dto.post.PostRequest;
import com.blog.management.dto.post.PostResponse;
import com.blog.management.service.PostService;
import com.blog.management.util.SecurityUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * Create a new blog post
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PostResponse>> createPost(@Valid @RequestBody PostRequest request) {
        String email = SecurityUtils.currentUserEmail();
        PostResponse data = postService.createPost(request, email);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Post created successfully"));
    }

    /**
     * Get all posts (non-paginated)
     */
    @GetMapping
    public ResponseEntity<ApiResponse<java.util.List<PostResponse>>> getAllPosts() {
        var data = postService.getAllPosts();
        return ResponseEntity.ok(ApiResponse.success(data, "Posts retrieved successfully"));
    }

    /**
     * Get all posts with pagination and sorting
     * Example: GET /api/posts/paginated?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping("/paginated/all")
    public ResponseEntity<ApiResponse<java.util.List<PostResponse>>> getAllPostsPaginated(
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PostResponse> page = postService.getAllPostsPaginated(pageable);
        return ResponseEntity.ok(
                ApiResponse.success(
                        page.getContent(),
                        "Posts retrieved successfully",
                        new ApiResponse.PaginationInfo(
                                page.getNumber(),
                                page.getSize(),
                                page.getTotalElements(),
                                page.getTotalPages()
                        )
                )
        );
    }

    /**
     * Search posts by title and/or content
     * Example: GET /api/posts/search?keyword=java&page=0&size=10&sort=createdAt,desc
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<java.util.List<PostResponse>>> searchPosts(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PostResponse> page = postService.searchPosts(keyword, pageable);
        return ResponseEntity.ok(
                ApiResponse.success(
                        page.getContent(),
                        "Search results retrieved successfully",
                        new ApiResponse.PaginationInfo(
                                page.getNumber(),
                                page.getSize(),
                                page.getTotalElements(),
                                page.getTotalPages()
                        )
                )
        );
    }

    /**
     * Get posts by author with pagination
     * Example: GET /api/posts/author/1?page=0&size=10&sort=createdAt,desc
     */
    @GetMapping("/author/{authorId}")
    public ResponseEntity<ApiResponse<java.util.List<PostResponse>>> getPostsByAuthor(
            @PathVariable Long authorId,
            @PageableDefault(size = 10, page = 0, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<PostResponse> page = postService.getPostsByAuthor(authorId, pageable);
        return ResponseEntity.ok(
                ApiResponse.success(
                        page.getContent(),
                        "Author posts retrieved successfully",
                        new ApiResponse.PaginationInfo(
                                page.getNumber(),
                                page.getSize(),
                                page.getTotalElements(),
                                page.getTotalPages()
                        )
                )
        );
    }

    /**
     * Get post by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> getPostById(@PathVariable Long id) {
        PostResponse data = postService.getPostById(id);
        return ResponseEntity.ok(ApiResponse.success(data, "Post retrieved successfully"));
    }

    /**
     * Update a blog post (only by author)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request) {
        String email = SecurityUtils.currentUserEmail();
        PostResponse data = postService.updatePost(id, request, email);
        return ResponseEntity.ok(ApiResponse.success(data, "Post updated successfully"));
    }

    /**
     * Delete a blog post (only by author or admin)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable Long id) {
        String email = SecurityUtils.currentUserEmail();
        postService.deletePost(id, email);
        return ResponseEntity.ok(ApiResponse.success(null, "Post deleted successfully"));
    }
}
