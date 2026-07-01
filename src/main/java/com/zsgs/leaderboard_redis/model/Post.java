package com.zsgs.leaderboard_redis.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    @Id
    @Column(name = "post_id", length = 36)
    private String postId; // Your custom String identifier (e.g., UUID string)

    @Column(name = "post_content", columnDefinition = "TEXT", nullable = false)
    private String postContent;

    // Real-time tracking counter managed locally
    @Column(name = "like_count", nullable = false)
    @Builder.Default
    private Long likeCount = 0L;

    // Many-to-One ownership backlink (Foreign Key column: user_id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "user_id_fk")
    )
    @JsonBackReference
    private User user;
}
