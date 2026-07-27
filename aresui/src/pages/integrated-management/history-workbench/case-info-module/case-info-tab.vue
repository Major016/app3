<!-- 案件信息 -->
<template>
  <div :class="['tab-wrapper', 'tab-wrapper-outer']" ref="case-tab">
      <el-row class="cont">
        <el-col :span="6">客户姓名：<i>{{caseInfo.custName}}</i></el-col>
        <el-col :span="6">客户号：{{caseInfo.customerCode}}</el-col>
        <el-col :span="6">Uid：{{caseInfo.uid}}</el-col>
        <el-col :span="6"></el-col>
      </el-row>
      <el-row class="cont">
        <el-col :span="6">
          客户管制码：
          <el-tooltip effect="light" placement="top-start">
            <div slot="content"><span v-html="blockName"></span></div>
            <span class="control-code">{{caseInfo.blockCode}}</span>
          </el-tooltip>
        </el-col>
        <el-col :span="6">逾期总金额：{{caseInfo.debtSum ? caseInfo.debtSum.toFixed(2) : ""}}</el-col>
        <el-col :span="6">在贷欠款总金额：{{caseInfo.totalLoanAmount ? caseInfo.totalLoanAmount.toFixed(2) : ""}}</el-col>
        <el-col :span="6">客户总额度：{{caseInfo.custLimit ? caseInfo.custLimit.toFixed(2) : ""}}</el-col>
      </el-row>
      <el-row class="content cont">
        <el-col :span="6">逾期天数：{{caseInfo.overdueDays}}</el-col>
        <el-col :span="6">逾期起始日：{{caseInfo.exceedDate | dateTimeFormat}}</el-col>
        <el-col :span="6">最近一次还款日：{{caseInfo.lastPayAmountDate | dateTimeFormat}}</el-col>
        <el-col :span="6"></el-col>
      </el-row>
      <el-row class="cont">
         <el-col :span="6">年龄：{{caseInfo.age}}</el-col>
         <el-col :span="6">民族：{{caseInfo.ethnic}}</el-col>
         <el-col :span="6">婚姻状况：{{caseInfo.marryStatus}}</el-col>
         <el-col :span="6">学历：{{caseInfo.academic}}</el-col>
      </el-row>
      <el-row class="cont">
         <el-col :span="6">证件号码：{{caseInfo.certCode}}</el-col>
         <el-col :span="6">证件地址：{{caseInfo.idCardAddr}}</el-col>
         <el-col :span="6">所属城市：{{caseInfo.belongCity}}</el-col>
         <el-col :span="6">公司名称：{{caseInfo.companyName}}</el-col>
      </el-row>
      <el-row class="cont">
         <el-col :span="6">邮箱：{{caseInfo.emailAddress}}</el-col>
         <el-col :span="6">审核通过时间：{{caseInfo.finishAuditDate | dateTimeFormat}}</el-col>
         <el-col :span="6">默认扣款卡银行：{{caseInfo.deductBankName}}</el-col>
         <el-col :span="6">默认扣款卡号：{{caseInfo.deductCardNo}}</el-col>
      </el-row>
      <el-row class="cont content">
         <el-col :span="6">最近一次登录APP时间：{{caseInfo.lastLoginTime | dateTimeFormat}}</el-col>
         <el-col :span="6">最近LBS地址：{{caseInfo.lastLbsAdr}}</el-col>
      </el-row>
      <el-row class="content cont">
        <el-col :span="6">历史最大逾期总额：{{caseInfo.historyMaxExceedSum ? caseInfo.historyMaxExceedSum.toFixed(2) : ""}}</el-col>
        <el-col :span="6">历史最大逾期天数：{{caseInfo.historyMaxExceedDay}}</el-col>
        <el-col :span="6">最近6个月入催次数：{{caseInfo.last6CollectionSum}}</el-col>
        <el-col :span="6">最近6个月M2以上次数：{{caseInfo.last6M2CollectionSum}}</el-col>
      </el-row>
      <el-row class="content cont">
        <el-col :span="6">租户标识：<span class="emphasis">{{tenantName}}</span></el-col>
      </el-row>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { namespace, State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { HistoryWorkbenchService } from '~/services/collection-workbench/history-workbench.service'

const CollectionWorkbenchStore = namespace('collection-workbench');

@Component({
  components: {}
})
export default class HistoryCaseInfoTab extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(HistoryWorkbenchService) private historyWorkbenchService: HistoryWorkbenchService
  private caseInfo = {}
  private blockName: string = ''

  @State private userData: any;

  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @CollectionWorkbenchStore.Mutation private setCaseInfo;

  private get tenantName() {
    return this.userData?.selectTenant?.tenantName
  }

  private mounted() {
    (this.$refs['case-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    }
    this.refresh()
  }

  private getTaskTsgs() {
    return new Promise((resolve, reject) => {
      this.constantConfigService.queryConstant({ parentParamCode: "taskTsgs" }).subscribe(res => {
        resolve(Array.isArray(res.content) ? res.content : []);
      }, err => reject(err));
    })
  }


  // 获取数据 需要新接口
  private refresh() {
    this.historyWorkbenchService
      .queryHistoryCaseInfo({customerCode:this.$route.params.id})
      .subscribe(data => {
          this.caseInfo = data
          this.$emit("passData", data)
          this.blockName = data?.blockName?.replace(/\n/g,'<br />')
      });
  }
}
</script>

<style lang='less' scoped>
.content {
  border-bottom: 1px dotted #c1c1c1;
  .emphasis {
    background-color: #02a7f0;
  }
}
.cont {
  div {
    padding: 10px;
  }
  .control-code {
    color: #409eff;
    cursor: pointer;
  }
}
.note {
  margin: 10px 0;
  padding: 5px;
  background: #fdedd8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.title {
  background: #eaebec;
  padding: 5px;
  margin: 5px 0;
}
.tab-wrapper-outer {
  font-size: 14px;
  max-height: 560px!important;
}
</style>

<style>
body .el-popover.el-popper {
  overflow: auto !important;
  overflow-x: hidden;
  max-height: 300px !important;
}
</style>
