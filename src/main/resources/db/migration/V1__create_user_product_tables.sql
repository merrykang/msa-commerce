-- =========================
-- user 모듈
-- =========================
CREATE TABLE users (
                       id                 BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                       email              VARCHAR(100) NOT NULL,
                       password           VARCHAR(100) NOT NULL COMMENT 'BCrypt 해시',
                       name               VARCHAR(50)  NOT NULL COMMENT '탈퇴 시 마스킹',
                       phone              VARCHAR(20)  NOT NULL COMMENT '탈퇴 시 마스킹',
                       role               VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
                       zip_code           VARCHAR(10)  NULL,
                       address            VARCHAR(255) NULL,
                       address_detail     VARCHAR(255) NULL,
                       failed_login_count INT          NOT NULL DEFAULT 0,
                       locked_until       DATETIME(6)  NULL,
                       is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
                       withdrawn_at       DATETIME(6)  NULL,
                       created_at         DATETIME(6)  NOT NULL,
                       updated_at         DATETIME(6)  NOT NULL,
                       UNIQUE KEY uk_users_email (email)
);

CREATE TABLE refresh_token (
                               id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                               user_id    BIGINT       NOT NULL,
                               token_hash VARCHAR(255) NOT NULL,
                               expires_at DATETIME(6)  NOT NULL,
                               revoked_at DATETIME(6)  NULL COMMENT '로그아웃·비밀번호 변경 시',
                               created_at DATETIME(6)  NOT NULL,
                               UNIQUE KEY uk_refresh_token_hash (token_hash),
                               CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- =========================
-- product 모듈
-- =========================
CREATE TABLE category (
                          id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          parent_id  BIGINT       NULL COMMENT 'NULL이면 최상위',
                          name       VARCHAR(100) NOT NULL,
                          created_at DATETIME(6)  NOT NULL,
                          updated_at DATETIME(6)  NOT NULL,
                          CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category (id)
);

CREATE TABLE product (
                         id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                         category_id BIGINT       NOT NULL,
                         name        VARCHAR(200) NOT NULL,
                         price       BIGINT       NOT NULL COMMENT '판매가',
                         description TEXT         NULL,
                         image_url   VARCHAR(500) NULL,
                         tags        JSON         NULL,
                         options     JSON         NULL COMMENT '옵션 구조 원본 (재고 제외)',
                         status      VARCHAR(20)  NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE / SOLD_OUT / DISCONTINUED',
                         sales_count BIGINT       NOT NULL DEFAULT 0,
                         created_at  DATETIME(6)  NOT NULL,
                         updated_at  DATETIME(6)  NOT NULL,
                         KEY idx_product_list_latest (status, category_id, created_at),
                         KEY idx_product_list_price  (status, price),
                         KEY idx_product_list_sales  (status, sales_count),
                         CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id)
);

CREATE TABLE sku (
                     id            BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
                     product_id    BIGINT      NOT NULL,
                     sku_code      VARCHAR(50) NOT NULL,
                     option_values JSON        NULL COMMENT '예: ["네이비","M"]',
                     stock         INT         NOT NULL,
                     is_active     BOOLEAN     NOT NULL DEFAULT TRUE,
                     version       BIGINT      NOT NULL DEFAULT 0 COMMENT '낙관적 락',
                     created_at    DATETIME(6) NOT NULL,
                     updated_at    DATETIME(6) NOT NULL,
                     UNIQUE KEY uk_sku_code (sku_code),
                     CONSTRAINT fk_sku_product FOREIGN KEY (product_id) REFERENCES product (id),
                     CONSTRAINT chk_sku_stock CHECK (stock >= 0)
);

CREATE TABLE product_price_history (
                                       id           BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                       product_id   BIGINT      NOT NULL,
                                       before_price BIGINT      NOT NULL,
                                       after_price  BIGINT      NOT NULL,
                                       changed_by   BIGINT      NOT NULL COMMENT '관리자 user_id (모듈 간 FK 없음)',
                                       changed_at   DATETIME(6) NOT NULL,
                                       KEY idx_price_history_product (product_id, changed_at),
                                       CONSTRAINT fk_price_history_product FOREIGN KEY (product_id) REFERENCES product (id)
);

CREATE TABLE sku_stock_history (
                                   id            BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                   sku_id        BIGINT      NOT NULL,
                                   change_amount INT         NOT NULL COMMENT '+입고 / -주문',
                                   stock_after   INT         NOT NULL,
                                   reason        VARCHAR(20) NOT NULL COMMENT 'REGISTER/INBOUND/ADJUSTMENT/ORDER/CANCEL',
                                   order_id      BIGINT      NULL COMMENT 'FK 없음, Level 2부터',
                                   changed_by    BIGINT      NULL,
                                   changed_at    DATETIME(6) NOT NULL,
                                   KEY idx_stock_history_sku (sku_id, changed_at),
                                   CONSTRAINT fk_stock_history_sku FOREIGN KEY (sku_id) REFERENCES sku (id)
);