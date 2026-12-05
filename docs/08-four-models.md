# 四模型说明

本文件补齐任务书第八节要求的四种模型。结构模型由 `01` 承担，此处只引用；`02` 管行为语义，本文件管“规则如何计算、运行时按什么顺序执行”。冲突时任务书 > `02` > 本文件。

## 0. 编写与验收归属

| 节 | 内容 | 主写 |
|---|---|---|
| §1 | 问题模型 | A |
| §2 | 计算模型①：Bean 获取 | A |
| §3 | 计算模型②：图书借阅 | C |
| §4.1、§4.2 | 执行模型：普通获取、依赖装配与失败 | A |
| §4.3 | 执行模型：AOP 与业务协作 | B + C |
| §4.4 | 执行模型：关闭容器 | B |
| §5、§6 | 结构模型引用、模型与验证对应 | D 汇总 |

## 1. 问题模型：MiniSpring 替业务开发者消除哪些重复劳动

| 重复劳动 | 业务代码里的样子 | 框架用什么消除 |
|---|---|---|
| 对象创建位置分散 | `VenueService` 里直接 `new EmailNoticeSender()` | 定义 + 通用反射创建（P01） |
| 依赖关系写死在构造调用里 | 换通知实现就要改业务类 | 构造器注入（ADR-002） |
| 换实现就得改业务代码 | 邮件换短信要在 service 里动手 | 注册名 + `@Qualifier` + 接口边界 |
| 复用规则各写各的 | `static` 单例，或每次 `new` | `Scope` 策略（P02） |
| 资源释放靠人手 | 在 `main` 末尾手工清理 | `@Init`/`@Destroy` + 逆序销毁 |
| 日志与耗时散落业务方法 | 每个方法前后手写计时 | 代理 + 拦截器链（P04/P05） |
| 想统计获取次数 | 在工厂里加计数器 | 装饰器（P06） |
| 调用方要自己拼多个子系统 | 先建 registry 再建 factory 再建 scope | 外观（P03） |

需求到机制、到测试证据的对应见 `05` 总表，不在此重复。

**边界判定**：去掉业务名词后仍成立、任何业务都能复用 → 框架；出现“借期/场地/回执/维修”这类词 → 业务。因此 core 不能反向依赖 demo：一旦依赖，框架被业务词汇绑定，换业务就要改 core，模块图出现环。该约束由 enforcer 规则强制校验。

## 2. 计算模型①：MiniSpring Bean 获取

### 2.1 输入与输出

- 输入：容器状态 `state ∈ {NEW, RUNNING, CLOSED}`；定义表 `D: name → (beanClass, scopeType)`；单例缓存 `S: name → 对外对象`；目标表 `T: name → 原始目标`；创建中集合 `C`；请求（名称或类型）。
- 输出：对外对象 `o` 或异常 `e`；可能修改 `S`、`T`、`C`。

### 2.2 规则表

| 编号 | 条件 | 结果 |
|---|---|---|
| R1 | `state = NEW` 或 `CLOSED` | 拒绝，抛 `ContainerClosedException` |
| R2 | 按名称，`name ∉ D` | 抛 `BeanNotFoundException`，含名称 |
| R3 | 按类型，候选为空 | 抛 `BeanNotFoundException`，含期望类型 |
| R3' | 候选多于 1 且无 `@Qualifier` | 抛 `AmbiguousBeanException`，列候选名 |
| R4 | `SINGLETON` 且 `name ∈ S` | 直接返回 `S[name]`，不触发创建 |
| R5 | `name ∈ C` | 抛 `CircularDependencyException`，含完整路径 |
| R6 | 正常创建 | `C.add` → 解析构造器 → 递归解析参数 → 反射创建 → `@Init` → 按需代理 → `C.remove` |
| R7 | `SINGLETON` | 写 `T[name] = 原始目标`，`S[name] = 对外对象` |
| R7' | `PROTOTYPE` | 不写 `S`、不写 `T` |
| R8 | 任一步抛异常 | `finally` 中 `C.remove(name)`；不写 `S`、`T` |
| R9 | 计数 | 只在 Context 外部边界计一次；内部递归不计数 |

### 2.3 不变式

- I1：`totalRequests = successfulRequests + failedRequests`，任何时刻成立。
- I2：`name ∈ S` ⟹ `name ∈ T`，有对外对象必有原始目标，否则无法销毁。
- I3：一次请求结束后 `C` 回到请求前状态，失败不得残留标记。
- I4：`S[name]` 存在后，同容器后续请求返回同一引用（含同一代理）。
- I5：未登记的类型不会因为出现在构造器参数里而被创建。

### 2.4 伪代码

