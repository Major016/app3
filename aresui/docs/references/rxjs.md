# rxjs — 在项目中的使用模式

## 版本

- `rxjs@^6.5.2`

## 项目特点

项目同时使用 Promise（async/await）与 Observable 两种风格，集中表现在 `NetService` 与 Service 层：

- `NetService.send(...)` 既可返回 Observable，也可在某些上下文转 Promise。
- `bootstrap/store.init.ts` 中多处 `subscribe(...)` 显示 Observable 路径。
- `@Debounce` 装饰器要求被装饰的方法在防抖期返回 `rxjs.empty()` —— 因此**业务方法默认返回 Observable**。

## 推荐写法

```typescript
import { Service } from '~/core/service'
import { NetService } from '~/utils/net.service'
import { Inject, Debounce } from '~/core/decorator'
import { managementService } from '~/config/server'

export class FooService extends Service {
  @Inject(NetService) private netService!: NetService

  @Debounce()
  list(params: any) {
    return this.netService.send({
      server: managementService.fooController.list,
      data: params
    })
  }
}
```

组件中两种调用方式：

```typescript
// 1. subscribe（更贴合原 NetService 设计）
this.fooService.list(params).subscribe(data => {
  this.list = data.list
})

// 2. toPromise / await（在某些组件里有）
const data: any = await this.fooService.list(params).toPromise()
```

> ❗ 项目内**两种写法混用**，遵循当前文件已有的风格即可，避免一个文件混用两种。

## 常见操作符

- `empty()` — 用于 `@Debounce` 重入返回。
- `Observable` / `Subject` / `BehaviorSubject` — 偶用于跨组件事件总线。
- `map / catchError / switchMap` — Service 内极少使用，多数仅 `subscribe`。

## 注意

- RxJS 6 与 7+ 的 API 差异主要在 `pipe` 习惯和 `toPromise()` 弃用。
- 升级到 RxJS 7 + 时，需要把 `toPromise()` 替换为 `firstValueFrom()` / `lastValueFrom()`。

## 官方参考

- RxJS 6 文档：https://rxjs.dev/6/
