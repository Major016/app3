<template>
  <!-- 催收执行页-历史信息模块-邮件记录 -->
  <section class="component mail-history">
    <!-- 搜索区域 -->
    <data-form
      :model="searchModel"
      @handleResetForm="handleResetForm"
      @onSearch="refreshData"
      ref="form"
    >
      <template slot="inputs">
        <el-form-item label="发送时间" prop="distributeDate">
          <el-date-picker
            :editable="false"
            placeholder="请选择日期"
            type="daterange"
            v-model="searchModel.distributeDate"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="divisionType">
          <el-select
            clearable
            placeholder="请选择"
            v-model="searchModel.divisionType"
          >
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData(
                ' DivisionType'
              )"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="队列名称" prop="queueName">
          <el-input clearable v-model.trim="searchModel.queueName"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <!-- 数据列区域 -->
    <data-box
      :data="dataSet"
      :height="200"
      :page="pageService"
      @onPageChange="refreshData"
    >
      <template slot="columns">
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="队列名称"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="模版名称"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="关系"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="姓名"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="邮件地址"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="邮件主题"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
          label="发送内容"
          prop="queueName"
        ></el-table-column>
        <el-table-column
          label="状态"
          prop="divisionType"
          :formatter="
            row => $filter.dictConvert(row.divisionType, ' DivisionType')
          "
          :min-width="$helper.getColumnWidth(3)"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(5)"
          label="发送时间"
          :formatter="row => $filter.dateTimeFormat(row.distributeDate)"
          prop="distributeDate"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="经办代码"
          prop="distributeReason"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="操作员"
          prop="customerGroupId"
        ></el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Prop } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";

import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import NumberRange from "~/components/common/number-range.vue";
import { namespace } from "vuex-class";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    NumberRange
  }
})
export default class MailHistory extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;

  private searchModel: any = {
    distributeDate: [],
    queueName: "",
    divisionType: ""
  };
  private dataSet: any[] = [];

  /**
   * 范围组件数据重置
   */
  private handleResetForm() {}

  private refreshData() {
    this.searchModel.caseId = this.caseId;
    const params = { ...this.searchModel };
    params.distributeDateMax = this.$filter.dateRanageFormat(
      this.searchModel.distributeDate
    ).end;
    params.distributeDateMin = this.$filter.dateRanageFormat(
      this.searchModel.distributeDate
    ).start;
    delete params.distributeDate;
    this.caseOperatorPageService
      .caseHistoryTrack(params, this.pageService, this.sortService)
      .subscribe(data => {
        this.dataSet = data;
      });
  }

  private activated() {
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
