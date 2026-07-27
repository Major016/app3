<template>
  <section class="components work-seater">
    <a>
      <i
        class="el-icon-headset icon-style"
        @click="dialog.workSeater = true"
      ></i>
    </a>
    <el-dialog
      width="800px"
      :visible.sync="dialog.workSeater"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      show-close
      title="呼叫中心坐席控制台"
    >
      <seat-setting />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import SeatSetting from "~/components/call-center/seat-setting.vue";
import CallCenterService from "~/utils/call-center/call-socket.service";

@Component({
  components: {
    SeatSetting,
  },
})
export default class WorkSeater extends Vue {
  private dialog = {
    workSeater: false,
  };

  /**
   * mounted
   */
  public mounted() {
    this.$store.dispatch("call-center/reSet");
    CallCenterService.initSocket();
    CallCenterService.onDisConnect().subscribe((x) => {
      this.$store.dispatch("call-center/reSet");
      this.$message.error("呼叫中心连接中断");
    });
  }
}
</script>

<style lang="less" scoped>
.components.work-seater {
  padding-top: 8px;
  margin-right: 10px;
  .icon-style {
    font-size: 25px;
    font-weight: bold;
    color: #0064bf;
  }
}
</style>