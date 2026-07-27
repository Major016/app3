<template>
  <div class="badge-card">
    <div class="badge-card-left">
      <img :src="badgeIconUrl" />
      <span>{{grantDate}}</span>
    </div>

    <div class="badge-card-right">
      <div class="title">
        {{badgeShowName}}
        <span v-if="badgeAdornStatus==='NOT_RECEIVED'" class="red-dot"></span>
      </div>
      <el-tooltip v-if="hasUserAchievement" :disabled="!hasUserAchievement" effect="dark" placement="top">
        <template #content>
          <div style="width: 200px;">达成值：{{userAchievement || '-'}}</div>
        </template>
        <span class="desc-row ellipsis-row desc-font-size" >{{ badgeName }}，{{ achievementDescription }}</span>
      </el-tooltip>
      <el-tooltip v-else :disabled="!descOverflow" effect="dark" placement="top">
        <template #content>
          <div style="width: 200px;">
            {{badgeName}}，{{achievementDescription}}
          </div>
        </template>
        <span ref="descRef" class="ellipsis-1 desc desc-font-size" @mouseenter="checkOverflow($event)">
            {{ badgeName }}，{{ achievementDescription }}
      </span>
      </el-tooltip>
      <div class="operate-container" v-if="!hasUserAchievement">
        <el-button type="text" v-if="!noOperate && badgeAdornStatus === 'NOT_RECEIVED'" class="operate" @click="handleReceive(badgeSerial, badgeIconUrl)">领取</el-button>
        <el-button type="text" v-if="!noOperate && badgeAdornStatus === 'NOT_WEAR'" class="operate" :disabled="isMaxEqualWear" @click="handleWearStatus({badgeSerial, adornStatus: 1, badgeKey, wearType})">佩戴</el-button>
        <el-button type="text"v-if="!noOperate && badgeAdornStatus === 'WEAR'" class="operate" @click="handleWearStatus({badgeSerial, adornStatus: 0, badgeKey, wearType})">取消佩戴</el-button>
      </div>
     
    </div>

     <el-dialog
      class="receive-dialog"
      :show-close="false"
      :visible.sync="receiveModalVisible"
      title=""
      append-to-body
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :destroy-on-close="true"
    >
      <div class="receive-image">
        <img :src="curReceivedBadgeIconUrl" width="180px" height="180px" />
      </div>
      <div class="receive-button" @click="handleCloseReceiveModal()">开心收下</div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop, Emit } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import CollectionWorkbench from "~/pages/collection-workbench/collection-workbench.vue";
import "~/utils/directives.service";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";
import { BadgeService } from "~/services/common-service/badge.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE} from "~/config/enum.config";

const Softphone = namespace("softphone");
const WorkCallModule = namespace("workCall");

@Component({
  components: {
    CollectionWorkbench
  },
})
export default class MyBadge extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(BadgeService) private badgeService: BadgeService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;

  @WorkCallModule.Mutation private setDialogWorkcall;
  @Prop({ type: String, default: '' }) private badgeSerial;
  @Prop({ type: String, default: '' }) private badgeKey;
  @Prop({ type: String, default: '' }) private badgeIconUrl;
  @Prop({ type: String, default: '' }) private grantDate;
  @Prop({ type: String, default: '' }) private badgeShowName;
  @Prop({ type: String, default: '' }) private badgeName;
  @Prop({ type: String, default: '' }) private achievementDescription;
  @Prop({ type: String, default: '' }) private badgeAdornStatus;
  @Prop({ type: String, default: '' }) private userAchievement;
  @Prop({ type: Number, default: 1 }) private wearType;
  @Prop({ type: Boolean, default: false }) private isMaxEqualWear;
  @Prop({ type: Boolean, default: false }) private noOperate;
  @Prop({ type: Boolean, default: false }) private hasUserAchievement;

  private receiveModalVisible = false;
  private curReceivedBadgeIconUrl = "";
  private descOverflow = false;

  private created() {
  }

  private handleCloseReceiveModal () {
    this.receiveModalVisible = false;
  }

  private handleReceive(badgeSerial, badgeIconUrl) {
    window.$$TraceSdk?.trace?.({
      label: "徽章领取",
      xAreaId: 610,
      xBtnId: 618,
    });
    this.curReceivedBadgeIconUrl = badgeIconUrl;
    this.receiveModalVisible = true;
    // 打开领取弹窗
    this.badgeService.onCollectBadge({badgeSerial}).subscribe(res => {
      this.refreshFunc();
    })
  }

  private checkOverflow(e){
    const el = e.currentTarget
    this.descOverflow = el.scrollWidth > el.clientWidth || el.scrollHeight > el.clientHeight
  }

  private handleWearStatus(params) {
    // wearType: 1 个人，2 团队
    // adornStatus: 0 摘下，1 佩戴
    window.$$TraceSdk?.trace?.({
      label: params?.adornStatus === 1 ? "徽章佩戴" : '徽章取消佩戴',
      xAreaId: 610,
      xBtnId: params?.adornStatus === 1 ? 619 : 620,
    });
    this.badgeService.updateBadgeAdornStatus(params).subscribe(res => {
      this.refreshFunc();
    })
  }

  @Emit("refreshFunc")
  private refreshFunc() {
  }
}
</script>

