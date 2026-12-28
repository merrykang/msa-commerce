package com.msa.commerce.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing  // 감사 기능 on: AuditingEntityListener 가 실제로 동작하게 해줌
public class JpaAuditingConfig {
}