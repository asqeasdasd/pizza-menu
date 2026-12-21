# Pizza Menu — Minecraft 1.7.10 / Forge

Pizza Menu добавляет настраиваемое круговое меню на восемь секторов, горячие клавиши,
команды, программы, калькулятор и ящик для инструментов. Круговое меню работает
и при подключении к серверу без Pizza Menu. Для серверных команд, синхронизации
профилей и серверной обработки ящика установите тот же релиз на сервер и клиенты.

Целевая среда — Minecraft 1.7.10, Forge 10.13.4.1614 и GTNH 2.9.0. Для выбора
предметов в качестве иконок используется GTNH NEI. Якоря Ender IO и модификаторы
клавиш Controlling подключаются при наличии этих модов.

## Сборка и разработка

Установите Git и JDK 25, доступный через `JAVA_HOME` или `PATH`. Gradle Wrapper
запускает Gradle 9.7.1 с JDK 25. GTNHGradle использует JDK 8 для компиляции мода
и обычного `runClient`. При необходимости Gradle загружает JDK 8 через Foojay.
Итоговый JAR совместим с Java 8. При первом запуске нужны сеть и доступ к Maven,
Forge и ресурсам Mojang. IDE открывает корневую папку как Gradle-проект.

```bash
./gradlew clean build
./gradlew test
./gradlew runClient
```

`build` компилирует мод, проверяет сохранения, протоколы и ресурсы, затем оставляет
производственный JAR в `build/libs/pizza-menu-1.7.10-<version>.jar`. Именно этот
JAR устанавливается в игру. Рядом Gradle может создать JAR с классификатором
`dev` для разработки и `sources` для просмотра исходников. `runClient` запускает
изолированный клиент с NEI в `run/client/`.

