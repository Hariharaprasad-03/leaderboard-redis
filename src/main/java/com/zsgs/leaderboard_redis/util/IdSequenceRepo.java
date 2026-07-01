package com.zsgs.leaderboard_redis.util;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdSequenceRepo extends JpaRepository<IdSequence,String>{
}