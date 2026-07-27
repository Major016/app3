<template>
  <div class="badge-modal">
    <el-dialog
      class="class_dialog_hospital"
      width="1060px"
      :visible.sync="modalVisible"
      title="荣誉徽章"
      append-to-body
      @close="handleModalClose"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :destroy-on-close="true"
    >
      <section class="component badge-box">
        <template v-if="tabs.length > 0">
          <el-tabs v-model="activeName" @tab-click="handleToggleTab">
            <el-tab-pane
              :key="item.name"
              :label="item.label"
              :name="item.name"
              v-for="item of tabs"
            ></el-tab-pane>
          </el-tabs>
          <keep-alive>
            <component
              :is="activeName"
              class="badge-modal-container"
              :model="model"
            ></component>
          </keep-alive>
        </template>
      </section>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import "~/utils/directives.service";
import { components, authTabs } from '../badge/index';
import { format as DateFormat } from "date-fns";

@Component({
  components: {
    ...components
  }
})
export default class WorkCall extends Vue {
  @Prop({ type: Object, required: true }) private dataSet;
  @Prop({ type: Boolean, default: false }) private modalVisible;

  private dateTime = DateFormat;

  private tabs: any[] = [];

  private activeName: any = 'my-badge-list' // MyBadgeList

  private created() {
    const vm = new Vue();
    const controlResource = vm.$store?.state?.controlResource;
    const isManage = (controlResource || []).findIndex(x => x.id === 251560012260) > -1;
    const hasAuth = tab => (controlResource || []).findIndex(x => {
      // 如果同时拥有我的荣誉墙（一线）、我的荣誉墙（管理），仅展示 我的荣誉墙（管理）Tab
      if (tab.id === 251560012259 &&  x.id === tab.id && isManage) {
        return false;
      } else {
         return x.id === tab.id;
      }
    }) > -1;
    const tabsRes = authTabs.filter(hasAuth);
    this.tabs = tabsRes;
    this.activeName = this.tabs.length > 0 ? this.tabs[0]?.name : '';
  }

  private handleToggleTab(tab, event) {
    this.activeName = tab.name;
    window.$$TraceSdk?.trace?.({
      label: tab.traceName,
      xAreaId: 610,
      xBtnId: tab.traceBtnId,
    });
  }

  private handleModalClose() {
    this.$emit("handleModalClose");
  }
}
</script>

<style lang="less">
.badge-box {
  padding: 0 7px 16px 16px;
  height: 525px;
  // overflow-y: auto;
}
.class_dialog_hospital .el-dialog__headerbtn {
    width: 20px;
    height: 20px;
    right: 5px;
    border: none;
    top: 6px;
}
</style>
