<template>
  <section class="component system-notice">
    <common-title title="系统公告" :showIcon="false"></common-title>
    <el-input type="textarea" readonly placeholder="暂无公告" :rows="3" maxlength="200" show-word-limit>
    </el-input>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies } from "~/core/decorator";

@Component({
  components: {
  }
})
export default class SystemNotice extends Vue {

}
</script>

<style lang="less" scoped>
</style>
