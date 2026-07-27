<template>
  <!-- 诉讼管理-团队案件池-页面 -->
  <tel-settle-case-manage queueType='SETTLE'></tel-settle-case-manage>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout } from '~/core/decorator';

import TelSettleCaseManage from "../telephone-collection-manage/tel-settle-case-manage.vue"

@Layout('workspace')
@Component({
  components: {
    TelSettleCaseManage
  },
})
export default class SettleManagement extends Vue {}
</script>

<style lang="less">
</style>
