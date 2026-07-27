<template>
  <!--我的审批-公共审批-组件 -->
  <section class="component case-approval-common">
    <el-form :model="listQuery" :rules="rules" label-width="100px" ref="form">
      <el-form-item label="审批类型：" prop="applyCategory">
        <el-input v-model="listQuery.applyCategory" disabled></el-input>
      </el-form-item>
      <el-form-item label="审批详情：">
        <data-box
          :page="passData.applyCategory === 'TAG_USER' && pageService"
          @onPageChange="refreshData"
          :data="
            customerDetail && !this.passData.status
              ? applyCategoryData.data
              : applyCategoryData
          "
          style="padding: 0"
        >
          <template slot="columns">
            <el-table-column
              prop="applyRealName"
              v-if="isPhoneOrCloudPhone"
              label="申请人"
              :min-width="$helper.getColumnWidth(3)"
              show-overflow-tooltip
            />
            <el-table-column
              prop="type"
              v-if="isPhoneOrCloudPhone"
              label="操作类型"
              :min-width="$helper.getColumnWidth(3)"
              show-overflow-tooltip
            >
              <template slot-scope="{ row }">
                {{ row.type === "RESTART" ? "重启" : null }}
                {{ row.type === "SHUTDOWN" ? "关机" : null }}
              </template>
            </el-table-column>
            <el-table-column
              prop="mobileAccount"
              v-if="isPhoneOrCloudPhone"
              label="手机账号"
              :min-width="$helper.getColumnWidth(3)"
              show-overflow-tooltip
            />
            <el-table-column
              prop="applyDescription"
              v-if="isPhoneOrCloudPhone"
              label="原因"
              :min-width="$helper.getColumnWidth(3)"
              show-overflow-tooltip
            />
            <el-table-column
              prop="applyTime"
              v-if="isPhoneOrCloudPhone"
              label="申请时间"
              :min-width="$helper.getColumnWidth(3)"
              show-overflow-tooltip
            />
            <el-table-column
              prop="applyNo"
              label="申请号"
              :min-width="$helper.getColumnWidth(3)"
              v-if="
                !applyCategoryData.templateContent &&
                !applyCategoryData.templateName &&
                !passData.applyCategory === 'PRIVATE_SMS_TEMPLATE'
              "
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="templateName"
              label="模板名称"
              :min-width="$helper.getColumnWidth(3)"
              v-if="passData.applyCategory === 'PRIVATE_SMS_TEMPLATE'"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="templateContent"
              label="模板内容"
              :min-width="$helper.getColumnWidth(3)"
              v-if="passData.applyCategory === 'PRIVATE_SMS_TEMPLATE'"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="caseNumber"
              label="客户号"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerApproval || caseApproval || customerLabelApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="customerName"
              label="客户姓名"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerApproval || caseApproval || customerLabelApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="pausePhone"
              :label="listQuery.label + '号码'"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerDetail"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="socialRelation"
              label="关系"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerDetail"
              show-overflow-tooltip
            >
            </el-table-column>

            <el-table-column
              prop="typeName"
              label="调整类型"
              :min-width="$helper.getColumnWidth(3)"
              v-if="caseApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="addTagNames"
              label="新增标签"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerLabelApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="delTagNames"
              label="释放标签"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerLabelApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="note"
              label="调整原因"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerLabelApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="note"
              label="申请原因"
              :min-width="$helper.getColumnWidth(3)"
              v-if="caseApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="stopExpireDate"
              :label="listQuery.label + '到期日'"
              :formatter="
                (row) =>
                  $filter.dateTimeFormat(
                    row.stopExpireDate,
                    (fmt = 'YYYY-MM-DD')
                  )
              "
              :min-width="$helper.getColumnWidth(4)"
              v-if="customerApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="applyReason"
              :label="listQuery.label + '原因'"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerApproval"
              show-overflow-tooltip
            >
              <template slot-scope="scope">
                <span
                  v-if="
                    !!socialRelationList.find(
                      (v) => scope.row.applyReason === v.paramCode
                    )
                  "
                >
                  {{
                    socialRelationList.find(
                      (v) => scope.row.applyReason === v.paramCode
                    ).paramName
                  }}
                </span>
              </template>
            </el-table-column>
            <el-table-column
              prop="remark"
              label="备注"
              :min-width="$helper.getColumnWidth(3)"
              v-if="customerApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="batchNo"
              label="批次号"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="companyName"
              label="外包公司"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="caseAmount"
              label="案件笔数"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="handLevel"
              label="批次手别"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="totalOverdueAmount"
              label="逾期总额"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="totalUnpaidAmount"
              label="欠款总额"
              :min-width="$helper.getColumnWidth(3)"
              v-if="outsourcingApproval"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="entrustEndDate"
              label="委外到期日期"
              :min-width="$helper.getColumnWidth(4)"
              v-if="outsourcingApproval"
              :formatter="(row) => $filter.dateTimeFormat(row.entrustEndDate)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              label="附件"
              :min-width="$helper.getColumnWidth(6)"
              v-if="
                passData.applyCategory === 'CASE_STOP'
              "
            >
              <template slot-scope="scope">
                <el-button
                  type="text"
                  size="small"
                  v-if="stopObj.idEn"
                  @click="handleImg(scope.row)"
                  >点击查看</el-button
                >
                <el-button
                  type="text"
                  size="small"
                  @click="handleSimilarityQuery(scope.row)"
                  v-if="stopObj.idEn"
                  >相似度查询</el-button
                >
              </template>
            </el-table-column>
            <el-table-column
              label="操作"
              :min-width="$helper.getColumnWidth(3)"
            >
              <template slot-scope="scope">
                <el-button
                  type="text"
                  size="small"
                  @click="approvalHistory(scope.row)"
                  >审批历史</el-button
                >
              </template>
            </el-table-column>
          </template>
        </data-box>
      </el-form-item>
      <el-form-item
        label="审批意见"
        prop="approvalOpinion"
        v-if="passData.applyCategory !== 'ADJUSTMENT_OUT' && !passData.disabled"
      >
        <el-input
          type="textarea"
          v-model.trim="listQuery.approvalOpinion"
          clearable
          :maxlength="300"
          show-word-limit
          :disabled="passData.disabled"
        ></el-input>
      </el-form-item>
      <el-form-item
        label="审批意见"
        v-if="passData.applyCategory === 'ADJUSTMENT_OUT' && !passData.disabled"
      >
        <el-input
          type="textarea"
          v-model.trim="listQuery.approvalOpinion"
          clearable
          :maxlength="300"
          show-word-limit
          :disabled="passData.disabled"
        ></el-input>
      </el-form-item>
    </el-form>
    <div class="confirm-button" v-if="!passData.disabled">
      <el-button @click="commit('REJECT')">拒绝</el-button>
      <el-button @click="commit('PASS')">同意</el-button>
    </div>
    <el-dialog
      title="审批历史"
      :visible.sync="dialog.history"
      width="600ox"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-row>
        <el-col style="width: 87px; padding-left: 10px">审批记录：</el-col>
        <el-col :span="20">
          <data-box :data="historyData" rowKey="id" style="padding: 0">
            <template slot="columns">
              <el-table-column
                prop="applyCategory"
                label="操作类型"
                :min-width="$helper.getColumnWidth(3)"
                :formatter="
                  (row) =>
                    $filter.dictConvert(row.applyCategory, 'ApplyCategory')
                "
                show-overflow-tooltip
              >
              </el-table-column>
              <el-table-column
                prop="approvalRealName"
                label="操作人"
                :min-width="$helper.getColumnWidth(3)"
                show-overflow-tooltip
              >
              </el-table-column>
              <el-table-column
                prop="approvalTime"
                label="操作时间"
                :min-width="$helper.getColumnWidth(3)"
                :formatter="(row) => $filter.dateTimeFormat(row.approvalTime)"
                show-overflow-tooltip
              >
              </el-table-column>
              <el-table-column
                prop="applyStatus"
                label="审批结果"
                :min-width="$helper.getColumnWidth(3)"
                :formatter="
                  (row) => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
                "
                show-overflow-tooltip
              >
              </el-table-column>
              <el-table-column
                prop="approvalOpinion"
                label="审批意见"
                :min-width="$helper.getColumnWidth(3)"
                show-overflow-tooltip
              >
              </el-table-column>
            </template>
          </data-box>
        </el-col>
      </el-row>
    </el-dialog>
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="similarityDialog"
      append-to-body
      title="相似度查询"
      width="700px"
      destroy-on-close
    >
      <similarity-query
        v-if="similarityDialog"
        :caseNumber="stopObj.caseNumber"
        :uploadId="stopObj.idEn"
        scene="停催审批"
        @close="similarityDialog = false"
      />
    </el-dialog>
    <el-image
      v-if="previewImg"
      ref="PreviewImageModal"
      class="hideImgDiv"
      :src="''"
      :preview-src-list="[previewImg]"
    />
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Ref } from "vue-property-decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import { Form, Message } from "element-ui";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { PageService } from "~/utils/page.service";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { State } from "vuex-class";
import SimilarityQuery from "~/components/similarity-query/index.vue";

