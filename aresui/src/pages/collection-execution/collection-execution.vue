<template>
  <!-- 催收执行页 -->
  <section class="page component collection-execution">
    <div class="top-button-style">
      <div class="tip-style">
      </div>
      <div class="button-style">
        <el-popover
          width="300"
          trigger="hover"
          placement="bottom"
          v-if="callId && !isHangUp"
        >
          <call-bar />
          <el-button
            slot="reference"
            icon="el-icon-microphone"
            class="call-bar-trigger"
            circle
          ></el-button>
        </el-popover>
        <collection-hotkey
          class="collection-hotkey"
          v-if="!hiddenAction"
          :carFrameNo="model.carFrameNo"
          :model="model"
        ></collection-hotkey>
        <el-button @click="back" class="search-button white-button"
          >返回</el-button
        >
      </div>
      <!-- 快捷菜单 -->
    </div>
    <div class="connect-box">
      <div class="information-style">
        <!-- 客户信息 -->
        <div class="customer-style">
          <customer-information :model="model" />
          <!-- 客户下的账户号 -->
          <account-number-under-the-customer :caseInfoList="model.caseInfos" />
        </div>

        <!-- 账户信息 -->
        <div class="account-style">
          <account-information />
        </div>
      </div>

      <tag-model />

      <div class="tel-box">
        <collection-add-list class="add-list-box left-box" />

        <div class="right-box" v-if="!hiddenAction">
          <collection-action-area :topInfo="model" />
        </div>
      </div>

      <collection-history-info></collection-history-info>
    </div>

    <!-- 话术查看 -->
    <el-dialog
      :visible.sync="speechContent"
      @open="$nextTick(() => $refs['speech-content'].refresh())"
      append-to-body
    >
      <speech-content ref="speech-content"></speech-content>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";

import { Dependencies } from "~/core/decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import CollectionAddList from "~/components/collection-execution/collection-add-list.vue";
import CollectionActionArea from "~/components/collection-execution/collection-action-area.vue";
import CollectionHistoryInfo from "~/components/collection-execution/collection-history-info.vue";
import CollectionHotkey from "~/components/collection-execution/collection-hotkey.vue";
import SpeechContent from "~/components/collection-execution/collection-speech/speech-content.vue";
import { State, Mutation, namespace } from "vuex-class";
import { CODE_PARAMETERS } from "~/config/enum.config";
import TagModel from "~/components/collection-execution/tag-model.vue";
const CollectionExecutionModule = namespace("collection-execution");
const workspaceModule = namespace("workspace");
import AccountNumberUnderTheCustomer from "~/components/collection-execution/account-number-under-the-customer.vue";
import CustomerInformation from "~/components/collection-execution/customer-information.vue";
import AccountInformation from "~/components/collection-execution/account-information.vue";
import { UserService } from "~/services/management-service/user.service";
import Telephone from "~/components/collection-execution/collection-add-list/telephone-book.vue";
import CallBar from "~/components/call-center/call-bar.vue";
const callCenterStore = namespace("call-center");

@Component({
  components: {
    CollectionAddList,
    CollectionActionArea,
    CollectionHistoryInfo,
    CollectionHotkey,
    SpeechContent,
    TagModel,
    AccountNumberUnderTheCustomer,
    CustomerInformation,
    AccountInformation,
    Telephone,
    CallBar
  }
})
export default class CollectionExecution extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(UserService)
  private userService: UserService;

  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private hiddenAction: boolean;
  @workspaceModule.Mutation private updatedIsMessageShow;
  @workspaceModule.Mutation private updateMessageBoxVisible;
  @CollectionExecutionModule.Mutation private updatePersonalNo;
  @CollectionExecutionModule.Mutation private updateCaseNo;
  @CollectionExecutionModule.Mutation private updateObjectiveCode;
  @CollectionExecutionModule.Mutation private updateLeaveCode;
  @CollectionExecutionModule.Mutation private updatePersonalName;
  @workspaceModule.State private isMessageShow;
  @callCenterStore.State private callId;
  @callCenterStore.State private isHangUp;
  @callCenterStore.Mutation private updateIsHangUp;

  private speechContent: boolean = false;

  private model: any = {};

  private mounted() {
    this.refreshData();
    this.getObjectiveCode();
    this.getLeaveCodeData();
    this.updateIsHangUp(false);
  }
  private refreshData() {
    this.caseOperatorPageService
      .queryPersonalInfo(this.caseId)
      .subscribe(data => {
        this.updatePersonalNo(data.personalNo);
        this.updateCaseNo(
          data.caseInfos.length ? data.caseInfos[0].caseNumber : ""
        );
        this.updatePersonalName(data.personalName);
        this.model = {
          ...data,
          registeredCapital: this.$filter.toThousands(data.registeredCapital),
          overdueAmount: this.$filter.toThousands(data.overdueAmount),
          latelyPayAmount: this.$filter.toThousands(data.latelyPayAmount),
          income: this.$filter.toThousands(data.income)
        };
      });
  }

  private back() {
    this.$router.back();
    if (this.isMessageShow) {
      this.updateMessageBoxVisible(true);
      this.updatedIsMessageShow(false);
    }
  }
  // 客观码
  private getObjectiveCode() {
    this.userService
      .findAlreadyEffectCodeByType({ code: CODE_PARAMETERS.KG_CODE })
      .subscribe(data => {
        this.updateObjectiveCode(data);
      });
  }

  // 留案原因码
  private getLeaveCodeData() {
    this.userService
      .findAlreadyEffectCodeByType({ code: CODE_PARAMETERS.LA_CODE })
      .subscribe(data => {
        this.updateLeaveCode(data);
      });
  }
}
</script>

