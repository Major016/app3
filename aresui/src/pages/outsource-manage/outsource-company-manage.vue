<!-- 外包公司管理 -->
<template>
  <section class="page outsource-company-manage">
    <data-form :model="outsourceCompanyModel" @onSearch="refreshData" @handleResetForm="handleResetForm" :page="pageService">
      <template slot="inputs">
        <el-form-item label="公司名称：" prop="companyName">
          <el-input v-model.trim="outsourceCompanyModel.companyName"></el-input>
        </el-form-item>
        <el-form-item label="公司代码：" prop="companyCode">
          <el-input v-model="outsourceCompanyModel.companyCode"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="companyStatus">
          <el-select v-model="outsourceCompanyModel.companyStatus" clearable>
            <el-option label="启用" value="ENABLED"></el-option>
            <el-option label="停用" value="DISABLED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="适用手别：" prop="handLevelListOption">
          <el-select v-model="handLevelListOption" multiple collapse-tags clearable>
            <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始作业时间：" prop="startWork">
          <el-date-picker v-model="outsourceCompanyModel.startWork" value-format="yyyy-MM-dd HH:mm:ss" type="datetime" placeholder="选择日期时间"></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="outsourceCompanyData" @onPageChange="refreshData" :page="pageService">
      <template slot="buttons">
        <el-button @click="add" v-auth="25150001">新增</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="公司名称" prop="companyName" show-overflow-tooltip></el-table-column>
        <el-table-column label="公司代码" prop="companyCode" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" prop="companyStatus" :formatter="(row) => $filter.dictConvert(row.companyStatus,'CommonState')" show-overflow-tooltip></el-table-column>
        <el-table-column label="联系人姓名" prop="contactName" show-overflow-tooltip></el-table-column>
        <el-table-column label="联系电话" prop="contactPhone" show-overflow-tooltip></el-table-column>
        <el-table-column label="联系邮箱" prop="contactEmail" show-overflow-tooltip></el-table-column>
        <el-table-column label="开始作业时间" prop="startWork" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建人" prop="createdRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建时间" prop="createdAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="修改人" prop="updatedRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="修改时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(5)">
          <template slot-scope="scope">
            <el-button type="text" @click="view(scope.row)" v-auth="25150004">查看</el-button>
            <el-button type="text" @click="update(scope.row)" v-auth="25150002">修改</el-button>
            <el-button type="text" @click="del(scope.row)" v-auth="25150003">删除</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增/编辑外包公司 -->
    <el-dialog :title="dialogTitle" :center="true" :visible.sync="dialog.updateCompanyFlag" @close="closeUpdateCompany" width="700px" :close-on-click-modal="false" :close-on-press-escape="false">
      <update-company v-if="dialog.updateCompanyFlag" :handLevelList="handLevelList" :caseField="caseField" :orderFields="orderFields"
        :updateInfo="updateInfo" :addOrUpdate="addOrUpdate" :id="companyId" ref="update-company" @success="refreshData"
        @close="dialog.updateCompanyFlag = false"></update-company>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Watch } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { OutsourceCompanyService } from "~/services/outsource-service/outsource-company.service";
import UpdateCompany from "~/components/system-manage/outsource-manage/update-company.vue";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

@Layout("workspace")
@Component({
  components: {
    UpdateCompany
  }
})
export default class OutsourceCompanyManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceCompanyService) private outsourceCompanyService: OutsourceCompanyService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;

  private outsourceCompanyModel: any = {
    companyName: "",
    companyCode: "",
    companyStatus: "",
    startWork: ""
  };
  private updateInfo: any = {};
  private handLevelList = [];
  private handLevelListOption = [];
  private caseField = [];
  private orderFields = [];
  private outsourceCompanyData = [{}];
  private dialogTitle = "新增外包公司";
  private dialog = {
    updateCompanyFlag: false
  };
  private addOrUpdate = "add";
  private companyId: any = null;

  @Watch('outsourceCompanyModel.companyCode') private noBlank(newVal) {
    this.outsourceCompanyModel.companyCode = newVal.replace(/\s/g, '')
  }

  private created() {
    this.getConstant();
    this.refreshData();
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = Array.isArray(res.content) ? res.content : [];
    });
    this.constantConfigService.queryConstant({ parentParamCode: "caseField", paramStatus: 1 }).subscribe(res => {
      this.caseField = Array.isArray(res.content) ? res.content : [];
    });
    this.constantConfigService.queryConstant({ parentParamCode: "orderFields", paramStatus: 1 }).subscribe(res => {
      this.orderFields = Array.isArray(res.content) ? res.content : [];
    });
  }

  private refreshData() {
    this.outsourceCompanyModel.handLevel = this.handLevelListOption.join(",");
    this.outsourceCompanyService.getAllOutCompany(this.outsourceCompanyModel, this.pageService).subscribe(res => {
      this.outsourceCompanyData = Array.isArray(res) ? res : [];
    })
  }

  private handleResetForm() {
    this.handLevelListOption = [];
  }

  private closeUpdateCompany() {
    const updateCompany = (this.$refs['update-company'] as any);
    if (updateCompany) {
      updateCompany.closeDialog();
    }
  }

  private add() {
    this.addOrUpdate = "add";
    this.dialogTitle = "新增外包公司";
    this.updateInfo = {};
    this.dialog.updateCompanyFlag = true;
  }

  private view(row) {
    this.addOrUpdate = "view";
    this.companyId = row.id;
    this.dialogTitle = "外包公司详情";
    this.outsourceCompanyService.viewCompanyDetail({ id: row.id }).subscribe(res => {
      this.updateInfo = res;
      this.dialog.updateCompanyFlag = true;
    })
  }

  private update(row) {
    this.addOrUpdate = "update";
    this.companyId = row.id;
    this.dialogTitle = "修改外包公司";
    this.outsourceCompanyService.viewCompanyDetail({ id: row.id }).subscribe(res => {
      this.updateInfo = res;
      this.dialog.updateCompanyFlag = true;
    })
  }

  private del(row) {
    this.$confirm("确认删除此数据？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.outsourceCompanyService.deleteCompany({ id: row.id }).subscribe(res => {
        this.refreshData();
      })
    }).catch(() => {
      return false
    ;
    })
  }
}
</script>

<style lang='less' scoped>
</style>
