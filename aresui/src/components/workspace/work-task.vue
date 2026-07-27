<template>
  <section class="component work-task">
    <el-badge :value="taskNoticeData" :max="99" :hidden="taskNoticeData === 0">
      <a><i class="el-icon-s-claim icon-style" @click="dialog.taskBox=true" data-btn-id="427"></i></a>
    </el-badge>
    <el-dialog width="1000px" :visible.sync="dialog.taskBox" append-to-body	title="流程类消息列表" @close="closeDialog" data-area-id="428">
      <task-box v-if="dialog.taskBox" :closeDia="closeDia" :visible.sync="dialog.taskBox" ref="task-box"></task-box>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, Mutation, Action, namespace } from "vuex-class";
import TaskBox from "~/components/workspace/task/task-box.vue";
const workspaceModule = namespace("workspace");

@Component({
  components: {
    TaskBox
  }
})
export default class WorkTask extends Vue {
  @workspaceModule.State private taskNoticeData;

  private dialog = {
    taskBox: false
  }

  private closeDialog() {
    const taskBox = this.$refs['task-box'] as TaskBox;
    if (taskBox) {
      taskBox.resetTaskBox();
    }
  }
  private closeDia () {
    this.dialog.taskBox = false;
  }
}
</script>
<style lang="less" scoped>
.component.work-task {
  padding-top: 8px;
  margin-right: 25px;
}
.icon-style {
  font-size: 25px;
  color: #0064bf;
}
</style>
