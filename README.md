# Лаб 12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

- **Овог нэр:** О.Оюунжаргал
- **Оюутны код:** B232270019

## Орчин

```
$ java -version
openjdk version "21.0.11" 2026-04-21
OpenJDK Runtime Environment Homebrew (build 21.0.11)
OpenJDK 64-Bit Server VM Homebrew (build 21.0.11, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 21.0.11, vendor: Homebrew
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6", arch: "x86_64", family: "mac"
```

---

## Хэсэг A: FSM (Mermaid)

`GumballMachine.java`-ийн толгой дахь спецификациас зурсан. Шилжилтийн шошго нь `event [guard] / activity (буцаах утга)` хэлбэртэй.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : T1 insertCoin / hasCoin=true (true)
    IDLE --> IDLE : T2 ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : T3 turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : T4 refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : T5 insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : T6 ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : T7 turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : T8 turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : T9 refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : T10 insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : T11 ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : T12 turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : T13 refill(n) [n > 0] / gumballs += n (true)
```

- Эхлэлийн 2 шилжилт + 13 шилжилт: IDLE 4 (T1–T4), READY 5 (T5–T9), SOLD_OUT 4 (T10–T13).
- READY + turnCrank нь guard-аараа хоёр шилжилт болно: `[gumballs > 1]` → IDLE (T7), `[gumballs == 1]` → SOLD_OUT (T8).
- Үл тоомсорлогдох (өөр рүүгээ буцах) шилжилтүүд: T2, T3, T5, T10, T11, T12.
- `refill(n)` `[n <= 0]` нь ямар ч төлөвт өөрчлөлтгүй, `false` буцаана. Диаграмыг ачаалахгүйн тулд үүнийг доорх хүснэгтэд R0 мөрөөр тэмдэглэсэн.
- T8-ийн activity-д `hasCoin=false` гэж бичсэн. Учир нь I3 (`hasCoin <=> READY`) инвариант SOLD_OUT төлөвт `hasCoin == false` байхыг шаарддаг.

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Тест файл: `src/test/java/mn/edu/must/sqat/GumballMachineTest.java`. Шилжилт бүрд нэг тест байгаа. Тест бүр зорилтот төлөвт хүргэх богино бэлтгэл хийгээд event-ийг дуудаж, дараа нь очих төлөв, буцаах утга, үлдэгдэл/dispensed-ийг assert хийнэ.

| № | Эх төлөв | Event | Guard | Очих төлөв | Буцаах | Тестийн нэр |
|---|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | — | `s1_new_positive_toIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | — | `s2_new_zero_toSoldOut` |
| T1 | IDLE | insertCoin | — | READY | true | `t01_idle_insertCoin_toReady` |
| T2 | IDLE | ejectCoin | — | IDLE | false | `t02_idle_ejectCoin_ignored` |
| T3 | IDLE | turnCrank | — | IDLE | false | `t03_idle_turnCrank_ignored` |
| T4 | IDLE | refill(n) | n > 0 | IDLE | true | `t04_idle_refill_staysIdle` |
| T5 | READY | insertCoin | — | READY | false | `t05_ready_insertCoin_ignored` |
| T6 | READY | ejectCoin | — | IDLE | true | `t06_ready_ejectCoin_toIdle` |
| T7 | READY | turnCrank | gumballs > 1 | IDLE | true | `t07_ready_turnCrank_manyLeft_toIdle` |
| T8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | true | `t08_ready_turnCrank_lastOne_toSoldOut` |
| T9 | READY | refill(n) | n > 0 | READY | true | `t09_ready_refill_staysReady` |
| T10 | SOLD_OUT | insertCoin | — | SOLD_OUT | false | `t10_soldOut_insertCoin_returned` |
| T11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | false | `t11_soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | turnCrank | — | SOLD_OUT | false | `t12_soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | refill(n) | n > 0 | IDLE | true | `t13_soldOut_refill_toIdle` |
| R0 | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | false | `r0_refill_nonPositive_noChange` |

