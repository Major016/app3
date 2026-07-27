<template>
  <section class="component turn-source-button">
    <el-button
      @click="onClickButton"
      class="list-button white-button"
      size="mini"
      type="text"
      v-if="menuChannel !== 44 && menuChannel !== 34"
      >流转申请</el-button
    >
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="流转申请"
      :visible.sync="dialog"
      append-to-body
      width="800px"
    >
      <turn-source-apply
        :applyType="applyType.value"
        :caseIds="[caseId]"
        :fromChannel="fromChannel"
        @close="dialog = false"
      ></turn-source-apply>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import TurnSourceApply from "~/components/apply-component/turn-source-apply.vue";
import { State, namespace } from "vuex-class";
import {
  ApplyType,
  CASE_HALT_CATEGORY,
  MENU_CHANNEL
} from "~/config/enum.config";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    TurnSourceApply
  }
})
export default class TurnSourceButton extends Vue {
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;
  private applyType: any = {};

  private get fromChannel() {
    const telChannel = [MENU_CHANNEL.Tel_team, MENU_CHANNEL.Tel_personal];
    const visitChannel = [MENU_CHANNEL.Visit_personal, MENU_CHANNEL.Visit_team];
    const legalChannel = [MENU_CHANNEL.Legal_personal, MENU_CHANNEL.Legal_team];

    if (telChannel.includes(this.menuChannel)) return "TEL";
    else if (visitChannel.includes(this.menuChannel)) return "VISIT";
    else if (legalChannel.includes(this.menuChannel)) return "LEGAL";
    else return "";
  }

  private onClickButton() {
    this.applyType = ApplyType.turn;
    this.dialog = true;
  }
}
</script>
<style lang="less" scope></style>