```text
getBean(name):
    require state == RUNNING                 # R1
    d = D[name] or throw BeanNotFound(name)  # R2
    if d.scope == SINGLETON and S has name:
        return S[name]                       # R4
    if name in C:
        throw Circular(path(C) + name)       # R5
    C.add(name)
    try:                                     # R6
        args = [resolve(p) for p in ctorParams(d)]
        target = reflectNew(d.beanClass, args)
        lifecycle.init(target)
        external = proxyFor(target) if needsMonitoring(d) else target
        if d.scope == SINGLETON:             # R7
            T[name] = target
            S[name] = external
        return external
    finally:                                 # R8
        C.remove(name)

resolve(p):
    if p has @Qualifier("q"):
        d = D[q] or throw BeanNotFound(q)
        require p.type.isAssignableFrom(d.beanClass) else throw InvalidBeanDefinition
        return getBeanInternal(d)            # 内部路径，不计数
    candidates = byType(p.type)
    if empty: throw BeanNotFound(p.type)
    if candidates.size > 1: throw Ambiguous(candidates)
    return getBeanInternal(candidates[0])
```

两个易错点：递归必须走内部路径，不能回头调 Context 计数入口（否则 T13 失败）；`C.remove` 必须在 `finally`，否则构造器或 `@Init` 抛异常后，下次请求会被误判成循环。

## 3. 计算模型②：图书借阅

### 3.1 输入与输出

输入：`borrowerId`、`borrowerType ∈ {STUDENT, TEACHER}`、`bookId`、图书当前状态、内存记录表。输出：借阅记录或拒绝异常；图书状态、记录数、事件计数随结果变化。

### 3.2 借期规则（B01）

| 身份 | 借期 | 决定因素 |
|---|---|---|
| `STUDENT` | 14 天 | 仅由请求中的身份决定 |
| `TEACHER` | 30 天 | 仅由请求中的身份决定 |

借期与图书、当前时间、历史记录无关；身份取值由枚举约束。

### 3.3 状态转换表（B02、B04、B05）

| 当前状态 | 借阅 | 归还 | 状态变化 | 记录变化 | 事件 |
|---|---|---|---|---|---|
| `AVAILABLE` | 允许 | 拒绝 | → `BORROWED` | +1 | 发布 1 次 |
| `BORROWED` | 拒绝 | 允许 | → `AVAILABLE` | 0 | 不发布 |
| `MAINTENANCE` | 拒绝 | 拒绝 | 不变 | 0 | 不发布 |

### 3.4 不变式

- I1：状态始终是三者之一，不存在第四种中间态。
- I2：只允许表中声明的迁移，其余一律拒绝。
- I3：拒绝是原子的——状态、记录数、事件计数全部不变，不允许半完成。
- I4：`BorrowSucceededEvent` 只在 `AVAILABLE → BORROWED` 且记录写入后发布，每次成功恰好一次。
- I5：记录只增不减，记录数等于历史成功借阅次数。

### 3.5 伪代码

```text
borrow(borrowerId, type, bookId):
    book = store.find(bookId) or throw BookNotFound
    if not book.state.canBorrow():            # 由状态对象判断
        throw BorrowRejected(book.state)      # I3：不改任何数据
    days = policyRouter.select(type).loanDays()   # B01
    book.state = book.state.onBorrow()             # → BORROWED
    record = store.addRecord(borrowerId, bookId, days)
    publisher.publish(BorrowSucceeded(...))        # I4：仅成功路径
    return record

returnBook(borrowerId, bookId):
    book = store.find(bookId) or throw BookNotFound
    if not book.state.canReturn(): throw ReturnRejected(book.state)
    book.state = book.state.onReturn()        # → AVAILABLE
```

本节只回答“满足什么条件得到什么结果”，谁按什么顺序执行、异常如何退出见 §4.3。

## 4. 执行模型：四条路径

### 4.1 普通 Bean 获取

```text
Caller → MiniApplicationContext.getBean(X)   # 此处计一次外部请求
       → MetricsBeanFactory.getBean(X)       # 只加统计，不改语义
       → DefaultBeanFactory.getBean(X)
       → Registry 按名/按类型找 BeanDefinition
       → [SINGLETON 且已缓存] → 直接返回
       → Scope.get(definition, creator)
       → 反射创建 + 递归装配 + @Init + 按需代理
       → 写缓存（S/T） → 逐层返回
```

再次获取：仍然经过 Context、仍计一次请求，但命中缓存直接返回同一引用，不重新创建、不重复 `@Init`。统计的是请求次数，不是创建次数。

### 4.2 依赖装配与失败退出

三步固定顺序：读实现类的 public 构造器（恰好一个）→ 逐参数解析（先 `@Qualifier`，无则按类型）→ 每个参数走内部路径递归创建，全部就绪后反射 `new`，再执行 `@Init`。

