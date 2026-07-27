<template>
  <!-- 客户标签管理-->
  <section class="page label-creation">
    <data-form :model="model" :page="pageService" @onSearch="refreshData" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="标签代码：" prop="code">
          <el-input v-model.trim="model.code"></el-input>
        </el-form-item>
        <el-form-item label="标签状态：" prop="tagStatus">
          <el-select clearable placeholder="请选择" v-model="model.tagStatus">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('CommonState')"></el-option>
          </el-select>
        </el-form-item>
        <!-- <el-form-item label="优先级" prop="priority">
          <el-input v-model.trim="model.priority"></el-input>
        </el-form-item> -->
        <!-- <el-form-item label="标签类型" prop="systemGroup">
          <el-select clearable placeholder="请选择" v-model="model.systemGroup">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('SystemGroup')"></el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="标签性质：" prop="property">
          <el-select clearable placeholder="请选择" v-model="model.property">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('ShowOrNot')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标签来源：" prop="tagSource">
          <el-select clearable placeholder="请选择" v-model="model.tagSource">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('TagSourceCategory')"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作人：" prop="agentName">
          <el-input v-model.trim="model.agentName"></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="maintainDate">
          <el-date-picker :editable="false" clearable placeholder="选择日期时间" type="daterange" v-model="model.maintainDate"></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" @onPageChange="refreshData">
      <template slot="buttons">
        <el-button @click="onClickAdd" v-auth="501001">新增标签</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="code" label="标签代码" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"> </el-table-column>
        <el-table-column prop="description" label="标签名称" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"> </el-table-column>
        <el-table-column prop="tagStatus" show-overflow-tooltip label="状态" :min-width="$helper.getColumnWidth(3)" :formatter="row => $filter.dictConvert(row.tagStatus, 'CommonState')"> </el-table-column>
        <!-- <el-table-column prop="priority" show-overflow-tooltip label="优先级" :min-width="$helper.getColumnWidth(3)"> </el-table-column> -->
        <!-- <el-table-column prop="systemGroup" :formatter="row => $filter.dictConvert(row.systemGroup, 'SystemGroup')" show-overflow-tooltip label="标签类型" :min-width="$helper.getColumnWidth(3)"> </el-table-column> -->
        <el-table-column prop="property" :formatter="row => $filter.dictConvert(row.property, 'ShowOrNot')" show-overflow-tooltip label="标签性质" :min-width="$helper.getColumnWidth(3.5)"> </el-table-column>
        <el-table-column label="过期日" show-overflow-tooltip :min-width="$helper.getColumnWidth(5)">
          <template slot-scope="scope">
            <span>{{
              scope.row.expireType === "MONTH"
                ? `${scope.row.expirationMonth}月`
                : scope.row.expireType === "DATE"
                ? `${$filter.dateFormat(scope.row.expirationDate)}`
                : "永久"
            }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="tagSource" label="标签来源" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"
          :formatter="row => $filter.dictConvert(row.tagSource, 'TagSourceCategory')"
        >
        </el-table-column>
        <el-table-column prop="priority" label="标签优先级" show-overflow-tooltip :min-width="$helper.getColumnWidth(4)"
          :formatter="row => PRIORITY_MAP[row.priority]"
        ></el-table-column>
        <el-table-column prop="agentName" label="操作人" show-overflow-tooltip :min-width="$helper.getColumnWidth(5)"> </el-table-column>
        <el-table-column prop="maintainDate" label="维护时间" show-overflow-tooltip :formatter="row => $filter.dateTimeFormat(row.maintainDate)" :min-width="$helper.getColumnWidth(5)"> </el-table-column>
        <el-table-column :min-width="$helper.getOperateWidth(2)" label="操作">
          <template slot-scope="scope">
            <el-button @click="onClickEdit(scope.row)" type="text" :disabled="scope.row.applyStatus === 'PENDING'" v-auth="501002">编辑</el-button>
            <el-button @click="onClickDetail(scope.row)" type="text" v-auth="501003">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增/编辑 -->
    <el-dialog :close-on-click-modal="false" :visible.sync="dialog.add" :title="title" :close-on-press-escape="false" append-to-body @open="$nextTick(() => $refs['add-tag'].dataHandler())" width="900px">
      <add-tag @close="dialog.add = false" :row="row" @refreshData="refreshData" :isEdit="isEdit" :isDetail="isDetail" ref="add-tag" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch } from "vue-property-decorator";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import AddTag from "~/components/customer-group-management/add-tag.vue";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { State } from "vuex-class";

// @Auth(2319)
@Layout("workspace")
@Component({ components: { AddTag } })
export default class LabelCreation extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;

  @State private userData

  private dataSet: any[] = [];
  private dialog = {
    add: false,
    caseExcelImport: false,
    detail: false,
    logDetail: false
  };
  private PRIORITY_MAP: any = {
    1: '高',
    2: '中',
    3: '低'
  };

  private caseId: string = "";
  private title = "新增";
  private isEdit = false;
  private row = {};
  private model: any = {
    agentName: "",
    code: "",
    maintainDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    priority: "",
    property: "",
    // systemGroup: "",
    tagStatus: ""
  };
  private isDetail: boolean = false;

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.follFeedback();
    this.pageService.reset();
    this.refreshData();
  }

  @Watch('model.code') private noBlank(newVal) {
    this.model.code = newVal.replace(/\s/g, '')
  }

  private mounted() {
    this.refreshData();
  }

  private refreshData() {
    this.customerGroupManageService
      .findAllTags(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private paramsHandler() {
    const params = { ...this.model };
    params.maxMaintainDate = this.$filter.dateRanageFormat(
      this.model.maintainDate
    ).end;
    params.minMaintainDate = this.$filter.dateRanageFormat(
      this.model.maintainDate
    ).start;
    delete params.maintainDate;
    return params;
  }

  /**
   * 新增
   */
  private onClickAdd() {
    this.dialog.add = true;
    this.isEdit = false;
    this.title = "新增标签";
    this.isDetail = false;
    this.row = {};
  }

  /**
   * 编辑
   */
  private onClickEdit(row) {
    this.dialog.add = true;
    this.row = row;
    this.title = "编辑标签";
    this.isEdit = true;
    this.isDetail = false;
  }

  private onClickDetail(row) {
    this.row = row;
    this.dialog.add = true;
    this.title = "查看标签";
    this.isEdit = false;
    this.isDetail = true;
  }

  private follFeedback() {
    this.model = {
      agentName: "",
      code: "",
      maintainDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      priority: "",
      property: "",
      tagStatus: ""
    };
  }
}
</script>

<style lang="less" scoped></style>
