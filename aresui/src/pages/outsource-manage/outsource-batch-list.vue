<!-- 委外批次列表 -->
<template>
  <section class="page outsource-batch-list">
    <data-form :model="batchMode" @onSearch="refreshData" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="批次号：" prop="batchNo">
          <el-input class="myselect" clearable @clear="onComplexInpClear('batchNo')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.batchNoValue" v-if="fitleValue.batchNoValue && fitleValue.batchNoValue.length" @remove-tag="fitleValue.batchNoValue=undefined,batchMode.batchNoList=undefined,batchMode.batchNo='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="batchMode.batchNo" placeholder="支持输入多个批次号" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='batchNoValue',fitleValue.title='批次号',fitleValue.code='batchNoList'"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="外包公司：" prop="companyCode">
          <el-input class="myselect" clearable @clear="onComplexInpClear('companyCode')" :popper-append-to-body="false" collapse-tags multiple v-model="fitleValue.companyCodeValue" v-if="fitleValue.companyCodeValue && fitleValue.companyCodeValue.length" @remove-tag="fitleValue.companyCodeValue=undefined,batchMode.companyCodeList=undefined,batchMode.companyCode='',$forceUpdate()">
          </el-input>
          <el-input v-model.trim="batchMode.companyCode" placeholder="支持输入多个外包公司" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="dialog.findMoreInfo=true,fitleValue.type='companyCodeValue',fitleValue.title='外包公司',fitleValue.code='companyCodeList'"></i>
          </el-input>
        </el-form-item>
        <!-- <el-form-item label="批次状态：" prop="status">
          <el-select v-model="batchMode.status" clearable>
            <el-option label="待审批" value="PENDING"></el-option>
            <el-option label="审批通过" value="PASS"></el-option>
            <el-option v-for="{ index, name, code } in $dict.getDictData('ApplyStatus')" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="批次手别：" prop="handLevel">
          <el-select v-model="batchMode.handLevel" clearable>
            <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="人工标识：" prop="manualFlag">
          <el-input v-model="batchMode.manualFlag"></el-input>
        </el-form-item>
        <el-form-item label="委外到期日期：" prop="entrustEndDate">
          <el-date-picker v-model="batchMode.entrustEndDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
        <!-- <el-form-item label="委外开始日期：" prop="entrustStartDate">
          <el-date-picker v-model="batchMode.entrustStartDate" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item> -->
        <el-form-item label="生成委外文件状态：" labelWidth="150px" prop="fileStatus">
          <el-select v-model="batchMode.fileStatus" clearable>
            <el-option label="数据同步中" value="PREPARING"></el-option>
            <el-option label="待生成" value="INIT"></el-option>
            <el-option label="正在生成" value="BUILDING"></el-option>
            <el-option label="已生成" value="SUCCESS"></el-option>
            <el-option label="失败" value="FAILURE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审批日期" prop="approval">
          <el-date-picker v-model="batchMode.approval" value-format="yyyy-MM-dd" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="batchData" @onPageChange="refreshData" :selectionList.sync="selectionLists" :page="pageService" hiddenIndex ref="outer-box" rowKey="id">
      <template slot="buttons">
        <el-button @click="createOutFile">生成委外文件</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="批次号" prop="batchNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="外包公司" prop="companyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="批次状态" prop="status" :formatter="row => $filter.dictConvert(`${row.status}`, 'ApplyStatus')" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件笔数" prop="caseAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="生成委外文件状态" :min-width="$helper.getColumnWidth(5)" prop="fileStatus" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{scope.row.fileStatus === 'PREPARING' ? '数据同步中' : ''}}
              {{scope.row.fileStatus === 'INIT' ? '待生成' : ''}}
              {{scope.row.fileStatus === 'BUILDING' ? '正在生成' : ''}}
              {{scope.row.fileStatus === 'SUCCESS' ? '已生成' : ''}}
              <el-tooltip :content="scope.row.failReason" effect="dark" placement="top-start">
                <span v-if="scope.row.fileStatus === 'FAILURE'">
                  失败
                </span>
              </el-tooltip>
            </span>
          </template>
        </el-table-column>
        <el-table-column label="批次手别" prop="handLevel" show-overflow-tooltip></el-table-column>
        <el-table-column label="逾期总额" prop="totalOverdueAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="欠款总额" prop="totalUnpaidAmount" show-overflow-tooltip></el-table-column>
        <el-table-column label="审批日期" prop="approvalAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="委外到期日期" :min-width="$helper.getColumnWidth(4)" prop="entrustEndDate" show-overflow-tooltip></el-table-column>
        <el-table-column label="生成委外文件时间" :formatter="(row) => $filter.dateTimeFormat(row.fileCreatedAt)" :min-width="$helper.getColumnWidth(5)" prop="fileCreatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="人工标识" prop="manualFlag" show-overflow-tooltip></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>
    <el-dialog
      @close="fitleValue.value=undefined,countLimit=false"
      :title="fitleValue.title" :center="true" :visible.sync="dialog.findMoreInfo" width="500px" :close-on-click-modal="false" :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit=false">
        </el-input>
        <p v-if="countLimit" style="color: red">已输入{{this.fitleValue.value.split('\n') ? this.fitleValue.value.split('\n').length : ''}}条, 超出最大限制500条。</p>
        <div class="operate-buttons">
          <el-button @click="dialog.findMoreInfo=false, fitleValue.value=undefined,countLimit=false" class="bgf">取消</el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import {nullStringToUndefined} from "~/utils/nullStringToUndefined";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

