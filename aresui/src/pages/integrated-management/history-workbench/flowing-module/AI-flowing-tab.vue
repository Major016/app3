<!-- AI催记 -->
<template>
  <div class="tab-wrapper" v-loading="loading" ref="AI-tab">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="collectionAt" label="操作时间" align="center" width="200px" :formatter="row => $filter.dateTimeFormat(JSON.parse(row.collectionAt))"></el-table-column>
      <el-table-column prop="collectionType" label="类别" align="center"></el-table-column>
      <el-table-column prop="collectionStatus" label="结果" align="center" show-overflow-tooltip width="200"></el-table-column>
      <el-table-column prop="contactsName" label="联络人" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="contactsTelphone" label="联系方式" align="center"></el-table-column>
      <el-table-column prop="sourceName" label="操作人" align="center"></el-table-column>
    </el-table>
    <el-pagination :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import TimeSearch from "~/components/common/time-search.vue";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { namespace, State } from "vuex-class";
import {StorageService} from "~/utils/storage.service";
import axios from "axios";
import app from "~/config/app.config";

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
  }
})
export default class AIFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  @State private telCodeList;
  @State private userData;

  @CollectionWorkbenchStore.State private caseInfo;

  private flowList = [];

  private startTime = "";

  private endTime = "";

  private pageIndex: any = 1;

  private formModelOption: any = {
  };

  private pageSize: any = 20;

  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];

  private total: any = 0;
  private loading = false

  private mounted() {
    (this.$refs['AI-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
  }

  private refresh(index?) {
    if (!index) {
      this.pageIndex = 1;
      this.pageSize = 20;
    }
    const timeSearch: any = this.$refs["time-search"];
    const data = {
      collectionType: timeSearch.formInline.collectionType, // 类别
      contactsName: timeSearch.formInline.contactsName, // 联络人
      collectionStatus: timeSearch.formInline.collectionStatus, // 结果
      custNo: this.$route.params.id,
      collectionStartAt: timeSearch.formInline.date
        ? timeSearch.formInline.date[0]
        : "",
      collectionEndAt: timeSearch.formInline.date ? timeSearch.formInline.date[1] : "",
      currentPage: this.pageIndex,
      pageSize: this.pageSize
    };
    this.loading = true;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    axios({
      url: `${app.url.server}api/collectionHistory/outsourcing/records`,
      method: 'post',
      data,
      headers: {
        "X-UserToken": token
      },
    }).then(res => {
      const list: any = [];
      if (res.data) {
        this.loading = false;
        this.flowList = res.data.infoList;
        this.total = res.data.recordTotalCount;
      }
    }).catch((res) => {
      this.$message.error(res.response.data.message);
    });
  }

  private getSearchDate(date) {
    const passdata = { ...date };
    this.startTime = passdata.date ? passdata.date[0] : "";
    this.endTime = passdata.date ? passdata.date[1] : "";
  }
  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(1);
  }

  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh(1);
  }

}
</script>

<style lang="less" scoped>
</style>
