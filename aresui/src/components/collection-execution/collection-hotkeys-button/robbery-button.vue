<template>
  <section class="component robbery-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >抢案共享</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="抢案共享"
      :visible.sync="dialog"
      append-to-body
      width="800px"
    >
      <robbery-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        @close="dialog = false"
      ></robbery-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import RobberyApply from "~/components/apply-component/robbery-apply.vue";
import { State, namespace } from "vuex-class";
import { ApplyType, CASE_HALT_CATEGORY } from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    RobberyApply
  }
})
export default class RobberyButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;
  private applyType: any = {};

  private onClickButton() {
    this.applyType = ApplyType.robbery;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