Сборка основана на [GTNH ExampleMod1.7.10 `bd8e416`](https://github.com/GTNewHorizons/ExampleMod1.7.10/tree/bd8e4160b677466de3cfff2c4011a3806fa74942),
GTNHGradle 2.0.33, RetroFuturaGradle 2.0.5 и MCP stable 12. Команда
`./gradlew spotlessApply` доступна для отдельного форматирования исходников.

| Зависимость | Версия | Назначение |
| --- | --- | --- |
| Minecraft / Forge | 1.7.10 / 10.13.4.1614 | API и среда разработки, подключаемые RetroFuturaGradle |
| GTNH NotEnoughItems | 2.8.171-GTNH | Необязательная интеграция для выбора иконок. Development JAR для `runClient` из Maven GTNH |
| CodeChickenCore / CodeChickenLib | 1.4.22 | Транзитивная зависимость NEI. Библиотека CodeChickenLib находится в JAR CodeChickenCore |
| LWJGL 2 | 2.9.4-nightly-20150209 | Графика и ввод. Версия из конфигурации RetroFuturaGradle |
| JUnit | 4.13.2 | Проверки `gradlew test` |

## Структура репозитория

- `src/main/java/ru/pizzamenu` — точки входа Forge и пакеты по функциям. Меню, ввод, калькулятор, программы, телепортация, профили, NEI и ящик имеют свои пакеты.
- `src/main/resources` — метаданные Forge, переводы и ресурсы, которые входят в JAR.
- `src/test/java` — проверки сохранений, сетевых форматов и релизного JAR.
- `tools/assets` и `tools/localization` — генераторы и исходные данные для подготовки ресурсов. Gradle собирает готовые ресурсы без запуска этих скриптов.
- `docs/assets` — референсы и материалы разработки.

Для ручной проверки откройте одиночный мир через `./gradlew runClient`. Откройте Pizza Menu клавишей Tab, выберите иконку из списка NEI и проверьте возврат по Esc. Затем в обычном инвентаре наведите курсор на предмет и нажмите R для открытия рецепта.

## Установка в локальный GTNH

```bash
./gradlew deployLocal -PmodsDir=/path/to/instance/mods
```

Можно передать путь через `PIZZA_MENU_MODS_DIR`. Закройте Minecraft перед
установкой. Задача использует переобфусцированный JAR и заменяет предыдущие
файлы `pizza-menu-1.7.10-*.jar`, если их `mcmod.info` и класс мода подтверждают
принадлежность Pizza Menu. При ручной установке удалите предыдущий JAR Pizza Menu
из папки `mods`, чтобы Forge загрузил одну копию. Каталог `config/pizzamenu`
содержит пользовательские настройки и данные.

## Версии и релизы

GTNHGradle берёт релизную версию из Git-тега формата `X.Y.Z` без префикса `v`.
Например, для релиза из готового коммита с версией 0.8.3 создайте и отправьте тег
`0.8.3`. Версия попадает в Gradle, `Tags.VERSION`, `@Mod`, `mcmod.info` и имя JAR.
До первого тега применяется `untaggedModVersion` из `gradle.properties` с суффиксом
`-snapshot`. После релиза GTNHGradle формирует версии следующих коммитов на основе
ближайшего тега. Для локальной проверки точного номера можно выполнить
`VERSION=0.8.3 ./gradlew build`.

GitHub Actions собирает и тестирует pull request. Push в `master` или `main`
создаёт артефакт сборки. Push релизного тега публикует GitHub Release с этим JAR.

## Круговые меню

Tab открывает меню; клавиша меняется в настройках управления. Маленькая пицца
слева переключает восемь больших меню. Большое меню содержит до 12 секторов,
пронумерованных по часовой стрелке: 1–9, 0, -, =. ЛКМ или соответствующая
клавиша запускают действие. Esc/ПКМ закрывают меню. Игра не ставится на паузу.

СКМ на большом секторе открывает выбор типа: «Телепортация», «Команды»,
«Якорь путешественника». Иконка якоря берётся из установленного Ender IO,
без него используется резервная текстура.
У пустых секторов показывается замок; ЛКМ вызывает дрожание и звук.

Нижний сектор настройки на 40 градусов сбрасывает настроенный сектор или удаляет
пустой. Оставшиеся сектора равномерно распределяются и перенумеровываются.
Shift + ЛКМ позволяет перетаскивать сектор: между частями — вставка,
поверх другой части — обмен местами с сохранением обеих настроек.
Золотая линия показывает место вставки. Отпускание вне круга или Esc отменяют перенос.

СКМ на маленькой пицце открывает отдельный редактор её названия и иконки.
«Вернуть удалённое» восстанавливает пустые удалённые сектора этого большого меню.
Названия необязательны; для сохранения требуется иконка. Иконка выбирается
через настоящую панель NEI: ЛКМ выбирает предмет без выдачи в инвентарь.
Сохраняются вариант предмета и NBT. Если NEI скрыт, включите его своей клавишей NEI.

## Телепортация

Новая настройка автоматически получает текущие координаты ног игрока и скрыто
сохраняет направление камеры. Порядок полей — X/Z/Y. Ручное изменение координат
отключает сохранённый взгляд, при запуске используется текущий. Крупный жемчуг
над рамкой проигрывает эффект исчезновения и появления через 1,5 секунды;
это только декоративная анимация.

Команда сервера: `/tpd <игрок> <X> <Y> <Z> <ID измерения> [yaw pitch]`.
Пример: `/tpd Steve 100 64 -200 -1 90 0`. Требуется уровень прав 2
(оператор или разрешённые команды одиночной игры). При ручном вводе углы можно
опустить. Поддерживаются зарегистрированные измерения Forge, включая не загруженные.
Чанк назначения загружается, скорость и накопленное падение сбрасываются;
порталы и платформы не создаются. При успешном перемещении есть звук и частицы,
уведомления об успехе в чате нет. Ошибки отображаются обычным образом.

Иконка мира в форме открывает каталог измерений. Порядок: 0, -1, далее по ID.
Есть страницы, прокрутка и раскрывающаяся информационная карточка. Непосещённые
измерения затемнены и отмечены значком доступа. Учёт посещений начался после
добавления этой функции; прежнюю историю мод восстановить не может. Текущее
измерение открывается автоматически. Учёт ведётся отдельно для каждого игрока
и сохранения/сервера. Команда оператора /tpd не ограничена этим фильтром интерфейса.

Из выбора исключены 5, 50, 69, 95, 173, 228, космические станции и личные
Garden/Void измерения. Уран, Юпитер, Нептун и Сатурн рисуются как новые кубические
планеты с полосами, вихрями и кольцами. Текстуры других кубов взяты из локальной
GTNH 2.9; атрибуция включена в ресурсы. Рамка кнопки мира отсутствует,
иконка плавно увеличивается при наведении.

## Якорь путешественника

Интеграция необязательная: Ender IO отсутствует в зависимостях и не нужен для
телепортационных/командных секторов. Для функций якоря серверу нужны этот мод
версии 0.3.0 и Ender IO с совместимым API. Реализация проверена по API
установленного EnderIO-2.10.51.jar; неподдерживаемый API отключается с сообщением.

Редактор содержит иконку, необязательное название, координаты X/Z/Y только для
чтения, визуальную клавиатуру, хоткей и синхронизацию. В нижнем правом
углу пользовательской иконки отображается маленький якорь, в том числе в пицце.
Синхронизация закрывает форму и включает выбор якорей поверх игрового мира:
камера управляется обычным образом, цель выбирается прицелом и ЛКМ.
ПКМ/Esc отменяют выбор и возвращают редактор. После выбора сервер заполняет
иконку, название, координаты и измерение. После успешного выбора сектор
автоматически сохраняется, редактор закрывается. Отдельной кнопки сохранения нет.
Обычный якорный сектор сразу переносит на связанную цель, сохраняя текущий взгляд.

Большой якорь над рамкой переключает «Резонанс». Окно слегка вибрирует, а в пицце
вибрируют иконка и подпись этого сектора. Координаты показываются прочерками,
кнопка синхронизации меняется на «Резонировать». Нажатие этой кнопки сохраняет
резонансный тип сектора и закрывает редактор, без запуска выбора цели.
При последующем запуске сектора или хоткея каждый раз открывается
выбор цели, имитирующий посох без предмета в руках или инвентаре.

Выбор показывает загруженные якоря текущего измерения в штатной дальности
TravelSource.STAFF из конфигурации Ender IO. Разрешены только PUBLIC и PRIVATE,
если владелец PRIVATE совпадает с UUID игрока. PROTECTED и чужие частные цели
исключены. Перед привязкой и каждым переходом сервер заново проверяет наличие
якоря, доступ, измерение, дальность и штатную безопасность места назначения.
Удалённый/перенастроенный якорь не превращается в произвольную точку телепортации.

Переход выполняет нативный PacketTravelEvent.doServerTeleport Ender IO: сохраняются
событие отмены другими модами, нативный звук и сброс накопленного падения.
Это виртуальная функция без предмета и затрат RF; инвентарь не подменяется.
Она не использует /tpd и не требует прав оператора. Межпространственных переходов
и принудительной загрузки далёких якорей у этого типа нет.

## Командные сектора

СКМ → «Команды» открывает редактор с названием, иконкой и многострочным полем команд.
Над рамкой находится крупный командный блок без пасхалки. Название необязательно.
Кнопки копирования и вставки работают с системным буфером; копируется всё поле,
вставка происходит в позиции курсора, заменяя выделение. `@p`, `@a` и выбранный
ник игрока также вставляются в позицию курсора. Поле визуально переносит длинный
текст по строкам, поддерживает выделение, Ctrl+A/C/X/V и прокрутку.
Enter создаёт новую строку с `->`. Команды выполняются сверху вниз; маркер `->`
перед командой необязателен. `!` перед командой отключает её, не удаляя строку.
Поддерживаются `!/command`, `->!/command` и `!->/command`. Пустые строки
пропускаются. Можно отключить все строки — сектор тогда ничего не выполнит.
Общий лимит последовательности — 2048 символов. Пример:

```text
/time set 18000
->/give @p 346
->!/say Эта строка не выполняется
```

«Игроки» открывает небольшой список поверх формы с поиском, головами и никами.
Колёсико прокручивает список; Esc или щелчок вне него закрывает список.
Головы загружаются штатным загрузчиком скинов; пока скин не доступен, видна
стандартная голова. При установленной на сервере версии 0.2.0/0.3.0 показывается
серверная история: она сохраняется в `pizzamenu-player-history.json` папки мира.
При первом запуске добавляются записи из usercache.json, для которых существует
playerdata; все последующие входы записываются. Ник, которого нет ни в истории,
ни в сохранившихся профилях сервера, восстановить невозможно.
Без серверного мода доступны только игроки, которых этот клиент видел онлайн;
эта локальная история сохраняется отдельно для каждого мира/сервера и игрока.

Команда запускается ЛКМ, цифровой клавишей сектора или его индивидуальным хоткеем.
Сначала проверяются клиентские команды Forge, затем команда выполняется сервером
от имени игрока с обычной проверкой прав. До 2048 символов поддерживаются с
обновлённым серверным модом. Без него используется стандартный чат с лимитом
Minecraft 1.7.10 в 100 символов; длинная команда отклоняется с объяснением.
Передача длинных команд обрабатывается на серверном потоке, права не повышаются.

## Хоткеи

Клавишу можно ввести в поле либо выбрать через кнопку «Клав.».
Визуальная клавиатура содержит основную раскладку, NumPad, дополнительные клавиши
и переключатели Ctrl/Shift/Alt. Зелёный — одно назначение, красный — конфликт,
серый — свободно, жёлтый — текущий выбор. При наведении показаны действия.
«Применить» возвращает выбор в форму, «Отмена»/Esc сохраняют прежнее значение.
Окончательное сохранение выполняется кнопкой создания/сохранения сектора.

Учитываются зарегистрированные назначения Minecraft и модов, хоткеи пиццы и,
если установлен Controlling, его модификаторы. Частные обработчики клавиатуры,
не зарегистрированные в управлении, в список не входят. Дубли одного сочетания
внутри пиццы и конфликт с клавишей открытия меню запрещены. Занятая игровая
клавиша допускается с предупреждением. Хоткеи не запускают действия в чате
и других открытых интерфейсах.

## Сохранение и локализация

Настройки секторов, порядок и активное меню: `config/pizzamenu.properties`.
Посещения: `config/pizzamenu-visits`. Локальные игроки: `config/pizzamenu-players`.
Весь интерфейс и ошибки имеют ru_RU и en_US; язык следует настройке Minecraft.
Пользовательские названия и команды не переводятся.

????? ????? ?????????? ??????? TravelEntitySpecialRenderer ? updateSelectedTarget ?? Ender IO 2.10.51 ????? ?????????????? ?????????? ???????. ????????? ???????? ? ??????? ???????????; ????????? ????????? ??????????? ????????????????? ????? ?????. ??????????? ??????? ????????? ????????? Ender IO ??? ???????? ???????? (??? ?????? ? ????????? ?????). ?????? ???????? ????????? ?????? ? ??????????.

## 0.3.1

Command presets insert a leading space only when needed. Both paste actions avoid adjacent duplicate slashes. Resonance uses bounded random jitter and brief local cyan/red interference strips.

Operator command: `/dimensional <online-player> <id|DIMid|ALL> <Unlock|Lock>`. Example: `/dimensional Steve -1 Unlock`; `/dimensional Steve ALL Lock`. Explicit rules override visited dimensions. ALL replaces earlier individual rules; later individual rules override ALL. Rules persist per UUID in `pizzamenu-dimension-access.properties` in the server world and synchronize to the client. This controls the dimension picker; it does not restrict other mods or teleport commands. Previously removed dimensions remain hidden. Client and server need Pizza Menu 0.3.1 for this feature.

The main pizza screen cycles its eight menus with the mouse wheel (wraps at either end, disabled during dragging). Its heading uses the selected small sector name, falling back to its menu number when unnamed. Activating resonance adds a continuous subtle irregular camera tremor and cyan/red screen interference until successful teleport or selection cancellation; render offsets are restored after each frame and cleared when selection ends or the connection resets.

## 0.4.0: programming sectors

Click the command-block header to switch between commands and programming. A falling computer and binary transition mark entry; the computer jumps away on return. Each mode retains its own editor text. Programming has an icon, name, guide book, copy/paste, visual keyboard, hotkey and Program action. The computer uses an installed OpenComputers case when available, otherwise a built-in pixel glyph. No OpenComputers runtime dependency is required.

The handbook contains 12 localized pages, animated page turns (arrows or A/D), and six insertable templates. Inserting a template replaces the current program text.

The Java parser compiles this small language directly to tick-based instructions; no AHK, OS automation, scripting engine or arbitrary Java evaluation is involved:

```
repeat 20
  click left
  wait 500ms
end
message Finished
```

Operations: command (or a line beginning with /), say, message, wait, repeat/end, click left/right, press KEY, hold KEY duration, slot 1-9. Duration units: s (also default), ms, t. Placeholders: {player}, {x}, {y}, {z}, {dim}. Lines beginning with # or ! are ignored. Keyboard names follow LWJGL (W, SPACE, LSHIFT, etc.). Limits: 8192 source characters, 4096 expanded instructions, 1000 repeats per block, eight nested repeat blocks and 72000 game ticks in total. Commands retain normal server permissions. Public chat messages are limited to 100 characters.

A sector/hotkey starts the program; activating it again stops it. Only one program runs at a time. Esc, disconnect, world change or death stops it. Opening a GUI or losing focus pauses it and releases macro-held keys. Held keys are released on completion/cancellation and camera input is unaffected. Clicks invoke Minecraft's ordinary click actions. Timing depends on game ticks. Offline checks cover grammar, limits, nesting, templates and persistence; actual game input and animation still require in-game verification.

## 0.4.1

The command editor now accepts exactly one command. Enter no longer inserts an arrow, and multiline paste keeps its first line. Older multi-command sectors migrate to programming on load; enabled lines become ordinary command instructions and disabled lines remain comments beginning with !.

Unnumbered repeat/end loops run indefinitely, using a relative jump once per game tick rather than blocking Java. Re-activating the same sector or hotkey stops execution. Numbered blocks still retain their limits. An empty infinite loop is rejected.

Programming transition: staggered columns of binary rain cross the screen; the cube-shaped computer drops with gravity, the command block compresses on impact and rebounds; exiting compresses the block before launching the computer upward. The fallback computer uses isometric cube faces matching the supplied reference. Native OpenComputers cases are still used when available.

The handbook has sixteen pages, a linked contents list on its first page, wheel/A/D/arrow navigation and printed folding leaves with shadows. The old book title and footer hint are removed. The guide glyph is a distinct open book with an information medallion.

New macro instructions:

```
calculator sqrt(144)+2^3
calc 2^10
message {result}
display 180 44 6
display text {result}
timer 60s
```

calculator opens a styled arithmetic window (Esc closes it and resumes the program); calc computes directly. Both update {result}. Expressions support + - * / % ^, parentheses, pi/e, sqrt, cbrt, abs, floor, ceil, sin/cos/tan (radians), log (base ten), ln. The parser never evaluates Java.

display WIDTH HEIGHT CELLS creates/resizes a passive HUD at the upper right; display text VALUE changes its text; display off/hide removes it. Width 40..400, height 20..120, cells 1..16, with at least eight pixels per cell plus margins. Tube-style amber digits use glass highlights, ghost filaments, screws and the mod's gold casing. timer DURATION starts a countdown with s/ms/t units, or seconds by default, and remains visible when a program finishes. It clears on world change/disconnect. It does not grab keyboard or mouse input. Counts use client game ticks and pause with the integrated game.

Tests cover single-command rejection, migration, loop targets, finite/nested macros, arithmetic precedence/domains, display size validation and localization. Actual game animation, clicks, and HUD appearance still require in-game verification.

Calculator/book follow-up: every example on handbook pages 7..16 now has a visible Insert template button, drawn above page animation. Clicking a code instruction copies its source without the description; math functions and placeholders on shared lines have separate copy regions, with brief confirmation.

The calculator is 204x184 GUI pixels and drags by its title bar, bounded to the screen. Its feature row below the input contains {res}, stack conversion (64), M1, M2 and +-. {res} recalls the latest numeric result at the caret. Stack conversion is bidirectional (129 <-> 2s+1, also accepting Cyrillic s/c and negative amounts), using arbitrary-precision integer arithmetic. M1/M2 store the latest numeric result on the first left click; subsequent left clicks insert it, and middle click clears the cell. Filled memory cells are brighter. Memory lasts for the client session. Sign toggle negates the whole expression and unwraps it when toggled again. Input, caret, selection and memory survive dragging. Tests cover stack round trips, negative and large integers, sign toggling, all ten template mappings and instruction extraction. Dragging/appearance remain to be checked in-game.

## 0.4.2: floating calculator and display windows

Equals/Enter now replace the expression with its result. The {res} button is removed. A layered diamond glyph replaces the stack-conversion label; memory and conversion hover descriptions are removed. Invalid-input messages remain.

The calculator title bar contains minimize, background and close controls. Minimizing retains a small title bar; background mode keeps the full calculator visible and lets ordinary inventory/recipe/gameplay input proceed. Click its title to focus it, then click outside to return it to the background. In gameplay hold Alt to release the cursor and access the title. With another GUI already open, hovering the calculator title temporarily captures its input so clicks do not affect the underlying inventory. An input surface preserves the underlying GUI/container rather than invoking its close callback. The calculator returns to that GUI after losing focus. Closing removes it entirely. Position, expression and memory survive focus changes.

The HUD display gains a small title bar with a close cross. Hold Alt while a display or background calculator exists to unlock the cursor, drag the display by its title or close it. Releasing Alt returns to the prior screen/game. These windows have no Alt interception when absent. Displays and background calculators clear on disconnect/world change. Passive resizing does not change native keyboard-repeat settings. Window interaction and modded inventory compatibility require live in-game verification.

Command and programming editors now share outer dimensions and origin; controls in the command editor were rearranged to fit the matching panel. The transition uses different binary trail lengths, overlaid code-like lines and a dark cubical computer matching the new reference. The command block stays stationary; all falling, squash and jump motion belongs to the computer.

Calculator scaling follow-up: initial scale is 0.65 (35 percent smaller). Drag its bottom-right grip to resize the whole window uniformly, including text and input targets. Scale ranges from 0.45 to 2.0 and is constrained to the screen. Header dragging, controls, background focus and Alt interaction use inverse coordinate conversion. The corner is accessible in the background through the same Alt surface as the title. The stack button now shows a boxed 64.

The fallback computer renderer explicitly saves/restores GL attributes and disables face culling, depth testing and lighting while drawing its isometric cube. This prevents inherited item-rendering state from hiding its faces while leaving isolated rectangular details. Compile and existing data/macro tests pass; the actual new scale, corner dragging and computer appearance have not been checked in-game.

Calculator/monitor follow-up: a passive calculator can be focused from any point of its visible window, including when another GUI is open. Window controls and the resize grip retain their actions. Arithmetic supports stack suffixes s/c (Latin) and Cyrillic c as multiplication by 64, including parentheses and combined expressions: 190 stacks + 29 + 68 = 12257. The stack button evaluates mixed expressions before conversion, returning a count for stack expressions and stacks for ordinary integral expressions. Simple integer/stack conversion still uses arbitrary precision.

The error-output row is removed and the window is shorter. Error text appears in the input field, with the original expression preserved separately; clicking the input restores it. Edits also recover the expression rather than editing the error message. The monitor now always uses the same cubical isometric mesh rather than an optional item icon, sits directly on the command block, and the whole header assembly is raised above both editor titles. Header click regions and transition landing positions match the new geometry. Data/expression tests pass; live UI appearance still requires in-game verification.

Decorative calculator item: `pizzamenu:calculator`, registered during pre-initialization. Russian name: Calculator (localized in ru_RU); English: Calculator. It is available in the miscellaneous creative tab and NEI and deliberately has no right-click action, GUI or recipe. The transparent gold/brown/cream texture was generated with the built-in image_gen tool and copied unmodified into `src/main/resources/assets/pizzamenu/textures/items/calculator.png`. The full generation prompt is in `docs/assets/calculator-texture-prompt.txt`. Build and resource/localization checks pass; actual inventory rendering has not been checked in-game.

Equals preserves stack notation whenever the input contains a stack suffix; the conversion button returns an item count instead. All Cyrillic/Latin c/s variants are case-insensitive. Example: 190 stacks + 29 + 68 = 191 stacks + 33 = 12257 (the remainder is 33, not 31). Fractional remainders remain representable. Plain numeric expressions still display ordinary numbers.

Calculator item and menu-drag follow-up: right-clicking `pizzamenu:calculator` opens the same calculator as the macro instruction, via a sided proxy. WindowDesk owns one calculator instance across foreground, background and minimized states; opening it again focuses/reuses that instance without replacing its expression. It is cleared on close/disconnect/world change. Latin c/C are covered by the same case-insensitive stack-expression tests as s/S and Cyrillic c.

Shift-drag now works in both radial menus. Dragging onto a sector swaps them; dropping between sectors inserts. The preview shifts icons and labels along arcs before release, highlights the destination and shows a floating icon card. Drop motion eases into place. Moving a small-menu sector moves its entire menu: normal sectors, icon/name/hotkey, deletion mask, normal-sector order, selected sector and active-menu identity. Tests verify insertion/swaps and save/reload without losing menu content.

The monitor keeps its established placement but uses neutral charcoal/black side and front surfaces, a gray textured top plate and gray bevels matching the supplied reference, rather than green casing. Game input, singleton activation and visual animation still need in-game verification.

Computer texture correction: the exact original 150x150 transparent PNG from the user's attachment is embedded at `assets/pizzamenu/textures/gui/computer.png`, copied byte-for-byte without editing. ProgramVisuals draws that sprite in the header and transition; the procedural computer mesh has been removed. The recipe reference is retained as `docs/assets/recipe-reference.png`.

Calculator shaped recipe (output: one calculator):
Gold ingot | Glass block | Gold ingot
Wooden button | Redstone block | Stone button
Stone button | Gold/light-weighted pressure plate | Wooden button

The recipe is registered during initialization and is available to ordinary crafting and NEI. Build/resource tests pass, including exact embedded PNG equality. In-game rendering and crafting have not been manually exercised.

## 0.5.0: persistent multiplayer player profiles

Install the updated JAR on the GTNH server and on each client. This update introduced profile protocol 0.5.0. The code targets Minecraft 1.7.10, Forge and Java 8. No client renderer or GUI is loaded from the common/server profile implementation. A full GTNH 2.9 dedicated-server run is still required to validate the pack environment; offline tests alone do not prove full pack compatibility.

Client config layout:
`config/pizzamenu/profiles/<scope-key>/<player-UUID>/profile.json`
`config/pizzamenu/profiles/<scope-key>/<player-UUID>/menus.properties`
`config/pizzamenu/profiles/<scope-key>/<player-UUID>/visits.properties`
`config/pizzamenu/profiles/<scope-key>/<player-UUID>/observed-players.json`

The scope key is a deterministic UUID hash of the normalized server address or integrated-save folder identity. Profile UUIDs are independent of player display names. Profiles cover all eight menus, menu names/icons/hotkeys, normal sectors and order, deleted sectors, last selected sectors/menu, teleport coordinates/dimensions/camera settings, commands, programs, anchors, the opening key, visited dimensions, calculator position/scale/input/result/memory and last window modes, plus display position/size/cell count/text and last timer duration. Display/anchor effects, held keys and running programs are transient and are never restarted automatically on join.

Server config layout:
`config/pizzamenu/server/<world-folder-key>/players/<player-UUID>.json`
`config/pizzamenu/server/<world-folder-key>/pizzamenu-dimension-access.properties`
`config/pizzamenu/server/<world-folder-key>/pizzamenu-player-history.json`

The world-folder key hashes the save folder name. Back up the whole `config/pizzamenu` directory together with the world. Server profiles are loaded on join and updated after edits; profile copies allow the same player to recover menus on another client. The server infers the owner from the authenticated connection and never accepts a UUID/path from the uploaded profile. Commands and scripts are only stored, not executed by synchronization. Administrative dimension locks are kept separately on the server and cannot be overwritten by player profile uploads.

Legacy `config/pizzamenu.properties` is imported once per player into the first newly created scope, leaving the original in place. Legacy visits/observed-player caches are copied when available. Old server dimension overrides/player history are copied from the save folder into server config. Existing destination files are not replaced by migration.

Each profile has a server revision. A pending local copy with a matching base revision is uploaded; if another copy changed the server meanwhile, the server wins and the local version is retained as `conflict-<timestamp>.json`. Corrupt client snapshots are retained as `corrupt-<timestamp>.json`, with the separate menu file used for recovery. Menu saves and preference changes immediately write an atomic/fsynced local snapshot; uploads are debounced. Pending changes remain marked locally for reconnect. Failed/timed-out server synchronization keeps local files and reports the fallback. Client filesystem work and profile application run on the game thread; network threads only enqueue bounded payload parts.

Network transport: GZIP, at most 8 MiB plain/2 MiB compressed, split into packets of at most 24000 payload bytes (below the old 32 KiB custom-payload limit). Part counts, lengths, duplicate parts, JSON nesting and property counts/sizes are bounded. Server work runs on its main tick; incomplete uploads expire and completed uploads are rate-limited per connection owner. The 0.5.0 protocol is negotiated explicitly; older compatible servers use local profiles only.

Validation: old persistence tests; two-player/two-server scope isolation; non-destructive migration; server save/reload and revision conflict rejection; window preferences; all normal menu data; multipart packet round trips including packet size assertions; decompression/nesting limits and malformed payload rejection; common/server classes loaded by an isolated classloader that forbids net.minecraft.client.*. Actual login/logout synchronization against GTNH 2.9 still requires in-game testing.

## 0.6.0: NEI selection, decorative icons and historical player heads

Install this version on server and clients: it adds two item registry entries (`pizzamenu:icon`, 64 metadata variants, and `pizzamenu:player_head`). Registry/schema migrations retain the calculator and existing menu settings. The profile protocol from 0.5.0 remains supported; an additional, separately negotiated skin-directory protocol uses message IDs 11/12.

The optional NEI bridge targets the installed GTNH NEI 2.8.171 API. A highest-priority container input handler selects a copied stack from the item panel, bookmark panel or item-history subpanel and consumes that click before NEI can show recipes/cheat-spawn. Returning to the editor clears NEI's global input focus and search-field focus; command/program editors also clear stray NEI focus while active. Alt bypasses all icon selection so native NEI group expansion and other Alt actions remain available. NEI itself still controls bookmark/history visibility and filtering.

Decorative icons are code-defined 16x16 pixel glyphs in the existing gold/brown/cream palette. `tools/assets/generate-symbols.py` regenerates their PNGs. There are 10 digits, 26 letters and 28 common symbols; localized names are Icon: <short description>. They have no use behavior. The NEI bridge registers separate collapsible groups for all icon metadata variants and the player-head item. Groups are added after NEI finishes loading; variants refresh when the server player directory changes. Head entries replace only this mod's own head-item overrides, not vanilla skulls or another mod's items.

Server player history now retains the GameProfile textures property/signature when supplied by the server. The new bounded chunked protocol sends that directory without exposing another player's menu/profile settings. The client periodically requests the server history and merges it with observed player names. Head stacks contain their owner UUID/name and texture properties, so menu-icon NBT retains the owner data. Their inventory rendering uses the owner's skin with top/front/side and hat overlay. The command-editor player popup uses native online-player skin locations (respecting skin-provider mods) and correctly samples both 64x32 and 64x64/HD layouts using actual GL texture dimensions. Skin requests retry after failures instead of permanently caching Steve.

Already displayed non-default skins are cached, without recoloring or transformation, under the client scope's `skins/<owner-UUID>.png`, after the asynchronous texture has settled. This supports offline player history even with client-side skin providers. Native server texture properties are portable to other clients; local observed-image caches are derived client assets and are not uploaded as authoritative server skin data. A skin that neither server nor client has ever obtained still uses the default fallback.

WorldEdit-style commands such as //wand now preserve both leading slashes in normal command sectors and programming instructions. A bare / or // is still rejected as an incomplete command.

Unknown/unmapped dimension surfaces now use the original LootGames 2.2.14 puzzle-master strip copied from that mod: `textures/gui/puzzle_master.png`. Its original metadata is retained as `puzzle_master-source.mcmeta`; the GUI renderer follows all 32 frame entries (0..15,15..0), 12 game ticks per frame, with interpolation. The fallback works without a hard LootGames dependency. Known custom dimension icons and lock overlays remain available.

Validation covers WorldEdit syntax and preservation, skin property round trips, 64 icon metadata names/textures, the LootGames frame sequence, profile/packet persistence and server-only class loading. The actual NEI click/focus behavior, Alt interactions, custom head rendering and GUI animation still need in-game validation on the full GTNH pack.
## Обновление 0.7.0

- Иконки обновлены до 32×32. Метаданные первых 64 иконок сохранены; добавлены остальные символы референса. Голов больше нет отдельными предметами в NEI: в окне выбора иконки есть поиск по нику, список голов и прокрутка. Старые сохранённые иконки голов продолжают работать.
- Сочетание открытия меню учитывает модификатор из GTNH Controlling. Повторное нажатие закрывает всю цепочку окон пицца-меню. Esc и ПКМ возвращают на один уровень, включая выбор иконки, измерения, клавиатуру и книгу.
- Ctrl+L в основной пицце: наведите на большой сектор для отправки сектора, на маленький — для отправки целого меню. Без наведения отправляется текущее меню. Ссылка появляется в общем чате. Получатель нажимает ссылку и размещает значок ЛКМ: сектор — в большой пицце, меню — в маленькой. Esc/ПКМ/клавиша открытия отменяют размещение.
- Для обмена у сервера и обоих игроков должен быть Pizza Menu 0.7.0. Ссылки хранятся в конфигурации конкретного мира сервера; до 100 публикаций на игрока. При импорте хоткеи очищаются, чтобы не создавать конфликты; перед заменой сохраняется локальная резервная копия `import-backup-*.properties`. Импорт ничего не запускает.
- `wait (E)` ждёт нового нажатия клавиши. Заранее зажатую клавишу нужно отпустить. Нажатия в открытом пицца-меню не учитываются. Если E открывает инвентарь, выполнение продолжится после его закрытия.
- `if health < 10 and not key(LSHIFT)` / `else` / `end`: условия поддерживают `and`, `or`, `not`, `&&`, `||`, `!`, скобки и сравнения `== != < <= > >=`. Переменные: `result`, `x`, `y`, `z`, `dim`, `health`, `food`, `slot`. `key(E)` проверяет удержание клавиши. Блок `else` необязателен. Примеры добавлены в книгу; их можно вставить кнопкой.
- Программы, циклы и таймеры приостанавливаются во всех окнах пицца-меню и продолжаются после закрытия. Перемещение дисплея через Alt не приостанавливает выполнение. Esc в игре по-прежнему останавливает программу.

## Ящик всяких всячин — 0.8.0

Новый предмет `pizzamenu:toolbox` доступен в творческом инвентаре и NEI. У каждого экземпляра — собственные восемь секторов и содержимое в NBT предмета. Оно сохраняется в мире вместе с инвентарём игрока, переносится при передаче ящика и не зависит от основного пицца-меню.

- СКМ с ящиком или его выбранным инструментом в руке открывает отдельную пиццу.
- ЛКМ / 1–8 выбирают предмет. В руке появляется настоящий предмет с его NBT, зачарованиями и износом. В секторе отображается суммарный запас; наружу выдаётся одна штука, остальной стак хранится внутри.
- Колесо в меню и в игре с предметом ящика в руке переключает инструменты, пропуская пустые сектора. Без выбора поиск начинается с первого сектора; с выбором — со следующего/предыдущего относительно выбранного.
- Shift+СКМ в игре возвращает инструмент внутрь и показывает ящик.
- СКМ по пустому сектору открывает выбор из своего инвентаря. ПКМ по предмету переносит весь стак в этот сектор. Ящики вкладывать друг в друга нельзя.
- СКМ по заполненному сектору извлекает содержимое в инвентарь; если места не хватает, остаток выпадает рядом с игроком.
- Shift+ЛКМ и перетаскивание: в центр другого сектора — обмен местами, между секторами — вставка. Цифры пересчитываются по часовой стрелке.
- Esc / ПКМ возвращают назад, клавиша основного меню закрывает все его окна.

Для работы требуется версия 0.8.0 и на сервере, и на клиентах. Перенос предметов выполняет сервер: он проверяет текущую ячейку, идентификатор ящика и доступность выбранного предмета. Использование, поломка и замена расходуемого предмета обрабатываются через события Forge. Крафт ящика пока не добавлен.

## Ящик — изменения 0.8.1

- Колесо переключает инструменты только в пицца-меню. В игре оно снова переключает обычные ячейки хотбара.
- В инвентаре, контейнерах и хотбаре выбранный инструмент отображается иконкой ящика; в руке сохраняется настоящий инструмент и его обычный рендерер. Существующие рендереры других модов сохраняются и вызываются для обычных предметов и предмета в руке.
- Новая текстура ящика — плоский вид спереди без цифр.
- Выбор предмета показывает только 27 ячеек инвентаря и 9 ячеек хотбара. ЛКМ кладёт предмет в сектор, ПКМ возвращает к пицце, Esc полностью закрывает меню. Другие ящики выбрать нельзя.
- Имя, заданное в наковальне, используется в заголовке пиццы и сохраняется при выборе инструмента и возврате к ящику. Имена и износ самих инструментов сохраняются отдельно.

## Покраска и крафт ящика — 0.8.2

Корпус стал квадратнее, текстура проще. Отрисовка двухслойная: нейтральная маска корпуса умножается на RGB-цвет, а накладка золотых уголков, ручки, застёжки и тёмного контура рисуется без окраски.

Для покраски положите закрытый ящик и один или несколько красителей в любую сетку крафта. Расположение свободное; на каждую занятую ячейку с красителем расходуется одна штука. Смешивание RGB с сохранением яркости повторяет кожаную броню Minecraft 1.7.10. Старый цвет окрашенного ящика участвует в следующей смеси. Поддерживаются все 16 ванильных красителей и их эквиваленты OreDictionary в GTNH. Имя, содержимое и идентификатор ящика сохраняются. При выбранном инструменте цвет ящика хранится отдельно от NBT инструмента.

Крафт ящика, 3×3:

| Золотой самородок | Железный люк | Золотой самородок |
| --- | --- | --- |
| Красный ковёр | Звезда Незера | Красный ковёр |
| Золотой самородок | Эндер-сундук | Золотой самородок |

Самородки принимаются по `nuggetGold`, включая эквиваленты из модов. В GTNH используется железный люк Et Futurum. В сборке без этого блока верхняя средняя ячейка принимает железную нажимную пластину. Рецепт виден в NEI.

## Вкладка креатива — 0.8.3

Ящик, калькулятор и все декоративные иконки находятся в отдельной вкладке «Пицца меню» / Pizza Menu. Значок вкладки — пиксельный кусочек пиццы со стекающим сыром.


## Мусорка (0.9.3)

В режиме программирования используйте отдельную строку `trash` без `/`.
В окне 36 слотов по 128 обычных стаков. ЛКМ переносит стак, ПКМ — один предмет.
Зажмите Shift + ЛКМ и проведите по стакам для быстрого переноса нескольких.
При наведении на значок мусорки открывается крышка; ЛКМ закрывает её,
встряхивает значок со звуком и очищает содержимое, оставляя окно открытым.
Esc и E очищают и закрывают мусорку.
При прочих переключениях окон, смерти и выходе из игры содержимое сохраняется
в данных игрока и доступно при следующем открытии. На сервере нужен тот же
релиз 0.9.3, чтобы обеспечить новые правила очистки.
### Карманная мусорка (0.9.4)

ПКМ открывает ту же личную мусорку, что и команда `trash`. Предмет многоразовый,
не складывается в стаки и доступен во вкладке Pizza Menu. Иконка 16×16 продолжает
кодовые пиксельные значки мода в золотисто-кремовой палитре.

| Железные прутья | Железная нажимная плита | Железный слиток |
| --- | --- | --- |
| Железный слиток | Эндер-жемчуг | Железный слиток |
| Железный блок | Ведро лавы | Железный блок |

Исправлено закрытие мусорки по Esc/E после временного перехода в рецепт NEI.
Для предмета требуется 0.9.4 на клиенте и сервере.
### Пицца и оформление (0.9.5)

Кусочек пиццы теперь доступен во вкладке мода: ПКМ открывает пицца-меню.
Существующий ID `tab_icon` и текстура готовой пиццы сохранены. Из двух стейков,
ведра молока, яйца и трёх пшениц собирается полуфабрикат; обжарка в обычной печи
даёт один готовый кусочек. Схема и проверка: `docs/pizza-and-icons-testing.md`.

Мусорка использует общий стиль калькулятора через `MenuStyle`. Выбранный предмет
тулбокса отображается своей иконкой с маленьким цветным кейсом слева снизу.
### Защита тулбокса при замене предмета (0.9.7)

Выбранный предмет может сбросить свой NBT или заменить себя новым ItemStack
без потери физического кейса. Защита охватывает обычные события использования,
завершение еды/питья, поломку и изменения через сторонние GUI/пакеты. Сохраняются
результат действия, идентификатор, имя, цвет и прочее содержимое кейса. Старые
копии данных этого же кейса внутри превращаемого предмета удаляются.

Сценарии AE2, Акаши, переносов и расходования: `docs/toolbox-replacement-testing.md`.
### Редактирование секторов и поиск NEI (0.9.8)

СКМ по настроенному сектору показывает большую область «Редактировать» и
маленький сектор «Сбросить». Редактирование открывает текущий тип действия,
включая программу. Для пустого сектора остаётся прежний выбор типа.

ПКМ по строке поиска NEI в выборе иконки очищает запрос, сохраняя окно открытым
и фокус поиска. Свой поиск голов игроков также очищается по ПКМ.
Проверка: `docs/sector-and-search-testing.md`.
## 0.9.9: подсказки и параллельные инструкции

В редакторе команд и программ над текущей строкой появляются подсказки.
↑/↓ выбирают вариант, Tab вставляет. Команды и аргументы дополняются через
стандартный механизм Minecraft (доступные варианты зависят от сервера).
Клавиши записываются с `#`, регистр не важен: `#rShift`, `#LCLICK`.
Введите `#`, нажмите Tab и затем нужную клавишу или кнопку мыши; Esc отменяет захват.
Старые имена клавиш без `#` остаются совместимыми.

Соседние строки с `|` выполняются одновременно. Следующая строка ждёт окончания
всей группы. Циклы сохраняют явный `end`:

```text
|hold #LSHIFT 2s
|press #LCLICK
repeat 2
  |hold #LSHIFT 2s
  |press #RCLICK
end
hold W
```

`hold W` без времени удерживает клавишу до остановки программы или `release W`.
`release all` отпускает все удерживаемые программой клавиши. Бессрочное удержание
не задерживает следующую инструкцию и сохраняется после последней строки.
При открытии меню выполнение приостанавливается, клавиши временно отпускаются.
Пустая строка разрывает параллельную группу; `repeat/if/else/end` пишутся без `|`.

Ручная проверка в игре: открыть настроенный сектор через СКМ (сброс занимает 120°),
проверить новую шестерню, подсказки `/time s`, `ho`, `#r`, захват `#` через Tab,
пример выше, остановку и `hold W / wait 2s / release W` (на отдельных строках).
Minecraft автоматически не запускался; внешний вид и ввод требуют проверки в игре.
## 0.9.10

Tab никогда не закрывает меню, пока фокус в поле команды или программы,
включая пустое поле и строки без подсказок. При наличии вариантов Tab дополняет ввод.
Вне этих полей сохраняется обычное поведение горячей клавиши меню.

Оптимизации: кэш переносов строк и контекста подсказок при неизменном тексте,
однократная сортировка SK и прямой поиск имени по коду клавиши,
предварительный расчёт шестерни с объединением одинаковых пикселей в полосы,
инкрементальный подсчёт лимита инструкций компилятора вместо пересчёта всей программы
после каждой строки. Формат сохранений и правила параллельного исполнения сохранены.

Ручная проверка: Tab в пустом поле, после `message test`, при подсказке `ho`,
при захвате `#` и вне поля редактора. Проверить длинный сценарий, паузу и release.