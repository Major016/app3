# REQ-34835 代码审查 Backlog

## Task 3 — work-phone-operate.vue

| 级别 | 问题 | 说明 |
|------|------|------|
| 说明 | `v-auth="0"` 行为已确认 | `v-auth` 指令对值为 0 时执行 `return`（不隐藏），相当于跳过权限校验；占位阶段行为正确，产品分配真实 code 后替换 `id: 0` 即可 |
| minor | splice 插入逻辑对数组长度有隐式依赖 | CARRIER_QUERY_SERVICE 作为 hiddenOptionKeys 第 5 项，insertIndex=6，插入到末尾，当前行为正确；但此逻辑脆弱，未来继续追加项时需注意 |

> 来自 code-reviewer，属遗留模式延续，按最小侵入原则本次不处理

## Task 1 — case-follow-space.service.ts

| 级别 | 问题 | 说明 |
|------|------|------|
| important | workPhone/carrier 相关 server 配置 inline | 整个文件的 workPhone 方法均使用 inline server 对象，而非 config/server 层声明；新增方法沿用同一模式。技术债已存在，非本次引入。 |
| minor | `service: ""` 空字符串魔法值 | 全文件一致使用，含义为 isSingleService=true 默认服务 |
| minor | `controller: "workPhone/carrier"` 含路径分隔符 | PromiseService 的 url 拼接逻辑支持此写法，全文件同类方法均如此 |
