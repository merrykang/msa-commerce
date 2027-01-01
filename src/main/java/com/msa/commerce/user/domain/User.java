package com.msa.commerce.user.domain;

import com.msa.commerce.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // 기본 생성자. jpa 기본 요구
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "users")
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false, length = 100)
    String email;

    @Column(nullable = false, length = 100)
    String password;

    @Column(nullable = false, length = 50)
    String name;

    @Column(nullable = false, length = 20)
    String phone;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)  // 기본값인 ORDINAL(숫자)는 enum 순서가 바뀌면 기존 데이터가 오염됨
    UserRole role;

    @Column(name = "zip_code", length = 10)
    String zipCode;

    @Column(length = 255)
    String address;

    @Column(name = "address_detail", length = 255)
    String addressDetail;

    @Column(name = "failed_login_count", nullable = false)
    int failedLoginCount;

    @Column(name = "locked_until")
    LocalDateTime lockedUntil;  // DateTime(6)과 호환

    @Column(name = "is_active", nullable = false)
    boolean isActive;

    @Column(name = "withdrawn_at")
    LocalDateTime withdrawnAt;

    // 초기 상태(role=USER, 활성, 실패 0회)를 생성자가 강제
    // 호출부가 빠뜨리거나 임의 role로 가입할 수 없음
    @Builder
    private User(String email, String password, String name, String phone) {
        this.email = email;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.role = UserRole.USER;
        this.failedLoginCount = 0;
        this.isActive = true;
    }

    /**
     * 로그인 관련 변수, 메서드
     */
    static final int MAX_FAILED_LOGIN = 5;
    static final int LOCK_MINUTES = 10;

    // 잠금 여부는 별도 boolean 컬럼이 아니라 시각 비교로 판정
    // 10분 지나면 아무 update 없이 저절로 풀림. 해제 배치, 스케줄러 필요 없음
    public boolean isLocked() {
        return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
    }

    // 423 응답에 남은 잠금 시간 안내
    public String remainingLockMessage() {
        long minutes = Duration.between(LocalDateTime.now(), lockedUntil).toMinutes() + 1;
        return "로그인이 잠겼습니다. 약 " + minutes + "분 후 다시 시도해 주세요.";
    }

    public void recordLoginFailure() {
        this.failedLoginCount++;
        if (this.failedLoginCount >= MAX_FAILED_LOGIN) {
            this.lockedUntil = LocalDateTime.now().plusMinutes(LOCK_MINUTES);
            this.failedLoginCount = 0;  // 잠금이 풀린 뒤 실패 로그인 횟수 리셋
        }
    }

    public void resetLoginFailure() {
        this.failedLoginCount = 0;
        this.lockedUntil = null;
    }
}
