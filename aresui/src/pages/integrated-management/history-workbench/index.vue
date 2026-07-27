// history-workbench/2021122021512953?uid=uid_20211220215129539452
<!-- 历史工作台 -->
<template>
  <section :key="curKey" class="history-workbench">
    <div class="operat-space">
      <el-tooltip content="返回" placement="bottom" effect="light">
        <div style="margin-left: 8px">
          <div class="icon-button" @click="back">
            <svg-icon iconName="btn-return" color="#ffffff" />
          </div>
        </div>
      </el-tooltip>
    </div>
    <!-- 操作区域 -->
    <div ref="case-tab">
      <el-tabs v-model="activeName" class="case-info-module">
        <el-tab-pane
          :key="item.name"
          :label="item.label"
          :name="item.name"
          v-for="item of tabs"
        ></el-tab-pane>
      </el-tabs>
    </div>
    <keep-alive include="UserInfoTab" :max="10">
      <component
        :auth="{ telecineEdit: 25156001046 }"
        :uid="passData.uid"
        :is="activeName"
        @passData="passOutData"
        :ref="activeName"
        :style="{ minHeight: '375px' }"
      >
      </component>
    </keep-alive>
    <!-- 联系人信息 -->
    <contact-info
      @addSuccessSummary="refreshTelCodeList"
      :caseNumber="passData.caseNumber"
      @addRecordInfo="(obj) => (addRecordInfo = obj)"
      ref="contactInfo"
      :passData="passData"
    >
    </contact-info>

    <!-- 流水区域 -->
    <div id="casePhone">
      <div ref="case-phone-tab">
        <el-tabs v-model="activeNameFlow" class="case-info-module">
          <el-tab-pane
            v-for="item of tabsFlowing"
            :key="item.name"
            :label="item.label"
            :name="item.name"
          ></el-tab-pane>
        </el-tabs>
      </div>
      <component
        v-if="tabsFlowing.length"
        :is="activeNameFlow"
        :ref="activeNameFlow"
      ></component>
    </div>

    <el-backtop target="#app" :bottom="100">
      <img
        src="../../../icon/top1.png"
        width="40px"
        height="50px"
        title="一键回到顶部"
        alt="一键回到顶部"
      />
    </el-backtop>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Watch } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import { addListener, removeListener, launch, stop } from '~/utils/devtoolsDetector';
import { CommonService } from "~/utils/common.service";
import ContactInfo from "./contact-info.vue";

const CollectionWorkbenchStore = namespace("collection-workbench");
const SoftphoneMutations = namespace("softphone");
@Layout("workspace")
@Component({
  components: {
    ContactInfo,
  },
})
export default class HistoryWorkbench extends Vue {
  private curKey = 1;
  private casePhones: any = true;
  private tabs: any[] = [];
  private tabsFlowing: any[] = [];
  private scorlltabs: any[] = [];
  private activeName: string = "history-case-info-tab";
  private activeNameFlow: string = "history-tele-flowing-tab";
  private browserType: any = CommonService.getBrowserType(); // 浏览器
  private keyCodeTime: boolean = false;
  private clearTime: any = null;
  private passData: any = {};
  private addRecordInfo: any = {};

  @State private userData: any;
  @SoftphoneMutations.Mutation private setRecordInfo;

  @Watch("$route") private routeChange(to: any, from: any) {
    if (to.params.id !== from.params.id) {
      this.curKey = new Date().getTime();
    }
  }
  private passOutData(data) {
    this.passData = data;
  }
  private refreshTelCodeList() {
    if (this.$refs["tele-flowing-tab"]) {
      (this.$refs["tele-flowing-tab"] as any).refresh();
    }
  }
  private onDevtoolsChange(isOpen) {
    this.control(isOpen);
  }
  private control(open) {
    if (this.browserType !== 'chrome' && open) {
      this.$router.push('/');
      this.$message.error('禁止违法浏览器调用控制台！');
    }
  }
  private initDevtoolsDetect() {
    addListener(this.onDevtoolsChange);
    launch();
  }
  private mounted() {
    if (process.env.NODE_ENV !== "development") {
      this.initDevtoolsDetect();
    }

    if (!this.userData.isOpenPaste) {
      // 禁止粘贴复制
      let keyCodeTime: any = this.keyCodeTime;
      const $message: any = this.$message;
      let clearTime: any = this.clearTime;
      this.$nextTick(() => {
        const caseTab = this.$refs["case-tab"] as any;
        const casePhoneTab = this.$refs["case-phone-tab"] as any;
        if (caseTab) {
          caseTab.oncopy = () => {
            this.$message.info("禁止复制！");
            return false;
          };
        }
        if (casePhoneTab) {
          casePhoneTab.oncopy = () => {
            this.$message.info("禁止复制！");
            return false;
          };
        }
        document.onkeydown = function (event) {
          if (event.keyCode === 91) {
            clearTimeout(clearTime);
            keyCodeTime = true;
            document.onkeyup = function (e) {
              clearTime = setTimeout(() => {
                keyCodeTime = false;
              }, 10);
            };
            return false;
          }
          if (event.keyCode === 65 && keyCodeTime) {
            $message.info("禁止工作台全局复制！");
            return false;
          }
          if (event.ctrlKey && event.keyCode === 65) {
            //禁用ctrl + a 功能
            $message.info("禁止工作台全局复制！");
            return false;
          }
        };
      });
    }
  }

  private created() {
    delete require.cache[require.resolve("./case-info-module")];
    delete require.cache[require.resolve("./flowing-module")];

    const { tabs } = require("./case-info-module");
    const { tabsFlowing } = require("./flowing-module");
    this.tabs = tabs;
    this.tabsFlowing = tabsFlowing;

    const [firstTab = { name: this.activeName }] = tabs;
    const [firstFlowingTab = { name: this.activeNameFlow }] = tabsFlowing;

    this.activeName = firstTab.name;
    // firstFlowingTab.name
    this.activeNameFlow = firstFlowingTab.name;

    // 清空addRecordInfo,防止切换案件直接总结记录了其他案件通话记录的callId
    this.setRecordInfo();
  }
  private back() {
    this.$router.push("/integrated-management/history-client");
  }
  private beforeDestroy() {
    if (process.env.NODE_ENV !== "development") {
      removeListener(this.onDevtoolsChange);
      stop();
    }
  }
}
</script>

<style lang='less' scoped>
.tab-wrapper {
  padding: 0 20px;
  font-size: 14px;
}
.case-info-module {
  padding: 0 10px;
  margin-top: 10px;
}
.history-workbench {
  position: relative;
}
.operat-space {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  z-index: 1;
  .icon-button {
    padding: 7px 7px;
    background-color: #3582fb;
    color: #ffffff;
    border-color: #3582fb;
    border-radius: 3px;
    cursor: pointer;
    &:not(:first-child) {
      margin-left: 8px;
    }
    &:hover {
      background-color: #0064bf;
    }
    &.disabled {
      background-color: lightgray;
      cursor: not-allowed;
    }
  }
}
.el-backtop {
  width: 40px;
  height: 50px;
  border-radius: 0;
  background: none;
  box-shadow: none;
}
</style>
