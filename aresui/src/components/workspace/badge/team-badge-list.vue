<template>
  <section class="components team-badge-list">
    <el-tabs v-model="activeName" @tab-click="handleClick">
      <el-tab-pane label="个人徽章" name="person" traceBtnId="614" v-infinite-scroll="personLoadMore" style="overflow:auto">
        <badge-card
          v-for="{ badgeSerial, badgeKey, badgeShowName, badgeName, badgeIconUrl, grantDate, badgeAdornStatus, achievementDescription } in personRenderBadgeList"
          :key="badgeSerial"
          :badgeSerial="badgeSerial"
          :badgeKey="badgeKey"
          :badgeIconUrl="badgeIconUrl"
          :grantDate="grantDate"
          :badgeName="badgeName"
          :badgeShowName="badgeShowName"
          :badgeAdornStatus="badgeAdornStatus"
          :achievementDescription="achievementDescription"
          :isMaxEqualWear="isMaxEqualWear"
          :wearType=1
          @refreshFunc="getTeamBadgeList"
        ></badge-card>
      </el-tab-pane>
      <el-tab-pane label="团队徽章" name="team" traceBtnId="615" v-infinite-scroll="teamLoadMore" style="overflow:auto">
        <badge-card
          v-for="{ badgeSerial, badgeKey, badgeShowName, badgeName, badgeIconUrl, grantDate, badgeAdornStatus, achievementDescription } in teamRenderBadgeList"
          :key="badgeSerial"
          :badgeSerial="badgeSerial"
          :badgeKey="badgeKey"
          :badgeIconUrl="badgeIconUrl"
          :grantDate="grantDate"
          :badgeName="badgeName"
          :badgeShowName="badgeShowName"
          :badgeAdornStatus="badgeAdornStatus"
          :achievementDescription="achievementDescription"
          :isMaxEqualWear="isMaxEqualWear"
          :wearType=2
          @refreshFunc="getTeamBadgeList"
        ></badge-card>
      </el-tab-pane>
    </el-tabs>

  </section>
</template>

<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import "~/utils/directives.service";
import { Dependencies } from "~/core/decorator";
import { BadgeService } from "~/services/common-service/badge.service";
import BadgeCard from './badge-card.vue';

@Component({
  components: {
    BadgeCard
  },
})
export default class MyBadge extends Vue {
  @Dependencies(BadgeService) private badgeService: BadgeService;

  private activeName: string = 'person';
  private personBadgeList: any = [];
  private personRenderBadgeList: any = [];
  private teamBadgeList: any = [];
  private teamRenderBadgeList: any = [];
  private isMaxEqualWear: any = false;
  private teamErrorMsg: string = '';

  private created() {
    // 获取我的徽章（管理）
    this.getTeamBadgeList();
  }

  private getTeamBadgeList() {
    this.badgeService.getTeamBadgeList().subscribe(res => {
      this.personBadgeList = Array.isArray(res.selfShowResp) ? res.selfShowResp : [];
      this.teamBadgeList = Array.isArray(res.teamShowResp) ? res.teamShowResp : [];
      this.isMaxEqualWear = res.isMaxEqualWear;
      this.teamErrorMsg = res?.teamErrorMsg ?? '';
      this.refreshRenderList();
    })
  }

  // 头部一键多呼icon
  private handleClick(tab, event) {
    window.$$TraceSdk?.trace?.({
      label: tab.label,
      xAreaId: 610,
      xBtnId: tab.traceBtnId,
    });
    this.activeName = tab.name;
    if (tab.name === 'person') {
      this.personLoadMore();
    } else {
      if (this.teamErrorMsg) {
        this.$message.error(this.teamErrorMsg);
        return;
      }
      this.teamLoadMore();
    }
  }

  private personLoadMore() {
    if (this.personRenderBadgeList.length < this.personBadgeList.length) {
      const count = Math.min(6, this.personBadgeList.length - this.personRenderBadgeList.length);
      this.personRenderBadgeList = this.personBadgeList.slice(0, this.personRenderBadgeList.length + count)
    }
  }

  private teamLoadMore() {
    if (this.teamRenderBadgeList.length < this.teamBadgeList.length) {
      const count = Math.min(6, this.teamBadgeList.length - this.teamRenderBadgeList.length);
      this.teamRenderBadgeList = this.teamBadgeList.slice(0, this.teamRenderBadgeList.length + count)
    }
  }

    // 领取徽章后，刷新列表
  private refreshRenderList() {
    if (this.personRenderBadgeList.length === 0) {
      this.personLoadMore();
    } else {
      this.personRenderBadgeList = this.personBadgeList.slice(0, this.personRenderBadgeList.length);
    }
    if (this.teamRenderBadgeList.length === 0) {
      this.teamLoadMore();
    } else {
      this.teamRenderBadgeList = this.teamBadgeList.slice(0, this.teamRenderBadgeList.length);
    }
  }


  private mounted() {
  }

  private beforeDestroy() {
  }
}
</script>

<style lang="less" scoped>
.components.team-badge-list {
  height: 100%;
  .el-tabs {
    width: 100%;
    height: 100%;

    .el-tab-pane {
      display: flex;
      align-items: center;
      gap: 10px;
      flex-wrap: wrap;
    }
    ::v-deep .el-tabs__content {
      height: 80% !important;
      overflow: auto !important;
    }
  }
}
</style>
