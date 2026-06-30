package com.zsgs.leaderboard_redis.repository;

import com.zsgs.leaderboard_redis.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,String> {
}
