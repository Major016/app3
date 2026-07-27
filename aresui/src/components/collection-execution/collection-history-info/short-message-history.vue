<template>
  <!-- 催收执行页-历史信息模块-短信记录 -->
  <section class="component short-message-history">
    <!-- 搜索区域 -->
    <data-form
      :model="searchModel"
      @handleResetForm="handleResetForm"
      @onSearch="refreshData"
      ref="form"
    >
      <template slot="inputs">
        <el-form-item label="发送时间" prop="timeCreated">
          <el-date-picker
            :editable="false"
            placeholder="请选择日期"
            type="daterange"
            v-model="searchModel.timeCreated"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="smsStatus">
          <el-select
            clearable
            placeholder="请选择"
            v-model="searchModel.smsStatus"
          >
            <!-- <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData(
                ' MessageStatus'
              )"
            ></el-option> -->
            <el-option label="发送成功" :value="0"></el-option>
            <el-option label="发送失败" :value="1"></el-option>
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
          prop="templateName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="关系"
          prop="customerRelationship"
          :formatter="
            row => $filter.dictConvert(row.customerRelationship, 'Relationship')
          "
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="姓名"
          prop="customerName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="手机号"
          prop="phone"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
          label="发送内容"
          prop="smsContent"
        ></el-table-column>
        <el-table-column
          label="状态"
          prop="smsStatus"
          :min-width="$helper.getColumnWidth(3)"
        >
          <template slot-scope="scope">
            <span>{{
              scope.row.smsStatus === 0 ? "发送成功" : "发送失败"
            }}</span>
          </template></el-table-column
        >
        <el-table-column
          :min-width="$helper.getColumnWidth(5)"
          label="发送时间"
          :formatter="row => $filter.dateTimeFormat(row.timeCreated)"
          prop="timeCreated"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="经办代码"
          prop="handCode"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="操作员"
          prop="operatorRealName"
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
export default class ShortMessageHistory extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;

  private searchModel: any = {
    timeCreated: [],
    queueName: "",
    smsStatus: ""
  };
  private dataSet: any[] = [];

  /**
   * 范围组件数据重置
   */
  private handleResetForm() {}

  private refreshData() {
    this.searchModel.caseId = this.caseId;
    const params = { ...this.searchModel };
    params.startTime = this.$filter.dateRanageFormat(
      this.searchModel.timeCreated
    ).start;
    params.endTime = this.$filter.dateRanageFormat(
      this.searchModel.timeCreated
    ).end;
    delete params.timeCreated;
    this.caseOperatorPageService
      .findSmsRecordLog(params, this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private activated() {
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
