<template>
  <!-- 业务查询-短信记录查询列表-页面 -->
  <record-list recordType='message'></record-list>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout } from '~/core/decorator';

import RecordList from './common/record-list.vue'

@Layout('workspace')
@Component({
  components: {
    RecordList
  },
})
export default class MessageRecordQuery extends Vue {}
</script>

<style lang="less">
</style>
