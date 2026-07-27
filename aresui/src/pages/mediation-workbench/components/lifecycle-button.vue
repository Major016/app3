<template>
  <div>
    <slot></slot>
  </div>
</template>
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";

@Component
export default class LifecycleButton extends Vue {
  private mounted() {
    const node = this.$mount().$el;
    document.body.appendChild(node);
  }

  private destroyed() {
    const node = this.$mount().$el;
    node.remove();
  }
}
</script>
  
<style lang="less" scoped>
</style>