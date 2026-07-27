<!-- 稽核查询 -->
<template>
  <section class="page">
    <data-form :model="auditModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="操作人：" prop="operator">
          <el-input v-model="auditModel.operator"></el-input>
        </el-form-item>
        <el-form-item label="稽核类型：" prop="remark">
          <el-select v-model="auditModel.remark" placeholder="请选择稽核类型" clearable>
            <el-option
              v-for="item in remarkList"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model="auditModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="IP地址：" prop="clientIp">
          <el-input v-model="auditModel.clientIp"></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="operateTime">
          <el-date-picker v-model="auditModel.operateTime" value-format="yyyy-MM-dd" type="date" placeholder="选择时间"  :picker-options="pickerOptions"></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="auditData" @onPageChange="refreshData" :page="pageService" row-key="id">
      <template slot="columns">
        <el-table-column label="稽核类型" prop="remark"></el-table-column>
        <el-table-column label="客户号" prop="caseNumber"></el-table-column>
        <el-table-column label="操作人" prop="operator"></el-table-column>
        <el-table-column label="IP地址" prop="clientIp"></el-table-column>
        <el-table-column label="操作时间" prop="operateTime" :formatter="row => $filter.dateTimeFormat(row.operateTime)"></el-table-column>
        <el-table-column label="登录状态" prop="loginStatus"></el-table-column>
        <el-table-column label="原因" prop="failureReason"></el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { LoginService } from "~/services/management-service/login.service";

@Layout("workspace")
@Component({
  components: {}
})
export default class AuditSearch extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(LoginService) private loginService: LoginService;

  private auditModel: any = {
    operator: '',
    remark: '',
    clientIp: '',
    caseNumber: '',
    operateTime: null
  };
  private auditData: any = [];
  private remarkList: any = [];


   private pickerOptions = {
    disabledDate: (time: Date) => {
      // 获取半年前的日期（00:00:00）
      const halfYearAgo = new Date();
      halfYearAgo.setMonth(halfYearAgo.getMonth() - 6);
      halfYearAgo.setHours(0, 0, 0, 0);

      // 获取明天的日期（00:00:00）
      const tomorrow = new Date();
      tomorrow.setDate(tomorrow.getDate() + 1);
      tomorrow.setHours(0, 0, 0, 0);

      // 禁用半年的日期和明天及以后的日期
      return (
        time.getTime() < halfYearAgo.getTime() ||
        time.getTime() >= tomorrow.getTime()
      );
    },
  };


  private created() {
    this.getRemarkType();
  }

  private refreshData() {
    this.loginService.querylog(this.auditModel, this.pageService).subscribe(res => {
      this.auditData = Array.isArray(res) ? res : [];
    })
  }

  private getRemarkType() {
    this.loginService.queryRemarkType({}).subscribe(res => {
      this.remarkList = Array.isArray(res) ? res.map(el => ({ value: el, label: el })) : [];
    })
  }
}
</script>

<style lang="less" scoped>
</style>
