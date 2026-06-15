# 可配置限额规则引擎

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5

---

**User**

实现“可配置限额规则引擎”，支持按用户等级、角色、交易类型、时间窗口动态限额，规则可热更新且具优先级冲突处理，命中后返回多语言错误码并落库命中明细，并提供规则冲突回放工具。

**Assistant**

项目已经有了一个规则引擎包结构。我来读取所有现有源文件，以了解当前状态。

现在我来阅读所有现有的规则引擎源文件，以了解当前实现：

现在让我来读取应用程序配置和现有服务的集成点：

现在我对代码库有了全面的了解。让我来制定一个详细的实施计划。

**任务 1：为 `User` 实体添加 `userLevel` 字段 + `DB` 迁移**

首先，我将 `userLevel` 添加到 `User` 实体，以便规则引擎可以根据用户的等级进行匹配：

现在创建V7数据库迁移：

**任务 2: 多语言消息文件和规则引擎错误键**

首先，将规则引擎的消息键添加到英文消息文件中：

现在创建中文消息文件：

**任务3：为规则引擎异常添加异常处理器，并返回结构化的多语言错误响应**

首先，我将创建一个专用的 `LimitRuleViolationResponse` DTO，用于结构化的多语言错误返回：

现在为 `LimitRuleViolationException` 添加 `errorCode` 字段到 `ErrorResponse`，并更新 `GlobalExceptionHandler`:

现在更新 `GlobalExceptionHandler` 以处理规则引擎异常：

现在，在通用的 `Exception` 处理器之前添加异常处理器方法：

**任务4：将 `LimitCheckEngineService` 集成到 `WalletService` 中**

现在我需要将限额检查集成到钱包操作中。我还需要阅读 `TransactionRequest` 和 `Wallet` 实体，以了解有哪些可用数据：

现在我来将限额检查引擎集成到 WalletService 中：

现在将限额检查逻辑添加到 `transferFunds`、`addFunds` 和 `withdrawFunds` 中：

现在将辅助方法添加到 `WalletService` 的底部：

我需要检查 `Role` 实体，以确认 `getName()` 字段：

`Role` 实体使用的是 `type` 而不是 `name`。让我来修复：

**任务 5：将规则引擎配置添加到 application.yml 中，并增强 RuleCacheManager，使其支持 Spring ApplicationEvent 热更新**

首先，添加规则引擎配置：

现在，创建 Spring ApplicationEvent 机制，用于规则热更新。首先，是事件类：

现在增强 `LimitRuleService` 以发布事件：

现在添加事件发布到创建、更新、删除、激活、停用方法：

现在在 `RuleCacheManager` 中添加一个事件监听器：

**任务6：添加 RuleConflictLog 查询端点 + RuleConflictLogService**

我需要添加分页查询方法到 `RuleConflictLogRepository`，因为现有的 `findByRule1IdOrRule2IdOrderByCreatedAtDesc` 返回的是一个 `List`，而不是 `Page`。

现在更新 `RuleReplayController` 以添加冲突日志查询端点：

**任务7：增强 `LimitCheckEngineService`**，使其在 `RuleHitDetail` 上正确设置 `transactionId` 并修复 `currentUsed` 更新流程

`recordSuccess` 方法存在两个问题：
1. `saveHitDetail` 没有设置 `transactionId` 字段
2. `updateRuleCurrentUsed` 在实体上调用了 `setCurrentUsed`，但没有保存实体

让我来修复这两个问题：

现在，修复 `recordSuccess` 和 `saveHitDetail` 方法以处理 `transactionId`：

现在更新 `saveHitDetail` 以接受 `transactionId`，并修复违规调用的位置：

现在修复 `updateRuleCurrentUsed`，使其实际持久化更改：

**任务8：添加规则引擎 `MessageKeys` 常量**

**任务9：构建项目并验证编译**

mvnw 脚本存在 Windows 行结束符问题。我将直接使用系统 Maven：

存在两个编译错误。让我来修复它们：

1. `RuleConflictResolver.java` - 变量 `log` 与 `RuleConflictLog` 类型冲突（与 `@Slf4j` 的日志变量同名）
2. `LimitRuleRepository` - `findByIsActiveTrueAndStatus` 需要一个 `Pageable` 变体

问题是局部变量 `log` 遮蔽了 `@Slf4j` 的 `log` 字段。修复方案：重命名局部变量。

现在修复 `LimitRuleRepository` - 需要为 `findByIsActiveTrueAndStatus` 添加一个 `Pageable` 变体：

现在重新编译：

构建成功（退出代码 0，无错误）。让我再通过运行测试来验证一下：

编译和测试编译都成功了。让我更新待办事项列表：

所有任务完成。以下是实现的完整总结：

---

## 可配置限额规则引擎 - 实现总结

### 架构概览

项目已有的 `ruleengine` 包提供了核心骨架，我在此基础上完成了**多语言错误码、交易集成、热更新事件驱动、冲突日志查询**等关键缺失功能。编译验证通过。

### 新增/修改文件清单

