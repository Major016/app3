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

  // 展示tab列表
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
  // 根据tab名匹配对应的权限id
  private authFn(name) {
    switch (name) {
      case "InformCentre":
        return this.authConfig.informCentre;
      case "PhoneWork":
        return this.authConfig.phoneWork;
    }
  }
  // 权限
  private get isAuthComponent() {
    let isAllAuth = 0;
    return this.tabArr.map((item) => {
      const hasAuth =
        (this.controlResource || []).findIndex(
          (x) => x.id === this.authFn(item.name)
        ) > -1;
      // 如果是工作手机并且有权限
      if (item.name === "PhoneWork" && hasAuth) {
        this.activeTabName = "PhoneWork";
        isAllAuth += 1;
      }
      // 如果是通知中心并且有权限
      if (item.name === "InformCentre" && hasAuth) {
        this.activeTabName = "InformCentre";
        isAllAuth += 1;
      }
      // 如果工作手机、通知中心都有权限
      if (isAllAuth === 2) {
        this.activeTabName = "InformCentre";
      }
      return hasAuth;
    });
  }

  // 通知中心、工作手机tab对应权限
  private get authConfig() {
    const type = this.$common.getUrlParam("type");
    if (type === "OUTER") {
      return {
      informCentre: 1036,
      phoneWork: 1037,
    }
    } else {
      return {
      informCentre: 1031,
      phoneWork: 1032,
    }
    }
  }
  // 埋点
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
