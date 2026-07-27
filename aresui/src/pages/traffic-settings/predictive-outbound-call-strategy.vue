<!-- 预测外呼策略 -->
<template>
  <section class="page rules-code-config">
    <data-form :model="rulesModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="策略名称：" prop="strategyName">
          <el-input v-model.trim="rulesModel.strategyName"></el-input>
        </el-form-item>
        <el-form-item label="规则码：" prop="ruleCode">
          <el-input v-model.trim="rulesModel.ruleCode"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option label="启用" value="ENABLED"></el-option>
            <el-option label="停用" value="DISABLED"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :rowKey="'id'" :page="pageService" @onPageChange="refreshData" hiddenIndex :selectionList.sync="selectionList" ref="tables">
      <template slot="buttons">
        <el-button @click="isVisibleAddEdit=true,mode='add',dataColums={roundStrategyList: [], stopCallStrategyList: [], status: 'ENABLED'}">新增</el-button>
      </template>
      <template slot="buttons">
        <el-button @click="copyEdit">复制并编辑</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="策略名称" prop="strategyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则码" prop="ruleCode" show-overflow-tooltip>
<!--          <template slot-scope="scope">-->
<!--            <span v-for="item in (typeof scope.row.ruleCode === 'string' ? scope.row.ruleCode.split(',') : [])">-->
<!--              {{ruleCodeList.find(i => i.ruleCode === item) ? ruleCodeList.find(i => i.ruleCode === item).ruleName : ''}}-->
<!--            </span>/-->
<!--          </template>-->
        </el-table-column>
        <el-table-column label="轮次" prop="totalRound" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" prop="status" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{scope.row.status === 'ENABLED' ? '启用' : '停用'}}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="edit(scope.row, 'view')">查看</el-button>
            <el-button type="text" size="mini" @click="edit(scope.row, 'edit')">编辑</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增/编辑规则码弹框 -->
    <el-dialog v-if="isVisibleAddEdit" :title="`${mode==='add' ? '新增' : ''}${mode==='edit' ? '编辑' : ''}${mode==='view' ? '查看' : ''}预测外呼策略`" :visible.sync="isVisibleAddEdit" @close="closeDialog('edit')" :center="true" :close-on-click-modal="false" :close-on-press-escape="false">
      <predictive-outbound-call-add :ruleCodeList="ruleCodeList" v-if="isVisibleAddEdit" :closeVlog="closeDialog" :mode="mode" :dataColums="dataColums" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { DepartmentService } from "~/services/management-service/department.service";
import PredictiveOutboundCallAdd from "./predictive-outbound-call-add.vue";
import axios from "axios";
import app from "~/config/app.config";
import {TelCodeManageService} from "~/services/management-service/tel-code-manage.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";
import { StorageService } from "~/utils/storage.service";

const token = StorageService.getItem("userToken", StorageService.session) || "";

@Auth(25147001007)
@Layout("workspace")
@Component({
  components: {
    PredictiveOutboundCallAdd
  }
})
export default class PredictiveOutboundCallStrategy extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;
  @State private userData

  private rulesModel:any = {
    strategyName: '',
    ruleCode: '',
    status: ''
  };
  private dataSet: any[] = [];
  private selectionList: any[] = [];
  private dataColums: any = { status: 'ENABLED' };
  private isVisibleAddEdit = false;
  private mode: string = 'view';
  private ruleCodeList: any[] = [];

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    (this.$refs['tables'] as any).clearSelection();
    this.queryRuleCodeList();
    this.refreshData();
  }

  private created() {
    this.queryRuleCodeList();
    this.refreshData();
  }

  private queryRuleCodeList() {
    this.rulesCodeConfigService.getAllRuleCodes().subscribe((res) => {
    // this.rulesCodeConfigService.getAllRulesCodeList().subscribe((res) => {
      this.ruleCodeList = Array.isArray(res) ? res : [];
    });
  }

  private edit(row, type) {
    axios({
      url: `${app.url.server}api/predict/call/strategy/detail/` + row.id,
      method: 'get',
      headers: {
        "X-UserToken": token
      }
    }).then(res => {
      this.dataColums = { ...res.data, ...row, ruleCode: row.ruleCode.split(',') };
      this.mode = type;
      this.isVisibleAddEdit = true;
    }).catch((res) => {
      this.$message.error(res.response.data.message);
    });
  }

  private copyEdit() {
    if (this.selectionList.length === 0) {
      this.$message.error('至少选择一项！');
      return;
    }
    if (this.selectionList.length > 1) {
      this.$message.error('最多选择一项！');
      return;
    }
    this.edit(this.selectionList[0], 'add')
    // this.mode = 'add';
    // this.isVisibleAddEdit = true;
  }

  private refreshData() {
    axios({
      url: `${app.url.server}api/predict/call/strategyList`,
      method: 'get',
      params: {
        ...this.rulesModel,
        pageNum: this.pageService.pageIndex,
        pageSize: this.pageService.pageSize
      },
      headers: {
        "X-UserToken": token
      }
    }).then(res => {
      if(res.data && Array.isArray(res.data.data) ) {
        this.dataSet = res.data.data;
        this.pageService.total = res.data.total;
      }
    }).catch((res) => {
      this.$message.error(res.response.data.message);
    });
  }

  private closeDialog (flag?) {
    this.isVisibleAddEdit = false;
    if (flag) {
      (this.$refs['tables'] as any).clearSelection();
      this.refreshData();
    }
  }

  private resetData() {
    this.rulesModel = {
      strategyName: '',
      ruleCode: '',
      status: ''
    };
  }
}
</script>

<style lang='less' scoped>

</style>
