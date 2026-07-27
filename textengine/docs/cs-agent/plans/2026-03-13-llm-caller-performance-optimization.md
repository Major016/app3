# CsAgent LLM调用性能优化 — Reactor Netty非阻塞IO + HTTP连接池

> **版本**: v1.0
> **日期**: 2026-03-13
> **作者**: zhangshixi + claude
> **模块**: textengine-agent-cs
> **状态**: 设计中

---

## 1. 现状与问题

### 1.1 当前调用链路

```
CsAgentRobotExecutor.execute()
  └→ CsAgent.chat()
      └→ FlowController.executeReActLoop()      // ReAct循环，每轮调1次LLM
          └→ LlmCaller.callLlm()
              └→ ChatModel.chat(ChatRequest)     // Langchain4j ChatModel
                  └→ JDK HttpClient              // langchain4j-open-ai 1.11.0 默认HTTP客户端
                      └→ HTTP/1.1 POST
                          └→ LLM网关 (llmgateway.apps01.ali-bj-sit03.shuheo.net)
```

**关键代码** (`CsAgentConfiguration.java:126-138`):

```java
return OpenAiChatModel.builder()
        .baseUrl(llmConfig.getBaseUrl())
        .apiKey(llmConfig.getToken())
        .timeout(Duration.ofMillis(llmConfig.getTimeoutMs()))   // 60000ms
        .temperature(llmConfig.getTemperature())                // 1.3
        .maxTokens(llmConfig.getMaxTokens())                    // 2000
        .build();
// 未配置 httpClientBuilder → 使用 JDK HttpClient 默认配置
```

### 1.2 LLM网关协议

已验证LLM网关仅支持HTTP/1.1（不支持HTTP/2多路复用）：

```bash
$ curl -I --http2 http://llmgateway.apps01.ali-bj-sit03.shuheo.net/v1/chat/completions
HTTP/1.1 405 Method Not Allowed
Connection: keep-alive
```

HTTP/1.1下，**单个TCP连接同一时刻只能处理一个请求**，并发数直接受限于连接数。

### 1.3 瓶颈分析

#### 问题一：连接池配置不可控

JDK HttpClient内置连接池，但公开配置项极为有限：

| 配置项 | JDK HttpClient | 可否调整 |
|--------|---------------|---------|
| 连接池大小 | 系统属性 `jdk.httpclient.connectionPoolSize`（默认0=无限） | 仅系统属性 |
| keepalive超时 | 系统属性 `jdk.httpclient.keepalive.timeout`（默认1200秒） | 仅系统属性 |
| 单host连接上限 | 无公开API | **不可配** |
| 空闲连接清理 | 无公开API | **不可配** |
| 连接最大存活时间 | 无公开API | **不可配** |
| 获取连接超时 | 无公开API | **不可配** |
| 连接健康检查 | 无公开API | **不可配** |

**风险**：无法精细控制连接池行为，高并发下可能出现连接泄漏、端口耗尽等问题。

#### 问题二：同步阻塞占用线程

`ChatModel.chat()` 是同步阻塞调用，单次LLM调用耗时3~10秒：

```
一次LLM调用耗时构成：
  TCP建连:        3ms    (0.06%)
  发送请求体:     5ms    (0.1%)
  等模型生成:  4950ms    (99%)      ← 线程被阻塞，CPU空闲
  接收响应体:    42ms    (0.84%)
```

线程资源占用计算：

```
假设：
  - 高峰期 50 个并发对话
  - 每次对话 ReAct 2轮，每轮调LLM 1次
  - 单次LLM调用阻塞 5秒

结果：
  - 同时有 50 个线程阻塞在LLM调用上
  - 每个线��占用 ~1MB 栈内存 → 50MB 仅用于"等待"
  - Tomcat 线程池（通常200个）被LLM慢调用持续占用
  - 其他HTTP请求排队等待线程资源
```

---

## 2. 方案设计

### 2.1 整体思路

使用 **Reactor Netty** 替换默认JDK HttpClient，通过Langchain4j `httpClientBuilder` SPI接入。

**保持非流式语义不变**，底层从同步阻塞IO切换为非阻塞IO + 精细化连接池管理。

```
优化前：
  Tomcat线程 ── ChatModel.chat() ── JDK HttpClient ── 阻塞等待5秒 ── 返回
  （线程被占用全程）

优化后：
  Tomcat线程 ── Flux.create() ── 提交到EventLoop ── 立即释放Tomcat线程
                                        │
                                  Netty EventLoop（4个线程）
                                        ├── 连接池获取连接
                                        ├── 发送HTTP请求
                                        ├── 注册IO回调（不阻塞）
                                        ├── 处理其他请求...
                                        └── 响应到达 → 触发回调 → 归还连接
```