<style lang="less">
.badge-card {
  width: 300px;
  display: flex;
  border: 1px solid rgb(217, 217, 217);
  border-radius: 6px;
  padding: 8px 16px;
  margin-bottom: 16px;
  height: 97px;

  .badge-card-left {
    display: flex;
    flex-direction: column;
    margin-right: 8px;

    img {
      width: 72px;
      height: 72px;
    }
  }

  .badge-card-right {
    width: 100%;
    display: flex;
    flex-direction: column;

    .title {
      color: #151b26;
      font-size: 14px;
      font-weight: 500;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      position: relative;
      flex-basis: 19px;


      .red-dot {
        position: absolute;
        top: 0;
        right: 0;
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background-color: red;
      }
    }
    .desc {
      flex-basis: 40px; /* 高度= 行高(约19px) * 2 行 */
    }

    .desc-row {
      height: 75px;
    }

    .desc-font-size {
      font-size: 10px;
    }

    // Fix element to the bottom-right corner of the viewport
    .operate-container {
      flex-basis: 38px;
      display: flex;
      justify-content: flex-end;
    }

    .ellipsis-1 {
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 3; /* 两行省略 */
      overflow: hidden;
      white-space: normal;
      word-break: break-word;
    }

    .ellipsis-row {
      /* 固定高度由 .desc-row  控制，这里只处理溢出滚动 */
      overflow-y: auto;
      white-space: normal;
      word-break: break-word;
    }


  }
}

.receive-dialog {
  .el-dialog {
    background-color: transparent;
    text-align: center;
    width: 300px;
    box-shadow: none;

    .el-dialog__body {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }

    .receive-image {
      width: 300px;
      height: 300px;
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;

      &::before {
        content: '';
        width: 100%;
        height: 100%;
        position: absolute;
        top: 0;
        left: 0;
        z-index: -1;
        background-image: url('../../../assets/images/common/badge_receive_bg.png');
        background-repeat: no-repeat;
        background-position: center;
        background-size: 100%;
        animation: rotateBackground 8s linear infinite;
      }
    }

    .receive-button {
      width: 136px;
      height: 41px;
      background: linear-gradient(90deg, #FFFAEB 0%, #FFE79F 100%);
      border: 1px solid #FFFFFF;
      border-radius: 43px;
      line-height: 41px;
      text-align: center;
      margin-top: 30px;
      color: #F06108;
      font-size: 18px;

      &::hover {
        background: linear-gradient(90deg, #FFF1C7 0%, #FFD657 100%);
      }
    }
  }
}

@keyframes rotateBackground {
  0% {
    background-position: 0% 0%;
    transform: rotate(0deg);
  }

  100% {
    background-position: 100% 100%;
    transform: rotate(360deg);
  }
}
</style>
