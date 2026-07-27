<!-- 预测外呼等待页面 -->
<template>
  <div class="loading-page">
    <img src="../../assets/images/common/loading_callin.jpg" alt="#">
    <p style="color: #02A8F0;">请等待接听</p>
    <el-button size="small" @click="$router.push('/telephone-collection-manage/tel-person-case-manage')">返回</el-button>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Auth, Dependencies, Layout } from "~/core/decorator";

@Layout("workspace")
@Component({
  components: {}
})
export default class LoadingPage extends Vue {

}
</script>

<style lang="less" scoped>
.loading-page {
  text-align: center;
  padding: 40px 20px;
  img {
    display: inline-block;
    width: 300px;
    height: 200px;
  }
}
</style>