@Component({
  components: {
    SimilarityQuery,
  },
})
export default class CaseApprovalCommon extends Vue {
  public $refs: { form: Form };
  @Dependencies(CollectionWorkbenchService)
  private collectionWorkbenchService: CollectionWorkbenchService;
  @State private userData;
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  @Ref("PreviewImageModal") private previewImageModal!: any;

  private rules: any = {
    approvalOpinion: [{ required: true, message: "请输入审批意见" }],
  };
  private socialRelationList: [] = []; // 停催原因
  private applyCategoryData: any = [];
  private listQuery: any = {
    applyCategory: "",
    approvalOpinion: "",
    applys: [],
    label: "停催",
  };
  private historyData: any = [];
  private dialog = { history: false };
  private outsourcingApproval = false;
  private customerApproval = false;
  private caseApproval = false;
  private customerLabelApproval = false;
  private customerDetail = false;
  private similarityDialog = false;
  private stopObj: any = {};
  private previewImg = "";

  @Prop({ required: true })
  private passData: any;
  @Emit("close")
  private close() {}
  @Emit("clearSelected")
  private clearSelected() {}

  private reset() {
    const form: any = this.$refs["form"];
    form.resetFields();
  }

  private isPhoneOrCloudPhone() {
    return [
      "WORK_PHONE_SHUTDOWN_OR_RESTART",
      "CLOUD_MOBILE_SHUTDOWN_OR_RESTART",
    ].includes(this.passData.applyCategory);
  }
  private refreshData() {
    this.applyCategoryData = [];
    const parentParamCode =
      this.passData.applyCategoryName.search("停调") !== -1
        ? "stopMediationReason"
        : "stopUrgingReason";
    this.constantConfigService
      .queryConstant({ parentParamCode, paramStatus: 1 })
      .subscribe((res) => {
        this.socialRelationList = Array.isArray(res.content) ? res.content : [];
      });
    this.listQuery.applyCategory = this.passData.applyCategoryName;
    this.listQuery.label =
      this.passData.applyCategoryName.search("停调") !== -1 ? "停调" : "停催";
    this.listQuery.applys = [];
    const { applyNo, step } = this.passData;
    if (Array.isArray(applyNo)) {
      applyNo.forEach((val, index) => {
        this.listQuery.applys.push({ applyNo: val, step: step[index] });
      });
    } else {
      this.listQuery.applys.push({ applyNo, step });
    }
    const params = { ...this.passData };
    console.info(params.applyCategory, "params.applyCategory");
    if (
      [
        "CASE_STOP",
        "CASE_STOP_REMOVE",
        "CASE_STOP_MODIFY",
        "CASE_MEDIATE",
        "CASE_MEDIATE_MODIFY",
        "CASE_MEDIATE_REMOVE",
      ].includes(params.applyCategory)
    ) {
      this.outsourcingApproval = false;
      this.customerApproval = true;
      this.caseApproval = false;
      this.customerLabelApproval = false;
      this.customerDetail = false;
      // 客户停催/解除审批详情
      delete params.applyCategory;
      delete params.applyCategoryName;
      this.caseApplyRecordService
        .getCaseStopRecord(params)
        .subscribe((data) => {
          this.stopObj = Array.isArray(data) && data.length > 0 ? data[0] : {};
          this.applyCategoryData = Array.isArray(data) ? data : [];
        });
    } else if (params.applyCategory === "ADJUSTMENT_OUT") {
      this.outsourcingApproval = true;
      this.customerApproval = false;
      this.caseApproval = false;
      this.customerLabelApproval = false;
      this.customerDetail = false;
      // 委外批次审批详情
      delete params.applyCategory;
      delete params.applyCategoryName;
      delete params.applyType;
      this.caseApplyRecordService.getBatchRecord(params).subscribe((data) => {
        if (Array.isArray(data)) {
          this.applyCategoryData = data.filter((item) => item.id !== void 0);
        }
      });
    } else if (params.applyCategory === "TAG_USER") {
      this.outsourcingApproval = false;
      this.customerApproval = false;
      this.caseApproval = false;
      this.customerLabelApproval = true;
      this.customerDetail = false;
      // 客户标签调整
      this.customerGroupManageService
        .findAllCaseTagAdjustApply(
          { applyNo: this.passData.applyNo },
          this.pageService
        )
        .subscribe((data) => {
          this.applyCategoryData = Array.isArray(data) ? data : [];
        });
    } else if (params.applyCategory === "CASE_ADJUSTMENT") {
      this.outsourcingApproval = false;
      this.customerApproval = false;
      this.caseApproval = true;
      this.customerLabelApproval = false;
      this.customerDetail = false;
      //案件类型调整
      this.caseApplyRecordService
        .getCaseTagApplyByNo({ applyNo: this.passData.applyNo })
        .subscribe((data) => {
          this.applyCategoryData = Array.isArray(data) ? data : [];
        });
    } else if (params.applyCategory === "PRIVATE_SMS_TEMPLATE") {
      this.outsourcingApproval = false;
      this.customerApproval = false;
      this.caseApproval = false;
      this.customerLabelApproval = false;
      this.customerDetail = false;
      this.caseApplyRecordService
        .verifyInfo({ applyNo: this.passData.applyNo })
        .subscribe((data) => {
          if (data && Array.isArray(data)) this.applyCategoryData = [...data];
        });
    } else if (
      [
        "WORK_PHONE_SHUTDOWN_OR_RESTART",
        "CLOUD_MOBILE_SHUTDOWN_OR_RESTART",
      ].includes(params.applyCategory)
    ) {
      this.outsourcingApproval = false;
      this.customerApproval = false;
      this.caseApproval = false;
      this.customerLabelApproval = false;
      this.customerDetail = false;
      this.caseApplyRecordService
        .verifyInfos({ applyNos: this.passData.applyNo })
        .subscribe((data) => {
          if (data && Array.isArray(data)) this.applyCategoryData = [...data];
        });
    } else {
      this.outsourcingApproval = false;
      this.customerApproval = true;
      this.caseApproval = false;
      this.customerLabelApproval = false;
      this.customerDetail = true;
      if (this.passData.status) {
        this.caseApplyRecordService
          .getCaseStopRecord(params)
          .subscribe((data) => {
            this.applyCategoryData = Array.isArray(data) ? data : [];
          });
      } else {
        this.caseApplyRecordService
          .applyDetail({ applyNo: this.passData.applyNo })
          .subscribe((data) => {
            this.applyCategoryData = data || {};
          });
      }
    }
  }
  private async commit(applyStatus) {
    const result = await this.$refs.form
      .validate()
      .then(() => true)
      .catch(() => false);
    if (!result) return;
    this.listQuery.applyStatus = applyStatus;
    this.caseApplyRecordService.dealApply(this.listQuery).subscribe(
      (data) => {
        if (data.result === "200") {
          Message.success(data.description);
          this.clearSelected();
        } else {
          if (data.description) {
            Message.error(data.description);
          }
        }
        this.close();
      },
      (err) => console.log(err)
    );
  }
  private approvalHistory(row) {
    this.historyData = [];
    const applyNo =
      this.customerDetail && !this.passData.status
        ? this.applyCategoryData.applyNo
        : row.applyNo;
    const params = { applyNo };
    this.caseApplyRecordService
      .queryApplyRecordHistoryList(params)
      .subscribe((data) => {
        this.historyData = Array.isArray(data) ? data : [];
      });
    this.dialog.history = true;
  }

