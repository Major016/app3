<!-- 进线列表 -->
<template>
  <section class="page coilin-list-process" ref="coilin-list-process">
    <el-table :data="appData" size="small" class="out-table" :border="true">
        <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
        <el-table-column label="call_id" prop="callId" show-overflow-tooltip></el-table-column>
        <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="进线号码" prop="ani" show-overflow-tooltip></el-table-column>
        <el-table-column label="被叫号码" prop="dnis" show-overflow-tooltip></el-table-column>
        <el-table-column label="联系人姓名" prop="contactName" show-overflow-tooltip width="85"></el-table-column>
        <el-table-column label="进线时间" :formatter="(row) => $filter.dateTimeFormat(row.callTime)" prop="callTime" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="activeName==='processed'" label="电话码" prop="phoneCode" show-overflow-tooltip width="110px"></el-table-column>
        <el-table-column v-if="activeName==='processed'" label="主催人" prop="currentCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="activeName==='processed'" label="协催人" prop="assistCollectorRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="呼叫类型" prop="callType" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{ scope.row.callType === 2 ? '呼入' : '' }}
              {{ scope.row.callType === 3 ? '呼出' : '' }}
              {{ scope.row.callType === 4 ? '工作手机呼入' : '' }}
              {{ scope.row.callType === 5 ? '工作手机外呼' : '' }}
              {{ scope.row.callType === 6 ? '客服转接' : '' }}
              {{ scope.row.callType === 7 ? '手工拨号' : '' }}
              {{ scope.row.callType === 8 ? '一键多呼' : '' }}
              {{ scope.row.callType === 9 ? '预测外呼' : '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="场景" prop="businessName" show-overflow-tooltip></el-table-column>
        <el-table-column label="今日已拨" prop="callTimes" show-overflow-tooltip></el-table-column>
        <el-table-column label="今日已接" prop="connectTimes" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="activeName==='untreated'" label="应处理人" prop="realName" show-overflow-tooltip></el-table-column>
        <el-table-column min-width="330" label="操作">
          <template slot-scope="scope">
            <el-button v-auth="251560010299" size="mini" type="text" class="callout mr15"  :disabled="!isAllowCall || !isEnd" @click="callout(scope.row, 1, userData.isMediationTenant)" :data-area-id="traceValues.areaId" :data-btn-id="traceValues.dial1" :data-btn-attach-value="scope.row.callId">
              拨号1
            </el-button>
            <el-button v-auth="251560010300" size="mini" type="text" class="callout mr15" :disabled="!isAllowCall || !isEnd" @click="callout(scope.row, 2, userData.isMediationTenant)" :data-area-id="traceValues.areaId" :data-btn-id="traceValues.dial2" :data-btn-attach-value="scope.row.callId">
              拨号2
            </el-button>
            <el-button v-auth="251560010318" size="mini" type="text" class="callout" :disabled="isDuyanAgent ||!isAllowCall || !isEnd" @click="callout(scope.row, 3, userData.isMediationTenant)" :data-area-id="traceValues.areaId" :data-btn-id="traceValues.dial3" :data-btn-attach-value="scope.row.callId">
              拨号SIM
            </el-button>
            <el-button type="text" class="hangup"
            v-if="!isDuyanAgent && !isAllowCall && scope.row.callId === line"
            @click="hangup" :data-btn-id="traceValues.hangup" :data-btn-attach-value="scope.row.callId">
              挂断
            </el-button>
            <el-button v-if="scope.row.caseNumber" type="text" @click="viewDetails(scope.row, userData)" :data-btn-id="traceValues.enter" :data-btn-attach-value="scope.row.callId">进入</el-button>
          </template>
        </el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import pick from "lodash.pick";
import Component from "vue-class-component";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { SortService } from "~/utils/sort.service";
import { namespace, State } from "vuex-class";
import { Prop, Watch } from "vue-property-decorator";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { HeccSoftphoneService } from '~/services/common-service/hecc-softphone.service';
import { AGENT_TYPE, WORK_TYPE, PEMISSION_TYPE} from "~/config/enum.config";
import { CommonService } from "~/utils/common.service";

const SoftphoneMutations = namespace('softphone');
const SoftphoneModule = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
const WorkCall = namespace("workCall");

@Layout("workspace")
@Component({
  components: {}
})
export default class CoilinListProcess extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @Dependencies(CollectionWorkbenchService) private collectionWorkbenchService: CollectionWorkbenchService;
  @Dependencies(HeccSoftphoneService) private heccSoftphoneService: HeccSoftphoneService;

  @CollectionWorkbenchStore.Mutation private setCaseEventType;

  @Prop() private activeName: any;
  @Prop() private isFirstLoad: boolean;
  @Prop() private settleCaseModel: any;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  @State private telCodeList;
  @State private userData;
  @WorkCall.State private isEnd;
  @SoftphoneModule.State private isEstablished;
  @SoftphoneMutations.State private incomingInfo;
  @SoftphoneMutations.State private callOuterFlag;
  @SoftphoneModule.State private isAllowCall;
  @SoftphoneModule.State private agentIsCalling;
  @SoftphoneModule.State private connId;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @SoftphoneMutations.Mutation private setIsAllowCall;
  @SoftphoneMutations.Mutation private setDisposableCall;
  @SoftphoneMutations.Mutation private setIncomingInfo;
  @SoftphoneModule.Mutation private setRecordInfo;
  @SoftphoneModule.Mutation private setScreenCallId;
  @SoftphoneModule.State private sessionId;
  @SoftphoneMutations.Mutation private setCallOuterFlag;
  @SoftphoneModule.Mutation private setIsEstablished;
  @SoftphoneMutations.Mutation private setInboundWorkRouter;
  @SoftphoneModule.Mutation private setNoAnswerCallId;

  private appData = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private timeout: any = null;
  private addRecordInfo: any = {};
  private recordInfo: any = {};
  private line: any = 'undefined';

  @Watch('agentIsCalling') private changeCalling(val) {
    if (val === false) {
      this.refreshData();
    }
  }

  private get isDuyanAgent() {
    return this.userData.agentType === AGENT_TYPE.DUYAN
  }

  private get isHeccAgent() { // 判断是否是自研呼叫中心
    return this.userData.agentType === AGENT_TYPE.HECC
 }

  private hangup(index: number) {
      if(this.isHeccAgent){
        this.heccSoftphoneService.hangupCall(
          {
            connId: this.connId,
            sessionId: this.sessionId,
          },
        ).subscribe(res => {
            this.setIsAllowCall(true);
        })
    }else{
      this.softphoneService.callHangup({
        connId: this.connId
      }, this.sessionId).subscribe(res => {
        this.setIsAllowCall(true);
      })
    }
  }

  private beforeDestroy() {
    this.setIsEstablished(false);
    this.setCallOuterFlag(false);
  }

  private mounted() {
    this.setCallOuterFlag(false);
    if(!this.isFirstLoad) {
      this.refreshData();
    }
  }

  private activated() {
    if(!this.isFirstLoad) {
      this.refreshData();
    }
  }

  private getNowFormatDate(time: any) {
   const date: any = new Date(time);
    const seperator1: any = "-";
    let month: any = date.getMonth() + 1;
    let strDate = date.getDate();
    if (month >= 1 && month <= 9) {
      month = "0" + month;
    }
    if (strDate >= 0 && strDate <= 9) {
      strDate = "0" + strDate;
    }
    const currentdate = date.getFullYear() + seperator1 + month + seperator1 + strDate;
     return currentdate;
    }
  private refreshData(page?) {
    const params = {
      ...this.settleCaseModel,
      pageNumber: page ? page -1 : this.page - 1,
      pageSize: this.size
    }
    if (this.activeName === 'processed') {
      params.dnis = params.number;
    } else {
      params.ani = params.number;
    }
    if (Array.isArray(this.settleCaseModel.leaveDueDate) && this.settleCaseModel.leaveDueDate.length === 2) {
      params.callTimeStart = this.getNowFormatDate(this.settleCaseModel.leaveDueDate[0]) + " 00:00:00";
      params.callTimeEnd = this.getNowFormatDate(this.settleCaseModel.leaveDueDate[1]) + " 23:59:59";
    } else {
      params.callTimeStart = this.getNowFormatDate(new Date()) + " 00:00:00";
      params.callTimeEnd = this.getNowFormatDate(new Date()) + " 23:59:59";
    }
    if (this.activeName === 'processed') { // 已处理
      this.telCaseManageService.queryDealRecords(params).subscribe(res => {
        if (res.data && res.data.data && Array.isArray(res.data.data)) {
          this.appData = res.data.data;
          this.total = res.data.total;
        }
      });
    } else { // 未处理
      this.telCaseManageService.unqueryDealRecords(params).subscribe(res => {
        if (res.data && res.data.data && Array.isArray(res.data.data)) {
          this.appData = res.data.data;
          this.total = res.data.total;
        }
      });
    }
  }

  private pageIndexChange(val) {
    if (this.timeout) {
      clearTimeout(this.timeout);
    }
    this.timeout = setTimeout(() => {
      this.page = val;
      this.refreshData();
    }, 400);
  }

  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    this.refreshData();
  }

  private viewDetails = (row, userData) => {
    this.setIsReadonly(false);
    if (row.caseNumber) {
      this.$router.push({
        path: `/${userData.isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(row.caseNumber)}`,
        query: {
          uid: row.uid,
          from: 'INLETWIRE',
          permission: PEMISSION_TYPE.INBOUND_LIST
        }
      });
    } else {
      this.$message.error('无客户信息展示！');
    }
  }

  private callout = (userData, line, isMediationTenant) => {
    // isMediationTenant 用于判断是否是万音调解租户的
    this.setIsReadonly(false);
    userData.activeName = this.activeName;
    this.setIncomingInfo({
      ...this.incomingInfo, contId: userData.contactId
    });

    if (userData.caseNumber && !userData.contactId) { // 有客户号且无联系人ID的进线记录
      userData.calloutType = 3;
      userData.line = line;
      this.setDisposableCall(userData);
      this.setInboundWorkRouter(true);
      // 万音调解的跳转mediation-workbench路由
      // 数禾的跳转collection-workbench路由
      this.$router.push({
        path: `/${isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(userData.caseNumber)}`,
        query: {
          uid: userData.uid,
          from: WORK_TYPE.TEL_PERSON,
          permission: PEMISSION_TYPE.INBOUND_LIST
        }
      });
    } else if (userData.contactId && userData.caseNumber) {// 有客户号有联系人ID的进线记录
      userData.calloutType = 1;
      this.setDisposableCall(userData);
      userData.line = line;
      this.setInboundWorkRouter(true);
      this.$router.push({
        path: `/${isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(userData.caseNumber)}`,
        query: {
          uid: userData.uid,
          from: WORK_TYPE.TEL_PERSON,
          permission: PEMISSION_TYPE.INBOUND_LIST
        }
      });
    } else if (!userData.caseNumber) {// 对无客户号的客户
      userData.calloutType = 2;
      userData.line = line;
      // 直接呼叫
      this.dial(userData);
    }
  }

    // 发送闪信
  private sendFlashLetter(handleCallTimeResult){
      try { // 发送闪信任何错误，都不允许影响呼叫
          if(handleCallTimeResult.isNeedSendFlashLetter === 'YES'){
              const { flashLetterTemplateNo, callId, contId } =  handleCallTimeResult;
              this.collectionWorkbenchService.sendFlashLetter({callId, contId, flashLetterTemplateNo}).subscribe(()=>{
                console.log('闪信发送成功');
              },
              err => console.log(err))
          }
        }  catch (error) {
              console.log(error);
        }
  }

   private heccSingleCall(handleCallTimeResult, userData){
        const newHandleCallTimeResult = CommonService.heccHandleCallTimeResultData(handleCallTimeResult);
        const { contId, businessCode, virtualCode, caseNumber, callId:bizCallId, callingNumber, circuitPrefix} = newHandleCallTimeResult;
        const singleCallParams = {
            contId, businessCode, userData, virtualCode, caseNumber, bizCallId, callingNumber, sessionId:this.sessionId, circuitPrefix,
        }
        window.$logReport(`hecc事件5拨号开始 > coilinListProcess => singleCallParams: ${JSON.stringify(singleCallParams)}`);
        this.heccSoftphoneService.singleCall(singleCallParams).subscribe(res => {
            this.line = userData.callId;
             this.setIsAllowCall(false);
            this.setCallOuterFlag(1);
            this.setNoAnswerCallId(userData.callId);
            this.setIncomingInfo({ ...this.incomingInfo, ani: this.addRecordInfo.virtualCode });
            this.setRecordInfo({ ...this.addRecordInfo, noAnswerCallId: userData.callId });
            this.setScreenCallId(this.addRecordInfo ? this.addRecordInfo.callId : '');
            if (typeof res === "number") {
               this.setIsAllowCall(true);
               return
            }
            this.sendFlashLetter(handleCallTimeResult)
      });
   }

  // 发起外呼，先调用后端接口获取id作为随路数据传给亿讯
  private async dial(userData) {
    const obj: any = {
      contId: 0,
      inboundCallId: userData.callId,
      paramCode: `rule0${userData.line}`,
      circuit: userData.line,
      telService: this.userData.agentType,
      callId: userData.callId,
    }
    const result = await this.handleCallTime(obj, userData);
    if (!result) return;

    // 度言租户
    if (this.userData.agentType === AGENT_TYPE.DUYAN) {
      const flowUserData = pick(this.addRecordInfo, ['virtualCode', 'callId', 'contId']);
      window.$logReport(`duyan事件5拨号开始 > coilinListProcess => virtualCode is ${this.addRecordInfo.virtualCode}、flowUserData: ${JSON.stringify(flowUserData)}、obj is ${JSON.stringify(obj)}`);
      DYSDK.call(this.addRecordInfo.virtualCode, (res) => {
        console.log('事件5 call res:', res)
        this.line = userData.callId;
        this.setCallOuterFlag(1);
        this.setNoAnswerCallId(userData.callId);
        this.setIncomingInfo({ ...this.incomingInfo, ani: this.addRecordInfo.virtualCode });
        const obj ={ ...this.addRecordInfo, noAnswerCallId: userData.callId }
        this.setRecordInfo(obj);
        this.setScreenCallId(obj.callId || '');
        if (res.status === -1) {
          this.setIsAllowCall(true);
          if (res.message) this.$message.error(res.message);
        }
      }, JSON.stringify(flowUserData));
    }else if(this.isHeccAgent){
      this.heccSingleCall(result, userData);
    } else { // 数禾租户
     window.$logReport(`gensyswss事件5拨号开始 > coilinListProcess => virtualCode is ${this.addRecordInfo.virtualCode}`);
     const extensions = this.addRecordInfo.callingNumber ? { CPNDigits: this.addRecordInfo.callingNumber } : undefined;
      this.softphoneService.call({
        userData: {...this.addRecordInfo },
        extensions,
        tel: this.addRecordInfo.virtualCode,
      }, this.sessionId).subscribe(res => {
        this.line = userData.callId;
        this.setCallOuterFlag(1);
        this.setNoAnswerCallId(userData.callId);
        this.setIncomingInfo({ ...this.incomingInfo, ani: this.addRecordInfo.virtualCode });
        this.setRecordInfo({ ...this.addRecordInfo, noAnswerCallId: userData.callId });
        this.setScreenCallId(this.addRecordInfo ?this.addRecordInfo.callId : '');
        if (res.result !== 0) {
          this.setIsAllowCall(true);
          this.$message.error(res.description);
        }else{
           this.sendFlashLetter(result)
        }
      })
    }
  }

  private handleCallTime(params, userData): Promise<any> {
    return new Promise(resovle => {
      // getVirtualCode 获取虚拟号码，呼叫之前都会调用
      this.collectionWorkbenchService.getVirtualCodeForNoAnswerForCallIn(params).subscribe(res => {
        this.setRecordInfo({ ...res, noAnswerCallId: userData.callId });
        this.addRecordInfo = res;
        this.setScreenCallId(res? res.callId : '');
        if (res === 422 || res === 403 || res === 500) { // 错误，就不呼叫
          resovle(false);
        }
        resovle(res);
      })
    })
  }
}
</script>

<style lang="less" scoped>
.callout {
  text-align: center;
  margin: 10px 0;
  cursor: pointer;
}

.callout.is-disabled {
  color: #C0C4CC;
  cursor: not-allowed;
  background-image: none;
}

.hangup {
  display: block;
  margin: 0 auto;
  padding-left: 14px !important;
}

.mr15 {
  margin-right: 15px;
}
</style>
