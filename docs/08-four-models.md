# 四模型说明

本文件补齐任务书第八节要求的四种模型。结构模型由 `01-architecture.md` 承担，此处只引用不重复；`02-behavior-spec.md` 管"行为语义"，本文件管"规则如何计算、运行时按什么顺序执行"。三条内容冲突时，任务书优先，其次 `02`，本文件只做展开。

## 0. 编写与验收归属

| 节 | 内容 | 主写 | 验收讲解 |
|---|---|---|---|
| §1 | 问题模型 | A | A |
| §2 | 计算模型①：Bean 获取 | A | A |
| §3 | 计算模型②：图书借阅 | C | C |
| §4.1、§4.2 | 执行模型：普通获取、依赖装配与失败 | A | A |
| §4.3 | 执行模型：AOP 与业务协作 | B（代理链）+ C（借阅协作） | B、C |
| §4.4 | 执行模型：关闭容器 | B | B |
| §5、§6 | 结构模型引用、模型与验证对应 | D 汇总 | D |

整合进 DOCX 时按上表分节拼接，署名与分工一致。

## 1. 问题模型：MiniSpring 替业务开发者消除哪些重复劳动

### 1.1 不用框架时会重复写什么

| 重复劳动 | 在业务代码里的样子 | 框架用什么消除 |
|---|---|---|
| 对象创建位置分散 | `VenueService` 里直接 `new EmailNoticeSender()` | 定义 + 通用反射创建（P01） |
| 依赖关系写死在构造调用里 | 换一个通知实现就要改业务类 | 构造器注入（ADR-002） |
| 想换实现就得改业务代码 | 邮件换短信要在 service 里动手 | 注册名 + `@Qualifier` + 接口边界 |
| 复用规则各写各的 | `static` 单例、或每次 `new` | `Scope` 策略（P02） |
| 资源释放靠人手 | 在 `main` 末尾手工调清理 | `@Init`/`@Destroy` + 逆序销毁 |
| 日志、耗时散落业务方法 | 每个方法前后手写计时 | JDK 代理 + 拦截器链（P04/P05） |
| 想统计获取次数 | 在工厂里加计数器 | 装饰器 `MetricsBeanFactory`（P06） |
| 调用方要自己拼多个子系统 | 先建 registry 再建 factory 再建 scope | 外观 `MiniApplicationContext`（P03） |

### 1.2 需求 → 机制 → 证据

| 需求 | 框架机制 | 关键接口/类 | 证据 |
|---|---|---|---|
| 创建事先未知的类型 | 按定义反射创建，core 不写死 demo 类 | `DefaultBeanFactory`、`BeanDefinition` | T01、T04 |
| 依赖按类型/名称装配 | 唯一 public 构造器 + `@Qualifier` | `ConstructorResolver` | T04–T06 |
| 单例复用、多例每次新建 | 作用域策略 | `Scope`、`SingletonScope`、`PrototypeScope` | T02、T03 |
| 创建后初始化、关闭时清理 | 生命周期回调 | `LifecycleManager` | T08 |
| 不改业务代码加日志与计时 | 接口代理 + 责任链 | `ProxyFactory`、`MethodInterceptor` | T09–T11 |
| 无侵入统计获取情况 | 同接口组合 | `MetricsBeanFactory`、`BeanAccessStats` | T12、T13 |
| 一个入口用完整个容器 | 外观 | `MiniApplicationContext` | T01、T14、T18 |

### 1.3 边界：什么归框架，什么归业务

判定标准只有一句：**去掉业务名词后仍然成立、且任何业务都能复用 → 框架；出现"借期/场地/回执/维修"这类业务词汇 → 业务。**

| 归 `minispring-core` | 归 `demo-*` |
|---|---|
| 定义、注册、查找、创建、注入 | 借阅规则、图书状态、场地登记流程 |
| 作用域、生命周期、代理、拦截器 | 学生/教师策略、事件与监听器、短信适配 |
| 统计（对 `getBean` 的计数） | 回执格式、通知内容、记录结构 |

因此 core 不能反向依赖 demo：一旦依赖，框架就被业务词汇绑定，换个业务就得改 core，模块图也会出现环。这条约束由 `minispring-core` 的 enforcer 规则强制校验。

