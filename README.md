# ChessCheckersProject — русские шашки + спецзадание «файл → БД»

Учебный проект на чистой Java (без внешних зависимостей). Две части:

1. **Игра «Русские шашки»** — консоль, 3 режима: демо, против компьютера, два игрока.
2. **Спецзадание** — загрузка данных из файла в БД пачками X/Y с трансформацией,
   оформленная строго интерфейсами (реальная БД и файлы не требуются).

## Требования и запуск

JDK 17+ (проект компилируется с `--release 17`).

```bash
./compile.sh                          # компиляция всех исходников в out/
./run.sh demo                         # демонстрационная партия (автопроигрыш сценария)
./run.sh computer --side white        # человек (белые) против компьютера
./run.sh computer --side black        # человек (чёрные), компьютер начинает
./run.sh human                        # два игрока за одной консолью
./run-loader.sh --x 3 --y 5 --file data.csv   # спецзадание
```

Дополнительные аргументы игры: `--seed N` — зерно случайности компьютера.

### Обозначения и команды

- Доска 8×8, клетки вида `e2`; `w`/`b` — простые шашки белых/чёрных, `W`/`B` — дамки.
- Ход задаётся нотацией `e2f3`; цепное взятие — перечислением клеток приземления: `e3c5a7`.
- Команды в свой ход: `moves` — список допустимых ходов, `help`, `quit`.
- Неправильный ход отклоняется с сообщением, ввод повторяется.

### Реализованные правила (русские шашки)

- Простая шашка ходит по диагонали вперёд на 1 клетку, бьёт вперёд и назад.
- Взятие обязательно; при наличии взятия тихие ходы запрещены.
- Цепные взятия обязательны до конца (прервать цепочку нельзя), выбор цепочки свободный.
- Дамка «летающая»: ходит и бьёт на любое расстояние по диагонали, приземляется на любую пустую клетку за битой фигурой.
- Превращение в дамку на последней горизонтали, в том числе посреди цепного взятия (далее цепочка продолжается уже дамкой).
- «Турецкий удар»: битая шашка остаётся на доске до конца хода и повторно не бьётся.
- Победа, если у соперника нет фигур или нет допустимых ходов.
- Упрощённое правило ничьей: 30 полуходов подряд только дамками без взятий.

Компьютер — простая эвристика (взятия > превращение > продвижение), полноценный ИИ по заданию не требуется.

## Спецзадание: загрузка файл → БД пачками

Пакет `dbloader`. Данные — записи о партиях: строки (имена игроков), числа (рейтинги,
число ходов), дата (`LocalDate`). Структура выбрана по собственному усмотрению.

По заданию решение **не требует реальной БД и реальных файлов**: все типы пакета —
Java-интерфейсы, единственный класс — `DbLoaderMain` с `main()`. Необходимые механизмы
не отсутствуют, а реализованы в `default`/`static`-методах интерфейсов:

| Механизм | Где |
|---|---|
| Инициализация контекста БД | `DbContext.initialize()` |
| Управление транзакционностью (begin/commit/rollback, rollback при сбое) | `TransactionManager.runInTransaction()` |
| Чтение пачками по X | `RecordReader.chunks(x)` |
| Трансформация каждой записи (UPPER CASE строк) | `Transformer.upperCase()`, `transformAll()` |
| Переупаковка и запись пачками по Y (X ≠ Y, с остатком) | `BatchWriter.writeInBatches()` |
| Оркестрация пайплайна | `TransactionManager.executePipeline()` |

Границы ввода-вывода (чтение файла, JDBC-запись) в `DbLoaderMain` заданы лямбдами,
бросающими объявленное исключение, — при запуске программа корректно открывает
транзакцию, откатывает её и завершается с исключением, что допускается заданием.
Работоспособность самих механизмов доказана автотестами `tests.DbLoaderSelfTest`
на in-memory реализациях тех же интерфейсов.

## Автотесты

```bash
java -cp out tests.CheckersSelfTest    # 19 проверок правил игры
java -cp out tests.DbLoaderSelfTest    # 9 проверок пайплайна загрузки
```

## Карта критериев задания → код

