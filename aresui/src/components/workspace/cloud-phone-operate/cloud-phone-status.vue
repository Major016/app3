<template>
  <section class="component">
    <el-form label-width="50px" ref="model">
      <div class="form-context">
        <span class="el-icon-warning"></span>
        <el-form-item label="电话:">
          {{ isShutDownText.cloudIsSuspend === "0" ? "--" : null }}
          {{
            isShutDownText.cloudIsSuspend === "1" && textErr("话务")
              ? "疑似封停"
              : "--"
          }}
        </el-form-item>
      </div>
      <div class="form-context">
        <span class="el-icon-warning"></span>
        <el-form-item label="短信:" prop="reason">
          {{ isShutDownText.cloudIsSuspend === "0" ? "--" : null }}
          {{
            isShutDownText.cloudIsSuspend === "1" && textErr("短信")
              ? "疑似封停"
              : "--"
          }}
        </el-form-item>
      </div>
    </el-form>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class CloudPhoneStatus extends Vue {
  @Prop({ required: true }) private isShutDownText: any; // 停机信息

  private textErr(str) {
    return this.isShutDownText?.cloudMsg?.includes(str); // 疑似封停
  }
}
</script>

<style lang="less" scoped>
.el-icon-warning {
  color: #fa9227;
}
.form-context {
  display: flex;
  > span {
    margin-top: 5px;
  }
}
</style>
