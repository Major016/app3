# CS Flow 四阶段实施计划总览

## 1. 范围与约束

- 四阶段均落在单一 Maven 模块：`textengine-flow`
- 通过包名隔离逻辑子域：
  - `cn.caijiajia.textengine.flow.engine`
  - `cn.caijiajia.textengine.flow.config`
  - `cn.caijiajia.textengine.flow.repository`
  - `cn.caijiajia.textengine.flow.debug`
- 文件路径统一：
  - 生产代码：`textengine-flow/src/main/java/...`
  - 测试代码：`textengine-flow/src/test/java/...`

## 2. 阶段顺序（固定）

1. 阶段一：最小化配置端 + 引擎端
2. 阶段二：配置端完善
3. 阶段三：测试调试
4. 阶段四：API管理

## 3. 阶段依赖关系

- 阶段二依赖阶段一的 YAML 解析、执行闭环与最小配置接口
- 阶段三依赖阶段一/二的运行时与配置能力，补充调试 API 与可观测调试链路
- 阶段四依赖阶段二的配置治理能力，补充 API 服务治理与引用保护

## 4. 目录与包规范（最终口径）

- 模块目录：`textengine-flow`
- 生产代码目录：`textengine-flow/src/main/java/cn/caijiajia/textengine/flow/...`
- 测试代码目录：`textengine-flow/src/test/java/cn/caijiajia/textengine/flow/...`
- 包分层约束：
  - `cn.caijiajia.textengine.flow.engine`
  - `cn.caijiajia.textengine.flow.config`
  - `cn.caijiajia.textengine.flow.repository`
  - `cn.caijiajia.textengine.flow.debug`

## 5. 构建与测试命令统一口径

- 模块参数统一：`-pl textengine-flow`
- 仅在主链路联调时追加：`-pl textengine-flow,textengine`
- 其余 Maven 参数沿用数禾规范：`-P jdk17,arch-v2,sit` + 指定 `settings-shuhe.xml` 与本地仓库路径

## 6. 分阶段计划文档

- 阶段一：`docs/cs-flow/plan/phase-1-min-config-and-engine-plan.md`
- 阶段二：`docs/cs-flow/plan/phase-2-config-plan.md`
- 阶段三：`docs/cs-flow/plan/phase-3-test-debug-plan.md`
- 阶段四：`docs/cs-flow/plan/phase-4-api-management-plan.md`