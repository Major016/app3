<template>
  <div class="lifecycle-pressure-modal">
    <el-dialog
      title="生命周期"
      :visible.sync="LifecyclePressureModalVisible"
      width="50%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      data-area-id="182"
      :data-area-attach-value="caseNumber"
      :before-close="onBeforeClose"
    >
      <el-tabs type="card" v-model="componentId" @tab-click="handleClick">
        <el-tab-pane
          v-for="item in tabArr"
          :label="item.label"
          :name="item.name"
          :key="item.name"
          :data-btn-id="item.btnId"
        />
        <div class="lifecycle-pressure-content">
          <keep-alive>
            <component :is="componentId" :uid="uid" />
          </keep-alive>
        </div>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {
    TimeTab: () => import("./components/time-tab.vue"),
    ToolTab: () => import("./components/tool-tab.vue"),
  },
})
export default class LifecyclePressureModal extends Vue {
  @Prop({ type: String, default: "" }) private uid;

  @Prop({ type: String, default: "" }) private caseNumber;

  private LifecyclePressureModalVisible = false;

  private componentId = "TimeTab";

  private tabArr = [
    {
      name: "TimeTab",
      label: "时间优先",
    },
    {
      name: "ToolTab",
      label: "工具优先",
    },
  ];

  private handleClick(tab) {
    const { name } = tab;
    if (name === "TimeTab") {
      window.$$TraceSdk?.trace?.({ label: '时间优先', xAreaId: 182, xBtnId: 184, xAreaAttachValue: this.caseNumber })
    } else {
      window.$$TraceSdk?.trace?.({ label: '工具优先', xAreaId: 182, xBtnId: 185, xAreaAttachValue: this.caseNumber })
    }
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 182, xBtnId: 183, xAreaAttachValue: this.caseNumber })
  }
}
</script>

<style lang="less">
.lifecycle-pressure-content {
  padding-right: 30px;
  max-height: 520px;
  overflow-y: scroll;

  .el-empty {
    padding: 0;
    .el-empty__image {
      width: 70px;
    }
  }
}
</style>
