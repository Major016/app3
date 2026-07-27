<!-- BPO案件导入 -->
<template>
  <section class="page bpo-import">
    <data-form :model="bpoModel" @onSearch="refreshData" :page="pageService" @handleResetForm="resetData" ref="data-form">
      <template slot="inputs">
        <el-form-item label="文件名称：" prop="fileName">
          <el-input v-model="bpoModel.fileName"></el-input>
        </el-form-item>
        <el-form-item label="操作人：" prop="operatorName">
          <el-input v-model="bpoModel.operatorName"></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="operateTime">
          <el-date-picker type="daterange" :editable="false" v-model="bpoModel.operateTime" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="bpoData" @onPageChange="refreshData" hiddenIndex :page="pageService" ref="bpo-table">
      <template slot="buttons">
        <el-button @click="caseImport()">案件导入</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="文件名称" prop="fileName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件数量" prop="caseCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="是否已分案" prop="caseDistributeFlag" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作时间" prop="createdAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作人" prop="operatorName" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>

    <!-- 案件导入 -->
    <el-dialog
      title="案件导入"
      :visible.sync="dialog.caseImport"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="dialog.caseImport = false"
      append-to-body
      width="500px"
    >
      <case-import v-if="dialog.caseImport" @closeCaseImport="closeCaseImport" @refreshData="refreshData"></case-import>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Watch } from "vue-property-decorator";
import { State } from "vuex-class";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import CaseImport from "~/components/division-manage/case-import.vue";
import { CaseManager } from "~/services/division-service/bpo-import.service";
import { PageService } from "~/utils/page.service";

interface BpoModel {
  fileName?: string,
  operatorName?: string,
  operateTime?: string
}

@Layout("workspace")
@Component({
  components: {
    CaseImport
  }
})
export default class EmptyRunDetail extends Vue {
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(CaseManager) private caseManager: CaseManager;
  @Dependencies(PageService) private pageService: PageService;

  @State private userData: any;

  private bpoModel: BpoModel = {
    fileName: '',
    operatorName: '',
    operateTime: ''
  };
  private bpoData: any = [];
  private dialog: any = {
    caseImport: false
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.bpoData = [];
    const form: any = this.$refs['data-form'];
    form.resetForm();
    this.pageService.reset();
  }

  private created() {
    this.refreshData();
  }

  private refreshData() {
    const { operateTime } = this.bpoModel;
    const params: any = { ...this.bpoModel };
    params.startCreateAt = new Date(this.$filter.dateRanageFormat(operateTime).start).getTime();
    params.endCreateAt = new Date(this.$filter.dateRanageFormat(operateTime).end).getTime();
    delete params.operateTime;
    this.caseManager.fileList(this.$filter.filterEmptyData(params), this.pageService).subscribe(res => {
      const { data, pageNum, pageSize, total, responseCode, responseMsg } = res;
      if (responseCode !== 200) {
        this.$notify.error(responseMsg);
      }
      if (Array.isArray(data)) {
        this.bpoData = data;
        this.pageService.pageIndex = pageNum;
        this.pageService.pageSize = pageSize;
        this.pageService.total = total;
      }
    })
  }

  private caseImport() {
    // 此处校验是否可上传文件
    this.dialog.caseImport = true;
  }

  private closeCaseImport() {
    this.dialog.caseImport = false;
  }

  private resetData() {
    this.refreshData();
  }
}
</script>

<style lang='less' scoped>
</style>
