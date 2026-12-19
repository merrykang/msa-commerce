# API 문서

---

## 1. 공통 사항

| 항목 | 내용 |
|---|---|
| Base URL | `http://localhost:8080` |
| 인증 방식 | JWT (`Authorization: Bearer {accessToken}`), Refresh Token 으로 재발급 |
| Content-Type | `application/json` |
| 날짜 형식 | `yyyy-MM-dd HH:mm:ss` |
| 페이지 요청 | 오프셋 : `page`(0부터), `size`(기본 20) |
| 금액 단위 | 원, `Long` **(추정)** |
| Swagger | `http://localhost:8080/swagger-ui.html` (서비스별로 따로) |
| 헬스 체크 | `GET /actuator/health` (OPS-04, k8s probe 로 재사용), `/actuator/health/liveness`, `/actuator/health/readiness` |
| 요청 ID | 응답 헤더 `X-Request-Id`. 요청에 있으면 그대로 쓰고 없으면 진입점에서 발급 (OPS-03) |

### 공통 응답 형식

```json
// 성공
{
  "data": { }
}

// 실패
{
  "error": {
    "errorCode": "NOT_FOUND_PRODUCT",
    "errorMessage": "상품을 찾을 수 없습니다."
  }
}
```

### 페이지 응답 형식

```json
{
  "data": {
    "content": [ ],
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 135,
    "totalPages": 7,
    "isFirst": true,
    "isLast": false
  }
}
```

### 에러 코드

| HTTP 상태 | errorCode | 발생 상황 | 관련 요구사항 |
|:---:|---|---|---|
| 400 | `VALIDATION_ERROR` | 입력값 검증 실패 | 공통 |
| 401 | `UNAUTHORIZED` | 토큰 없음 또는 Access Token 만료 | 공통, USR-02 |
| 403 | `FORBIDDEN` | 일반 회원이 관리자 API 호출 | USR-03 |
| 400 | `INVALID_PASSWORD_RULE` | 비밀번호 규칙(8자 이상, 영문, 숫자, 특수문자) 위반 | USR-01, USR-05 |
| 409 | `DUPLICATE_EMAIL` | 이미 가입된 이메일 | USR-01 |
| 401 | `LOGIN_FAILED` | 이메일 또는 비밀번호 불일치 | USR-02 |
| 423 | `LOGIN_LOCKED` | 5회 연속 실패로 10분 잠금 **(추정: 상태 코드 423)** | USR-02 |
| 401 | `INVALID_REFRESH_TOKEN` | 만료, 무효화된 Refresh Token | USR-02, USR-05 |
| 400 | `EMAIL_NOT_UPDATABLE` | 이메일 수정 요청 | USR-04 |
| 400 | `PASSWORD_MISMATCH` | 현재 비밀번호 불일치 (비밀번호 변경, 탈퇴) | USR-05, USR-06 |
| 400 | `SAME_AS_OLD_PASSWORD` | 새 비밀번호가 기존과 같음 | USR-05 |
| 409 | `ORDER_IN_PROGRESS` | 진행 중인 주문이 있어 탈퇴 불가 | USR-06 |
| 404 | `NOT_FOUND_USER` | 없는 회원 | 공통 |
| 400 | `INVALID_OPTION_STRUCTURE` | 옵션 JSON 구조 오류 | PRD-01 |
| 404 | `NOT_FOUND_PRODUCT` | 없는 상품, 판매 종료 상품 상세 조회 | PRD-02 |
| 404 | `NOT_FOUND_SKU` | 없는 SKU | PRD-01 |

---

## 2. API 목록

