<template>
  <!-- 队列管理-机器人队列列表-页面 -->
  <queue-list queueType='ROBOT'></queue-list>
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
export default class RobotQueueList extends Vue {}
</script>

<style lang="less">
</style>
