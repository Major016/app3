<template>
  <!-- 队列管理-法诉队列列表-页面 -->
  <queue-list queueType='LAWSUIT'></queue-list>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout } from '~/core/decorator';

import QueueList from './common/queue-list.vue'

@Layout('workspace')
@Component({
  components: {
    QueueList
  },
})
export default class LawsuitQueueList extends Vue {}
</script>

<style lang="less">
</style>