| 도메인 | 요구사항 ID | 기능 | Method | URL | 인증 | 권한 | 상태 |
|---|---|---|:---:|---|:---:|:---:|:---:|
| 회원 | USR-01 | 회원가입 | POST | `/api/users` | X | - | 설계 |
| 회원 | USR-02 | 로그인 | POST | `/api/auth/login` | X | - | 설계 |
| 회원 | USR-02 | 토큰 재발급 | POST | `/api/auth/reissue` | X | - | 설계 |
| 회원 | USR-02 | 로그아웃 **(추정)** | POST | `/api/auth/logout` | O | USER | 설계 |
| 회원 | USR-03 | 관리자 권한 부여 | PATCH | `/api/admin/users/{userId}/role` | O | ADMIN | 설계 |
| 회원 | USR-04 | 내 정보 조회 | GET | `/api/users/me` | O | USER | 설계 |
| 회원 | USR-04 | 내 정보 수정 | PATCH | `/api/users/me` | O | USER | 설계 |
| 회원 | USR-05 | 비밀번호 변경 | PATCH | `/api/users/me/password` | O | USER | 설계 |
| 회원 | USR-06 | 회원 탈퇴 | DELETE | `/api/users/me` | O | USER | 설계 |
| 상품 | PRD-01 | 상품 등록 | POST | `/api/admin/products` | O | ADMIN | 설계 |
| 상품 | PRD-01 | 상품 수정 | PUT | `/api/admin/products/{productId}` | O | ADMIN | 설계 |
| 상품 | PRD-01, PRD-05 | 판매 상태 변경 | PATCH | `/api/admin/products/{productId}/status` | O | ADMIN | 설계 |
| 재고 | PRD-01, PRD-05 | SKU 재고 조정 **(추정)** | PATCH | `/api/admin/skus/{skuId}/stock` | O | ADMIN | 설계 |
| 상품 | PRD-02 | 상품 목록 조회 | GET | `/api/products` | X | - | 설계 |
| 상품 | PRD-02 | 상품 상세 조회 | GET | `/api/products/{productId}` | X | - | 설계 |
| 장바구니 | PRD-04 | 장바구니 조회, 담기, 수량 변경, 삭제 | GET, POST, PATCH, DELETE | `/api/cart`, `/api/cart/items/{skuId}` | △ | - | 보류 |

<!-- 상태 : 설계 / 구현 중 / 완료 -->
<!-- 인증 △ : 비회원은 쿠키, 회원은 토큰으로 식별 -->

> PRD-05(품절 자동 처리)는 별도 API 가 아니라 재고 차감, 재고 조정 안에서 처리합니다.

---

## 3. API 상세

### 회원

### [USR-01] 회원가입

`POST /api/users`

- **설명** : 일반 회원으로 가입합니다. 관리자 권한은 가입 후 관리자가 부여합니다.
- **인증 / 권한** : 불필요
- **관련 수용 기준** : 중복 이메일 409, 비밀번호 규칙 위반 400

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `email` | String | O | 이메일 형식, 100자 이하 | 로그인 아이디 |
| `password` | String | O | 8자 이상, 영문, 숫자, 특수문자 포함 | 비밀번호 |
| `name` | String | O | 50자 이하 | 이름 |
| `phone` | String | O | `010-0000-0000` 형식 | 휴대폰 번호 |

```json
{
  "email": "minji@sparta.com",
  "password": "sparta123!",
  "name": "김민지",
  "phone": "010-1234-5678"
}
```

**Response** `201 Created` **(추정: 200 대신 201)**

| 필드 | 타입 | 설명 |
|---|---|---|
| `userId` | Long | 회원 ID |
| `email` | String | 이메일 |
| `name` | String | 이름 |
| `role` | String | `USER` |
| `createdAt` | String | 가입 일시 |

```json
{
  "data": {
    "userId": 39,
    "email": "minji@sparta.com",
    "name": "김민지",
    "role": "USER",
    "createdAt": "2026-12-19 10:24:00"
  }
}
```

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 400 | `VALIDATION_ERROR` | 이메일, 휴대폰 형식 오류, 빈 값 |
| 400 | `INVALID_PASSWORD_RULE` | 비밀번호 규칙 위반 |
| 409 | `DUPLICATE_EMAIL` | 이미 가입된 이메일 |

---

### [USR-02] 로그인

`POST /api/auth/login`

- **설명** : 이메일과 비밀번호로 로그인하고 Access Token, Refresh Token 을 발급합니다. 같은 계정으로 5회 연속 실패하면 10분간 잠급니다. 
- **인증 / 권한** : 불필요
- **관련 수용 기준** : 만료된 Access Token 은 401, Refresh Token 으로 재발급 가능

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `email` | String | O | 이메일 형식 | 로그인 아이디 |
| `password` | String | O | | 비밀번호 |

