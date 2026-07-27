<template>
  <section class="components my-badge">
    <div
      @click="handleOpenBadgeModal"
      class="badge-container"
      data-area-id="610"
    >
      <span>我的徽章 </span>
      <!-- 未佩戴徽章时展示默认图 -->
      <el-tooltip v-if="myAdornBadgeList.length === 0"  effect="light" content="您未佩戴任何徽章" placement="top">
        <svg-icon iconName="badge-default"  :customStyle="'width:28px; height: 28px;'"/>
      </el-tooltip>

       <!-- 有佩戴徽章时，仅展示前x个徽章 -->
      <el-popover
        v-if="myAdornBadgeList.length > 0"
        placement="bottom"
        popper-class="my-badge-popover"
        trigger="hover">
        <!-- 鼠标悬浮，展示全部徽章 -->
        <div v-if="myAdornBadgeList.length > 0" class="my-adorn-badge-list-all">
          <img
            class="adorn-badge-image-all"
            v-for="{ badgeKey, badgeShowName, badgeIconUrl } in myAdornBadgeList"
            :key="badgeKey"
            :src="badgeIconUrl"
            :title="badgeShowName"
            :alt="badgeShowName"
            width="28px"
            height="28px"
          />
        </div>

        <div slot="reference">
          <img
            class="adorn-badge-image"
            v-for="{ badgeKey, badgeShowName, badgeIconUrl } in myAdornBadgeList.slice(0, badgeConfig)"
            :key="badgeKey"
            :src="badgeIconUrl"
            :title="badgeShowName"
            :alt="badgeShowName"
          />
        </div>
      </el-popover>
    </div>
    <badge-modal
      v-if="badgeModalVisible"
      ref="badge-modal"
      :modalVisible="badgeModalVisible"
      :dataSet="workCallData.dataSet"
      @handleModalClose="handleModalClose"
    />
  </section>
</template>

<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
import CollectionWorkbench from "~/pages/collection-workbench/collection-workbench.vue";
import "~/utils/directives.service";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";
import { BadgeService } from "~/services/common-service/badge.service";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import BadgeModal from "./badge/badge-modal.vue";
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE} from "~/config/enum.config";

const Softphone = namespace("softphone");
const WorkCallModule = namespace("workCall");

@Component({
  components: {
    CollectionWorkbench,
    BadgeModal,
  },
})
export default class MyBadge extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(BadgeService) private badgeService: BadgeService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @State private userData;
  @State((state) => state.workCall) private workCallData;

  private myAdornBadgeList: any = {};
  private badgeConfig: any = 0;
  private badgeModalVisible: boolean = false;
  private created() {
    // 获取我佩戴的徽章
    this.getMyAdornBadge();
    this.getBadgeConfig();
  }


  private getBadgeConfig() {
    this.badgeService.getBadgeConfig({configCode: 'aresBadgeShowMaxCount'}).subscribe(res => {
      this.badgeConfig = res ?? 0;
    })
  }

  private getMyAdornBadge() {
    this.badgeService.getMyAdornBadgeList().subscribe(res => {
      console.log('debug **** getMyAdornBadgeList', res)
      this.myAdornBadgeList = Array.isArray(res) ? res : [];
    })
  }

  // 我的徽章点击
  private handleOpenBadgeModal() {
    this.badgeModalVisible = true;
    window.$$TraceSdk?.trace?.({
      label: "我的徽章",
      xAreaId: 610,
      xBtnId: 611,
    });
  }

  // 关闭弹窗按钮
  private handleModalClose() {
    this.badgeModalVisible = false;
    // 弹窗关闭，刷新我佩戴的徽章，获取最新数据
    this.getMyAdornBadge();
  }

  private mounted() {
  }

  private beforeDestroy() {
  }
}
</script>

<style lang="less">
.components.my-badge {
  margin-right: 25px;

  .badge-container {
    height: 100%;
    display: flex;
    align-items: center;
    font-size: 14px;

    .adorn-badge-image {
      width: 28px;
      height: 28px;
      margin: 0 4px;
    }

    .badge-default-image {
      width: 28px;
      height: 28px;
      margin-left: 8px;
    }
  }

}  
.my-badge-popover {
    position: absolute;
    background: #fff;
    border: 1px solid #EBEEF5;
    padding: 12px;
    z-index: 2000;
    color: #606266;
    line-height: 1.4;
    text-align: justify;
    font-size: 14px;
    box-shadow: 0 2px 12px rgba(0,0,0,.1);
    word-break: break-all;
    min-width: 0;
    max-width: 160px !important;
    min-height: 0px !important;
}

.my-adorn-badge-list-all {
  // width: 110px;
  padding: 0 12px;
  display: flex;
  justify-content: flex-start;
  flex-wrap: wrap;
  gap: 8px;

  .adorn-badge-image-all {
    width: 28px;
    height: 28px;
  }
}
</style>
