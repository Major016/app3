<template>
  <!--律师函流水查询-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="strategyName">
          <el-input v-model.trim="model.strategyName" clearable></el-input>
        </el-form-item>
        <el-form-item label="UID：" prop="strategyName">
          <el-input v-model.trim="model.strategyName" clearable></el-input>
        </el-form-item>
        <el-form-item label="短信码：" prop="commonState">
          <el-input v-model.trim="model.strategyName" clearable></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="queueDate">
          <el-date-picker type="daterange" :editable="false" value-format="yyyy-MM-dd" v-model="model.queueDate" placeholder="选择日期时间" clearable>
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService">
      <template slot="columns">
        <el-table-column prop="priorityNo" label="客户号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="priorityNo" label="UID" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="priorityNo" label="客户姓名" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="priorityNo" label="律师函码" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="priorityNo" label="状态" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="priorityNo" label="律师函流水号" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="strategyName" label="请求流水号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="approvalRealName" label="操作人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="approvalTime" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.approvalTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { EntityIdService } from "~/services/management-service/entity-id.service";
import { PageService } from "~/utils/page.service";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})

export default class LawyerLetterFlowInquiry extends Vue {
  @Dependencies(EntityIdService)
  private entityIdService: EntityIdService;
  @Dependencies(PageService)
  private pageService: PageService;
  // 数据列表
  private dataSet: any[] = [];
  // 当前行数据
  private rowData: any = null;
  private modifyData: any = {};
  private model: any = {
    strategyName: "",
    commonState: "",
    id: ""
  };

  /**
   * 获取策略列表
   */
  private refreshData() {
    this.entityIdService
      .getEntityId(this.model, this.pageService)
      .subscribe(data => {
        data.map(f => {
          f.entityTypeCode = f.entityType + f.entityCode
        })
        this.dataSet = data;
      });
  }

  private mounted() {
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