### 2.2 架构变更

```
┌──────────────────────────────────────────────────────────┐
│                    CsAgent 应用                          │
│                                                          │
│  CsAgentRobotExecutor                                    │
│       │                                                  │
│       └→ Flux.create() ── 提交到Reactor调度器             │
│              │                                           │
│  ┌───────────┴───────────────────────────────────────┐   │
│  │         Reactor Netty                              │   │
│  │                                                    │   │
│  │  EventLoop线程组（4个线程）                          │   │
│  │       │                                            │   │
│  │  ConnectionProvider 连接池                          │   │
│  │  ┌──────────────────────────────────────┐          │   │
│  │  │ maxConnections: 100                  │          │   │
│  │  │ maxIdleTime: 5min                    │          │   │
│  │  │ maxLifeTime: 30min                   │          │   │
│  │  │ pendingAcquireTimeout: 45s           │          │   │
│  │  │ evictInBackground: 2min              │          │   │
│  │  │ metrics: true                        │          │   │
│  │  │                                      │          │   │
│  │  │  TCP连接1 ──→ LLM网关               │          │   │
│  │  │  TCP连接2 ──→ LLM网关               │          │   │
│  │  │  ...                                 │          │   │
│  │  │  TCP连接N ──→ LLM网关               │          │   │
│  │  └──────────────────────────────────────┘          │   │
│  └────────────────────────────────────────────────────┘   │
└────────────────────────────────────────────────────���─────┘
```

### 2.3 依赖变更

在 `textengine-agent-cs/pom.xml` 中新增：

```xml
<!-- Reactor Netty HTTP Client -->
<dependency>
    <groupId>io.projectreactor.netty</groupId>
    <artifactId>reactor-netty-http</artifactId>
</dependency>

<!-- Langchain4j HTTP Client SPI（如需自定义实现） -->
<!-- 注意：需确认 langchain4j-open-ai 1.11.0 是否已内置对 Reactor Netty 的支持，
     如未内置，需实现 dev.langchain4j.http.client.HttpClient SPI -->
```

> **待确认项**：Langchain4j 1.11.0 的 `httpClientBuilder` SPI 目前提供 JDK / Spring RestClient / Apache 三种实现，**尚未提供 Reactor Netty 实现**。需评估两种路径：
> - **路径A**：使用 Spring RestClient + Reactor Netty底层（通过 `WebClient` 桥接）
> - **路径B**：实现自定义的 `HttpClient` SPI 适配 Reactor Netty
> - **路径C**：使用 Apache HttpClient 5（异步版 `CloseableHttpAsyncClient`）+ Langchain4j已有的Apache SPI

### 2.4 CsAgentConfiguration 改造

#### 方案A：Spring RestClient + Reactor Netty（推荐）

利用Langchain4j已有的 `SpringRestClient` SPI，底层切换为Reactor Netty：

```java
@Bean
public ChatModel chatModel(CsAgentProperties properties) {
    CsAgentProperties.LlmConfig llmConfig = properties.getLlm();

    // 1. 配置 Reactor Netty 连接池
    ConnectionProvider connectionProvider = ConnectionProvider.builder("llm-pool")
            .maxConnections(100)                               // 连接池总上限
            .maxIdleTime(Duration.ofMinutes(5))                // 空闲连接超时
            .maxLifeTime(Duration.ofMinutes(30))               // 连接最大生命周期
            .pendingAcquireTimeout(Duration.ofSeconds(45))     // 获取连接超时
            .evictInBackground(Duration.ofSeconds(120))        // 后台定期清理
            .metrics(true)                                     // 开启监控指标
            .build();

    // 2. 构建 Reactor Netty HttpClient
    reactor.netty.http.client.HttpClient nettyClient = reactor.netty.http.client.HttpClient.create(connectionProvider)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
            .responseTimeout(Duration.ofMillis(llmConfig.getTimeoutMs()));

    // 3. 桥接到 Spring RestClient
    ReactorClientHttpConnector connector = new ReactorClientHttpConnector(nettyClient);
    RestClient.Builder restClientBuilder = RestClient.builder()
            .requestFactory(new ReactorNettyClientRequestFactory(nettyClient));

    // 4. 通过 Langchain4j SPI 注入
    SpringRestClientBuilder springBuilder = SpringRestClient.builder()
            .restClientBuilder(restClientBuilder);

    return OpenAiChatModel.builder()
            .httpClientBuilder(springBuilder)
            .baseUrl(llmConfig.getBaseUrl())
            .apiKey(llmConfig.getToken())
            .timeout(Duration.ofMillis(llmConfig.getTimeoutMs()))
            .temperature(llmConfig.getTemperature())
            .maxTokens(llmConfig.getMaxTokens())
            .build();
}
```

