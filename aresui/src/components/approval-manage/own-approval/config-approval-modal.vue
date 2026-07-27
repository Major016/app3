<template>
  <div class="WorkPhoneOperate">
    <el-dialog
      :title="
        (isApproval ? '审批' : '查看') + `-${workPhoneDetail.applyCategory}`
      "
      :visible.sync="workPhoneVisible"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        :model="workPhoneDetail"
        label-width="80px"
        :rules="rules"
        ref="form"
      >
        <el-row>
          <el-col :span="12">
            <el-form-item label="申请号">
              <el-input v-model="workPhoneDetail.applyNo" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批类型">
              <el-input
                v-model="workPhoneDetail.applyCategory"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请人">
              <el-input
                v-model="workPhoneDetail.applyRealName"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请时间">
              <el-input v-model="workPhoneDetail.applyTime" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="20">
            <el-form-item
              label="申请内容"
              v-if="workPhoneDetail.applyCategory === '资产包封包审批'"
            >
              <el-card class="box-card">
                <el-form-item label-width="100" label="资产包批次号：">
                  <span class="text">{{ workPhoneDetail.batchNo }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="债权主体：">
                  <span class="text">{{ workPhoneDetail.transferSubjectDesc }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="客户数：">
                  <span class="text">{{ workPhoneDetail.customerCount }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="资产笔数：">
                   <span class="text">{{ workPhoneDetail.caseCount }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="资产总额：">
                    <span class="text">{{ workPhoneDetail.totalUnpaidAmt }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="债转本金总额：">
                    <span class="text">{{ workPhoneDetail.totalUnpaidPrincipal }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="注：">
                  <span class="text">{{ workPhoneDetail.remark }}</span>
                </el-form-item>
              </el-card>
            </el-form-item>
             <el-form-item label="申请内容" v-else-if="isMediationLeave">
              <el-card class="box-card">
                <el-form-item label-width="100" label="调解案件总数：">
                  <span class="text">{{ workPhoneDetail.caseCount }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="申请调解总金额：">
                  <span class="text">{{
                    workPhoneDetail.sumAmount !== undefined
                      ? workPhoneDetail.sumAmount + "元"
                      : null
                  }}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解截止时间：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.medExpiryDate : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解留案日期：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.medLeaveDateDesc : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="留案说明：">
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.reason : ""}}</span>
                </el-form-item>
                <el-form-item
                  label-width="100"
                   label="申请留案案件清单："
                ></el-form-item>
                <el-table :data="workPhoneDetail.cases" style="width: 100%">
                  <el-table-column
                    prop="medNo"
                    show-overflow-tooltip
                    label="调解案号"
                  />
                  <el-table-column
                    prop="channelCustNo"
                     width="130"
                    show-overflow-tooltip
                    label="客户唯一标识"
                  />
                  <el-table-column
                    width="95"
                    prop="applyName"
                    show-overflow-tooltip
                    label="申请人名称"
                  />
                  <el-table-column
                    width="95"
                    prop="respondentName"
                    show-overflow-tooltip
                    label="被申请人名称"
                  />
                  <el-table-column
                    width="130"
                    prop="medMoney"
                    show-overflow-tooltip
                    label="申请调解金额"
                  />
                  <el-table-column
                    width="100"
                    prop="medFilingDate"
                    show-overflow-tooltip
                    label="调解立案日期"
                  />
                  <el-table-column
                    prop="medOperatorName"
                    show-overflow-tooltip
                    label="调解员"
                  />
                </el-table>
              </el-card>
            </el-form-item>
              <el-form-item label="申请内容" v-else-if="isMediationConsultRepayment">
              <el-card class="box-card">
                <el-form-item label-width="100" label="调解案号：">
                  <span class="text">{{ workPhoneDetail ? workPhoneDetail.medNo :""}}</span>
                </el-form-item>
                <el-form-item label-width="100" label="客户唯一标识：">
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.channelCustNo : ""}}</span>
                </el-form-item>
                <el-form-item label-width="100" label="调解申请人名称：">
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.applyName : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解被申请人名称：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.respondentName : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解立案日期：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.medFilingDate : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解截止日期：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.medExpiryDate : ""}}</span>
                </el-form-item>
                 <el-form-item label-width="100" label="调解留案日期：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.medLeaveDateDesc : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="协商还款金额(元)：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.consultAmt : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="减免金额(元)：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.exemptionAmt : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="协商还款占本金比例：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.consultAmtProportion : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="协商日期：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.consultDate : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="协商期数：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.consultPeriods : ""}}</span>
                </el-form-item>
                  <el-form-item label-width="100" label="协商还款说明：" >
                  <span class="text">{{workPhoneDetail ? workPhoneDetail.description : ""}}</span>
                </el-form-item>
                <el-form-item
                  label-width="100"
                  label="还款计划："
                ></el-form-item>
                <el-table :data="workPhoneDetail.stageInfos" style="width: 100%">
                  <el-table-column
                    prop="consultPeriods"
                    show-overflow-tooltip
                    width="100"
                    label="期数"
                  />
                  <el-table-column
                    prop="consultRepayDate"
                     width="130"
                    show-overflow-tooltip
                    label="协商应还日"
                  />
                  <el-table-column
                    prop="consultAmt"
                    show-overflow-tooltip
                    label="应还金额"
                  />
                </el-table>
              </el-card>
            </el-form-item>
            <el-form-item label="申请内容" v-else>
              <el-card class="box-card">
                <el-form-item label-width="100" label="调解案件总数：">
                  <span class="text">{{ workPhoneDetail.caseCount }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="申请调解总金额：">
                  <span class="text">{{
                    workPhoneDetail.sumAmount !== undefined
                      ? workPhoneDetail.sumAmount + "元"
                      : null
                  }}</span>
                </el-form-item>
                <el-form-item label-width="100" label="申请调解结果：">
                  <span class="text">{{ workPhoneDetail.medStatusDesc }}</span>
                </el-form-item>
                <el-form-item
                  label-width="100"
                  label="申请结案案件清单："
                ></el-form-item>
                <el-table :data="workPhoneDetail.cases" style="width: 100%">
                  <el-table-column
                    prop="medNo"
                    show-overflow-tooltip
                    label="调解案号"
                  />
                  <el-table-column
                    width="95"
                    prop="applyName"
                    show-overflow-tooltip
                    label="申请人名称"
                  />
                  <el-table-column
                    width="95"
                    prop="respondentName"
                    show-overflow-tooltip
                    label="被申请人名称"
                  />
                  <el-table-column
                    width="130"
                    prop="medMoney"
                    show-overflow-tooltip
                    label="申请调解金额（元）"
                  />
                  <el-table-column
                    width="100"
                    prop="medFilingDateFormat"
                    show-overflow-tooltip
                    label="调解立案日期"
                  />
                  <el-table-column
                    prop="medOperatorName"
                    show-overflow-tooltip
                    label="调解员"
                  />
                </el-table>
              </el-card>
            </el-form-item>
          </el-col>
          <el-col :span="20" v-if="workPhoneDetail.files">
            <el-form-item label="附件">
              <div v-for="(v, i) in workPhoneDetail.files" :key="i">
                <el-button
                  class="files"
                  type="text"
                  @click="handleClickLookImage(v, workPhoneDetail.applyNo)"
                >
                  {{ v.fileName }}
                </el-button>
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="20" v-if="workPhoneDetail.applyDescription">
            <el-form-item label="申请原因">
              <el-input
                type="textarea"
                v-model="workPhoneDetail.applyDescription"
                :rows="2"
                disabled
                autosize
              />
            </el-form-item>
          </el-col>
          <el-col :span="20" v-if="isApproval">
            <el-form-item label="审批意见" prop="approvalOpinion">
              <el-input
                type="textarea"
                v-model="workPhoneDetail.approvalOpinion"
                maxlength="200"
                :rows="6"
                show-word-limit
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="20">
            <el-form-item label="审批流程：">
              <el-table :data="workPhoneDetail.applyFlows">
                <el-table-column prop="step" label="序号" width="50px" />
                <el-table-column
                  prop="roleNames"
                  label="审批角色"
                  show-overflow-tooltip
                >
                  <template slot-scope="{ row }">
                    {{ row.roleNames.join(",") }}
                  </template>
                </el-table-column>
                <el-table-column prop="operatorRealName" label="操作人" />
                <el-table-column
                  prop="updatedAt"
                  label="操作时间"
                  width="120px"
                />
                <el-table-column
                  prop="applyStatus"
                  :formatter="
                    (row) => $filter.dictConvert(row.applyStatus, 'ApplyStatus')
                  "
                  label="审批结果"
                />
                <el-table-column
                  prop="approvalOpinion"
                  label="审批意见"
                  width="140px"
                  show-overflow-tooltip
                />
              </el-table>
            </el-form-item>
          </el-col>
        </el-row>
        <div class="confirm-button">
          <template v-if="isApproval">
            <el-button @click="handleClickSubmit('REJECT')"> 拒绝 </el-button>
            <el-button @click="handleClickSubmit('PASS')"> 同意 </el-button>
          </template>
          <template v-else>
            <el-button class="cancel-button" @click="workPhoneVisible = false">
              取消
            </el-button>
          </template>
        </div>
      </el-form>
    </el-dialog>
    <el-image
      ref="PreviewImageModal"
      class="hideImgDiv"
      :preview-src-list="previewImg === '' ? ['#'] : [previewImg]"
    >
      <div slot="error" class="image-slot"></div>
    </el-image>
    <el-dialog
      v-if="pdfVisiable"
      class="pdfViewModal"
      title=""
      append-to-body
      :visible.sync="pdfVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="pdfVisiable = false"
    >
      <div style="width: 100%" v-loading="!pageCount">
        <PdfView
          v-for="i in pageCount"
          :key="i"
          :page="i"
          :src="previewPdf"
        ></PdfView>
      </div>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import watermark from "~/pages/collection-workbench/case-info-module/user-inform-tab/components/watermark";
import { State } from "vuex-class";
import PdfView from "vue-pdf";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { fileDownload } from "~/utils/fileDownload";

@Component({ components: { PdfView } })
export default class WorkPhoneOperate extends Vue {
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;

  @Prop({ type: String, default: "" }) private step;
  @Prop({ type: String, default: "" }) private applyNo;
  @Prop({ type: Boolean, default: false }) private isApproval;
  @Prop({ type: Object, default: () => {} }) private workPhoneDetail;

  @Ref("form") private form;

  @State private userData;

  private workPhoneVisible = false;

  private previewImg = "";

  private previewPdf: any = null;

  private pageCount = 0;

  private pdfVisiable = false;

  private rules = {
    approvalOpinion: [{ required: true, message: "请输入审批意见" }],
  };

  @Watch("workPhoneVisible") private changeVisible(newVal, oldVal) {
    if (!newVal) {
      this.$emit("refreshData");
      this.form.resetFields();
      document.oncontextmenu = () => {
        return true;
      };
    } else {
      document.oncontextmenu = () => {
        return false;
      };
    }
  }

// 判断当前审批工单是否是调解留案审批
  private get isMediationLeave() {
    return this.workPhoneDetail.applyCategory === '调解留案审批';
  }
// 判断当前审批工单是否是调解协商还款审批
  private get isMediationConsultRepayment() {
    return this.workPhoneDetail.applyCategory === '调解协商还款审批';
  }


  private base64ToArrayBuffer(base64) {
    const binaryString = window.atob(base64);
    const binaryLen = binaryString.length;
    const bytes = new Uint8Array(binaryLen);
    for (let i = 0; i < binaryLen; i++) {
      const ascii = binaryString.charCodeAt(i);
      bytes[i] = ascii;
    }
    return bytes;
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

  private handleClickLookImage(row, applyNo) {
    const type = row?.fileName?.split(".")[1];

    switch (type) {
      case "pdf":
        {
          const Pdfsrc = {
            cMapPacked: true,
            cMapUrl: `https://unpkg.com/pdfjs-dist@2.6.347/cmaps/`,
            standardFontDataUrl: `https://unpkg.com/pdfjs-dist@2.6.347/standard_fonts/`,
            url: `${app.url.server}/api/caseApplyRecord/apply/file/download?fileIdEn=${row.fileIdEn}&applyNo=${applyNo}`,
            httpHeaders: {
              "X-UserToken": StorageService.getItem(
                "userToken",
                StorageService.session
              ),
            },
          };
          this.previewPdf = PdfView.createLoadingTask({
            ...Pdfsrc,
          }); //解决中文乱码问题
          this.previewPdf.promise.then((pdf) => {
            this.pageCount = pdf.numPages;
            this.pdfVisiable = true;
            watermark.set(
              `${
                this.userData.realName + this.userData.handCode
              }-${this.timeFormate()}`,
              { color: "red" }
            );
          });
        }
        break;
      case "zip":
        this.caseApplyRecordService
          .applyFileDownload({ fileIdEn: row.fileIdEn, applyNo })
          .then((res) => {
            fileDownload(res, row.fileName);
          });
        break;
      default:
        this.caseApplyRecordService
          .applyFileDownload({ fileIdEn: row.fileIdEn, applyNo })
          .then((res) => {
            const img = URL.createObjectURL(new Blob([res]));
            this.previewImg = img;
            (this.$refs["PreviewImageModal"] as any).clickHandler();
            watermark.set(
              `${
                this.userData.realName + this.userData.handCode
              }-${this.timeFormate()}`,
              { color: "red" }
            );
          });
        break;
    }
  }

  private handleClickSubmit(applyStatus) {
    this.form.validate((val) => {
      if (val) {
        const params = {
          applys: [
            {
              applyNo: this.applyNo,
              step: this.step,
            },
          ],
          applyStatus,
          approvalOpinion: this.workPhoneDetail.approvalOpinion,
        };
        this.caseApplyRecordService.dealApply(params).subscribe(
          (data) => {
            if (data.result === "200") {
              this.$message.success(data.description);
              this.workPhoneVisible = false;
            } else if (data.description) {
              this.$message.error(data.description);
            }
          },
          (err) => console.log(err)
        );
      }
    });
  }
}
</script>

<style lang="less" scoped>
.text {
  font-size: 12px;
}
.el-button.files {
  padding: 0;
}
.cancel-button {
  background-color: white !important;
  color: #3582fb !important;
  &:hover {
    background-color: #3582fb !important;
    color: white !important;
  }
}
</style>
