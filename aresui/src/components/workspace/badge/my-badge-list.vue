<template>
  <section class="components my-badge-list" v-infinite-scroll="loadMore" style="overflow:auto">
    <badge-card
      v-for="{ badgeSerial, badgeKey, badgeShowName, badgeName, badgeIconUrl, grantDate, badgeAdornStatus, achievementDescription } in renderBadgeList"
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
      @refreshFunc="getMyBadgeList"
    ></badge-card>

  </section>
</template>

<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import { State, namespace } from "vuex-class";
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

  private myBadgeList: any = [];
  private renderBadgeList: any = [];
  private isMaxEqualWear: any = false;

  private created() {
    // 获取个人徽章
    this.getMyBadgeList();
  }

  private getMyBadgeList() {
    this.badgeService.getMyBadgeList().subscribe(res => {
      this.myBadgeList = Array.isArray(res.selfShowResp) ? res.selfShowResp : [];
      this.isMaxEqualWear = res.isMaxEqualWear;
      // 初始化第一批渲染数据
      this.refreshRenderList();

    })
  }

  private loadMore() {
    if (this.renderBadgeList.length < this.myBadgeList.length) {
      const count = Math.min(12, this.myBadgeList.length - this.renderBadgeList.length);
      this.renderBadgeList = this.myBadgeList.slice(0, this.renderBadgeList.length + count)
    }
  }
  // 领取徽章后，刷新列表
  private refreshRenderList() {
    if (this.renderBadgeList.length === 0) {
      this.loadMore();
    } else {
      this.renderBadgeList = this.myBadgeList.slice(0, this.renderBadgeList.length);
    }
  }

  private mounted() {
  }

  private beforeDestroy() {
  }
}
</script>

<style lang="less" scoped>
.components.my-badge-list {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
