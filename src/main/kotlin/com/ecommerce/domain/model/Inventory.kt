package com.ecommerce.domain.model

import java.time.LocalDateTime

/**
 * 재고 도메인 모델
 *
 * data class로 선언하여 불변성(Immutability)을 보장합니다.
 * 모든 프로퍼티를 val로 선언하여 생성 후 변경할 수 없게 만듭니다.
 */
data class Inventory(
    val id: Long? = null,
    val productId: Long,
    val quantity: Int,
    val reservedQuantity: Int = 0,
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    /**
     * 예약 가능한 재고 수량 계산
     */
    fun availableQuantity(): Int = quantity - reservedQuantity

    /**
     * 주어진 수량을 예약할 수 있는지 확인
     */
    fun canReserve(amount: Int): Boolean = availableQuantity() >= amount

    /**
     * 재고 예약 (주문 시)
     *
     * copy() 메서드 사용 이유:
     * 1. 불변성(Immutability) 보장
     *    - 기존 객체를 수정하지 않고 새로운 객체를 생성하여 반환
     *    - 원본 데이터의 의도치 않은 변경 방지
     *    - 멀티스레드 환경에서 안전함 (Thread-safe)
     *
     * 2. copy() 동작 원리
     *    - data class가 자동으로 생성해주는 메서드
     *    - 모든 프로퍼티를 복사하되, 지정한 프로퍼티만 새로운 값으로 교체
     *    - 예: copy(reservedQuantity = 5)
     *      → id, productId, quantity, updatedAt는 그대로 유지
     *      → reservedQuantity만 5로 변경된 새 객체 생성
     *
     * 3. 도메인 주도 설계(DDD)의 Value Object 패턴
     *    - 상태 변경 시 새 객체를 반환하여 이력 추적 용이
     *    - 예: val updated = inventory.reserve(5) // 새 객체 생성
     *    - 원본과 변경된 버전을 모두 참조 가능
     *
     * 4. 함수형 프로그래밍 원칙
     *    - 부수 효과(Side Effect) 제거
     *    - 예측 가능한 코드 작성
     *    - 테스트 용이성 향상
     *
     * @param amount 예약할 수량
     * @return 예약된 수량이 반영된 새로운 Inventory 객체
     */
    fun reserve(amount: Int): Inventory {
        require(canReserve(amount)) { "Not enough inventory available" }
        // copy()로 새 객체 생성: reservedQuantity만 증가, 나머지는 동일
        return copy(reservedQuantity = reservedQuantity + amount)
    }

    /**
     * 재고 예약 해제 (주문 취소 시)
     *
     * copy() 사용 예시:
     * - 원본: Inventory(id=1, quantity=100, reservedQuantity=10)
     * - 실행: release(5)
     * - 결과: Inventory(id=1, quantity=100, reservedQuantity=5) // 새 객체
     * - 원본은 그대로 유지됨!
     *
     * @param amount 해제할 수량
     * @return 예약 해제가 반영된 새로운 Inventory 객체
     */
    fun release(amount: Int): Inventory {
        // copy()로 새 객체 생성: reservedQuantity만 감소 (최소 0)
        return copy(reservedQuantity = (reservedQuantity - amount).coerceAtLeast(0))
    }

    /**
     * 실제 재고 차감 (배송 완료 시)
     *
     * copy()로 여러 프로퍼티 동시 변경:
     * - quantity: 실제 재고 감소
     * - reservedQuantity: 예약 수량 감소
     * - 나머지 프로퍼티(id, productId, updatedAt)는 자동으로 복사됨
     *
     * 이렇게 하지 않는 이유:
     * ```kotlin
     * // ❌ 잘못된 방법 (만약 var로 선언했다면)
     * fun deduct(amount: Int) {
     *     this.quantity -= amount           // 원본 수정 - 위험!
     *     this.reservedQuantity -= amount   // 부수 효과 발생
     * }
     * ```
     *
     * @param amount 차감할 수량
     * @return 재고 차감이 반영된 새로운 Inventory 객체
     */
    fun deduct(amount: Int): Inventory {
        require(reservedQuantity >= amount) { "Cannot deduct more than reserved quantity" }
        // copy()로 새 객체 생성: 여러 필드를 동시에 변경 가능
        return copy(
            quantity = quantity - amount,
            reservedQuantity = reservedQuantity - amount
        )
    }
}
