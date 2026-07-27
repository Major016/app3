# SSE 流式超时异常修复记录

**日期**: 2026-03-05  
**问题编号**: BUG-001  
**严重程度**: 高  
**状态**: 调查中

---

## 📋 问题描述

### 现象

流式请求在 **2 秒多就完成并推送 [DONE]**，但 **5 秒后仍然抛出超时异常**：

```
2026-03-05 11:08:00.482 ERROR AsyncRequestTimeoutException: null
    at org.springframework.web.context.request.async.TimeoutDeferredResultProcessingInterceptor.handleTimeout

2026-03-05 11:08:00.489 WARN  HttpMessageNotWritableException: 
    No converter for [class cn.caijiajia.framework.global.ErrorResponse] 
    with preset Content-Type 'text/event-stream;charset=UTF-8'
```

客户端最终收到错误响应：
```json
[{"error": {"code": "internal_server_error", "message": "系统忙不过来啦，稍等一下"}}]
```

### 核心矛盾

- ✅ 流在 2 秒内完成
- ✅ [DONE] 已推送
- ❌ 5 秒后仍然超时
- ❌ 异常被全局处理器捕获，但无法写入 JSON（响应头已是 SSE）

---

## 🔍 问题分析

### 异常链条

```
1. Flux 流完成（2秒）
   ↓
2. 推送 [DONE] 标记
   ↓
3. ??? 关键点：emitter.complete() 是否被调用？
   ↓
4. 5 秒后 SseEmitter 超时
   ↓
5. 触发 AsyncRequestTimeoutException
   ↓
6. 全局异常处理器尝试返回 JSON ErrorResponse
   ↓
7. 响应头已设置为 text/event-stream，无法转换
   ↓
8. 抛出 HttpMessageNotWritableException
```

### 可能原因

#### 原因 1：emitter.complete() 未被调用（最可能）

```java
// ChatCompletionService.java:202-223
() -> {
    if (isEmitterCompleted.compareAndSet(false, true)) {
        emitter.send(SseEmitter.event().data("[DONE]"));
        emitter.complete();  // ← 这行是否真的执行了？
    }
}
```

**验证方法**：检查日志中是否有 "已主动关闭 SSE 连接"。

#### 原因 2：emitter.complete() 调用失败

可能抛出了异常，被 catch 吞掉：
```java
try {
    emitter.complete();
} catch (Exception e) {
    log.warn("关闭 SSE 连接时异常（可能已关闭）", e);  // ← 检查是否有这个日志
}
```

#### 原因 3：并发问题

多个线程同时操作 emitter，导致状态混乱。

#### 原因 4：Spring/Tomcat 异步处理 bug

complete() 调用了，但 AsyncContext 没有正确释放。

---

## 🛠️ 修复措施

### 阶段 1：增强调试日志（已完成）

在关键位置添加详细日志：

```java
// Flux onComplete 回调
() -> {
    log.info("[DEBUG] Flux onComplete 回调被触发，model={}", model);
    boolean casResult = isEmitterCompleted.compareAndSet(false, true);
    log.info("[DEBUG] CAS 结果={}, timeout={}, error={}", 
             casResult, isEmitterTimeout.get(), isEmitterError.get());
    
    if (casResult) {
        log.info("[DEBUG] 准备推送 [DONE]");
        emitter.send(SseEmitter.event().data("[DONE]"));
        log.info("✅ 已推送 [DONE] 结束标记");
        
        log.info("[DEBUG] 准备调用 emitter.complete()");
        emitter.complete();
        log.info("✅ 已主动关闭 SSE 连接（调用 emitter.complete() 成功）");
    }
    
    log.info("[DEBUG] Flux onComplete 回调执行完毕");
}

// onTimeout 回调
emitter.onTimeout(() -> {
    log.error("⚠️⚠️⚠️ SSE 连接超时！当前时间戳：{}", System.currentTimeMillis());
    log.error("[DEBUG] 超时时状态：completed={}, timeout={}, error={}",
              isEmitterCompleted.get(), isEmitterTimeout.get(), isEmitterError.get());
});
```

