<template>
  <!-- 人员管理任务执行 -->
  <section class="page outsource-commission">
    <data-form
      :model="model"
      @onSearch="refreshData"
      @handleResetForm="handleResetForm"
      autoSearch
      :page="pageService"
    >
      <template slot="inputs">
        <el-form-item label="BPM工单号:" prop="bpmOrderNo">
          <el-input
            v-model="model.bpmOrderNo"
            placeholder="请输入"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="BPM工单结果:" prop="bpmStatus">
          <el-select
            v-model="model.bpmStatus"
            placeholder="请选择"
            clearable
            filterable
          >
            <el-option
              v-for="{ name, code } in BPMRESULT"
              :key="code"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="任务编号" prop="taskId">
          <el-input
            v-model="model.taskId"
            placeholder="请输入"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="发起时间" prop="createdAt">
          <el-date-picker
            v-model="model.createdAt"
            type="daterange"
            range-separator="-"
            clearable
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="生效时间" prop="effectiveTime">
          <el-date-picker
            v-model="model.effectiveTime"
            type="daterange"
            range-separator="-"
            clearable
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="发起人" prop="createdBy">
          <el-input
            v-model="model.createdBy"
            placeholder="请输入"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="规则名称" prop="ruleName">
          <el-input
            v-model="model.ruleName"
            placeholder="请输入"
            clearable
          ></el-input>
        </el-form-item>
        <el-form-item label="调整类型" prop="ruleConfigType">
          <el-select
            v-model="model.ruleConfigType"
            placeholder="请选择"
            clearable
            filterable
          >
            <el-option
              v-for="{ name, code } in TYPECONFIG"
              :key="code"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类摘要1" prop="mainRuleCategory">
          <el-select
            v-model="model.mainRuleCategory"
            placeholder="请选择"
            clearable
            filterable
          >
            <el-option
              v-for="item in [
                ...allListData.classifyOne,
                ...allListData.classifySched
              ]"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类摘要2" prop="subRuleCategory">
          <el-select
            v-model="model.subRuleCategory"
            placeholder="请选择"
            clearable
            filterable
          >
            <el-option
              v-for="item in allListData.classifyTwo"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="执行状态" prop="executionState">
          <el-select
            v-model="model.executionState"
            placeholder="请选择"
            clearable
            filterable
          >
            <el-option
              v-for="{ name, code } in EXECUTESTATUS"
              :key="code"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      @onPageChange="refreshData"
      :data="dataList"
      :page="pageService"
      hiddenIndex
    >
      <template slot="columns">
        <el-table-column
          prop="id"
          label="任务编号"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="ruleName"
          label="规则名称"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="ruleConfigType"
          label="调整类型"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
          <template slot-scope="{ row }">
            {{ row.ruleConfigType === "PERSON" ? "人员信息调整" : "排班信息调整" }}
          </template>
        </el-table-column>
        <el-table-column
          prop="bpmSecondCategory"
          label="分类摘要1"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="bpmThirdCategory"
          label="分类摘要2"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="createdBy"
          label="发起人"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          :formatter="row => $filter.dateTimeFormat(row.createdAt)"
          label="发起时间"
          prop="createdAt"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :formatter="row => $filter.dateTimeFormat(row.effectiveTime)"
          label="生效时间"
          prop="effectiveTime"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="bpmOrderNo"
          label="BPM工单号"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="bpmResult"
          label="BPM审批结果"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
          :formatter="row => handleResult(row.bpmResult)"
        >
        </el-table-column>
        <el-table-column
          :formatter="row => $filter.dateTimeFormat(row.bpmApprovalTime)"
          label="审批时间"
          prop="bpmApprovalTime"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="status"
          label="执行状态"
          :min-width="$helper.getColumnWidth(2)"
          show-overflow-tooltip
          :formatter="
            row => EXECUTESTATUS.find(item => item.code === row.status).name
          "
        >
        </el-table-column>
        <el-table-column
          prop="executeTime"
          label="执行时间"
          :min-width="$helper.getColumnWidth(2)"
          :formatter="row => $filter.dateTimeFormat(row.executeTime)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="{ row }">
            <el-button
              type="text"
              size="small"
              v-auth="60000301"
              @click="
                dialog.isShow = true;
                dialog.selectRow = row;
              "
              >查看</el-button
            >
            <el-popconfirm
              class="el-popconfirm"
              :title="handleMsgRender(row)"
              @confirm="handleYes(row.id)"
            >
              <template>
                <el-button
                  slot="reference"
                  type="text"
                  size="small"
                  v-auth="60000302"
                  :disabled="row.status === 'FAIL' || row.status === 'SUCCESS'"
                  >停止运行</el-button
                >
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <!-- 查看  -->
    <el-dialog
      title="任务执行明细查看"
      :center="true"
      :visible.sync="dialog.isShow"
      width="1200px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @open="$nextTick(() => $refs['modify-dialog-task'].refresh())"
      :destroy-on-close="true"
    >
      <modify-dialog-task
        ref="modify-dialog-task"
        @refreshData="refreshData"
        @close="dialog.isShow = false"
        :selectRow="dialog.selectRow"
        :isShow="dialog.isShow"
      >
      </modify-dialog-task>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { Watch } from "vue-property-decorator";
