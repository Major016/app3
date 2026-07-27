<!-- 工作手机账号管理 -->
<template>
  <section class="page">
    <el-table @selection-change="handleSelectionChange" :data="appData" height="250" size="small" class="out-table">
      <el-table-column
        type="selection"
        width="55">
      </el-table-column>
      <el-table-column label="客户号" prop="caseNumber" show-overflow-tooltip></el-table-column>
      <el-table-column label="客户姓名" prop="customerName" show-overflow-tooltip></el-table-column>
      <el-table-column label="Uid" prop="uid" show-overflow-tooltip></el-table-column>
      <el-table-column label="进线号码" prop="ruleName" show-overflow-tooltip></el-table-column>
      <el-table-column label="联系人姓名" prop="overdueDays" show-overflow-tooltip></el-table-column>
      <el-table-column label="进线时间" prop="overdueStatus" show-overflow-tooltip></el-table-column>
      <el-table-column label="电话码" prop="latelyFollowupTime" show-overflow-tooltip width="110px"></el-table-column>
      <el-table-column label="主催人" prop="overDate" show-overflow-tooltip></el-table-column>
      <el-table-column label="协催人" prop="overDate" show-overflow-tooltip></el-table-column>
      <el-table-column label="呼叫类型" prop="overDate" show-overflow-tooltip></el-table-column>
      <el-table-column label="今日已拨" prop="overDate" show-overflow-tooltip></el-table-column>
      <el-table-column label="今日已呼" prop="overDate" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作">
        <template slot-scope="scope">
          <el-button type="text" v-auth="2051" @click="viewDetails(scope.row)">编辑</el-button>
          <el-button type="text" v-auth="2051" @click="viewDetails(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { SortService } from "~/utils/sort.service";
import { namespace, State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { CALL_TYPE } from "~/config/enum.config";

const SoftphoneMutations = namespace('softphone');

@Auth(205)
@Layout("workspace")
@Component({
  components: {}
})
export default class PhoneAccountTable extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @Dependencies(SortService) private sortService: SortService;

  @Prop() private activeName: any;

  @State private telCodeList;
  @SoftphoneMutations.Mutation private setIsReadonly;
  @SoftphoneMutations.Mutation private setIsAllowCall;

  private settleCaseModel: any = {
    caseNumber: "",
    ruleName: "",
    overdueDaysMin: undefined,
    overdueDaysMax: undefined,
    overdueStatus: "",
    overMoneyMin: undefined,
    overMoneyMax: undefined,
    totalUnpaidAmountMin: undefined,
    totalUnpaidAmountMax: undefined,
    custTag: "",
    leaveDueDate: { max: "", min: "" }
  };
  private settleCaseList: any = [];
  private overdueStatusClone = [];
  private appData = [{a: 1}];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private multipleSelection: any[] = [];

  private created() {
    this.refreshData();
  }
  private refreshData() {
    const params = {
      caseNumber: this.$route.params.id,
      page: this.page - 1,
      size: this.size
    }
    this.settleCaseModel.overdueStatus = this.overdueStatusClone.join(",");
    this.telCaseManageService.settleCasePool(params).subscribe(res => {
      this.settleCaseList = res;
    })
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private pageSizeChange(val) {
    this.size = val;
    this.refreshData();
  }

  private viewDetails = () => {

  }
  private callout = (userData) => {
    userData.caseNumber = '013161610467';
    // this.setIsAllowCall(true);
    const phone = btoa('13693612682')
    this.$router.push({
      path: `/collection-workbench/${this.$common.Encrypt(userData.caseNumber)}`,
      query: {
        callType: CALL_TYPE.OUT,
        phone,
      }
    });
  }
  private handleSelectionChange(val) {
    this.multipleSelection = val;
  }
}
</script>

<style lang="less" scoped>
.callout {
  text-align: center;
  cursor: pointer;
}
.callout:hover {
  color: red;
}
</style>