### 阶段 2：根据日志定位问题

#### 场景 A：看到 "已主动关闭 SSE 连接"，但仍然超时

```
2026-03-05 11:08:00.100 INFO  [DEBUG] Flux onComplete 回调被触发
2026-03-05 11:08:00.101 INFO  ✅ 已推送 [DONE] 结束标记
2026-03-05 11:08:00.102 INFO  [DEBUG] 准备调用 emitter.complete()
2026-03-05 11:08:00.103 INFO  ✅ 已主动关闭 SSE 连接
2026-03-05 11:08:05.482 ERROR ⚠️⚠️⚠️ SSE 连接超时！
```

**说明**：complete() 被调用了，但 Spring/Tomcat 没有正确处理。  
**解决方案**：检查 Spring 版本、Tomcat 配置、AsyncContext 相关配置。

#### 场景 B：没有看到 "已主动关闭 SSE 连接"

```
2026-03-05 11:08:00.100 INFO  [DEBUG] Flux onComplete 回调被触发
2026-03-05 11:08:00.101 INFO  ✅ 已推送 [DONE] 结束标记
2026-03-05 11:08:00.102 INFO  [DEBUG] 准备调用 emitter.complete()
(没有后续日志)
2026-03-05 11:08:05.482 ERROR ⚠️⚠️⚠️ SSE 连接超时！
```

**说明**：emitter.complete() 抛了异常。  
**解决方案**：检查异常日志 "❌ 关闭 SSE 连接时异常"。

#### 场景 C：根本没有看到 "[DEBUG] Flux onComplete 回调被触发"

**说明**：Flux 的 onComplete 回调根本没有执行。  
**解决方案**：检查 Flux 流是否正常完成，是否有异常。

---

## 📊 测试验证

### 测试命令

```bash
curl -N -X POST http://localhost:8080/openai/v1/chat/completions \
  -H "Authorization: Bearer sk-test_accessor_apikey123" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "robot-intention-001",
    "messages": [{"role": "user", "content": "你好"}],
    "stream": true
  }'
```

### 预期日志序列（正常情况）

```
INFO  [DEBUG] Flux onComplete 回调被触发，model=robot-intention-001
INFO  [DEBUG] CAS 结果=true, timeout=false, error=false
INFO  [DEBUG] 准备推送 [DONE]
INFO  ✅ 已推送 [DONE] 结束标记
INFO  [DEBUG] 准备调用 emitter.complete()
INFO  ✅ 已主动关闭 SSE 连接（调用 emitter.complete() 成功）
INFO  [DEBUG] 准备清理 Flux 订阅
INFO  [DEBUG] Flux onComplete 回调执行完毕
INFO  SSE 连接已关闭（complete() 触发），清理 Flux 订阅
```

### 异常日志序列（问题复现）

```
INFO  ✅ 已推送 [DONE] 结束标记
(5秒等待)
ERROR ⚠️⚠️⚠️ SSE 连接超时！当前时间戳：1709622005482
ERROR [DEBUG] 超时时状态：completed=true, timeout=false, error=false
ERROR AsyncRequestTimeoutException
WARN  HttpMessageNotWritableException
```

---

## 📝 后续跟进

- [ ] 收集用户提供的详细日志
- [ ] 根据日志判断具体属于哪种场景
- [ ] 实施针对性修复方案
- [ ] 回归测试验证修复效果
- [ ] 总结根本原因并更新文档

---

## 🔗 相关代码

- **ChatCompletionService.java**: handleStreamRequest() 方法（130-265行）
- **全局异常处理器**: GlobalControllerExceptionHandler
- **OpenAI 协议兼容**: ChatCompletionResp 构建逻辑

---

## 📚 参考资料

- Spring MVC SseEmitter 官方文档
- Tomcat AsyncContext 生命周期
- Project Reactor Flux 完成回调机制
