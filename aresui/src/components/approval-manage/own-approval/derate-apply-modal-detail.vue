<template>
  <div class="WorkPhoneOperate">
    <el-dialog
      :title="(isApproval ? '审批' : '查看') + '- 委外减免审批'"
      :visible.sync="Visible"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form
        :model="derateApplyDetail"
        label-width="80px"
        :rules="rules"
        ref="form"
      >
        <el-row>
          <el-col :span="12">
            <el-form-item label="申请号">
              <el-input v-model="derateApplyDetail.applyNo" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批类型">
              <el-input
                v-model="derateApplyDetail.applyCategory"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请人">
              <el-input
                v-model="derateApplyDetail.applyRealName"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="申请时间">
              <el-input
                v-model="derateApplyDetail.applyTime"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="组织机构">
              <el-input
                v-model="derateApplyDetail.applyUserDynamicDeptName"
                disabled
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="20">
            <el-form-item label="申请内容">
              <el-input
                type="textarea"
                v-model="derateApplyDetail.applyContent"
                maxlength="500"
                :rows="8"
                show-word-limit
                disabled
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="附件">
              <div v-for="v in derateApplyDetail.reductionFile">
                <el-button
                  type="text"
                  :key="v.id"
                  @click="handleClickDownload(v.id, v.fileName)"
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
                v-model="derateApplyDetail.approvalOpinion"
                maxlength="200"
                :rows="6"
                show-word-limit
              ></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="20">
            <el-form-item label="审批流程">
              <el-table :data="derateApplyDetail.applyFlows">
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
            <el-button class="cancel-button" @click="Visible = false">
              取消
            </el-button>
          </template>
        </div>
      </el-form>
    </el-dialog>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";
import { DerateApplyModalService } from "~/services/collection-workbench/derate-apply-modal.service";
import { fileDownload } from "~/utils/fileDownload";

@Component
export default class WorkPhoneOperate extends Vue {
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;
  @Dependencies(DerateApplyModalService)
  private derateApplyModalService: DerateApplyModalService;

  @Prop({ type: String, default: "" }) private step;
  @Prop({ type: String, default: "" }) private applyNo;
  @Prop({ type: Boolean, default: false }) private isApproval;
  @Prop({ type: Object, default: () => {} }) private derateApplyDetail;

  @Ref("form") private form;

  private Visible = false;

  private rules = {
    approvalOpinion: [{ required: true, message: "请输入审批意见" }],
  };

  @Watch("Visible") private changeVisible(newVal, oldVal) {
    if (!newVal) {
      this.$emit("refreshData");
      this.form.resetFields();
    }
  }

  private handleClickDownload(id, fileName) {
    this.derateApplyModalService.downloadFile({ id }).subscribe((res) => {
      if (res !== 422 && res !== 500) {
        fileDownload(res, fileName);
      }
    });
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
          approvalOpinion: this.derateApplyDetail.approvalOpinion,
        };
        this.caseApplyRecordService.dealApply(params).subscribe(
          (data) => {
            if (data.result === "200") {
              this.$message.success(data.description);
              this.Visible = false;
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