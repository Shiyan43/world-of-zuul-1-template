# World of Zuul 项目实验报告

## 一、工程概述

### 1.1 项目简介

World of Zuul 是一个基于 Java 实现的文本冒险游戏。玩家通过控制台输入命令，在不同房间之间移动，并与游戏中的物品进行交互。

本项目基于原始模板代码进行分析、重构和功能扩展，主要工作包括完善代码注释、分析原有设计问题、增加游戏功能、优化命令处理结构，并通过单元测试验证程序行为。

### 1.2 开发环境

- 开发语言：Java
- JDK 版本：24.0.2
- 开发工具：IntelliJ IDEA
- 单元测试框架：JUnit 5
- 版本控制工具：Git
- 远程代码仓库：GitHub

### 1.3 主要完成内容

1. 阅读并分析原有项目代码，梳理各个类的职责及其关系。
2. 为原有类和新增类补充 Javadoc 注释。
3. 增加房间物品管理、物品拾取与丢弃、物品查看和使用等功能。
4. 针对原有命令处理结构进行重构，采用命令处理器接口和映射表实现命令分派。
5. 新增独立的 Player 类，将玩家姓名、当前位置、背包和最大负重管理从 Game 中分离。
6. 实现带最大负重限制的物品拾取与丢弃功能，并增加 items 命令查看房间和背包物品。
7. 增加魔法饼干和 eat 命令，食用饼干后提高玩家最大负重。
8. 增加 drop all 功能，支持一次性丢弃背包中的全部物品。
9. 优化背包物品查找逻辑，改进集合封装和构造方法参数校验。
10. 编写 JUnit 单元测试，并进行游戏控制台交互测试。

## 二、UML 类图

### 2.1 项目整体类结构

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class Game {
        -Parser parser
        -Player player
        -Room teleporterRoom
        -ArrayList~Room~ teleportDestinations
        -Stack~Room~ roomHistory
        -Map~String, CommandHandler~ commandHandlers
        +play() void
        -processCommand(Command) boolean
        -registerCommandHandlers() void
        -findInventoryItem(String) Item
        +getCurrentRoom() Room
        +getInventory() ArrayList~Item~
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        -ArrayList~Item~ items
        +setExit(String, Room) void
        +getLongDescription() String
        +addItem(Item) void
        +getItems() ArrayList~Item~
        +getItem(String) Item
        +removeItem(Item) void
        +getItemDescription() String
    }

    class Item {
        -String name
        -String description
        -double weight
        +Item(String, String, double)
        +getName() String
        +getDescription() String
        +getWeight() double
    }

    class Player {
        -String name
        -Room currentRoom
        -ArrayList~Item~ inventory
        -double maxWeight
        +Player(Room, double)
        +Player(String, Room, double)
        +getName() String
        +getCurrentRoom() Room
        +setCurrentRoom(Room) void
        +getInventory() ArrayList~Item~
        +getCurrentWeight() double
        +getMaxWeight() double
        +increaseMaxWeight(double) void
        +takeItem(Item) boolean
        +dropItem(Item) boolean
        +findItem(String) Item
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands() void
    }

    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class CommandHandler {
        <<interface>>
        +execute(Game, Command) boolean
    }

    class GoHandler
    class QuitHandler
    class HelpHandler
    class LookHandler
    class BackHandler
    class TakeHandler
    class InventoryHandler
    class DropHandler
    class ExamineHandler
    class UseHandler
    class ItemsHandler
    class EatHandler

    Main --> Game : 创建并启动
    Game --> Parser : 接收命令
    Parser --> CommandWords : 验证命令
    Parser --> Command : 创建命令
    Game --> Player : 委托玩家状态管理
    Player --> Room : 当前所在房间
    Player o-- Item : 背包包含物品
    Room --> Room : 管理出口
    Room o-- Item : 包含物品
    Game --> CommandHandler : 管理处理器映射

    CommandHandler <|.. GoHandler
    CommandHandler <|.. QuitHandler
    CommandHandler <|.. HelpHandler
    CommandHandler <|.. LookHandler
    CommandHandler <|.. BackHandler
    CommandHandler <|.. TakeHandler
    CommandHandler <|.. InventoryHandler
    CommandHandler <|.. DropHandler
    CommandHandler <|.. ExamineHandler
    CommandHandler <|.. UseHandler
    CommandHandler <|.. ItemsHandler
    CommandHandler <|.. EatHandler
