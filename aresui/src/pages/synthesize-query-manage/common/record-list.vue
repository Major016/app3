<template>
  <!-- 业务查询-短信/APP记录查询列表-页面 -->
  <section class="page">
    <data-form :model="queryModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="账户号" prop="queueName">
          <el-input v-model="queryModel.queueName"></el-input>
        </el-form-item>
        <el-form-item label="客户号" prop="queueCode">
          <el-input v-model="queryModel.queueCode"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="queueCode">
          <el-input v-model="queryModel.queueCode"></el-input>
        </el-form-item>
        <!-- <el-form-item label="客户姓名" prop="queueStatus">
          <el-select v-model="queryModel.queueStatus" size="small">
            <el-option v-for="{index,name,code} in $dict.getDictData('QueueStatus')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="证件号" prop="changeHandType">
          <el-select v-model="queryModel.changeHandType" size="small">
            <el-option v-for="{index,name,code} in $dict.getDictData('ChangeHandType')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="updateName">
          <el-input v-model="queryModel.updateName"></el-input>
        </el-form-item>
        <el-form-item label="发送人" prop="reviewer">
          <el-input v-model="queryModel.reviewer"></el-input>
        </el-form-item>
        <el-form-item label="发送时间" prop="agentName">
          <el-input v-model="queryModel.agentName"></el-input>
        </el-form-item>
        <el-form-item label="发送状态" prop="agentName">
          <el-input v-model="queryModel.agentName"></el-input>
        </el-form-item>
        <el-form-item label="账户队列" prop="agentName">
          <el-input v-model="queryModel.agentName"></el-input>
        </el-form-item>
        <el-form-item label="轻渠道队列" prop="agentName">
          <el-input v-model="queryModel.agentName"></el-input>
        </el-form-item>
        <el-form-item label="机构号" prop="agentName">
          <el-input v-model="queryModel.agentName"></el-input>
        </el-form-item>
      </template>
    </data-form>

    <data-box :data="queueDataSet" @onPageChange="refreshData" :page="pageService">
      <template slot="columns">
        <el-table-column prop="queueCode" label="账户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="queueName" label="与客户关系" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="queueCategory" label="客户姓名" :formatter="(row) => $filter.dictConvert(row.queueCategory,'QueueCategory')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="queueStatus" label="手机号" :formatter="(row) => $filter.dictConvert(row.queueStatus,'QueueStatus')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <!-- <el-table-column v-if="queueType !== 'ROBOT'" prop="changeHandType" label="转手标识" :formatter="(row) => $filter.dictConvert(row.changeHandType,'ChangeHandType')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="queueType !== 'ROBOT'" prop="balanceWay" label="金额种类" :formatter="(row) => $filter.dictConvert(row.balanceWay,'BalanceWay')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="queueType !== 'ROBOT'" prop="balanceDimension" label="分配维度" :formatter="(row) => $filter.dictConvert(row.balanceDimension,'BalanceDimension')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="queueType !== 'ROBOT'" prop="distributionMode" label="分配模式" :formatter="(row) => $filter.dictConvert(row.distributionMode,'DistributionMode')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column> -->
        <el-table-column prop="strategyName" label="身份证号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="updateName" label="所属队列" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="updateTime" label="模板名称" :formatter="(row) => $filter.dateTimeFormat(row.updateTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="recordType != 'APP'" prop="lockEndDate" label="短信内容" :formatter="(row) => $filter.dictConvert(row.lockEndDate,'LockEndDate')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="recordType != 'message'" prop="lockEndDate" label="APP账号"  :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="recordType != 'message'" prop="lockEndDate" label="发送内容"  :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewer" label="经办代号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewerDate" label="操作员" :formatter="(row) => $filter.dateTimeFormat(row.reviewerDate)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewMsg" label="发送时间" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reviewMsg" label="发送状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>

  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import {Layout, Dependencies } from '~/core/decorator';
import { PageService } from '~/utils/page.service';

import { QueueService } from "~/services/domain-service/queue-manage.service";
import { QueueLogService } from "~/services/domain-service/queue-log.service";
import AddRobotQueue from '~/components/queue-manage/add-robot-queue.vue';
import AddPithyQueue from '~/components/queue-manage/add-pithy-queue.vue';
import QueueModifyLog from '~/components/queue-manage/queue-modify-log.vue';
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { MENU_CHANNEL } from "~/config/enum.config"

import { Prop } from 'vue-property-decorator';
@Layout('workspace')
@Component({
  components: {
    AddRobotQueue,
    AddPithyQueue,
    QueueModifyLog,
  },
})
export default class RecordList extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(QueueService)
  private queueService: QueueService;
  @Dependencies(QueueLogService)
  private queueLogService: QueueLogService;
  @Prop() private recordType;
  private queueId = '';
  private readOnly = false;
  private edit = false;
  private showGuzhi = true;
  private queryModel: any = {
    queueName: '',
    queueCode: '',
    queueCategory:'',
    queueStatus: '',
    changeHandType: '',
    updateName: '',
    reviewer:'',
    agentName: '',
  };
  private queueDataSet: any[] = [];
  private dialog: any = {
    add:false,
    addAgent:false,
    title1:'',
  };
  private mounted() {
    console.log('this.recordType', this.recordType)
    this.queryModel.queueCategory = this.recordType
    this.refreshData();
  }
  private refreshData() {
    // this.queueService
    //   .getAllCaseQueue(this.queryModel, this.pageService, {})
    //   .subscribe((data) => {
    //     this.queueDataSet = data;
    //   });
  }
  /**
   * 进入查看执行页
   */
  private openExecutionPage(row) {
    this.$router.openCaseDetail(row.id, {
      menuChannel: MENU_CHANNEL.Query_case_query,
      hiddenCaseList: true,
      hiddenAction: true
    })
  }

}
</script>

<style lang="less" scoped>
.caseNumber{
  color: #409eff;
  cursor: pointer;
}
</style>
