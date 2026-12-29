# TorosamyCore

Torosamy 系列 Paper 插件共用的**基础库插件**：脚本引擎、物品生成、GUI 菜单、玩家请求、传送任务、配置框架与 PlaceholderAPI 占位符。

> 它本身不提供玩法内容。装到服务器上后不会新增任何玩法指令，需要配合基于它的插件使用（如 TorosamyEssential、TorosamyMarry、TorosamyGame）。

## 功能特性

| 模块 | 说明 |
| --- | --- |
| 配置框架 | 用普通 Java 字段描述配置，反射自动读写 YAML；缺失键用 jar 内默认值补齐，类型写错时保留默认值并在后台告警 |
| 脚本引擎 | 一行一条脚本，支持消息 / 标题 / 音效 / 玩家指令 / 控制台指令 / 条件判断 / 物品消耗等，支持 deny 分支与嵌套上限 |
| 物品生成 | 用 YAML 描述物品：名称、描述、附魔、旗标、自定义模型、工具与消耗属性、NBT 等 |
| GUI 菜单 | `MenuHolder` + `MenuItemOption` + `MenuListener`，支持填充槽、左右键脚本、deny 脚本、关闭回调 |
| 请求系统 | `BaseRequest` + `RequestManager`：按「请求类型 + 发送者 + 接收者」管理请求，支持多目标、反向请求、超时与接受 / 拒绝 / 取消回调 |
| 传送任务 | `TeleportTask`：倒计时、移动取消、目标世界未加载保护、可配置绕过权限 |
| 占位符 | 通过 PlaceholderAPI 提供 `randomnumber`、`nearby`、`timeoperate`、`handitem` 四个扩展 |
| 工具方法 | 分页计算、附近实体查询、自定义物品判定、Location / ItemStack 与 YAML 的互转 |

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（`api-version` 为 1.13） |
| 前置插件 | PlaceholderAPI（必需） |
| Java | 25（父 POM `maven.compiler.release`） |

## 安装

1. 先把 PlaceholderAPI 与本插件放入 `plugins/`。
2. 启动服务器，生成 `plugins/TorosamyCore/config.yml` 与 `lang.yml`。
3. 再安装依赖它的插件（它们会在 `plugin.yml` 里 `depend: TorosamyCore`）。

## 指令与权限

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/core reload` | 重载 `config.yml` 与 `lang.yml` | `torosamycore.admin` |
| `/core color <文本>` | 按 `&` 颜色代码格式化后以 `#` 形式输出，便于调试颜色 | `torosamycore.admin` |

## config.yml

| 配置项 | 说明 |
| --- | --- |
| `correct-command` | 指令语法错误时的提示，`{command}` 为正确语法 |
| `lack-permission` | 缺少权限时的提示，`{permission}` 为所需权限 |
| `command-sender-error` | 执行者类型不符时的提示，`{type}` 为所需类型 |
| `player-type` / `admin-type` / `unknown-type` | 上面 `{type}` 的取值文案 |
| `reload-message` | `/core reload` 的提示 |
| `script-max-depth` | 脚本嵌套最大深度，超过后终止并提示 |
| `script-max-depth-message` | 超过嵌套深度的后台提示 |
| `script-chain-break-message` | 某行脚本无法解析时的后台提示（留空则不输出） |
| `menu-default-item` | 菜单填充物品（一个物品配置节，见「物品生成」） |
| `item-attribute-keys` | **物品配置字段名映射**：改这里会同时改变所有插件的物品 YAML 字段名，非必要不要动 |
| `teleport-task-move` | 传送倒计时期间移动导致取消的提示 |
| `teleport-task-big-title` / `teleport-task-small-title` | 传送倒计时的标题，`%s` 为剩余秒数 |
| `teleport-task-unsafe` | 目标地点不可用（世界未加载等）时的提示 |
| `teleport-cooldown-bypass-permission` | 拥有该权限的玩家跳过传送倒计时，默认 `essentials.teleport.cooldown.bypass` |
| `timestamp-format` | 时间戳格式化模板，默认 `yyyy-MM-dd HH:mm:ss`（各插件的时间展示都走这里） |

## lang.yml

所有面向玩家 / 控制台的通用提示都集中在这里，支持 `&` 颜色代码。除上表对应文案外，主要就是上面列出的几条，各插件只需覆盖自己需要的部分。

