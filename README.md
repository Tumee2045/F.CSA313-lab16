# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

**Овог нэр:** Х.Түмэн-Амгалан  
**Оюутны код:** B232270063

`results/versions.txt`:

```
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Java version: 17.0.20.1, vendor: Eclipse Adoptium
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — спецификаци нь класс дээрх Javadoc.

## Тест дизайн

[test-design.md](test-design.md) — EP ангиуд (basePrice-д E1-E6, finalPrice-д F1-F6), BVA зааг утгууд,
тестийн төлөвлөгөө T1-T23. Тестүүдээс ӨМНӨ тусдаа commit-оор орсон (`git log -- test-design.md`).

## Эхлэлийн байдал (Алхам 1)

| Хэмжүүр | Утга | Файл |
|---------|------|------|
| Тест | 8 / 8 ногоон | `results/mvn-verify-start.txt` |
| Мөрийн хамралт | 18/18 (LINE_MISSED = 0) | `results/jacoco-start.csv` |
| PIT | Generated 31 mutations Killed 23 (74%) | `results/pit-start.txt` |

100% хамралттай, бүх тест ногоон — гэхдээ код спецификациас 3 газар зөрж байсан.

## Олдсон алдаанууд (PR #1)

Спецификацийн тестүүдийг нэмэхэд 35 тестээс 9 нь унасан (`results/mvn-test-red.txt`).
9 унасан тест нь кодын 3 өөр байрлалаас үүдэлтэй:

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл |
|---------|---------|----------------------|---------------------------------------------|-------|
| 1 | `TicketPricing.java:36` — `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries[3]` (age=6): `expected: <5000> but was: <0>` | Зааг (off-by-one, `<=` буруу тоо) |
| 2 | `TicketPricing.java:42` — `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries[7]` (age=65): `expected: <4000> but was: <10000>`; `finalPriceCombinations[10]` (65, false, 10): `expected: <3400> but was: <8500>` | Зааг (`>` ба `>=` андуурсан) |
| 3 | `TicketPricing.java:55` — `price + price / 20` | Амралтын өдөр 20% нэмэгдэл | `weekendSurchargeIsTwentyPercent`: `expected: <12000> but was: <10500>`; `finalPriceCombinations[4..8]` (жишээ нь `expected: <10200> but was: <8925>`) | Тогтмол буруу (`/20` = 5%, `/5` = 20%) |

Алдаа бүрийг тусдаа commit-оор зассан (зөвхөн `src/main` өөрчлөгдсөн):
`fix: bug #1 ...`, `fix: bug #2 ...`, `fix: bug #3 ...`.
Засварын дараа `mvn -B clean verify` — 35/35 ногоон, хамралтын хаалга давсан (`results/mvn-verify-fixed.txt`).

## Mutation testing (PR #2)

