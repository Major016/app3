# vue2-stack — Vue 2 + class-component + property-decorator

## 版本

| 包 | 版本 |
|----|------|
| vue | 2.6.10 |
| vue-class-component | 7.1.0 |
| vue-property-decorator | 8.2.1 |
| vue-template-compiler | 2.6.10（devDep） |
| vue-router | 3.0.7 |
| vuex | 3.1.1 |
| vuex-class | 0.3.1 |
| vuex-module-decorators | 0.9.9 |
| vue-inject | 2.1.1 |

## 项目特定用法

### 类组件模板

```typescript
import { Vue, Component, Watch } from 'vue-property-decorator'
import { Inject } from '~/core/decorator'
import { SomeService } from '~/services/some-service/some.service'

@Component({
  components: { /* ... */ }
})
export default class MyPage extends Vue {
  // 1. 变量只声明
  private model!: any
  private loading = false

  // 2. 依赖注入
  @Inject(SomeService) private someService!: SomeService

  // 3. 生命周期：created 中初始化
  created() {
    this.model = { keyword: '', list: [] }
  }

  // 4. Watch
  @Watch('$route.params.id')
  onRouteChange(id: string) {
    this.refresh()
  }

  // 5. 业务方法
  private async refresh() {
    this.loading = true
    const data = await this.someService.list(this.model)
    this.model.list = data.list
    this.loading = false
  }
}
```

### Vuex 用法

```typescript
import { State, Action, Getter, Mutation } from 'vuex-class'

@Component
export default class HeaderUser extends Vue {
  @State('userData') user!: any
  @Getter('isLogin') isLogin!: boolean
  @Mutation('updateTokenExpire') updateTokenExpire!: (val: boolean) => void
  @Action('updateUserLoginData') updateUserLoginData!: (u: any) => Promise<void>
}
```

### 装饰器集

- `@Inject(SvcClass)` — 通过 vue-inject 拿到单例 Service。
- `@Debounce(ms = 500)` — 装饰需返回 Observable 的方法，重入期间返回 `rxjs.empty()`。
- `@Layout('workspace')` — 标记组件使用 `workspace.layout.vue`。
- `@Auth(controlCode)` — 标记需要权限码访问。
- `@Extend({ k: v })` — 在 class 上批量挂属性。

实现见 `src/core/decorator.ts`。

## Vue 2 → Vue 3 升级注意

- vue-class-component 在 Vue 3 中迁移路径有限，建议趁机改为组合式 API。
- vuex 4 + 大体 API 不变，但与 TS 的契合度低，建议改 Pinia。
- vue-property-decorator 在 Vue 3 不再活跃维护。
- 详见 [tech-debt TD-003](../backlog/tech-debt.md)。

## 官方参考

- Vue 2 文档：https://v2.vuejs.org/
- vue-class-component：https://class-component.vuejs.org/
- vue-property-decorator：https://github.com/kaorun343/vue-property-decorator
