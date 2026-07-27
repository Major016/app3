<!-- 电话码流水 -->
<template>
  <div class="tab-wrapper" ref="tele-tab">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" ref="time-search" :dateRequired="true" :defaultDateRange="7"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="operatorTime" label="操作时间" align="center" width="200px"></el-table-column>
       <el-table-column prop="callTypeDesc" label="呼叫类型" align="center">
        <!-- <template slot-scope="scope">
          <span>{{getCallTypes(scope.row.callType)}}</span>
        </template> -->
      </el-table-column>
      <el-table-column prop="contName" label="联系人姓名" align="center" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="relationShip" label="社会关系" align="center"></el-table-column>
      <el-table-column prop="targetPhone" label="电话号码" align="center"></el-table-column>
      <el-table-column prop="phoneCode" label="电话码" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
        </template>
      </el-table-column>
      <el-table-column prop="operatorRealName" label="操作人" align="center"></el-table-column>
      <el-table-column prop="followContent" label="备注" align="center" width="300" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="客户特征" prop="attributeList" align="center" width="150" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{getSelfTag(scope.row.attributeList)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="300">
        <template slot-scope="scope">
          <div>
            <el-button v-auth="auth" v-if="curPlayIdx != scope.$index && scope.row.recordFileUrl === 'Y' && scope.row.isPlay" @click="playRecord(scope.$index, scope)" type="text" size="mini" style="font-size: 14px;">播放录音</el-button>
            <audios v-auth="auth" ref="audio-el" v-if="curPlayIdx === scope.$index && scope.row.recordFileUrl === 'Y'" />
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import TimeSearch from '~/components/common/time-search.vue';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { namespace, State } from 'vuex-class';
import { TelCodeManageService } from "~/services/management-service/tel-code-manage.service";
import { StorageService } from "~/utils/storage.service";
import { FOLLOWUP_CALL_TYPE } from "~/config/enum.config";
import Audios from "~/components/component-audio/audios.vue";
import clonedeep from 'lodash.clonedeep';
import app from "~/config/app.config";

@Component({
  components: {
    TimeSearch,
    Audios
  }
})
export default class HistoryTeleFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController) private caseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;
  @State private telCodeList;
  @State(state => state.softphone)
  private softphone;
  @State private userData: any;

  private flowList = [];

  private startTime = '';

  private endTime = '';

  private formModelOption: any = {
  };

  private pageIndex: any = 1;

  private curPlayIdx: any = -1;

  private pageSize: any = 20;

  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];

  private total: any = 0;

  private callTypeList: any = [];

  private parentParamCodeMap: any = {
    Occupation: '职业',
    UsageofLoan: '借款用途',
    ReasonsforRefusing: '拒绝还款原因',
    SourceofFunds: '资金来源',
    complaintReason: '投诉原因',
    customerAppeal: '客户诉求',
    bpcFeature: '黑产特征',
  }

  private auth: any = getAuthBtn(this.$route.query.from);

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }

  private onContextMenus(e) {
    e.preventDefault();
    return false;
  }

  private getRecordFile(id) {
    const self: any = this.$refs;
    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    //配置请求方式、请求地址以及是否同步

    xhr.open('post', `${app.url.server}api/PlcCallRecordController/getCallRecordFile`, true);

    //设置请求结果类型为blob

    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");

    xhr.setRequestHeader("X-UserToken", token);

    xhr.responseType = 'blob';

    const data: any = {
      id
    };
    xhr.send(
      JSON.stringify(data)
    );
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

  private get getSelfTag() {
    return attributeList => {
      if (attributeList) {
        return attributeList.reduce((prev, next) => {
          return `${prev ? `${prev}。` : ''}${this.parentParamCodeMap[next.attributeCode]}：${next.attributeValue}`
        }, '')
      } else {
        return ''
      }
    }
  }

  private created() {
    // 获取呼叫类型选项
    this.telCodeManageService.query({
      parentParamCode: 'callType'
    }).subscribe(res => {
      if (res && res.content && Array.isArray(res.content)) {
        this.callTypeList = res.content;
      }
    });
  }

  private getCallTypes(callType: any) {
    let list = true;
    let value = '';
    this.callTypeList.map((item) => {
      if (item.paramValue !== undefined && callType !== undefined && parseInt(item.paramValue) === parseInt(callType)) {
        value = item.paramName;
        list = false;
      }
    });
    if (callType !== undefined && list) {
      value = FOLLOWUP_CALL_TYPE[callType] || '';
    }
    return value;
  }

  private mounted() {
    (this.$refs['tele-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
  }

  private refresh(flag?) {
    const timeSearch: any = this.$refs['time-search'];
    if (!flag) {
      this.pageIndex = 1;
      this.pageSize = 20;
    }
    const {
      callType,
      contName,
      relationShip,
      phoneCode,
      operatorRealName,
      date
    } = timeSearch.formInline
    const timeFrominline = {
      callType,
      contName,
      relationShip,
      phoneCode,
      operatorRealName,
      caseNumber: this.$route.params.id,
      createdAtMin: date ? date[0] : '',
      createdAtMax: date ? date[1] : '',
      page: this.pageIndex - 1,
      size: this.pageSize
    }
    const params: any = {
      ...timeFrominline
    }
    this.caseFollowSpaceController.querySumming(params).subscribe(res => {
      if (res && typeof res === 'object') {
        const data = clonedeep(res);
        this.flowList = data.content;
        this.total = +data.totalElements;
      }
    })
  }

  private getSearchDate(date) {
    const passdata = { ...date }
    this.startTime = passdata.date ? passdata.date[0] : '';
    this.endTime = passdata.date ? passdata.date[1] : '';
  }

  private playRecord(index, scope) {
    this.curPlayIdx = index;
    this.getRecordFile(scope.row.recordFileUrlId);
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(true);
  }

  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh(true);
  }
}

export function getAuthBtn(path) {
  //从历史客户查询页面、消息列表进入
  return 251560010228;
}
</script>

<style lang='less' scoped>
audio::-webkit-media-controls {
  overflow: hidden !important
}
audio::-webkit-media-controls-enclosure {
  width: calc(100% + 32px);
  margin-left: auto;
}
</style>
