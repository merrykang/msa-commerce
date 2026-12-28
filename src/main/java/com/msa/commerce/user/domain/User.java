package com.msa.commerce.user.domain;

import com.msa.commerce.common.domain.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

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
    @Enumerated(EnumType.STRING)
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
}
