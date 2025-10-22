package com.ecommerce.domain.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import java.time.LocalDateTime

/**
 * StringSpec 스타일: 가장 간단한 테스트 스타일
 * 문자열로 테스트 이름을 정의하고 람다로 테스트 로직을 작성
 */
class UserTest : StringSpec({

    "User should be created with valid data" {
        // given
        val email = "test@example.com"
        val name = "홍길동"
        val phoneNumber = "010-1234-5678"
        val address = "서울시 강남구"

        // when
        val user = User(
            email = email,
            name = name,
            phoneNumber = phoneNumber,
            address = address
        )

        // then
        user.email shouldBe email
        user.name shouldBe name
        user.phoneNumber shouldBe phoneNumber
        user.address shouldBe address
        user.id shouldBe null
    }

    "User email should contain @ symbol" {
        // given
        val user = User(
            email = "test@example.com",
            name = "테스트",
            phoneNumber = "010-0000-0000",
            address = "서울"
        )

        // then
        user.email shouldContain "@"
    }

    "User createdAt and updatedAt should be set automatically" {
        // given
        val before = LocalDateTime.now()

        // when
        val user = User(
            email = "test@example.com",
            name = "테스트",
            phoneNumber = "010-0000-0000",
            address = "서울"
        )

        val after = LocalDateTime.now()

        // then
        user.createdAt shouldNotBe null
        user.updatedAt shouldNotBe null
        user.createdAt.isAfter(before.minusSeconds(1)) shouldBe true
        user.createdAt.isBefore(after.plusSeconds(1)) shouldBe true
    }

    "Two users with same data should be equal (data class equality)" {
        // given
        val user1 = User(
            id = 1L,
            email = "test@example.com",
            name = "테스트",
            phoneNumber = "010-0000-0000",
            address = "서울"
        )

        val user2 = User(
            id = 1L,
            email = "test@example.com",
            name = "테스트",
            phoneNumber = "010-0000-0000",
            address = "서울",
            createdAt = user1.createdAt,
            updatedAt = user1.updatedAt
        )

        // then
        user1 shouldBe user2
    }
})
