<!-- 欢迎页 -->
<template>
  <section class="welcome-content">
    <h1 class="welcome-title">欢迎来到"Ares管理系统"！</h1>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout } from "~/core/decorator";
@Layout("workspace")
@Component({
  components: {},
})
export default class Dashboard extends Vue {}
</script>

<style lang="less" scoped>
.welcome-content {
  display: grid;
  place-items: center; // 水平和垂直居中
  min-height: 600px;
  flex-grow: 1;
}
.welcome-title {
  font-weight: 400;
}
</style>
