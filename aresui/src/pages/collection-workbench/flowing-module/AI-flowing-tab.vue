<!-- 渠道催记（原AI催记） -->
<template>
  <div class="tab-wrapper" v-loading="loading" ref="AI-tab" data-area-id="361" :data-area-attach-value="caseInfo.caseNumber">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search" :traceValues="searchFormTraceValues"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="collectionAt" label="操作时间" align="center" width="200px" :formatter="row => row.collectionAt && $filter.dateTimeFormat(JSON.parse(row.collectionAt))"></el-table-column>
      <el-table-column prop="collectionType" label="类别" align="center"></el-table-column>
      <el-table-column prop="contactsName" label="联络人" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="contactsTelphone" label="联系方式" align="center"></el-table-column>
      <el-table-column prop="contactTelation" label="联络人类型" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="collectionStatus" label="结果" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="tag" label="标签" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="remark" label="备注" align="center" show-overflow-tooltip ></el-table-column>
      <el-table-column prop="sourceName" label="操作人" align="center"></el-table-column>
      <el-table-column label="操作" align="center" width="260">
        <template slot-scope="scope">
          <div>
            <el-button v-auth="auth.a" v-if="scope && scope.row && curPlayIdx != scope.$index && scope.row.isPlay" @click="playRecord(scope.$index, scope)" type="text" size="mini" style="font-size: 14px;" data-btn-id="364" :data-btn-attach-value="scope.row.callSerial">播放录音</el-button>
            <audios v-auth="auth.a" ref="audio-el" v-if="scope && curPlayIdx === scope.$index" />
            <el-button v-auth="auth.b" v-if="scope && scope.row && scope.row.isPlay" type="text" data-btn-id="365" :data-btn-attach-value="scope.row.callSerial" @click="handleClickAudioText(scope.row)">查看文本</el-button>
          </div>
        </template>
      </el-table-column>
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
import axios from "axios";
import app from "~/config/app.config";
import Audios from "~/components/component-audio/audios.vue";
import { StorageService } from "~/utils/storage.service";
import { getAuthBtn } from '~/utils/case-pool';

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
    Audios
  }
})
export default class AIFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @State private userData;

  @CollectionWorkbenchStore.State private caseInfo;

  private flowList: any = [];

  private startTime = "";

  private endTime = "";

  private pageIndex: any = 1;

  private formModelOption: any = {
    aiType: 'collectionType', // 类别
    contactPersonName: 'contactsName', // 联络人
    collectionStatus: 'collectionStatus', // 结果
  };

  private pageSize: any =20;

  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];

  private total: any = 0;
  private loading = false
  private curPlayIdx: any = -1;
  private auth: any = getAuthBtn(this.$route.query.from);
  private searchFormTraceValues = { search: 362, reset: 363 }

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
      // this.pageSize = 20;
    }
    const timeSearch: any = this.$refs["time-search"];
    const data = {
      collectionType: timeSearch.formInline.collectionType, // 类别
      contactsName: timeSearch.formInline.contactsName, // 联络人
      collectionStatus: timeSearch.formInline.collectionStatus, // 结果
      custNo: this.caseInfo.caseNumber,
      collectionStartAt: timeSearch.formInline.date
        ? timeSearch.formInline.date[0]
        : "",
      collectionEndAt: timeSearch.formInline.date ? timeSearch.formInline.date[1] : "",
      currentPage: this.pageIndex,
      pageSize: this.pageSize
    };
    this.loading = true;
    if(timeSearch.platform === 'NEW') {
      this.caseFollowSpaceController.queryAiCallRecord(data).subscribe(res => {
        if (res) {
          this.curPlayIdx = -1;
          this.loading = false;
          this.flowList = res.infoList;
          this.total = res.recordTotalCount;
        }
      })
    } else if(timeSearch.platform === 'OLD_OUTTER') {
      this.caseFollowSpaceController.queryOutSourceAiFollowup(data).subscribe(res => {
        if (res) {
          this.curPlayIdx = -1;
          this.loading = false;
          this.flowList = res.infoList;
          this.total = res.recordTotalCount;
        }
      })
    } else {
      const token = StorageService.getItem("userToken", StorageService.session) || "";
      axios({
        url: `${app.url.server}api/collectionHistory/outsourcing/realTimeRecords`,
        method: 'post',
        data,
        headers: {
          "X-UserToken": token
        },
      }).then(res => {
        const list: any = [];
        if (res.data) {
          this.curPlayIdx = -1;
          this.loading = false;
          this.flowList = res.data.infoList;
          this.total = res.data.recordTotalCount;
        }
      }).catch((res) => {
        this.$message.error(res?.response?.data?.message || '系统异常，请稍后重试');
      }).finally(() => {
        this.loading = false;
      });
    }
  }

  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row);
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
    this.pageIndex = 1;
    this.pageSize = val;
    this.refresh(1);
  }

  /**
   * 播放录音
   */
  private playRecord(index, scope) {
    this.curPlayIdx = index;
    this.getRecordFile(scope.row.callSerial);
  }

  private getRecordFile(bizSerial) {
    const self: any = this.$refs;
    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    //配置请求方式、请求地址以及是否同步
    xhr.open('get', `${app.url.server}api/collectionHistory/queryAiCallRecordFile?bizSerial=${bizSerial}`, true);

    //设置请求结果类型为blob
    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");
    xhr.setRequestHeader("X-UserToken", token);
    xhr.responseType = 'blob';
    xhr.send();
    //请求成功回调函数
    xhr.onload = function (e) {
      if (this.status === 200) {//请求成功
        getResponse(this.response);
      }
    };
  }

  private getResponse(res) {
    const el: any = this.$refs['audio-el'];
    if (el) {
      el.initSound(res, true);
    }
  }
}
</script>

<style lang="less" scoped>
</style>
