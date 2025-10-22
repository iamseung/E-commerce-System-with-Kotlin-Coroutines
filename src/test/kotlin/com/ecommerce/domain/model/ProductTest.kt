package com.ecommerce.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import java.math.BigDecimal

/**
 * FunSpec 스타일: ScalaTest의 FunSpec과 유사한 스타일
 * test() 블록으로 테스트를 정의하고, context()로 그룹화 가능
 */
class ProductTest : FunSpec({

    context("Product 생성") {
        test("유효한 데이터로 Product를 생성할 수 있다") {
            // given
            val name = "노트북"
            val description = "고성능 노트북"
            val price = BigDecimal("1500000")
            val category = "전자기기"

            // when
            val product = Product(
                name = name,
                description = description,
                price = price,
                category = category
            )

            // then
            product.name shouldBe name
            product.description shouldBe description
            product.price shouldBe price
            product.category shouldBe category
            product.id shouldBe null
        }

        test("생성 시간이 자동으로 설정되어야 한다") {
            // when
            val product = Product(
                name = "키보드",
                description = "기계식 키보드",
                price = BigDecimal("150000"),
                category = "전자기기"
            )

            // then
            product.createdAt shouldNotBe null
            product.updatedAt shouldNotBe null
        }
    }

    context("Product 가격 검증") {
        test("가격은 양수여야 한다") {
            // given & when
            val product = Product(
                name = "마우스",
                description = "무선 마우스",
                price = BigDecimal("50000"),
                category = "전자기기"
            )

            // then
            product.price shouldBeGreaterThan BigDecimal.ZERO
        }

        test("다양한 가격으로 Product를 생성할 수 있다 (Property-based Testing)") {
            checkAll<Int> { priceValue ->
                val absolutePrice = kotlin.math.abs(priceValue)
                if (absolutePrice > 0) {
                    val product = Product(
                        name = "테스트 상품",
                        description = "테스트",
                        price = BigDecimal(absolutePrice),
                        category = "테스트"
                    )
                    product.price shouldBeGreaterThan BigDecimal.ZERO
                }
            }
        }
    }

    context("Product 카테고리별 분류") {
        test("전자기기 카테고리 상품") {
            // when
            val product = Product(
                name = "스마트폰",
                description = "최신 스마트폰",
                price = BigDecimal("1200000"),
                category = "전자기기"
            )

            // then
            product.category shouldBe "전자기기"
        }

        test("의류 카테고리 상품") {
            // when
            val product = Product(
                name = "티셔츠",
                description = "면 100% 티셔츠",
                price = BigDecimal("30000"),
                category = "의류"
            )

            // then
            product.category shouldBe "의류"
        }

        test("도서 카테고리 상품") {
            // when
            val product = Product(
                name = "코틀린 프로그래밍",
                description = "코틀린 입문서",
                price = BigDecimal("35000"),
                category = "도서"
            )

            // then
            product.category shouldBe "도서"
        }
    }

    context("Product data class 기능") {
        test("copy를 사용하여 일부 속성만 변경할 수 있다") {
            // given
            val original = Product(
                id = 1L,
                name = "원본 상품",
                description = "원본 설명",
                price = BigDecimal("10000"),
                category = "카테고리"
            )

            // when
            val updated = original.copy(
                price = BigDecimal("15000"),
                description = "변경된 설명"
            )

            // then
            updated.name shouldBe original.name
            updated.category shouldBe original.category
            updated.price shouldBe BigDecimal("15000")
            updated.description shouldBe "변경된 설명"
        }

        test("같은 데이터를 가진 두 Product는 동일해야 한다") {
            // given
            val product1 = Product(
                id = 1L,
                name = "상품",
                description = "설명",
                price = BigDecimal("10000"),
                category = "카테고리"
            )

            val product2 = Product(
                id = 1L,
                name = "상품",
                description = "설명",
                price = BigDecimal("10000"),
                category = "카테고리",
                createdAt = product1.createdAt,
                updatedAt = product1.updatedAt
            )

            // then
            product1 shouldBe product2
        }
    }

    context("다양한 상품명으로 Product 생성 (Property-based Testing)") {
        test("임의의 상품명으로 Product를 생성할 수 있다") {
            checkAll(Arb.string(minSize = 1, maxSize = 100)) { productName ->
                val product = Product(
                    name = productName,
                    description = "설명",
                    price = BigDecimal("10000"),
                    category = "카테고리"
                )
                product.name shouldBe productName
            }
        }
    }
})
