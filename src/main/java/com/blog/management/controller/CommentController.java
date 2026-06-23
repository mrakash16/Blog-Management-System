package com.blog.management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blog.management.dto.comment.CommentRequest;
import com.blog.management.dto.comment.CommentResponse;
import com.blog.management.service.CommentService;
import com.blog.management.util.SecurityUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {
    
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(@PathVariable Long postId,
                                                        @Valid @RequestBody CommentRequest request) {
        String email = SecurityUtils.currentUserEmail();
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.createComment(postId,request, email));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getCommentsByPost(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getCommentByPost(postId));
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(@PathVariable Long postId, 
                                                         @PathVariable Long commentId,
                                                         @Valid @RequestBody CommentRequest request) {                                             
        String email = SecurityUtils.currentUserEmail();
        return ResponseEntity.ok(commentService.updateComment(commentId, request, email));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long postId,
                                              @PathVariable Long commentId){ 
        String email = SecurityUtils.currentUserEmail();
        commentService.deleteComment(commentId, email);
        return ResponseEntity.noContent().build();
    }

}
