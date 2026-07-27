<template>
  <!-- 数禾-审批查询-页面  -->
  <section class="page own-approval">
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
        <el-form-item label="审批状态：" prop="applyStatus">
          <el-select v-model="ownModel.applyStatus" size="small" clearable>
            <el-option label="--所有--" value="" />
            <el-option v-for="{ index, name, code } in $dict.getDictData('ApplyStatus')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="ownDataSet" rowKey="id" @onPageChange="refreshData" :page="pageService">
      <template slot="columns">
        <el-table-column prop="applyNo" label="申请号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="batchNumber" label="批次号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="caseNumber" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyCategory" label="审批类型" :formatter="
            row => $filter.dictConvert(row.applyCategory, 'ApplyCategory')
          " :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyRealName" label="申请人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="applyUserDynamicDeptName" label="组织机构" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="applyTime" label="申请时间" :formatter="row => $filter.dateTimeFormat(row.applyTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="applyStatus" label="审批状态" :formatter="
            row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
          " :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="approvalClick(scope.row)" v-auth="401001">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 单个/批量审批 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.batchApproval" width="800px" :close-on-click-modal="false" @close="
        $refs['batch-approval'].reset();refreshData();selectList = [];" @open="$nextTick(() => $refs['batch-approval'].refreshData())">
      <batch-approval ref="batch-approval" @close="dialog.batchApproval = false;refreshData();" :passData="passData"></batch-approval>
    </el-dialog>

    <!-- 单个审批工单 -->
    <el-dialog
      :title="dialog.title"
      :visible.sync="dialog.workOrderList"
      width="70%"
      :close-on-click-modal="false"
      @close="dialog.workOrderList=false;refreshData();"
    >
      <workorder-approval
        v-if="dialog.workOrderList"
        :bpmNo="bpmNo"
        status="ONLY_READ"
        @close="dialog.workOrderList = false"
      >
      </workorder-approval>
    </el-dialog>

    <!-- 私有模板审批 -->
    <el-dialog
      :title="dialog.title"
      :visible.sync="dialog.privateApproval"
      width="800px"
      :close-on-click-modal="false"
      @close="dialog.privateApproval=false;refreshData();"
      @open="$nextTick(() => $refs['private-approval'].getDetail())"
    >
      <private-approval ref="private-approval" @close="dialog.privateApproval=false" :passData="passData" :type="type"></private-approval>
    </el-dialog>

    <!-- 工作手机关机重启 -->
    <work-phone-operate
      ref="work-phone-operate"
      :workPhoneDetail="workPhoneDetail"
    />

   <!-- 委案审批 -->
   <law-entrust-modal
      ref="law-entrust-modal"
      :workPhoneDetail="workPhoneDetail"
    />
    <!-- 留案申请 协商还款单岗审批 协商还款双岗审批 新增联系人审批-->
    <law-leave-case-modal
      ref="law-leave-case-modal"
      :workPhoneDetail="workPhoneDetail"
    />
    <!-- 委外减免 -->
    <derate-applyModal-detail
      ref="derate-applyModal-detail"
      :derateApplyDetail="derateApplyDetail"
    />
    <config-approval-modal
      ref="config-approval-modal"
      :workPhoneDetail="workPhoneDetail"
    />
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import BigNumber from 'bignumber.js';
import { Component, Ref, Watch } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import batchApproval from "~/components/approval-manage/own-approval/batch-approval.vue";
import LawEntrustModal from '~/components/approval-manage/own-approval/law-entrust-modal.vue';
import LawLeaveCaseModal from '~/components/approval-manage/own-approval/law-leave-case-modal.vue';
import ConfigApprovalModal from '~/components/approval-manage/own-approval/config-approval-modal.vue';
import WorkPhoneOperate from '~/components/approval-manage/own-approval/work-phone-operate-detail.vue';
import DerateApplyModalDetail from '~/components/approval-manage/own-approval/derate-apply-modal-detail.vue';
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import WorkorderApproval from '~/components/approval-manage/own-approval/workorder-approval.vue';
import PrivateApproval from "~/components/approval-manage/own-approval/private-approval.vue";
import { State } from "vuex-class";
import { ERROR_CODE_LIST, approvalTypeArr } from "~/config/enum.config";

// @Auth(2338)
@Layout("workspace")
@Component({
  components: {
    batchApproval,
    WorkorderApproval,
    PrivateApproval,
    WorkPhoneOperate,
    DerateApplyModalDetail,
    LawEntrustModal,
    LawLeaveCaseModal,
    ConfigApprovalModal
  },
})
export default class ApprovalSearch extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(CaseApplyRecordService) private caseApplyRecordService: CaseApplyRecordService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @State private userData

  @Ref('work-phone-operate') private workPhoneOperate;
  @Ref('law-entrust-modal') private lawEntrustModal;
  @Ref('law-leave-case-modal') private lawLeaveCaseModal;
  @Ref('derate-applyModal-detail') private derateApplyModalDetail;

  private derateApplyDetail = {};
  private workPhoneDetail = {};
  private ownDataSet: any[] = [];
  private selectionList: any = [];
  private socialRelationList: any = []
  private bpmNo: any = {}

  private passData: any = {
    applyNo: [],
    applyCategory: '',
    applyCategoryName: '',
    applyType: '',
    disabled: false
  }
  private dialog: any = {
    title: '',
    batchApproval: false,
    workOrderList: false,
    privateApproval: false
  };
  private ownModel: any = {
    applyNo: '',
    caseNumber: '',
    applyCategory: '',
    applyRealName: '',
    applyStatus: '',
    batchNumber: '',
    applyTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
  };
  private type: string = 'see'

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.resetData();
    this.pageService.reset();
    this.refreshData();
  }

  private approvalClick(row) {
    const isNull = (value) => {
      return value !== undefined && value !== undefined ? value : "";
    };

    if (!approvalTypeArr.includes(row.applyCategory)) {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if (!ERROR_CODE_LIST.includes(res)) {
            const type = this.$dict.getDictData("ApplyCategory");
            const index = type.findIndex((v) => v.code === res.applyCategory);
            const json = JSON.parse(res.data);
            console.log("resrser", json)

            const data = {
              applyCategory:
                index !== -1 ? type[index].name : res.applyCategory,
              ...json,
            };
            this.workPhoneDetail = { ...res, ...data };
            console.log("this.workPhoneDetail", this.workPhoneDetail);
            (this.$refs as any)["config-approval-modal"].workPhoneVisible =
              true;
          }
        });
      return;
    }
    if (row.applyCategory === "CONTACT_ADD") {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            this.workPhoneDetail = { ...res, data: JSON.parse(res.data) };
            const applyContent = JSON.parse(res.data);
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
            )}\n社会关系：${isNull(applyContent?.socialRelation)}\n电话类型：${isNull(
              applyContent?.phoneType
            )}\n电话号码：${isNull(applyContent?.contValue)}\n号码来源：${isNull(
              applyContent?.source
            )}`;
            this.$set(this.workPhoneDetail, "applyContent", content);

            this.lawLeaveCaseModal.modalTitle = "新增联系人审批";
            this.lawLeaveCaseModal.workPhoneVisible = true;
          }
        });
      return;
    }

    if (row.applyCategory === "LAW_SUPPLEMENT_EVIDENCE_UPLOAD") {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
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

    if (row.applyCategory === "NEGOTIATE_REPAYMENT") {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
              this.workPhoneDetail = { ...res, data: JSON.parse(res.data) };
              const applyContent = JSON.parse(res.data);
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
        row.applyCategory
      )
    ) {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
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
              row.applyCategory === "LAW_CONSULT_REPAYMENT_SINGLE"
                ? "法诉协商还款审批"
                : "法诉协商还款（双岗）审批";
            this.lawLeaveCaseModal.modalTitle = title;
            this.lawLeaveCaseModal.workPhoneVisible = true;
          }
        });
      return;
    }
    if (row.applyCategory === "LAW_LEAVE_CASE") {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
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
            const cases =  applyContent.cases.map((item) => {
              return `${isNull(item.cusNam)} - ${isNull(item.uid)}\n`;
            }).join('');

            const content = `案件批次：${isNull(
              applyContent.batchNo
            )}\n留案客户数：${isNull(
              applyContent.customerCount
            )}\n案件笔数：${isNull(
              applyContent.caseCount
            )}\n案件总额：${isNull(
              applyContent.totalUnpaidPrincipal
            )}\n留案到期日：${isNull(applyContent.entrustDurationDesc)}\n留案原因：${isNull(
              applyContent.reason
            )}\n留案客户名单：\n${cases}`;
            this.$set(this.workPhoneDetail, "applyContent", content);
            this.lawLeaveCaseModal.workPhoneVisible = true;
          }
        });
      return;
    }
    if (row.applyCategory === 'LAW_ENTRUST') {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if(res !== 422 && res !== 500) {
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
    if (row.applyCategory === 'OUTER_REDUCTION') {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if(res !== 422 && res !== 500) {
            const applyContent = res?.applyContent?.reductionApplyContentModel;
            this.derateApplyDetail = res;
            const type = this.$filter.dictConvert(res.applyCategory, 'ApplyCategory');
            this.$set(this.derateApplyDetail, "applyCategory", type);
            this.$set(this.derateApplyDetail, "reductionFile", applyContent?.reductionFile);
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
    if (['WORK_PHONE_SHUTDOWN_OR_RESTART','CLOUD_MOBILE_SHUTDOWN_OR_RESTART'].includes(row.applyCategory)) {
      this.caseApplyRecordService
        .applyDetail({ applyNo: row.applyNo })
        .subscribe((res) => {
          if(res !== 422 && res !== 500) {
            const applyContent = res.applyContent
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
    if (row.applyCategory === 'PRIVATE_SMS_TEMPLATE') {
      this.dialog.privateApproval = true
      this.passData.applyNo = row.applyNo
      this.dialog.title = '查看 - 私有短信模板审批'
      return
    }
    const name = this.$filter.dictConvert(row.applyCategory, 'ApplyCategory')
    this.passData.applyCategory = row.applyCategory
    this.passData.applyCategoryName = name
    this.passData.applyNo = row.applyNo
    this.passData.disabled = false
    this.passData.applyStatus = row.applyStatus;
    this.dialog.title = `查看 - ${name}`
    switch (row.applyCategory) {
      case 'CASE_STOP':
      case 'CASE_STOP_MODIFY':
      case 'CASE_MEDIATE':
      case 'CASE_MEDIATE_MODIFY':
      case 'PRIVATE_SMS_TEMPLATE':
      case 'ADJUSTMENT_OUT': // 委外审批
      case 'TAG_USER': // 客户标签调整
      case 'CASE_ADJUSTMENT': // 案件调整
        this.passData.applyType = '1'
        break;
      case 'CASE_STOP_REMOVE':
      case 'CASE_MEDIATE_REMOVE':
        this.passData.applyType = '2'
        break;
      case 'WORK_ORDER':
        this.passData.applyType = '3'
        break;
     case 'WORK_ORDER_COMPLAINT_FILE':
        this.passData.applyType = '3'
        break;
      case 'WORK_ORDER_CANCEL':
        this.passData.applyType = '3'
        break;
    }
    this.passData.disabled = true
    if (this.passData.applyType === '3') {
      this.bpmNo = row.bpmNo
      this.dialog.workOrderList = true
    } else {
      this.dialog.batchApproval = true;
    }
  }
  private mounted() {
    this.constantConfigService.queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
    this.refreshData();
  }

  private refreshData() {
    const params = { ...this.ownModel }
    params.applyTimeStart = this.$filter.dateRanageFormat(params.applyTime).start;
    params.applyTimeEnd = this.$filter.dateRanageFormat(params.applyTime).end;
    delete params.applyTime
    this.caseApplyRecordService
      .queryAllApplyRecord(params, this.pageService)
      .subscribe(data => {
        this.ownDataSet = Array.isArray(data) ? data : [];
      });
  }

  private resetData() {
    this.ownModel = {
      caseNumber: "",
      applyCategory: "",
      applyRealName: "",
      applyStatus: "",
      batchNumber: '',
      applyTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
      type: '1'
    };
  }
}
</script>

<style lang="less" scoped>
.about-id {
  cursor: pointer;
  color: #409eff;
}
</style>
