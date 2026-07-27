<!-- 分配结果列表 -->
<template>
  <section class="page allocation-result">
    <data-form :model="resultModel" @onSearch="refreshData" :page="pageService" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="任务ID：" prop="id">
          <el-input v-model="resultModel.id" size="small"></el-input>
        </el-form-item>
        <el-form-item label="任务状态：" prop="taskStatus">
          <el-select v-model="resultModel.taskStatus" clearable>
            <el-option label="处理中" value="RUNNING"></el-option>
            <el-option label="成功" value="SUCCESS"></el-option>
            <el-option label="失败" value="FAILURE"></el-option>
          </el-select>
        </el-form-item>
        <!-- <el-form-item label="任务类型：" prop="taskType">
          <el-select v-model="resultModel.taskType" clearable>
            <el-option label="生产" value="PRODUCTION"></el-option>
            <el-option label="试跑" value="TRY_TO_RUN"></el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="创建时间：" prop="createdAt">
          <el-date-picker type="daterange" v-model="createdAt" value-format="yyyy-MM-dd" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="taskList" :page="pageService" @onPageChange="refreshData" hiddenIndex>
      <template slot="columns">
        <el-table-column label="任务ID" prop="id" show-overflow-tooltip></el-table-column>
        <!-- <el-table-column label="任务类型" prop="taskType" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{scope.row.taskType === 'PRODUCTION' ? "生产" : "试跑"}}</span>
          </template>
        </el-table-column> -->
        <el-table-column label="任务状态" prop="taskStatus" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{scope.row.taskStatus === 'RUNNING' ? '处理中' : scope.row.taskStatus === 'SUCCESS' ? '成功' : '失败'}}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createdAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件数量" prop="caseCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="催收资源数量" prop="handleCount" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { AllocationResultService } from "~/services/division-service/allocation-result.service";

@Auth(2509)
@Layout("workspace")
@Component({
  components: {}
})
export default class AllocationResult extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(AllocationResultService) private allocationResultService: AllocationResultService;

  private resultModel: any = {
    id: '',
    taskStatus: '',
    taskType: 'PRODUCTION'
  };
  private createdAt: any = [];
  private taskList: any = [];

  private created() {
    this.refreshData();
  }

  private refreshData() {
    this.resultModel.startAt = this.createdAt ? this.createdAt[0] : '';
    this.resultModel.endAt = this.createdAt ? this.createdAt[1] : '';
    this.allocationResultService.getAllocaResList(this.resultModel, this.pageService).subscribe(res => {
      this.taskList = Array.isArray(res) ? res : [];
    })
  }

  private follFeedback() {
    this.createdAt = []
  }
}
</script>

<style lang='less' scoped>
</style>
