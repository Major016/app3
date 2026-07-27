<!-- 空跑查看明细 -->
<template>
  <section class="page rules-code-config">
    <data-form returnBtn="/division-manage/empty-run" :model="rulesModel" @onSearch="onSearch" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="uid：" prop="uids">
          <el-input v-model.trim="rulesModel.uids"></el-input>
        </el-form-item>
        <el-form-item label="客户号：" prop="customers">
          <el-input v-model.trim="rulesModel.customers"></el-input>
        </el-form-item>
        <el-form-item label="规则码：" prop="ruleCodes">
          <el-input v-model.trim="rulesModel.ruleCodes"></el-input>
        </el-form-item>
        <el-form-item label="决策码：" prop="execActionCodes">
          <el-input v-model.trim="rulesModel.strategyCodes"></el-input>
        </el-form-item>
        <el-form-item label="调用结果：" prop="status">
          <el-select v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option label="案件初始化" value="CASE_INIT"></el-option>
            <el-option label="分案成功" value="CASE_DECISION_SUCC"></el-option>
            <el-option label="分案失败" value="CASE_DECISION_FAIL"></el-option>
<!--            <el-option label="案件处理完成" value="CASE_FINISH"></el-option>-->
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" hiddenIndex @update:selectionList="handleSelectionChange" ref="tables">
      <template slot="columns">
        <el-table-column label="uid" prop="uid" show-overflow-tooltip></el-table-column>
        <el-table-column label="客户号" prop="customerNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="调用结果" prop="status" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>
              {{ scope.row.status === 'CASE_INIT' ? '案件初始化' : '' }}
              {{ scope.row.status === 'CASE_DECISION_SUCC' ? '分案成功' : '' }}
              {{ scope.row.status === 'CASE_DECISION_FAIL' ? '分案失败' : '' }}
              {{ scope.row.status === 'CASE_FINISH' ? '案件处理完成' : '' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="规则码" prop="ruleCode" show-overflow-tooltip></el-table-column>
        <el-table-column label="决策码" prop="execActionCode" show-overflow-tooltip></el-table-column>
        <el-table-column label="新案标识" prop="newFlag" show-overflow-tooltip></el-table-column>
        <el-table-column label="扩展字段" prop="extendInfo" show-overflow-tooltip></el-table-column>
        <el-table-column label="重试次数" prop="decisionTryNum" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import {StorageService} from "~/utils/storage.service";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import axios from "axios";
import app from "~/config/app.config";
import { Message } from 'element-ui';

// @Auth(2508)
@Layout("workspace")
@Component({
  components: {
  }
})
export default class EmptyRunDetail extends Vue {
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;

  private multipleSelection: any[] = [];
  private rulesModel:any = {
    uids: '',
    ruleCodes: '',
    strategyCodes: '',
    status: '',
    customers: ''
  };
  private dataSet: any[] = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  /**
   * 重置
   */
  private follFeedback() {
    this.rulesModel = {
      uids: '',
      ruleCodes: '',
      strategyCodes: '',
      status: '',
      customers: ''
    }
  }

  private handleSelectionChange() {
    this.multipleSelection = (this.$refs["tables"] as any).list;
  }

  private created() {
    this.refreshData();
  }

  private onSearch() {
    this.page = 1;
    this.refreshData();
  }

  private refreshData() {
    const param = {
      ...this.rulesModel,
      pageNo: this.page,
      pageSize: this.size,
      taskId: this.$route.params.id
    };
    let messageinfo = '';
    param.uids = param.uids ? this.rulesModel.uids.split(',') : undefined;
    if (param.uids && param.uids.length > 200) messageinfo = '最多支持200个uid搜索！';
    param.ruleCodes = param.ruleCodes ? this.rulesModel.ruleCodes.split(',') : undefined;
    if (param.ruleCodes && param.ruleCodes.length > 200) messageinfo = '最多支持200个规则码搜索！';
    param.customers = param.customers ? this.rulesModel.customers.split(',') : undefined;
    if (param.customers && param.customers.length > 200) messageinfo = '最多支持200个客户号搜索！';
    param.strategyCodes = param.strategyCodes ? this.rulesModel.strategyCodes.split(',') : undefined;
    if (param.strategyCodes && param.strategyCodes.length > 200) messageinfo = '最多支持200个决策码搜索！';
    if (messageinfo) {
      Message(messageinfo);
      return;
    }

    const token = StorageService.getItem("userToken", StorageService.session) || "";
    axios({
      url: `${app.url.server}collectionEmptyTask/getTaskDetails`,
      method: 'post',
      data: param,
      headers: {
        "X-UserToken": token,
      }
    }).then(res => {
      if (res.status === 200) {
        this.total = res.data.recordTotalCount;
        this.dataSet = res.data.data;
      }
    }).catch((res) => {
      if (res.response && res.response.data && res.response.data.message) {
        Message.error(res.response.data.message);
      }
    });
    // this.dataSet = res;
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

}
</script>

<style lang='less' scoped>
</style>
