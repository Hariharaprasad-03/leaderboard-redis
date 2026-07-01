package com.zsgs.leaderboard_redis.controller;


import com.zsgs.leaderboard_redis.dto.UploadPostRequest;
import com.zsgs.leaderboard_redis.model.Post;
import com.zsgs.leaderboard_redis.repository.PostRepository;
import com.zsgs.leaderboard_redis.repository.UserRepository;
import com.zsgs.leaderboard_redis.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    /**
     * Endpoint to create/upload a new article post.
     * POST http://localhost:8080/api/posts/upload
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadPost(@RequestBody UploadPostRequest request) {
        // Find the user author from the DB
        try {
            Post savedPost = postService.post(request);
            return ResponseEntity.ok(savedPost);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint to like an existing post.
     * Increments count in MySQL and live updates the Redis ZSET.
     * POST http://localhost:8080/api/posts/{postId}/like
     */
    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(@PathVariable String postId) {
        postService.likePost(postId);
        return ResponseEntity.ok("Like tracked successfully.");
    }

    /**
     * Endpoint to fetch the Top-K real-time trending leaderboard via Redis.
     * Supports page-offset pagination.
     * GET http://localhost:8080/api/posts/trending?page=0&size=5
     */
    @GetMapping("/trending")
    public ResponseEntity<List<Post>> getTrendingPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        List<Post> trending = postService.getTrendingPosts(page, size);
        return ResponseEntity.ok(trending);
    }
}