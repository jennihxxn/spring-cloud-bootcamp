# Spring Cloud Bootcamp Assessment #1
Spring Cloud 기반 MSA 구성 및 동적 환경설정

## 구성 서비스

| 서비스 | 포트 | 역할 |
|---|---|---|
| eureka-server | 8761 | 서비스 디스커버리 |
| config-server | 8888 | 중앙 환경설정 (GitHub 연동) |
| api-gateway | 8000 | 라우팅 진입점 |
| user-service | 8081 | 회원가입/로그인/유저목록, /users/message, /users/company |
| order-service | 8082 | 주문 생성/목록 (Config Server 적용, Bonus) |
| catalog-service | 8083 | 상품 목록 |
| RabbitMQ | 5672 / 15672(관리콘솔) | Spring Cloud Bus 메시징 |

## 사전 준비 (본인 환경에서 딱 3가지만 하면 됨)

1. GitHub에 **Public Repository**를 하나 더 생성한다 (config 전용).
   예: `https://github.com/<github-id>/spring-cloud-config`
2. 이 프로젝트의 `config-repo/` 폴더 안의 파일들을 위에서 만든 저장소의 루트에 push한다.
   ```bash
   cd config-repo
   git init
   git add .
   git commit -m "init config repo"
   git branch -M main
   git remote add origin https://github.com/<github-id>/spring-cloud-config.git
   git push -u origin main
   ```
3. `config-server/src/main/resources/application.yml` 파일에서 `<github-id>` 부분을
   본인 GitHub 아이디로 교체한다.
   ```yaml
   spring:
     cloud:
       config:
         server:
           git:
             uri: https://github.com/<github-id>/spring-cloud-config
   ```

## 실행 순서

```bash
# 1. RabbitMQ 먼저 실행
docker-compose up -d

# 2. Eureka Server
cd eureka-server && ./mvnw spring-boot:run

# 3. Config Server (Eureka 뜬 다음)
cd config-server && ./mvnw spring-boot:run

# 4. 나머지 서비스 (순서 무관, Config/Eureka 뜬 다음)
cd user-service && ./mvnw spring-boot:run
cd order-service && ./mvnw spring-boot:run
cd catalog-service && ./mvnw spring-boot:run
cd api-gateway && ./mvnw spring-boot:run
```

확인:
- Eureka Dashboard: http://localhost:8761  → 6개 서비스(gateway, config-server, user/order/catalog-service) 등록 확인
- RabbitMQ 관리콘솔: http://localhost:15672 (guest/guest)
- Config Server 조회: http://localhost:8888/user-service/default → user-service.yml 내용 확인

## Step 2 확인 — Config 조회

```
GET http://localhost:8000/users/message
→ "Hello Spring Cloud"
```

## Step 3 확인 — Spring Cloud Bus 동적 갱신

1. `spring-cloud-config` 저장소의 `user-service.yml` 값을 수정
   ```yaml
   message:
     greeting: Hello Spring Cloud Bus
   ```
2. push
3. Bus Refresh 호출 (아무 서비스 아무 인스턴스에 호출하면 RabbitMQ를 통해 전체 전파됨)
   ```
   POST http://localhost:8081/actuator/busrefresh
   ```
4. 서비스 재시작 없이 재조회
   ```
   GET http://localhost:8000/users/message
   → "Hello Spring Cloud Bus"
   ```

## Step 4 — Gateway를 통한 Postman 테스트 목록

| 기능 | Method | URL |
|---|---|---|
| 회원가입 | POST | `http://localhost:8000/users/signup` body: `{"email":"test@test.com","password":"1234","name":"홍길동"}` |
| 로그인 | POST | `http://localhost:8000/users/login` body: `{"email":"test@test.com","password":"1234"}` |
| 사용자 목록 | GET | `http://localhost:8000/users` |
| 상품 목록 | GET | `http://localhost:8000/products` |
| 주문 생성 | POST | `http://localhost:8000/orders` body: `{"userEmail":"test@test.com","productName":"Wireless Mouse","quantity":2}` |
| 환경설정 조회 | GET | `http://localhost:8000/users/message` |

## Step 5 — company 설정 추가 확인

1. `spring-cloud-config` 저장소에 추가
   ```yaml
   company:
     name: NJONE Company
     ceo: Hong Gil Dong
   ```
   (이미 `config-repo/user-service.yml`에 포함되어 있음)
2. push 후 Bus Refresh
3. 조회
   ```
   GET http://localhost:8000/users/company
   →
   {
     "name": "NJONE Company",
     "ceo": "Hong Gil Dong"
   }
   ```

## Bonus 구현 내역

1. **application-dev.yml 적용**
   - `config-repo/application-dev.yml`, `config-repo/user-service-dev.yml` 존재
   - `user-service`를 dev 프로필로 기동하면 (`--spring.profiles.active=dev`) 8091 포트로 뜨고, greeting이 dev 전용 값으로 오버라이드됨
2. **Gateway Filter 추가**
   - `api-gateway`의 `LoggingFilter` (GlobalFilter) — 모든 요청 경로를 로깅하고 응답 헤더에 `X-Gateway-Trace` 추가
3. **Order Service에도 Config Server 적용**
   - `order-service`가 `spring-cloud-starter-config` + `spring-cloud-starter-bus-amqp` 의존성을 가지고 `config-repo/order-service.yml`을 조회함
4. **Config 우선순위 설명**

   Spring Cloud Config는 아래 순서로 설정을 병합하며, **아래쪽(더 구체적인 것)이 우선순위가 높음**:

   1. `application.yml` (모든 서비스, 모든 프로필 공통 — 가장 낮은 우선순위)
   2. `application-{profile}.yml` (모든 서비스, 특정 프로필 공통)
   3. `{application-name}.yml` (해당 서비스, 모든 프로필)
   4. `{application-name}-{profile}.yml` (해당 서비스, 특정 프로필 — 가장 높은 우선순위)

   또한 로컬의 `application.yml`(각 서비스 내부)보다 Config Server에서 내려온 원격 설정이 우선 적용되며,
   `spring.config.import`로 명시적으로 가져온 설정이 로컬 기본값(`@Value`의 default 값 등)보다 우선한다.
   즉 실제 조회 시 최종 우선순위는:

   ```
   user-service-dev.yml > user-service.yml > application-dev.yml > application.yml > 서비스 내부 application.yml
   ```

## 스크린샷 (제출 시 아래 캡처 첨부)

- [ ] Eureka Dashboard (전체 서비스 등록 화면)
- [ ] RabbitMQ Management (Exchange/Queue 화면)
- [ ] Config Server 조회 결과 (`/user-service/default`)
- [ ] Postman 실행 결과 (회원가입/로그인/유저목록/상품목록/주문생성/환경설정조회)
- [ ] Bus Refresh 전/후 `/users/message` 응답 비교
