<template>
  <section class="component manual-deduction-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >人工划扣</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="人工划扣"
      :visible.sync="dialog"
      append-to-body
      width="800px"
    >
      <manual-deduction-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        @close="dialog = false"
      ></manual-deduction-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import ManualDeductionApply from "~/components/apply-component/manual-deduction-apply.vue";
import { State, namespace } from "vuex-class";
import { ApplyType } from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    ManualDeductionApply
  }
})
export default class ManualDeductionButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;
  private applyType: any = {};

  private onClickButton() {
    this.applyType = ApplyType.repay;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
