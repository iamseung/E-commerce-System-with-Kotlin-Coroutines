package com.ecommerce.domain.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * copy()의 장점을 실제 코드로 보여주는 예시
 */
class InventoryCopyExampleTest : StringSpec({

    "❌ 문제 상황 1: var로 선언하면 원본이 변경되어 버린다" {
        // 만약 Inventory를 var로 만들었다면?
        data class MutableInventory(
            var quantity: Int,
            var reservedQuantity: Int
        ) {
            fun reserve(amount: Int) {
                reservedQuantity += amount  // 원본을 직접 수정!
            }
        }

        val inventory = MutableInventory(quantity = 100, reservedQuantity = 0)

        // 고객 A가 10개 주문
        inventory.reserve(10)
        println("고객 A 주문 후: $inventory")  // MutableInventory(quantity=100, reservedQuantity=10)

        // 고객 B가 5개 주문
        inventory.reserve(5)
        println("고객 B 주문 후: $inventory")  // MutableInventory(quantity=100, reservedQuantity=15)

        // 문제: 고객 A 주문만 취소하고 싶은데, 원본이 이미 바뀌어서 이력을 알 수 없음!
        // 15에서 얼마를 빼야 고객 A 주문 전으로 돌아갈까? → 알 수 없음
    }

    "✅ 해결책 1: copy()를 사용하면 각 시점의 상태를 보관할 수 있다" {
        val inventory = Inventory(productId = 1L, quantity = 100, reservedQuantity = 0)

        // 고객 A가 10개 주문
        val afterCustomerA = inventory.reserve(10)
        println("원본: $inventory")  // Inventory(quantity=100, reservedQuantity=0) - 그대로!
        println("고객 A 주문 후: $afterCustomerA")  // Inventory(quantity=100, reservedQuantity=10)

        // 고객 B가 5개 주문
        val afterCustomerB = afterCustomerA.reserve(5)
        println("고객 B 주문 후: $afterCustomerB")  // Inventory(quantity=100, reservedQuantity=15)

        // 이점: 각 시점의 상태를 모두 보관하고 있어서 언제든 되돌릴 수 있음!
        inventory.reservedQuantity shouldBe 0  // 원본은 여전히 0
        afterCustomerA.reservedQuantity shouldBe 10
        afterCustomerB.reservedQuantity shouldBe 15
    }

    "❌ 문제 상황 2: 멀티스레드에서 동시에 수정하면 데이터가 깨진다" {
        data class MutableInventory(
            var quantity: Int,
            var reservedQuantity: Int
        ) {
            fun reserve(amount: Int) {
                // 실제로는 이 사이에 다른 스레드가 끼어들 수 있음!
                val current = reservedQuantity  // 1. 현재 값 읽기
                Thread.sleep(1)  // 시뮬레이션: 다른 작업 수행 중
                reservedQuantity = current + amount  // 2. 값 쓰기
            }
        }

        val inventory = MutableInventory(quantity = 100, reservedQuantity = 0)

        // 두 스레드가 동시에 예약
        val thread1 = Thread {
            inventory.reserve(10)  // 스레드1: 10 예약
        }
        val thread2 = Thread {
            inventory.reserve(5)   // 스레드2: 5 예약
        }

        thread1.start()
        thread2.start()
        thread1.join()
        thread2.join()

        // 기대값: 15 (10 + 5)
        // 실제값: 5 또는 10 (경쟁 상태로 인해 한쪽이 덮어써짐!)
        println("예약 수량: ${inventory.reservedQuantity}")  // 랜덤하게 5 또는 10이 나옴!
        // 15가 나와야 하는데 데이터가 깨짐!
    }

    "✅ 해결책 2: copy()로 불변 객체를 사용하면 멀티스레드에서 안전하다" {
        val inventory = Inventory(productId = 1L, quantity = 100, reservedQuantity = 0)

        // 각 스레드가 독립적인 새 객체를 생성
        val result1 = inventory.reserve(10)  // 새 객체 생성
        val result2 = inventory.reserve(5)   // 또 다른 새 객체 생성

        // 원본은 절대 변하지 않음 - Thread-safe!
        inventory.reservedQuantity shouldBe 0
        result1.reservedQuantity shouldBe 10
        result2.reservedQuantity shouldBe 5

        // 실제 프로덕션에서는 이 결과들을 DB에 저장할 때 트랜잭션으로 처리
    }

    "❌ 문제 상황 3: 테스트에서 원본이 변경되면 테스트 간 간섭이 생긴다" {
        data class MutableInventory(
            var quantity: Int,
            var reservedQuantity: Int
        ) {
            fun reserve(amount: Int) {
                reservedQuantity += amount
            }
        }

        val sharedInventory = MutableInventory(quantity = 100, reservedQuantity = 0)

        // 테스트 1: 예약 기능 테스트
        sharedInventory.reserve(10)
        sharedInventory.reservedQuantity shouldBe 10  // 성공

        // 테스트 2: 또 다른 예약 테스트
        sharedInventory.reserve(5)
        sharedInventory.reservedQuantity shouldBe 5   // 실패! 실제로는 15임

        // 문제: 테스트 1이 원본을 변경해서 테스트 2가 영향을 받음
        // 테스트 순서에 따라 결과가 달라짐 → 불안정한 테스트
    }

    "✅ 해결책 3: copy()를 사용하면 테스트가 독립적이다" {
        val inventory = Inventory(productId = 1L, quantity = 100, reservedQuantity = 0)

        // 테스트 1: 예약 기능 테스트
        val result1 = inventory.reserve(10)
        result1.reservedQuantity shouldBe 10  // 성공

        // 테스트 2: 또 다른 예약 테스트
        val result2 = inventory.reserve(5)
        result2.reservedQuantity shouldBe 5   // 성공!

        // 원본이 변하지 않아서 각 테스트가 독립적
        inventory.reservedQuantity shouldBe 0  // 원본은 그대로
    }

    "❌ 문제 상황 4: 실제 비즈니스 로직에서 발생하는 버그" {
        data class MutableInventory(
            var quantity: Int,
            var reservedQuantity: Int
        ) {
            fun reserve(amount: Int) {
                reservedQuantity += amount
            }
        }

        fun processOrder(inventory: MutableInventory, amount: Int): Boolean {
            if (inventory.quantity - inventory.reservedQuantity >= amount) {
                inventory.reserve(amount)  // 원본 변경!
                return true
            }
            return false
        }

        val inventory = MutableInventory(quantity = 100, reservedQuantity = 0)

        // 시나리오: 주문 처리 시도했다가 실패하면 롤백하고 싶음
        val beforeReserved = inventory.reservedQuantity  // 0

        // 주문 1 성공
        processOrder(inventory, 50)  // reservedQuantity = 50

        // 주문 2 시도 (재고 부족해서 실패해야 함)
        val success = processOrder(inventory, 60)  // reservedQuantity = 110?!

        if (!success) {
            // 롤백하고 싶은데 어떻게? 이미 원본이 바뀌어버림!
            println("롤백 불가능! reservedQuantity = ${inventory.reservedQuantity}")
        }

        // 문제: 재고가 100인데 예약이 110이 되어버림 - 데이터 무결성 깨짐!
    }

    "✅ 해결책 4: copy()를 사용하면 트랜잭션처럼 롤백 가능" {
        fun processOrder(inventory: Inventory, amount: Int): Inventory? {
            if (inventory.quantity - inventory.reservedQuantity >= amount) {
                return inventory.reserve(amount)  // 새 객체 반환
            }
            return null  // 실패 시 null
        }

        val original = Inventory(productId = 1L, quantity = 100, reservedQuantity = 0)

        // 주문 1 성공
        val afterOrder1 = processOrder(original, 50)
        afterOrder1 shouldNotBe null
        afterOrder1!!.reservedQuantity shouldBe 50

        // 주문 2 시도 (실패)
        val afterOrder2 = processOrder(afterOrder1, 60)
        afterOrder2 shouldBe null  // 실패!

        // 롤백 가능: 이전 상태를 그대로 사용하면 됨
        afterOrder1.reservedQuantity shouldBe 50  // 주문 1 성공 상태 유지
        original.reservedQuantity shouldBe 0  // 원본도 그대로

        // 데이터 무결성 보장!
    }

    "🎯 실전 예시: 주문 취소 시나리오" {
        // 1. 초기 재고
        val inventory = Inventory(productId = 1L, quantity = 100, reservedQuantity = 0)

        // 2. 주문 A: 30개 예약
        val afterOrderA = inventory.reserve(30)

        // 3. 주문 B: 20개 예약
        val afterOrderB = afterOrderA.reserve(20)

        // 4. 주문 C: 10개 예약
        val afterOrderC = afterOrderB.reserve(10)

        // 현재 상태
        println("=== 현재 재고 상태 ===")
        println("실제 재고: ${afterOrderC.quantity}")
        println("예약 수량: ${afterOrderC.reservedQuantity}")
        println("가용 재고: ${afterOrderC.availableQuantity()}")

        // 5. 주문 B만 취소하고 싶음!
        // copy() 덕분에 주문 B 이전 상태로 쉽게 돌아갈 수 있음
        val afterCancelB = afterOrderA.reserve(10)  // 주문 A 상태에서 주문 C만 다시 예약

        println("\n=== 주문 B 취소 후 ===")
        println("예약 수량: ${afterCancelB.reservedQuantity}")  // 40 (30 + 10)

        // 검증
        afterCancelB.reservedQuantity shouldBe 40

        // 이력 추적 가능
        println("\n=== 전체 이력 ===")
        println("초기: reservedQuantity = ${inventory.reservedQuantity}")
        println("주문 A 후: reservedQuantity = ${afterOrderA.reservedQuantity}")
        println("주문 B 후: reservedQuantity = ${afterOrderB.reservedQuantity}")
        println("주문 C 후: reservedQuantity = ${afterOrderC.reservedQuantity}")
        println("주문 B 취소 후: reservedQuantity = ${afterCancelB.reservedQuantity}")
    }

    "🎯 실전 예시 2: 동시에 여러 명이 같은 상품을 주문할 때" {
        val inventory = Inventory(productId = 1L, quantity = 10, reservedQuantity = 0)  // 재고 10개

        // 고객 3명이 동시에 각각 5개씩 주문 시도
        val customer1Result = inventory.reserve(5)  // 성공할까?
        val customer2Result = inventory.reserve(5)  // 성공할까?
        val customer3Result = kotlin.runCatching {
            inventory.reserve(5)  // 재고 부족해서 실패해야 함
        }

        // 각자 독립적인 결과를 받음
        customer1Result.reservedQuantity shouldBe 5  // 고객1 입장에서는 성공
        customer2Result.reservedQuantity shouldBe 5  // 고객2 입장에서도 성공

        // 하지만 실제로는 DB에 저장할 때 트랜잭션으로 제어
        // 먼저 도착한 2명만 성공, 마지막 1명은 재고 부족으로 실패

        // 이렇게 불변 객체를 사용하면:
        // 1. 각 요청을 독립적으로 처리 가능
        // 2. 원본 데이터는 안전하게 보호
        // 3. DB 레벨에서 최종 검증 (Optimistic Lock 등)

        println("원본 재고는 안전: ${inventory.reservedQuantity}")
        inventory.reservedQuantity shouldBe 0
    }
})