```json
{ "email": "minji@sparta.com", "password": "sparta123!" }
```

**Response** `200 OK`

| 필드 | 타입 | 설명 |
|---|---|---|
| `accessToken` | String | Access Token (유효 30분 **(추정)**) |
| `refreshToken` | String | Refresh Token (유효 14일 **(추정)**) |
| `userId` | Long | 회원 ID |
| `role` | String | `USER` / `ADMIN` |

```json
{
  "data": {
    "accessToken": "eyJhbGciOi...",
    "refreshToken": "eyJhbGciOi...",
    "userId": 39,
    "role": "USER"
  }
}
```

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 401 | `LOGIN_FAILED` | 이메일 없음 또는 비밀번호 불일치 |
| 423 | `LOGIN_LOCKED` | 5회 연속 실패, 응답 메시지에 남은 잠금 시간 안내 |

---

### [USR-02] 토큰 재발급

`POST /api/auth/reissue`

- **설명** : Refresh Token 으로 새 Access Token 과 Refresh Token 을 발급합니다. 사용한 Refresh Token 은 폐기합니다 **(추정: Refresh Token Rotation)**.
- **인증 / 권한** : 불필요 (Refresh Token 으로 확인)

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `refreshToken` | String | O | | Refresh Token |

**Response** `200 OK` : 로그인 응답과 같음

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 401 | `INVALID_REFRESH_TOKEN` | 만료, 폐기, 비밀번호 변경으로 무효화된 토큰 |

---

### [USR-02] 로그아웃 (추정)

`POST /api/auth/logout`

- **설명** : 현재 기기의 Refresh Token 을 폐기합니다. 기획안에 명시는 없지만 Refresh Token 저장 구조상 필요해 추가했습니다.
- **인증 / 권한** : 로그인 필요 / USER

**Request Body** : `{ "refreshToken": "..." }`

**Response** `200 OK` : `{ "data": null }`

---

### [USR-03] 관리자 권한 부여

`PATCH /api/admin/users/{userId}/role`

- **설명** : 관리자가 특정 회원의 권한을 바꿉니다.
- **인증 / 권한** : 로그인 필요 / ADMIN
- **관련 수용 기준** : 일반 회원이 관리자 API 를 호출하면 403

**Path Parameter**

| 이름 | 위치 | 타입 | 필수 | 설명 |
|---|:---:|---|:---:|---|
| `userId` | path | Long | O | 대상 회원 ID |

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `role` | String | O | `USER` / `ADMIN` | 바꿀 권한 |

**Response** `200 OK` : `{ "data": { "userId": 39, "role": "ADMIN" } }`

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 403 | `FORBIDDEN` | 일반 회원이 호출 |
| 404 | `NOT_FOUND_USER` | 없는 회원 |

---

### [USR-04] 내 정보 조회

`GET /api/users/me`

- **설명** : 로그인한 회원의 이름, 이메일, 휴대폰 번호, 기본 배송지, 보유 포인트를 조회합니다.
- **인증 / 권한** : 로그인 필요 / USER

**Response** `200 OK`

| 필드 | 타입 | 설명 |
|---|---|---|
| `userId` | Long | 회원 ID |
| `email` | String | 이메일 |
| `name` | String | 이름 |
| `phone` | String | 휴대폰 번호 |
| `defaultAddress` | Object | 기본 배송지 (`zipCode`, `address`, `addressDetail`) **(추정: 필드 구성)** |
| `pointBalance` | Long | 보유 포인트 (포인트 도메인 구현 전까지 0) |

```json
{
  "data": {
    "userId": 39,
    "email": "minji@sparta.com",
    "name": "김민지",
    "phone": "010-1234-5678",
    "defaultAddress": {
      "zipCode": "06236",
      "address": "서울시 강남구 테헤란로 123",
      "addressDetail": "4층"
    },
    "pointBalance": 50000
  }
}
```

---

### [USR-04] 내 정보 수정

`PATCH /api/users/me`

- **설명** : 이름, 휴대폰 번호, 기본 배송지를 수정합니다. 보낸 필드만 바뀝니다.
- **인증 / 권한** : 로그인 필요 / USER
- **관련 수용 기준** : 이메일 수정 요청은 거부

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `name` | String | X | 50자 이하 | 이름 |
| `phone` | String | X | 휴대폰 형식 | 휴대폰 번호 |
| `defaultAddress` | Object | X | | 기본 배송지 |