## 2. 计算模型①：MiniSpring Bean 获取

### 2.1 输入与输出

输入：

- 容器状态 `state ∈ {NEW, RUNNING, CLOSED}`
- 定义表 `D: name → (beanClass, scopeType)`
- 单例缓存 `S: name → 对外对象`（可能是代理）
- 目标表 `T: name → 原始目标对象`（用于 `@Destroy`）
- 创建中集合 `C`（循环依赖检测）
- 请求：按名称 `name` 或按类型 `type`

输出：对外对象 `o`，或异常 `e`；同时可能修改 `S`、`T`、`C`。

### 2.2 规则表

| 编号 | 条件 | 结果 |
|---|---|---|
| R1 | `state = NEW` 或 `CLOSED` | 拒绝，抛 `ContainerClosedException`（未启动/已关闭） |
| R2 | 按名称查找，`name ∉ D` | 抛 `BeanNotFoundException`，消息含名称 |
| R3 | 按类型查找，候选 = `{d ∈ D | type.isAssignableFrom(d.beanClass)}`；候选为空 | 抛 `BeanNotFoundException`，消息含期望类型 |
| R3' | 候选数 > 1 且无 `@Qualifier` | 抛 `AmbiguousBeanException`，消息列出候选名 |
| R4 | `d.scope = SINGLETON` 且 `name ∈ S` | 直接返回 `S[name]`，不触发创建 |
| R5 | `name ∈ C` | 抛 `CircularDependencyException`，消息含完整路径 |
| R6 | 正常创建 | `C.add` → 解析构造器 → 递归解析参数 → 反射创建 → `@Init` → 按需代理 → `C.remove` |
| R7 | `SINGLETON` | 写 `T[name] = 原始目标`，`S[name] = 对外对象` |
| R7' | `PROTOTYPE` | 不写 `S`、不写 `T`，每次返回新对象 |
| R8 | 任一步抛异常 | `finally` 中 `C.remove(name)`；`S`、`T` 不得写入 |
| R9 | 计数 | 只在 Context 外部边界计一次；内部递归解析不计数 |

### 2.3 不变式

- I1：`totalRequests = successfulRequests + failedRequests`，任何时刻成立。
- I2：`name ∈ S` ⟹ `name ∈ T`；有对外对象必有原始目标，否则无法销毁。
- I3：一次请求结束后 `C` 回到请求前的状态；失败不得残留标记。
- I4：`S[name]` 存在后，同一容器的后续请求返回同一引用（含同一代理）。
- I5：未在 `D` 中登记的类型，不会因为出现在构造器参数里而被创建。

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
    if candidates empty: throw BeanNotFound(p.type)
    if candidates.size > 1: throw Ambiguous(candidates)
    return getBeanInternal(candidates[0])
```

### 2.5 两个易错点

- 递归解析依赖必须走内部路径，不能回头调 Context 的计数入口，否则 T13 的"递归不增加对外统计"会失败。
- `C.remove` 必须放在 `finally`：构造器抛异常、`@Init` 抛异常、代理创建失败都要复位，否则下一次请求会被误判成循环。

## 3. 计算模型②：图书借阅

### 3.1 输入与输出

输入：`borrowerId`、`borrowerType ∈ {STUDENT, TEACHER}`、`bookId`；图书当前状态；内存记录表。

输出：借阅记录（成功）或拒绝异常（失败）；图书状态、记录数、事件计数随结果变化。

### 3.2 借期规则（B01）

| 身份 | 借期 | 决定因素 |
|---|---|---|
| `STUDENT` | 14 天 | 仅由请求中的身份决定 |
| `TEACHER` | 30 天 | 仅由请求中的身份决定 |

借期与图书、与当前时间、与历史记录均无关；身份在枚举内取值，非法值在编译期就被排除。

### 3.3 状态转换表（B02、B04、B05）

| 当前状态 | 借阅 | 归还 | 状态变化 | 记录变化 | 事件 |
|---|---|---|---|---|---|
| `AVAILABLE` | 允许 | 拒绝 | → `BORROWED` | +1 | 发布 1 次 |
| `BORROWED` | 拒绝 | 允许 | → `AVAILABLE` | 0 | 不发布 |
| `MAINTENANCE` | 拒绝 | 拒绝 | 不变 | 0 | 不发布 |

### 3.4 不变式

- I1：图书状态始终是 `AVAILABLE`、`BORROWED`、`MAINTENANCE` 之一，不存在第四种中间态。
- I2：只允许表中声明的迁移，其余组合一律拒绝。
- I3：拒绝是原子的——状态、记录数、事件计数三者全部不变，不允许"状态改了但没记录"这类半完成。
- I4：`BorrowSucceededEvent` 只在 `AVAILABLE → BORROWED` 且记录已写入之后发布，每次成功恰好一次。
- I5：记录只增不减，记录数等于历史成功借阅次数。

### 3.5 伪代码

```text
borrow(borrowerId, type, bookId):
    book = store.find(bookId) or throw BookNotFound
    if not book.state.canBorrow():            # 由状态对象判断
        throw BorrowRejected(book.state)      # I3：不改任何数据
    days = policyRouter.select(type).loanDays()   # B01
    book.state = book.state.onBorrow()             # → BORROWED
    record = store.addRecord(borrowerId, bookId, days)  # B03
    publisher.publish(BorrowSucceeded(...))           # I4：仅成功路径
    return record

