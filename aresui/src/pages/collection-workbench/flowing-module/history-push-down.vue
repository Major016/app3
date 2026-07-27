<!-- AMQ催收记录 -->
<template>
  <div class="tab-wrapper" ref="history-tab" data-area-id="356" :data-area-attach-value="caseNumber">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search" :traceValues="searchFormTraceValues"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="operationDate" label="操作时间" align="center" width="200px" :formatter="row => $filter.dateTimeFormat(JSON.parse(row.operationDate))"></el-table-column>
      <el-table-column prop="type" label="类别" align="center">
      </el-table-column>
      <el-table-column prop="handle" label="处理" align="center"></el-table-column>
      <el-table-column prop="operationResultDesc" label="结果" align="center" show-overflow-tooltip width="200"></el-table-column>
      <el-table-column prop="contactPersonName" label="联络人" align="center" show-overflow-tooltip></el-table-column>
      <el-table-column prop="contactPhoneNum" label="联系方式" align="center"></el-table-column>
      <el-table-column prop="nickName" label="操作人" align="center"></el-table-column>
      <el-table-column prop="fakeNumber" label="虚拟号" align="center"></el-table-column>
      <el-table-column prop="remark" label="备注" align="center" width="300" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" align="center" width="300">
        <template slot-scope="scope">
          <div>
            <el-button v-auth="auth.a" v-if="
                curPlayIdx != scope.$index && judge(scope.row.phoneRecordSid)
              " @click="playRecord(scope)" type="text" size="mini" style="font-size: 14px;" data-btn-id="359" :data-btn-attach-value="scope.row.phoneRecordSid">播放录音</el-button>
            <audios v-auth="auth.a" ref="audio-el" v-if="curPlayIdx === scope.$index" />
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
import { NetService } from "~/utils/net.service";
import { Prop } from "vue-property-decorator";
import app from "~/config/app.config";
import { workbenchController } from "~/config/server";
import Audios from "~/components/component-audio/audios.vue";
import { getAuthBtn } from '~/utils/case-pool';

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
    Audios
  }
})
export default class HistoryPushDown extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  @State private telCodeList;
  @State private userData;

  @CollectionWorkbenchStore.State private caseInfo;

  @Prop({ default: '' }) private uid;
  @Prop({ default: '' }) private caseNumber;

  private phoneRecordSid = ''
  private flowList = [];

  private startTime = "";

  private endTime = "";

  private pageIndex: any = 1;

  private curPlayIdx: any = -1;

  private pageSize: any = 20;

  private pageSizeOpts: any[] = [20, 30, 50, 100, 200];

  private formModelOption: any = {
    operatorRealName: 'nickName', // 操作人
    type: 'type', // 类别
    contactPersonName: 'contactPersonName', // 联络人
    handle: 'handle', // 处理
    collectionStatus: 'operationResultDesc', // 结果
  };

  private total: any = 0;
  private loading = false
  private auth: any = getAuthBtn(this.$route.query.from);
  private searchFormTraceValues = { search: 357, reset: 358 }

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
    // return id => {
    //   return [
    //     app.url.server,
    //     NetService.generateRequestUrl(
    //       workbenchController.caseFollowSpaceController.queryRecord,
    //       `${this.userData.realName}/${id}`
    //     )
    //   ].join("/");
    // };

    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    //配置请求方式、请求地址以及是否同步

    xhr.open('get', `${app.url.server}api/collectionHistory/queryRecord/${this.userData.realName}/${id}`, true);

    //设置请求结果类型为blob

    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");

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
      // this.pageSize = 20;
    }
    this.loading = true
    const timeSearch: any = this.$refs["time-search"];
    const params = {
      nickName: timeSearch.formInline.nickName, // 操作人
      type: timeSearch.formInline.type, // 类别
      contactPersonName: timeSearch.formInline.contactPersonName, // 联络人
      handle: timeSearch.formInline.handle, // 处理
      operationResultDesc: timeSearch.formInline.operationResultDesc, // 结果
      uid: this.caseInfo.uid || this.uid,
      // uid: "4b703395-02f6-440e-b8da-d71520e154d6",
      startDate: timeSearch.formInline.date
        ? timeSearch.formInline.date[0]
        : "",
      endDate: timeSearch.formInline.date ? timeSearch.formInline.date[1] : "",
      pageNo: this.pageIndex,
      pages: this.pageSize
    };
    if (params.endDate && new Date(params.endDate).getTime() - new Date(params.startDate).getTime() > 31536000000) {
      this.$message('时间跨度不能超过1年！');
      return;
    }
    if (!params.endDate) {
      params.endDate = this.$common.getDateAddZero().join('-') + ' 23:59:59'
      const lastYear = new Date(new Date(params.endDate).getTime() - 31536000000)
      params.startDate = this.$common.getDateAddZero(lastYear).join('-') + ' 00:00:00'
    }
    this.caseFollowSpaceController.queryHistory(params).subscribe(res => {
      this.flowList = res.data;
      this.total = +res.totalPageSizes;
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
    this.pageIndex = 1;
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
