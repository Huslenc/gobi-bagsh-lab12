# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: О.Хүслэн
- Оюутны код: B242270073

## Орчин

```
$ java -version
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
```

```
$ mvn -version
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.121+deb13-amd64", arch: "amd64", family: "unix"
```

## Хэсэг A: FSM (Mermaid)

Эх сурвалж: `GumballMachine.java`-ийн толгойн спецификаци. 13 шилжилт + эхлэлийн 2; үл тоомсорлогдох шилжилтүүд (өөр рүүгээ буцах) бүгд тэмдэглэгдсэн.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Тэмдэглэл: `refill(n <= 0)` нь дурын төлөвт өөрчлөлтгүй, `false` буцаана (диаграмд давхар зураагүй, хүснэгтийн тэмдэглэлд тусгасан).

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

Шилжилт бүрд нэг тест (`GumballMachineTest.java`). Тест бүр: бэлтгэл + event + assert (очих төлөв, буцаах утга, үлдэгдэл, dispensed).

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
| --- | --- | --- | --- | --- | --- |
| Э1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positiveGumballs_goesToIdle` |
| Э2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zeroGumballs_goesToSoldOut` |
| 1 | IDLE | insertCoin | true | READY | `idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | үгүй | IDLE | `idle_ejectCoin_ignoredStaysIdle` |
| 3 | IDLE | turnCrank | үгүй | IDLE | `idle_turnCrank_ignoredStaysIdle` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refillPositive_staysIdleAndAddsGumballs` |
| 5 | READY | insertCoin | үгүй | READY | `ready_insertCoin_ignoredStaysReady` |
| 6 | READY | ejectCoin | үгүй | IDLE | `ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_gumballsGreaterThanOne_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_gumballsEqualsOne_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refillPositive_staysReadyAndAddsGumballs` |
| 10 | SOLD_OUT | insertCoin | үгүй | SOLD_OUT | `soldOut_insertCoin_ignoredStaysSoldOut` |
| 11 | SOLD_OUT | ejectCoin | үгүй | SOLD_OUT | `soldOut_ejectCoin_ignoredStaysSoldOut` |
| 12 | SOLD_OUT | turnCrank | үгүй | SOLD_OUT | `soldOut_turnCrank_ignoredStaysSoldOut` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refillPositive_goesToIdle` |

Хүснэгтийн тэмдэглэл: `refill(n <= 0)` дурын төлөвт өөрчлөлтгүй (false) — тест `any_refillNonPositive_ignoredNoChange`.

Үр дүн (`results/mvn-test-B.txt`): **Tests run: 16, Failures: 0, Errors: 0** — 13 шилжилт + эхлэлийн 2 + refill(n <= 0) = 16 тест, бүгд ногоон.

**Энэ юу баталж байна вэ?** Шилжилт бүр (13 + эхлэлийн 2) цэвэр эхлэх төлөвөөс нэг event-ээр хүлээгдсэн очих төлөв, буцаах утга, `gumballs`, `dispensed`-тэй таарч байгааг тус тусад нь баталж байна, өөрөөр хэлбэл загварын шилжилтийн 100% хамрагдсан.

**Юу баталж чадахгүй вэ?** Тест бүр ганц event-ийг шалгаж, зөвхөн assert-д нэрлэсэн талбаруудыг харна: `hasCoin` талбарыг ямар ч тест шалгаагүй, I1–I3 инвариантыг дарааллын дараа шалгаагүй. Иймээс хоёр ба түүнээс олон event-ийн дараах нуугдмал алдаа тестэд харагдахгүй байж болно (шилжилт хамрагдсан ч талбар бүрийн утга шалгагдаагүй).

## Хэсэг C: Мини bounded model checker

`ExplorerTest.java` (JUnit): event = insertCoin, ejectCoin, turnCrank, refill(2); гүн 0..5 (гүнийг 0, 1, 2, ... гэж өсгөн хайна); эхний бохь 0, 1, 3. Дарааллын төгсгөлд I1, I2, I3-ийг шалгана; зөрчил олдсон ч хайлтыг зогсоохгүй, эхний олдсон зөрчлийг хадгална (гүнээр өсгөж хайдаг тул хамгийн богино).

`results/checker-bug.txt` дахь checker-ийн гаралт (BUILD FAILURE):

```
=== MODEL CHECKER BEGIN ===
Events: insertCoin, ejectCoin, turnCrank, refill(2); depth 0..5; initial gumballs 0, 1, 3
depth 0: checked=3, violating=0
depth 1: checked=12, violating=0
depth 2: checked=48, violating=1
depth 3: checked=192, violating=7
depth 4: checked=768, violating=35
depth 5: checked=3072, violating=153
Total sequences checked: 4095
Non-empty sequences checked: 4092
Violating sequences: 196
Shortest counterexample: initial gumballs=1, sequence=[insertCoin, turnCrank], violated invariant=I3 (state=SOLD_OUT, hasCoin=true, gumballs=0)
=== MODEL CHECKER END ===
```

- Шалгасан нийт дараалал: **4095** (хоосон бус: 4092)
- Зөрчилтэй дараалал: **196**

**Хамгийн богино сөрөг жишээ (2 алхам):** эхний бохь = 1, дараалал = `insertCoin`, `turnCrank` — I3 (`hasCoin == (state == READY)`) зөрчигдөнө: төлөв `SOLD_OUT`, гэтэл `hasCoin == true`.

**Хэсэг B яагаад үүнийг алдсан бэ?** B-ийн `ready_turnCrank_gumballsEqualsOne_goesToSoldOut` тест яг энэ замаар (бохь 1, insertCoin, turnCrank) явсан, гэхдээ зөвхөн төлөв, буцаах утга, `gumballs`, `dispensed`-ийг assert хийсэн бөгөөд `hasCoin`-ийг харсангүй. Өөрөөр хэлбэл шилжилт хамрагдсан (кодын зам гүйцэтгэгдсэн), харин алдаатай талбар ажиглагдаагүй. Ямар ч assert алдааг барьсангүй, тиймээс B бүгд ногоон гарсан. Харин checker дарааллын төгсгөл бүрт I1–I3-ийг автоматаар шалгадаг тул `hasCoin` талбарыг өөрөө харж, зөрчлийг барьсан.

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()` сүүлчийн бохийг гаргахад (`gumballs` 0 болох үед) `SOLD_OUT` салаанд `hasCoin = false` хийгдээгүй, өөрөөр хэлбэл `hasCoin` талбар `SOLD_OUT` төлөвт «мартагдсан». Үр дүнд `SOLD_OUT` төлөвт `hasCoin == true` үлдэж I3 зөрчигдсөн.

