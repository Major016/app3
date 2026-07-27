<template>
  <div v-if="caseBackDialog" class="case-back" data-area-id="500" :data-btn-attach-value="routeQuery.caseNumber">
    <div class="container" @click="interCase" data-btn-id="501">
      <div class="outer-circle">
        <div class="inner-circle"></div>
      </div>
    </div>
    <div class="case-info" @click="interCase" data-btn-id="501">
      <div>姓名：{{ customName }}</div>
      <hr>
      <div>号码：{{ customTel }}</div>
    </div>
    <div class="cancel">
      <i class="icon el-icon-close" @click="closeCase" data-btn-id="502"></i>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { namespace } from "vuex-class";

const caseBack = namespace("case-back");
const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {}
})
export default class WorkSpaceLayout extends Vue {
  @caseBack.State private caseBackDialog;
  @caseBack.State private customName;
  @caseBack.State private customTel;
  @caseBack.State private routeQuery;
  @caseBack.Action private closeCase;

  // 工作台状态
  @caseBack.State private backReadonly;
  @caseBack.State private backEstablished;
  @caseBack.State private backWorkRouter;
  @caseBack.State private backInboundWorkRouter;
  @caseBack.State private backCaseInfo;
  @caseBack.State private backCaseType;

  @SoftphoneMutations.Mutation private setIsReadonly;
  @SoftphoneMutations.Mutation private setIsEstablished;
  @SoftphoneMutations.Mutation private setWorkRouter;
  @SoftphoneMutations.Mutation private setInboundWorkRouter;
  @CollectionWorkbenchStore.Mutation private setBaseCaseInfo;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;

  private interCase() {
    this.setIsReadonly(this.backReadonly)
    this.setIsEstablished(this.backEstablished)
    this.setWorkRouter(this.backWorkRouter)
    this.setInboundWorkRouter(this.backInboundWorkRouter)
    this.setBaseCaseInfo(this.backCaseInfo)
    this.setCaseEventType(this.backCaseType)
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(this.routeQuery.caseNumber)}`,
      query: { ...this.routeQuery, auth: true }
    });
  }
}
</script>

<style lang="less" scoped>
.case-back {
  width: 3%;
  height: 47px;
  background-color: white;
  border-radius: 30px;
  border: 1px solid #DCDFE6;
  display: flex;
  font-size: 13px;
  justify-content: center;
  align-items: center;
  .container {
    flex: 2;
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
    .outer-circle {
      width: 18px;
      height: 18px;
      border: 4px solid #409EFF;
      border-radius: 50%;
      padding: 5px;
      display: flex;
      justify-content: center;
      align-items: center;
      .inner-circle {
        width: 15px;
        height: 15px;
        background-color: #409EFF;
        border-radius: 50%;
      }
    }
  }
  .case-info {
    display: none;
    flex: 6;
    color: #606266;
    cursor: pointer;
    hr {
      margin: 0;
      border-color: #409EFF;
    }
  }
  .cancel {
    display: none;
    flex: 1;
    .icon {
      font-size: 24px;
      cursor: pointer;
      color: #606266;
    }
  }
}
.case-back:hover {
  width: 13%;
  .case-info,
  .cancel {
    display: block;
  }
}
</style>
