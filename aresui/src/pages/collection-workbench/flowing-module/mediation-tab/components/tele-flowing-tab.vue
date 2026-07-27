<!-- 电话码流水 -->
<template>
  <div class="tab-wrapper" ref="tele-tab" data-area-id="329" :data-area-attach-value="uid">
    <time-search :formModelOption="formModelOption" :searchTime="refresh" @searchDate="getSearchDate" @resetTurnProperty="resetTurnProperty" ref="time-search" :traceValues="searchFormTraceValues" :dateRequired="true" :defaultDateRange="defaultDateRange"></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="operatorTime" label="操作时间" align="center" width="200px"></el-table-column>
      <el-table-column prop="callTypeDesc" label="呼叫类型" width="100" align="center" :show-overflow-tooltip="true" />
      <el-table-column prop="contName" label="联系人姓名" align="center" width="120"></el-table-column>
      <el-table-column prop="relationShip" label="社会关系" width="100" align="center"></el-table-column>
      <el-table-column prop="targetPhone" label="电话号码" width="120" align="center"></el-table-column>
      <el-table-column prop="phoneCode" label="电话码" align="center" width="120">
        <template slot-scope="scope">
          <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
        </template>
      </el-table-column>
      <el-table-column prop="aiPhoneCode" label="电话码(AI识别)" align="center" width="120">
      </el-table-column>
      <el-table-column prop="callTime" label="拨打时间" width="135" align="center"></el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="135" align="center"></el-table-column>
      <el-table-column prop="operatorRealName" label="操作人" align="center"></el-table-column>
      <el-table-column prop="followContent" label="催记" align="center" width="120" :show-overflow-tooltip="true">
        <template slot-scope="scope">
           <span>{{scope.row.followContent || ''}}</span>
        </template>
      </el-table-column>

      <el-table-column prop="aiCollectionRecord" label="催记(AI识别)" align="center" width="120" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column label="客户特征" prop="attributeList" align="center" width="130" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{getSelfTag(scope.row.attributeList)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260">
        <template slot-scope="scope">
          <div>
            <el-button v-auth="auth.a" v-show="curPlayIdx != scope.$index && scope.row.recordFileUrl === 'Y' && scope.row.isPlay" @click="playRecord(scope.$index, scope)" type="text" size="mini" style="font-size: 14px;" data-btn-id="332" :data-btn-attach-value="scope.row.callId">播放录音</el-button>
            <audios v-auth="auth.a" ref="audio-el" v-if="curPlayIdx === scope.$index && scope.row.recordFileUrl === 'Y'" />
            <el-button v-auth="auth.b" v-show="scope.row.recordFileUrl === 'Y' && scope.row.isPlay" type="text" @click="handleClickAudioText(scope.row)" data-btn-id="333" :data-btn-attach-value="scope.row.callId">查看文本</el-button>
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
import { namespace, State } from 'vuex-class';
import { Prop } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";
import Audios from "~/components/component-audio/audios.vue";
import clonedeep from 'lodash.clonedeep';
import app from "~/config/app.config";
import { getAuthBtn } from '~/utils/case-pool';
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { getAuthBtn as getInfoAuthBtn } from "~/utils/contact-info-utils";
import { getDefaultDateRange, DateRangeType } from '~/utils/date-range.utils';

@Component({
  components: {
    TimeSearch,
    Audios
  }
})
export default class TeleFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController) private caseFollowSpaceController: CaseFollowSpaceController;
  @State private telCodeList;
  @State(state => state.softphone)
  private softphone;
  @State private userData: any;
  @Prop({ default: '' }) private caseNumber;
  @Prop({ default: '' }) private uid;

  private flowList:any = [];
  private startTime = '';
  private endTime = '';
  private formModelOption: any = {
    date: 'date', // 操作时间
    // operatorRealName: 'operatorRealName', // 操作人
  };
  private pageIndex: any = 1;
  private curPlayIdx: any = -1;
  private pageSize: any = 20;
  private turnProperty = ['MAJOR'];
  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];
  private total: any = 0;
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
  private infoAuth: any = getInfoAuthBtn(this.$route.query.from);
  private searchFormTraceValues = { search: 330, reset: 331 }

  /**
   * 根据来源类型动态设置默认日期范围
   * @returns {number} 默认日期范围天数
   */
  private get defaultDateRange() {
    const from = this.$route.query.from as string;
    return getDefaultDateRange(DateRangeType.COLLECTION_WORKBENCH, from);
  }

  // 根据接口电话码code匹配对应的中文
  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }
  // 客户特征字段匹配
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


  // 组件更新时触发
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
  // 更新数据
  private refresh(flag?) {
    const timeSearch: any = this.$refs['time-search'];
    if (!flag) {
      this.pageIndex = 1;
    }
    // 查询表单项参数
    const {
      operatorRealName,
      date
    } = timeSearch.formInline
    // 接口入参
    const params: any = {
      caseNumber: this.$route.params.id || this.caseNumber,
      operatorAtMin: date ? date[0] : '',
      operatorAtMax: date ? date[1] : '',
      operatorRealName,
      page: this.pageIndex - 1,
      size: this.pageSize
    }

    this.caseFollowSpaceController.queryColFindMedSumming(params).subscribe(res => {
      // 更新数据
       if (res && typeof res === 'object') {
        const data = clonedeep(res);
        this.flowList = data.content;
        this.total = +data.totalElements;
      }
    })
  }
  // 点击查看文本按钮触发
  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row)
  }

  private getSearchDate(date) {
    const passdata = { ...date }
    this.startTime = passdata.date ? passdata.date[0] : '';
    this.endTime = passdata.date ? passdata.date[1] : '';
  }
 // 点击播放录音按钮触发
  private playRecord(index, scope) {
    this.curPlayIdx = index;
    this.getRecordFile(scope.row.recordFileUrlId);
  }
// 页码变化时触发
  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh(true);
  }
// 每页条数变化时触发
  private pageSizeChange(val) {
    this.pageIndex = 1;
    this.pageSize = val;
    this.refresh(true);
  }
  private resetTurnProperty() {
    this.turnProperty = ['MAJOR']
  }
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
