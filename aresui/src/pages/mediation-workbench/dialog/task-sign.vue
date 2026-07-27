<!-- 任务标记弹框 -->
<template>
  <section class="component">
    <el-checkbox-group v-model="checkList">
      <el-checkbox v-for="(item, index) in taskList" :disabled="item.paramValue === '0' && !isControl && isAssist" :key="index" :label="item.paramCode">{{item.paramName}}</el-checkbox>
    </el-checkbox-group>
    <div class="confirm-button">
      <el-button class="bgf" @click="emitClose" data-btn-id="213">取消</el-button>
      <el-button @click="save" data-btn-id="212">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {}
})
export default class AddReamrk extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(MedCaseInfoSpaceService) private medCaseInfoSpaceService: MedCaseInfoSpaceService;

  private taskList: any = [];
  private checkList = [];

  @Prop() private passData;
  @Prop() private isControl;
  @Prop() private isAssist;
  @Prop({ type: Number }) private urlid;

  @Emit("close") private emitClose() {
    this.checkList = [];
  }

  private created() {
    this.getTaskList();
  }

  private getTaskList() {
    this.constantConfigService.queryConstant({ parentParamCode: "medTaskTags" }).subscribe(res => {
      this.taskList = Array.isArray(res.content) ? res.content : [];
      this.checkList = this.passData.handworkCode ? this.passData.handworkCode.split(",") : [];
    })
  }

  private reset() {
    this.checkList = [];
  }

  private save() {
    if (this.checkList.length === 0) {
      this.$message("请选择自定义任务标记");
      return;
    }
    const arr = this.checkList.filter(item => {
      const idx = this.taskList.findIndex(i => i.paramCode === item);
      return idx > -1;
    })
    const params = {
      caseNumber: this.$route.params.id,
      handworkCode: arr.join(","),
      urlid: this.urlid
    }
    this.medCaseInfoSpaceService.caseInfoHandWorkCode(params).subscribe(res => {
      this.$emit("success");
      this.emitClose();
    })
  }
}
</script>

<style lang='less' scoped>
</style>