## 脚本系统

一行一条脚本，格式为 `[标签] 参数`，按顺序执行。

| 标签 | 说明 |
| --- | --- |
| `[message] 文本` | 给执行者发送一条消息 |
| `[message_everyone]` / `[message_targets]` | 给所有人 / 指定玩家发送消息，支持 `other` / `self` 变量 |
| `[action_bar]` / `[action_bar_everyone]` / `[action_bar_targets]` | 发送 action bar |
| `[title] 大标题 小标题` / `[title_everyone]` / `[title_targets]` | 发送标题 |
| `[sound] block.note_block.pling` | 播放音效（找不到时回落到默认音效） |
| `[player] spawn` | 以玩家身份执行指令（不带 `/`） |
| `[op] say hi` | 以 OP 权限执行指令 |
| `[console] say hi` | 以控制台身份执行指令 |
| `[log] 文本` | 只输出到后台 |
| `[close]` | 关闭玩家当前打开的界面 |
| `[break]` | 中断后续脚本（视为成功） |
| `[delay] 20` | 延迟 20 tick 后继续执行剩余脚本；支持 `2s`（秒）或 `20t`（tick），裸数字按 tick 解析 |
| `[permission] some.permission` | 条件：玩家拥有该权限 |
| `[sneak]` | 条件：玩家正在潜行 |
| `[item] [take\|judge] DIAMOND 1` | 条件 / 消耗：背包内是否有（并扣除）指定原版物品 |
| `[custom_item] [take\|judge] key value 1` | 同上，但匹配 TorosamyCore 自定义物品的 NBT |
| `[number_compare\|denyKey] [>] 10 5` | 数值比较，失败时跳转 `denyKey` 对应的 deny 脚本 |
| `[string_compare\|denyKey] [equals] hello hello` | 字符串比较（`equals` / `contains` / `start_with`） |
| `[!permission] some.permission` | 条件取反：标签名前加 `!`，支持所有条件标签（如 `[!sneak]`、`[!number_compare\|denyKey] [>=] 10 5`） |

示例（写在任意插件的物品或菜单配置里）：

```yaml
rightScript:
  - "[message] &a你好"
  - "[sound] block.note_block.pling"
  - "[item] [take] DIAMOND 1"
  - "[player] spawn"
```

注意：

- 条件脚本不满足时会视为"不匹配"中断；`[number_compare]` / `[string_compare]` 失败会执行对应 deny 脚本。
- 条件标签支持在标签名前加 `!` 取反，例如 `[!permission]`、`[!sneak]`、`[!sprint]`、`[!fly]`、`[!item]`、`[!custom_item]`、`[!number_compare|denyKey]`、`[!string_compare|denyKey]`；动作标签加 `!` 会被视为解析失败并跳过。`[!item] [take] ...` / `[!custom_item] [take] ...` 只做反向判定，不会扣除物品。
- `[delay]` 之后的剩余脚本行会调度到延迟任务执行；`runScripts` 在调度成功后立即返回 `true`，延迟部分中的失败结果与 deny 脚本无法影响本次返回值。玩家在调度时或执行前离线会跳过剩余脚本；`player` 为 `null` 时照常调度。
- 嵌套调用受 `script-max-depth` 限制；解析失败的行会被跳过并在后台提示（`script-chain-break-message`）。

## 物品生成

一段 YAML 就是一个物品，交给 `TorosamyCoreAPI.generateItem(...)` 即可生成 `ItemStack`；反过来 `TorosamyCoreAPI.getConfig(itemStack)` 可以把物品转回 YAML。

```yaml
example-sword:
  material: DIAMOND_SWORD
  display: "&b示例剑"
  lore:
    - "&7第一行描述"
    - "&7第二行描述"
  amount: 1
  unbreakable: true
  enchantment:
    - "sharpness:5"
  item-flag-list:
    - HIDE_ATTRIBUTES
  custom-model-data: 1001
```

可用的字段（字段名对应 `item-attribute-keys`，默认值见下）：

