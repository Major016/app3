<template>
  <el-dialog
    width="700px"
    title="签署进展查看"
    :visible.sync="progressVisiable"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="progressVisiable = false"
    data-area-id="304"
    :before-close="onBeforeClose"
    :data-area-attach-value="rowItem.id"
  >
    <section class="component">
      <div class="block">
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in progressList"
            :key="index"
            timestamp=""
            color="#409eff"
          >
            <div>
              <span> {{ item.time }}　{{ item.event }}　 </span>
              <span style="color: #409eff">{{ item.description }} </span>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <div class="confirm-button">
        <el-button @click="handleSubmitForm" data-btn-id="305"> 补发通知 </el-button>
        <el-button class="bgf" @click="progressVisiable = false" data-btn-id="306">
          取 消
        </el-button>
      </div>
    </section>
  </el-dialog>
</template>
  <script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";

@Component
export default class ProgressModal extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;

  @Prop({ type: Array, default: () => [] }) private progressList;
  @Prop({ type: String, default: "" }) private businessNo;
  @Prop({ type: Object, default: () => {} }) private rowItem;

  private progressVisiable = false;

  private handleSubmitForm() {
    this.strengthenNotary
      .sendSms({ businessNo: this.businessNo })
      .subscribe((res) => {
        if (res.code === 200) {
          this.$message.success("赋强公证通知消息补发成功！");
          this.progressVisiable = false;
        }
      });
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 304, xBtnId: 307, xAreaAttachValue: this.rowItem.id });
  }
}
</script>

  <style lang="less" scoped>
</style>
