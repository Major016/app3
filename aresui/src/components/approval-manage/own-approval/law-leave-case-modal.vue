<template>
  <div class="WorkPhoneOperate">
    <el-dialog
      :title="(isApproval ? '审批' : '查看') + `-${modalTitle}`"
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
            <el-form-item label="申请内容">
              <div style="display: flex; align-items: center">
                <el-input
                  type="textarea"
                  v-model="workPhoneDetail.applyContent"
                  :rows="5"
                  maxlength="500"
                  show-word-limit
                  disabled
                  autosize
                />
                <i
                  class="el-icon-view"
                  :style="{ margin: '0 6px 0 6px' }"
                  v-if="
                    isView &&
                    workPhoneDetail.applyCategory === '新增联系人审批' &&
                    approvalTab === 'waitApproval'
                  "
                  @click="handleClickPreView"
                ></i>
                <a
                  @click="handleClickClose"
                  :style="{ margin: '0 6px 0 6px' }"
                  v-if="
                    !isView &&
                    workPhoneDetail.applyCategory === '新增联系人审批' &&
                    approvalTab === 'waitApproval'
                  "
                >
                  <svg-icon iconName="eye-slash" />
                </a>
              </div>
            </el-form-item>
          </el-col>
          <el-col
            :span="20"
            v-if="workPhoneDetail.applyCategory === '协商还款申请审批'"
          >
            <el-form-item label="附件">
              <div v-for="(v, i) in workPhoneDetail.data.attachments" :key="i">
                <el-button type="text" @click="handleClickDownload(v)">
                  {{ v.fileName }}
                </el-button>
              </div>
            </el-form-item>
          </el-col>
          <el-col
            :span="20"
            v-if="
              workPhoneDetail.applyCategory === '法诉补充证据上传审批' &&
              workPhoneDetail.data.file
            "
          >
            <el-form-item label="附件">
              <el-button
                type="text"
                @click="handleClickDownload(workPhoneDetail.data.file)"
              >
                {{ workPhoneDetail.data.file.fileName }}
              </el-button>
            </el-form-item>
          </el-col>
          <el-col
            :span="20"
            v-if="workPhoneDetail.applyCategory === '新增联系人审批'"
          >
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
          <el-col
            :span="20"
            v-if="
              workPhoneDetail.applyCategory === '新增联系人审批' &&
              workPhoneDetail.files
            "
          >
            <el-form-item label="附件">
              <div v-for="(v, i) in workPhoneDetail.files" :key="i">
                <el-button
                  type="text"
                  @click="
                    handleClickLookImage(v.fileIdEn, workPhoneDetail.applyNo)
                  "
                >
                  {{ v.fileName }}
                </el-button>
              </div>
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
      <el-image
        ref="PreviewImageModal"
        class="hideImgDiv"
        :preview-src-list="previewImg === '' ? ['#'] : [previewImg]"
      >
        <div slot="error" class="image-slot"></div>
      </el-image>
    </el-dialog>
  </div>
</template>
    <script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import { fileDownload } from "~/utils/fileDownload";
import watermark from "~/pages/collection-workbench/case-info-module/user-inform-tab/components/watermark";
import { State } from "vuex-class";

@Component
export default class WorkPhoneOperate extends Vue {
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;

  @Prop({ type: String, default: "" }) private approvalTab;
  @Prop({ type: String, default: "" }) private step;
  @Prop({ type: String, default: "" }) private applyNo;
  @Prop({ type: Boolean, default: false }) private isApproval;
  @Prop({ type: Object, default: () => {} }) private workPhoneDetail;
  @Prop({ type: Object, default: () => {} }) private detailContent;

  @State private userData;

  @Ref("form") private form;

  private workPhoneVisible = false;
  private modalTitle = "";
  private isView = true;

  private rules = {
    approvalOpinion: [{ required: true, message: "请输入审批意见" }],
  };

  private previewImg = "";

  @Watch("workPhoneVisible") private changeVisible(newVal, oldVal) {
    if (!newVal) {
      this.$emit("refreshData");
      this.form.resetFields();
      this.isView = true;
      if (this.workPhoneDetail.applyCategory === "新增联系人审批") {
        document.oncontextmenu = () => {
          return true;
        };
      }
    } else {
      if (this.workPhoneDetail.applyCategory === "新增联系人审批") {
        document.oncontextmenu = () => {
          return false;
        };
      }
    }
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

  private handleClickLookImage(fileIdEn, applyNo) {
    this.caseApplyRecordService
      .applyFileDownload({ fileIdEn, applyNo })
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
  }

  private handleClickPreView() {
    this.caseApplyRecordService
      .sensitiveDataGet({ applyNo: this.workPhoneDetail.applyNo })
      .then((res) => {
        this.isView = !this.isView;
        this.$emit("handleClickViewData", res);
      });
  }

  private handleClickClose() {
    this.isView = !this.isView;
    this.$emit("handleClickViewData", "onlook");
  }

  private handleClickDownload(v) {
    const res = this.base64ToArrayBuffer(v.fileBase64);
    fileDownload(res, v.fileName);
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
.cancel-button {
  background-color: white !important;
  color: #3582fb !important;
  &:hover {
    background-color: #3582fb !important;
    color: white !important;
  }
}
</style>