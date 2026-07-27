<!-- 关联订单 -->
<template>
  <div class="tab-wrapper" ref="tab-associaed" data-area-id="247" :data-area-attach-value="getCaseNumber">
    <el-radio-group v-model="caseType" size="mini" @change="handleTab" style="margin-bottom:10px">
      <el-radio-button label="IN">入调</el-radio-button>
      <el-radio-button label="ALL">全部</el-radio-button>
    </el-radio-group>
    <div style="margin-bottom: 10px">
      点击“<span style="color: #409EFF">订单状态</span>”内容查看订单分期具体内容。金额类：
      <span>应还</span>
      <span>&ensp;/&ensp;</span>
      <span style="color: #E6A23C">未还</span>
      <span>&ensp;/&ensp;</span>
      <span style="color: #F56C6C">逾期</span>。
    </div>
    <el-table ref="tableData"
      show-summary
      :summary-method="getSummaries"
      :data="orderList"
      height="300"
      size="small"
      class="out-table"
      @sort-change="onSortChange"
      :header-cell-class-name="handleHeadAddClass"
    >
      <el-table-column fixed label="订单编号" align="center" width="230px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanNo}}</span>
          <el-tooltip v-if="scope.row.fundBackMsg" effect="dark" :content='scope.row.fundBackMsg' placement="top-start">
             <svg-icon iconName="info" />
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column fixed label="订单状态" width="100" align="center">
        <template slot-scope="scope">
          <el-button @click="viewDetails(scope.row.loanNo)" type="text" data-btn-id="248" :data-btn-attach-value="scope.row.loanNo">{{scope.row.orderStatusDesc}}</el-button>
        </template>
      </el-table-column>
      <el-table-column label="产品类型" width="100" align="center">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.orderType}}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单渠道" align="center" width="100" show-overflow-tooltip="">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.orderChannel}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款日期" align="center" width="110" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.crtTime}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款金额" align="center" width="150px" prop="orderAmount" :show-overflow-tooltip="true" :sortable="caseType === 'IN' ? 'custom' : false">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{$filter.toThousands(scope.row.orderAmount)}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款卡银行" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanCardBank}}</span>
        </template>
      </el-table-column>
      <el-table-column label="放款卡号" align="center" width="125" show-overflow-tooltip="">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.loanCardNo}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期起始日期" prop="dueDate" align="center" width="150px" :show-overflow-tooltip="true" :sortable="caseType === 'IN' ? 'custom' : false">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.dueDate}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期状态" prop="overdueStatus" width="125" align="center" :show-overflow-tooltip="true" sortable='custom'>
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.overdueDays}}{{'(' + scope.row.overdueStatus + ')'}}</span>
        </template>
      </el-table-column>
      <el-table-column label="逾期/总(期数)" align="center" width="145" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.minOverdueStage}}/{{scope.row.totalStage}}</span>
        </template>
      </el-table-column>
      <el-table-column label="本金" width="200" align="center" prop="principal">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.principal !== undefined &&  scope.row.principal !== null ? toFixedFn(scope.row.principal.schdTotAmt) : '-' }}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.principal !== undefined &&  scope.row.principal !== null ? toFixedFn(scope.row.principal.unpaidAmt) : '-' }}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.principal !== undefined &&  scope.row.principal !== null ? toFixedFn(scope.row.principal.overdueAmt) : '-' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="利息" width="200" align="center" prop="interest">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.interest !== undefined &&  scope.row.interest !== null ? toFixedFn(scope.row.interest.schdTotAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.interest !== undefined &&  scope.row.interest !== null ? toFixedFn(scope.row.interest.unpaidAmt) : '-' }}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.interest !== undefined &&  scope.row.interest !== null ? toFixedFn(scope.row.interest.overdueAmt) : '-' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="担保费" width="200" align="center" prop="warrantyFee">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.warrantyFee !== undefined &&  scope.row.warrantyFee !== null ? toFixedFn(scope.row.warrantyFee.schdTotAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.warrantyFee !== undefined &&  scope.row.warrantyFee !== null ? toFixedFn(scope.row.warrantyFee.unpaidAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.warrantyFee !== undefined &&  scope.row.warrantyFee !== null ? toFixedFn(scope.row.warrantyFee.overdueAmt) : '-'}}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="违约金" width="200" align="center" prop="lateFee">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.lateFee !== undefined &&  scope.row.lateFee !== null ? toFixedFn(scope.row.lateFee.schdTotAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.lateFee !== undefined &&  scope.row.lateFee !== null ? toFixedFn(scope.row.lateFee.unpaidAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.lateFee !== undefined &&  scope.row.lateFee !== null ? toFixedFn(scope.row.lateFee.overdueAmt) : '-'}}</span>
          </div>
        </template>
      </el-table-column>
       <el-table-column label="资产管理咨询费" width="200" align="center" prop="amcFee">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.amcFee !== undefined &&  scope.row.amcFee !== null ? toFixedFn(scope.row.amcFee.schdTotAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.amcFee !== undefined &&  scope.row.amcFee !== null ? toFixedFn(scope.row.amcFee.unpaidAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.amcFee !== undefined &&  scope.row.amcFee !== null ? toFixedFn(scope.row.amcFee.overdueAmt) : '-'}}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="罚息" width="200" align="center" prop="fee">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.fee !== undefined &&  scope.row.fee !== null ? toFixedFn(scope.row.fee.schdTotAmt) : '-' }}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.fee !== undefined &&  scope.row.fee !== null ? toFixedFn(scope.row.fee.unpaidAmt) : '-' }}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.fee !== undefined &&  scope.row.fee !== null ? toFixedFn(scope.row.fee.overdueAmt) : '-'}}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="欠款总额" width="200" align="center" prop="leftAmount" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <div>
            <span>{{ scope.row.leftAmount !== undefined &&  scope.row.leftAmount !== null ? toFixedFn(scope.row.leftAmount.schdTotAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #E6A23C">{{ scope.row.leftAmount !== undefined &&  scope.row.leftAmount !== null ? toFixedFn(scope.row.leftAmount.unpaidAmt) : '-'}}</span>
            <span>&ensp;/&ensp;</span>
            <span style="color: #F56C6C">{{ scope.row.leftAmount !== undefined &&  scope.row.leftAmount !== null ? toFixedFn(scope.row.leftAmount.overdueAmt) :'-' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="最近缴款日" prop="lastRepaymentTime" align="center" width="150px" :show-overflow-tooltip="true" :sortable="caseType === 'IN' ? 'custom' : false">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.lastRepaymentTime}}</span>
        </template>
      </el-table-column>
      <el-table-column label="资金渠道" align="center" show-overflow-tooltip="">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.fundChannel}}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="caseType === 'ALL'" label="资处标签" align="center" :show-overflow-tooltip="true"  width="130">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)" v-for="(item, index) in scope.row.assertTag" :key="index">
            <span :key="item.tagsKey">{{item.tagsName}}</span>{{ index !== scope.row.assertTag.length - 1 ? ',' : '' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column v-if="caseType === 'IN'" label="特殊资方" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.isSpecialFund}}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="caseType === 'IN'" label="进件ID" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.applyId}}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="caseType === 'IN'" label="对公账户" align="center" width="120px" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.corporateAccountInfo}}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="caseType === 'IN'" label="API业务号" align="center" width="130" show-overflow-tooltip="">
        <template slot-scope="scope">
          <span :class="getActiveClass(scope.row)">{{scope.row.apiUid}}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
    <!-- 还款计划详情 -->
    <el-dialog title="还款计划详情" :visible.sync="dialogVisible" append-to-body :close-on-click-modal="false" :close-on-press-escape="false" width="1000px" :before-close="onBeforeClose" data-area-id="249" :data-area-attach-value="currLoanNo">
      <data-box :data="stagePlansList" class="box-table" height="300">
        <template slot="columns">
          <el-table-column label="期数" prop="stageNo" align="center"></el-table-column>
          <el-table-column label="分期计划号" prop="stagePlanNo" align="center" width="90px"></el-table-column>
          <el-table-column label="还款状态" prop="repaymentStatus" align="center"></el-table-column>
          <el-table-column label="逾期状态" prop="overDueStatus" align="center"></el-table-column>
          <el-table-column label="到期日" prop="repaymentDate" align="center"></el-table-column>
          <el-table-column label="还款日" prop="repaidAt" align="center"></el-table-column>
          <el-table-column label="单期本金" prop="principal" align="center"></el-table-column>
          <el-table-column label="年化利率" prop="yearRatio" align="center"></el-table-column>
          <el-table-column label="单期利息" prop="interest" align="center"></el-table-column>
          <el-table-column label="担保费" prop="warrentyFee" align="center"></el-table-column>
          <el-table-column label="服务费" prop="serviceFee" align="center"></el-table-column>
          <el-table-column label="已还服务费" prop="repaidServiceFee" align="center" width="100px"></el-table-column>
          <el-table-column label="违约金" prop="lateFee" align="center"></el-table-column>
          <el-table-column label="资产管理咨询费" prop="amcFee" align="center"  width="120px"></el-table-column>
          <el-table-column label="罚息" prop="fee" align="center"></el-table-column>
          <el-table-column label="复利" prop="compoundInterest" align="center"></el-table-column>
          <el-table-column label="提前结清手续费" prop="prepaymentFee" align="center" width="130px"></el-table-column>
          <el-table-column label="应还金额" prop="requireAmount" align="center"></el-table-column>
          <el-table-column label="还款金额" prop="repaidAmount" align="center"></el-table-column>
          <el-table-column label="已还本金" prop="repaidPrincipal" align="center"></el-table-column>
          <el-table-column label="已还利息" prop="repaidInterest" align="center"></el-table-column>
          <el-table-column label="已还担保费" prop="repaidWarrentyFee" align="center" width="110px"></el-table-column>
          <el-table-column label="已还违约金" prop="repaidLateFee" align="center" width="110px"></el-table-column>
          <el-table-column label="已还资产管理咨询费" prop="repaidAmcFee" align="center" width="130px"></el-table-column>
          <el-table-column label="已还罚息" prop="repaidFee" align="center"></el-table-column>
          <el-table-column label="已还复利" prop="repaidCompoundInterest" align="center"></el-table-column>
          <el-table-column label="已还提前结清手续费" prop="repaidPrepaymentFee" align="center" width="150px"></el-table-column>
          <el-table-column label="应返现金额" prop="" align="center" width="120px"></el-table-column>
          <el-table-column label="已返现金额" prop="" align="center" width="120px"></el-table-column>
          <el-table-column label="未返现金额" prop="" align="center" width="120px"></el-table-column>
          <el-table-column label="还款方式" prop="repaymentWay" align="center"></el-table-column>
          <el-table-column label="资产归属" prop="handleTagType" align="center"></el-table-column>
        </template>
      </data-box>
      <div class="operate-buttons">
        <el-button @click="dialogVisible = false" size="small" data-btn-id="250">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator"
