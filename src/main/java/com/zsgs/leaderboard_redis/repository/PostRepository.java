package com.zsgs.leaderboard_redis.repository;

import com.zsgs.leaderboard_redis.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post,String> {
}