| № | Критерий | Где в коде |
|---|---|---|
| 1 | Компиляция и запуск скриптом, 3 режима | `compile.sh`, `run.sh demo/computer/human` |
| 2 | Запрет неправильных ходов | `rules/RussianCheckersRules`, валидация в `game/Game.apply`, повтор ввода в `player/HumanPlayer` |
| 3 | Переменные класса/экземпляра/локальные; затенение, this/super | `Square.VALUES` (класс), `Board.cells` (экземпляр), локальные в методах; конструкторы `Square`, `AbstractPlayer` (затенение + this), `King(Piece)` → `this(...)`, `ChainCaptureMove` → `super(...)` |
| 4 | Примитивы и объектные типы | `int/boolean/char` в `Square`, `Board`; объекты `Piece`, `Move` |
| 5 | Пакеты по SRP | `model`, `rules`, `game`, `player`, `ui`, `app`, `dbloader`, `tests` |
| 6 | Запуск через main(), аргументы командной строки | `app/Main` (`--mode/--side/--seed`), `dbloader/DbLoaderMain` (`--x/--y/--file`) |
| 7 | Создание объектов | `new Man/King/Board/Game/...` по всему проекту |
| 8 | Операторы, сравнение, equals | `Square.equals/hashCode`, `Move.equals/hashCode`, `Game.legalMoves().contains(move)` |
| 9 | if-else, switch | `Main` (switch по режимам), `GameState.label` (switch-выражение), `HumanPlayer` (if-else) |
| 10 | Массивы | `Board.cells` (`Piece[][]`), `Square.VALUES`, `DIRECTIONS`, `DemoScript.MOVES` |
| 11 | Циклы | обход доски в `Board`, DFS взятий в `RussianCheckersRules`, отрисовка в `ConsoleRenderer` |
| 12 | Методы (маленькие, по SRP) | генерация ходов разбита на `captureMoves/explore/manJumps/kingJumps/quietMoves` |
| 13 | Статические методы | `Square.at/parse`, `NotationParser.*`, `PlayerFactory.create`, `Transformer.upperCase` |
| 14 | Перегрузка | `Game.move(Square,Square)` / `Game.move(String)`; конструкторы `King(Color)` / `King(Piece)` |
| 15 | Инкапсуляция | private-поля + методы доступа во всех классах модели и игры |
| 16 | Наследование, переопределение; глубина >2 | `Piece → Man/King`; **`Move → CaptureMove → ChainCaptureMove`** (3 уровня); `Player → AbstractPlayer → HumanPlayer/ComputerPlayer` |
| 17 | Интерфейсы, абстрактные классы | `RuleSet`, `Player`, `MoveStrategy`, `GameListener`; абстрактные `Piece`, `Move`, `AbstractPlayer`; весь `dbloader` |
| 18 | Конструкторы | во всех классах, включая перегруженные и `this()/super()` |
| 19 | Исключения, try-catch-finally | `InvalidMoveException`, `GameAbortedException`; цикл ввода `HumanPlayer` (catch + finally), `Main.runGame` (finally), `TransactionManager.runInTransaction` (rollback в catch) |
| 20 | Классы Java: коллекции, дата-время, StringBuilder | `List/Map/Deque` в `Game`, `MoveHistory`; `LocalDateTime` + `DateTimeFormatter` в `MoveHistory`, `LocalDate` в `MatchRecord`; `StringBuilder` в `ConsoleRenderer`, `Move.notation` |
| 21 | Лямбда-выражения | подписка Observer в `Main`, стримы в `HeuristicStrategy`/`NotationParser`, ссылки на методы `board::set`, лямбды I/O в `DbLoaderMain` |
| 22 | Паттерны GoF | **Strategy** — `MoveStrategy`/`HeuristicStrategy`; **Factory Method** — `PlayerFactory`; **Observer** — `GameListener`/`Game.subscribe`; **Command** — `MoveCommand.execute/undo` |

## Структура

```
src/
  checkers/
    model/   Board, Piece/Man/King, Square, Color, Move/QuietMove/CaptureMove/ChainCaptureMove
    rules/   RuleSet, RussianCheckersRules
    game/    Game, GameState, GameListener, MoveHistory, MoveCommand, InvalidMoveException
    player/  Player, AbstractPlayer, HumanPlayer, ComputerPlayer, MoveStrategy,
             HeuristicStrategy, PlayerFactory, GameAbortedException
    ui/      ConsoleRenderer, NotationParser
    app/     Main, DemoScript
  dbloader/  MatchRecord, RecordReader, Transformer, BatchWriter, DbContext,
             TransactionManager, DbLoaderMain
  tests/     CheckersSelfTest, DbLoaderSelfTest
```
