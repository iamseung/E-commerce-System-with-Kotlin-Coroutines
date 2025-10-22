# copy()를 왜 사용하는가? 실전 예시

## 🔴 문제 1: 원본이 변경되면 이력 추적이 불가능

### var를 사용한 경우 (나쁜 예시)
```kotlin
data class MutableInventory(
    var reservedQuantity: Int  // var로 선언
) {
    fun reserve(amount: Int) {
        reservedQuantity += amount  // 원본을 직접 수정!
    }
}

val inventory = MutableInventory(reservedQuantity = 0)

// 고객 A 주문
inventory.reserve(10)
println(inventory.reservedQuantity)  // 10

// 고객 B 주문
inventory.reserve(5)
println(inventory.reservedQuantity)  // 15

// 문제 발생!
// Q: 고객 A의 주문만 취소하고 싶다. 어떻게?
// A: 모름! 원본이 이미 15로 바뀌어서 10이었는지 알 수 없음
```

### val + copy()를 사용한 경우 (좋은 예시)
```kotlin
data class Inventory(
    val reservedQuantity: Int  // val로 선언
) {
    fun reserve(amount: Int): Inventory {
        return copy(reservedQuantity = reservedQuantity + amount)  // 새 객체 반환
    }
}

val original = Inventory(reservedQuantity = 0)

// 고객 A 주문 - 새 객체 생성
val afterA = original.reserve(10)
println(afterA.reservedQuantity)  // 10

// 고객 B 주문 - 또 다른 새 객체 생성
val afterB = afterA.reserve(5)
println(afterB.reservedQuantity)  // 15

// 해결!
// Q: 고객 A의 주문만 취소하고 싶다. 어떻게?
// A: afterA 이전 상태인 original을 사용하면 됨!
println(original.reservedQuantity)  // 0 - 원본은 그대로!
```

---

## 🔴 문제 2: 함수에 넘겼을 때 예상치 못한 변경

### var를 사용한 경우 (위험!)
```kotlin
data class MutableInventory(var reserved: Int)

fun checkAndReserve(inventory: MutableInventory, amount: Int): Boolean {
    if (inventory.reserved + amount <= 100) {
        inventory.reserved += amount  // 원본 변경!
        return true
    }
    return false
}

val inventory = MutableInventory(reserved = 50)

// 주문 가능한지 확인만 하고 싶었는데...
if (checkAndReserve(inventory, 60)) {
    println("주문 가능!")
} else {
    println("주문 불가")  // 이 메시지가 출력됨
}

// 충격!
println(inventory.reserved)  // 110?!
// 재고가 100인데 예약이 110이 되어버림!
// 확인만 했는데 실제로 예약이 되어버림!
```

### val + copy()를 사용한 경우 (안전!)
```kotlin
data class Inventory(val reserved: Int)

fun checkAndReserve(inventory: Inventory, amount: Int): Inventory? {
    if (inventory.reserved + amount <= 100) {
        return inventory.copy(reserved = inventory.reserved + amount)  // 새 객체 반환
    }
    return null
}

val inventory = Inventory(reserved = 50)

// 주문 가능한지 확인
val result = checkAndReserve(inventory, 60)
if (result != null) {
    println("주문 가능!")
} else {
    println("주문 불가")
}

// 안전!
println(inventory.reserved)  // 50 - 원본은 그대로!
// result가 null이므로 실제 예약은 안 됨
```

---

## 🔴 문제 3: 멀티스레드 환경에서 데이터 꼬임

### var를 사용한 경우 (데이터 깨짐)
```kotlin
data class MutableInventory(var reserved: Int)

val inventory = MutableInventory(reserved = 0)

// 스레드 1: 10개 예약
Thread {
    val current = inventory.reserved  // 0을 읽음
    Thread.sleep(10)
    inventory.reserved = current + 10  // 0 + 10 = 10 쓰기
}.start()

// 스레드 2: 5개 예약 (거의 동시에 실행)
Thread {
    val current = inventory.reserved  // 0을 읽음 (스레드1이 아직 안 썼음)
    Thread.sleep(10)
    inventory.reserved = current + 5   // 0 + 5 = 5 쓰기
}.start()

Thread.sleep(100)
println(inventory.reserved)  // 5 또는 10 (랜덤!)
// 기대값: 15 (10 + 5)
// 실제값: 5 또는 10 (한쪽이 덮어써짐!)
```

