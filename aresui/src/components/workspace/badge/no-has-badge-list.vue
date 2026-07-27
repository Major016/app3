<template>
  <section class="components no-has-badge-list" v-infinite-scroll="loadMore" style="overflow:auto">
    <badge-card
      v-for="{ badgeSerial, badgeShowName, badgeName, badgeIconUrl, achievementDescription, userAchievement } in renderBadgeList"
      :key="badgeSerial"
      :badgeIconUrl="badgeIconUrl"
      :badgeName="badgeName"
      :badgeShowName="badgeShowName"
      :achievementDescription="achievementDescription"
      :userAchievement="userAchievement"
      noOperate=true
      hasUserAchievement=true
    ></badge-card>

    <el-empty v-if="notHaveBadgeList.length === 0" description="暂无数据"></el-empty>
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
export default class NoHasBadgeList extends Vue {
  @Dependencies(BadgeService) private badgeService: BadgeService;

  private notHaveBadgeList: any = [];
  private renderBadgeList: any = [];

  private created() {
    // 获取我佩戴的徽章
    this.getNotHaveBadgeList();
  }

  private getNotHaveBadgeList() {
    this.badgeService.getNotHaveBadgeList().subscribe(res => {
      this.notHaveBadgeList = Array.isArray(res) ? res : [];
    })
  }

  private loadMore() {
    if (this.renderBadgeList.length < this.notHaveBadgeList.length) {
      const count = Math.min(6, this.notHaveBadgeList.length - this.renderBadgeList.length);
      this.renderBadgeList = this.notHaveBadgeList.slice(0, this.renderBadgeList.length + count)
    }
  }

  private mounted() {
  }

  private beforeDestroy() {
  }
}
</script>

<style lang="less" scoped>
.components.no-has-badge-list {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  max-height: 91%;

  .el-empty {
    margin: 0 auto;
  }
}
</style>
