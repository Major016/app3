<template>
  <!-- 催收执行页-历史信息模块-回款记录 -->
  <section class="component money-back-history">
    <!-- 搜索区域 -->
    <data-form :model="searchModel" @onSearch="refreshData" ref="form">
      <template slot="inputs">
        <el-form-item label="回款日期：" prop="overduePeriod">
          <el-date-picker v-model="searchModel.overduePeriod" type="daterange">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="回款金额：" prop="overduePeriod">
          <el-date-picker v-model="searchModel.overduePeriod" type="daterange">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="回款账户：" prop="operatorRealName">
          <el-input v-model="searchModel.operatorRealName" clearable></el-input>
        </el-form-item>
        <el-form-item label="回款账号：" prop="operatorRealName">
          <el-input v-model="searchModel.operatorRealName" clearable></el-input>
        </el-form-item>
        <el-form-item label="催收人员：" prop="operatorRealName">
          <el-input v-model="searchModel.operatorRealName" clearable></el-input>
        </el-form-item>
        <el-form-item label="催收部门：" prop="operatorRealName">
          <el-input v-model="searchModel.operatorRealName" clearable></el-input>
        </el-form-item>
      </template>
    </data-form>
    <!-- 数据列区域 -->
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" :height="200">
      <template slot="columns">
        <el-table-column prop="overduePeriod" label="订单编号" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column label="回款日期" :min-width="$helper.getColumnWidth(5)">
          <template slot-scope="scope">
            <span>{{scope.row.manualConfirmDate | dateTimeFormat}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="id" label="回款金额" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="id" label="回款账户" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="id" label="回款账号" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="id" label="收款账户" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="id" label="收款账号" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="operatorRealName" label="催收人员" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="followContent" label="催收部门" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="followContent" label="备注" :min-width="$helper.getColumnWidth(10)">
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from '~/core/decorator';
import { Prop } from "vue-property-decorator";
import { CaseOperatorPageService } from '~/services/domain-service/case-operator-page.service';


import { PageService } from '~/utils/page.service';
import { SortService } from '~/utils/sort.service';
import { CASE_CHANNEL } from "~/config/enum.config";

@Component({
  components: {


  },
})
export default class MoneyBackHistory extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  /**
   * caseId
   */
  @Prop({ type: String, required: true })
  private caseId: string;

  private searchModel: any = {
    followupBack: '',
    operatorRealName: '',
    overduePeriod: '',
  };
  private dataSet: any[] = [];
  //重置搜索条件
  private resetSearchFelid() {
    const form: any = this.$refs['form'];
    form.resetForm();
  }
  //获取电催行动历史
  private refreshData() {
    this.searchModel.caseId = this.caseId;
    this.searchModel.followupType = CASE_CHANNEL.tel;
    this.caseOperatorPageService
      .caseFollowupRecord(this.searchModel, this.pageService, this.sortService)
      .subscribe((data) => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private activated() {
    // this.refreshData()
  }
}
</script>

<style lang="less" scoped>
</style>
