<template>
  <section class="components others-badge-box">
    <el-form ref="searchForm" :inline="true" :model="searchForm" class="demo-form-inline">
      <el-form-item label="用户名:">
        <el-input v-model="searchForm.userName" placeholder="请输入用户名"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button @click="onReset">重置</el-button>
        <el-button type="primary" @click="onSubmit">查询</el-button>
      </el-form-item>
    </el-form>

    <div class="others-badge-list" v-infinite-scroll="loadMore" style="overflow:auto" v-if="othersBadgeList.length > 0">
      <badge-card
        v-for="{ badgeSerial, badgeShowName, badgeName, badgeIconUrl, grantDate, achievementDescription } in renderBadgeList"
        :key="badgeSerial"
        :badgeIconUrl="badgeIconUrl"
        :badgeName="badgeName"
        :badgeShowName="badgeShowName"
        :grantDate="grantDate"
        :achievementDescription="achievementDescription"
        noOperate=true
      ></badge-card>
    </div>
    <el-empty  v-if="othersBadgeList.length === 0" description="暂无数据"></el-empty>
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
export default class OthersBadgeList extends Vue {
  @Dependencies(BadgeService) private badgeService: BadgeService;

  private othersBadgeList: any = [];
  private renderBadgeList: any = [];
  private searchForm: any = {};

  private getOthersBadgeList(params) {
    this.badgeService.getOthersBadgeList(params).subscribe(res => {
      this.othersBadgeList = Array.isArray(res) ? res : [];
      this.refreshRenderList();
    })
  }

  // 获取徽章后，刷新列表
  private refreshRenderList() {
    if (this.renderBadgeList.length === 0) {
      this.loadMore();
    } else {
      this.renderBadgeList = this.othersBadgeList.slice(0, this.renderBadgeList.length);
    }
  }

  private loadMore() {
    if (this.renderBadgeList.length < this.othersBadgeList.length) {
      const count = Math.min(6, this.othersBadgeList.length - this.renderBadgeList.length);
      this.renderBadgeList = this.othersBadgeList.slice(0, this.renderBadgeList.length + count)
    }
  }

  private onReset() {
    window.$$TraceSdk?.trace?.({
      label: '他人徽章墙-重置',
      xAreaId: 610,
      xBtnId: 622,
    });
    const form: any = this.$refs.searchForm;
    form.resetFields();
    this.searchForm = {};
    this.othersBadgeList = [];
    this.renderBadgeList = [];
  }

  private onSubmit() {
    window.$$TraceSdk?.trace?.({
      label: '他人徽章墙-查询',
      xAreaId: 610,
      xBtnId: 621,
    });
    this.getOthersBadgeList(this.searchForm);
  }
}
</script>

<style lang="less" scoped>
.others-badge-box {
  height: 100%;
  .others-badge-list {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
    overflow: auto;
    max-height: 82%;
  }
}
</style>
