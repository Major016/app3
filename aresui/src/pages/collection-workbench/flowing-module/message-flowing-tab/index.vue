<!-- 短信流水 -->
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
        v-if="isAuthComponent && isAuthComponent.length >0"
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
    AiSms: () => import("./components/ai-sms.vue"),
    CloudSms: () => import("./components/cloud-sms.vue"),
  },
})
export default class MessageFlowingTab extends Vue {
  @State private controlResource;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  private activeTabName = "";

  private tabArr: Item[] = [
    {
      label: "通知中心",
      name: "InformCentre",
      btnId: 347,
    },
    {
      label: "工作手机",
      name: "PhoneWork",
      btnId: 351,
    },
    {
      label: "云手机",
      name: "CloudSms",
      btnId: 507,
    },
    {
      label: "AI交互短信",
      name: "AiSms",
      btnId: '',
    },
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
      case "CloudSms":
        return this.authConfig.CloudSms;
      case "AiSms":
        return this.authConfig.aISms;
    }
  }

 private get isAuthComponent() {
  let firstAuthorizedTab:any = null;
  const list = this.tabArr?.map((item, index) => {
    const hasAuth =
      (this.controlResource || []).findIndex(
        (x) => x.id === this.authFn(item?.name)
      ) > -1;

    // 记录第一个有权限的标签（按数组顺序）
    if (hasAuth && firstAuthorizedTab === null) {
      firstAuthorizedTab = item.name;
    }

    return hasAuth;
  });

  // 如果当前激活的标签没有权限，或者为默认值，则切换到第一个有权限的标签
  const currentTabHasAuth = this.tabArr?.some(
    (item, index) =>
      item?.name === this?.activeTabName && list[index]
  );

  if ((!currentTabHasAuth || this.activeTabName === "InformCentre") && firstAuthorizedTab) {
    this.activeTabName = firstAuthorizedTab;
  }
  return list?.filter(item => item);
}

  private get authConfig() {
    const type = this.$common.getUrlParam("type");
    if (type === "OUTER") {
      return {
        informCentre: 16004007,
        phoneWork: 2023030803,
        aISms: 251560010286,
        CloudSms: 251560010324,
      };
    } else {
      return {
        informCentre: 15004007,
        phoneWork: 2023030801,
        aISms: 251560010285,
        CloudSms: 251560010325,
      };
    }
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
