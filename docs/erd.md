# ERD


## 0. 설계 원칙

- **모듈별 테이블** : `user`, `product` 모듈은 자기 테이블만 씁니다. 모듈 사이에는 FK 와 조인을 두지 않고 ID 값만 들고 있습니다 (예: `product_price_history.changed_by` 는 관리자 user_id 값만). 같은 모듈 안에서만 FK 를 겁니다. 이후 추가하는 주문, 결제 모듈도 같은 규칙을 따르며, 4~5주차에 결제 모듈을 별도 서비스와 DB 로 옮길 때 테이블을 그대로 들고 나갈 수 있게 합니다.
- **이력** : 가격과 재고는 바뀔 때마다 한 줄씩 남깁니다 (비기능 요구사항 "추적성").
- **동시성** : `sku.stock` 에 `version` 컬럼을 두어 이후 ORD-03 에서 낙관적 락, 비관적 락, Redis 를 비교할 수 있게 합니다.
- **공통 컬럼** : 모든 테이블에 `created_at`, `updated_at` (그림에서는 생략한 곳이 있습니다).

---

## 1. 전체 그림

```mermaid
erDiagram
    users ||--o{ refresh_token : has
    category ||--o{ category : parent
    category ||--o{ product : contains
    product ||--o{ sku : has
    product ||--o{ product_price_history : logs
    sku ||--o{ sku_stock_history : logs
```

---

## 2. user 모듈

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR email UK "로그인 아이디, 100자"
        VARCHAR password "BCrypt"
        VARCHAR name "탈퇴 시 마스킹"
        VARCHAR phone "탈퇴 시 마스킹"
        VARCHAR role "USER / ADMIN"
        VARCHAR zip_code "기본 배송지 (추정: users 에 컬럼으로)"
        VARCHAR address
        VARCHAR address_detail
        INT failed_login_count "5회면 잠금"
        DATETIME locked_until "잠금 해제 시각"
        BOOLEAN is_active "탈퇴 시 false"
        DATETIME withdrawn_at
        DATETIME created_at
        DATETIME updated_at
    }
    refresh_token {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR token_hash UK "원문 대신 해시 저장 (추정)"
        DATETIME expires_at
        DATETIME revoked_at "로그아웃, 비밀번호 변경 시"
        DATETIME created_at
    }
    users ||--o{ refresh_token : has
```

- 비밀번호 변경(USR-05) 시 `refresh_token.revoked_at` 을 전부 채웁니다.
- Refresh Token 을 Redis 에 둘지 테이블에 둘지는 열린 질문 1번입니다.

---

## 3. product 모듈

```mermaid
erDiagram
    category {
        BIGINT id PK
        BIGINT parent_id FK "NULL 이면 최상위 (추정: 2단계)"
        VARCHAR name
    }
    product {
        BIGINT id PK
        BIGINT category_id FK
        VARCHAR name
        BIGINT price "판매가"
        TEXT description
        VARCHAR image_url
        JSON tags "(추정: JSON 컬럼, 별도 테이블 대신)"
        JSON options "옵션 구조 원본 (재고 값 제외)"
        VARCHAR status "ON_SALE / SOLD_OUT / DISCONTINUED"
        BIGINT sales_count "판매량순 정렬용, 주문 확정 시 증가"
        DATETIME created_at
        DATETIME updated_at
    }
    sku {
        BIGINT id PK
        BIGINT product_id FK
        VARCHAR sku_code UK
        JSON option_values "[네이비, M]"
        INT stock "0 이상 (CHECK)"
        BOOLEAN is_active "옵션 변경으로 없어진 조합은 false"
        BIGINT version "낙관적 락"
    }
    product_price_history {
        BIGINT id PK
        BIGINT product_id FK
        BIGINT before_price
        BIGINT after_price
        BIGINT changed_by "관리자 user_id"
        DATETIME changed_at
    }
    sku_stock_history {
        BIGINT id PK
        BIGINT sku_id FK
        INT change_amount "+입고 / -주문"
        INT stock_after
        VARCHAR reason "REGISTER / INBOUND / ADJUSTMENT / ORDER / CANCEL"
        BIGINT order_id "주문 차감·복구일 때 (FK 없음, Level 2 부터 사용)"
        BIGINT changed_by
        DATETIME changed_at
    }
    category ||--o{ product : contains
    product ||--o{ sku : has
    product ||--o{ product_price_history : logs
    sku ||--o{ sku_stock_history : logs
```

- 인덱스 : `product(status, category_id, created_at)`, `product(status, price)`, `product(status, sales_count)` 로 목록 정렬 3종을 받칩니다 **(추정, 실행 계획 보고 조정)**.
- 품절 자동 처리(PRD-05) : 재고 차감 후 활성 SKU 의 `stock` 합이 0 이면 `product.status = SOLD_OUT`.

---

## 4. 기술적 결정

1. Refresh Token 을 테이블(`refresh_token`)에 둘지 Redis 에 둘지
2. 배송지를 `users` 컬럼 하나로 둘지, `user_address` 테이블로 여러 개 둘지
3. 태그를 JSON 컬럼으로 둘지 `product_tag` 테이블로 뺄지
4. 카테고리를 2단계로 둘지, 1단계로 단순하게 둘지
