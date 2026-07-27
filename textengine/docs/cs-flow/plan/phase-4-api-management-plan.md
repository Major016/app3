# 阶段四（API管理）Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 交付 API 服务管理能力（声明式 YAML、编码规则校验、关联流程扫描、引用保护与统计），并与流程配置端完成统一治理。

**Architecture:** 在单一 Maven 模块 `textengine-flow` 内新增 API 管理子域，复用 `config` 与 `repository` 包完成 YAML 声明式服务定义、编码校验、关联扫描与引用保护。

**Tech Stack:** Java 17、Spring Boot 2.7、MyBatis、FastJSON、Hibernate Validator、JUnit4、Mockito


---

## 模块与包名边界（阶段四）

- `textengine-flow`（单模块）
  - `cn.caijiajia.textengine.flow.config.controller.apiservice`
  - `cn.caijiajia.textengine.flow.config.service.apiservice`
  - `cn.caijiajia.textengine.flow.config.validator.apiservice`
  - `cn.caijiajia.textengine.flow.config.scanner`
  - `cn.caijiajia.textengine.flow.repository.repo.apiservice`
  - `cn.caijiajia.textengine.flow.repository.mapper`
  - `cn.caijiajia.textengine.flow.repository.entity`

物理边界：所有代码文件位于 `textengine-flow/src/main/java/...` 与 `textengine-flow/src/test/java/...`。

依赖方向（包级）：`flow.config -> flow.repository`，`flow.config -> flow.engine`（如需复用定义校验）。

### Task 1: 新增 API 服务实体与仓储能力

**Files:**
- Create: `textengine-flow/src/main/java/.../entity/ApiService.java`
- Create: `textengine-flow/src/main/java/.../mapper/ApiServiceMapper.java`
- Create: `textengine-flow/src/main/java/.../repo/ApiServiceRepository.java`
- Test: `textengine-flow/src/test/java/.../ApiServiceRepositoryTest.java`

- [ ] **Step 1: 写失败测试验证按 code 查询**

```java
@Test
public void should_find_api_service_by_code() {
    ApiService service = repository.findByCode("rLoanPlanDetail");
    assertEquals("rLoanPlanDetail", service.getCode());
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceRepositoryTest test`
Expected: FAIL

- [ ] **Step 3: 实现实体、Mapper、Repository**

```java
public ApiService findByCode(String code) {
    Condition<ApiService> condition = new Condition<>();
    condition.eq("code", code).eq("is_deleted", 0);
    return apiServiceMapper.selectOne(condition);
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceRepositoryTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0004): 新增API服务仓储能力"
```

### Task 2: API 服务编码规范与YAML结构校验

**Files:**
- Create: `textengine-flow/src/main/java/.../validator/apiservice/ApiServiceCodeValidator.java`
- Create: `textengine-flow/src/main/java/.../validator/apiservice/ApiServiceYamlValidator.java`
- Test: `textengine-flow/src/test/java/.../ApiServiceValidatorTest.java`

- [ ] **Step 1: 写失败测试覆盖编码规则（r/w + 业务域前缀）**

```java
@Test
public void should_reject_invalid_api_service_code() {
    assertFalse(codeValidator.isValid("loanPlanQuery"));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceValidatorTest test`
Expected: FAIL

- [ ] **Step 3: 实现编码正则与YAML关键字段校验**

```java
private static final Pattern CODE_PATTERN = Pattern.compile("^[rw][A-Z][A-Za-z0-9]*$");
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceValidatorTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0004): 增加API服务编码与yaml校验"
```

### Task 3: API 管理 CRUD 接口

**Files:**
- Create: `textengine-flow/src/main/java/.../controller/apiservice/ApiServiceController.java`
- Create: `textengine-flow/src/main/java/.../service/apiservice/ApiServiceManageService.java`
- Create: `textengine-flow/src/main/java/.../dto/apiservice/ApiServiceSaveReq.java`
- Test: `textengine-flow/src/test/java/.../ApiServiceControllerTest.java`

- [ ] **Step 1: 写失败测试覆盖增删改查**

```java
@Test
public void should_create_and_query_api_service() throws Exception {
    mockMvc.perform(post("/flow/manage/api-service/save")).andExpect(status().isOk());
    mockMvc.perform(get("/flow/manage/api-service/list")).andExpect(status().isOk());
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceControllerTest test`
Expected: FAIL

