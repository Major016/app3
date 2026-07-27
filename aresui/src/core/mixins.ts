export default function ({Vue, store}) {
  // 全局混入store
  Vue.mixin({
    store
  })
}
