<template>
  <section class="components work-ai-call">
    <el-badge is-dot :hidden="!aiDotVisible">
      <a @click="open" data-btn-id="423">
        <svg-icon iconName="aiCall" id="aiCall"></svg-icon>
      </a>
    </el-badge>
    <el-dialog
      v-if="aiCallVisible"
      center
      width="90%"
      :visible="aiCallVisible"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      v-dialogDrag
      class="ai_call_modal"
      append-to-body
      data-area-id="424"
    >
      <div slot="title" class="dialog-title">
        <span>AI辅助</span>
        <span class="refresh-icon" @click="refresh" data-btn-id="425"><i class="el-icon-refresh"></i></span>
        <span class="mini-icon" @click="close" data-btn-id="426"><i class="el-icon-minus"></i></span>
      </div>
      <div v-loading="loading">
        <iframe
          ref="iframeRef"
          title="AI辅助"
          width="100%"
          height="596px"
          frameborder="0"
          :src="iframeUrl"
          @load="iframeLoaded"
        ></iframe>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import CollectionWorkbench from "~/pages/collection-workbench/collection-workbench.vue";
import "~/utils/directives.service";
import WorkCallModal from "./work-call-modal.vue";
import { WORK_TYPE, CALL_TYPE, PEMISSION_TYPE } from "~/config/enum.config";
import app from "~/config/app.config";

const Softphone = namespace("softphone");
const WorkCall = namespace("workCall");
const Workspace = namespace("workspace");

@Component({
  components: {
    CollectionWorkbench,
    WorkCallModal,
  },
})
export default class WorkAiCall extends Vue {
  @State private userData;
  @Softphone.State private aiCallVisible;
  @Workspace.State private aiDotVisible;

  @Softphone.Mutation private setAiCallVisible;
  @WorkCall.Mutation private setDialogWorkcall;
  @Workspace.Mutation private updateAiDotVisible;

  private loading = true;

  @Watch("aiCallVisible", { immediate: true, deep: true })
  private watchSoftphone(val) {
    if (!val) {
      this.loading = true;
      window.removeEventListener("message", this.handleMessage, false);
    }
  }
  private get iframeUrl() {
    return `/aresui/aresui_ai_assist/iframe?agentId=${this.userData.agentId}`;
  }
  private iframeLoaded() {
    const iframeWindow = (this.$refs.iframeRef as any).contentWindow;
    this.loading = false;
    if (iframeWindow) {
      window.addEventListener('message', this.handleMessage, false);
    }
  }
  private handleMessage(event) {
    const row = event.data?.row;
    const { caseNumber }= row || {};

    console.log('onmessage:', event.data?.row, event)
    if (caseNumber) {
      this.toCollectionWorkbench(caseNumber);
    }
  }
  private open() {
    this.setAiCallVisible(true);
    this.setDialogWorkcall(false); // 关闭一键多呼弹窗
    if (this.aiCallVisible) {
      this.updateAiDotVisible(false);
    }
  }
  private close() {
    this.setAiCallVisible(false);
  }
  private refresh() {
    const src = (this.$refs.iframeRef as any)?.src;
    (this.$refs.iframeRef as any).src = src;
    this.loading = true;
  }
  /**
   * @description: 跳转工作台页面
   */
  private toCollectionWorkbench(caseNumber) {
    const query: any = {
      from: WORK_TYPE.TEL_PERSON,
      callType: CALL_TYPE.OUT,
      aiDialog: 'visible',
      permission: PEMISSION_TYPE.TEL_PERSONAL
    };
    const caseNumberEncrypt = this.$common.Encrypt(caseNumber);
    const toPath = `/collection-workbench/${caseNumberEncrypt}`;
    if (this.$route.path !== toPath) {
      this.$router.push({
        path: `/collection-workbench/${caseNumberEncrypt}`,
        query,
      });
    }
  }
}
</script>

<style lang="less">
.components.work-ai-call {
  padding-top: 10px;
  margin-right: 25px;

  #aiCall {
    font-size: 20px !important;
    // margin-bottom: -5px !important;
  }
}

.ai_call_modal {
  .dialog-title {
      position: relative;

      .refresh-icon,
      .mini-icon {
        position: absolute;
        color: #000;
        cursor: pointer;

        &:hover {
          color: #409eff;
        }
        .el-icon-minus {
          &::before {
            font-weight: bold;
            font-size: 18px;
          }
        }
      }
      .refresh-icon {
        right: 28px;
        font-size: 24px;
      }
      .mini-icon {
        right: 0;
        font-size: 20px;
      }
    }
}

</style>
