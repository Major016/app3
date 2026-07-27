<template>
  <section class="component manual-tag panel">
    <tag-component class="tag" />
    <el-button
      @click="onClickTagSet"
      type="text"
      class="btn"
      v-if="!hiddenAction && menuChannel !== 44 && menuChannel !== 34"
      >设置</el-button
    >

    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      title="手工标识"
      :visible.sync="dialog"
      append-to-body
    >
      <manual-tag-set @close="dialog = false"></manual-tag-set>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import TagComponent from "./tag-component.vue";
import ManualTagSet from "./manual-tag-set.vue";
import { CaseInfoService } from "~/services/domain-service/case-info.service";
import { CodePrarmeterService } from "~/services/management-service/code-prarmeter.service";
const CollectionExecutionModule = namespace("collection-execution");
import { State, namespace } from "vuex-class";

@Component({
  components: {
    TagComponent,
    ManualTagSet
  }
})
export default class ManualTag extends Vue {
  @CollectionExecutionModule.State private hiddenAction: boolean;
  @CollectionExecutionModule.State private menuChannel;

  private dialog: boolean = false;

  private onClickTagSet() {
    this.dialog = true;
  }
}
</script>
<style lang="less">
.component.manual-tag {
  display: flex;
  flex-wrap: wrap;
  .box {
    .tag {
      float: left;
    }
    .btn {
      float: left;
      // margin: 7px 0 7px 5px;
    }
  }
}
</style>
