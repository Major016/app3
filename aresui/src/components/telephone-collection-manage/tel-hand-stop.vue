<!-- 手工停呼弹框 -->
<template>
  <div>
    <el-form :model="model" label-position="right" :rules="rules" label-width="100px" ref="stop-form">
      <el-form-item label="客户总数：" prop="caseSum">
        <span>{{selectionList.length}}</span>
      </el-form-item>
      <el-form-item label="停呼原因：" prop="stopReson">
        <el-select v-model="model.stopReson">
          <el-option label="PTP-P" value="1"></el-option>
          <el-option label="客户还款-C" value="2"></el-option>
          <el-option label="手工调整-M" value="3"></el-option>
          <el-option label="客户停催-S" value="4"></el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close()" class="bgf">取消</el-button>
      <el-button @click="svae">确定</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { Auth, Dependencies, Layout } from "~/core/decorator";

@Component({
  components: {}
})
export default class TelHandStop extends Vue {
  @Prop() private selectionList;

  private model: any = {
    stopReson: ""
  }

  private rules = {
    stopReson: [
      { required: true, message: "请选择停呼原因", trigger: "change" }
    ]
  };

  @Emit("close") private close() {
    this.reset();
  }

  private reset() {
    const form: any = this.$refs['stop-form'];
    form.resetFields();
  }

  private svae() {

  }
}
</script>

<style lang='less' scoped>
</style>