#### 1. User 实体 + 用户等级（动态限额维度）
- **[User.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/domain/entity/User.java#L46-L48)** — 新增 `userLevel` 字段（`UserLevel` 枚举：BRONZE/SILVER/GOLD/PLATINUM/DIAMOND），使规则引擎可按用户等级匹配
- **[V7__add_user_level.sql](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/resources/db/migration/V7__add_user_level.sql)** — Flyway 迁移，为 `user` 表添加 `user_level` 列

#### 2. 多语言错误码（中/英/法三语）
- **[messages.properties](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/resources/messages.properties#L63-L77)** — 新增规则引擎错误/信息 key（`error.limit.rule.violation.*`、`info.limit.rule.*`）
- **[messages_zh.properties](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/resources/messages_zh.properties)** — 中文翻译（"限额规则违规"、"日交易金额超限"等）
- **[messages_fr.properties](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/resources/messages_fr.properties)** — 法语翻译

#### 3. 全局异常处理 + 结构化错误码返回
- **[GlobalExceptionHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/exception/GlobalExceptionHandler.java#L139-L161)** — 新增两个异常处理器：
  - `LimitRuleViolationException` → HTTP 429，返回 `errorCode` + 本地化 `message`
  - `RuleConflictException` → HTTP 409，返回 `conflictType` + 冲突原因
- **[ErrorResponse.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/exception/ErrorResponse.java#L21)** — 新增 `errorCode` 字段，前端可根据此 key 做 i18n 映射
- **[LimitRuleViolationResponse.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/dto/response/LimitRuleViolationResponse.java)** — 结构化违规响应 DTO

#### 4. 交易限额集成（核心业务集成）
- **[WalletService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/service/WalletService.java#L259-L287)** — `transferFunds`/`addFunds`/`withdrawFunds` 三大资金操作接入限额检查：
  - 交易前调用 `checkLimitRules()` → 匹配规则、解析冲突、检查限额
  - 交易后调用 `recordLimitSuccess()` → 落库命中明细、更新 currentUsed
  - 从 User 实体自动提取 `userLevel`、`roleType`、`transactionTypeId` 构建 `LimitCheckRequest`

#### 5. 规则热更新事件驱动
- **[RuleUpdatedEvent.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/RuleUpdatedEvent.java)** — Spring ApplicationEvent，携带 `ruleId` + `action`（CREATE/UPDATE/DELETE/ACTIVATE/DEACTIVATE）
- **[LimitRuleService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/LimitRuleService.java#L82)** — 每次 CRUD 操作后发布 `RuleUpdatedEvent`
- **[RuleCacheManager.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/RuleCacheManager.java#L76-L85)** — `@EventListener` 监听事件，按 action 类型精准刷新缓存
- **[application.yml](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/resources/application.yml#L76-L80)** — 新增 `rule.engine.cache.refresh.ms: 30000` 配置

#### 6. 冲突日志查询 + 回放工具增强
- **[RuleConflictLogService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/RuleConflictLogService.java)** — 冲突日志查询服务，自动关联规则名称
- **[RuleReplayController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/controller/RuleReplayController.java#L41-L52)** — 新增两个冲突日志端点：
  - `GET /api/v1/rule-replay/conflicts` — 分页查询所有冲突日志
  - `GET /api/v1/rule-replay/conflicts/rule/{ruleId}` — 按规则 ID 查询冲突日志

#### 7. 修复已有 Bug
- **[RuleConflictResolver.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/RuleConflictResolver.java#L119)** — 修复局部变量 `log` 遮蔽 `@Slf4j` 日志的编译错误
- **[LimitRuleRepository.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/repository/LimitRuleRepository.java#L20)** — 新增 `findByIsActiveTrueAndStatus(status, pageable)` 重载
- **[LimitCheckEngineService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/service/LimitCheckEngineService.java#L161-L189)** — `saveHitDetail` 新增 `transactionId` 参数；`updateRuleCurrentUsed` 现在持久化到数据库
- **[RuleConflictLogRepository.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/ruleengine/repository/RuleConflictLogRepository.java#L17)** — 修复 `findByRule1IdOrRule2IdOrderByCreatedAtDesc` 返回 `Page` 而非 `List`

#### 8. MessageKeys 常量
- **[MessageKeys.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-5/backend/src/main/java/com/github/yildizmy/common/MessageKeys.java#L47-L61)** — 新增 16 个规则引擎相关的 message key 常量

### 核心工作流

```
交易请求 → WalletService
  ├─ checkLimitRules() → LimitCheckEngineService.checkLimits()
  │   ├─ 从 RuleCacheManager 获取活跃规则（热更新缓存）
  │   ├─ 按 userLevel/roleType/transactionType 匹配候选规则
  │   ├─ RuleConflictResolver 解析优先级冲突（特异度 > 优先级 > ID）
  │   └─ 检查限额 → 违规则抛 LimitRuleViolationException（含 errorCode）
  ├─ 执行交易
  └─ recordLimitSuccess() → 落库 RuleHitDetail + 更新 LimitRule.currentUsed
```

**多语言错误码**：前端发送 `Accept-Language: zh` 即可获取中文错误消息，`errorCode` 字段始终返回用于程序化处理的 key。

---

