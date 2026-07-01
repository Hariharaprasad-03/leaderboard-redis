package com.zsgs.leaderboard_redis.service;

import com.zsgs.leaderboard_redis.model.Post;
import com.zsgs.leaderboard_redis.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrendingService {

    private static final String LEADERBOARD_KEY = "posts:trending:leaderboard";
    private final RedisTemplate redisTemplate ;
    private final PostRepository postRepository ;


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
}