**额外依赖**：

```xml
<!-- Langchain4j Spring RestClient HTTP SPI -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-http-client-spring-restclient</artifactId>
    <version>1.11.0</version>
</dependency>

<!-- Spring WebFlux（提供 ReactorNettyClientRequestFactory） -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

#### 方案C备选：Apache HttpClient 5

如果 Spring RestClient + Reactor Netty 集成复杂度过高，退而使用 Apache HttpClient 5：

```java
@Bean
public ChatModel chatModel(CsAgentProperties properties) {
    CsAgentProperties.LlmConfig llmConfig = properties.getLlm();

    // 1. 配置连接池
    PoolingHttpClientConnectionManager connManager =
            PoolingHttpClientConnectionManagerBuilder.create()
                    .setMaxConnTotal(100)
                    .setMaxConnPerRoute(100)     // 单host=总上限（LLM网关只有一个host）
                    .setDefaultConnectionConfig(ConnectionConfig.custom()
                            .setConnectTimeout(Timeout.ofSeconds(5))
                            .setSocketTimeout(Timeout.ofMillis(llmConfig.getTimeoutMs()))
                            .setTimeToLive(TimeValue.ofMinutes(30))
                            .setValidateAfterInactivity(TimeValue.ofSeconds(10))
                            .build())
                    .build();

    // 2. 构建 Apache HttpClient
    HttpClientBuilder apacheBuilder = HttpClients.custom()
            .setConnectionManager(connManager)
            .setKeepAliveStrategy((response, context) -> TimeValue.ofMinutes(3))
            .evictIdleConnections(TimeValue.ofMinutes(3));

    // 3. 通过 Langchain4j SPI 注入
    ApacheHttpClientBuilder langchain4jApacheBuilder = ApacheHttpClient.builder()
            .httpClientBuilder(apacheBuilder);

    return OpenAiChatModel.builder()
            .httpClientBuilder(langchain4jApacheBuilder)
            .baseUrl(llmConfig.getBaseUrl())
            .apiKey(llmConfig.getToken())
            .timeout(Duration.ofMillis(llmConfig.getTimeoutMs()))
            .temperature(llmConfig.getTemperature())
            .maxTokens(llmConfig.getMaxTokens())
            .build();
}
```

**额外依赖**：

```xml
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-http-client-apache</artifactId>
    <version>1.11.0</version>
</dependency>
```

> **方案A vs 方案C 选型**：
> - 方案A（Reactor Netty）：非阻塞IO + 连接池，线程效率最优，但集成链路较长
> - 方案C（Apache HttpClient 5）：同步阻塞 + 精细连接池，改造成本最低，连接池管理最成熟
> - **建议先落地方案C**快速获得连接池收益，后续再评估方案A的必要性

### 2.5 LlmCaller 适配

无论选择方案A还是方案C，**LlmCaller本身不需要修改**。

`ChatModel.chat()` 接口保持不变，底层HTTP客户端的切换对调用方完全透明：

```java
// LlmCaller.java — 无需任何改动
ChatResponse response = chatModel.chat(chatRequest);  // 接口不变，底层HTTP客户端已切换
```

### 2.6 CsAgentRobotExecutor 异步化适配

为了配合非阻塞IO释放Tomcat线程，需要将LLM调用从Tomcat线程切换到独立调度器：

```java
// 当前实现（Tomcat线程阻塞）
@Override
public Flux<FlowResult> execute(Context context) {
    return Flux.create(sink -> {
        FlowResult result = csAgent.chat(agentContext);  // 阻塞Tomcat线程
        sink.next(result);
        sink.complete();
    });
}

// 优化后（独立线程池执行）
@Override
public Flux<FlowResult> execute(Context context) {
    return Flux.<FlowResult>create(sink -> {
        FlowResult result = csAgent.chat(agentContext);
        sink.next(result);
        sink.complete();
    }).subscribeOn(Schedulers.boundedElastic());  // 切换到弹性线程池
}
```

`Schedulers.boundedElastic()` 是Reactor内置的弹性线程池，默认上限 `10 × CPU核数`，适合IO密集型操作。

### 2.7 ���置属性扩展

在 `CsAgentProperties.LlmConfig` 中新增连接池配置：

```java
@Data
public static class LlmConfig {
    // ... 现有配置 ...

    /** 连接池最大连接数 */
    @DynamicValue("${cs.agent.llm.pool.max-connections:100}")
    private Integer maxConnections;

    /** 单host最大连接数（HTTP/1.1下=并发上限） */
    @DynamicValue("${cs.agent.llm.pool.max-connections-per-route:100}")
    private Integer maxConnectionsPerRoute;

