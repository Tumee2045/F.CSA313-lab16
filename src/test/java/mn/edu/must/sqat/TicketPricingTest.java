package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------------------------------------------------------------
    // Лаб 16 PR #1 — спецификациас (test-design.md-ийн T1-T23) бичсэн тестүүд.
    // Хүлээгдэх утгууд бүгд Javadoc-ийн спецификациас тооцоологдсон.
    // ---------------------------------------------------------------

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @DisplayName("basePrice: ангиудын зааг утгууд (T2-T9)")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @DisplayName("basePrice: хүчингүй насны зааг (T1, T10)")
    @ValueSource(ints = {-1, 121, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void basePriceInvalidAgeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @DisplayName("finalPrice: weekend × groupSize × насны анги (T12-T21)")
    @CsvSource({
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, true, 1, 12000",
        "12, true, 1, 6000",
        "70, true, 1, 4800",
        "30, true, 10, 10200",
        "12, true, 10, 5100",
        "3, true, 10, 0",
        "65, false, 10, 3400"
    })
    void finalPriceCombinations(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр яг 20% нэмэгдэл (сул тестийн хүчтэй хувилбар)")
    void weekendSurchargeIsTwentyPercent() {
        int weekday = tp.finalPrice(30, false, 1);
        assertEquals(weekday * 120 / 100, tp.finalPrice(30, true, 1));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) -> IllegalArgumentException")
    @DisplayName("finalPrice: хүчингүй оролт (T11, T22, T23)")
    @CsvSource({
        "30, false, 0",
        "30, true, -5",
        "-1, false, 1",
        "121, true, 10"
    })
    void finalPriceInvalidInputThrows(int age, boolean weekend, int groupSize) {
        assertThrows(IllegalArgumentException.class,
                () -> tp.finalPrice(age, weekend, groupSize));
    }

    // ---------------------------------------------------------------
    // Лаб 16 PR #2 — шинж (property) тестүүд: бүх хүчинтэй нас (0-120) ×
    // weekend × groupSize (1-12) огторгуйг бүтэн давтаж спецификацийн шинжийг шалгана.
    // ---------------------------------------------------------------

    @Test
    @DisplayName("шинж: finalPrice хэзээ ч сөрөг биш, суурь үнийн 120%-иас их биш")
    void finalPriceStaysWithinBounds() {
        for (int age = 0; age <= 120; age++) {
            int base = tp.basePrice(age);
            for (int group = 1; group <= 12; group++) {
                for (boolean weekend : new boolean[] {false, true}) {
                    int price = tp.finalPrice(age, weekend, group);
                    assertTrue(price >= 0, "сөрөг үнэ: age=" + age);
                    assertTrue(price <= base * 120 / 100, "хэт өндөр үнэ: age=" + age);
                }
            }
        }
    }

    @Test
    @DisplayName("шинж: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш, яг 85%")
    void groupDiscountNeverRaisesPrice() {
        for (int age = 0; age <= 120; age++) {
            for (boolean weekend : new boolean[] {false, true}) {
                int single = tp.finalPrice(age, weekend, 1);
                int group = tp.finalPrice(age, weekend, 10);
                assertTrue(group <= single, "бүлэг илүү үнэтэй: age=" + age);
                assertEquals(single * 85 / 100, group, "85% биш: age=" + age);
                assertEquals(group, tp.finalPrice(age, weekend, 11));
            }
        }
    }

    @Test
    @DisplayName("шинж: насны анги дотор үнэ тогтмол, зөвхөн заагт өөрчлөгдөнө")
    void basePriceChangesOnlyAtBoundaries() {
        int changes = 0;
        for (int age = 1; age <= 120; age++) {
            if (tp.basePrice(age) != tp.basePrice(age - 1)) {
                changes++;
                assertTrue(age == 6 || age == 18 || age == 65, "гэнэтийн зааг: " + age);
            }
        }
        assertEquals(3, changes);
    }
}