  private handleSimilarityQuery(row) {
    this.similarityDialog = true;
  }

  private addWatermark(base64Image: string): Promise<string> {
    return new Promise((resolve, reject) => {
      const img = new Image();
      img.crossOrigin = "Anonymous"; // 确保跨域图片可以加载
      img.src = base64Image;
      img.onload = () => {
        const canvas = document.createElement("canvas");
        const ctx = canvas.getContext("2d");

        if (!ctx) return reject(new Error("Failed to get canvas context"));

        canvas.width = img.width;
        canvas.height = img.height;

        // 绘制图片
        ctx.drawImage(img, 0, 0);

        // 添加斜体水印
        ctx.font = "bold 24px Microsoft JhengHei";
        ctx.fillStyle = "#ff1414ad";
        ctx.textAlign = "left";
        ctx.textBaseline = "middle";

        const watermarkText = `${
          this.userData.realName + this.userData.handCode
        }-${this.timeFormate()}`;
        const textWidth = ctx.measureText(watermarkText).width;
        const textHeight = 70; // 假设字体高度为30px（根据实际字体大小调整）
        const angle = (-20 * Math.PI) / 180; // 逆时针旋转20度
        const horizontalSpacing = 90;
        const verticalSpacing = 90;

        // 计算水印的起始位置
        const startX = -canvas.width;
        const startY = -canvas.height;
        const endX = canvas.width * 2;
        const endY = canvas.height * 2;

        // 铺满水印
        for (let y = startY; y < endY; y += textHeight + verticalSpacing) {
          for (let x = startX; x < endX; x += textWidth + horizontalSpacing) {
            ctx.save();
            ctx.translate(x + textWidth / 2, y + textHeight / 2);
            ctx.rotate(angle);
            ctx.fillText(watermarkText, -textWidth / 2, -textHeight / 2);
            ctx.restore();
          }
        }

        // 将 Canvas 内容转换回 Base64
        resolve(canvas.toDataURL("image/png"));
      };
      img.onerror = (error) => {
        reject(new Error("Failed to load image"));
      };
    });
  }

  private timeFormate() {
    const date = new Date();
    const Y: any = date.getFullYear();
    const M =
      date.getMonth() + 1 < 10
        ? "0" + (date.getMonth() + 1)
        : date.getMonth() + 1;
    const D = date.getDate() < 10 ? "0" + date.getDate() : date.getDate();
    return Y + M + D;
  }

  private handleImg(row) {
    this.collectionWorkbenchService
      .commonDownloadForBase64({
        fileIdEn: this.stopObj.idEn,
        category: "APPLY_PAUSE_CASE",
      })
      .subscribe((res) => {
        if (typeof res === "number") return;
        const base64Image = res;
        this.addWatermark(base64Image).then((watermarkedImage) => {
          this.previewImg = watermarkedImage;
          // 手动触发图片预览
          this.$nextTick(() => {
            this.previewImageModal.clickHandler();
          });
        });
      });
  }
}
</script>

<style lang="less" scoped>
/*deep*/
.form-name {
  display: inline-block;
  min-width: 33%;
}
/*deep*/
.applicant .el-input {
  width: 100% !important;
}
</style>
<style lang="less">
.component.case-approval-common {
  .data-box > * {
    padding: 0 !important;
  }
  .hideImgDiv{
    visibility: hidden;
  }
}
</style>
