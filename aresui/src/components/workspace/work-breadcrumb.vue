<template>
  <section class="bread-box">
    <el-breadcrumb separator=">">
      <el-breadcrumb-item v-for="item in breadCrumbPathList" :key="item.name" :to="item.path"></el-breadcrumb-item>
    </el-breadcrumb>
  </section>
</template>

<script lang="ts">

import Vue from "vue";
import Component from "vue-class-component";
import { State } from 'vuex-class';

@Component({
  components: {
  }
})

export default class WorkBreadcrumb extends Vue {
  @State private breadCrumbPathList;
}
</script>

<style lang="less" scoped>
.bread-box {
  margin-left: 20px;
}
</style>


