<template>
  <!-- 客户标签查询页面 -->
  <section class="page customer-tag-query">
    <data-form :model="model" ref="model" :page="pageService" @onSearch="refreshData" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber"
          :rules="[
            {required: model.tagSource !== 'SYSTEM', message: '客户号不能为空'}
          ]"
        >
          <el-input v-model.trim="model.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName" v-if="model.tagSource === 'SYSTEM'">
          <el-input v-model.trim="model.customerName"></el-input>
        </el-form-item>
        <el-form-item label="标签代码/名称：" prop="tagName"
          :rules="[
            {required: model.tagSource !== 'SYSTEM', message: '标签代码/名称不能为空'}
          ]"
        >

          <el-input v-model.trim="model.tagName"></el-input>
        </el-form-item>
        <el-form-item label="标记时间：" prop="reviewerDate" v-if="model.tagSource === 'SYSTEM'">
          <el-date-picker v-model="model.reviewerDate" type="daterange">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="标签来源：" prop="tagSource">
          <el-select placeholder="请选择" v-model="model.tagSource" @change="onTagSourceChange">
            <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('TagSourceCategory')"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" @onPageChange="refreshData" rowKey="id">
      <template slot="columns">
        <el-table-column prop="caseNumber" label="客户号" show-overflow-tooltip :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="customerName" label="客户姓名" show-overflow-tooltip :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="currentAt" label="客群标签" show-overflow-tooltip v-if="model.tagSource === 'SYSTEM'">
          <template slot-scope="scope">
            <div v-for="item in scope.row.userTags" :key="item.id" class="table-item-border">
              {{ `${item.code}(${item.description})` }}
            </div>
          </template> </el-table-column>
        <el-table-column prop="maintainDate" label="标记时间" show-overflow-tooltip v-if="model.tagSource === 'SYSTEM'">
          <template slot-scope="scope">
            <div v-for="item in scope.row.userTags" :key="item.id" class="table-item-border">
              {{item.maintainDate && $filter.dateTimeFormat(item.maintainDate)}}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="tagContent" label="标签内容" show-overflow-tooltip v-if="model.tagSource !== 'SYSTEM'">
          <template slot-scope="scope">
            <span>{{scope.row.tagContent}}</span>
          </template>
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout, Auth } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2321)
@Layout("workspace")
@Component({
  components: {}
})
export default class CustomerTagQuery extends Vue {
  @State private userData
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService;

  private dataSet: any[] = [];
  private ctList: any = [];

  private model: any = {
    tagName: "",
    caseNumber: "",
    customerName: "",
    reviewerDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    tagSource: 'SYSTEM'
    // expirationDate: [],
  };
  private select = [];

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

  private onTagSourceChange() {
    this.dataSet = [];
    // this.$refs['model'].resetFields();
  }

  private refreshData() {
    this.customerGroupManageService
      .findAllCaseTags(this.paramsHandler(), this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private paramsHandler() {
    const params = { ...this.model };
    params.minReviewerDate = this.$filter.dateRanageFormat(
      this.model.reviewerDate
    ).start;
    params.maxReviewerDate = this.$filter.dateRanageFormat(
      this.model.reviewerDate
    ).end;
    delete params.reviewerDate;
    return params;
  }

  private follFeedback() {
    this.model = {
      tagName: "",
      caseNumber: "",
      customerName: "",
      reviewerDate: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      tagSource: 'SYSTEM'
    };
  }
}
</script>

<style lang="less" scoped></style>
