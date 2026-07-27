<template>
  <section class="component reduction-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >减免申请</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="减免申请"
      :visible.sync="dialog"
      append-to-body
      width="800px"
    >
      <reduction-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        @close="dialog = false"
      ></reduction-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import ReductionApply from "~/components/apply-component/reduction-apply.vue";
import { State, namespace } from "vuex-class";
import { ApplyType, CASE_HALT_CATEGORY } from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    ReductionApply
  }
})
export default class ReductionButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;
  private applyType: any = {};

  private onClickButton() {
    this.applyType = ApplyType.derate;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