- [ ] **Step 3: 实现控制器与服务逻辑**

```java
@PostMapping("/flow/manage/api-service/save")
public ResultResp<Long> save(@RequestBody @Valid ApiServiceSaveReq req) {
    return ResultResp.success(apiServiceManageService.save(req));
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceControllerTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0004): 完成API服务管理CRUD接口"
```

### Task 4: 关联流程扫描与删除保护

**Files:**
- Create: `textengine-flow/src/main/java/.../scanner/ApiServiceReferenceScanner.java`
- Modify: `textengine-flow/src/main/java/.../service/apiservice/ApiServiceManageService.java`
- Test: `textengine-flow/src/test/java/.../ApiServiceReferenceScannerTest.java`

- [ ] **Step 1: 写失败测试覆盖“被引用不可删除”**

```java
@Test
public void should_forbid_delete_when_referenced_by_published_flow() {
    assertThrows(OpenAiBizException.class,
        () -> apiServiceManageService.delete("rLoanPlanDetail"));
}
```

- [ ] **Step 2: 运行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceReferenceScannerTest test`
Expected: FAIL

- [ ] **Step 3: 实现扫描器与保护逻辑**

```java
List<String> refs = referenceScanner.scanPublishedFlowCodes(apiCode);
if (!refs.isEmpty()) {
    throw ExpUtil.biz(OpenAiErrorEnum.INSUFFICIENT_PERMISSIONS,
        "API服务已被流程引用，禁止删除: " + String.join(",", refs));
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceReferenceScannerTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0004): 增加API服务引用扫描与删除保护"
```

### Task 5: API 服务统计与列表筛选

**Files:**
- Modify: `textengine-flow/src/main/java/.../service/apiservice/ApiServiceManageService.java`
- Create: `textengine-flow/src/main/java/.../dto/apiservice/ApiServiceStatisticResp.java`
- Test: `textengine-flow/src/test/java/.../ApiServiceStatisticServiceTest.java`

- [ ] **Step 1: 写失败测试验证调用统计字段**

```java
@Test
public void should_return_api_call_statistics() {
    ApiServiceStatisticResp resp = service.queryStatistic("rLoanPlanDetail", sevenDays);
    assertNotNull(resp.getCallTotal());
}
```

- [ ] **Step 2: 执行测试确认失败**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceStatisticServiceTest test`
Expected: FAIL

- [ ] **Step 3: 实现统计查询与筛选参数**

```java
public ApiServiceStatisticResp queryStatistic(String apiCode, DateRange range) {
    return flowStatisticRepository.queryApiStatistic(apiCode, range.getStart(), range.getEnd());
}
```

- [ ] **Step 4: 回归测试通过**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -Dtest=ApiServiceStatisticServiceTest test`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add textengine-flow
git commit -m "feat(KFYW-0004): 新增API服务统计与筛选能力"
```

### Task 6: 阶段四验收与文档同步

**Files:**
- Create: `docs/cs-flow/plan/phase-4-acceptance-checklist.md`
- Modify: `docs/cs-flow/prd/需求_API服务.md`

- [ ] **Step 1: 编写验收项清单**

```markdown
- [ ] API服务编码规范校验生效
- [ ] YAML编辑保存与错误提示完整
- [ ] 被引用服务不可删除
- [ ] 关联流程查询与调用统计可用
```

- [ ] **Step 2: 执行阶段四回归**

Run: `mvn -P jdk17,arch-v2,sit -s /Users/zhangyefei/.m2/settings-shuhe.xml -Dmaven.repo.local=/Users/zhangyefei/.m2/repository-shuhe -pl textengine-flow -am test`
Expected: PASS

- [ ] **Step 3: 同步PRD落地说明**

```markdown
补充 API 管理实现边界与接口字段定义，确保产品与实现口径一致。
```

- [ ] **Step 4: Commit**

```bash
git add docs/cs-flow/plan/phase-4-acceptance-checklist.md docs/cs-flow/prd/需求_API服务.md
git commit -m "docs(KFYW-0004): 完成阶段四API管理验收文档"
```
