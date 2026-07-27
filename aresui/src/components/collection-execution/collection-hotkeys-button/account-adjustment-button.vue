<template>
  <section class="component account-adjustment-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >案件调整申请</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      show-close
      title="案件调整申请"
      :visible.sync="dialog"
      append-to-body
      width="500px"
      @open="
        $nextTick(() => {
          $refs['account-adjustment-apply'].getCaseTagList();
        })
      "
    >
      <account-adjustment-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        :topInfo="topInfo"
        @close="dialog = false"
        ref="account-adjustment-apply"
      ></account-adjustment-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import AccountAdjustmentApply from "~/components/apply-component/account-adjustment-apply.vue";
import { State, namespace } from "vuex-class";
import { ApplyType, CASE_HALT_CATEGORY } from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    AccountAdjustmentApply
  }
})
export default class AccountAdjustmentButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @Prop() private topInfo;
  private dialog: boolean = false;
  private applyType: any = {};

  private onClickButton() {
    this.applyType = ApplyType.derate;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
