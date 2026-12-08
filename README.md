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