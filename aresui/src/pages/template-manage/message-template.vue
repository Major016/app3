<!-- 数禾 - 模板管理 - 公共短信模板 -->
<template>
  <section class="page message-template">
    <data-form :model="dataModel" @onSearch="handleClickSearch">
      <template slot="inputs">
        <el-form-item label="模板代码：" prop="templateCode">
          <el-input v-model="dataModel.templateCode"></el-input>
        </el-form-item>
        <el-form-item label="模板名称：" prop="templateName">
          <el-input v-model="dataModel.templateName"></el-input>
        </el-form-item>
        <el-form-item label="模板状态：" prop="archive">
          <el-select v-model="dataModel.archive" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in [{name:'启用',code:0},{name:'停用',code:1}]" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>

    <data-box @onPageChange="refreshData" :data="templateDataSet" :page="pageService">
      <template slot="buttons">
        <el-button @click="selectedRow = null, dialog.modify = true, dialog.isViewDisabled = 'ADD'" v-auth="25146001">新增模板</el-button>
      </template>
      <!--数据列区域-->
      <template slot="columns">
        <el-table-column prop="templateCode" label="模板代码" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="templateName" label="模板名称" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="templateType" label="模板类型" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            {{scope.row.templateType==='MANUAL'?'手动发送':'自动批量发送'}}
          </template>
        </el-table-column>
        <el-table-column prop="confinedNumber" label="限发次数" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="overdue" label="逾期天数" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <span v-if="scope.row.endOverdue">
              {{`${scope.row.startOverdue}~${scope.row.endOverdue}`}}
            </span>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column prop="archive" label="状态" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            {{scope.row.archive?"停用":"启用"}}
          </template>
        </el-table-column>
        <el-table-column prop="operatorRealName" label="创建人" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" :formatter="(row) => $filter.dateTimeFormat(row.createdAt)" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="updatedRealName" label="修改人" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="updatedAt" label="修改时间" :formatter="(row) => $filter.dateTimeFormat(row.updatedAt)" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button type="text" @click="selectedRow = scope.row, dialog.modify = true, dialog.isViewDisabled = 'VIEW'" v-auth="251560010152">查看</el-button>
            <el-button type="text" @click="selectedRow = scope.row, dialog.modify = true, dialog.isViewDisabled = 'EDIT'" v-auth="25146002">编辑</el-button>
            <el-button type="text" @click="deleteTemplate(scope.row)" v-auth="25146003">删除</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!--新增/编辑模板配置-->
    <el-dialog
      :title="handleRenderTitle(this.dialog.isViewDisabled)"
      :close-on-click-modal="false"
      width="900px"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="dialog.modify"
      @open="$nextTick(() => $refs['modify-message-template'].refresh())"
    >
      <modify-message-template ref='modify-message-template' :isViewDisabled="dialog.isViewDisabled" :selectedRow="selectedRow" @refreshData="refreshData" @close="dialog.modify = false"></modify-message-template>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import ModifyMessageTemplate from "~/components/template-manage/message-template/modify-message-template.vue";
import { SortService } from "~/utils/sort.service";
import { SysTemplateService } from "~/services/domain-service/sms-template.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";
// @Auth(1604)
@Layout("workspace")
@Component({
  components: {
    ModifyMessageTemplate
  }
})
export default class MessageTemlate extends Vue {
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SysTemplateService) private sysTemplateService: SysTemplateService;
  @State private userData

  private templateDataSet: any[] = [];

  private dialog: any = {
    modify: false,
    isViewDisabled: '',
  }

  private selectedRow: any = null

  private dataModel: any = {
    templateName: '',
    templateCode: '',
    templateType: '',
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.refreshData();
  }

  private mounted() {
    this.refreshData()
  }

  private handleClickSearch() {
    this.pageService.reset();
    this.refreshData();
  }

  private refreshData() {
    this.sysTemplateService.getTemplateData(
      this.dataModel,
      this.pageService,
      this.sortService
    ).subscribe(
      data => this.templateDataSet = data
    )
  }

  private deleteTemplate(rowData) {
    this.$confirm(`您确定要删除该模板吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(() => {
      this.sysTemplateService.deleteTemplateById({ id: rowData.id })
        .subscribe((data) => {
          this.$message.success('删除成功');
          this.refreshData();
        }, (err) => { this.$message.error('删除失败') });
    });
  }

  private handleRenderTitle(type) {
    switch(type) {
      case 'ADD':
      return '新增公共短信模板';
      case 'EDIT':
      return '编辑公共短信模板'
      case 'VIEW':
      return '查看公共短信模板'
    }
  }

  private resetData() {
    this.dataModel = {
      templateName: '',
      templateCode: '',
      templateType: '',
    }
  }
}
</script>
<style scoped lang="less">
</style>
