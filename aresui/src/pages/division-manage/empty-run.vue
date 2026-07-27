<!-- 流程空跑列表 -->
<template>
  <section class="page rules-code-config">
    <data-form :model="rulesModel" @onSearch="onSearch" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="任务ID：" prop="taskId">
          <el-input v-model.trim="rulesModel.taskId"></el-input>
        </el-form-item>
        <el-form-item label="执行状态：" prop="status">
          <el-select v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option label="新建" value="CREATED"></el-option>
            <el-option label="处理中" value="RUNNING"></el-option>
<!--            <el-option label="暂停" value="PAUSED"></el-option>-->
            <el-option label="完成" value="DONE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间：" prop="createdAt">
          <el-date-picker :editable="false" clearable placeholder="选择日期时间" type="daterange" v-model="rulesModel.createdAt"></el-date-picker>
        </el-form-item>
        <el-form-item label="创建人：" prop="createdBy">
          <el-input v-model.trim="rulesModel.createdBy"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" hiddenIndex @update:selectionList="handleSelectionChange" ref="tables">
      <template slot="buttons">
        <el-button @click="addRulesCode" v-auth="2515600133">新增任务</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="任务ID" prop="taskId" show-overflow-tooltip></el-table-column>
        <el-table-column label="执行状态" prop="status" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{ scope.row.status === 'CREATED' ? '新建' : '' }}
              {{ scope.row.status === 'RUNNING' ? '处理中' : '' }}
              {{ scope.row.status === 'PAUSED' ? '暂停' : '' }}
              {{ scope.row.status === 'DONE' ? '完成' : '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => $filter.dateTimeFormat(row.createdAt)" prop="createdAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建人" prop="createdBy" show-overflow-tooltip></el-table-column>
        <el-table-column label="执行客户数" prop="execTotal" show-overflow-tooltip :formatter="(row) =>  $filter.toThousands(row.execTotal, 0)"></el-table-column>
        <el-table-column label="流程名称" prop="flowName" show-overflow-tooltip></el-table-column>
        <el-table-column label="流程版本" prop="flowVersion" show-overflow-tooltip></el-table-column>
        <el-table-column label="批次号" prop="batchNo" show-overflow-tooltip></el-table-column>
<!--        <el-table-column label="失败原因" prop="failReason" show-overflow-tooltip></el-table-column>-->
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="view(scope.row)" v-auth="2515600134">查看明细</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
    <!-- 新增弹框 -->
    <el-dialog width="600px" :visible.sync="isVisibleAddEdit" title="新增空跑任务" @close="closeDialog('edit')" :center="true" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body>
      <el-form :model="editRulesCodeInfo" :rules="editRules" label-width="140px" size="small" ref="edit">
        <el-form-item label="选择流程:" prop="flow">
          <el-select filterable size="mini" v-model="editRulesCodeInfo.flow" style="width: 300px;">
            <el-option v-for="item in bizList" :label="item.value" :value="`${item.key}###${item.value}`" :key="item.key"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="选择客户范围：" prop="customerArea">
          <el-radio-group v-model="editRulesCodeInfo.customerArea" style="width: 300px;">
            <el-radio label="all">全部</el-radio>
            <el-radio label="condition">选择条件</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="editRulesCodeInfo.customerArea !== 'all'" label="uid：" prop="ruleCode">
          <el-input size="mini" v-model="editRulesCodeInfo.uids" maxlength="100" style="width: 300px;"></el-input>
        </el-form-item>
        <el-form-item v-if="editRulesCodeInfo.customerArea !== 'all'" label="逾期天数：" prop="overDueDay">
          <el-input-number size="mini" v-model="editRulesCodeInfo.overDueDayBegin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number size="mini" v-model="editRulesCodeInfo.overDueDayEnd" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item v-if="editRulesCodeInfo.customerArea !== 'all'" label="逾期总金额：" prop="overDueAmount">
          <el-input-number size="mini" v-model="editRulesCodeInfo.overDueAmountBegin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number size="mini" v-model="editRulesCodeInfo.overDueAmountEnd" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
        <el-form-item v-if="editRulesCodeInfo.customerArea !== 'all'" label="逾期阶段：" prop="overDueStage">
          <el-select multiple size="mini" v-model="editRulesCodeInfo.overDueStage" style="width: 300px;">
            <el-option label="M0" value="0"></el-option>
            <el-option label="M1" value="1"></el-option>
            <el-option label="M2" value="2"></el-option>
            <el-option label="M3" value="3"></el-option>
            <el-option label="M4" value="4"></el-option>
            <el-option label="M5" value="5"></el-option>
            <el-option label="M6" value="6"></el-option>
            <el-option label="M6+" value="7"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="editRulesCodeInfo.customerArea !== 'all'" label="欠款总金额：" prop="debtAmount">
          <el-input-number size="mini" v-model="editRulesCodeInfo.debtAmountBegin" :controls="false" class="ipt-number"></el-input-number>
          <span style="margin: 0 5px;">-</span>
          <el-input-number size="mini" v-model="editRulesCodeInfo.debtAmountEnd" :controls="false" class="ipt-number"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button class="bgf" @click="isVisibleAddEdit = false" size="small">取 消</el-button>
        <el-button @click="saveRulesCode" size="small">确 定</el-button>
      </span>
      <div class="remark-info">
        提示： 空跑结果仅用于数据比对使用，不会对当前客户产生影响，另外，频繁使用空跑，容易造成资源损耗引起的性能影响。
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import axios from "axios";
import app from "~/config/app.config";
import {StorageService} from "~/utils/storage.service";
import {State} from "vuex-class";
import { Message } from 'element-ui';
import { Watch } from "vue-property-decorator";

@Auth(2515600132)
@Layout("workspace")
@Component({
  components: {

  }
})
export default class EmptyRun extends Vue {
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @State private userData

  private rulesModel:any = {
    createdBy: '',
    status: '',
    taskId: '',
    createdAt: []
  };
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private dataSet: any[] = [];
  private bizList: any[] = [];
  private isVisibleAddEdit = false;
  private saveFlag = false;
  private timeSet: any = undefined;
  private editRulesCodeInfo: any = {
    customerArea: 'all',
    flow: ''
  };
  private editRules: any = {
    flow: [
      { required: true, message: '请选择流程', trigger: 'blur' },
    ],
    customerArea: [
      { required: true, message: '请选择客户范围', trigger: 'blur' }
    ],
  };
  private editId:any = '';
  private multipleSelection: any[] = [];

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.follFeedback();
    this.page = 1;
    this.size = 10;
    this.total = 0;
    this.refreshData();
    this.getBizFlow();
  }

  private created() {
    this.refreshData();
    this.getBizFlow();
  }

  private beforeDestory() {
    clearTimeout(this.timeSet);
  }

  private onSearch() {
    this.page = 1;
    this.refreshData();
  }

  private refreshData() {
    let beginTime: any = null;
    let endTime: any = null;
    if (this.rulesModel.createdAt && this.rulesModel.createdAt.length) {
      beginTime = new Date(this.rulesModel.createdAt[0]).toLocaleDateString().replace(/\//g, '-') + ' 00:00:00';
      endTime= new Date(this.rulesModel.createdAt[1]).toLocaleDateString().replace(/\//g, '-') + ' 23:59:59';
    }

    const token = StorageService.getItem("userToken", StorageService.session) || "";
    axios({
      url: `${app.url.server}collectionEmptyTask/taskList`,
      method: 'post',
      data: {
        ...this.rulesModel,
        pageNo: this.page,
        pageSize: this.size,
        beginTime,
        endTime
      },
      headers: {
        "X-UserToken": token,
      }
    }).then(res => {
      if (res.status === 200) {
        this.total = res.data.recordTotalCount;
        this.dataSet = res.data.data;
      }
    }).catch((res) => {
      this.$message.error(res.response.data.message);
    });
  }

  private getBizFlow() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    axios({
      url: `${app.url.server}collectionEmptyTask/getBizKey`,
      method: 'get',
      params: {
        token
      },
      headers: {
        "X-UserToken": token,
      }
    }).then(res => {
      const list: any = [];
      if (res.data) {
        Object.keys(res.data).map((item) => {
          list.push({
            key: item,
            value: res.data[item]
          });
        });
        this.bizList = list;
      }
    }).catch((res) => {
      if (res.response && res.response.data && res.response.data.message) {
        Message.error(res.response.data.message);
      }
    });
  }

  private follFeedback() {
    this.rulesModel = {
      createdBy: '',
      status: '',
      taskId: '',
      createdAt: []
    };
  }

  private addRulesCode() {
    this.isVisibleAddEdit = true;
  }

  private handleSelectionChange() {
    this.multipleSelection = (this.$refs["tables"] as any).list;
  }

  private view(row) {
    this.editId = row.id;
    this.$router.push(`/division-manage/empty-run-detail/${row.taskId}`);
  }

  private saveRuleFlag(param) {
      return ( param.customerArea !== 'all'
        && param.uids === undefined
        && param.overDueDayBegin === undefined && param.overDueDayEnd === undefined
        && param.overDueAmountBegin === undefined && param.overDueAmountEnd === undefined
        && param.overDueStage === undefined
        && param.debtAmountBegin === undefined && param.debtAmountEnd === undefined
      ) ? false : true;
  }

  private saveRulesCode() {
    if (this.saveFlag) return;
    const editForm:any = this.$refs.edit;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    editForm.validate(valid => {
      if (valid) {
        const arr: any = this.editRulesCodeInfo.flow.split('###');
        const str1: any = arr[1].split('-')
        const version: any = str1[str1.length - 1];
        const value: any = arr[1].replace(`-${version}`, '')
        let param: any = {
          token,
          flowName: value,
          flowKey: arr[0],
          flowVersion: version,
          customerArea: this.editRulesCodeInfo.customerArea,
        }
        if (param.customerArea !== 'all') {
          param = {
            ...param,
            ...this.editRulesCodeInfo,
          }
        }
        if (param.uids) {
          param.uids = param.uids.split(',');
        }
        if (!this.saveRuleFlag(param)) {
          this.$message('「uid」、「逾期天数」、「逾期阶段」、「逾期总金额」、「欠款总金额」不能同时为空！')
          return false;
        }
        axios({
          url: `${app.url.server}collectionEmptyTask/addTask?p_n=${this.userData.realName}`,
          method: 'post',
          data: param,
          headers: {
            "X-UserToken": token,
          }
        }).then(res => {
          if (res.status === 200) {
            this.$message.success('成功');
            this.isVisibleAddEdit = false;
            this.refreshData();
            this.editRulesCodeInfo = {
              customerArea: 'all'
            }
            this.saveFlag = true;
            this.timeSet = setTimeout(() => {
              this.saveFlag = false;
            }, 2000);
          }
        }).catch((res) => {
          this.$message.error(res.response.data.message);
        });
      }
    });
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    this.refreshData();
  }


  private closeDialog(type) {
    const form: any = this.$refs[type];
    form.resetFields();
  }
}
</script>

<style lang='less' scoped>
.ipt-number {
  width: 142px;
}
.ipt-number /deep/ .el-input {
  width: 142px !important;
  margin: 0 !important;
}
.remark-info {
  width: 400px;
  margin: 10px auto 0;
  font-size: 13px;
  color: gray;
}
</style>