<style lang="less" scoped>
.page.collection-execution {
  position: relative;
  min-width: 1580px;

  .box-card {
    margin-top: 8px;
    max-height: 500px;
  }
  .acc-center-body {
    .no-left-padding {
      padding-left: 0;
    }
    .left {
      flex-basis: 400px;
      padding-left: 0;
    }
    .right {
      flex: 1;
      padding-left: 0px;
      padding-right: 0;
    }
  }
  .pending-collection-query {
    position: fixed;
    top: 100px;
    left: 0px;
    z-index: 100;
  }
  // .collection-hotkey {
  //   position: fixed;
  //   top: 150px;
  //   right: 0px;
  //   z-index: 100;
  // }
  .collection-agent-phone {
    position: fixed;
    top: 100px;
    right: 0px;
    z-index: 100;
  }
  .case-list-container {
    .case-list-header {
      padding: 4px;
      min-width: 34px;
      font-size: 14px;
      color: #fff;
      font-weight: bold;
      background: #265bb0;
      text-align: left;
      cursor: pointer;
    }
    top: 120px;
    position: fixed;
    right: 18px;
    z-index: 1000;
    background-color: #fff;
    border-radius: 5px 0 0 5px;
  }
  .case-list-container-left {
    .case-list-header {
      padding: 4px;
      min-width: 34px;
      font-size: 14px;
      color: #fff;
      font-weight: bold;
      background: #265bb0;
      text-align: right;
      cursor: pointer;
    }
    top: 120px;
    position: fixed;
    left: 18px;
    z-index: 1000;
    background-color: #fff;
    border-radius: 5px 0 0 5px;
  }
}
</style>
<style lang="less">
@import "~@/assets/styles/transition.less";

.page.collection-execution {
  display: flex;
  flex-direction: column;
  height: 100vh;
  .connect-box {
    flex: 1;
    overflow-y: scroll;
  }
  .top-button-style {
    height: 36px;
    background: #265bb0;
    padding-left: 5px;
    margin-left: -10px;
    display: flex;
    justify-content: space-between;
    .button-style {
      display: flex;
    }
    .search-button {
      padding: 0;
      height: 28px;
      margin: 5px;
    }
    .call-bar-trigger {
      min-width: unset !important;
      padding: 0 10px !important;
      height: 34px;
    }
  }
  .tip-style {
    color: #fefc7c;
    line-height: 39px;
    i {
      margin: 10px;
    }
  }
  .information-style {
    display: flex;
    .customer-style {
      flex-basis: 510px;
    }
    .account-style {
      flex: 1;
    }
  }
  .acc-center-body {
    font-size: 13px;
    .component.panel {
      border-radius: 3px;
      margin-top: 8px;
      box-shadow: 0px 1px 4px 2px #ebf5ef;
      .data-box {
        .header {
          padding: 0 10px;
        }
      }
      .el-tabs {
        .el-tabs__item {
          height: 26px;
          line-height: 26px;
        }
        .el-tabs__item.is-top {
          // min-width: 80px;
          text-align: center;
          padding: 0 10px;
        }
        .el-tabs__header.is-top {
          .el-tabs__nav-wrap {
            margin-bottom: 0px;
          }
        }
        .el-tabs__header {
          margin: 0 0 10px;
        }
      }
    }
  }
  ::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }
  ::-webkit-scrollbar-thumb {
    width: 8px;
    height: 8px;
    border-radius: 8px;
    background-color: #8d8d8d63;
    &:hover {
      background-color: #8d8d8d;
    }
  }
  ::-webkit-scrollbar-track {
    width: 8px;
    background-color: #f5f5f5;
  }
  .tooitip-div {
    width: 95%;
    display: block;
    height: auto;
    border-bottom: 0;
  }
  .tel-box {
    margin-top: 5px;
    margin-bottom: 5px;
    display: flex;
    .right-box {
      float: left;
      margin-left: 0.5rem;
    }
    .left-box {
      float: left;
      box-shadow: 0px 1px 4px 2px #ebf5ef;
    }
  }
}
</style>
