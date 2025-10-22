# E-commerce System with Kotlin Coroutines

헥사고날 아키텍처를 적용한 Kotlin Coroutine 기반 이커머스 시스템입니다.

## 기술 스택

- **언어**: Kotlin 1.9.20
- **프레임워크**: Spring Boot 3.1.5
- **Java Version**: 17
- **데이터베이스**: H2 (In-memory)
- **ORM**: Spring Data JPA
- **비동기 처리**: Kotlin Coroutines

## 아키텍처

### 헥사고날 아키텍처 (Ports and Adapters)

```
src/main/kotlin/com/ecommerce/
├── domain/                    # 도메인 계층 (비즈니스 로직)
│   ├── model/                # 도메인 모델
│   │   ├── User.kt
│   │   ├── Product.kt
│   │   ├── Order.kt
│   │   ├── OrderItem.kt
│   │   ├── Payment.kt
│   │   └── Inventory.kt
│   └── port/                 # 포트 인터페이스
│       ├── input/           # 입력 포트 (Use Cases)
│       │   ├── OrderUseCase.kt
│       │   └── PaymentUseCase.kt
│       └── output/          # 출력 포트 (Repositories)
│           ├── UserRepository.kt
│           ├── ProductRepository.kt
│           ├── OrderRepository.kt
│           ├── PaymentRepository.kt
│           └── InventoryRepository.kt
│
├── application/              # 애플리케이션 계층
│   └── usecase/             # Use Case 구현
│       ├── OrderService.kt
│       └── PaymentService.kt
│
└── adapter/                  # 어댑터 계층
    ├── persistence/         # 영속성 어댑터 (JPA)
    │   ├── *Entity.kt
    │   ├── *JpaRepository.kt
    │   └── *RepositoryAdapter.kt
    └── web/                 # 웹 어댑터 (REST API)
        ├── OrderController.kt
        ├── PaymentController.kt
        ├── ProductController.kt
        └── InventoryController.kt
```

## 주요 엔티티

1. **User** - 사용자
2. **Product** - 상품
3. **Order** - 주문
4. **OrderItem** - 주문 아이템
5. **Payment** - 결제
6. **Inventory** - 재고

## Kotlin Coroutine 활용

### 1. Repository Layer
```kotlin
interface UserRepository {
    suspend fun save(user: User): User
    suspend fun findById(id: Long): User?
}
```

### 2. Service Layer (Use Case)
```kotlin
@Service
class OrderService : OrderUseCase {
    override suspend fun createOrder(command: CreateOrderCommand): OrderResponse = coroutineScope {
        // 병렬 처리
        val productDetailsJobs = command.items.map { item ->
            async {
                productRepository.findById(item.productId)
            }
        }
        val products = productDetailsJobs.map { it.await() }
        // ...
    }
}
```

### 3. Controller Layer
```kotlin
@RestController
class OrderController(private val orderUseCase: OrderUseCase) {
    @PostMapping
    suspend fun createOrder(@RequestBody request: CreateOrderRequest): OrderResponse {
        return orderUseCase.createOrder(command)
    }
}
```

## 실행 방법

### 1. 빌드
```bash
./gradlew build
```

### 2. 실행
```bash
./gradlew bootRun
```

### 3. H2 Console 접속
- URL: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:ecommerce
- Username: sa
- Password: (empty)

## API 엔드포인트

### 상품 (Products)
- `POST /api/products` - 상품 생성
- `GET /api/products/{id}` - 상품 조회
- `GET /api/products` - 전체 상품 조회
- `GET /api/products/category/{category}` - 카테고리별 상품 조회

### 재고 (Inventory)
- `POST /api/inventory` - 재고 생성
- `GET /api/inventory/{id}` - 재고 조회
- `GET /api/inventory/product/{productId}` - 상품별 재고 조회
- `PUT /api/inventory/{id}` - 재고 업데이트

### 주문 (Orders)
- `POST /api/orders` - 주문 생성
- `GET /api/orders/{orderId}` - 주문 조회
- `GET /api/orders/user/{userId}` - 사용자별 주문 조회
- `POST /api/orders/{orderId}/cancel` - 주문 취소

### 결제 (Payments)
- `POST /api/payments` - 결제 처리
- `GET /api/payments/{paymentId}` - 결제 조회
- `POST /api/payments/{paymentId}/refund` - 결제 환불

## 예제 요청

### 주문 생성
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [
      {"productId": 1, "quantity": 2},
      {"productId": 2, "quantity": 1}
    ]
  }'
```

### 결제 처리
```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "userId": 1,
    "amount": 1570000,
    "paymentMethod": "CREDIT_CARD"
  }'
```

## 특징

1. **헥사고날 아키텍처**: 도메인 로직과 인프라스트럭처 분리
2. **Kotlin Coroutines**: 비동기/논블로킹 처리로 성능 향상
3. **병렬 처리**: `async/await`를 활용한 동시 작업 처리
4. **재고 관리**: 주문 시 재고 예약, 결제 완료 시 재고 차감
5. **트랜잭션 관리**: Spring의 `@Transactional`과 코루틴 통합

## 학습 포인트

- Kotlin Coroutine의 `suspend` 함수 활용
- `coroutineScope`와 `async/await`를 통한 병렬 처리
- `withContext(Dispatchers.IO)`를 통한 블로킹 작업 처리
- Spring WebFlux 없이 MVC에서 코루틴 사용하기
- 헥사고날 아키텍처 패턴 적용
