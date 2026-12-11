# ADR-007 计时轨迹保留固定事件名

- 状态：已采用（任务 B 本地实现）
- 日期：2026-12-07
- 关联：`02-behavior-spec` §6、T09、T10

## 决策

`TimingInterceptor` 用 `System.nanoTime()` 测量调用耗时。结束时调用 `TraceSink.log(String message, long elapsedNanos)`，事件名仍为 `timer-end`。新增重载提供默认实现，继续调用原有的 `log(String)`。已有记录型 sink 和 lambda 可继续按原契约接收固定事件名。需要耗时的 sink 可以覆写重载，`SystemLoggerTraceSink` 以纳秒输出。

## 取舍

直接拼接耗时会使 `timer-end` 文本随调用变化。通过重载传入数值，可分别断言事件顺序和耗时，并保留 `TraceSink` 的单抽象方法契约。
