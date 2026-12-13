package com.Dalim_Auth_App.Dalim_Project_Backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_token", indexes = {
        @Index(name = "refresh_tokens_jti_idx", columnList = "jti", unique = true),
        @Index(name = "refresh_tokens_user_id_idx", columnList = "user_id")
})

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "jti", unique = true, nullable = false, updatable = false)
    private String jti; // TODO token id

    // TODO: Identifies which user the refresh token belongs to.
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    // TODO: Stores when the refresh token was created.
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    // TODO: Stores when the refresh token will expire.
    @Column(nullable = false)
    private Instant expiresAt;

    // TODO: Indicates whether the refresh token has been revoked.
    @Column(nullable = false)
    private boolean revoked;

    // TODO: Stores the JTI of the new refresh token that replaces the old one.
    private String replacedByToken;


}