@Layout("workspace")
@Component({
  components: {}
})
export default class OutsourceBatchList extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @State private userData

  private batchMode: any = {
    batchNo: "",
    batchNoList: undefined,
    companyCode: "",
    companyCodeList: undefined,
    status: "",
    handLevel: "",
    manualFlag: "",
    fileStatus: "",
    entrustEndDate: [],
    approval: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    // entrustStartDate: []
  };
  private handLevelList = [];
  private batchData: any = [];
  private selectionLists: any = [];
  private dialog: any = { findMoreInfo: false };
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: '',
    type: '',
    code: ''
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['outer-box'] as any).clearSelection();
    this.refreshData();
  }

  private created() {
    this.refreshData();
    this.getConstant();
  }

  private createOutFile() {
    const data: any[] = (this.$refs['outer-box'] as any).list;
    if (data.length === 0) {
      this.$message('至少选择一个选项！');
      return;
    }

    if (data.length === 1 && data[0].fileStatus === 'PREPARING') {
      this.$message.error('数据同步中，请稍后！');
      return;
    }

    this.outsourceCaseService.syncOutsourceFile({ data }).subscribe(res => {
      if (res && res.success === true) {
        this.$message.success(res.msg);
        this.refreshData();
        (this.$refs['outer-box'] as any).clearSelection();
      } else {
        this.$message.error('生成失败！');
      }
    });
  }

  private refreshData() {
    const [entrustEndDateMin = '', entrustEndDateMax = ''] = Array.isArray(this.batchMode.entrustEndDate) ? this.batchMode.entrustEndDate : [];
    const [approvalAtMin = '', approvalAtMax = ''] = Array.isArray(this.batchMode.approval) ? this.batchMode.approval : [];
    const params = {
      batchNo: this.batchMode.batchNo,
      batchNoList: this.batchMode.batchNoList,
      companyCode: this.batchMode.companyCode,
      companyCodeList: this.batchMode.companyCodeList,
      status: this.batchMode.status,
      handLevel: this.batchMode.handLevel,
      manualFlag: this.batchMode.manualFlag,
      fileStatus: this.batchMode.fileStatus,
      entrustEndDateMin,
      entrustEndDateMax,
      approvalAtMin,
      approvalAtMax,
      // entrustStartDateMin: this.batchMode.entrustStartDate ? this.batchMode.entrustStartDate[0] : "",
      // entrustStartDateMax: this.batchMode.entrustStartDate ? this.batchMode.entrustStartDate[1] : ""
    };
    this.outsourceCaseService.viewOutSourceBatchRecord(nullStringToUndefined(params), this.pageService).subscribe(res => {
      this.batchData = Array.isArray(res) ? res : [];
    })
  }

  private resetData() {
    this.batchMode = {
      batchNo: "",
      batchNoList: undefined,
      companyCode: "",
      companyCodeList: undefined,
      status: "",
      handLevel: "",
      manualFlag: "",
      fileStatus: "",
      entrustEndDate: [],
      approval: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    };
    this.fitleValue = {};
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split('\n').filter(i => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.fitleValue[this.fitleValue.type] = ['批量数据'];
    this.batchMode[this.fitleValue.code] = list;
    this.batchMode[this.fitleValue.code.replace('List', '')] = '';
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = '';
  }

  private onComplexInpClear(name) {
    this.fitleValue[name + 'Value'] = undefined;
    this.batchMode[name + 'List'] = undefined;
    this.batchMode[name] = '';
    this.$forceUpdate();
  }
}
</script>

<style lang='less' scoped>
</style>