**Response** `200 OK` : 내 정보 조회 응답과 같음

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 400 | `EMAIL_NOT_UPDATABLE` | 요청에 `email` 이 포함됨 |

---

### [USR-05] 비밀번호 변경

`PATCH /api/users/me/password`

- **설명** : 현재 비밀번호를 확인하고 새 비밀번호로 바꿉니다. 바꾼 뒤 이 회원의 Refresh Token 을 모두 폐기합니다.
- **인증 / 권한** : 로그인 필요 / USER
- **관련 수용 기준** : 변경 후 기존 Refresh Token 으로 재발급 불가

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `currentPassword` | String | O | | 현재 비밀번호 |
| `newPassword` | String | O | 비밀번호 규칙 | 새 비밀번호 |

**Response** `200 OK` : `{ "data": null }`

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 400 | `PASSWORD_MISMATCH` | 현재 비밀번호 불일치 |
| 400 | `SAME_AS_OLD_PASSWORD` | 새 비밀번호가 기존과 같음 |
| 400 | `INVALID_PASSWORD_RULE` | 비밀번호 규칙 위반 |

---

### [USR-06] 회원 탈퇴

`DELETE /api/users/me`

- **설명** : 비밀번호를 다시 확인한 뒤 계정을 비활성화(`is_active=false`)하고 이름, 휴대폰 번호를 마스킹합니다. 주문 기록은 남깁니다.
- **인증 / 권한** : 로그인 필요 / USER
- **관련 수용 기준** : 진행 중인 주문(배송 완료 전)이 있으면 거부, 탈퇴 후 개인정보 마스킹

**Request Body** : `{ "password": "sparta123!" }` **(추정: DELETE 에 Body 사용. 불편하면 `POST /api/users/me/withdraw` 로 변경)**

**Response** `200 OK` : `{ "data": null }`

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 400 | `PASSWORD_MISMATCH` | 비밀번호 불일치 |
| 409 | `ORDER_IN_PROGRESS` | 배송 완료 전 주문이 있음 (주문 모듈 구현 후 검사 추가) |

---

### 상품과 재고

### [PRD-01] 상품 등록

`POST /api/admin/products`

- **설명** : 상품을 등록합니다. 옵션 JSON 의 마지막 단계 조합마다 SKU 를 자동으로 만들고, 값을 SKU 재고로 저장합니다. 가격과 재고는 변경 이력 테이블에도 기록합니다.
- **인증 / 권한** : 로그인 필요 / ADMIN
- **관련 수용 기준** : 옵션 JSON 으로 SKU 가 자동 생성되고 SKU 별 재고가 저장됨

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `name` | String | O | 100자 이하 | 상품명 |
| `price` | Long | O | 0 이상 | 판매가 |
| `categoryId` | Long | O | | 카테고리 ID **(추정: 카테고리를 테이블로 관리)** |
| `description` | String | O | | 상품 설명 |
| `imageUrl` | String | O | URL 형식 | 상품 이미지 URL |
| `tags` | Array\<String\> | X | | 태그 |
| `options` | Object | O | 마지막 단계 값은 0 이상 정수 | 옵션 구조와 SKU 별 재고 |

> 기획안에는 "재고 수량" 이 필수 입력으로 있지만, 재고는 SKU 단위로 관리하므로 `options` 의 마지막 값으로 받습니다. 옵션이 없는 상품은 `{"기본": 100}` 처럼 한 단계로 보냅니다 **(추정)**.

```json
{
  "name": "무선 블루투스 마우스",
  "price": 29900,
  "categoryId": 3,
  "description": "저소음 클릭, 3개 기기 연결",
  "imageUrl": "https://cdn.example.com/mouse.png",
  "tags": ["마우스", "블루투스"],
  "options": {
    "색상": {
      "네이비": { "사이즈": { "M": 10, "L": 5 } },
      "블랙":   { "사이즈": { "M": 20 } }
    }
  }
}
```

**Response** `201 Created`

