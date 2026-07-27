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
    InformCentre: () => import("./components/inform-centre.vue"),
    PhoneWork: () => import("./components/phone-work.vue"),
  },
})
export default class MessageFlowingTab extends Vue {
  @State private controlResource;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  private activeTabName = "InformCentre";

  private tabArr: Item[] = [
    {
      label: "电话记录",
      name: "InformCentre",
      btnId: 347,
    },
    {
      label: "短信记录",
      name: "PhoneWork",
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
      case "InformCentre":
        return this.authConfig.informCentre;
      case "PhoneWork":
        return this.authConfig.phoneWork;
      case "AiSms":
        return this.authConfig.aISms;
    }
  }

  private get isAuthComponent() {
    let isAllAuth = 0;
    return this.tabArr.map((item) => {
      const hasAuth =
        (this.controlResource || []).findIndex(
          (x) => x.id === this.authFn(item.name)
        ) > -1;

      if (item.name === "PhoneWork" && hasAuth) {
        this.activeTabName = "PhoneWork";
        isAllAuth += 1;
      }
      if (item.name === "InformCentre" && hasAuth) {
        this.activeTabName = "InformCentre";
        isAllAuth += 1;
      }
      if (item.name === "AiSms" && hasAuth) {
        this.activeTabName = "AiSms";
        isAllAuth += 1;
      }
      if (isAllAuth === 3) {
        this.activeTabName = "InformCentre";
      }
      return hasAuth;
    });
  }

  private get authConfig() {
    return {
      informCentre: 15004007,
      phoneWork: 2023030801,
      aISms: 251560010285,
    };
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