import { PageService } from "~/utils/page.service";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import { State, namespace } from "vuex-class";
import { Prop } from "vue-property-decorator";
import BigNumber from "bignumber.js";

const MediationWorkbenchStore = namespace('mediation-workbench');
const sortType = {
  'descending': 'desc',
  'ascending': 'asc'
}

@Component({
  components: {}
})
export default class AssociatedOrderTab extends Vue {
  @State(state => state.softphone)
  private softphone;

  private caseType = "IN";
  private orderList = [];
  private stagePlansList = [];
  private dialogVisible = false;
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private sortField: any = {};
  private multiSort: string[] = [];
  private multiSort1: string[] = [];
  private firstTrigger = true;
  private currLoanNo: any = "";

  @Prop({type: String,default: ''}) private caseNumber
  @Prop({type: String,default: ''}) private uid
  @Prop() private readInfo;

  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MedCaseInfoSpaceService) private medCaseInfoSpaceService: MedCaseInfoSpaceService;

  @MediationWorkbenchStore.State private caseInfo;
/**
 * 获取案件编号
 * @returns 案件编号
 */
  private get getCaseNumber() {
    return this.$route.params.id || this.caseNumber || this.readInfo.caseNumber
  }

  /**
   * 更新
   */
  private updated() {
    this.$nextTick(()=>{
      (this.$refs.tableData as any).doLayout();
    })
  }

  /**
   * 处理标签
   * @param type 类型
   */
  private handleTab(type) {
    if (type === "IN") {
      this.page = 1;
      this.size = 10;
      this.refreshIn();
    } else {
      this.page = 1;
      this.size = 10;
      this.refresh();
    }
  }

  /**
   * 固定函数
   * @param v 值
   * @returns 固定函数
   */
  private toFixedFn(v) {
    return v !== undefined && v !== null && v !== '' ?  this.$filter.toThousands(v.toString()) : '-';
  }

  /**
   * 获取摘要
   * @param param 参数
   * @returns 摘要
   */
  private getSummaries(param) {
    const { columns, data } = param;
    const sums: any = [];
    columns.forEach((column, index) => {
      const fArr = [
        "principal",
        "interest",
        "warrantyFee",
        "lateFee",
        "fee",
        "leftAmount",
        "amcFee",
      ];
      const values = data.map((item) => item[column.property]);
      if (index === 0) {
        sums[index] = "总计";
        return;
      }
      if (column.property === "orderAmount") {
        const orderAmount = values.reduce((prev, curr) => {
          const value = Number(curr);
          if (!isNaN(value)) {
            const x = new BigNumber(curr);
            const y = new BigNumber(prev);
            return x.plus(y);
          } else {
            return prev;
          }
        }, 0);
        sums[index] = this.$filter.toThousands(orderAmount.toString());
      } else if (fArr.includes(column.property)) {
        const schdTotAmt = data.reduce((prev, curr) => {
          const x = new BigNumber(Number(prev));
          const y = new BigNumber(
            Number(
              curr[column.property]?.schdTotAmt !== undefined &&
                curr[column.property]?.schdTotAmt !== null
                ? curr[column.property]?.schdTotAmt
                : 0
            )
          );
          return x.plus(y);
        }, 0);
        const unpaidAmt = data.reduce((prev, curr) => {
          const x = new BigNumber(Number(prev));
          const y = new BigNumber(
            Number(
              curr[column.property]?.unpaidAmt !== undefined &&
                curr[column.property]?.unpaidAmt !== null
                ? curr[column.property]?.unpaidAmt
                : 0
            )
          );
          return x.plus(y);
        }, 0);
        const overdueAmt = data.reduce((prev, curr) => {
          const x = new BigNumber(Number(prev));
          const y = new BigNumber(
            Number(
              curr[column.property]?.overdueAmt !== undefined &&
                curr[column.property]?.overdueAmt !== null
                ? curr[column.property]?.overdueAmt
                : 0
            )
          );
          return x.plus(y);
        }, 0);

        sums[index] =
          this.$filter.toThousands(schdTotAmt.toString()) +
          " / " +
          this.$filter.toThousands(unpaidAmt.toString()) +
          " / " +
          this.$filter.toThousands(overdueAmt.toString());
      }
    });
    return sums;
  }

  /**
   * 初始化
   */
  private mounted() {
   this.defaultSort([{ overdueStatus: 'descending' }], true); // 默认排序
   this.refreshIn();
  }

  /**
   * 默认排序
   * @param sortField 排序字段
   * @param notAllow 是否允许
   */
  private defaultSort(sortField, notAllow) {
    sortField.filter(el => {
      const key = Object.keys(el)[0];
      (this.$refs["tableData"] as any).sort(key, el[key]);
    });
  }

  /**
   * 获取活动类
   * @param row 行数据
   * @returns 活动类
   */
  private getActiveClass(row){
    return row.isHighLight ? 'highlight':'';
  }

  /**
   * 刷新
   */
  private refresh() {
    const params: any = {
      // caseNumber: this.$route.params.id || this.caseNumber || this.readInfo.caseNumber,
      uid: this.caseInfo.uid || this.uid,
      page: this.page,
      size: this.size,
      sorts: this.multiSort1
    }
    this.medCaseInfoSpaceService.loanAllList(params).subscribe(res => {
      if ([400, 403, 422, 500].includes(res)) {
        this.orderList = [];
        this.total = 0;
        return;
      }
      const data = Array.isArray(res.data.content) ? res.data.content : [];
      this.orderList = data;
      this.total = +res.data.totalElements;
    })
  }

  /**
   * 刷新进件
   */
  private refreshIn() {
    const params: any = {
      // caseNumber: this.$route.params.id || this.caseNumber || this.readInfo.caseNumber,
      uid: this.caseInfo.uid || this.uid,
      page: this.page,
      size: this.size,
      sorts: this.multiSort
    }
    this.medCaseInfoSpaceService.loanInList(params).subscribe(res => {
     if ([400, 403, 422, 500].includes(res)) {
        this.orderList = [];
        this.total = 0;
        return;
      }

      const data = Array.isArray(res.data.content) ? res.data.content : [];
      this.orderList = data;
      this.total = +res.data.totalElements;
    })
  }

  /**
   * 页码改变
   * @param val 值
   */
  private pageIndexChange(val) {
    this.page = val;
    if (this.caseType === "IN") {
      this.refreshIn();
    } else {
      this.refresh();
    }
  }

  /**
   * 页码改变
   * @param val 值
   */
  private pageSizeChange(val) {
    this.size = val;
    if (this.caseType === "IN") {
      this.page = 1;
      this.refreshIn();
    } else {
      this.page = 1;
      this.refresh();
    }
  }

  /**
   * 查看详情
   * @param orderNo 订单号
   */
  private viewDetails(orderNo) {
    this.dialogVisible = true
    const params = {
      orderNo,
      uid: this.caseInfo.uid || this.uid,
    }
    this.currLoanNo = orderNo;
    this.medCaseInfoSpaceService.stagePlans(params).subscribe(res => {
      this.stagePlansList = res;
    })
  }

  /**
   * 组合排序功能
   */
  private onSortChange({ prop, order }) {
    this.sortField[prop] = (!order || this.sortField[prop] === order) ? null : order;
    if (!order) {
      if (this.caseType === "IN") {
        this.multiSort = this.delReapeatFiled(prop, order, this.multiSort);
        this.refreshIn();
      } else {
        this.multiSort1 = this.delReapeatFiled(prop, order, this.multiSort1);
        this.refresh();
      }
      return;
    }
    if (this.firstTrigger) {
      this.firstTrigger = false;
      this.multiSort = this.delReapeatFiled(prop, order, this.multiSort);
      this.multiSort.push(`${prop},${sortType[order]}`);
      this.multiSort1 = this.delReapeatFiled(prop, order, this.multiSort1);
      this.multiSort1.push(`${prop},${sortType[order]}`);
    } else {
      if (this.caseType === "IN") {
        this.multiSort = this.delReapeatFiled(prop, order, this.multiSort);
        this.multiSort.push(`${prop},${sortType[order]}`);
        this.refreshIn();
      } else {
        this.multiSort1 = this.delReapeatFiled(prop, order, this.multiSort1);
        this.multiSort1.push(`${prop},${sortType[order]}`);
        this.refresh();
      }
    }
  }

  /**
   * 处理表头添加类
   * @param column 列
   */
  private handleHeadAddClass({ column }) {
    if (this.sortField[column.property]) {
      column.order = this.sortField[column.property]
    }
  }

  /**
   * 删除重复字段
   * @param prop 属性
   * @param order 排序
   * @param oldSort 旧排序
   * @returns 删除重复字段
   */
  private delReapeatFiled(prop, order, oldSort) {
    return oldSort.filter(el => {
      return el.split(',')[0] !== prop
    })
  }

  /**
   * 关闭前
   * @param done 回调函数
   */
  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 249, xBtnId: 251, xAreaAttachValue: this.currLoanNo });
  }
}
</script>

<style lang='less' scoped>
.out-table {
   table tr{
    height: 51px !important;
  }
  tbody tr {
    height: 42px !important;
  }
}
.el-table {
  overflow: visible !important;
  /deep/.el-table__fixed {
    background: #fff;
  }
}
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
