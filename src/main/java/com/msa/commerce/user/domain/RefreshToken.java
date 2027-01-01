package com.msa.commerce.user.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "refresh_token")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "user_id", nullable = false)
    Long userId;  // refresh token을 타고 유저 정보 조회하지 않을 것임. 따라서 연관 관계 설정 대신 값으로

    @Column(name = "token_hash", nullable = false, length = 64)
    String tokenHash;  // 원문 대신 SHA-256 해시만 저장 -> DB가 유출되어도 토큰 재사용 불가

    @Column(name = "expires_at", nullable = false)
    LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    LocalDateTime revokedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @Builder
    private RefreshToken(Long userId, String tokenHash, LocalDateTime expiresAt) {
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    // 사용 가능한 토큰인가: 폐기 안 됐고 + 아직 만료 전
    public boolean isUsable() {
        return revokedAt == null && expiresAt.isAfter(LocalDateTime.now());
    }

    // 리프레쉬 토큰 폐기하지 않고 폐기 시각만 기록
    // 목적: 1) 폐기 시점 추적 2) 폐기된 토큰으로 들어 오는 요청 이상 탐지 가능
    public void revoke() {
        this.revokedAt = LocalDateTime.now();
    }
}