### val + copy()를 사용한 경우 (안전)
```kotlin
data class Inventory(val reserved: Int)

val inventory = Inventory(reserved = 0)

// 각 스레드가 독립적인 새 객체 생성
val result1 = inventory.reserve(10)  // Inventory(reserved=10)
val result2 = inventory.reserve(5)   // Inventory(reserved=5)

println(inventory.reserved)  // 0 - 원본은 절대 안 바뀜!
println(result1.reserved)    // 10
println(result2.reserved)    // 5

// DB에 저장할 때만 트랜잭션으로 동시성 제어
// 애플리케이션 레벨에서는 각자 독립적으로 처리 가능
```

---

## 🔴 문제 4: 테스트 작성 시 테스트 간 간섭

### var를 사용한 경우 (테스트 불안정)
```kotlin
class InventoryTest {
    val inventory = MutableInventory(reserved = 0)  // 공유 객체

    @Test
    fun `test1_예약_10개`() {
        inventory.reserve(10)
        assertEquals(10, inventory.reserved)  // 성공
    }

    @Test
    fun `test2_예약_5개`() {
        inventory.reserve(5)
        assertEquals(5, inventory.reserved)   // 실패! 실제로는 15
        // test1이 먼저 실행되면 원본이 이미 10으로 변경되어 있음
    }
}
```

### val + copy()를 사용한 경우 (테스트 독립적)
```kotlin
class InventoryTest {
    val inventory = Inventory(reserved = 0)  // 불변 객체

    @Test
    fun `test1_예약_10개`() {
        val result = inventory.reserve(10)
        assertEquals(10, result.reserved)  // 성공
    }

    @Test
    fun `test2_예약_5개`() {
        val result = inventory.reserve(5)
        assertEquals(5, result.reserved)   // 성공!
        // 원본은 절대 안 바뀌므로 독립적
    }
}
```

---

## ✅ 결론: copy()의 진짜 장점

### 1. **시간 여행 가능** ⏰
```kotlin
val t0 = Inventory(reserved = 0)
val t1 = t0.reserve(10)  // 시점 1
val t2 = t1.reserve(20)  // 시점 2
val t3 = t2.reserve(30)  // 시점 3

// 언제든 과거로 돌아갈 수 있음!
println(t0.reserved)  // 0
println(t1.reserved)  // 10
println(t2.reserved)  // 30
println(t3.reserved)  // 60
```

### 2. **함수가 예측 가능함** 🎯
```kotlin
val inventory = Inventory(reserved = 10)
val result = inventory.reserve(5)

// 확신할 수 있는 것들:
// 1. inventory는 절대 안 바뀜 (여전히 10)
// 2. result는 새 객체 (15)
// 3. 다른 곳에 영향 없음
```

### 3. **디버깅이 쉬움** 🐛
```kotlin
// var 방식: 값이 언제 어디서 바뀌었는지 추적 어려움
var inventory = MutableInventory(reserved = 0)
doSomething(inventory)  // 이 안에서 바뀔 수도?
doAnother(inventory)    // 여기서 바뀔 수도?

// copy 방식: 명확하게 추적 가능
val v0 = Inventory(reserved = 0)
val v1 = doSomething(v0)  // v0 → v1로 변화
val v2 = doAnother(v1)    // v1 → v2로 변화
```

### 4. **실전 예시: 주문 처리**
```kotlin
// 주문 흐름
val initial = Inventory(reserved = 0)
val afterReserve = initial.reserve(10)     // 예약
val afterPayment = afterReserve.paid()     // 결제
val afterShip = afterPayment.shipped()     // 배송

// 결제 실패하면?
// → initial이나 afterReserve 상태로 쉽게 복구 가능!

// var 방식이었다면?
// → 이미 다 바뀌어서 복구 불가능
```

---

## 🎓 정리

| 비교 | var (가변) | val + copy() (불변) |
|------|------------|---------------------|
| 원본 보존 | ❌ 원본 변경됨 | ✅ 원본 유지 |
| 이력 추적 | ❌ 불가능 | ✅ 가능 |
| Thread-safe | ❌ 위험 | ✅ 안전 |
| 테스트 | ❌ 간섭 발생 | ✅ 독립적 |
| 디버깅 | ❌ 어려움 | ✅ 쉬움 |
| 복구 | ❌ 어려움 | ✅ 쉬움 |

**핵심: copy()는 "원본을 절대 건드리지 않고 새로운 버전을 만드는" 안전한 방법!**
