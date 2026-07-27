<!-- AMQ催收记录 -->
<template>
  <div class="tab-wrapper" ref="history-tab">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="operationDate" label="操作时间" align="center" width="200px" ></el-table-column>
      <el-table-column prop="collectionActivitive" label="类别" align="center">
      </el-table-column>
      <el-table-column prop="collectionCategory" label="处理" align="center"></el-table-column>
      <el-table-column prop="operationResultDesc" label="结果" align="center" show-overflow-tooltip width="200"></el-table-column>
      <el-table-column prop="contactPersonName" label="联络人" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="contactPhoneNum" label="联系方式" align="center"></el-table-column>
      <el-table-column prop="nickName" label="操作人" align="center"></el-table-column>
      <el-table-column prop="fakeNumber" label="虚拟号" align="center"></el-table-column>
      <el-table-column prop="remark" label="备注" align="center" width="300" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="300">
        <template slot-scope="scope">
          <div>
            <el-button v-auth="auth" v-if="
                curPlayIdx != scope.$index && judge(scope.row.phoneRecordSid)
              " @click="playRecord(scope)" type="text" size="mini" style="font-size: 14px;">播放录音</el-button>
            <audios v-auth="auth" ref="audio-el" v-if="curPlayIdx === scope.$index" />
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
import { HistoryWorkbenchService } from '~/services/collection-workbench/history-workbench.service'
import Audios from "~/components/component-audio/audios.vue";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { getAuthBtn } from './tele-flowing-tab.vue'

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
    Audios
  }
})
export default class HistorysPushDown extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(HistoryWorkbenchService) private historyWorkbenchService: HistoryWorkbenchService

  @State private telCodeList;
  @State private userData;

  @CollectionWorkbenchStore.State private caseInfo;

  private phoneRecordSid = ''
  private flowList = [];

  private startTime = "";

  private endTime = "";

  private pageIndex: any = 1;

  private curPlayIdx: any = -1;

  private pageSize: any = 20;

  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];

  private formModelOption: any = {
  };

  private total: any = 0;
  private loading = false

  private auth: any = getAuthBtn(this.$route.query.from);

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(
        item => item.telephoneCode === code
      );
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    };
  }

  private getResponse(res) {
    const el: any = this.$refs['audio-el'];
    if (el) {
      el.initSound(res, true);
    }
  }

  private getRecordFile(id) {
    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    //配置请求方式、请求地址以及是否同步

    xhr.open('get', `${app.url.server}api/collectionHistory/queryRecord/${this.userData.realName}/${id}`, true);

    //设置请求结果类型为blob

    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");

    xhr.setRequestHeader("X-UserToken", token);

    xhr.responseType = 'blob';

    xhr.send();
    //请求成功回调函数
    xhr.onload = function (e) {
      if (this.status === 200) {//请求成功
        //获取blob对象地址，并把值赋给容器
        getResponse(this.response);
      }
    };
  }
  private judge(data) {
    return (data && data.indexOf && data.indexOf("-") !== -1);
  }
  private mounted() {
    (this.$refs['history-tab'] as any).oncopy=() => {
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
    const params = {
      startDate: timeSearch.formInline.date
        ? timeSearch.formInline.date[0]
        : "",
      endDate: timeSearch.formInline.date ? timeSearch.formInline.date[1] : "",
      custId: this.$route.params.id,
      uid: this.$route.query.uid,
      pageNum: this.pageIndex - 1,
      pageSize: this.pageSize
    };
    if (params.endDate && new Date(params.endDate).getTime() - new Date(params.startDate).getTime() > 31536000000) {
      this.$message('时间跨度不能超过1年！');
      return;
    }
    if (!params.endDate) {
      params.endDate = this.$common.getDateString().replace(/\//g, '-') + ' 23:59:59'
      params.startDate = new Date(new Date(params.endDate).getTime() - 31536000000).toLocaleDateString().replace(/\//g, '-') + ' 00:00:00'
    }

    this.loading = true
    this.historyWorkbenchService
            .queryCollectionHistoryCustDetail(params)
            .subscribe(data => {
                this.flowList = data.infoList;
                this.total = data.recordTotalCount;
                this.loading = false
            });
  }

  private getSearchDate(date) {
    const passdata = { ...date };
    this.startTime = passdata.date ? passdata.date[0] : "";
    this.endTime = passdata.date ? passdata.date[1] : "";
  }

  private playRecord(scope) {
    this.getRecordFile(scope.row.phoneRecordSid);
    this.curPlayIdx = scope.$index;
    this.phoneRecordSid = scope.row.phoneRecordSid
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(1);
  }

  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh(1);
  }

  private onContextMenus(e) {
    e.preventDefault();
    return false;
  }
}
</script>

<style lang="less" scoped>
audio::-webkit-media-controls {
  overflow: hidden !important
}
audio::-webkit-media-controls-enclosure {
  width: calc(100% + 32px);
  margin-left: auto;
}
</style>
