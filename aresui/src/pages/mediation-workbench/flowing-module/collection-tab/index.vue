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
export default class CollectionTab extends Vue {
  @State private controlResource;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  private activeTabName = "TeleFlowingTab";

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

  private isAuth(name) {
    const hasAuth =
      (this.controlResource || []).findIndex(
        (x) => x.id === this.authFn(name)
      ) > -1;

    return hasAuth;
  }

  private authFn(name) {
    switch (name) {
      case "TeleFlowingTab":
        return this.authConfig.TeleFlowingTab;
      case "MessageFlowingTab":
        return this.authConfig.MessageFlowingTab;
    }
  }

  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row)
  }

  private get isAuthComponent() {
    let isAllAuth = 0;
    return this.tabArr.map((item) => {
      const hasAuth =
        (this.controlResource || []).findIndex(
          (x) => x.id === this.authFn(item.name)
        ) > -1;

      if (item.name === "TeleFlowingTab" && hasAuth) {
        this.activeTabName = "TeleFlowingTab";
        isAllAuth += 1;
      }
      if (item.name === "MessageFlowingTab" && hasAuth) {
        this.activeTabName = "MessageFlowingTab";
        isAllAuth += 1;
      }
      if (isAllAuth === 2) {
        this.activeTabName = "TeleFlowingTab";
      }
      return hasAuth;
    });
  }

  private get authConfig() {
    return {
      TeleFlowingTab: 1022,
      MessageFlowingTab: 1023,
    };
  }

  // 补充总结
  private addSummary(row) {
    this.$emit("addSummary", row)
  }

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
