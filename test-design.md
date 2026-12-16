# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Тест БИЧИХЭЭС ӨМНӨ бөглөв. Спецификаци — TicketPricing.java-гийн Javadoc.
Хүлээгдэх үр дүн бүгд СПЕЦИФИКАЦИАС тооцоологдсон (кодоос биш).

## 1. Equivalence partitioning — ангиуд

### basePrice(age)

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

### finalPrice(age, weekend, groupSize) — нэмэлт хэмжигдэхүүнүүд

Тооцооны дараалал (спецификаци): суурь → (weekend бол ×120/100) → (groupSize >= 10 бол ×85/100), бүгд int.

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг (хөнгөлөлтгүй) | 1 <= groupSize <= 9 | үнэ өөрчлөгдөхгүй |
| F3 | Том бүлэг | groupSize >= 10 | 15% хөнгөлөлт (нэмэгдлийн дараа) |
| F4 | Ажлын өдөр | weekend = false | нэмэгдэлгүй |
| F5 | Амралтын өдөр | weekend = true | суурь үнэ дээр 20% нэмэгдэл |
| F6 | Насны хүчингүй утга finalPrice-аар | age < 0 эсвэл age > 120 | IllegalArgumentException (basePrice-аас) |

Тооцоолсон хүлээгдэх утгууд (спецификациас):

| Суурь | weekend=false, бүлэг<10 | weekend=true, бүлэг<10 | weekend=false, бүлэг>=10 | weekend=true, бүлэг>=10 |
|-------|------|------|------|------|
| 0 | 0 | 0 | 0 | 0 |
| 5000 | 5000 | 6000 | 4250 | 5100 |
| 10000 | 10000 | 12000 | 8500 | 10200 |
| 4000 | 4000 | 4800 | 3400 | 4080 |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1 → exception, 0 → 0 | Хүчингүй/багачуудын зааг (E1/E2) |
| 5 / 6 | 5 → 0, 6 → 5000 | Багачууд/хүүхдийн зааг (E2/E3) |
| 17 / 18 | 17 → 5000, 18 → 10000 | Хүүхэд/том хүний зааг (E3/E4) |
| 64 / 65 | 64 → 10000, 65 → 4000 | Том хүн/ахмадын зааг (E4/E5) |
| 120 / 121 | 120 → 4000, 121 → exception | Ахмад/хүчингүй дээд зааг (E5/E6) |
| groupSize 0 / 1 | 0 → exception, 1 → хөнгөлөлтгүй | F1/F2 зааг |
| groupSize 9 / 10 | 9 → хөнгөлөлтгүй, 10 → 15% хөнгөлөлт | F2/F3 зааг |
| weekend false / true | false → 10000, true → 12000 (том хүн) | F4/F5 — нэмэгдлийн ХЭМЖЭЭ (20%) |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест (эсвэл @ParameterizedTest-ийн нэг мөр) болно:

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 |
| T2 | basePrice(0) | 0 | E2 зааг |
| T3 | basePrice(5) | 0 | E2 зааг 5/6 |
| T4 | basePrice(6) | 5000 | E3 зааг 5/6 |
| T5 | basePrice(17) | 5000 | E3 зааг 17/18 |
| T6 | basePrice(18) | 10000 | E4 зааг 17/18 |
| T7 | basePrice(64) | 10000 | E4 зааг 64/65 |
| T8 | basePrice(65) | 4000 | E5 зааг 64/65 |
| T9 | basePrice(120) | 4000 | E5 зааг 120/121 |
| T10 | basePrice(121) | IllegalArgumentException | E6 зааг 120/121 |
| T11 | finalPrice(30, false, 0) | IllegalArgumentException | F1 зааг 0/1 |
| T12 | finalPrice(30, false, 1) | 10000 | F2 зааг 0/1, F4 |
| T13 | finalPrice(30, false, 9) | 10000 | F2 зааг 9/10 |
| T14 | finalPrice(30, false, 10) | 8500 | F3 зааг 9/10 |
| T15 | finalPrice(30, true, 1) | 12000 | F5 — 20% нэмэгдэл |
| T16 | finalPrice(12, true, 1) | 6000 | F5 × E3 |
| T17 | finalPrice(70, true, 1) | 4800 | F5 × E5 |
| T18 | finalPrice(30, true, 10) | 10200 | F5 + F3 — дарааллыг шалгана (нэмэгдлийн дараа хөнгөлөлт) |
| T19 | finalPrice(12, true, 10) | 5100 | F5 + F3 × E3 |
| T20 | finalPrice(3, true, 10) | 0 | E2 × F5 × F3 — үнэгүй хэвээр |
| T21 | finalPrice(65, false, 10) | 3400 | E5 зааг × F3 |
| T22 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 |
| T23 | finalPrice(121, true, 10) | IllegalArgumentException | F6 |