returnBook(borrowerId, bookId):
    book = store.find(bookId) or throw BookNotFound
    if not book.state.canReturn(): throw ReturnRejected(book.state)
    book.state = book.state.onReturn()        # → AVAILABLE
```

### 3.6 与执行模型的分工

本节只回答"满足什么条件得到什么结果、哪些状态会变"；至于这些判断由哪些对象按什么顺序执行、异常如何退出，见 §4.3。

## 4. 执行模型：四条路径

### 4.1 普通 Bean 获取

```text
Caller → MiniApplicationContext.getBean(X)     # 此处计一次外部请求
       → MetricsBeanFactory.getBean(X)         # 只加统计，不改语义
       → DefaultBeanFactory.getBean(X)
       → Registry 按名/按类型找 BeanDefinition
       → [SINGLETON 且已缓存] → 直接返回，结束
       → Scope.get(definition, creator)
       → 反射创建 + 递归装配依赖 + @Init
       → 需要增强则 ProxyFactory 生成接口代理
       → 写缓存（S/T）
       → 逐层返回
```

**再次获取的变化**：第二次外部 `getBean(X)` 仍然经过 Context，仍计一次请求，但会在 R4 命中缓存直接返回同一引用，不重新创建、不重复执行 `@Init`。这一点容易讲错——"统计的是请求次数，不是创建次数"。

### 4.2 依赖装配与失败退出

三步固定顺序：

1. 读定义中的实现类，取 `public` 构造器集合；恰好一个才继续，零个或多个立即失败。
2. 逐参数解析：先看 `@Qualifier`，无则按类型查候选；多候选报歧义。
3. 每个参数走内部获取路径递归创建；全部就绪后反射 `new`，再执行 `@Init`。

失败分类与退出行为：

| 失败点 | 异常 | 对缓存/标记的影响 |
|---|---|---|
| 构造器不是恰好一个 `public` | `InvalidBeanDefinitionException`（列出构造器） | 未进入 `C`，无副作用 |
| 依赖未注册 | `BeanNotFoundException`（含 bean 与参数类型） | `finally` 复位 `C`，不写 `S`、`T` |
| 多个同类型候选且无 `@Qualifier` | `AmbiguousBeanException`（列候选名） | 同上 |
| `@Qualifier` 名称存在但类型不兼容 | `InvalidBeanDefinitionException` | 同上 |
| `A → B → A` | `CircularDependencyException`（含完整路径） | 逐层 `finally` 复位，路径完整后整体不落缓存 |
| 构造器或 `@Init` 抛运行时异常 | `BeanCreationException`（携带 cause） | 同上 |
| 类标了 `@Monitored` 但无接口 | `ProxyCreationException` | 目标已创建但不入缓存，避免下次拿到未增强对象 |

共同要求：异常必须原样暴露根因（不吞、不转成 `null`），且失败对象不能进单例缓存。

### 4.3 AOP 与业务协作

一次场地登记（B 的代理链 + 业务骨架）：

```text
Caller.getBean(VenueOperations) → 返回缓存的代理
Caller.reserve("A-801","教学楼201","小林")
  → JDK Proxy.invoke
  → new ReflectiveMethodInvocation(target, method, args)
  → LoggingInterceptor: log-enter
    → TimingInterceptor: timer-start
      → target.reserve(...)                # 真实业务只执行一次
      → timer-end（finally）
    → log-exit（finally）
  → 返回回执
