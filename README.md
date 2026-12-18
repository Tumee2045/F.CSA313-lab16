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

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html
```