| Хэмжилт | Тестүүд | Код | PIT | Файл |
|---------|---------|-----|-----|------|
| Эхлэл | 8 эхлэлийн тест | алдаатай | Generated 31 mutations Killed 23 (74%) | `results/pit-start.txt` |
| Харьцуулалт | 8 эхлэлийн тест | засварласан | Generated 31 mutations Killed 23 (74%) | `results/pit-starter-tests-fixed-code.txt` |
| Өмнө (PR #2 эхэнд, `main`) | 35 (PR #1-ийн спецификацийн тест) | засварласан | Generated 31 mutations Killed 31 (100%) | `results/pit-before.txt` |
| Дараа | 38 (+3 шинж тест) | засварласан | Generated 31 mutations Killed 31 (100%) | `results/pit-after.txt` |
| Нэмэлт: `-Dmutators=ALL` | 38 | засварласан | Generated 57 mutations Killed 57 (100%) | `results/pit-after-all-mutators.txt` |

**Яагаад PR #2-ын эхэнд аль хэдийн 100% байв.** 8 эхлэлийн тесттэй үед амьд үлдсэн 8 мутант
(`results/pit-starter-tests-fixed-code.txt`) бүгд PR #1-ийн зааг тестүүдээр үхсэн:

| Мөр | Мутант | Яагаад эхлэлийн тест алсангүй | Алсан тест (PR #1) |
|-----|--------|-------------------------------|--------------------|
| 33 | `age < 0` → `age <= 0` (ConditionalsBoundary) | 0 нас тестлэгдээгүй | `basePriceAtBoundaries` (age=0 → 0) |
| 33 | `age > 120` → `age >= 120` | 120 нас тестлэгдээгүй | `basePriceAtBoundaries` (age=120 → 4000) |
| 33 | `age > 120` шалгалтыг устгах (RemoveConditional) | 121 нас тестлэгдээгүй | `basePriceInvalidAgeThrows` (121) |
| 36 | `age <= 5` → `age < 5` | 5 нас тестлэгдээгүй | `basePriceAtBoundaries` (age=5 → 0) |
| 39 | `age <= 17` → `age < 17` | 17 нас тестлэгдээгүй | `basePriceAtBoundaries` (age=17 → 5000) |
| 42 | `age >= 65` → `age > 65` | 65 нас тестлэгдээгүй (яг алдаа #2!) | `basePriceAtBoundaries` (age=65 → 4000) |
| 55 | `price * 120 / 100` → `/` нь `*` болох (Math) | weekend-ийн тест зөвхөн `>` шалгадаг байсан | `weekendSurchargeIsTwentyPercent`, `finalPriceCombinations` |
| 57 | `groupSize >= 10` → үргэлж үнэн (RemoveConditional) | groupSize 9 тестлэгдээгүй | `finalPriceCombinations` (30, false, 9 → 10000) |

Амьд мутант үлдээгүй тул PR #2-т мутант алах тест бус, **шинж (property) тест** 3-ыг нэмсэн
(лабын нэмэлт даалгавар (б)): бүх хүчинтэй нас 0-120 × weekend × groupSize 1-12 огторгуйг бүтэн давтаж
"үнэ хэзээ ч сөрөг биш", "бүлгийн үнэ хөнгөлөлтгүйгээс их биш, яг 85%", "үнэ зөвхөн 6/18/65-д өөрчлөгдөнө"
гэсэн шинжийг шалгана. Туршилтаар эдгээр 3 шинж тест 8 эхлэлийн тесттэй хамт 8 амьд мутантаас 7-г нь
дангаараа алсан (31-ээс 30, 97%) — үлдсэн нэг нь `age > 120` шалгалт, учир нь шинж тестүүд зөвхөн хүчинтэй насыг
давтдаг. Мөн илүү хатуу `ALL` мутаторын багцаар 57 мутант үүсгэж шалгахад бүгд үхсэн.

## Review

PR #1 дээр `review-checklist.md`-ийн чиглэлээр self-review хийж inline сэтгэгдэл бичсэн (Tests, Correctness, Readability, Design).

## Дүгнэлт

Спецификацийн Javadoc-оос EP/BVA хүснэгт гаргаж, тестүүдээ кодоос өмнө төлөвлөсөн нь гол ялгааг гаргалаа:
BVA-ийн 5/6 зааг алдаа #1-ийг, 64/65 зааг алдаа #2-ыг барьсан бол weekend-ийн нэмэгдлийн ХЭМЖЭЭГ шалгасан тест алдаа #3-ыг барив.
Эхлэлийн 8 тест ангиудын дундаас (3, 12, 30, 70 нас) утга авдаг байсан тул зааг дээр амьдардаг алдааг огт хөндөөгүй,
weekend-ийн тест зөвхөн "илүү үнэтэй" гэдгийг шалгадаг сул assert байсан тул 5% ч 20% ч ялгаагүй ногоон байлаа.
Мөрийн хамралт эхнээсээ 100% байсан ч энэ нь зөвхөн мөр бүр ажилласныг хэлдэг, үр дүн нь зөв эсэхийг хэлдэггүй.
Mutation score (74%) харин 8 амьд мутантаар яг ижил сохор цэгүүдийг — 0, 5, 17, 65, 120 насны заагууд ба weekend-ийн хэмжээг — заасан.
Өөрөөр хэлбэл амьд мутантын жагсаалт нь ямар зааг тестгүй байгааг хэлдэг "дутуу BVA-ийн жагсаалт" болж ажиллалаа.
9 унасан тест 3 өөр алдаанаас үүдэлтэй байсан нь унасан тестийн тоо ≠ алдааны тоо гэдгийг, мөн алдаа бүрийг тусдаа commit-оор засах нь түүхийг уншигдахуйц болгодгийг харуулсан.
Branch protection, улаан → ногоон CI, PR-аар merge хийх урсгал нь энэ бүхнийг дараа нь шалгаж болохуйц баримт болгож үлдээв.
Бодит ажилд би шинэ функц бүрт эхлээд зааг утгын хүснэгт гаргаж, PR бүрт CI-ийн гурван хаалгыг, гол модулиудад үе үе PIT ажиллуулах байдлаар энэ урсгалыг хэрэглэнэ.

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html
```