**Үр дүн** (`results/mvn-test-B.txt`): `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`, **BUILD SUCCESS**. Бүх тест ногоон гарсан.

**Юу батлав / юу баталж чадахгүй вэ:** Эдгээр тестүүд нь загварын 13 шилжилт болон эхлэлийн 2 шилжилт бүр дор хаяж нэг удаа гүйцэтгэгдэж, тус бүрийн очих төлөв, буцаах утга, үлдэгдэл спецификацид тохирч байгааг батлав (шилжилтийн хамралт 100%). Гэвч тест бүр нэг л жишээ дээр, зөвхөн assert хийсэн талбаруудыг шалгадаг. Тиймээс assert хийгээгүй талбар (жишээ нь `hasCoin`) буруу утгатай үлдсэн эсэх, урт дарааллын дараа I1–I3 инвариантууд хадгалагдсан эсэхийг баталж чадахгүй. Ногоон тест нь "алдаагүй" гэсэн үг биш, зөвхөн "шалгасан зүйл дээр алдаа олдсонгүй" гэсэн үг.

## Хэсэг C: Мини bounded model checker

Checker нь `src/test/java/mn/edu/must/sqat/ExplorerTest.java` дахь JUnit тест. Ажиллах зарчим:

- Event-үүд: `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`.
- Эхний бохь: 0, 1, 3.
- Гүнийг 0 → 5 хүртэл **өсгөж** хайна (iterative deepening). Ингэснээр анх олдсон зөрчил нь хамгийн богино сөрөг жишээ болно.
- Дараалал бүрийн дараа I1, I2, I3-ыг шалгаж, зөрчил олдсон ч хайлтыг зогсоохгүй тоолсоор байна. Эцэст нь `assertEquals(0, violations)` хийнэ.

**Гаралт** (`results/checker-bug.txt`, `mvn test -Dtest=ExplorerTest`):

| Гүн | Шалгасан дараалал | Зөрчил |
|---|---|---|
| 0 | 3 | 0 |
| 1 | 12 | 0 |
| 2 | 48 | 1 |
| 3 | 192 | 7 |
| 4 | 768 | 35 |
| 5 | 3072 | 153 |
| **Нийт** | **4095** (хоосон дараалалгүйгээр 4092) | **196** |

Тест **BUILD FAILURE** гаргасан (`expected: <0> but was: <196>`).

**Хамгийн богино сөрөг жишээ (гүн 2):**

```
initial gumballs=1, sequence=[insertCoin, turnCrank]
-> violates I3 hasCoin <=> READY (state=SOLD_OUT, hasCoin=true, gumballs=0)
```

Сүүлийн бохийг гаргаад машин SOLD_OUT төлөвт орсон ч `hasCoin` нь `true` хэвээр үлдсэн байна. Үлдсэн 195 зөрчил нь ихэнхдээ энэ төлөвөөс үргэлжилсэн урт дараалал юм. Жишээ нь араас нь `refill(2)` хийхэд машин IDLE болох боловч `hasCoin=true` хэвээр үлдэнэ.

**Хэсэг B яагаад үүнийг алдсан бэ?** `t08_ready_turnCrank_lastOne_toSoldOut` тест яг энэ дарааллыг (`new(1)`, `insertCoin`, `turnCrank`) гүйцэтгэдэг. Өөрөөр хэлбэл алдаатай шилжилт **хамрагдсан** байсан. Гэвч тэр тест зөвхөн төлөв (SOLD_OUT), буцаах утга, `gumballs`, `dispensed`-ийг assert хийсэн бөгөөд `hasCoin`-ийг шалгаагүй. Шилжилтийн хамралт нь "шилжилт гүйцэтгэгдсэн үү" гэдгийг л хэмждэг, "төлөв бүхэлдээ зөв үү" гэдгийг хэмждэггүй. Харин checker нь хүрсэн төлөв бүрд I1–I3-ыг автоматаар шалгадаг тул тестийн зохиогч аль талбарыг assert хийхээ мартсанаас үл хамааран алдааг олсон.
