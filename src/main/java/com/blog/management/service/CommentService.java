package com.blog.management.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.blog.management.dto.comment.CommentRequest;
import com.blog.management.dto.comment.CommentResponse;
import com.blog.management.entity.Comment;
import com.blog.management.entity.Post;
import com.blog.management.entity.Role;
import com.blog.management.entity.User;
import com.blog.management.exception.ForbiddenOperationException;
import com.blog.management.exception.ResourceNotFoundException;
import com.blog.management.repository.CommentRepository;
import com.blog.management.repository.PostRepository;
import com.blog.management.repository.UserRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public CommentService(CommentRepository commentRepository,
            PostRepository postRepository,
            UserRepository userRepository,
            EmailService emailService) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;

    }

    public CommentResponse createComment(Long postId, CommentRequest request, String userEmail) {

        Post post = postRepository.findWithAuthorById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        User author = getUserByEmail(userEmail);

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setContent(request.getContent());
        comment.setAuthor(author);

        Comment saved = commentRepository.save(comment);
        if (!author.getId().equals(post.getAuthor().getId())) {
        emailService.notifyPostAuthorForNewComment(post.getAuthor().getEmail(), post.getTitle());
        }

        return toResponse(saved);

    }

    public List<CommentResponse> getCommentByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }
        return commentRepository.findAllByPostId(postId).stream()
                .map(this::toResponse)
                .toList();
    }

    public CommentResponse updateComment(Long commentId, CommentRequest request, String userEmail){
        Comment comment = commentRepository.findWithAuthorAndPostById(commentId)
        .orElseThrow(()-> new ResourceNotFoundException("Comment not found with id: "+commentId));

        User user = getUserByEmail(userEmail);

        if(!isOwner(comment.getAuthor().getId(), user)){
            throw new ForbiddenOperationException("You can only update your own comments");
        }

        comment.setContent(request.getContent());
        return toResponse(commentRepository.save(comment));
    }

    public void deleteComment(Long commentId, String userEmail) {
        Comment comment = commentRepository.findWithAuthorAndPostById(commentId)
        .orElseThrow(()-> new ResourceNotFoundException("Comment not found with id: "+commentId));

        User user = getUserByEmail(userEmail);
        if (!isOwnerOrAdmin(comment.getAuthor().getId(), user)) {
            throw new ForbiddenOperationException("Only owner or admin can delete this comment");
        }

        commentRepository.delete(comment);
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

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getPost().getId(),
                comment.getAuthor().getUsername(),
                comment.getCreatedAt(),
                comment.getUpdatedAt());

        // Check later
        // Notice: post.getAuthor().getUsername() is being used.
        // Remember your refresh-token bug? You changed:
        // getUsername() to return email.
        // If that's true now: post.getAuthor().getUsername() will return:
        // akash@gmail.com not Akash
        // Check your User entity. If:
        // @Override
        // public String getUsername() {
        // return email;
        // }
        // then you probably want: post.getAuthor().getUsername() replaced with:
        // post.getAuthor().getDisplayName() or post.getAuthor().getName() depending on
        // your field names.
        // Otherwise API responses will show email as author name.

    }

}
