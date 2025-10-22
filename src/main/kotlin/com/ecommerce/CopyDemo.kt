package com.ecommerce

/**
 * copy()의 장점을 직접 확인할 수 있는 데모
 *
 * 실행 방법: ./gradlew run 또는 IDE에서 main 함수 실행
 */

// ❌ 나쁜 예시: var 사용
data class BadInventory(var reserved: Int) {
    fun reserve(amount: Int) {
        reserved += amount  // 원본 수정!
    }
}

// ✅ 좋은 예시: val + copy() 사용
data class GoodInventory(val reserved: Int) {
    fun reserve(amount: Int): GoodInventory {
        return copy(reserved = reserved + amount)  // 새 객체 반환
    }
}

fun main() {
    println("=".repeat(60))
    println("copy() 사용의 장점 데모")
    println("=".repeat(60))

    // ============================================
    // 데모 1: 원본 보존
    // ============================================
    println("\n[데모 1] 원본 보존")
    println("-".repeat(60))

    // 나쁜 예시
    println("\n❌ var 사용 (원본이 변경됨):")
    val badInventory = BadInventory(reserved = 0)
    println("초기 상태: reserved = ${badInventory.reserved}")

    badInventory.reserve(10)
    println("주문 1 후: reserved = ${badInventory.reserved}")

    badInventory.reserve(20)
    println("주문 2 후: reserved = ${badInventory.reserved}")

    println("👉 문제: 초기 상태(0)를 잃어버림! 현재 객체에는 30만 남음")

    // 좋은 예시
    println("\n✅ val + copy() 사용 (원본 유지):")
    val goodInventory = GoodInventory(reserved = 0)
    println("초기 상태: reserved = ${goodInventory.reserved}")

    val afterOrder1 = goodInventory.reserve(10)
    println("주문 1 후: reserved = ${afterOrder1.reserved}")

    val afterOrder2 = afterOrder1.reserve(20)
    println("주문 2 후: reserved = ${afterOrder2.reserved}")

    println("👉 해결: 모든 시점의 상태를 보존!")
    println("   - goodInventory.reserved = ${goodInventory.reserved}")
    println("   - afterOrder1.reserved = ${afterOrder1.reserved}")
    println("   - afterOrder2.reserved = ${afterOrder2.reserved}")

    // ============================================
    // 데모 2: 이력 추적 & 롤백
    // ============================================
    println("\n[데모 2] 이력 추적 & 롤백")
    println("-".repeat(60))

    val initial = GoodInventory(reserved = 0)
    val step1 = initial.reserve(10)      // 주문 A
    val step2 = step1.reserve(20)        // 주문 B
    val step3 = step2.reserve(30)        // 주문 C

    println("전체 이력:")
    println("  초기: reserved = ${initial.reserved}")
    println("  주문 A 후: reserved = ${step1.reserved}")
    println("  주문 B 후: reserved = ${step2.reserved}")
    println("  주문 C 후: reserved = ${step3.reserved}")

    println("\n주문 B만 취소하고 싶다면?")
    println("  → step1 상태로 돌아가서 주문 C만 다시 적용!")
    val afterCancelB = step1.reserve(30)  // 주문 A + 주문 C
    println("  결과: reserved = ${afterCancelB.reserved} (10 + 30)")

    // ============================================
    // 데모 3: 함수 안전성
    // ============================================
    println("\n[데모 3] 함수 안전성")
    println("-".repeat(60))

    fun processOrder(inventory: GoodInventory, amount: Int): Pair<Boolean, GoodInventory> {
        return if (inventory.reserved + amount <= 100) {
            Pair(true, inventory.reserve(amount))
        } else {
            Pair(false, inventory)  // 실패 시 원본 그대로 반환
        }
    }

    val inv = GoodInventory(reserved = 80)
    println("현재 재고 예약: ${inv.reserved}")

    // 30개 주문 시도 (성공해야 함)
    val (success1, result1) = processOrder(inv, 15)
    println("15개 주문 시도: ${if (success1) "성공" else "실패"} → reserved = ${result1.reserved}")

    // 30개 주문 시도 (실패해야 함 - 재고 초과)
    val (success2, result2) = processOrder(result1, 30)
    println("30개 주문 시도: ${if (success2) "성공" else "실패"} → reserved = ${result2.reserved}")

    println("\n원본은 안전:")
    println("  inv.reserved = ${inv.reserved} (여전히 80)")

    // ============================================
    // 데모 4: 실전 시나리오
    // ============================================
    println("\n[데모 4] 실전 시나리오: 주문 → 결제 실패 → 롤백")
    println("-".repeat(60))

    data class OrderState(val reserved: Int, val paid: Boolean = false) {
        fun reserve(amount: Int) = copy(reserved = reserved + amount)
        fun pay() = copy(paid = true)
        fun cancel() = copy(reserved = 0, paid = false)
    }

    val orderState0 = OrderState(reserved = 0)
    println("1. 초기 상태: $orderState0")

    val orderState1 = orderState0.reserve(50)
    println("2. 재고 예약: $orderState1")

    val orderState2 = orderState1.pay()
    println("3. 결제 시도: $orderState2")

    // 결제 실패 시나리오
    val paymentFailed = true
    if (paymentFailed) {
        println("4. ❌ 결제 실패! 롤백...")
        val rolledBack = orderState0  // 초기 상태로 복구
        println("5. 복구된 상태: $rolledBack")
        println("   👉 copy() 덕분에 초기 상태(orderState0)를 그대로 사용 가능!")
    }

    println("\n" + "=".repeat(60))
    println("결론: copy()는 안전하고 예측 가능한 코드를 만듭니다!")
    println("=".repeat(60))
}
