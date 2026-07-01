package com.zsgs.leaderboard_redis.service;



import com.zsgs.leaderboard_redis.dto.UploadPostRequest;
import com.zsgs.leaderboard_redis.model.Post;
import com.zsgs.leaderboard_redis.model.User;
import com.zsgs.leaderboard_redis.repository.PostRepository;
import com.zsgs.leaderboard_redis.repository.UserRepository;
import com.zsgs.leaderboard_redis.util.IdGeneratorService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository ;
    private final IdGeneratorService idGeneratorService ;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String LEADERBOARD_KEY = "posts:trending:leaderboard";

    /**
     * Increments the like count of a post in MySQL
     * and updates its real-time score in the Redis leaderboard.
     */
    @Transactional
    public void likePost(String postId) {
        // 1. Fetch the post from MySQL and increment the persistent like count
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found with id: " + postId));
        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);

        // 2. Atomically increment the post's score inside the Redis Sorted Set (ZSET)
        redisTemplate.opsForZSet().incrementScore(LEADERBOARD_KEY, postId, 1);
    }

    /**
     * Retrieves a paginated list of trending posts ordered by
     * highest score down to lowest, using Redis sorted sets.
     */
    @Transactional(readOnly = true)
    public List<Post> getTrendingPosts(int page, int size) {
        // 1. Convert standard page/size pagination to Redis 0-based index ranges
        int start = page * size;
        int end = start + size - 1;

        // 2. Fetch the set of post IDs within the range, ordered from highest score to lowest
        Set<String> postIds = redisTemplate.opsForZSet().reverseRange(LEADERBOARD_KEY, start, end);

        if (postIds == null || postIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. Hydrate the full objects from MySQL in a single bulk query
        List<Post> posts = postRepository.findAllById(postIds);

        // 4. Map the MySQL entities by their ID for O(1) positional lookups
        Map<String, Post> postMap = posts.stream()
                .collect(Collectors.toMap(Post::getPostId, post -> post));

        // 5. Sort the database elements back into the exact order returned by Redis
        return postIds.stream()
                .map(postMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Post post(UploadPostRequest request) {
        User user = userRepository.findById(String.valueOf(request.getUserId()))
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + request.getUserId()));

        // Build the new Post with a unique String UUID identifier
        Post post = Post.builder()
                .postId(idGeneratorService.generateId("POST"))
                .postContent(request.getPostContent())
                .user(user)
                .build();

        Post savedPost = postRepository.save(post);
        return savedPost ;
    }


}
