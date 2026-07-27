<!-- 关联案件 -->
<template>
  <div class="tab-wrapper maxhei" ref="flowing-tab">
    <el-table :data="listTwo" border stripe :height="300" @onPageChange="refreshTwo" size="mini" class="out-table" :row-style="{height:'28px'}" :cell-style="{padding:'0px'}">
      <!-- <template slot="columns"> -->
      <el-table-column label="调解案号" prop="medNo" align="center">
        <template slot-scope="{ row }">
          <span
            style="color: #3582fb;cursor: pointer;padding: 0px;"
            @click="toWorkbench(row)">
            {{ row.medNo }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="申请人名称" prop="applyName" :min-width="$helper.getColumnWidth(6)" align="center"></el-table-column>
      <el-table-column label="申请调解金额" prop="medMoney" align="center"></el-table-column>
      <el-table-column label="被申请人姓名" prop="respondentName" align="center"></el-table-column>
      <el-table-column label="调解员" prop="medOperatorName" align="center"></el-table-column>
      <el-table-column label="案件状态" prop="caseStatusDesc" align="center"></el-table-column>
      <el-table-column label="调解结果" prop="medStatusDesc" align="center"></el-table-column>
      <el-table-column label="调解受理日期" prop="medAcceptDate" align="center"></el-table-column>
      <el-table-column label="调解立案日期" prop="medFilingDate" align="center"></el-table-column>
      <el-table-column label="调解截止日期" prop="medExpiryDate" align="center"></el-table-column>
      <el-table-column label="案由" prop="medReason" align="center"></el-table-column>
      <!-- </template> -->
    </el-table>
    <el-pagination v-if="total" :current-page="pageIndex" layout="total, sizes, prev, pager, next, jumper" :page-size="pageSize" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import TimeSearch from '~/components/common/time-search.vue';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { MediationWorkbenchService } from "~/services/mediation-workbench/mediation-workbench.service";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { State, namespace } from "vuex-class";
import { Prop } from "vue-property-decorator";

const SoftphoneMutations = namespace('softphone');
const MediationWorkbenchStore = namespace('mediation-workbench');

@Component({
  components: { TimeSearch }
})
export default class PaymentTransactionTab extends Vue {
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(MediationWorkbenchService)
  private mediationWorkbenchService: MediationWorkbenchService;
  @Dependencies(PageService)
  private pageService: PageService;
  @State(state => state.softphone)
  private softphone;

  @SoftphoneMutations.Mutation private setWorkRouter;
  @MediationWorkbenchStore.State private caseInfo;
  @MediationWorkbenchStore.Mutation private setCaseEventType;
  @State private userData: any;
  private list: any[] = []
  private listChild: any[] = []
  private listTwo: any[] = []
  // private listThree: any[] = []
  private model: any = {}
  private expandRowKeyslist: any = []
  private pageIndex: any = 1;
  private pageSize: any = 10;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private total: any = 0;
  private loading = false

  /**
   * 刷新
   */
  private refresh() {
    this.refreshTwo()
    // this.refreshThree(params)
  }
  /**
   * 刷新子列表
   * @param obj 对象
   */
  private refreshChild(obj) {
    this.listChild = []
    if (obj.row) {
      const repayApplyNo = obj.row.repayApplyNo;
      this.telCaseManageService.deductBillQuery({ repayApplyNo }, this.pageService).subscribe(res => {
        const idx = this.list.findIndex(item => item.repayApplyNo === repayApplyNo);
        this.list[idx].listChild = res;
      });
    }
  }
  /**
   * 展开变化
   * @param obj 对象
   */
  private expandChange(obj) {
    const tableComponent: any = this.$refs['table-box'];
    const { row, expandedRows, table } = obj
    this.expandRowKeyslist = []
    if (expandedRows.length > 0) {
      if (row) {
        this.expandRowKeyslist.push(row.repayApplyNo)
        tableComponent.load(obj)
      }
    }
  }

  /**
   * 获取关联案件数据
   */
  private refreshTwo() {
    const params = {
      page: this.pageIndex,
      size: this.pageSize,
      caseNumber: this.$route.params.id,
    }
    this.mediationWorkbenchService.queryRelationCaseList(params).subscribe(res => {
      this.listTwo = res.content;
      this.total = res.totalElements
      this.loading = false
    })
  }

  /**
   * 切换分页
   */
  private pageIndexChange(val) {
    this.pageIndex = val;
    this.refresh();
  }

  /**
   * 切换每页大小
   */
  private pageSizeChange(val) {
    this.pageSize = val;
    this.refresh();
  }
  // private refreshThree(data) {
  //   this.telCaseManageService.creditCardInfoQuery(data, this.pageService).subscribe(res => {
  //     this.listThree = res
  //   })
  // }
  private mounted() {
    (this.$refs['flowing-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.refresh();
    // this.refreshTwo();
    // this.refreshThree();
  }
  private getSearchDate(data) {
    this.model = { ...data }
    // this.model.time = [...data]
  }
  private toWorkbench(row) {
    const { caseNumber } = row;
    this.setWorkRouter(true);
    this.setCaseEventType('PERSONCASE');
    this.$router.push({
      path: `/mediation-workbench/${this.$common.Encrypt(caseNumber)}?from=99999&permission=${this.$route.query.permission}`
    });
  }
}
</script>

<style lang='less' scoped>
.maxhei {
  max-height: 500px;
  overflow-y: auto;
}
/deep/.el-table--mini .el-table__cell {
  padding: 0px !important;
}
</style>
