<template>
  <div class="ai-chat-message">
    <el-dialog
      center
      title="AI对话记录"
      :visible="aiChatMessageVisible"
      @update:visible="close"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      v-dialogDrag
      width="600px"
    >
      <div slot="title" class="dialog-title">
        <span>AI对话记录</span>
        <span class="mini-icon" @click="mini"><i class="el-icon-minus"></i></span>
      </div>
      <el-descriptions :title="undefined">
        <el-descriptions-item label="客户姓名">{{caseInfo.name}}</el-descriptions-item>
        <el-descriptions-item label="客户性别">{{caseInfo.gender}}</el-descriptions-item>
        <el-descriptions-item label="外呼对象">{{caseInfo.callObject}}</el-descriptions-item>
        <el-descriptions-item label="转人工标签">{{Array.isArray(caseInfo.label) ? caseInfo.label.join(',') : ''}}</el-descriptions-item>
      </el-descriptions>
      <div class="chat-content">
        <div v-for="info in asrInfos" :key="info.statementId">
          <!-- 客户 -->
          <div class="word" v-if="info.role === 'C'">
            <el-avatar size="medium" class="user-avatar">客户</el-avatar>
            <div class="info">
              <div class="info-content">{{ info.content }}</div>
              <div class="message-time">
                {{ info.intention }}
              </div>
            </div>
          </div>
          <!-- AI -->
          <div class="word-my" v-else>
            <div class="info">
              <div class="info-content">{{ info.content }}</div>
              <div class="sender-time">
                {{ info.intention }}
              </div>
            </div>
            <el-avatar size="medium" class="user-avatar">AI</el-avatar>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { namespace } from "vuex-class";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { Dependencies } from "~/core/decorator";

const SoftphoneMutations = namespace('softphone');

@Component
export default class WorkPhoneOperate extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;

  @Prop({ type: Object, default: {} }) private caseInfo;
  @Prop() private asrInfos;

  @SoftphoneMutations.State private aiChatMessageVisible;
  @SoftphoneMutations.Mutation private setAiChatMessageVisible;
  @SoftphoneMutations.Mutation private setAiChatMessageMiniVisible;

  private mini() {
    this.setAiChatMessageVisible(false);
    this.setAiChatMessageMiniVisible(true);
  }

  private close() {
    this.setAiChatMessageVisible(false);
    this.setAiChatMessageMiniVisible(false);
  }
}
</script>

<style lang="less" scoped>
.ai-chat-message {
  padding: 0 !important;
}

.el-dialog__wrapper /deep/ .dialog-title {
  position: relative;

  .mini-icon {
    position: absolute;
    right: 28px;
    color: #909399;
    cursor: pointer;

    &:hover {
      color: #409EFF;
    }
    .el-icon-minus {
      &::before {
        font-weight: bold;
        font-size: 14px;
      }
    }
  }
}

.chat-content {
  margin-top: 10px;
  padding: 20px 0;
  max-height: 450px;
  overflow: auto;

  .user-avatar {
    margin-top: 5px;
  }
  .word {
    display: flex;
    margin-bottom: 24px;

    img {
      width: 40px;
      height: 40px;
      border-radius: 50%;
    }
    .info {
      width: 47%;
      margin-left: 10px;
      .message-time {
        font-size: 12px;
        color: rgba(51, 51, 51, 0.8);
        line-height: 20px;
        margin-top: 5px;
      }
      .info-content {
        word-break: break-all;
        display: inline-block;
        padding: 10px;
        font-size: 14px;
        color: #333;
        position: relative;
        margin-top: 8px;
        background: #e8e5e5;
        border-radius: 4px;
      }
      // 小三角形
      .info-content::before {
        position: absolute;
        left: -8px;
        top: 8px;
        content: "";
        border-right: 10px solid #e8e5e5;
        border-top: 8px solid transparent;
        border-bottom: 8px solid transparent;
      }
    }
  }

  .word-my {
    display: flex;
    justify-content: flex-end;
    margin-bottom: 24px;
    img {
      width: 40px;
      height: 40px;
      border-radius: 50%;
    }
    .info {
      width: 90%;
      text-align: right;
      display: flex;
      align-items: flex-end;
      flex-wrap: wrap;
      flex-direction: column;
      .info-content {
        word-break: break-all;
        max-width: 45%;
        padding: 10px;
        font-size: 14px;
        color: #333;
        margin-right: 10px;
        margin-top: 8px;
        position: relative;
        background: #c9d9f3;
        text-align: left;
        border-radius: 4px;
      }
      .sender-time {
        padding-right: 12px;
        padding-top: 5px;
        font-size: 12px;
        color: rgba(51, 51, 51, 0.8);
        margin: 0;
        height: 20px;
      }
      // 小三角形
      .info-content::after {
        position: absolute;
        right: -8px;
        top: 8px;
        content: "";
        border-left: 10px solid #c9d9f3;
        border-top: 8px solid transparent;
        border-bottom: 8px solid transparent;
      }
    }
  }
}
</style>
