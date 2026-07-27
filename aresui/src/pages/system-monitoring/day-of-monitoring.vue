<template>
  <!--日批监控-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="开始时间：" prop="begingDate">
          <!-- <el-date-picker :picker-options="$common.datePickDisabledDate(1)" placeholder="请选择日期" type="date" v-model="model.begingDate" value-format="yyyy-MM-dd"></el-date-picker> -->
          <el-date-picker v-model="model.begingDate" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间：" prop="endDate">
          <!-- <el-date-picker :picker-options="$common.datePickDisabledDate(1)" placeholder="请选择日期" type="date" v-model="model.endDate" value-format="yyyy-MM-dd"></el-date-picker> -->
          <el-date-picker v-model="model.endDate" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="处理环节：" prop="jobName">
          <el-select v-model="model.jobName " placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in selectList" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态：" prop="runJobStatus">
          <el-select v-model="model.runJobStatus " placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in  yesOrNo" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService">
      <template slot="columns">
        <el-table-column prop="beginTime" label="开始时间" :formatter="row => $filter.dateTimeFormat(row.beginTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" :formatter="row => $filter.dateTimeFormat(row.endTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="runDuration" label="耗时" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="jobName" label="处理环节" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="runJobStatus" label="处理状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="runJobLog" label="处理日志" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { DayOfMontoringService } from '~/services/system-monitoring/day-of-monitoring-service'
import { PageService } from "~/utils/page.service";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})
export default class DayOfMonitoring extends Vue {
  @Dependencies(DayOfMontoringService)
  private dayOfMontoringService: DayOfMontoringService;
  @Dependencies(PageService)
  private pageService: PageService;
  // 数据列表
  private dataSet: any[] = [];
  private model: any = {
    begingDate: [],
    endDate: [],
    runJobStatus: '',
    jobName: ''
  };

  private selectList: any = [
    { name: '分案结果导入任务', code: 'CASE_RESULT_INFO_JOB' },
    { name: '催收客户联系人导入任务', code: 'PERSONAL_CONTACT_INFO_JOB' },
    { name: '日切任务', code: 'DAY_CLEAR_JOB' },
    { name: '催收案件导入任务', code: 'CASE_INFO_JOB' },
    { name: '催收订单信息导入任务', code: 'LONE_INFO_JOB' },
    { name: '出催信息导入任务', code: 'OUT_COLLECTION_JOB' },
    { name: '自动分案', code: 'CASE_DISTRIBUTE_JOB' },
  ]
  private yesOrNo: any = [{ name: '成功', code: '0' }, { name: '失败', code: '1' }]

  /**
   * 获取策略列表
   */
  private refreshData() {
    const params = { ...this.model }
    params.beginDateAf = this.$filter.dateRanageFormat(this.model.begingDate).end;
    params.beginDatePre = this.$filter.dateRanageFormat(this.model.begingDate).start;
    delete params.begingDate
    params.endDatePre = this.$filter.dateRanageFormat(this.model.endDate).end;
    params.endDateAf = this.$filter.dateRanageFormat(this.model.endDate).start;
    delete params.endDate

    this.dayOfMontoringService
      .monitoring(params, this.pageService)
      .subscribe(data => {
        if (Array.isArray(data)) {
          data.forEach(v => {
            const runJobStatuTarget = this.yesOrNo.find(f => f.code === v.runJobStatus);
            const jobNameTarget = this.selectList.find(f => f.code === v.jobName);
            v.runJobStatus = runJobStatuTarget ? runJobStatuTarget.name : v.runJobStatus;
            v.jobName = jobNameTarget ? jobNameTarget.name : v.jobName;
          });
          this.dataSet = data;
        }
      });
  }
  private mounted() {
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
