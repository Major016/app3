<!-- 案件信息 -->
<template>
  <div :class="['tab-wrapper', {'tab-wrapper-outer': caseEventType.indexOf('OUTER') >= 0}]" ref="case-tab" data-btn-id="235">
    <div v-if="caseEventType.indexOf('OUTER') < 0">
      <el-row class="content">
        <el-col :span="6"><em class="labelName_bold">客户姓名：</em><i>{{caseInfo.customerName}} | {{caseInfo.sex}}</i>
          <em class="labeloverdue" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==3" >逾期结清</em>
          <em class="labeldebt" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==4" >欠款结清</em>
          <em class="labelportion" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==2" >部分还款</em>
        </el-col>
        <el-col :span="6"><span class="labelName_bold">客户号：</span>{{caseInfo.caseNumber}}</el-col>
        <el-col :span="6"><span class="labelName_bold">Uid：</span>{{caseInfo.uid}}</el-col>
        <el-col :span="6"><span class="labelName_bold">是否停催：</span>{{caseInfo.stopCollectionStatus==="YES" ? '是' : '否'}} | {{caseInfo.stopOverDate}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期总金额：</span>{{caseInfo.totalOverdueAmount ? caseInfo.totalOverdueAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">在贷欠款总本金：</span>{{caseInfo.totalUnpaidPrincipal ? caseInfo.totalUnpaidPrincipal.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">在贷欠款总金额：</span>{{caseInfo.totalUnpaidAmount ? caseInfo.totalUnpaidAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">当期应还金额：</span>{{caseInfo.currentScheduleTotalAmount ? caseInfo.currentScheduleTotalAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6" v-if="caseInfo.tenantCode === 'shuhe'">
          <span class="labelName_bold">-7天内到期金额</span>
          <el-tooltip placement="right" effect="light">
            <div style="width: 200px;" slot="content">该金额为该客户下所有订单分期中,逾期阶段M0（-7至0天）的剩余应还金额汇总。</div>
            <i class="el-icon-question " style="color:#0064bf; font-size:16px"></i>
          </el-tooltip>
          ：{{ caseInfo.amountDueWithInSevDays }}
        </el-col>
        <el-col :span="6"><span class="labelName_bold">客户总额度：</span>{{caseInfo.totalLimit ? caseInfo.totalLimit.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期天数：</span>{{caseInfo.overdueDays}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期起始日：</span>{{caseInfo.dueDate}}</el-col>
        <el-col :span="6"><span class="labelName_bold">最近一次缴款日期：</span>{{caseInfo.lastRepaymentTime}}</el-col>
        <el-col :span="6"><span class="labelName_bold">线下还款时间：</span>{{caseInfo.lastPublicTransferTime}}</el-col>
        <el-col :span="6"><span class="labelName_bold">线下还款金额：</span>{{caseInfo.surplusPublicTransferAmount}}</el-col>
        <el-col :span="6"><span class="labelName_bold">入账金额：</span>{{caseInfo.offlineIncomingAmount}}</el-col>
      </el-row>
      <el-row class="content">
        <el-col :span="6"><span class="labelName_bold">历史最大逾期天数：</span>{{caseInfo.historyMaxOverduePeriodDays}}</el-col>
        <el-col :span="6"><span class="labelName_bold">最近6个月入催次数：</span>{{caseInfo.collectionAllCount}}</el-col>
        <el-col :span="6"><span class="labelName_bold">最近6个月M2以上次数：</span>{{caseInfo.collectionM2Count}}</el-col>
      </el-row>
      <el-row class="content">
        <el-col :span="6"><span class="labelName_bold">经办：</span>{{caseInfo.currentCollectorRealName}}</el-col>
        <el-col :span="6"><span class="labelName_bold">协催经办：</span>{{caseInfo.assistCollectorRealName}}</el-col>
        <el-col :span="6"><span class="labelName_bold">自定义任务标记：</span>{{caseInfo.handworkCodeName}}</el-col>
        <el-col :span="6">
          <span class="labelName_bold">客户管制码：</span>
          <el-tooltip effect="light" placement="top-start">
            <div slot="content"><span v-html="controlName"></span></div>
            <span class="control-code">{{caseInfo.controlCode}}</span>
          </el-tooltip>
        </el-col>
        <el-col :span="6"><span class="labelName_bold">API渠道集：</span>{{ mapApiChannelList(caseInfo.apiChannelList)}}</el-col>
        <el-col :span="6"><span class="labelName_bold">分润客户：</span>{{caseInfo.frFundSource}}</el-col>
        <el-col :span="6"><span class="labelName_bold">外部客户号：</span>{{caseInfo.externalCaseNumber}}</el-col>
        <el-col v-if="$route.query.workbenchType != 'in' && $route.query.ismorecall !== 'y' " :span="6"><span class="labelName_bold">租户标识：</span><span class="emphasis">{{tenantName}}</span></el-col>
        <el-col v-if="$route.query.ismorecall === 'y' " :span="6"><span class="labelName_bold">线路场景：</span><span class="labelLine">{{moreCallCircuitScene}}</span></el-col>
        <el-col v-if="$route.query.workbenchType == 'in'" :span="6"><span class="labelName_bold">进线来源：</span>{{inComingSoucreName}}</el-col>
      </el-row>
      <el-row class="content">
        <div>
          <span class="labelName_bold">客户标签：</span>
          <el-tag :key="caseTag.descrption" effect="dark" :type="caseTag.type" v-for="caseTag in caseInfo.caseTags" style="marginRight: 5px">
            <span style="color: #fff;font-size: 14px;">{{caseTag.description}}</span>
          </el-tag>
        </div>
      </el-row>
    </div>
    <div v-else>
      <h4 class="title">借款基本信息</h4>
      <el-row class="content">
        <el-col :span="6"><span class="labelName_bold">客户号：</span>{{caseInfo.caseNumber}}</el-col>
        <el-col :span="6"><span class="labelName_bold">客户姓名：</span>{{caseInfo.customerName}} | {{caseInfo.sex}}
        <em class="labeloverdue" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==3" >逾期结清</em>
        <em class="labeldebt" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==4" >欠款结清</em>
        <em class="labelportion" v-if="caseInfo.repayLabel&&caseInfo.repayLabel==2" >部分还款</em>
        </el-col>
        <el-col :span="6"><span class="labelName_bold">在贷欠款总金额：</span>{{caseInfo.totalUnpaidAmount ? caseInfo.totalUnpaidAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期总金额：</span>{{caseInfo.totalOverdueAmount ? caseInfo.totalOverdueAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期天数：</span>{{caseInfo.overdueDays}}</el-col>
        <el-col :span="6">
          <span class="labelName_bold">客户管制码：</span>
          <el-tooltip effect="light" placement="top-start">
            <div slot="content"><span v-html="controlName"></span></div>
            <span class="control-code">{{caseInfo.controlCode}}</span>
          </el-tooltip>
        </el-col>
        <el-col :span="6"><span class="labelName_bold">外部客户号：</span>{{caseInfo.externalCaseNumber}}</el-col>
      </el-row>
      <h4 class="title">借款辅助信息</h4>
      <el-row class="content">
        <el-col :span="6">Uid：{{caseInfo.uid}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期阶段：</span>{{caseInfo.overdueStatus}}</el-col>
        <el-col :span="6"><span class="labelName_bold">逾期起始日：</span>{{caseInfo.dueDate}}</el-col>
        <el-col :span="6"><span class="labelName_bold">在贷欠款总本金：</span>{{caseInfo.totalUnpaidPrincipal ? caseInfo.totalUnpaidPrincipal.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">当期应还金额：</span>{{caseInfo.currentScheduleTotalAmount ? caseInfo.currentScheduleTotalAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6" v-if="caseInfo.tenantCode === 'shuhe'">
          <span class="labelName_bold">-7天内到期金额</span>
          <el-tooltip placement="right" effect="light">
            <div style="width: 200px;" slot="content">该金额为该客户下所有订单分期中,逾期阶段M0（-7至0天）的剩余应还金额汇总。</div>
            <i class="el-icon-question " style="color:#0064bf; font-size:16px"></i>
          </el-tooltip>
          ：{{ caseInfo.amountDueWithInSevDays }}
        </el-col>
        <el-col :span="6"><span class="labelName_bold">最近一次缴款日期：</span>{{caseInfo.lastRepaymentTime}}</el-col>
        <el-col :span="6"><span class="labelName_bold">历史最大逾期天数：</span>{{caseInfo.historyMaxOverduePeriodDays}}</el-col>
        <el-col :span="6"><span class="labelName_bold">历史最大逾期总额：</span>{{caseInfo.historyMaxOverdueAmount ? caseInfo.historyMaxOverdueAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">最近6个月入催次数：</span>{{caseInfo.collectionAllCount}}</el-col>
        <el-col :span="6"><span class="labelName_bold">最近6个月M2以上次数：</span>{{caseInfo.collectionM2Count}}</el-col>
      </el-row>
      <h4 class="title">特征信息</h4>
      <el-row class="content">
        <el-col :span="6"><span class="labelName_bold">API标识：</span>{{caseInfo.apiCustomer}}</el-col>
        <el-col :span="6"><span class="labelName_bold">API渠道集：</span>{{mapApiChannelList(caseInfo.apiChannelList)}}</el-col>
        <el-col :span="6"><span class="labelName_bold">分润客户：</span>{{caseInfo.frFundSource}}</el-col>
        <el-col :span="6"><span class="labelName_bold">是否停催：</span>{{caseInfo.stopCollectionStatus==="YES" ? '是' : '否'}} | {{caseInfo.stopOverDate}}</el-col>
        <el-col :span="6"><span class="labelName_bold">自定义任务标记：</span>{{caseInfo.handworkCodeName}}</el-col>
      </el-row>
      <h4 class="title">其他信息</h4>
      <el-row class="content">
        <el-col :span="6"><span class="labelName_bold">客户总额度：</span>{{caseInfo.totalLimit ? caseInfo.totalLimit.toFixed(2) : ""}}</el-col>
        <el-col :span="6"><span class="labelName_bold">线下还款时间：</span>{{caseInfo.lastPublicTransferTime}}</el-col>
        <el-col :span="6"><span class="labelName_bold">线下还款金额：</span>{{caseInfo.surplusPublicTransferAmount}}</el-col>
        <el-col :span="6"><span class="labelName_bold">入账金额：</span>{{caseInfo.offlineIncomingAmount}}</el-col>
        <el-col :span="6"><span class="labelName_bold">经办：</span>{{caseInfo.currentCollectorRealName}}</el-col>
        <el-col :span="6"><span class="labelName_bold">协催经办：</span>{{caseInfo.assistCollectorRealName}}</el-col>
        <el-col v-if="($route.query.ismorecall) !== 'y' " :span="6"><span class="labelName_bold">租户标识：</span><span class="emphasis">{{tenantName}}</span></el-col>
        <el-col v-if="($route.query.ismorecall) === 'y' " :span="6"><span class="labelName_bold">线路场景：</span><span class="emphasis">{{moreCallCircuitScene}}</span></el-col>
      </el-row>
      <el-row class="content">
        <div>
          <span class="labelName_bold">客户标签：</span>
          <el-tag :key="caseTag.descrption" effect="dark" :type="caseTag.type" v-for="caseTag in caseInfo.caseTags" style="marginRight: 5px">
            <span style="color: #fff;font-size: 14px;">{{caseTag.description}}</span>
          </el-tag>
        </div>
      </el-row>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { namespace, State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { RoleService } from "~/services/management-service/role.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { RuleConfigService } from "~/services/management-service/derate-rule-config.service";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";

const CollectionWorkbenchStore = namespace('collection-workbench');
const SoftphoneMutations = namespace('softphone');

@Component({
  components: {}
})
export default class CaseInfoTab extends Vue {
  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(RuleConfigService) private ruleConfigService: RuleConfigService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;

  @SoftphoneMutations.State private moreCallCircuitScene;

  private caseInfo = {
    externalCaseNumber: "",
    amountDueWithInSevDays: "",
    customerName: '',
    sex: '',
    caseNumber: '',
    uid: '',
    stopCollectionStatus: '',
    stopOverDate: '',
    overMoney: '',
    currentScheduleTotalAmount: '',
    totalUnpaidPrincipal: '',
    totalUnpaidAmount: '',
    caseMoney: '',
    overdueDays: '',
    overdueStatus: '',
    payDate: '',
    latelyPayDate: '',
    historyMaxOverdueAmount: '',
    historyMaxOverduePeriodDays: '',
    collectionAllCount: '',
    collectionM2Count: '',
    ruleName: '',
    currentCollectorId: '',
    assistCollectorRealName: '',
    handworkCode: '',
    handworkCodeName: "",
    controlCode: '',
    mark: '',
    caseTags: [],
    specialManagement: '',
    lastRemark: '',
    inboundBusinessCode: '',
  }
  private inComingSoucreName: any = '';
  private apiChannelOps: any = [];
  private controlName: string = ''
  @Prop() private caseEventType;
  @State private userData: any;

  @Prop() private readInfo;

  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @CollectionWorkbenchStore.Mutation private setCaseInfo;
  @CollectionWorkbenchStore.Mutation private setIsSpeicalCase;

  private get tenantName() {
    return this.userData?.selectTenant?.tenantName
  }

  private mounted() {
    this.getConstantconfigQuery();
    this.refresh();
    this.getIncomingSource();
    (this.$refs['case-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    }
  }

  private mapApiChannelList(value) {
    const obj = this.apiChannelOps.find((v) => v.paramCode === value);
    return obj?.paramName ? obj?.paramName : value;
  }

  private getConstantconfigQuery() {
    this.aiParameterConfigurationConfig
      .constantconfigQuery({
        parentParamCode: "apiChannel",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {

          this.apiChannelOps = Array.isArray(res.content) ? res.content : [];
        }
      });
  }


  private getTaskTsgs() {
    return new Promise((resolve, reject) => {
      this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }, null, true).subscribe(res => {
        resolve(Array.isArray(res.content) ? res.content : []);
      }, err => reject(err));
    })
  }

  /**
   * 获取进线来源
   */
   private getIncomingSource() {
    if (this.$route.query.businessCode){
      this.roleService.getConstantconfigQuery({
        paramCode: this.$route.query.businessCode,
        parentParamCode: "ibRouteCode",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content) && res.content.length > 0) {
          const {paramName} = res.content[0];
          this.inComingSoucreName = paramName;
        }
      });
    }
  }

  private getCaseTags() {
    return new Promise((resolve, reject) => {
      this.caseInfoSpaceService.getCaseTags({ caseNumber:this.$route.params.id || this.readInfo.caseNumber  })
      .subscribe(res => {
        if (!Array.isArray(res)) {
          resolve([]);
          return;
        }
        const caseTags = res.map(v => {
          if(v.priority === 1) {
            v.type = 'danger';
          } else if(v.priority === 2) {
            v.type = 'warning';
          } else if(v.priority === 3) {
            v.type = 'success';
          }
          return v;
        });
        resolve(caseTags);
      }, err => reject(err));
    })
  }

  private queryCaseDetailInfo() {
    return new Promise((resolve, reject) => {
      this.caseInfoSpaceService.queryCaseDetailInfo({caseNumber: this.$route.params.id || this.readInfo.caseNumber})
      .subscribe(data => {
        window.$logReport(`工作台-案件信息tab/[case-info-tab]组件/queryCaseDetailInfo函数
        调用[queryCaseDetailInfo]接口之后数据 data${JSON.stringify(data)}`);
        if(data?.code === 10000017){
            this.setIsSpeicalCase(true)
            resolve(void 0);
        }else if (data && typeof data === 'object') {
          const res = { ...data, lastRemark: data.lastRemark ? data.lastRemark : '' };
          this.$emit('passData', res);
          this.setCaseInfo(res);
          const handworkCode = typeof res.handworkCode === 'string' ? res.handworkCode.split(",") : [];
          this.getTaskTsgs()
          .then((taskList: any[]) => {
            if (handworkCode.length !== 0) {
              res.handworkCodeName = handworkCode.map(code => {
                const idx = taskList.findIndex(t => t.paramCode === code);
                return idx > -1 ? taskList[idx].paramName : ""
              }).filter(item => item).join(",");
            }
            resolve(res);
          })
        } else {
          resolve(void 0);
        }
      }, err => reject(err))
    })
  }

  private refresh() {
    window.$logReport(`工作台-案件信息tab/[case-info-tab]组件/refresh函数/调用接口之前
        caseNumber: this.$route.params.id= ${this.$route.params.id}
        this.readInfo.caseNumber=${this.readInfo.caseNumber}`);
    Promise.all([this.getCaseTags(), this.queryCaseDetailInfo()])
    .then(res => {
      const [caseTags = '', caseInfo = this.caseInfo] : [any, any] = res;
      this.$nextTick(() => {
        this.caseInfo = { ...caseInfo, caseTags };
        this.controlName = caseInfo?.controlName?.replace(/\n/g,'<br />')
      })
    })
    .catch(err => console.log(err));
  }
}
</script>

<style lang='less' scoped>
.content {
  border-bottom: 1px dotted #c1c1c1;
  div {
    padding: 10px;
  }
  .control-code {
    color: #409eff;
    cursor: pointer;
  }
  .emphasis {
    background-color: #02a7f0;
  }
}
.title {
  background: #eaebec;
  padding: 5px;
  margin: 5px 0;
}
.tab-wrapper-outer {
  font-size: 14px;
  height: 560px!important;
  max-height: 560px!important;
}
</style>

<style>
body .el-popover.el-popper {
  overflow: auto !important;
  overflow-x: hidden;
  max-height: 300px !important;
}
.labeloverdue{
  font-style:italic;
  border-radius: 20px;
  color: #fff;
  background: rgb(235, 126, 126);
  padding: 5px 7px;
  margin-left: 10px;
}
.labeldebt{
  font-style:italic;
  border-radius: 20px;
  color: #fff;
  background: rgb(148, 45, 45);
  padding: 5px 7px;
  margin-left: 10px;
}
.labelportion{
  font-style:italic;
  border-radius: 20px;
  color: #fff;
  background: rgb(106, 178, 226);
  padding: 5px 7px;
  margin-left: 10px;
}
.labelLine{
  font-style:italic;
  border-radius: 20px;
  color: #fff;
  background: #ee6a8f;
  padding: 5px 7px;
  margin-left: 10px;
}
</style>
