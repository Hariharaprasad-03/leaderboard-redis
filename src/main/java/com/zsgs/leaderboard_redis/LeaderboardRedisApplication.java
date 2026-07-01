package com.zsgs.leaderboard_redis;

import com.zsgs.leaderboard_redis.dto.UploadPostRequest;
import com.zsgs.leaderboard_redis.model.Post;
import com.zsgs.leaderboard_redis.model.User;
import com.zsgs.leaderboard_redis.repository.UserRepository;
import com.zsgs.leaderboard_redis.service.PostService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class LeaderboardRedisApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeaderboardRedisApplication.class, args);
	}

	@Bean
	public CommandLineRunner simpleInitializer(UserRepository userRepository, PostService postService) {
		return args -> {
			System.out.println(">>> Initializing 10 Users and Posts...");

			for (int i = 1; i <= 10; i++) {
				String userId = String.format("USER%03d", i); // USER001 to USER010

				// 1. Create and persist the user
				User user = User.builder()
						.id(userId)
						.username("User " + i)
						.email("user" + i + "@zsgs.com")
						.build();
				userRepository.save(user);

				// 2. Build the request DTO
				UploadPostRequest request = UploadPostRequest.builder()
						.userId(userId)
						.postContent("This is a quick real-time engineering article content text by " + userId)
						.build();

				// 3. Add the post through your service method
				Post post = postService.post(request);
			}

			System.out.println(">>> Data generation complete! Ready to accept likes via Postman.");
		};
	}

}