```

异常路径：target 抛运行时异常时，`timer-end` 与 `log-exit` 仍在 `finally` 中输出，随后原异常（拆掉 `InvocationTargetException` 后）向调用者传播。

一次图书借阅（C 的业务协作，同一代理机制下）：

```text
LibraryService.borrow(...)
  → AbstractBorrowWorkflow.execute(...)     # final，固定骨架：校验 → 执行 → 提交后
     → 校验：Book 委托 BookState 判断可否借         （§3.3）
     → 执行：BorrowPolicyRouter 选 Student/Teacher（§3.2）
             → 状态迁移 → 写 BorrowRecord
     → afterCommitted：BorrowWorkflow 覆盖，发布 BorrowSucceededEvent
  → BorrowEventPublisher 按注册顺序同步通知：
       NoticeListener → NoticeSender.send(...)（可能经 SmsNoticeAdapter → LegacySmsClient.pushText）
       AuditListener  → 记录审计
```

关键点：事件只在状态迁移与记录写入都成功后发布；单个监听器失败被记录后继续，审计不会因通知失败而丢失（ADR-005）。

### 4.4 关闭容器

```text
close():
    若 state == CLOSED: 直接返回            # 幂等，不重复销毁
    按"成功初始化完成顺序"的逆序遍历 T 中的 singleton 目标
    对每个目标反射调用 @Destroy:
        捕获异常 → 记录 bean 名称与异常 → 继续下一个
    清空 S 与 T
    state = CLOSED
    若上面有异常 → 全部清理完后汇总抛出
```

要点：

- 遍历的是 `T`（原始目标）而不是 `S`（可能是代理）；代理上没有业务回调方法。
- 顺序是"初始化完成顺序的逆序"，不是注册顺序，也不是字典序。
- 单个 `@Destroy` 抛异常不中断整体清理。
- `PROTOTYPE` 不进 `T`，容器不持有其引用，因此不自动销毁——强行持有等于泄漏，且其生命周期应归调用方。

## 5. 结构模型（引用）

结构模型见 `01-architecture.md` §2、§3 与图 1（模块依赖）、图 2（核心结构）。要点只有四条：模块依赖单向且 core 不反向依赖；Context 是唯一对外入口；Metrics 以同接口装饰 DefaultBeanFactory；Scope、Lifecycle、Proxy 由 Factory 编排，互不知道彼此。

## 6. 模型与验证的对应

| 规则 | 出处 | 自动化测试 | 断言点 |
|---|---|---|---|
| 循环依赖必须报完整路径并不留痕 | §2.2 R5、R8 | T07 | 异常消息含 `A → B → A`；随后的正常请求仍能创建 |
| 单例复用、初始化只一次 | §2.2 R4、R7 | T02 | 两次引用相同；构造与 `@Init` 各 1 次 |
| 统计只计外部请求 | §2.2 R9、§2.3 I1 | T12、T13 | 2 成功 + 1 失败 = 3；递归依赖不增加计数 |
| 借期由身份唯一决定 | §3.2 | T15 | 学生 14、教师 30 |
| 拒绝操作原子性 | §3.3、§3.4 I3 | T15 | 状态不变、记录数不变、事件 0 |
| 事件仅成功发布一次 | §3.4 I4 | T16 | 成功用例通知/审计各 1 次；失败用例各 0 次 |
| 代理链固定顺序与异常退出 | §4.3 | T09、T10 | 轨迹 `log-enter→timer-start→target→timer-end→log-exit`；异常仍走完两层 |
| 逆序销毁、异常继续 | §4.4 | T08 | 销毁顺序为初始化逆序；重复 `close` 不重复释放 |
| 短信适配只做接口转换 | §4.3 | T17 | `pushText` 调用 1 次；返回 `false` 抛 `NotificationException` |

至少两条关键规则（循环依赖、借期与状态原子性）都由上表的具体测试验证，不以"程序运行成功"替代证据。