| 필드 | 타입 | 설명 |
|---|---|---|
| `productId` | Long | 상품 ID |
| `status` | String | `ON_SALE` |
| `skus` | Array | 생성된 SKU 목록 |
| `skus[].skuId` | Long | SKU ID |
| `skus[].skuCode` | String | SKU 코드 **(추정: `{productId}-{옵션값}` 형식)** |
| `skus[].optionValues` | Array\<String\> | 옵션 조합 |
| `skus[].stock` | Integer | 재고 |

```json
{
  "data": {
    "productId": 12,
    "status": "ON_SALE",
    "skus": [
      { "skuId": 101, "skuCode": "12-NAVY-M", "optionValues": ["네이비", "M"], "stock": 10 },
      { "skuId": 102, "skuCode": "12-NAVY-L", "optionValues": ["네이비", "L"], "stock": 5 },
      { "skuId": 103, "skuCode": "12-BLACK-M", "optionValues": ["블랙", "M"], "stock": 20 }
    ]
  }
}
```

**Error**

| HTTP 상태 | errorCode | 발생 상황 |
|:---:|---|---|
| 400 | `VALIDATION_ERROR` | 필수 값 누락, 가격 음수 |
| 400 | `INVALID_OPTION_STRUCTURE` | 옵션 JSON 의 마지막 값이 정수가 아니거나 비어 있음 |
| 403 | `FORBIDDEN` | 일반 회원이 호출 |

---

### [PRD-01] 상품 수정

`PUT /api/admin/products/{productId}`

- **설명** : 상품 정보를 수정합니다. 요청 형식은 상품 등록과 같습니다. 가격이 바뀌면 가격 이력을 남깁니다.
- **인증 / 권한** : 로그인 필요 / ADMIN
- **열린 질문** : 옵션 구조가 바뀌면 기존 SKU 를 어떻게 처리할지 (없어진 조합은 판매 종료로 두고 새 조합만 추가하는 방식을 제안) **(추정)**

**Response** `200 OK` : 상품 등록 응답과 같음

**Error** : `NOT_FOUND_PRODUCT`(404), `INVALID_OPTION_STRUCTURE`(400), `FORBIDDEN`(403)

---

### [PRD-01, PRD-05] 판매 상태 변경

`PATCH /api/admin/products/{productId}/status`

- **설명** : 판매 상태를 `ON_SALE`(판매 중), `SOLD_OUT`(일시 품절), `DISCONTINUED`(판매 종료) 중 하나로 바꿉니다. 모든 SKU 재고가 0 이 되면 시스템이 자동으로 `SOLD_OUT` 으로 바꾸고, 재고가 다시 생기면 `ON_SALE` 로 돌립니다 **(추정: 자동 복귀)**.
- **인증 / 권한** : 로그인 필요 / ADMIN

**Request Body** : `{ "status": "DISCONTINUED" }`

**Response** `200 OK` : `{ "data": { "productId": 12, "status": "DISCONTINUED" } }`

---

### [PRD-01] SKU 재고 조정 (추정)

`PATCH /api/admin/skus/{skuId}/stock`

- **설명** : 입고나 실사 결과로 SKU 재고를 바꿉니다. 기획안에는 별도 API 가 없지만 "재고 변경 이력" 을 남기려면 사유와 함께 받는 API 가 있는 편이 좋아 추가했습니다.
- **인증 / 권한** : 로그인 필요 / ADMIN

**Request Body**

| 필드 | 타입 | 필수 | 제약 조건 | 설명 |
|---|---|:---:|---|---|
| `quantity` | Integer | O | 0 이상 | 바꿀 재고 수량 (절대값) |
| `reason` | String | O | `INBOUND` / `ADJUSTMENT` | 변경 사유 코드 |

**Response** `200 OK` : `{ "data": { "skuId": 101, "stock": 30, "productStatus": "ON_SALE" } }`

**Error** : `NOT_FOUND_SKU`(404), `VALIDATION_ERROR`(400)

---

### [PRD-02] 상품 목록 조회

`GET /api/products`

- **설명** : 판매 중, 일시 품절 상품을 페이지 단위로 조회합니다. 판매 종료 상품은 제외합니다.
- **인증 / 권한** : 불필요
- **관련 수용 기준** : 페이지 크기 20, 판매 종료 상품은 목록에서 제외

