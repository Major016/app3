<template>
  <!--案件管理-自定义出入催-->
  <section class="page custom-case-collection">
    <data-form
      :model="model"
      @onSearch="refreshData"
      :page="pageService"
      @handleResetForm="follFeedback"
    >
      <template slot="inputs">
        <el-form-item label="导入时间" prop="carNo">
          <el-date-picker
            placeholder="请选择日期"
            type="daterange"
            v-model="model.recordTime"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="principalId">
          <el-select v-model="model.principalId" placeholder="请选择" clearable>
            <el-option
              v-for="{ index, name, id } in exportStatus"
              :key="index"
              :label="name" 
              :value="id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="请求类型" prop="principalId">
          <el-select v-model="model.principalId" placeholder="请选择" clearable>
            <el-option
              v-for="{ index, name, id } in exportStatus"
              :key="index"
              :label="name"
              :value="id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="请求方式" prop="principalId">
          <el-select v-model="model.principalId" placeholder="请选择" clearable>
            <el-option
              v-for="{ index, name, id } in exportStatus"
              :key="index"
              :label="name"
              :value="id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="账户号/客户号" prop="principalId">
          <el-input auto-complete="off" v-model="model.principalId"></el-input>
        </el-form-item>
        <el-form-item label="操作人" prop="principalId">
          <el-input auto-complete="off" v-model="model.principalId"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService">
      <template slot="buttons">
        <!--按钮区域-->
        <el-button @click="dialog.caseExcelImport = true">入催导入</el-button>
        <el-button @click="dialog.caseExcelImport = true">出催导入</el-button>
        <el-button @click="onClickInTemplateImport">入催模版下载</el-button>
        <el-button @click="onClickOutTemplateImport">出催模版下载</el-button>
      </template>
      <template slot="columns">
        <el-table-column
          prop="batchNumber"
          label="导入时间"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="batchNumber"
          label="请求类型"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="batchNumber"
          label="请求方式"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="batchNumber"
          label="客户号/账户号"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="batchNumber"
          label="客户姓名"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="idCard"
          label="状态"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="loanDate"
          label="操作人"
          :formatter="row => $filter.dateFormat(row.loanDate)"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(4)">
          <template slot-scope="scope">
            <el-button @click="onClickDelete(scope.row)" type="text"
              >删除</el-button
            >
          </template>
        </el-table-column>

        <!-- <el-table-column
          prop="principalName"
          label="导入数量"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="personalName"
          label="导入方式"
          :min-width="$helper.getColumnWidth(3)"
        >
        </el-table-column>
        <el-table-column
          prop="idCard"
          label="导入状态"
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="loanDate"
          label="操作人"
          :formatter="row => $filter.dateFormat(row.loanDate)"
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="mobileNo"
          label="操作时间"
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column> -->
        <!-- <el-table-column label="操作" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button @click="onClickDetail(scope.row)" type="text"
              >查看导入详情</el-button
            >
            <el-button @click="onClickFailDetail(scope.row)" type="text"
              >查看失败原因</el-button
            >
            <el-button @click="onClickDelete(scope.row)" type="text"
              >删除</el-button
            >
            <el-button @click="onClickSure(scope.row)" type="text"
              >确认</el-button
            >
          </template>
        </el-table-column> -->
      </template>
    </data-box>

    <!--案件出，入弹出框-->
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="dialog.caseExcelImport"
      title="案件导入"
    >
      <case-excel-import-new
        @close="dialog.caseExcelImport = false"
        @success="refreshData"
        ref="case-excel-import-new"
      ></case-excel-import-new>
    </el-dialog>

    <!-- 导入详情 -->
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="dialog.exportDetail"
      title="导入详情"
    >
      <export-detail @close="dialog.exportDetail = false" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { State } from "vuex-class";
import NumberRange from "~/components/common/number-range.vue";
import CaseExcelImportNew from "~/components/common/case-excel-import-new.vue";
import { PageService } from "~/utils/page.service";
import { CaseInfoService } from "~/services/domain-service/case-info.service";
import { DataImportExcelInfoService } from "~/services/dataimp-service/data-import-excel-info.service";
import ExportDetail from "./export-detail.vue";
@Layout("workspace")
@Component({
  components: {
    NumberRange,
    CaseExcelImportNew,
    ExportDetail
  }
})
export default class CustomCaseCollection extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoService) private caseInfoService: CaseInfoService;
  @Dependencies(DataImportExcelInfoService)
  private importExcelService: DataImportExcelInfoService;

  private dialog: any = {
    caseExcelImport: false,
    exportDetail: false
  };
  private model: any = {};
  // private dataSet: any[] = [{ principalName: 11 }];
  private dataSet: any = [];
  private exportStatus: any = [];

  //获取案件列表
  public refreshData() {
    this.importExcelService
      .getAllImportExcelInfos(this.model, this.pageService)
      .subscribe(data => {
        this.dataSet = data;
      });
  }

  private mounted() {
    // this.refreshData();
  }

  /**
   * 重置
   */
  private follFeedback() {
  }

  /**
   * 查看导入详情
   */
  private onClickDetail(row) {
    this.dialog.exportDetail = true;
  }

  /**
   * 查看失败详情
   */
  private onClickFailDetail(row) {}

  /**
   * 删除
   */
  private onClickDelete(row) {
    this.$confirm("您确定执行该操作吗？", {
      confirmButtonText: "确定",
      cancelButtonText: "取消"
    }).then(() => {});
  }

  /**
   * 确认
   */
  private onClickSure(row) {
    this.$confirm("您确定执行该操作吗？", {
      confirmButtonText: "确定",
      cancelButtonText: "取消"
    }).then(() => {});
  }

  /**
   * 入催模版下载
   */
  private onClickInTemplateImport() {}

  /**
   * 出催模版下载
   */
  private onClickOutTemplateImport() {}
}
</script>

<style lang="less">
.page.introduction-case {
  .data-box {
    .error-row > td {
      color: #ff9813 !important;
      span {
        color: #ff9813 !important;
      }
    }
  }
}
</style>
