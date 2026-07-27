<template>
  <!-- 诉讼管理-团队案件池-页面 -->
  <tel-team-case-manage queueType='TEAM'></tel-team-case-manage>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout } from '~/core/decorator';

import TelTeamCaseManage from "../telephone-collection-manage/tel-team-case-manage.vue"

@Layout('workspace')
@Component({
  components: {
    TelTeamCaseManage
  },
})
export default class TeamManagement extends Vue {}
</script>

<style lang="less">
</style>
