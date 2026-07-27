<template>
  <!-- 智能催收-信函打印 -->
  <section class="page letter-collection">
    <data-form :model="model" @onSearch="refreshData" :page="pageService" @handleResetForm="handleResetForm">
      <template slot="inputs">
        <el-form-item label="订单编号" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名" prop="personalName">
          <el-input v-model.trim="model.personalName"></el-input>
        </el-form-item>
        <el-form-item label="当前催收员" prop="currentCollectorRealName">
          <el-input v-model.trim="model.currentCollectorRealName"></el-input>
        </el-form-item>
        <el-form-item label="逾期阶段" prop="overduePeriod">
          <el-select v-model="model.overduePeriod" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('OverduePeriodStatus')" :key="index" :label="name" :value="code.replace(/M|\+/, '')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="案件金额" prop="caseMoney">
          <number-range v-model="model.caseMoney" :isInteger="true"></number-range>
        </el-form-item>
      </template>
    </data-form>

    <data-box :data="dataSet" :selectionList.sync="selectionList" @onPageChange="refreshData" :sort="sortService" :page="pageService">
      <template slot="buttons">
        <el-button @click="LetterBatchPrintClick" v-auth="2212">批量打印</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="caseNumber" label="订单编号" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
        <el-table-column prop="personalName" label="客户姓名" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="mobileNo" label="手机号" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="caseMoney" label="案件金额(元)" :min-width="$helper.getColumnWidth(4)"></el-table-column>
        <el-table-column prop="overdueAmount" label="欠款金额(元)" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="overduePeriod" label="逾期期数" :min-width="$helper.getColumnWidth(3)" :formatter="row => $common.isNotValue(row.overduePeriod) ? '':`M${row.overduePeriod}`">
        </el-table-column>
        <el-table-column prop="overdueDays" label="逾期天数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="currentCollector" label="永久催收员" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="followinTime" label="案件流入时间" :formatter="(row) => $filter.dateTimeFormat(row.followinTime)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
      </template>
    </data-box>

    <!-- 批量打印 -->
    <el-dialog :visible="dialog.letterBatchPrint" :show-close="false" :close-on-click-modal="false" :close-on-press-escape="false" @open="$nextTick(() => $refs['letter-batch-print'].refreshData())">
      <letter-batch-print ref="letter-batch-print" :selectionList="selectionList" @close="refreshData(), dialog.letterBatchPrint = false"></letter-batch-print>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { Getter, Mutation, namespace } from "vuex-class";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import DataForm from "~/components/common/data-form.vue";
import DataBox from "~/components/common/data-box.vue";
import LetterBatchPrint from '~/components/smart-collection/letter-collection/letter-batch-print.vue';
import { SmartCollectionService } from "~/services/domain-service/smart-collection.service";
import NumberRange from '~/components/common/number-range.vue';

@Auth(2203)
@Layout("workspace")
@Component({
  components: {
    LetterBatchPrint,
    NumberRange,
  }
})
export default class LetterCollection extends Vue {
  @Dependencies(PageService)
  private pageService: PageService
  @Dependencies(SortService)
  private sortService: SortService
  @Dependencies(SmartCollectionService)
  private smartCollectionService: SmartCollectionService

  private dataSet: any[] = []
  private selectionList: any[] = []

  private dialog: any = {
    letterBatchPrint: false,
  }

  private model: any = {
    caseNumber: '',
    personalName: '',
    currentCollectorRealName: '',
    overduePeriod: '',
    caseMoney: { min: '', max: '' }
  }

  private refreshData() {
    this.smartCollectionService.getAllCollectionCaseInfo(this.model, this.pageService, this.sortService)
      .subscribe((data) => {
        this.dataSet = data
        this.selectionList = []
      });
  }
  /**
   * 重置
   */
  private handleResetForm() {
    this.model.caseMoney = { min: '', max: '' }
  }

  private mounted() {
    this.refreshData()
  }

  private LetterBatchPrintClick() {
    if (this.selectionList.length === 0) {
      this.$message.info('请先选择案件')
      return
    }
    this.dialog.letterBatchPrint = true
  }
}
</script>

<style lang="less" scoped>
</style>
