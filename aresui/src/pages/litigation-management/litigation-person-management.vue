<template>
  <!-- 诉讼管理-个人案件池-页面 -->
  <tel-person-case-manage queueType='PERSON'></tel-person-case-manage>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout } from '~/core/decorator';

import TelPersonCaseManage from "../telephone-collection-manage/tel-person-case-manage.vue"

@Layout('workspace')
@Component({
  components: {
    TelPersonCaseManage
  },
})
export default class PersonManagement extends Vue {}
</script>

<style lang="less">
</style>
