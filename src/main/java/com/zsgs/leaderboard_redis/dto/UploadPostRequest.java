package com.zsgs.leaderboard_redis.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadPostRequest {
    private String userId;        // The ID of the user who is uploading the article
    private String postContent; // The text content of the article
}