| 字段 | 说明 |
| --- | --- |
| `material` / `amount` | 材质与数量 |
| `display` / `lore` | 名称与描述，支持 `&` 颜色；两者默认都不带斜体，需要斜体时写 `&o` |
| `enchantment` | 附魔列表，格式 `附魔:等级` |
| `item-flag-list` | ItemFlag 列表，如 `HIDE_ATTRIBUTES` |
| `unbreakable` / `durability` / `max-durability` | 不可破坏、当前耐久、最大耐久 |
| `custom-model-data` | 自定义模型数据 |
| `color` | 皮革 / 药水颜色 |
| `trim` / `horn-instrument` / `crossbow-loaded` | 盔甲纹饰、山羊角乐器、弩是否上膛 |
| `tool` | 工具组件（如 `mineable/pickaxe`） |
| `fire-resistant` / `glider` / `hide-enchantment-glint-override` | 对应原版组件 |
| `equip.namespace` / `equip.key` / `equip.slot` / `equip.fast-wear` | 可装备组件（自定义装备栏） |
| `consume.food` / `consume.saturation` / `consume.ignore-limit` / `consume.seconds` / `consume.animation` / `consume.sound` / `consume.particles` | 可消耗组件；设置任意 `consume.*` 字段都会自动补上 `consumable` 组件，使非食物材质也能食用。`consume.seconds` 缺省 `1.6`，`consume.animation` 缺省 `EAT`，`consume.sound` 缺省 `entity.generic.eat` |
| `play-animation` | 使用时的动画 |
| `nbt-int` / `nbt-string` | 写入自定义 NBT |
| `head-texture` / `head-owner` / `head-value` / `head-signature` | 生成玩家头颅：`head-texture` 填皮肤材质哈希或完整皮肤 URL；`head-owner` 按玩家名使用其皮肤；`head-value` + `head-signature` 使用完整 textures 属性。写了任一 `head-*` 字段且未写 `material` 时自动使用 `PLAYER_HEAD`；优先级为 `head-value` > `head-texture` > `head-owner`，支持 PlaceholderAPI 占位符 |

## GUI 菜单

- `MenuHolder`：菜单基类（`InventoryHolder`），构造时指定名称、标题、行数与是否填充；`menu-default-item` 就是填充物品。
- `MenuItemOption`：描述单个槽位，支持 `slot`、`leftScript` / `rightScript`（左 / 右键执行的脚本）、`denyScript`、`holder`（脚本里的变量替换）。
- `MenuListener`：统一处理点击与关闭，子类只需实现 `handleClick` / `handleCloseGUI`。

## 请求系统

`BaseRequest` 定义一次"请求"，`RequestManager` 负责存放、查找与超时清理，两者都可被各插件直接复用。

- 键为「请求类全名:发送者名:接收者名」（玩家名取自 `Player#getName()`），**同一对玩家、同一种请求只会保留一条**；同一发送者可以同时向多个玩家发请求，反向请求（A→B 与 B→A）默认也能共存；
- 请求类应声明为 `final`：键使用运行时类名，而接受 / 拒绝 / 取消用传入的 `Class` 反查，存在子类时会查不到；
- `sendRequest(request)` 等价于 `sendRequest(request, true, true)`；第二个参数 `duplicate` 控制同一条请求是否允许再次发送（`false` 时回调 `onDuplicateRequestRefused()`），第三个参数 `reverse` 控制是否允许反向请求（`false` 时回调 `onReverseRequestRefused()`）；
- 发送向自己会回调 `onSendSelf()` 并返回 `false`；
- 发送成功回调 `onSend()`；处理结果回调 `onAccept()`、`onDeny()`、`onManualCancel()`、`onAutoCancel()`；
- 接受 / 拒绝 / 取消统一为 `acceptRequest(接收者名, 发送者名, 类型)`、`denyRequest(接收者名, 发送者名, 类型)`、`cancelRequest(接收者名, 发送者名, 类型)`；
- 清理：`clearByName(玩家名)` 清掉该玩家相关的全部请求；`clearByName(玩家A, 玩家B, 类型)` 只清这一对玩家的双向请求；`clearByName(玩家名, 类型)` 清掉该玩家在该类型下的全部请求；
- `RequestManager.start()` 由 TorosamyCore 在 `onEnable()` 调用，每 20 tick 清理一次过期请求并回调 `onAutoCancel()`；
- 玩家退出时会自动清理其相关请求（`RequestCancelListener`）。

## 传送任务

`TeleportTask.startTask(倒计时秒数, 玩家, 绕过权限, 目标位置)`（绕过权限可为 `null`）：

