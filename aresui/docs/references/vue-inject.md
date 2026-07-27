# vue-inject — 依赖注入

## 版本

- `vue-inject@2.1.1`

## 项目用法

vue-inject 是项目的依赖注入容器，所有 Service 都通过它管理单例。

### 注册

在 `core/bootstrap/base.init.ts` 中：

```typescript
import injector from 'vue-inject'
import createProvide from '~/core/provide'

Vue.use(injector)

Object.entries(createProvide()).forEach(([key, value]) => {
  const [target] = Object.values(provide())
  injector.service(key, target).lifecycle.class()
})
```

`core/provide.ts` 集中导出所有需要纳入容器的 Service 类。

### 在组件中使用

```typescript
import { Inject } from '~/core/decorator'
import { SomeService } from '~/services/some-service/some.service'

@Component
export default class MyComponent extends Vue {
  @Inject(SomeService)
  private someService!: SomeService
}
```

`@Inject` 装饰器：

- 如果传入了 `target`，且容器中尚未注册，会自动 `injector.service(key, target)` 注册。
- 然后 `injector.get(key)` 取实例并赋值给属性。

### Service 基类

```typescript
import { Service } from '~/core/service'

export class SomeService extends Service {
  // 通过 Service.getInstance() 也能拿单例（除 @Inject 之外的备用入口）
}
```

## 注意

- vue-inject 已多年未更新，参与 Vue 3 升级方案时需重新评估。
- 替代品：`@vue/composition-api` 的 `provide/inject` + 简单 IoC 模式，或 Pinia 的 store。

## 官方参考

- vue-inject：https://github.com/jpex-js/vue-inject
