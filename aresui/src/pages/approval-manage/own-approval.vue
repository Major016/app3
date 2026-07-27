<template>
  <!-- 数禾-我的审批-页面 -->
  <section class="page own-approval">
    <el-tabs class="approval-tab" v-model="approvalTab" type="card" @tab-click="handleTabClick">
      <el-tab-pane label="待处理" name="waitApproval"></el-tab-pane>
      <el-tab-pane label="已处理" name="hasApproval"></el-tab-pane>
    </el-tabs>
    <data-form :model="ownModel" @onSearch="refreshData" :page="pageService" ref="ownModel">
      <template slot="inputs">
        <el-form-item label="申请号：" prop="applyNo">
          <el-input v-model.trim="ownModel.applyNo" clearable></el-input>
        </el-form-item>
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="ownModel.caseNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="批次号：" prop="batchNumber">
          <el-input v-model.trim="ownModel.batchNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="审批类型：" prop="applyCategory">
          <el-select v-model="ownModel.applyCategory" size="small" clearable>
            <el-option v-for="{ index, name, code } in $dict.getDictData(
                'ApplyCategory'
              )" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="申请人：" prop="applyRealName">
          <el-input v-model.trim="ownModel.applyRealName" clearable></el-input>
        </el-form-item>
        <el-form-item label="申请时间：" prop="applyTime">
          <el-date-picker type="daterange" v-model="ownModel.applyTime" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
        <el-form-item v-if="approvalTab === 'hasApproval'" label="审批状态：" prop="applyStatus">
          <el-select v-model="ownModel.applyStatus" size="small" clearable>
            <el-option v-for="{ index, name, code } in applyStatusList" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="ownDataSet" rowKey="id" @onPageChange="refreshData" :page="pageService" :selectionList="selectList" @update:selectionList="update" :approvalUse="true">
      <template slot="buttons">
        <el-button v-if="approvalTab === 'waitApproval'" @click="approvalClick('batchApproval')" v-auth="403003">批量审批</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="applyNo" label="申请号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="批次号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column
          prop="applyCategory"
          label="审批类型"
          :formatter="row => $filter.dictConvert(row.applyCategory, 'ApplyCategory')"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column prop="applyRealName" label="申请人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="applyUserDynamicDeptName" label="组织机构" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" :formatter="row => $filter.dateTimeFormat(row.applyTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="checkTime" label="审批时间" :formatter="row => $filter.dateTimeFormat(row.checkTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column
          prop="applyStatus"
          label="审批状态"
          :formatter="row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="approvalClick(scope, 'approval')" v-if="scope.row.canApprove" v-auth="403001">审批</el-button>
            <el-button type="text" size="small" v-auth="403002" @click="approvalClick(scope, 'see')" v-else>查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 单个/批量审批 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.batchApproval" width="800px" :close-on-click-modal="false" @close="closeDialog('batchApproval', 'batch-approval')" @open="$nextTick(() => $refs['batch-approval'].refreshData())">
      <batch-approval ref="batch-approval" @close="dialog.batchApproval = false" @clearSelected="clearSelected" :passData="passData"></batch-approval>
    </el-dialog>

    <!-- 单个审批工单 -->
    <el-dialog
      :title="dialog.title"
      :visible.sync="dialog.workOrder"
      width="70%"
      :close-on-click-modal="false"
      @close="dialog.workOrder=false;refreshData();"
    >
      <workorder-approval
        v-if="dialog.workOrder"
        :status="dialog.workorderStatus"
        :bpmNo="bpmNo"
        :applyNo="applyNo"
        :step="step"
        position='ownApproval'
        @close="dialog.workOrder = false"
      ></workorder-approval>
    </el-dialog>

    <!-- 批量审批工单 -->
    <el-dialog
      :title="dialog.title"
      :visible.sync="dialog.workOrderList"
      width="70%"
      :close-on-click-modal="false"
      @close="dialog.workOrderList=false;refreshData();"
    >
      <approval-workorder-info position="list" ref="approvalWorkorderInfo"></approval-workorder-info>
      <div class="dialog-footer">
          <el-button class="bg-c-white" @click="dialog.workOrderList=false">返 回</el-button>
          <el-button type="primary" @click="submitApprovalWorkorder">提 交</el-button>
      </div>
    </el-dialog>

    <!-- 私有模板审批 -->
    <el-dialog
      :title="dialog.title"
      :visible.sync="dialog.privateApproval"
      width="800px"
      :close-on-click-modal="false"
      @close="closeDialog('privateApproval', 'private-approval')"
      @open="$nextTick(() => $refs['private-approval'].getDetail())"
    >
      <private-approval ref="private-approval" @close="dialog.privateApproval=false;" :passData="passData" :type="type" :step="step"></private-approval>
    </el-dialog>
    <!-- 工作手机关机重启 -->
    <work-phone-operate
      ref="work-phone-operate"
      :step="step"
      :applyNo="workPhoneDetailApplyNo"
      :isApproval="isApproval"
      :workPhoneDetail="workPhoneDetail"
      @refreshData="refreshData"
    />
   <!-- 委案审批 -->
   <law-entrust-modal
      ref="law-entrust-modal"
      :step="step"
      :applyNo="workPhoneDetailApplyNo"
      :isApproval="isApproval"
      :workPhoneDetail="workPhoneDetail"
      @refreshData="refreshData"
    />
    <!-- 留案申请 协商还款单岗审批 协商还款双岗审批 协商还款申请审批 新增联系人-->
    <law-leave-case-modal
      ref="law-leave-case-modal"
      :step="step"
      :applyNo="workPhoneDetailApplyNo"
      :isApproval="isApproval"
      :approvalTab="approvalTab"
      :workPhoneDetail="workPhoneDetail"
      :detailContent="detailContent"
      @refreshData="refreshData"
      @handleClickViewData="handleClickViewData"
    />
    <!-- 委外减免 -->
    <derate-applyModal-detail
     ref="derate-applyModal-detail"
      :isApproval="isApproval"
      :step="step"
      :applyNo="workPhoneDetailApplyNo"
      :derateApplyDetail="derateApplyDetail"
      @refreshData="refreshData"
    />
    <config-approval-modal
      ref="config-approval-modal"
      :step="step"
      :applyNo="workPhoneDetailApplyNo"
      :isApproval="isApproval"
      :approvalTab="approvalTab"
      :detailContent="detailContent"
      @refreshData="refreshData"
      :workPhoneDetail="workPhoneDetail"
    />
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import BigNumber from 'bignumber.js';
import { Component, Ref } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import batchApproval from "~/components/approval-manage/own-approval/batch-approval.vue";
import { CaseInfoService } from "~/services/domain-service/case-info.service";
import { CasePauseActiveService } from "~/services/domain-service/case-pause-active.service"
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import WorkorderApproval from '~/components/approval-manage/own-approval/workorder-approval.vue'
import ApprovalWorkorderInfo from '~/components/approval-manage/own-approval/components/approval-workorder-info.vue'
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service';
import PrivateApproval from "~/components/approval-manage/own-approval/private-approval.vue";
import WorkPhoneOperate from '~/components/approval-manage/own-approval/work-phone-operate-detail.vue'
import LawEntrustModal from '~/components/approval-manage/own-approval/law-entrust-modal.vue';
import LawLeaveCaseModal from '~/components/approval-manage/own-approval/law-leave-case-modal.vue';
import DerateApplyModalDetail from '~/components/approval-manage/own-approval/derate-apply-modal-detail.vue'
import ConfigApprovalModal from '~/components/approval-manage/own-approval/config-approval-modal.vue';
import { ERROR_CODE_LIST, approvalTypeArr } from "~/config/enum.config";
// @Auth(1701)
@Layout("workspace")
@Component({ components: { batchApproval, WorkorderApproval, ApprovalWorkorderInfo, PrivateApproval, WorkPhoneOperate, DerateApplyModalDetail, LawEntrustModal, LawLeaveCaseModal, ConfigApprovalModal } })
export default class OwnApproval extends Vue {
  @Dependencies(CasePauseActiveService) private CasePauseActiveService: CasePauseActiveService
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseInfoService) private CaseInfoService: CaseInfoService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;

  @Ref('work-phone-operate') private workPhoneOperate;
  @Ref('law-entrust-modal') private lawEntrustModal;
  @Ref('law-leave-case-modal') private lawLeaveCaseModal;
  @Ref('derate-applyModal-detail') private derateApplyModalDetail

  private detailContent: any = {};
  private isDownload = false;
  private derateApplyDetail = {};
  private workPhoneDetail: any = {};
  private workPhoneDetailApplyNo = '';
  private isApproval = true;
  private ownDataSet: any[] = [];
  private selectionList: any = [];
  private passData: any = {
    applyNo: [],
    applyCategory: '',
    applyCategoryName: '',
    applyType: '',
    disabled: false,
    step: [],
    status:false
  }
  private bpmNo: any = {}
  private applyNo: any = {}
  private step: string = ''
  private selectList: any = [];
  private socialRelationList: any = []
  private dialog: any = {
    title: '',
    batchApproval: false,
    workOrder: false,
    workOrderList: false,
    workorderStatus: 'RESULTS_READ',
    privateApproval: false,
  };
  private ownModel: any = {
    applyNo: '',
    caseNumber: '',
    applyCategory: '',
    applyRealName: '',
    applyStatus: '',
    batchNumber: '',
    applyTime: []
  };
  private approvalTab: string = 'waitApproval';
  private type: string = 'edit';

  private get applyStatusList() {
    return this.$dict.getDictData('ApplyStatus')
      .filter(el => el.code === 'PENDING' || el.code === 'PASS' || el.code === 'REJECT');
  }

  private refreshData() {
    const params = { ...this.ownModel }
    params.applyTimeStart = this.$filter.dateRanageFormat(params.applyTime).start;
    params.applyTimeEnd = this.$filter.dateRanageFormat(params.applyTime).end;
    delete params.applyTime
    const path = this.approvalTab === 'waitApproval' ? 'queryApprovalPendingRecord' : 'queryApprovalHistory'
    this.caseApplyRecordService[path](params, this.pageService)
      .subscribe(data => {
        this.ownDataSet = Array.isArray(data) ? data : [];
      });
  }
  private mounted() {
    this.constantConfigService.queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
    this.refreshData();
  }

  private update(list) {
    this.selectList = list;
  }

  private clearSelected() {
    this.selectList = [];
  }

  private handleClickViewData(data) {
    const isNull = (value) => {
        return value !== undefined && value !== undefined ? value : "";
      };
    if (data !== "onlook") {
      const obj = JSON.parse(data.sensitiveData);
      const content = `客户号：${isNull(
        this.detailContent?.caseNumber
      )}\nuid：${isNull(this.detailContent?.uid)}\n联系人姓名：${isNull(
        this.detailContent?.contName
      )}\n号码关系：${isNull(
        this.detailContent?.contactRelation
      )}\n社会关系：${isNull(
        this.detailContent?.socialRelation
      )}\n电话类型：${isNull(
        this.detailContent?.phoneType
      )}\n电话号码：${isNull(obj?.contValue)}\n号码来源：${isNull(
        this.detailContent?.source
      )}`;
      this.$set(this.workPhoneDetail, "applyContent", content);
    }

    if (data === "onlook") {
      const content = `客户号：${isNull(
        this.detailContent?.caseNumber
      )}\nuid：${isNull(this.detailContent?.uid)}\n联系人姓名：${isNull(
        this.detailContent?.contName
      )}\n号码关系：${isNull(
        this.detailContent?.contactRelation
      )}\n社会关系：${isNull(
        this.detailContent?.socialRelation
      )}\n电话类型：${isNull(
        this.detailContent?.phoneType
      )}\n电话号码：${isNull(this.detailContent?.contValue)}\n号码来源：${isNull(
        this.detailContent?.source
      )}`;
      this.$set(this.workPhoneDetail, "applyContent", content);
    }
  }

  private approvalClick(scope, type?) {
    const isNull = (value) => {
      return value !== undefined && value !== undefined ? value : "";
    };
    let name: any = '';
    if (scope === 'batchApproval') {
      if (this.selectList.length === 0) {
        this.$message.warning('请选择要审批的数据')
        return
      } else if (this.selectList.length > 0) {
        type = scope

        const nobatch = [
          "LAW_SUPPLEMENT_EVIDENCE_UPLOAD",
          "OUTER_REDUCTION",
          "LAW_ENTRUST",
          "LAW_LEAVE_CASE",
          "LAW_CONSULT_REPAYMENT_SINGLE",
          "LAW_CONSULT_REPAYMENT_TWO",
          "NEGOTIATE_REPAYMENT",
          "CONTACT_ADD",
          "MEDIATION_CLOSE",
          "ASSET_PACKET",
          "MEDIATION_LEAVE",
          "MEDIATION_CONSULT_REPAYMENT"
        ];
        const nobatchText = {
          OUTER_REDUCTION: "委外减免审批",
          LAW_ENTRUST: "委案审批",
          LAW_LEAVE_CASE: "留案申请审批",
          LAW_CONSULT_REPAYMENT_SINGLE: "协商还款单岗审批",
          LAW_CONSULT_REPAYMENT_TWO: "协商还款双岗审批",
          NEGOTIATE_REPAYMENT: "协商还款申请审批",
          LAW_SUPPLEMENT_EVIDENCE_UPLOAD: "法诉补充证据上传审批",
          CONTACT_ADD: "新增联系人审批",
          MEDIATION_CLOSE: "调解案件结案审批",
          ASSET_PACKET:"资产包封包审批",
          MEDIATION_LEAVE:"调解留案审批",
          MEDIATION_CONSULT_REPAYMENT:"调解协商还款审批"
        };
        const isderate = this.selectList.map((item) => {
          const is = nobatch.includes(item.applyCategory);
          if (is) {
            return item;
          }
        });
        const arr = isderate.filter((value) => value !== undefined);
        const uniqueArr = arr.reduce((prev, cur) => {
          const ids = prev.map((obj) => obj.applyCategory);
          return ids.includes(cur.applyCategory) ? prev : [...prev, cur];
        }, []);
        if (uniqueArr.length > 0) {
          let str = '';
          uniqueArr.map((item) => {
            str = str + nobatchText[`${item.applyCategory}`] + '，';
          });
          return this.$message.warning(`${str}不可以批量操作！`);
        }
      }
    } else {
      if (scope.row.applyCategory === 'PRIVATE_SMS_TEMPLATE') {
        this.dialog.privateApproval = true
        this.passData.applyNo = scope.row.applyNo
        this.type = type === 'see' ? 'see' : 'edit'
        this.step = scope.row.step
        this.dialog.title = type === 'see' ? `查看 - 私有短信模板审批` : '审批 - 私有短信模板审批'
        return
      }

      if (!approvalTypeArr.includes(scope.row.applyCategory)) {
        console.log("typetypetype", type);
        this.isApproval = type === "see" ? false : true;
        this.step = `${scope.row.step}`;
        this.workPhoneDetailApplyNo = scope.row.applyNo;
        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (!ERROR_CODE_LIST.includes(res)) {
              const type = this.$dict.getDictData("ApplyCategory");
              const index = type.findIndex((v) => v.code === res.applyCategory);
              const json = JSON.parse(res.data);

              const data = {
                applyCategory:
                  index !== -1 ? type[index].name : res.applyCategory,
                ...json,
              };
              this.workPhoneDetail = { ...res, ...data };
              (this.$refs as any)["config-approval-modal"].workPhoneVisible =
                true;
            }
          });
        return;
      }

      if (scope.row.applyCategory === "CONTACT_ADD") {
        this.isApproval = type === "see" ? false : true;
        this.step = `${scope.row.step}`;
        this.workPhoneDetailApplyNo = scope.row.applyNo;
        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.workPhoneDetail = { ...res, data: JSON.parse(res.data) };
              const applyContent = JSON.parse(res.data);
              this.detailContent = {...applyContent};

              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.workPhoneDetail, "applyCategory", type);
              const content = `客户号：${isNull(
                applyContent?.caseNumber
              )}\nuid：${isNull(applyContent?.uid)}\n联系人姓名：${isNull(
                applyContent?.contName
              )}\n号码关系：${isNull(
                applyContent?.contactRelation
              )}\n社会关系：${isNull(
                applyContent?.socialRelation
              )}\n电话类型：${isNull(
                applyContent?.phoneType
              )}\n电话号码：${isNull(
                applyContent?.contValue
              )}\n号码来源：${isNull(applyContent?.source)}`;
              this.$set(this.workPhoneDetail, "applyContent", content);
              this.lawLeaveCaseModal.modalTitle = "新增联系人审批";
              this.lawLeaveCaseModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (scope.row.applyCategory === "LAW_SUPPLEMENT_EVIDENCE_UPLOAD") {
        this.isApproval = type === "see" ? false : true;
        this.step = `${scope.row.step}`;
        this.workPhoneDetailApplyNo = scope.row.applyNo;
        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.workPhoneDetail = { ...res, data: JSON.parse(res.data) };
              const applyContent = JSON.parse(res.data);
              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.workPhoneDetail, "applyCategory", type);
              const content = `批次号：${isNull(
                applyContent?.batchNo
              )}\n法诉公司：${isNull(
                applyContent?.companyName
              )}\n债权主体：${isNull(applyContent?.transferSubjectDesc)}\n证据类型：${isNull(
                applyContent?.evidenceTypeDesc
              )}\n备注：${isNull(applyContent?.remark)}\n`;
              this.$set(this.workPhoneDetail, "applyContent", content);

              this.lawLeaveCaseModal.modalTitle = "法诉补充证据上传审批";
              this.lawLeaveCaseModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (scope.row.applyCategory === "NEGOTIATE_REPAYMENT") {
        this.isApproval = type === "see" ? false : true;
        this.step = `${scope.row.step}`;
        this.workPhoneDetailApplyNo = scope.row.applyNo;
        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.workPhoneDetail = { ...res, data: JSON.parse(res.data) };
              const applyContent = JSON.parse(res.data);
              console.log("applyContent",applyContent)
              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.workPhoneDetail, "applyCategory", type);
              const stageInfos = applyContent?.orderPlans
                .map((item) => {
                  return `${isNull(item?.stageNo)}\t${isNull(
                    item?.totalAmount
                  )}\t${isNull(item?.repaymentDate)}\n`;
                })
                .join("");

              const content = `客户号：${isNull(
                applyContent?.caseNumber
              )}\n客户姓名：${isNull(
                applyContent?.name
              )}\n签署赋强公证：${isNull(
                applyContent?.notaryFlagDesc
              )}\n协商还款订单：${isNull(
                applyContent?.orderNo
              )}\n协商还款金额：${isNull(
                applyContent?.negotiateAmount
              )}\n减免金额：${isNull(
                applyContent?.deductAmount
              )}\n协商还款期数：${isNull(
                applyContent?.negotiateStage
              )}\n首期还款日：${isNull(
                applyContent?.firstRepaymentDate
              )}\n备注：${isNull(
                applyContent?.remark
              )}\n协商还款计划：\n期数\t还款金额\t还款日\n${stageInfos}`;
              this.$set(this.workPhoneDetail, "applyContent", content);
              this.lawLeaveCaseModal.modalTitle = '协商还款申请审批';
              this.lawLeaveCaseModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (
        ["LAW_CONSULT_REPAYMENT_SINGLE", "LAW_CONSULT_REPAYMENT_TWO"].includes(
          scope.row.applyCategory
        )
      ) {
        this.isApproval = type === "see" ? false : true;
        this.step = scope.row.step;
        this.workPhoneDetailApplyNo = scope.row.applyNo;
        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.workPhoneDetail = res;
              const applyContent = JSON.parse(res.data);
              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.workPhoneDetail, "applyCategory", type);
              const stageInfos = applyContent?.stageInfos
                .map((item) => {
                  return `${isNull(item?.consultPeriods)}\t${isNull(
                    item?.consultRepayDate
                  )}\t${isNull(item?.consultAmt)}\n`;
                })
                .join("");

                const x = new BigNumber(
                applyContent?.consultAmtProportion
                  ? applyContent.consultAmtProportion
                  : 0
              );
              const consultAmtProportion = x.times(100).toFixed(2);

              const content = `案件批次：${isNull(
                applyContent?.batchNo
              )}\n订单号：${isNull(applyContent?.orderNo)}\n客户姓名：${isNull(
                applyContent?.cusName
              )}\nuid：${isNull(applyContent?.uid)}\n协商还款金额：${isNull(
                applyContent?.consultTotalAmt
              )}\n减免金额：${isNull(
                applyContent.exemptionAmt
              )}\n协商还款金额占本金比例：${
                isNull(applyContent?.consultAmtProportion)
                  ? isNull(consultAmtProportion) + "%"
                  : null
              }\n协商日期：${isNull(
                applyContent?.consultDate
              )}\n协商期数：${isNull(
                applyContent?.consultPeriods
              )}\n首期还款日：${isNull(
                applyContent?.firstRepayDate
              )}\n还款计划：\n期数\t协商还款日\t应还金额\n${stageInfos}`;

              this.$set(this.workPhoneDetail, "applyContent", content);
              const title =
                scope.row.applyCategory === "LAW_CONSULT_REPAYMENT_SINGLE"
                  ? "法诉协商还款审批"
                  : "法诉协商还款（双岗）审批";
              this.lawLeaveCaseModal.modalTitle = title;
              this.lawLeaveCaseModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (scope.row.applyCategory === "LAW_LEAVE_CASE") {
        this.isApproval = type === "see" ? false : true;
        this.step = scope.row.step;
        this.workPhoneDetailApplyNo = scope.row.applyNo;

        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.workPhoneDetail = res;
              const applyContent = JSON.parse(res.data);
              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.workPhoneDetail, "applyCategory", type);
              // 留案客户名单
              const cases = applyContent.cases
                .map((item) => {
                  return `${isNull(item.cusNam)} - ${isNull(item.uid)}\n`;
                })
                .join("");

              const content = `案件批次：${isNull(
                applyContent.batchNo
              )}\n留案客户数：${isNull(
                applyContent.customerCount
              )}\n案件笔数：${isNull(
                applyContent.caseCount
              )}\n案件总额：${isNull(
                applyContent.totalUnpaidPrincipal
              )}\n留案到期日：${isNull(
                applyContent.entrustDurationDesc
              )}\n留案原因：${isNull(
                applyContent.reason
              )}\n留案客户名单：\n${cases}`;
              this.$set(this.workPhoneDetail, "applyContent", content);
              this.lawLeaveCaseModal.modalTitle = '留案申请审批';
              this.lawLeaveCaseModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (scope.row.applyCategory === 'LAW_ENTRUST') {
        this.isApproval = type === 'see' ? false : true;
        this.step = scope.row.step;
        this.workPhoneDetailApplyNo = scope.row.applyNo;

        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
            this.workPhoneDetail = res;
            const applyContent = JSON.parse(res.data);
            const type = this.$filter.dictConvert(res.applyCategory, 'ApplyCategory')
            this.$set(this.workPhoneDetail, "applyCategory", type);
            const content = `委案批次：${isNull(applyContent.batchNo)}\n债权主体：${isNull(applyContent.transferSubjectDesc)}\n公司简称：${isNull(applyContent.companyShortName)}\n案件客户数：${isNull(applyContent.customerCount)}\n案件笔数：${isNull(applyContent.caseCount)}\n案件总额：${isNull(applyContent.totalUnpaidPrincipal)}\n业务模式：${isNull(applyContent.lawsuitModeDesc)}\n${isNull(applyContent.assignedSubject) ? `受让主体：${applyContent.assignedSubject}\n` : ''}委案到期日：${isNull(applyContent.entrustTimeDesc)}\n备注：${isNull(applyContent.remark)}`;
            this.$set(this.workPhoneDetail, "applyContent", content);
            this.lawEntrustModal.workPhoneVisible = true;
            }
          });
        return;
      }
      if (scope.row.applyCategory === "OUTER_REDUCTION") {
        this.isApproval = type === 'see' ? false : true;
        this.step = scope.row.step;
        this.workPhoneDetailApplyNo = scope.row.applyNo;

        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              const applyContent =
                res?.applyContent?.reductionApplyContentModel;
              this.derateApplyDetail = res;
              const type = this.$filter.dictConvert(
                res.applyCategory,
                "ApplyCategory"
              );
              this.$set(this.derateApplyDetail, "applyCategory", type);
              this.$set(
                this.derateApplyDetail,
                "reductionFile",
                applyContent?.reductionFile
              );
              const content = `客户：${applyContent?.customerName}\nUid：${
                applyContent?.uid
              }\n需赋强公证：${
                isNull(applyContent?.needNotary) === "YES" ? "是" : "否"
              }\n减免范围：${isNull(applyContent?.adjustExceed)}\n减免分类：${
                applyContent?.adjustType
              }\n减免原因：${
                applyContent?.adjustReason
              }\n客户最高减免金额：${isNull(
                applyContent?.uidMaxAdjustAmount
              )}元\n本次申请减免额度：${isNull(
                applyContent?.adjustTotalAmount
              )}元\n减免说明：${applyContent?.description}`;
              this.$set(this.derateApplyDetail, "applyContent", content);
              this.derateApplyModalDetail.Visible = true;
            }
          });
        return;
      }
      if (['WORK_PHONE_SHUTDOWN_OR_RESTART','CLOUD_MOBILE_SHUTDOWN_OR_RESTART'].includes(scope.row.applyCategory)) {
        this.isApproval = type === 'see' ? false : true;
        this.step = scope.row.step;
        this.workPhoneDetailApplyNo = scope.row.applyNo;

        this.caseApplyRecordService
          .applyDetail({ applyNo: scope.row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              const applyContent = res.applyContent;
              this.workPhoneDetail = res;
              const type = this.$filter.dictConvert(res.applyCategory, 'ApplyCategory')
              this.$set(this.workPhoneDetail, "applyCategory", type);
              const content = `操作类型：${applyContent?.type === "SHUTDOWN" ? "关机" : "重启"}\n手机号：${applyContent?.workPhoneNumber}\n手机账号：${applyContent?.account}\n设备号：${applyContent?.deviceId}\n原因：${applyContent?.reason}`;
              this.$set(this.workPhoneDetail, "applyContent", content);
              this.workPhoneOperate.workPhoneVisible = true;
            }
          });
        return;
      }
      name = this.$filter.dictConvert(scope.row.applyCategory, 'ApplyCategory')
    }
    switch (type) {
      case 'batchApproval':
        this.passData.disabled = false
        const batchData = this.selectList[0]
        if (this.selectList.length === 1) {
          this.passData.applyCategoryName = this.$filter.dictConvert(batchData.applyCategory, 'ApplyCategory')
          this.passData.applyCategory = batchData.applyCategory
          this.passData.applyNo = batchData.applyNo
          this.passData.step = batchData.step
          this.dialog.title = `批量 - ${this.passData.applyCategoryName}`
          this.passData.applyType = this.selectType(batchData.applyCategory)
          if (this.passData.applyType === '3') {
            this.dialog.workOrderList = true
          } else {
            this.dialog.batchApproval = true;
          }

        } else {
          this.passData.status = true
          const first = batchData.applyCategory
          const status = this.selectList.find(e => e.applyCategory !== first);
          if (status === undefined) {
            const name1 = this.$filter.dictConvert(first, 'ApplyCategory')
            this.passData.applyCategoryName = name1
            this.passData.applyCategory = first
            this.passData.applyNo = this.selectList.map(v => v.applyNo)
            this.passData.step = this.selectList.map(v => v.step)
            this.dialog.title = `批量 - ${name1}`
            this.passData.applyType = this.selectType(first)
            if (this.passData.applyType === '3') {
              this.dialog.workOrderList = true
            } else {
              this.dialog.batchApproval = true;
            }
          } else {
            this.$message.warning('请选择同审批类型的数据审批')
            return
          }
        }
        break;

      case 'approval':
        this.passData.status = false
        this.passData.applyCategoryName = name
        this.passData.applyCategory = scope.row.applyCategory
        this.passData.applyNo = [scope.row.applyNo]
        this.passData.step = [scope.row.step]
        this.passData.disabled = false
        this.passData.applyStatus = scope.row.applyStatus;
        this.dialog.title = `单个 - ${name}`
        this.passData.applyType = this.selectType(scope.row.applyCategory)
        if (this.passData.applyType === '3') {
          this.bpmNo = scope.row.bpmNo
          this.applyNo = scope.row.applyNo
          this.step = scope.row.step
          this.dialog.workorderStatus = 'RESULTS_READ'
          this.dialog.workOrder = true
        } else {
          this.dialog.batchApproval = true;
        }
        break;

      default:
        this.passData.applyCategoryName = name
        this.passData.applyCategory = scope.row.applyCategory
        this.passData.applyNo = [scope.row.applyNo]
        this.passData.step = [scope.row.step]
        this.passData.disabled = true
        this.dialog.title = `查看 - ${name}`
        this.passData.applyStatus = scope.row.applyStatus;
        this.passData.applyType = this.selectType(scope.row.applyCategory)
        if (this.passData.applyType === '3') {
          this.bpmNo = scope.row.bpmNo
          this.applyNo = scope.row.applyNo
          this.step = scope.row.step
          this.dialog.workorderStatus = 'ONLY_READ'
          this.dialog.workOrder = true
        } else {
          this.dialog.batchApproval = true;
        }
        break;
    }
  }

  private selectType(type) {
    let applyType = ''
    switch(type) {
      case 'CASE_STOP':
      case 'CASE_STOP_MODIFY':
      case 'OUTER_REDUCTION':
      case 'WORK_PHONE_SHUTDOWN_OR_RESTART':
      case 'CLOUD_MOBILE_SHUTDOWN_OR_RESTART':
      case 'PRIVATE_SMS_TEMPLATE':
      case 'ADJUSTMENT_OUT': // 委外审批
      case 'TAG_USER': // 客户标签调整
      case 'CASE_ADJUSTMENT': // 案件调整
      case 'SMS_CASE_STOP_MODIFY':
      case 'SMS_CASE_STOP_REMOVE':
      case 'PHONE_CASE_STOP_MODIFY':
      case 'PHONE_CASE_STOP_REMOVE':
      case 'CASE_MEDIATE':
      case 'CASE_MEDIATE_MODIFY':
      case 'SMS_CASE_MEDIATE_MODIFY':
      case 'SMS_CASE_MEDIATE_REMOVE':
      case 'PHONE_CASE_MEDIATE_MODIFY':
      case 'PHONE_CASE_MEDIATE_REMOVE':
        applyType = '1'
        break;

      case 'CASE_STOP_REMOVE':
      case 'CASE_MEDIATE_REMOVE':
        applyType = '2'
        break;
      case 'WORK_ORDER':
      case 'WORK_ORDER_COMPLAINT_FILE':
      case 'WORK_ORDER_CANCEL':
        applyType = '3'
        break;
    }
    return applyType
  }

  // 批量审批工单
  private submitApprovalWorkorder () {
    const workOrderRef: any = this.$refs['approvalWorkorderInfo']
    let params = workOrderRef.checkRule()
    if (params) {
      const auditWorkOrder = this.selectList.map(v => {
        return {
          bpmNo: v.bpmNo,
          applyNo: v.applyNo,
          step: v.step
        }
      })
      params = {
        ...params,
        auditWorkOrder
      }
      console.log("🚀 ~ file: own-approval.vue ~ line 329 ~ OwnApproval ~ submitApprovalWorkorder ~ params", params)
      this.caseWorkorderPageService
        .auditWorkOrder(params)
        .subscribe(data => {
            if (data) {
              this.dialog.workOrderList = false
              this.$message.success('审批成功')
            }
            this.refreshData()
        });
    }
  }

  private handleTabClick() {
    (this.$refs.ownModel as any).resetForm()
    this.selectList = []
    this.pageService.pageIndex = 1
    this.refreshData()
  }

  private closeDialog(name, refName) {
    this.dialog[name] = false;
    this.refreshData();
    const dialog: any = this.$refs[refName]
    dialog.reset()
  }
}
</script>

<style lang="less" scoped>
.approval-tab {
  margin-top: 10px;
  width: 95%;
}
.about-id {
  cursor: pointer;
  color: #409eff;
}
.dialog-footer {
  text-align: center;
}
</style>
