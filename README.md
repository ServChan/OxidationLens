<p align="center"><img src="src/client/resources/assets/oxidationlens/icon.png" width="96" alt="Oxidation Lens icon"></p>

# Oxidation Lens

[![Minecraft Version](https://img.shields.io/badge/Minecraft-26.3-brightgreen?style=flat-square&logo=minecraft)](README.md)
[![Platform](https://img.shields.io/badge/Platform-Fabric-blue?style=flat-square&logo=fabric)](README.md)
[![Java Target](https://img.shields.io/badge/Java-25-orange?style=flat-square&logo=openjdk)](README.md)
[![Mod Version](https://img.shields.io/badge/Version-1.0.0-purple?style=flat-square)](README.md)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

Hold a key to see the oxidation stage of copper and other weathering blocks, whether they are waxed, and when they will age next.

**Руководство / User guide:** [Русский](docs/USER_GUIDE_RU.md) · [English](docs/USER_GUIDE_EN.md)

<!-- lts-field-kit-art:start -->

## Как это работает

Иллюстрации принципа работы, не скриншоты игры.

![Ряд из четырёх медных блоков от свежего до окисленного.](docs/media/lts-field-kit/01.png)

*Наведите прицел на медный блок и зажмите клавишу мода. На шкале четыре стадии.*

![Более свежая медь отмечена внутри области проверки.](docs/media/lts-field-kit/02.png)

*Менее окисленный блок меди мешает соседнему окисляться. Проверьте медь в радиусе четырёх блоков.*

<!-- lts-field-kit-art:end -->

## Русский

### Что это

`Oxidation Lens` (mod id `oxidationlens`) — клиентский Fabric-мод для Minecraft 26.3. Пока зажата клавиша, рядом с прицелом показывается стадия окисления блока, на который вы смотрите: медь, ступени, плиты, двери, люки, решётки, лампы, цепи, сундуки, статуи голема и любой другой блок, который стареет так же (`ChangeOverTimeBlock`, в том числе из других модов).

### Возможности

- стадия словами и номером («Изъеденная (3 из 4)») и полоска из четырёх делений;
- покрыт ли блок воском; для вощёной меди стадия берётся у её невощёной пары;
- прогноз: игра проверяет медь в 4 блоках вокруг (по манхэттенскому расстоянию). Если рядом есть менее окисленная медь, блок не стареет, и панель так и пишет. Иначе показывается шанс за случайный тик и примерное время до следующей стадии; в одиночной игре берётся настоящий `randomTickSpeed`, на сервере считается обычное значение 3;
- подсказка: топор снимает воск или одну стадию, соты покрывают воском;
- метки «1/4»…«4/4» (с «В» у вощёных) на всех окисляемых блоках в радиусе, пока клавиша зажата; по умолчанию только на видимых блоках;
- дальность взгляда до 64 блоков, дальше досягаемости руки;
- без миксинов, ничего не отправляет на сервер.

### Управление

| Действие | Клавиша по умолчанию | Переназначение |
|---|---|---|
| Показать окисление (удерживать) | `G` | Настройки → Управление → Лупа окисления |

В настройках режим клавиши можно сменить на «Переключать».

### Настройки

Экран настроек — через **Mod Menu**: режим клавиши, дальность взгляда, прогноз, подсказка об инструменте, метки на блоках вокруг (радиус, число меток, сквозь стены). Файл `config/oxidationlens.json` (атомарная запись, резервная копия `.bak`).

### Установка

1. **Fabric Loader** `0.19.3+` и **Fabric API** `0.161.0+26.3`.
2. Скопируйте `oxidation-lens-1.0.0.jar` из `build/libs/` в папку `mods/`.
3. **Mod Menu** — опционально, открывает экран настроек.

**Требования:** Minecraft `26.3` · Java `25` · только клиент.

### Сборка

```powershell
.\gradlew.bat clean build
```

Готовый JAR: `build/libs/oxidation-lens-1.0.0.jar`.

---

## English

### What It Is

`Oxidation Lens` (mod id `oxidationlens`) is a client-side Fabric mod for Minecraft 26.3. While a key is held, a panel next to the crosshair shows the oxidation stage of the block you look at: copper blocks, stairs, slabs, doors, trapdoors, grates, bulbs, chains, chests, golem statues and any other block that ages the same way (`ChangeOverTimeBlock`, modded ones included).

### Features

- the stage by name and number ("Weathered (3 of 4)") plus a four-segment bar;
- whether the block is waxed; waxed copper reports the stage of its unwaxed pair;
- forecast: the game checks copper within 4 blocks (Manhattan distance). If less oxidized copper is nearby, the block does not age, and the panel says so. Otherwise it shows the chance per random tick and the expected time to the next stage; singleplayer uses the real `randomTickSpeed`, servers assume the default 3;
- a hint: an axe scrapes off wax or one stage, honeycomb waxes it;
- "1/4"…"4/4" labels (with "W" on waxed blocks) on every oxidizing block in range while the key is held; only visible blocks by default;
- look distance up to 64 blocks, beyond arm's reach;
- no mixins, sends nothing to the server.

### Controls

| Action | Default key | Rebind |
|---|---|---|
| Show oxidation (hold) | `G` | Options → Controls → Oxidation Lens |

The settings can switch the key to toggle mode.

### Configuration

The settings screen opens through **Mod Menu**: key mode, look distance, forecast, tool hint, labels on nearby blocks (radius, label count, through walls). `config/oxidationlens.json` (atomic write, `.bak` backup).

### Installation

1. **Fabric Loader** `0.19.3+` and **Fabric API** `0.161.0+26.3`.
2. Copy `oxidation-lens-1.0.0.jar` from `build/libs/` into `mods/`.
3. **Mod Menu** — optional, opens the settings screen.

**Requirements:** Minecraft `26.3` · Java `25` · client-only.

### Building

```powershell
.\gradlew.bat clean build
```

Output JAR: `build/libs/oxidation-lens-1.0.0.jar`.

## Лицензия / License

[MIT](LICENSE). Developed by LTS_Server.
