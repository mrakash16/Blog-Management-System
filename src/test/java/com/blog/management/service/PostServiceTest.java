package com.blog.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.util.Optional;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.blog.management.dto.post.PostRequest;
import com.blog.management.dto.post.PostResponse;
import com.blog.management.entity.Post;
import com.blog.management.entity.Role;
import com.blog.management.entity.User;
import com.blog.management.exception.ForbiddenOperationException;
import com.blog.management.repository.PostRepository;
import com.blog.management.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostService postService;

    private User owner;
    private User otherUser;
    private Post post;

    @BeforeEach
    void setup() throws Exception {
        owner = new User();
        setId(owner, 1L);
        owner.setEmail("owner@example.com");
        owner.setRole(Role.ROLE_USER);

        otherUser = new User();
        setId(otherUser, 2L);
        otherUser.setEmail("other@example.com");
        otherUser.setRole(Role.ROLE_USER);

        post = new Post();
        setId(post, 10L);
        post.setTitle("Old title");
        post.setContent("Old content");
        post.setAuthor(owner);

    }

    @Test
    void updatePost_shouldSucceed_whenOwnerUpdates() {
        PostRequest request = new PostRequest();
        request.setTitle("New title");
        request.setContent("New content");

        when(postRepository.findWithAuthorById(10L)).thenReturn(Optional.of(post));
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PostResponse response = postService.updatePost(10L, request, "owner@example.com");

        assertEquals("New title", response.getTitle());
        assertEquals("New content", response.getContent());

    }

    @Test
    void updatePost_shouldThrowForbidden_whenNotOwnerOrAdmin(){
        PostRequest request = new PostRequest();
        request.setTitle("New title");
        request.setContent("New content");

        when(postRepository.findWithAuthorById(10L)).thenReturn(Optional.of(post));
        when(userRepository.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));

        assertThrows(ForbiddenOperationException.class, ()->postService.updatePost(10L, request, "other@example.com"));
    }

    private void setId(Object target, Long id) throws Exception {
        Field field = target.getClass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(target, id);
    }

}
