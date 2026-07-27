<template>
  <!-- 客户标签调整页面 -->
  <section class="page customer-label-adjustment">
    <data-form :model="model" :page="pageService" @onSearch="refreshData" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="model.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="修改人：" prop="agentName">
          <el-input v-model.trim="model.agentName"></el-input>
        </el-form-item>
        <el-form-item label="复核人：" prop="reviewerName">
          <el-input v-model.trim="model.reviewerName"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="applyStatus">
          <el-select clearable placeholder="请选择" v-model="model.applyStatus">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('CaseApplyStatus')"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" rowKey="id" :page="pageService" :sort="sortService" @onPageChange="refreshData">
      <template slot="buttons">
        <el-button @click="onClickSingle" v-auth="504001">单笔调整</el-button>
        <el-button @click="onClickBatch(504002)" v-auth="504002">批量客户调整</el-button>
        <el-button @click="onClickexport" v-auth="504003">下载客户模版</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" show-overflow-tooltip :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="addTagNames" label="新增标签" show-overflow-tooltip :min-width="$helper.getColumnWidth(6)">
          <template slot-scope='scope'>
            <span v-if="!scope.row.addTagNames">无</span>
            <span v-else>{{scope.row.addTagNames}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="delTagNames" show-overflow-tooltip label="释放标签" :min-width="$helper.getColumnWidth(5)">
          <template slot-scope='scope'>
            <span v-if="!scope.row.delTagNames">无</span>
            <span v-else>{{scope.row.delTagNames}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="agentName" show-overflow-tooltip label="修改人" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="maintainDate" show-overflow-tooltip label="修改时间" :formatter="row => $filter.dateTimeFormat(row.maintainDate)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="reviewerName" show-overflow-tooltip label="复核人" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="reviewerDate" show-overflow-tooltip label="复核时间" :formatter="row => $filter.dateTimeFormat(row.reviewerDate)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="applyStatus" show-overflow-tooltip label="状态" :min-width="$helper.getColumnWidth(3)" :formatter="
            row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
          ">
        </el-table-column>
        <el-table-column prop="note" label="注记" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <!-- <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button @click="onClickDetail(scope.row)" type="text" v-auth="504004">查看</el-button>
          </template>
        </el-table-column> -->
      </template>
    </data-box>

    <!-- 单笔调整 -->
    <el-dialog :close-on-click-modal="false" :visible.sync="dialog.single" title="单笔调整" :close-on-press-escape="false" append-to-body @open="openSingleAdjustment()">
      <single-adjustment @close="dialog.single = false" @refreshData="refreshData" ref="single-adjustment" :tagType="tagType" :row="row" />
    </el-dialog>

    <!-- 批量调整 -->
    <el-dialog :close-on-click-modal="false" :visible.sync="dialog.caseExcelImport" title="批量调整" :close-on-press-escape="false" append-to-body width="500px">
      <case-excel-import-new @close="dialog.caseExcelImport = false" @success="refreshData" :submitType="submitType" ref="case-excel-import-new"></case-excel-import-new>
    </el-dialog>

    <!-- 查看 -->
    <el-dialog :close-on-click-modal="false" :visible.sync="isDetail" title="查看客户标签调整记录" :close-on-press-escape="false" append-to-body>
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
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";
import app from "~/config/app.config";

@Layout("workspace")
@Component({
  components: {
    SingleAdjustment,
    CaseExcelImportNew,
    SingleAdjusmentDetail
  }
})
export default class CustomerLabelAdjustment extends Vue {
  @State private controlResource: any[];
  @State private userData
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;

  private dataSet: any[] = [];
  private submitType = importMenuType.coustomerTag;
  private dialog = {
    single: false,
    caseExcelImport: false
  };
  private model: any = {
    caseNumber: "",
    agentName: "",
    reviewerName: ""
  };
  private isDetail: boolean = false;
  private tagType: string = "";
  private row: any = {};

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.follFeedback();
    this.pageService.reset();
    this.refreshData();
  }

  private mounted() {
    this.refreshData();
  }

  private refreshData() {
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
    this.tagType = "CT";
    this.$nextTick(() => {
      const form: any = this.$refs["single-adjustment"];
      form.isShow = false;
      form.model.note = "";
      form.searchModel.caseNumber = "";
    });
  }

  private onClickDetail(row) {
    this.isDetail = true;
    this.row = {
      ...row,
      delTagNamesArr: (row.delTagNames && row.delTagNames.split(",")) || [],
      addTagNamesArr: (row.addTagNames && row.addTagNames.split(",")) || [],
      tagType: "ct"
    };
  }

  /**
   * 批量
   */
  private onClickBatch(auth) {
    if (this.controlResource.some(button => button.id === auth)) {
      this.dialog.caseExcelImport = true;
    }
  }

  /**
   * 下载
   */
  private onClickexport() {
    const envPath = window.location.protocol + '//' + window.location.host + app.url.server;
    const url = envPath + this.customerGroupManageService.getCustomerTemplateFileUrl();
    console.log('url: ', url)
    this.$common.downloadFile(url, "客户标签批量调整模版.xlsx");
  }

  private follFeedback() {
    this.model = {
      caseNumber: "",
      agentName: "",
      reviewerName: ""
    };
  }

  /**
   * 打开单笔调整弹窗
   */
  private openSingleAdjustment() {
    this.$nextTick(() => {
      const single: any = this.$refs['single-adjustment'];
      single.submitDisabled = true;
      single.getAllCTList()
    })
  }
}
</script>

<style lang="less" scoped></style>