**1) Регресс тест (D1, засвараас өмнө):** сөрөг жишээг `regression_lastGumballSold_clearsCoin_invariantI3` тест болгож нэмсэн (`new GumballMachine(1); insertCoin(); turnCrank();` дараа нь `assertFalse(hasCoin())`). `results/mvn-test-regression-red.txt`: **Tests run: 17, Failures: 1** — регресс тест улаан, BUILD FAILURE. Тусдаа commit (D1).

**2) Засвар (D2, `src/main` зөвхөн энэ commit-д өөрчлөгдсөн):**

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..40b9a17 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -64,6 +64,7 @@ public class GumballMachine {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
         return true;
```

**3) Дахин баталгаажуулалт.** `results/checker-clean.txt` (BUILD SUCCESS):

```
=== MODEL CHECKER BEGIN ===
Events: insertCoin, ejectCoin, turnCrank, refill(2); depth 0..5; initial gumballs 0, 1, 3
depth 0: checked=3, violating=0
depth 1: checked=12, violating=0
depth 2: checked=48, violating=0
depth 3: checked=192, violating=0
depth 4: checked=768, violating=0
depth 5: checked=3072, violating=0
Total sequences checked: 4095
Non-empty sequences checked: 4092
Violating sequences: 0
Shortest counterexample: none
=== MODEL CHECKER END ===
```

Нийт шалгасан: **4095**, зөрчил: **0** (засвараас өмнө 196 байсан). `results/mvn-test-final.txt`: **Tests run: 18, Failures: 0, Errors: 0** (регресс тест ногоон болсон).

**«Гүн 5 хүртэл зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Bounded checker нь зөвхөн сонгосон хязгаарын дотор (гүн ≤ 5, эхний бохь 0/1/3, зөвхөн `refill(2)`, зөвхөн I1–I3) зөрчил байхгүйг батална. Жишээ нь эхний бохь 3 үед crank-аар бохийг дуусгахад дор хаяж 6 алхам хэрэгтэй тул гүн 5-д тэр зам огт хүрэгдэхгүй; урт дараалал, том утга, бусад инвариант (ж: `dispensed` тооллого) шалгагдаагүй. Тиймээс энэ нь «жижиг хүрээнд алдаа олдсонгүй» гэсэн нотолгоо бөгөөд бүх хүрээнд зөв гэдгийг батлахад математик баталгаа (induction, TLA+ шиг бүрэн хайлт) хэрэгтэй.

## Дүгнэлт

Загвараас тест гаргах (Хэсэг B) нь шилжилт бүрийг тус тусад нь, уншигдахуйц нэртэй, тодорхой assert-тэйгээр шалгаж өгсөн бөгөөд шилжилтийн 100% хамралтыг хурдан, ойлгомжтой байдлаар хангасан. Гэхдээ эдгээр тест цэвэр төлөвөөс нэг event шалгадаг, ямар талбарыг assert хийснээсээ хамаардаг тул `hasCoin` талбарын алдааг алдсан: хамрагдсан гэдэг нь ажиглагдсан гэсэн үг биш. Инвариант шалгалт (Хэсэг C) нь тест бичигчийн санаагүй зүйлээс үл хамааран I1–I3-ийг бүх богино дарааллын төгсгөлд автоматаар шалгаж, 196 зөрчилтэй дарааллыг олж, хамгийн богино сөрөг жишээг (insertCoin, turnCrank) өгсөн. Тест нь «энэ оролтод ингэж ажиллах ёстой» гэж баталдаг бол инвариант нь «ямар ч дараалалд үнэн байх ёстой зүйл» гэж баталдаг тул хоёр аргыг хослуулах нь хамгийн сайн: тест нь тодорхой зан төлөвийг, checker нь дарааллын харилцан үйлчлэлийг хамарна. Сөрөг жишээ нь алдааг дахин үүсгэх шууд регресс тест болсон нь checker-ийн тусын бас нэг давуу тал. Харин TLA+ шиг багаж энэ лабын Хэсэг C-г «том» болгодог: бидний гараар бичсэн 30 мөр checker нь гүн ≤ 5, гурван эхлэл, нэг refill утгаар хязгаарлагдсан бол TLC нь бүх хүрэгдэх төлөвийг (state space) бүрэн хайж, параметрүүдийг ерөнхийлж, инвариантаас гадна цаг хугацааны шинж чанар (liveness) болон зэрэгцээ системийн interleaving-ийг шалгадаг, мөн кодоос өмнө загвар дээр нь алдааг олох боломж олгодог. Түүнчлэн TLA+ нь Хэсэг A-ийн FSM диаграмыг хэрэгжүүлэхээс өмнө хатуу спецификаци болгон бичдэг, харин энэ лабд бид кодоос checker бичсэн тул зөвхөн хэрэгжүүлэлтийг шалгаж байна. Эцэст нь, нэг ч арга дангаараа бүрэн биш: хязгаарлагдмал хайлт ч, хамралттай тест ч алдаагүй гэдгийг батлахгүй, гэхдээ хамт ашиглавал бие биенийхээ сул талыг нөхнө.

## AI ашигласан тухай

README-ийн ноорогийг AI (Claude)-аас авсан. Кодыг (тест, checker, засвар) мөн AI-ийн бэлдсэн ноорог дээр үндэслэсэн бөгөөд бүх `mvn` командыг өөрөө ажиллуулж, гаралтыг шалгасан.