```

### 2.2 类图说明

项目采用模块化的方式组织代码。

- `Main` 是程序入口，负责创建并启动游戏。
- `Game` 是游戏的核心控制类，负责游戏循环、房间创建、房间历史和命令分派；玩家位置与背包状态由 `Player` 管理。
- `Room` 负责管理房间描述、出口和房间中的物品。
- `Item` 表示游戏中的物品，保存物品名称、描述和重量。
- `Player` 负责管理玩家姓名、当前房间、背包和最大负重。
- `Parser` 负责读取并解析用户输入。
- `CommandWords` 统一维护有效命令列表。
- `Command` 封装解析后的命令信息。
- `CommandHandler` 定义统一的命令执行接口，具体命令由不同的处理器实现。

通过接口和具体处理器的配合，命令执行逻辑不再集中在 `Game.processCommand()` 的大量条件分支中，降低了命令分派部分的耦合程度。

## 三、各类职责分析

### 3.1 Main 类

Main 是程序的入口类，负责启动整个游戏。

其 main 方法创建 Game 对象，并调用 play 方法进入游戏循环。

该类不直接参与游戏业务逻辑，职责单一。

### 3.2 Game 类

Game 是游戏的核心控制类，负责组织游戏运行过程。

主要职责包括：

- 创建游戏房间并设置房间之间的出口。
- 维护玩家访问过的房间历史。
- 通过 Player 对象获取或更新玩家当前所在的房间和背包状态。
- 协调房间与玩家背包之间的物品转移。
- 接收解析后的命令，并将命令分派给对应的处理器。

其中，commandHandlers 使用 Map 保存命令名称与处理器对象之间的映射关系。通过 registerCommandHandlers 方法完成处理器注册，通过 processCommand 方法查找并执行对应处理器。

Game 是各个功能模块之间的协调者，玩家位置、背包内容和负重计算由 Player 负责；Game 不再直接保存玩家位置和背包集合，也不再直接包含所有命令的具体执行分支。

### 3.3 Player 类

`Player` 表示游戏中的玩家，是本次扩展中新增加的独立类，负责管理玩家自身的状态。

主要字段包括：

- `name`：玩家姓名。
- `currentRoom`：玩家当前所在的房间。
- `inventory`：玩家携带的物品集合。
- `maxWeight`：背包允许携带的最大总重量。

主要方法包括：

- `getName()`：获取玩家姓名。
- `getCurrentRoom()` 和 `setCurrentRoom()`：获取或更新玩家所在房间。
- `getInventory()`：返回背包集合的副本。
- `getCurrentWeight()`：计算背包中所有物品的总重量。
- `takeItem(Item)`：在不超过最大负重且未重复添加的情况下拾取物品。
- `dropItem(Item)`：从背包中移除指定物品。
- `findItem(String)`：根据名称查找背包物品。
- `increaseMaxWeight(double)`：增加玩家的最大负重。

Player 提供两种构造方法：一种使用默认名称 `Player` 创建玩家，另一种允许指定玩家姓名。这样既支持玩家基本信息的管理，也保留了原有构造方法的兼容性。

`Game` 不再直接保存 `currentRoom` 和 `inventory` 字段，而是通过 `Player` 访问和修改玩家状态。这样可以将玩家状态管理与游戏流程控制分离，使类的职责更加清晰。

### 3.4 Room 类

Room 表示游戏中的一个房间。

主要字段包括：

- description：房间描述。
- exits：保存当前房间各个方向对应的房间。
- items：保存当前房间中的物品。

主要负责设置房间出口、获取房间描述、添加和移除物品，以及生成房间出口和物品信息。

Room 自己负责组织房间描述信息，避免其他类重复维护房间信息。

另外，getItems 方法返回物品集合的副本，避免外部代码直接通过集合操作修改房间内部的物品列表。

### 3.5 Item 类

Item 表示游戏中的物品。

主要字段包括：

- name：物品名称。
- description：物品描述。
- weight：物品重量。

通过构造方法创建物品，并通过 getter 方法获取物品属性。

构造方法对物品名称、描述和重量进行合法性检查，避免创建名称为空、描述为 null 或重量不合法的物品。

该类只负责保存物品自身的数据，不负责物品的拾取、丢弃和使用操作，符合单一职责原则。

### 3.6 Parser 类

Parser 负责读取和解析玩家输入的命令。

它通过 Scanner 读取控制台输入，将用户输入拆分为命令词和第二个参数，并创建 Command 对象。

同时，Parser 委托 CommandWords 判断输入的命令是否有效，不直接执行游戏命令。

### 3.7 CommandWords 类

CommandWords 负责维护游戏中所有有效命令的名称。

通过 validCommands 数组集中保存命令列表，并提供 isCommand 方法判断命令是否合法，使用 showAll 方法显示全部命令。

这种设计使有效命令名称集中维护，避免命令列表分散在多个位置。

### 3.8 Command 类

Command 用于封装用户输入解析后的命令信息。

主要保存两个字段：

- commandWord：命令名称。
- secondWord：命令的第二个参数。

提供 getter 方法和状态判断方法，供 Game 和命令处理器使用。

构造方法对非 null 的空命令词进行检查，避免创建无效的空命令词。

Command 只负责保存命令数据，不负责解析输入和执行命令。

### 3.9 CommandHandler 接口

CommandHandler 定义了统一的命令处理规范。

接口提供 execute 方法，接收 Game 对象和 Command 对象，并通过 boolean 返回值表示是否需要结束游戏。

所有具体命令处理器都实现该接口，使不同命令能够采用统一的执行方式。

### 3.10 具体命令处理器

项目新增了十二个具体命令处理器：

| 类名 | 主要职责 |
|---|---|
| GoHandler | 处理房间移动命令 |
| QuitHandler | 处理游戏退出命令 |
| HelpHandler | 显示帮助信息 |
| LookHandler | 显示当前房间信息 |
| BackHandler | 返回之前访问的房间 |
| TakeHandler | 从当前房间拾取物品 |
| InventoryHandler | 显示玩家背包 |
| DropHandler | 将背包中的指定或全部物品放回房间 |
| ExamineHandler | 查看物品的详细信息 |
| UseHandler | 使用背包中的物品 |
| ItemsHandler | 显示当前房间和玩家背包中的物品及各自总重量 |
| EatHandler | 处理食用物品命令，支持食用魔法饼干 |

这些处理器分别负责对应命令的执行，并通过调用 Game 提供的相关方法完成具体操作。

这种结构使每个处理器只关注一种命令，降低了命令之间的相互影响。

## 四、原有设计问题分析

### 4.1 命令处理逻辑集中，方法扩展性不足

原始代码中，Game 类的 processCommand() 方法通过大量 if-else 条件判断不同的命令，并在对应分支中执行具体操作。

这种设计在命令数量较少时比较简单，但随着功能增加，processCommand() 会不断膨胀。每增加一种命令，都需要修改该方法，导致方法承担过多职责。

例如，增加 take、drop、examine 和 use 等命令时，都需要在原有命令判断结构中增加新的分支，使代码越来越复杂。

### 4.2 重复代码问题

在物品操作逻辑中，多个方法都需要根据物品名称遍历背包，查找对应物品。

例如，丢弃物品、查看物品详情和使用物品时，都需要判断背包中是否存在指定物品。

如果每个方法都独立实现遍历和判断逻辑，就会产生重复代码。

这种重复查找逻辑增加了代码维护成本。如果物品查找规则发生变化，就可能需要同时修改多个方法。

本项目通过抽取 findInventoryItem 方法，将重复的查找逻辑集中起来，由多个物品操作方法共同调用，从而减少重复代码，提高代码复用程度。

### 4.3 类的职责分配与内聚性

原先 Game 类承担了游戏运行、房间创建、命令处理、背包管理和物品操作等多项职责。此次新增 Player 类后，玩家位置和背包数据已从 Game 中分离，但 Game 仍负责协调游戏流程及房间历史。

如果这些功能长期集中在一个类中，会使 Game 类逐渐变得庞大，降低类的内聚性。通过新增 Player 类，玩家位置和背包数据已经从 Game 中分离，但房间历史和游戏流程仍由 Game 负责。

相比之下，Room 类负责房间信息，Item 类负责物品数据，Parser 类负责命令解析，这些职责划分相对清晰。

本次重构将不同命令的具体执行逻辑拆分到独立处理器中，减少 Game 对命令执行细节的直接承担，使命令处理部分的职责更加清晰。

### 4.4 封装与信息隐藏

面向对象设计要求对象尽可能隐藏内部数据，通过方法提供必要的访问接口。

如果直接将类的内部字段设置为 public，其他类就可以绕过对象自身的方法修改数据，增加类之间的耦合程度。

本项目的 Room、Item、Player、Game 等类将主要字段设置为 private，并通过方法访问相关数据，有助于保护内部状态。

此外，Room.getItems() 和 Game.getInventory() 均采用返回集合副本的方式，避免外部通过集合的增删操作直接影响对象内部的集合结构，进一步增强了封装性。

需要注意的是，这种方式属于浅拷贝，集合中的 Item 对象仍然是共享的。

### 4.5 信息专家原则与职责归属

在设计类的方法时，应当优先考虑由哪个对象掌握相关信息。

例如，房间出口信息保存在 Room 类中，因此由 Room 负责生成房间出口描述更加合理。

如果由 Game 或其他类直接访问房间内部数据并拼接出口信息，就会使房间信息的管理职责分散。

本项目通过 Room 的 getLongDescription() 等方法组织房间信息，体现了信息专家原则。

同样，背包数据由 Player 管理，因此由 Player 提供物品查找、拾取、丢弃和重量计算等操作，更符合信息专家原则；Game 负责协调房间与玩家背包之间的物品转移。

### 4.6 隐性耦合问题

原有命令处理结构中，有效命令列表和命令执行逻辑分别位于 CommandWords 和 Game 中。

新增命令时，不仅需要在有效命令列表中登记，还需要在 Game 的命令处理逻辑中增加对应执行分支。

如果只修改其中一处，就可能出现命令无法正常执行的问题。

本次重构通过命令处理器接口和映射表改善了命令执行部分的结构，但有效命令注册和处理器注册仍然需要分别维护。

因此，本次重构降低了命令执行逻辑之间的耦合，但没有完全消除命令注册过程中的隐性耦合。

## 五、命令处理结构重构

### 5.1 重构前的问题

重构前，Game 类中的 processCommand() 方法通过多个 if-else 分支判断命令类型，并直接调用对应的功能方法。

这种方式存在以下问题：

1. 命令判断和具体执行逻辑集中在同一个方法中。
2. 每增加一种命令，都需要修改 processCommand()。
3. 随着命令数量增加，方法会越来越长，维护难度提高。
4. 不同命令的执行逻辑缺少独立的模块划分。

### 5.2 重构方案

本项目引入 CommandHandler 接口，将不同命令的执行逻辑拆分到独立的处理器类中。

首先，定义 CommandHandler 接口，统一规定命令处理器的 execute() 方法。

然后，为不同命令创建对应的处理器类，例如 GoHandler、LookHandler、TakeHandler 和 DropHandler 等。

Game 类使用 Map 保存命令名称与处理器对象之间的对应关系，并通过 registerCommandHandlers() 方法完成处理器注册。

在 processCommand() 方法中，根据用户输入的命令名称从 Map 中查找对应的处理器，再调用 execute() 方法执行命令。

这种方式使 processCommand() 主要负责未知命令检查、处理器查找和执行委托，不再直接包含每种命令的具体业务逻辑。

### 5.3 重构前后的对比

| 对比内容 | 重构前 | 重构后 |
|---|---|---|
| 命令分派方式 | 多个 if-else 分支 | Map 映射查找 |
| 命令执行逻辑 | 集中在 Game 中 | 分散到独立处理器 |
| 命令处理结构 | 集中式处理 | 模块化处理 |
| 新增命令 | 修改 processCommand() | 创建处理器并注册 |
| 维护难度 | 命令增加后逐渐提高 | 各命令相对独立 |

### 5.4 重构后的优点

1. **降低方法复杂度：** processCommand() 不再包含每种命令的具体执行分支，只负责检查命令并查找处理器。
2. **提高模块化程度：** 每个处理器负责一种命令，职责更加明确。
3. **提高可扩展性：** 新增命令时，可以创建新的处理器，而不必继续向 processCommand() 添加条件分支。
4. **便于维护和测试：** 不同命令处理逻辑可以分别组织和测试，减少不同命令之间的相互影响。

### 5.5 重构后的不足

本次重构并没有完全消除新增命令时的注册工作。新增命令仍然需要在 CommandWords 的有效命令列表中登记，并在 Game 的 registerCommandHandlers() 方法中注册对应处理器。

因此，本次重构主要解决了命令执行逻辑集中和 processCommand() 不断膨胀的问题，后续还可以进一步统一命令注册机制。

### 5.6 其他代码改进

除了命令处理结构重构，本项目还对部分代码进行了改进：

1. **减少重复查找代码：** 抽取 Game.findInventoryItem() 方法，统一背包物品查找逻辑。
2. **改进集合封装：** Room.getItems() 和 Game.getInventory() 返回集合副本，避免外部直接修改内部集合结构。
3. **优化字符串拼接：** Room 中使用 StringBuilder 组织出口和物品描述，减少循环中的字符串拼接操作。
4. **增加参数合法性检查：** Item 和 Command 的构造方法增加参数检查，避免创建不符合要求的对象。
5. **优化命令解析：** Parser 使用 split 和空白字符匹配处理输入，简化命令拆分过程。

## 六、游戏功能扩展

在原有房间移动、帮助和退出等基本功能的基础上，本项目增加了物品交互和房间历史管理功能。

### 6.1 查看房间信息（look）

新增 look 命令，用于显示玩家当前所在房间的描述、出口方向和房间中的物品。

该功能通过 Room 类提供的描述方法获取房间信息，使玩家能够了解当前环境。

### 6.2 返回上一个房间（back）

新增 back 命令，允许玩家返回之前访问过的房间。

Game 类通过 Stack 保存访问过的房间历史。玩家进入新房间时记录原房间，执行 back 命令时从历史栈中取出上一个房间。

### 6.3 物品系统

新增 Item 类，用于表示游戏中的物品。每个物品具有名称、描述和重量等属性。

Room 类增加物品集合，用于管理房间中的物品，支持添加、查找和移除操作。

### 6.4 拾取和丢弃物品

新增 take 命令和 drop 命令。

- take：玩家可以拾取当前房间中的物品，并将其加入背包。
- drop：玩家可以将背包中的指定物品放回当前房间。
- drop all：玩家可以一次性将背包中的全部物品放回当前房间。

执行 drop all 时，程序会获取背包物品列表的副本，逐一将物品从玩家背包移除并重新添加到当前房间。全部丢弃后，程序显示操作结果和更新后的背包重量。如果背包为空，则显示相应提示。

Game 类负责协调背包与房间之间的物品转移。通过上述功能，玩家可以灵活管理背包中的物品。

### 6.5 查看背包（inventory）

新增 inventory 命令，用于显示玩家当前携带的物品。

当背包为空时，程序显示空背包提示；当背包中存在物品时，显示物品名称、描述和重量。

### 6.6 查看物品详情（examine）

新增 examine 命令，玩家可以查看指定物品的详细信息，包括名称、描述和重量。

物品可以从当前房间或玩家背包中查找。

### 6.7 使用物品（use）

新增 use 命令，玩家可以使用背包中的指定物品。

目前地图物品具有对应的使用效果，玩家使用地图后可以获得大学相关信息。

### 6.8 功能之间的协作

上述功能并不是彼此独立的。例如，玩家可以先通过 take 拾取地图，再通过 inventory 查看背包，通过 examine 查看地图详情，通过 use 使用地图，最后通过 drop 将地图放回房间。

这些功能共同构成了完整的物品交互流程，增强了游戏的可玩性。

### 6.9 高级返回功能（连续 back）

在原有 back 命令的基础上，完善了房间历史记录管理功能，实现连续多次返回。

Game 类使用 Stack 数据结构保存玩家访问过的房间。每次成功进入新房间时，将进入前的房间压入历史栈；执行 back 命令时，从栈中弹出最近访问过的房间并返回。

因此，玩家可以连续执行多次 back 命令，逐层返回之前访问过的房间。当历史栈为空时，程序会提示无法继续返回。

该功能提高了房间导航的灵活性，并通过栈结构实现了后进先出的历史管理。

### 6.10 随机传送房间

新增神秘传送房间，为游戏增加随机传送功能。

玩家从学校入口向北移动，进入神秘传送房间后，程序会自动从五个普通房间中随机选择一个作为目的地，并输出传送提示和目的地信息。

Game 类通过 Random 类生成随机索引，并使用房间集合保存可供传送的目的地。随机目的地不包含传送房间本身，避免出现重复进入传送房间的问题。

此外，随机传送功能与 back 命令兼容。进入传送房间前，程序会先将玩家原来所在的房间保存到历史栈中，因此传送完成后仍然可以使用 back 返回传送前的房间。

### 6.11 独立 Player 类与玩家状态管理

新增 Player 类，将玩家状态从 Game 中分离。Player 负责保存玩家姓名、当前所在房间、背包物品和最大负重；Game 通过 Player 的方法获取或更新这些状态。

Player 提供默认名称和指定名称两种创建方式，并通过 getName() 方法获取玩家姓名。原有构造方法继续保留，避免影响已有代码。

这一调整避免 Game 同时直接维护玩家位置和背包集合，使玩家相关数据集中由 Player 管理，也为后续扩展玩家属性提供了独立位置。

### 6.12 背包负重限制

为物品系统增加最大负重限制。当前游戏将玩家最大负重设置为 1.0。执行 take 时，Player.takeItem() 会先检查物品是否为空、是否已经在背包中，以及加入物品后总重量是否超过最大负重；只有检查通过才会将物品加入背包。

如果拾取后会超过最大负重，程序拒绝拾取并提示最大负重，物品仍保留在原房间。执行 drop 时，物品从玩家背包移除并放回当前房间，背包总重量随之减少。执行 drop all 时，背包中的全部物品都会被放回当前房间。

inventory 命令同时显示当前重量和最大负重，便于玩家查看携带情况。

### 6.13 查看房间物品和背包物品（items）

新增 items 命令，用于同时查看玩家当前所在房间和玩家背包中的物品。输出分为两个部分：第一部分列出当前房间中的全部物品，包括名称、描述和重量，并统计房间物品总重量；第二部分列出玩家背包中的全部物品及其名称、描述和重量，并统计背包物品总重量。

当房间没有物品时，程序会显示 `There are no items in this room.`；当玩家背包为空时，会显示 `Your inventory is empty.`。即使其中一部分为空，程序仍会显示对应的总重量。该命令由 ItemsHandler 负责处理，只读取房间和背包信息，不会改变物品状态。

### 6.14 魔法饼干与食用功能（eat）

在初始房间中新增名为 cookie 的魔法饼干。玩家需要先使用 take cookie 将饼干拾取到背包，再使用 eat cookie 食用。成功食用后，饼干会从背包中移除，玩家的最大负重增加 1.0，即从初始的 1.0 增加到 2.0。

eat 命令通过 EatHandler 调用 Game 中的食用逻辑。程序会检查参数和背包物品：没有携带饼干时不能食用；饼干被食用后会从背包移除，因此不能重复食用；普通物品（例如 map）不能通过 eat 命令食用。Player 新增 increaseMaxWeight(double) 方法，并对增加值进行合法性检查，要求增加值必须是有限的正数。

### 6.15 功能测试与验证

针对新增功能进行了手动测试和自动化测试。

- 高级 back：连续执行多次 back，能够逐层返回之前访问过的房间。
- 随机传送：输入 go north 后，能够自动传送到五个普通房间之一。
- 传送后返回：随机传送完成后执行 back，能够返回传送前的房间。
- 自动化测试：GameTest 验证随机传送目的地、传送后返回原房间，以及执行 drop all 后背包清空、物品返回当前房间。
- Player 测试：PlayerTest 验证玩家初始化、指定姓名的保存和获取、负重范围内拾取、超重拒绝、丢弃后重量减少、拒绝重复拾取，以及最大负重增加和非法增加值检查。
- ItemsHandler 测试：ItemsHandlerTest 先将 cookie 拾取到玩家背包，再验证 items 命令能够分别显示房间中剩余的 map 和背包中的 cookie，并检查房间总重量与背包总重量，同时验证执行后游戏不会退出。
- EatHandler 测试：EatHandlerTest 验证成功食用饼干后饼干从背包移除、最大负重增加，以及不能重复食用饼干。
- 负重交互测试：通过控制台验证玩家携带重量为 0.8 时，继续拾取重量为 0.4 的 notebook 会被拒绝；丢弃 key 后，背包重量由 0.8 降至 0.6，且 key 重新出现在房间中。
- 全部丢弃交互测试：通过控制台执行 take cookie、take map 和 drop all，确认两件物品均返回当前房间，背包清空且总重量恢复为 0.0。
- 玩家姓名测试：通过指定姓名创建 Player 对象，验证 getName() 能够正确返回姓名。

最终运行全部测试，33 项测试全部通过，说明新增功能能够正常运行，且未影响已有功能。

## 七、测试与验证

### 7.1 测试环境

- 测试框架：JUnit 5
- 开发工具：IntelliJ IDEA
- 运行环境：JDK 24.0.2

### 7.2 单元测试

本项目共编写了八个测试类，使用 JUnit 5 对核心类、命令处理逻辑、游戏扩展和玩家状态管理进行测试。

**CommandTest：**

测试 Command 类的基本功能，包括：

- 获取命令名称。
- 获取第二个参数。
- 判断命令是否未知。
- 判断命令是否包含第二个参数。
- 验证空字符串和空格命令词会被拒绝。

**ItemTest：**

测试 Item 类的物品创建和参数校验，包括：

- 正常创建物品并验证属性。
- 验证空物品名称会被拒绝。
- 验证 null 描述会被拒绝。
- 验证负数重量会被拒绝。
- 验证 NaN 和无穷大重量会被拒绝。

**RoomTest：**

测试 Room 类的房间物品管理功能，包括：

- 添加并查找物品。
- 移除物品。
- 验证 getItems() 返回集合副本。
- 验证空房间的物品描述。

**CommandHandlerTest：**

测试命令处理器的主要功能，包括：

- 测试 TakeHandler 能否正确拾取物品。
- 测试 DropHandler 能否正确丢弃指定物品。
- 测试 take 命令缺少参数时的提示。
- 测试 QuitHandler 能否正确结束游戏。
- 测试 quit 命令带有多余参数时的处理结果。

**GameTest：**

测试游戏扩展中的随机传送和物品丢弃功能，包括：

- 验证进入传送房间后，玩家会被传送到五个普通房间之一。
- 验证随机传送后执行 back，能够返回传送前的房间。
- 验证玩家拾取 cookie 和 map 后执行 drop all，背包能够清空，两件物品均重新出现在当前房间。

**PlayerTest：**

测试 Player 类的玩家状态和背包管理功能，包括：

- 验证玩家对象能够正确初始化。
- 验证指定姓名能够正确保存和获取。
- 验证在最大负重范围内可以正常拾取物品。
- 验证超过最大负重时拒绝拾取，且背包重量和物品数量不变。
- 验证丢弃物品后背包总重量减少。
- 验证同一物品不能被重复加入背包。
- 验证最大负重能够正常增加。
- 验证零和负数等非法增加值会被拒绝。

**ItemsHandlerTest：**

测试 items 命令同时显示房间物品和玩家背包物品的功能，包括：

- 将 cookie 从房间拾取到玩家背包。
- 验证房间物品列表中仍包含 map，且不再包含已拾取的 cookie。
- 验证背包物品列表中包含 cookie。
- 验证房间总重量为 0.1，背包总重量为 0.1。
- 验证执行命令后游戏不会退出。

**EatHandlerTest：**

测试 eat 命令的魔法饼干食用功能，包括：

- 验证成功食用 cookie 后，饼干从背包中移除。
- 验证食用 cookie 后最大负重增加到 2.0。
- 验证饼干不能被重复食用。

### 7.3 测试结果

本项目共包含八个单元测试类，合计 33 项测试。

| 测试类 | 测试数量 | 测试结果 |
|---|---:|---|
| CommandTest | 5 | 全部通过 |
| ItemTest | 5 | 全部通过 |
| RoomTest | 4 | 全部通过 |
| CommandHandlerTest | 5 | 全部通过 |
| GameTest | 3 | 全部通过 |
| PlayerTest | 8 | 全部通过 |
| ItemsHandlerTest | 1 | 全部通过 |
| EatHandlerTest | 2 | 全部通过 |
| **合计** | **33** | **全部通过** |

在 IntelliJ IDEA 中运行整个 test 测试目录，33 项测试全部通过，测试进程正常结束。

PlayerTest 具体验证玩家初始化、姓名管理、正常拾取、超重拒绝、丢弃后重量变化和重复拾取检查。GameTest 验证随机传送目的地、传送后返回原房间，以及全部丢弃功能。测试结果表明，现有测试覆盖的命令数据处理、物品参数校验、房间物品管理、部分命令处理器、随机传送、玩家负重管理、房间物品列表显示、魔法饼干食用和全部丢弃等功能均能够正常工作。

需要说明的是，当前单元测试主要覆盖上述测试类中列出的功能，并不代表所有命令处理器和所有异常场景都已经实现了独立的单元测试。

### 7.4 游戏交互测试

除单元测试外，还对游戏进行了实际控制台交互测试。

已实际验证的测试内容包括：

1. 使用 help 查看命令列表。
2. 使用 look 查看当前房间。
3. 使用 go east 进入其他房间。
4. 使用 back 返回上一个房间。
5. 使用 take map 拾取地图。
6. 使用 inventory 查看背包。
7. 使用 examine map 查看地图详情。
8. 使用 use map 使用地图。
9. 使用 drop map 丢弃地图。
10. 再次使用 look，确认地图已经返回当前房间。
11. 拾取 map、book 和 key，确认背包重量累计为 0.8/1.0。
12. 尝试拾取 notebook，确认超过最大负重后程序拒绝拾取且背包重量不变。
13. 使用 drop key 丢弃物品，确认背包重量降至 0.6/1.0，且 key 重新出现在当前房间。
14. 使用 items 查看房间和背包物品，确认两部分分别显示物品名称、描述、单项重量及各自总重量；拾取 cookie 后再次执行 items，确认房间总重量从 0.2 变为 0.1，背包总重量从 0.0 变为 0.1。
15. 拾取 cookie 后使用 eat cookie，确认饼干从背包移除且最大负重增加到 2.0。
16. 再次执行 eat cookie，确认系统拒绝重复食用。
17. 执行 eat map，确认普通物品不能被食用。
18. 使用 take cookie 和 take map 拾取两件物品，再执行 drop all，确认两件物品均返回当前房间，背包清空且总重量恢复为 0.0。

以上交互测试均正常通过。特别是对 items 和 drop all 命令进行了实际验证：执行 drop all 前，玩家背包中包含 cookie 和 map，总重量为 0.2；执行命令后，两个物品均重新出现在房间中，背包变为空，当前重量恢复为 0.0/1.0。说明物品转移及背包重量统计正确。

房间移动、历史返回、物品交互和负重限制等主要功能也能够正常运行。

## 八、实验总结

通过本次实验，我进一步理解了面向对象程序设计中的类职责划分、封装、内聚、耦合和模块化设计等概念。

在分析原有代码的过程中，我发现 Game 类中的命令处理逻辑过于集中，随着命令数量增加，processCommand() 方法会不断膨胀。

针对这一问题，本项目引入 CommandHandler 接口和具体命令处理器，并使用 Map 实现命令分派，使不同命令的执行逻辑能够独立组织，提高了代码的可维护性和扩展性。

此外，通过提取公共物品查找方法、改进集合封装、增加构造方法参数校验和优化字符串拼接，进一步改善了部分代码结构。

在功能方面，项目增加了房间历史记录和物品交互功能，使游戏具有更加丰富的操作方式。

通过新增 Player 类，将玩家姓名、位置、背包和负重管理独立出来，并结合 take、drop、drop all 和 inventory 命令实现了较完整的物品负重管理流程。此外，新增 items 命令便于查看房间和背包物品，新增魔法饼干和 eat 命令，使玩家能够通过食用饼干提升最大负重，并对重复食用和普通物品误食进行了限制。

通过 Javadoc 注释、UML 类图和 JUnit 测试，也加深了对软件开发规范和代码质量管理的理解。

本次实验让我认识到，程序设计不仅要关注功能能否正常运行，还需要关注代码结构是否清晰，以及后续修改和扩展是否方便。良好的软件设计应当使代码更容易理解、测试和维护。