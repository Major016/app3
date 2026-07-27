<template>
  <!-- 数禾-审批流程设置-页面 -->
  <section class="page approval-task">
    <data-form :model="searchModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="流程名称：" prop="taskName">
          <el-input v-model.trim="searchModel.taskName" clearable></el-input>
        </el-form-item>
        <el-form-item label="审批类型：" prop="applyCategory">
          <el-select v-model="searchModel.applyCategory" size="small" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('ApplyCategory')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="commonState">
          <el-select v-model="searchModel.commonState" size="small" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('CommonState')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService">
      <template slot="buttons">
        <el-button @click="addTaskClick" v-auth="404001">新增流程</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="taskName" label="审批流程名称" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyCategory" label="审批类型" :formatter="(row) => $filter.dictConvert(row.applyCategory,'ApplyCategory')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="commonState" label="状态" :formatter="(row) => $filter.dictConvert(row.commonState,'CommonState')" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="operatorRealName" label="操作人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="createdAt" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.updatedAt)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="modifyFlowTask(scope.row, 'edit')" v-auth="404002">编辑</el-button>
            <el-button type="text" size="small" @click="seeFlowTask(scope.row, 'see')" v-auth="404003">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-dialog
      :title="type==='edit'?'修改流程配置':type==='see'?'查看流程配置':'新增流程配置'"
      :visible.sync="dialog.processConfigCommon"
      width="1400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @open="$nextTick(() => $refs['process-config-common'].add())"
      @close="$refs['process-config-common'].reset()"
    >
      <process-config-common ref="process-config-common" :modifyData="modifyData" @close="closeProcessConfig" :type="type"></process-config-common>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Auth, Layout, Dependencies } from '~/core/decorator';
import { PageService } from '~/utils/page.service';
import { SortService } from '~/utils/sort.service';
import { State } from 'vuex-class';
import { FlowTaskService } from '~/services/domain-service/flow-task.service';
import ProcessConfigCommon from '~/components/process-config/process-config-common.vue';
import { Watch } from "vue-property-decorator";

// @Auth(1703)
@Layout('workspace')
@Component({
  components: {
    ProcessConfigCommon,
  },
})
export default class ApprovalTask extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(FlowTaskService) private flowTaskService: FlowTaskService;
  @State private userData
  private modifyData: any = {};
  private searchModel: any = {
    taskName: '',
    applyCategory: '',
    commonState: '',
  };
  private dataSet: any[] = [];
  private dialog: any = {
    processConfigCommon: false,
  };
  private type: string = ''

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.refreshData();
  }

  /**
   * 点击修改按钮
   */
  private modifyFlowTask(row, type) {
    this.type = type
    this.modifyData = { ...row };
    this.dialog.processConfigCommon = true;
  }
  private seeFlowTask(row, type) {
    this.type = type
    this.modifyData = { ...row };
    this.dialog.processConfigCommon = true;
  }
  private created() {
    this.refreshData();
  }
  private refreshData() {
    this.flowTaskService
      .queryFlowTaskList(this.searchModel, this.pageService)
      .subscribe((data) => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }
  /**
   * 点击新增流程按钮
   */
  private addTaskClick() {
    this.type = '';
    this.modifyData = {};
    this.dialog.processConfigCommon = true;
  }
  /**
   * 关闭流程配置
   */
  private closeProcessConfig() {
    this.dialog.processConfigCommon = false;
    this.refreshData();
  }

  private resetData() {
    this.searchModel = {
      taskName: '',
      applyCategory: '',
      commonState: '',
    };
  }
}
</script>

<style lang="less">
</style>