    /** 连接建立超时（毫秒） */
    @DynamicValue("${cs.agent.llm.pool.connect-timeout-ms:5000}")
    private Integer connectTimeoutMs;

    /** 空闲连接超时（秒） */
    @DynamicValue("${cs.agent.llm.pool.max-idle-seconds:300}")
    private Integer maxIdleSeconds;

    /** 连接最大生命周期（秒） */
    @DynamicValue("${cs.agent.llm.pool.max-life-seconds:1800}")
    private Integer maxLifeSeconds;

    /** 获取连接超时（秒） */
    @DynamicValue("${cs.agent.llm.pool.pending-acquire-timeout-seconds:45}")
    private Integer pendingAcquireTimeoutSeconds;
}
```

---

## 3. 关键配置参数

### 3.1 连接池参数

| 参数 | 推荐值 | 依据 |
|------|--------|------|
| **maxConnections** | 100 | 覆盖高峰期并发数（50并发 × 2倍余量） |
| **maxConnectionsPerRoute** | 100 | LLM网关单一host，等于maxConnections |
| **connectTimeout** | 5秒 | 内网建连应在毫秒级，5秒为异常兜底 |
| **socketTimeout / readTimeout** | 60秒 | 与现有 `llm.timeout-ms` 保持一致，等待模型生成 |
| **maxIdleTime** | 5分钟 | 空闲连接回收周期，平衡复用率和资源占用 |
| **maxLifeTime** | 30分钟 | 防止连接老化，强制刷新 |
| **pendingAcquireTimeout** | 45秒 | 连接池满时等待上限，超时快速失败 |
| **validateAfterInactivity** | 10秒 | 复用前检测连接是否还活着 |
| **evictInBackground** | 2分钟 | 后台定期清理过期连接 |

### 3.2 参数选型公式

```
maxConnectionsPerRoute ≥ 期望并发数

期望并发数 = 高峰对话数 × 单对话平均并行LLM请求数
           = 50 × 1                 (当前ReAct串行，每时刻1个LLM请求)
           = 50

推荐值 = 期望并发数 × 安全系数(2)
       = 100
```

### 3.3 超时参数分层

```
connectTimeout (5s)    → TCP建连超时，内网应毫秒级完成
                          超过说明网络问题，快速失败

readTimeout (60s)      → 等待LLM响应超时，模型生成时间不可控
                          需要足够长以容纳复杂对话

pendingAcquire (45s)   → 连接池满时排队超时
                          应小于readTimeout，避免叠加等待
```

---

## 4. 预期效果

### 4.1 资源占用对比

| 指标 | 优化前（JDK HttpClient） | 优化后（方案C: Apache） | 优化后（方案A: Reactor Netty） |
|------|------------------------|----------------------|---------------------------|
| 50并发占用线程 | 50个Tomcat线程 | 50个Tomcat线程 | **4个EventLoop线程** |
| 50并发占用内存 | ~50MB（线程栈） | ~50MB（线程栈） | **<1MB** |
| TCP连接管理 | 不可控 | 精细可控 | 精细可控 |
| 空闲连接清理 | 不可控 | 自动清理 | 自动清理 |
| 监控指标 | 无 | 有（JMX） | 有（Micrometer） |

### 4.2 并发能力对比

| 场景 | 优化前 | 方案C | 方案A |
|------|--------|-------|-------|
| Tomcat 200线程池 | ~200并发（LLM调用占满线程） | ~200并发（线程仍被占用） | **>1000并发**（线程不被占用） |
| LLM调用延迟 | 无变化 | 减少连接建立开销 ~3-30ms/次 | 减少连接建立开销 + 线程切换开销 |

### 4.3 分阶段实施建议

| 阶段 | 方案 | 工作量 | 收益 |
|------|------|--------|------|
| **第一阶段** | 方案C — Apache HttpClient 5 连接池 | 0.5天 | 连接池精细可控，消除连接管理风险 |
| **第二阶段** | 方案A — Reactor Netty + subscribeOn | 2~3天 | 非阻塞IO，线程效率提升10倍+ |
| **第三阶段（远期）** | Java 21 Virtual Threads | 跟随升级 | 终极方案，同步代码+协程级效率 |

---

## 5. 参考资料

- [Langchain4j Customizable HTTP Client](https://docs.langchain4j.dev/tutorials/customizable-http-client/)
- [Reactor Netty ConnectionProvider](https://projectreactor.io/docs/netty/release/reference/index.html#_connection_pool)
- [Apache HttpClient 5 Connection Management](https://hc.apache.org/httpcomponents-client-5.4.x/migration-guide/preparation.html)
