<template>
  <!--用户监控-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData(true)" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="职场：" prop="jobMarket">
          <el-select v-model="model.jobMarket" clearable multiple collapse-tags placeholder="请选择">
            <el-option v-for="item in jobMarketList" :key="item.paramCode" :label="item.paramName" :value="item.paramName">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="组织机构：" prop="departmentId">
          <el-cascader
            collapse-tags
            v-model="model.departmentId"
            :options="departmentData"
            :props="{ value: 'id', label: 'deptName', multiple: true }"
            :show-all-levels="false"
            @change="orgChange"
            clearable
          ></el-cascader>
        </el-form-item>
        <el-form-item label="姓名：" prop="realName">
          <el-input v-model.trim="model.realName" clearable></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService" :showPage="false">
      <template slot="columns">
        <el-table-column prop="jobMarket" label="职场" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="deptName" label="组织机构" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="realName" label="姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="newCaseCount" label="进件案件数" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="inCollectionCount" label="在催案件数" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="newCaseAmount" label="进件案件逾期金额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="inCollectionAmount" label="在催案件逾期金额" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="newCaseAve" label="进件件均金额" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="inCollectionAve" label="在催件均金额" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="inCollectionDealCount" label="当前案件处理量" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="newCaseTodayDealCount" label="新进案件处理量" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="oldCaseAllDealCount" label="存量案件处理量" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip> </el-table-column>
        <el-table-column prop="inCollectionEffectiveDealCount" label="有效案件处理量" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="inCollectionPtpCount" label="承诺还款案件数" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="dealPercent" label="当日已处理案件占比" :min-width="$helper.getColumnWidth(6)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column fixed="right" prop="effectivePercent" label="当日有效联络客户占比" :min-width="$helper.getColumnWidth(6)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>
    <el-pagination v-if="total" :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth } from "~/core/decorator";
import { CaseTurnRecordService } from "~/services/domain-service/case-turn-record.service"
import { PageService } from "~/utils/page.service";
import {namespace, Getter, State} from "vuex-class";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";
import axios from "axios";
import app from "~/config/app.config";
import {StorageService} from "~/utils/storage.service";
import {DepartmentService} from "~/services/management-service/department.service";

const SoftphoneMutations = namespace('softphone');

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {
  }
})
export default class UserControl extends Vue {
  @State private userData: any;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(CaseTurnRecordService)
  private CaseTurnRecordService: CaseTurnRecordService
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @SoftphoneMutations.Mutation
  private setIsReadonly;
  private departmentData: any[] = [];
  private expandDefault = [];
  private dataSet: any[] = [];
  private jobMarketList: any = [{
    paramCode: "workPlace_5",
    paramName: "郑州市"
  },{
    paramCode: "workPlace_2",
    paramName: "重庆市"
  },{
    paramCode: "workPlace_3",
    paramName: "武汉市"
  },{
    paramCode: "workPlace_4",
    paramName: "上海市"
  } ];
  private model: any = {
    realName: '',
    departmentId: [],
    jobMarket: []
  };
  private pageIndex: any = 1;
  private pageSize: any = 10;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private alldepartList: any[] = [];
  private total: any = 0;

  private refreshData(isSearch = false) {
    const seList: any = [];
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    this.model.departmentId.map((item) => {
      seList.push(item[item.length - 1]);
    });
    // this.model.departmentId.map((item) => {
    //   item.map((i) => {
    //     if (seList.indexOf(i) < 0) {
    //       seList.push(item[item.length - 1]);
    //     }
    //   })
    // });
    // seList.map(i => {
    //  const data = this.alldepartList.find(t => t.id === i);
    // })
    if (isSearch) {
      this.pageIndex = 1;
    }
    axios({
      url: `${app.url.server}userMonitoring/query`,
      method: 'post',
      data: {
        ...this.model,
        departmentId: seList,
        pageNo: this.pageIndex,
        pageSize: this.pageSize,
        userId: this.userData.id
      },
      headers: {
        "X-UserToken": token,
      }
    }).then(res => {
      if (res && res.data && res.data.data && Array.isArray(res.data.data)) {
        if (res.data.data.length && res.data.data[0].message) {
          this.$message(res.data.data[0].message);
          this.dataSet = [];
          this.total = 0;
          return;
        }
        this.dataSet = res.data.data;
        this.total = res.data.recordTotalCount;
      } else {
        this.dataSet = [];
        this.total = 0;
      }
    }).catch((error) => {
      if (error.response) {
        this.$notify.error({
          title: '',
          message: error.response.data
        });
      } else if (error.request) {
        console.log(error.request);
      } else {
        console.log('Error', error.message);
      }
      console.log(error.config);
    });
  }
  private mounted() {
    this.refreshData();
    // this.getConstant();
    this.queryAllDepartment();
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "workPlace", paramStatus: 1 }).subscribe(res => {
      this.jobMarketList = Array.isArray(res.content) ? res.content : [];
      // const list: any = [];
      // function deepGet(param) {
      //   param.map((item) => {
      //     list.push({
      //       length: item.children ? item.children.length : undefined,
      //       // children: item.children ? item.children.
      //       id: item.id,
      //       parentId: item.parentId
      //     })
      //     if (item.children && item.children.length) {
      //       deepGet(item.children);
      //     }
      //   })
      // }
      // deepGet(this.departmentData);
      // this.alldepartList = list;
    })
  }

  /**
   * 获取机构以及用户
   */
  private queryAllDepartment() {
    this.departmentService.queryAllDepartment({}).subscribe(res => {
      if (Array.isArray(res)) {
        this.departmentData = this.$common.generateTreeData(res, {
          keyName: "id",
          parentKeyName: "parentId"
        });
        this.departmentData = [{
          id: 'root',
          parent: null,
          deptName: '贷后催收管理系统',
          type: 'ROOT',
          sort: 0,
          children: this.departmentData.map(node => ({ ...node, parent: 'root' })),
        }];
        const [departmentData = {}] = this.departmentData;
        const { deptCode = this.expandDefault } = departmentData;
        this.expandDefault = deptCode;
        // this.expandDefault = this.departmentData[0].deptCode;
      }
    })
  }

  /**
   * 机构改变
   */
  private orgChange (e) {
    this.model.departmentId = e;
  }

  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refreshData();
  }

  private pageSizeChange(val) {
    this.pageSize = val;
    this.pageIndex = 1;
    this.refreshData();
  }
}
</script>

<style lang="less"></style>
