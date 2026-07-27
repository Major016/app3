<template>
  <!-- 账户标签调整页面 -->
  <section class="page customer-label-adjustment">
    <data-form :model="model" :page="pageService" @onSearch="refreshData">
      <template slot="inputs">
        <el-form-item label="账户号：" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="修改人代号：" prop="agentName">
          <el-input v-model.trim="model.agentName"></el-input>
        </el-form-item>
        <el-form-item label="复核人代号：" prop="reviewerName">
          <el-input v-model.trim="model.reviewerName"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="applyStatus">
          <el-select clearable placeholder="请选择" v-model="model.applyStatus">
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData('ApplyStatus')"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="dataSet"
      :page="pageService"
      :sort="sortService"
      @onPageChange="refreshData"
    >
      <template slot="buttons">
        <el-button @click="onClickSingle" v-auth="23370">单笔调整</el-button>
        <el-button @click="onClickBatch" v-auth="23371">批量调整</el-button>
        <el-button @click="onClickeExport" v-auth="23372">下载模版</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button @click="onClickDetail(scope.row)" type="text" v-auth="23373"
              >查看</el-button
            >
          </template>
        </el-table-column>
        <el-table-column
          prop="caseNumber"
          label="账户号"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="addTagNames"
          label="新增标签"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(6)"
        >
        </el-table-column>
        <el-table-column
          prop="delTagNames"
          label="释放标签"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="agentCode"
          label="修改人代号"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="loanDate"
          label="修改时间"
          show-overflow-tooltip
          :formatter="row => $filter.dateFormat(row.loanDate)"
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="reviewerCode"
          label="复核人代号"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
        <el-table-column
          prop="reviewerDate"
          label="复核时间"
          show-overflow-tooltip
          :formatter="row => $filter.dateTimeFormat(row.reviewerDate)"
          :min-width="$helper.getColumnWidth(5)"
        >
        </el-table-column>
        <el-table-column
          prop="applyStatus"
          label="状态"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(3)"
          :formatter="
            row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
          "
        >
        </el-table-column>
        <el-table-column
          prop="note"
          label="注记"
          show-overflow-tooltip
          :min-width="$helper.getColumnWidth(4)"
        >
        </el-table-column>
      </template>
    </data-box>

    <!-- 单笔调整 -->
    <el-dialog
      :close-on-click-modal="false"
      :visible.sync="dialog.single"
      title="单笔调整"
      :close-on-press-escape="false"
      append-to-body
      @open="
        $nextTick(() => {
          $refs['single-adjustment'].getAllCTList('AT');
        })
      "
    >
      <single-adjustment
        @close="dialog.single = false"
        @refreshData="refreshData"
        ref="single-adjustment"
        :tagType="tagType"
        :row="row"
      />
    </el-dialog>

    <!-- 批量调整 -->
    <el-dialog
      :close-on-click-modal="false"
      :visible.sync="dialog.caseExcelImport"
      title="批量调整"
      :close-on-press-escape="false"
      append-to-body
    >
      <case-excel-import-new
        @close="dialog.caseExcelImport = false"
        @success="refreshData"
        :submitType="submitType"
        ref="case-excel-import-new"
      ></case-excel-import-new>
    </el-dialog>

    <!-- 查看 -->
    <el-dialog
      :close-on-click-modal="false"
      :visible.sync="isDetail"
      title="查看账户标签调整记录"
      :close-on-press-escape="false"
      append-to-body
    >
      <single-adjusment-detail :row="row" @close="isDetail = false" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import SingleAdjustment from "~/components/customer-group-management/single-adjustment.vue";
import CaseExcelImportNew from "~/components/common/case-excel-import-new.vue";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { importMenuType } from "~/config/enum.config";
import SingleAdjusmentDetail from "~/components/customer-group-management/single-adjusment-detail.vue";

@Auth(2337)
@Layout("workspace")
@Component({
  components: {
    SingleAdjustment,
    CaseExcelImportNew,
    SingleAdjusmentDetail
  }
})
export default class CustomerLabelAdjustment extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;

  private dataSet: any[] = [];
  private submitType = importMenuType.accountTag;
  private dialog = {
    single: false,
    caseExcelImport: false
  };
  private model: any = {
    caseNumber: "",
    agentName: "",
    reviewerName: "",
    applyStatus: ""
  };
  private tagType: string = "";
  private isDetail: boolean = false;
  private row: any = {};

  private mounted() {
    this.refreshData();
  }

  private refreshData() {
    if (
      this.model.caseNumber &&
      this.$validator.regex.isChineseComma.test(this.model.caseNumber)
    )
      return this.$message.error("请用英文逗号！");
    this.customerGroupManageService
      .findAllCaseTagAdjustApply(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      }, err => console.log(err));
  }

  private paramsHandler() {
    const params = { ...this.model };
    return params;
  }

  /**
   * 单笔调整
   */
  private onClickSingle() {
    this.dialog.single = true;
    this.tagType = "AT";
    this.$nextTick(() => {
      const form: any = this.$refs["single-adjustment"];
      form.isShow = false;
      form.model.note = "";
      form.searchModel.caseNumber = "";
    });
  }

  /**
   * 批量
   */
  private onClickBatch() {
    this.dialog.caseExcelImport = true;
  }

  /**
   * 下载
   */
  private onClickeExport() {
    this.customerGroupManageService.downloadCaseTemplate().subscribe(data => {
      this.$common.downloadFile(data, "账户层标签批量调整模版.xlsx");
    });
  }

  private onClickDetail(row) {
    this.isDetail = true;
    this.row = {
      ...row,
      delTagNamesArr: (row.delTagNames && row.delTagNames.split(",")) || [],
      addTagNamesArr: (row.addTagNames && row.addTagNames.split(",")) || [],
      tagType: "at"
    };
  }
}
</script>

<style lang="less" scoped></style>