**Query Parameter**

| 이름 | 위치 | 타입 | 필수 | 설명 |
|---|:---:|---|:---:|---|
| `categoryId` | query | Long | X | 카테고리 필터 |
| `sort` | query | String | X | `LATEST`(기본) / `PRICE_ASC` / `PRICE_DESC` / `SALES` |
| `page` | query | Integer | X | 0부터, 기본 0 |
| `size` | query | Integer | X | 기본 20 |

**Response** `200 OK` (페이지 응답)

| 필드 | 타입 | 설명 |
|---|---|---|
| `content[].productId` | Long | 상품 ID |
| `content[].name` | String | 상품명 |
| `content[].price` | Long | 판매가 |
| `content[].imageUrl` | String | 이미지 |
| `content[].status` | String | `ON_SALE` / `SOLD_OUT` |

```json
{
  "data": {
    "content": [
      { "productId": 12, "name": "무선 블루투스 마우스", "price": 29900, "imageUrl": "https://cdn.example.com/mouse.png", "status": "ON_SALE" }
    ],
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 1,
    "totalPages": 1,
    "isFirst": true,
    "isLast": true
  }
}
```

---

### [PRD-02] 상품 상세 조회

`GET /api/products/{productId}`

- **설명** : 상품 정보와 SKU 별 재고 상태를 조회합니다. 재고 수량은 노출하지 않고 `IN_STOCK`, `LOW_STOCK`(5개 이하), `OUT_OF_STOCK` 으로만 보여 줍니다.
- **인증 / 권한** : 불필요

**Response** `200 OK`

| 필드 | 타입 | 설명 |
|---|---|---|
| `productId` | Long | 상품 ID |
| `name`, `price`, `description`, `imageUrl` | | 상품 정보 |
| `category` | Object | `categoryId`, `name` |
| `tags` | Array\<String\> | 태그 |
| `status` | String | 판매 상태 |
| `options` | Object | 옵션 구조 (재고 값 대신 옵션 이름만) **(추정)** |
| `skus[].skuId` | Long | SKU ID |
| `skus[].optionValues` | Array\<String\> | 옵션 조합 |
| `skus[].stockStatus` | String | `IN_STOCK` / `LOW_STOCK` / `OUT_OF_STOCK` |

```json
{
  "data": {
    "productId": 12,
    "name": "무선 블루투스 마우스",
    "price": 29900,
    "description": "저소음 클릭, 3개 기기 연결",
    "imageUrl": "https://cdn.example.com/mouse.png",
    "category": { "categoryId": 3, "name": "데스크 용품" },
    "tags": ["마우스", "블루투스"],
    "status": "ON_SALE",
    "skus": [
      { "skuId": 101, "optionValues": ["네이비", "M"], "stockStatus": "IN_STOCK" },
      { "skuId": 102, "optionValues": ["네이비", "L"], "stockStatus": "LOW_STOCK" },
      { "skuId": 103, "optionValues": ["블랙", "M"], "stockStatus": "OUT_OF_STOCK" }
    ]
  }
}
```

**Error** : `NOT_FOUND_PRODUCT`(404, 없거나 판매 종료) **(추정: 판매 종료 상품 상세도 404)**

---

### 장바구니 (보류)

개발 플랜에서 PRD-04 를 보류로 두어 상세는 생략합니다. 진행하게 되면 이전 초안의 장바구니 설계(회원 DB, 비회원 `GUEST_CART` 쿠키, 로그인 시 병합)를 다시 넣습니다.

---

## 4. 기술적 결정

1. 로그인 잠금 응답을 423 으로 할지, 401 + `LOGIN_LOCKED` 로 할지
2. 회원가입, 상품 등록 성공 응답을 201 로 할지 200 으로 할지 (템플릿 예시는 200)
3. 회원 탈퇴를 `DELETE /api/users/me` + Body 로 할지, `POST /api/users/me/withdraw` 로 할지
4. 상품 수정에서 옵션 구조가 바뀌면 없어진 SKU 를 판매 종료로 둘지
5. 판매 종료 상품 상세를 404 로 할지, 상태만 보여 줄지