import { PersonService } from "~/services/person-service/person-management.service";
import ModifyDialogTask from "./components/modify-dialog-task.vue";
import {
  ISSWITCH,
  TYPECONFIG,
  BPMRESULT,
  ISSEACONFIG,
  EXECUTESTATUS,
  SUBSTITUTIONCONFIG
} from "~/pages/person-management/constant";

@Layout("workspace")
@Component({
  components: {
    ModifyDialogTask
  }
})
export default class DayOfMonitoring extends Vue {
  @Dependencies(PersonService)
  private PersonService: PersonService;
  @Dependencies(PageService)
  private pageService: PageService;

  private BPMRESULT: any = BPMRESULT;
  private TYPECONFIG: any = TYPECONFIG;
  private EXECUTESTATUS: any = EXECUTESTATUS;

  private dataList: any = [];
  private dialog: any = {
    isShow: false,
    selectRow: {}
  };

  private allListData: any = {
    classifyOne: [],
    classifyTwo: [],
    classifySched: []
  };

  private model: any = {
    bpmOrderNo: "",
    bpmStatus: "",
    taskId: "",
    createdBy: "",
    createdAt: "",
    effectiveTime: "",
    ruleName: "",
    ruleConfigType: "",
    mainRuleCategory: "",
    subRuleCategory: "",
    executionState: "",
    executionResult: ""
  };

  @Watch("model.mainRuleCategory")
  private change(val) {
    this.model.subRuleCategory = "";
    this.allListData.classifyTwo = [];
    const res = [
      ...this.allListData.classifyOne,
      ...this.allListData.classifySched
    ].find(item => item.code === val);
    if (res) {
      this.PersonService.constantQuery({
        parentParamCode: res.code,
        paramStatus: 1
      }).subscribe(res => {
        if (Array.isArray(res)) {
          const resData = JSON.stringify(res)
            .replace(/"paramName":/g, '"name":')
            .replace(/"paramCode":/g, '"code":');
          this.allListData.classifyTwo = JSON.parse(resData);
        }
      });
    }
  }

  /**
   * 获取任务列表
   */
  private refreshData() {
    const params = { ...this.model };
    params.startingTime = this.$filter.dateRanageFormatDay(
      this.model.createdAt
    ).start;
    params.endingTime = this.$filter.dateRanageFormatDay(
      this.model.createdAt
    ).end;
    params.startEffectiveTime = this.$filter.dateRanageFormatDay(
      this.model.effectiveTime
    ).start;
    params.endEffectiveTime = this.$filter.dateRanageFormatDay(
      this.model.effectiveTime
    ).end;
    delete params.createdAt;
    delete params.effectiveTime;
    this.PersonService.getTaskQuery({ ...params }, this.pageService).subscribe(
      res => {
        if (res && Array.isArray(res)) {
          this.dataList = res;
        }
      }
    );
  }

  private handleMsgRender = value =>
    `是否停止当前${
      value?.ruleConfigType === "PERSON" ? "人员信息调整" : "排班信息调整"
    }的执行?`;

  private handleYes = id => {
    this.PersonService.suspend({ taskIds: [id] }).subscribe(res => {
      if (res) {
        this.$message.success(res);
        this.refreshData();
      }
    });
  };

  private mounted() {
    this.refreshData();
    this.PersonService.constantQuery({
      parentParamCode: "personMgrSum",
      paramStatus: 1
    }).subscribe(res => {
      if (Array.isArray(res)) {
        const resData = JSON.stringify(res)
          .replace(/"paramName":/g, '"name":')
          .replace(/"paramCode":/g, '"code":');
        this.allListData.classifyOne = JSON.parse(resData);
      }
    });
    this.PersonService.constantQuery({
      parentParamCode: "schedMgrSum",
      paramStatus: 1
    }).subscribe(res => {
      if (Array.isArray(res)) {
        const resData = JSON.stringify(res)
          .replace(/"paramName":/g, '"name":')
          .replace(/"paramCode":/g, '"code":');
        this.allListData.classifySched = JSON.parse(resData);
      }
    });
  }

  private handleResult(status) {
    if (status === "REFUSED") {
      return "拒绝";
    } else if (status === "PASS") {
      return "通过";
    } else {
      return "";
    }
  }

  private handleResetForm() {
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