| 失败点 | 异常 | 对缓存/标记的影响 |
|---|---|---|
| 构造器不是恰好一个 public | `InvalidBeanDefinitionException`（列构造器） | 未进入 `C`，无副作用 |
| 依赖未注册 | `BeanNotFoundException`（含 bean 与参数类型） | `finally` 复位 `C`，不写 `S`、`T` |
| 多候选且无 `@Qualifier` | `AmbiguousBeanException`（列候选名） | 同上 |
| `@Qualifier` 名称存在但类型不兼容 | `InvalidBeanDefinitionException` | 同上 |
| `A → B → A` | `CircularDependencyException`（含完整路径） | 逐层复位，整体不落缓存 |
| 构造器或 `@Init` 抛运行时异常 | `BeanCreationException`（携带 cause） | 同上 |
| 标了 `@Monitored` 但无接口 | `ProxyCreationException` | 目标已创建但不入缓存，避免下次拿到未增强对象 |

共同要求：异常原样暴露根因（不吞、不转 `null`），失败对象不进单例缓存。

### 4.3 AOP 与业务协作

一次场地登记（代理链 + 业务骨架）：

```text
Caller.getBean(VenueOperations) → 返回缓存的代理
Caller.reserve("A-801","教学楼201","小林")
  → JDK Proxy.invoke
  → new ReflectiveMethodInvocation(target, method, args)
  → LoggingInterceptor: log-enter
    → TimingInterceptor: timer-start
      → target.reserve(...)              # 真实业务只执行一次
      → timer-end（finally）
    → log-exit（finally）
  → 返回回执
```

异常路径：target 抛运行时异常时，两层 `finally` 仍输出，随后原异常（拆掉 `InvocationTargetException` 后）向调用者传播。时序图见 `docs/diagrams/04-aop-sequence.puml`。

一次图书借阅（同一代理机制下的业务协作）：

```text
LibraryService.borrow(...)
  → AbstractBorrowWorkflow.execute(...)     # final：校验 → 执行 → 提交后
     → 校验：Book 委托 BookState 判断可否借          （§3.3）
     → 执行：BorrowPolicyRouter 选策略取借期        （§3.2）
             → 状态迁移 → 写 BorrowRecord
     → afterCommitted：BorrowWorkflow 覆盖，发布 BorrowSucceededEvent
  → BorrowEventPublisher 按注册顺序同步通知：
       NoticeListener → NoticeSender.send(...)（可经 SmsNoticeAdapter → pushText）
       AuditListener  → 记录审计
```

关键点：事件只在状态迁移与记录写入都成功后发布；单个监听器失败被记录后继续，审计不会因通知失败而丢失（ADR-005）。

### 4.4 关闭容器

```text
close():
    若 state == CLOSED: 直接返回            # 幂等
    按“成功初始化完成顺序”的逆序遍历 T 中的 singleton 目标
    对每个目标反射调用 @Destroy:
        捕获异常 → 记录 bean 名称与异常 → 继续下一个
    清空 S 与 T；state = CLOSED
    若有异常 → 全部清理完后汇总抛出
```

要点：遍历 `T`（原始目标）而非 `S`（可能是代理），代理上没有业务回调方法；顺序是初始化完成顺序的逆序，不是注册顺序；单个 `@Destroy` 抛异常不中断整体；`PROTOTYPE` 不进 `T`，容器不持有其引用，因此不自动销毁——强行持有等于泄漏，其生命周期归调用方。

## 5. 结构模型（引用）

见 `01` §2、§3 与图 1、图 2。要点四条：模块依赖单向且 core 不反向依赖；Context 是唯一对外入口；Metrics 以同接口装饰 DefaultBeanFactory；Scope、Lifecycle、Proxy 由 Factory 编排，互不知道彼此。

## 6. 模型与验证的对应

| 规则 | 出处 | 测试 | 断言点 |
|---|---|---|---|
| 循环依赖报完整路径且不留痕 | §2.2 R5、R8 | T07 | 消息含 `A → B → A`；后续正常请求仍能创建 |
| 单例复用、初始化只一次 | §2.2 R4、R7 | T02 | 两次引用相同；构造与 `@Init` 各 1 次 |
| 统计只计外部请求 | §2.2 R9、§2.3 I1 | T12、T13 | 2 成功 + 1 失败 = 3；递归不加计数 |
| 借期由身份唯一决定 | §3.2 | T15 | 学生 14、教师 30 |
| 拒绝操作原子性 | §3.3、§3.4 I3 | T15 | 状态、记录数不变，事件 0 |
| 事件仅成功发布一次 | §3.4 I4 | T16 | 成功通知/审计各 1 次；失败各 0 次 |
| 代理链固定顺序与异常退出 | §4.3 | T09、T10 | 五段轨迹；异常仍走完两层 |
| 逆序销毁、异常继续 | §4.4 | T08 | 销毁顺序为初始化逆序；重复 `close` 不重复释放 |
| 短信适配只做接口转换 | §4.3 | T17 | `pushText` 1 次；`false` 抛 `NotificationException` |

至少两条关键规则（循环依赖、借期与状态原子性）都由具体测试验证，不以“程序运行成功”替代证据。
