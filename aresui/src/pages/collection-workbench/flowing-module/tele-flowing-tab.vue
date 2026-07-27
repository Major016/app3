<!-- 电话码流水 -->
<template>
  <div class="tab-wrapper" ref="tele-tab" data-area-id="329" :data-area-attach-value="caseNumber" v-loading="loading">
    <div style="float: left; margin-right: 15px; margin-left: 45px; margin-top: 12px; font-size: 12px;">
      <label>是否联系到人：</label>
      <el-checkbox-group v-model="turnProperty"   :searchTime="refresh" style="float: right;" >
        <el-checkbox style="float: 12px;" label="MAJOR">是</el-checkbox>
        <el-checkbox style="float: 12px;" label="ASSIST">否</el-checkbox>
      </el-checkbox-group>
    </div>
    <time-search
      :formModelOption="formModelOption"
      :searchTime="refresh"
      @searchDate="getSearchDate"
      @resetTurnProperty="resetTurnProperty"
      ref="time-search"
      :traceValues="searchFormTraceValues"
      :dateRequired="true"
      :defaultDateRange="defaultDateRange"
    ></time-search>
    <el-table :data="flowList" size="small" class="out-table" style="margin-top: 10px;">
      <el-table-column prop="operatorTime" label="操作时间" align="center" width="135"></el-table-column>
      <el-table-column prop="callTypeDesc" label="呼叫类型" width="120" align="center" :show-overflow-tooltip="true">
      </el-table-column>
      <el-table-column prop="contName" label="联系人姓名" align="center" width="90"></el-table-column>
      <el-table-column prop="relationShip" label="社会关系" width="90" align="center"></el-table-column>
      <el-table-column prop="callTime" label="拨打时间" width="90" align="center"></el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="90" align="center"></el-table-column>
      <el-table-column prop="targetPhone" label="电话号码" width="90" align="center"></el-table-column>
      <el-table-column prop="phoneCode" label="电话码" align="center" width="120">
        <template slot-scope="scope">
          <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
        </template>
      </el-table-column>
        <el-table-column prop="aiPhoneCode" label="电话码(AI识别)" align="center" width="120">
      </el-table-column>
      <el-table-column prop="followContent" label="催记" align="center" width="110" :show-overflow-tooltip="true">
         <template slot-scope="scope">
           <span>{{scope.row.followContent || ''}}</span>
        </template>
      </el-table-column>
      <el-table-column prop="aiCollectionRecord" label="催记(AI识别)" align="center" width="110" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="operatorRealName" label="操作人" width="90" align="center"></el-table-column>
      <el-table-column label="客户特征" prop="attributeList" align="center" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span>{{getSelfTag(scope.row.attributeList)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="300" fixed="right">
        <template slot-scope="scope">
          <div class="tele-oper-btn-wrapper">
            <div  v-auth="auth.a" class="can-click" v-show="curPlayIdx != scope.$index && scope.row.recordFileUrl === 'Y' && scope.row.isPlay"  @click="playRecord(scope.$index, scope)" type="text" size="mini" style="font-size: 14px;" data-btn-id="332" :data-btn-attach-value="scope.row.callId" >
              <svg-icon iconName="play-audio"  iconSize="22" color="#0e68c7e3" />
            </div>
            <audios v-auth="auth.a" ref="audio-el" v-if="curPlayIdx === scope.$index && scope.row.recordFileUrl === 'Y'" />
            <div  class="can-click" v-auth="auth.b" v-show="scope.row.recordFileUrl === 'Y' && scope.row.isPlay" type="text" @click="handleClickAudioText(scope.row)" data-btn-id="333" :data-btn-attach-value="scope.row.callId">
              <svg-icon iconName="view-contact" iconSize="22" color="#0e68c7e3" />
            </div>
             <div
               class="can-click"
               v-show="scope.row.callId && scope.row.hasScreenAssistRecord"
               type="text"
               v-auth="auth.screenSharingRecord"
               data-btn-id="581"
                @click="handleScreenSharing(scope.row)"
                :data-btn-attach-value="scope.row.callId">
              <svg-icon iconName="screen-sharing-2" iconSize="22" color="#0e68c7e3" />
            </div>
            <!--  isRepair  true需要补总结 false不需要补总结-->
            <div  @click="handleFollowUp(scope.row)" :data-btn-attach-value="scope.row.callId" v-show="scope.row.isRepair"   data-btn-id="608">
                 <img class="sumUp" src="../../../icon/sumUp.png" title="总结" alt="总结" >
            </div>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>

    <!-- 同屏辅助记录 -->
    <el-dialog title="同屏流水"
      v-if="screenSharingObj.visible"
      :visible.sync="screenSharingObj.visible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      destroy-on-close
       width="1000px">
      <screen-record :screenSharingObj="screenSharingObj" @close="handleScreenSharingClose">
      </screen-record>
    </el-dialog>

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
import { Watch, Prop } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";
import Audios from "~/components/component-audio/audios.vue";
import clonedeep from 'lodash.clonedeep';
import app from "~/config/app.config";
import { getAuthBtn } from '~/utils/case-pool';
import ScreenRecord from './screen-record.vue';
import { getAuthBtn as getInfoAuthBtn } from "~/utils/contact-info-utils";
import { getDefaultDateRange, DateRangeType } from '~/utils/date-range.utils';

const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {
    TimeSearch,
    Audios,
    ScreenRecord
  }
})
export default class TeleFlowingTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseFollowSpaceController) private caseFollowSpaceController: CaseFollowSpaceController;
  @State private telCodeList;
  @State(state => state.softphone)
  private softphone;
  @State(state => state.workCall.resetTelSummary)
  private resetTelSummary;
  @State private userData: any;
  @Prop({ default: '' }) private caseNumber;
  @CollectionWorkbenchStore.Mutation private setIsSpeicalCase;

  private screenSharingObj = {
    visible:false
  };
  private flowList = [];
  private startTime = '';
  private endTime = '';
  private loading = false; // 电话总结的区别loading
  private formModelOption: any = {
    callType: 'callType', // 呼叫类型
    contName: 'contName', // 联系人姓名
    relationShip: 'relationShip', // 社会关系
    phoneCode: 'phoneCode', // 电话码
    // operatorRealName: 'operatorRealName', // 操作人
  };

  private pageIndex: any = 1;
  private curPlayIdx: any = -1;
  private pageSize: any = 20;
  private isCanContactPerson: any = 1;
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

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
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

  @Watch('resetTelSummary', { deep: true })
  private onGlobalChanged(val) {
    this.onResetAndSearch();
  }


  // （外呼、工作手机外呼、一键多呼、呼入、工作手机呼入）挂机后。注：工作手机外呼，当外呼接口返回成功后刷新
  private onResetAndSearch(){
    (this.$refs['time-search'] as any).reset();
    this.pageIndexChange(1)
  }

  private handleScreenSharingClose(){
    this.screenSharingObj ={
      visible:false
    }
  }

  // 补充总结
  private handleFollowUp(row) {
    // 电话码需求：https://wiki.caijj.net/pages/viewpage.action?pageId=393781762
    let _summary_type = 'upd_summary';
    // 呼入类型: 电话转接、手机呼入、呼入
    if ([ "呼入", "电话转接", "定制化手机呼入"].includes(row.callTypeDesc)) {
      _summary_type = 'callin_summary';
    }
    this.$emit("addSummary", {...row, _summary_type})
  }

  // 是否联系到人
  private reset() {
    this.turnProperty = ['MAJOR', 'ASSIST'];
  };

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
      this.isCanContactPerson = 1;
    }
    const {
      callType,
      contName,
      relationShip,
      phoneCode,
      operatorRealName,
      date,
    } = timeSearch.formInline
    const timeFrominline = {
      callType,
      contName,
      relationShip,
      phoneCode,
      operatorRealName,
      caseNumber: this.$route.params.id || this.caseNumber,
      operatorAtMin: date ? date[0] : '',
      operatorAtMax: date ? date[1] : '',
      page: this.pageIndex - 1,
      size: this.pageSize,
    }
    const params: any = {
      ...timeFrominline
    }
    if (this.turnProperty.length === 1 && this.turnProperty[0] === 'MAJOR') {
      params.isCanContactPerson = this.isCanContactPerson -1
    } else if (this.turnProperty.length === 1 && this.turnProperty[0] === 'ASSIST') {
      params.isCanContactPerson = this.isCanContactPerson
    }
    this.loading = true;
    this.caseFollowSpaceController.querySumming(params).subscribe(res => {
      this.loading = false;
      if(res?.code === 10000017){
        this.setIsSpeicalCase(true)
      }else if(res && typeof res === 'object'){
        const data = clonedeep(res);
        this.flowList = data.content;
        this.total = +data.totalElements;
      }
    }, err => {
      this.loading = false;
   })
  }

  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row)
  }


  private handleScreenSharing(row){
    this.screenSharingObj = {
      ...row,
      visible:true,
    }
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
.tele-oper-btn-wrapper{
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: auto;
  & > div:not(:last-child) {
    margin-right: 10px; // 你可以根据需要调整这个数值
  }
}
.can-click{
 cursor: pointer;
}
.sumUp {
  margin: 0 5px 0 5px;
  width: 20px;
  height: 20px;
}
</style>