- 目标世界未加载时直接失败并返回 `false`，文案可通过 `TeleportTask.getUnsafeMessage()` 获取；
- 倒计时期间显示标题与音效，玩家移动则取消（`isPlayerStill`）；
- 玩家拥有传入的绕过权限时跳过倒计时、立即传送；
- 同一玩家重复发起会取消上一个任务。

## PlaceholderAPI 占位符

| 占位符 | 说明 |
| --- | --- |
| `%randomnumber_<最大值>%` | 0 ~ 最大值（含）之间的随机整数 |
| `%randomnumber_<最小值>_<最大值>%` | 指定区间内的随机整数 |
| `%nearby_near_<半径>%` / `%nearby_far_<半径>%` | 附近最近 / 最远的其他玩家（不含自己，默认排除 OP） |
| `%nearby_near_<半径>_contain-op%` / `%nearby_far_<半径>_contain-op%` | 同上，但把 OP（管理员）也算进候选玩家 |
| `%timeoperate_year%`、`%timeoperate_month%`、`%timeoperate_date%`、`%timeoperate_hour%`、`%timeoperate_minute%`、`%timeoperate_second%` | 服务器当前时间各部分 |
| `%timeoperate_full%` / `%timeoperate_full_cn%` / `%timeoperate_date_cn%` / `%timeoperate_time_cn%` | 组合格式 |
| `%timeoperate_day%` / `%timeoperate_day_short%` / `%timeoperate_day_of_year%` / `%timeoperate_quarter%` / `%timeoperate_ampm%` | 星期、年内天数、季度、上下午 |
| `%timeoperate_timestamp%` / `%timeoperate_timestamp_seconds%` | 当前时间戳 |
| `%handitem_material%` / `%handitem_amount%` / `%handitem_display%` | 主手物品的材质、数量、显示名 |
| `%handitem_custom_model_data%` | 主手物品的自定义模型数据 |
| `%handitem_nbt_int_<键>%` / `%handitem_nbt_string_<键>%` | 主手物品的自定义 NBT |

## 给插件开发者

Maven 依赖（版本随各插件的父 POM，当前为 `3.3.0`）：

```xml
<dependency>
    <groupId>net.torosamy</groupId>
    <artifactId>TorosamyCore</artifactId>
    <version>3.3.0</version>
    <scope>provided</scope>
</dependency>
```

常用 API（`net.torosamy.torosamyCore.api.TorosamyCoreAPI`）：

| 方法 | 用途 |
| --- | --- |
| `runScripts(player, scripts[, denyScripts[, holders]])` | 执行脚本，返回是否成功 |
| `generateItem(config[, player])` / `getConfig(itemStack)` | YAML ↔ ItemStack |
| `isCustomItem(itemStack)` / `getDisplayName(itemStack)` | 判断是否自定义物品 / 读取显示名 |
| `getConfig(location)` / `getLocation(section)` | Location ↔ YAML |
| `getTotalPage` / `getStartIndex` / `getEndIndex` | 分页计算 |
| `getNearbyEntity(player, radius, nearest, needPlayer, containOp)` | 查询附近实体 |
| `getSound(name)` / `playAnimation(player)` | 音效名解析、播放挥手动画 |
| `getConfigs(plugin, path)` | 批量读取目录下的 YAML |
| `isPlayerStill(current, start)` | 传送倒计时用的"是否原地未动"判断 |

## 常见问题

**Q：装了这个插件游戏里没有任何变化？**
正常。TorosamyCore 只是库，玩法由基于它的插件提供。

**Q：改了 `item-attribute-keys` 后老配置读不出来？**
这一节是物品 YAML 的字段名映射，改动会同步影响所有插件已写好的物品配置，建议保持默认。

**Q：配置文件写错类型会怎样？**
插件不会因此启动失败：能用就转换（如 `300` ↔ `"300"`、`"true"` ↔ `true`），转换不了则保留代码默认值并在控制台输出 `[配置] ... 的值类型不匹配` 告警。

**Q：`/core reload` 之后为什么时间格式没变？**
请确认修改的是 `config.yml` 的 `timestamp-format`，并且保存后执行的是 `/core reload`（不是重启其它插件）。

## License

[GPL-3.0 license](./LICENSE)
