<!-- 催收记录 -->
<template>
  <div
    class="message-flowing-tab"
    data-area-id="346"
    :data-area-attach-value="caseNumber"
  >
    <el-tabs v-model="activeTabName" @tab-click="handleFlowTabsClick">
      <template v-for="item in tabArr">
        <el-tab-pane
          v-if="isAuth(item.name)"
          :key="item.name"
          :label="item.label"
          :name="item.name"
        >
        </el-tab-pane>
      </template>
      <component
        v-if="isAuthComponent[0] || isAuthComponent[1]"
        :is="activeTabName"
        :passData="passData"
        :caseNumber="caseNumber"
        :contactNumber="contactNumber"
        @handleClickAudioText="handleClickAudioText"
        @addSummary="addSummary"
      ></component>
    </el-tabs>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { State } from "vuex-class";

interface Item {
  label: string;
  name: string;
  btnId: number | string;
}

@Component({
  components: {
    MessageFlowingTab: () => import("./components/message-flowing-tab/index.vue"),
    TeleFlowingTab: () => import("./components/tele-flowing-tab.vue"),
  },
})
export default class MediationTab extends Vue {
  @State private controlResource;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  // 当前高亮tab名称
  private activeTabName = "TeleFlowingTab";

  // tabs数据
  private tabArr: Item[] = [
    {
      label: "电话记录",
      name: "TeleFlowingTab",
      btnId: 347,
    },
    {
      label: "短信记录",
      name: "MessageFlowingTab",
      btnId: 351,
    }
  ];
  // 是否有权限
  private isAuth(name) {
    const hasAuth =
      (this.controlResource || []).findIndex(
        (x) => x.id === this.authFn(name)
      ) > -1;

    return hasAuth;
  }
  // 根据tab的name匹配对应的authConfig
  private authFn(name) {
    switch (name) {
      case "TeleFlowingTab":
        return this.authConfig.TeleFlowingTab;
      case "MessageFlowingTab":
        return this.authConfig.MessageFlowingTab;
    }
  }
  // tab的对应的权限id
  private get authConfig() {
    const type = this.$common.getUrlParam("type");
    if (type === "OUTER") {
      return {
      TeleFlowingTab: 1034,
      MessageFlowingTab: 1035,
    };
    } else {
      return {
      TeleFlowingTab: 1029,
      MessageFlowingTab: 1030,
    };
    }
  }

  private get isAuthComponent() {
    let isAllAuth = 0;
    return this.tabArr.map((item) => {
      // 当前tab是否有权限
      const hasAuth =
        (this.controlResource || []).findIndex(
          (x) => x.id === this.authFn(item.name)
        ) > -1;
      // 电话记录是否有权限
      if (item.name === "TeleFlowingTab" && hasAuth) {
        this.activeTabName = "TeleFlowingTab";
        isAllAuth += 1;
      }
      // 短信记录是否有权限
      if (item.name === "MessageFlowingTab" && hasAuth) {
        this.activeTabName = "MessageFlowingTab";
        isAllAuth += 1;
      }
      //  如果都有权限，默认高亮电话记录
      if (isAllAuth === 2) {
        this.activeTabName = "TeleFlowingTab";
      }
      return hasAuth;
    });
  }

  // 点击查看文本按钮触发
  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row)
  }

// 补充总结
  private addSummary(row) {
    this.$emit("addSummary", row)
  }

  //  埋点
  private handleFlowTabsClick(tab) {
    const { name } = tab;
    const item: any = this.tabArr.find((el) => el.name === name);
    window.$$TraceSdk?.trace?.({
      label: item.label,
      xAreaId: 327,
      xBtnId: item.btnId,
      xAreaAttachValue: this.caseNumber,
    });
  }
}
</script>

<style lang="less" scoped>
.message-flowing-tab {
  margin-left: 20px;
}
</style>
