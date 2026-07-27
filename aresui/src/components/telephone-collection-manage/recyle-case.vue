<!-- 手动回收 -->
<template>
  <div>
    <p>选中案件数量：{{selectedCaseSum}}；仅有普通催收员案件数量：{{mainSum}}；仅有协催催收员案件数：{{helpSum}};
      两者均有案件数：{{mainAndHelpSum}}
    </p>
    <span>回收案件：</span>
    <el-radio-group v-model="type" style="margin-top: 5px;">
      <!-- <el-radio :label="1" :disabled="mainSum === 0">回收普通</el-radio> -->
      <el-radio :label="2" :disabled="helpSum === 0 && mainAndHelpSum === 0">回收协催</el-radio>
      <el-radio :label="3" :disabled="mainAndHelpSum === 0 && mainSum === 0">两者均回收</el-radio>
    </el-radio-group>
    <div class="operate-buttons">
      <el-button @click="close" class="bgf" :data-btn-id="traceValues.cancel">取消</el-button>
      <el-button @click="confirm" :data-btn-id="traceValues.confirm">确定</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";

@Component({
  components: {}
})
export default class RecyleCase extends Vue {
  @Dependencies(CaseApplyRecordService) private caseApplyRecordService: CaseApplyRecordService;

  @Prop() private selectionList: any;
  @Prop({ default: 0 }) private selectedCaseSum;
  @Prop({ default: 0 }) private mainSum;
  @Prop({ default: 0 }) private helpSum;
  @Prop({ default: 0 }) private mainAndHelpSum;
  @Prop({ type: Number }) private urlid;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private type: any = null;

  private confirm() {
    if (!this.type) {
      this.$message("请选择回收方式");
      return;
    }
    const params = {
      type: this.type,
      caseNumber: this.selectionList.map(item => item.caseNumber)
    }
    this.caseApplyRecordService.handRecover({ ...params, urlid: this.urlid}).subscribe(res => {
      if (res.result === '200') {
        this.$message.success("操作成功")
        this.close();
        this.$emit("success");
      }
    })
  }

  private close() {
    this.$emit("close");
  }

  private reset() {
    this.type = null;
  }
}
</script>

<style lang='less' scoped>
</style>
