<template>
  <!-- 客户标签组调整 -->
  <section class="page case-type-adjustment">
    <data-form :model="model" :page="pageService" @onSearch="refreshData" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="调整类型：" prop="typeName">
          <el-select clearable placeholder="请选择" v-model="model.typeName">
            <el-option :key="id" :label="name" :value="name" v-for="{ id, name } in tagList"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="applyStatus">
          <el-select clearable placeholder="请选择" v-model="model.applyStatus">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('CaseApplyStatus')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="申请人：" prop="agentName">
          <el-input v-model.trim="model.agentName"></el-input>
        </el-form-item>
        <el-form-item label="审核人：" prop="reviewerName">
          <el-input v-model.trim="model.reviewerName"></el-input>
        </el-form-item>
        <!-- <el-form-item label="审核状态" prop="applyStatus">
          <el-select clearable placeholder="请选择" v-model="model.applyStatus">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('ApplyStatus')"></el-option>
          </el-select>
        </el-form-item> -->
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" :sort="sortService" @onPageChange="refreshData" rowKey="id">
      <template slot="buttons">
        <el-button @click="onClickAdjustment" v-auth="503001">单笔调整</el-button>
      </template>
      <template slot="columns">
        <!-- <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button @click="onClickDetail(scope.row)" type="text" v-auth="23351">查看</el-button>
          </template>
        </el-table-column> -->
        <el-table-column prop="caseNumber" label="客户号" show-overflow-tooltip :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="typeName" label="调整类型" show-overflow-tooltip :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="note" label="调整原因" show-overflow-tooltip :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="agentName" label="申请人" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="maintainDate" label="申请时间" show-overflow-tooltip :formatter="row => $filter.dateTimeFormat(row.maintainDate)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="reviewerName" label="审核人" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="reviewerDate" label="审核时间" show-overflow-tooltip :formatter="row => $filter.dateTimeFormat(row.reviewerDate)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="applyStatus" label="审核状态" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)" :formatter="
            row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
          ">
        </el-table-column>
      </template>
    </data-box>

    <!-- 单比调整 -->
    <el-dialog :close-on-click-modal="false" :visible.sync="dialog" title="单笔调整" :close-on-press-escape="false" append-to-body>
      <case-single-ratio-adjustment
        :urlid="503001"
        @close="dialog = false"
        ref="case-single-ratio-adjustment"
        @refreshData="refreshData"
        :isDetail="isDetail"
        :row="row"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import CaseSingleRatioAdjustment from "~/components/customer-group-management/case-single-ratio-adjustment.vue";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2335)
@Layout("workspace")
@Component({
  components: {
    CaseSingleRatioAdjustment
  }
})
export default class CaseTypeAdjustment extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;

  @State private userData

  private dataSet: any[] = [];
  private tagList: any[] = [];

  private model: any = {
    typeName: "",
    agentName: "",
    reviewerName: "",
    applyStatus: "",
    caseNumber: ""
  };

  private dialog: boolean = false;
  private isDetail: boolean = false;
  private row: any = {};

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.follFeedback();
    this.pageService.reset();
    const form: any = this.$refs["case-single-ratio-adjustment"];
    if (form) form.getCaseTagList();
    this.getTags();
    this.refreshData();
  }

  private mounted() {
    this.refreshData();
    this.getTags();
  }

  private getTags() {
    this.customerGroupManageService.getEffectTypes()
      .subscribe(data => { this.tagList = data })
  }

  private refreshData() {
    this.customerGroupManageService
      .findAllApply(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private paramsHandler() {
    const params = { ...this.model };
    return params;
  }

  private onClickDetail(row) {
    this.dialog = true;
    this.isDetail = true;
    this.row = row;
    this.$nextTick(() => {
      const form: any = this.$refs["case-single-ratio-adjustment"];
      form.isShow = true;
      form.dataHandler(this.row.caseNumber);
      form.model.typeId = this.row.typeId;
      form.model.note = this.row.note;
    });
  }

  private onClickAdjustment() {
    this.dialog = true;
    this.isDetail = false;
    this.$nextTick(() => {
      const form: any = this.$refs["case-single-ratio-adjustment"];
      form.searchModel.caseNumber = "";
      form.model = {};
      form.isShow = false;
    });
  }

  private follFeedback() {
    this.model = {
      typeName: "",
      agentName: "",
      reviewerName: "",
      applyStatus: ""
    };
  }
}
</script>

<style lang="less" scoped></style>
