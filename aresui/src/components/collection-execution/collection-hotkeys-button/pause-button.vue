<template>
  <section class="component pause-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >停催申请</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="停催申请"
      :visible.sync="dialog"
      append-to-body
      width="800px"
    >
      <pause-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        :otherData="otherModel"
        @close="dialog = false"
      ></pause-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import PauseApply from "~/components/apply-component/pause-apply.vue";
import { State, namespace } from "vuex-class";
import { ApplyType, CASE_HALT_CATEGORY } from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    PauseApply
  }
})
export default class PauseButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;
  private applyType: any = {};
  private otherModel = {
    caseHaltCategory: CASE_HALT_CATEGORY.CASE_HALT
  };

  private onClickButton() {
    this.applyType = ApplyType.pause;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
