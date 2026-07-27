<template>
  <el-dialog
    :title="modalTitle === 'edit' ? '更新' : '查看'"
    :visible.sync="addConfigVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    append-to-body
    v-if="addConfigVisible"
    @close="addConfigVisible = false"
    destroy-on-close
    width="1300px"
  >
    <el-form
      :model="tableModalForm"
      v-if="addConfigVisible"
      label-width="180px"
      ref="tableModalFormRef"
      size="small"
    >
      <el-row :gutter="6">
        <el-col :span="8">
          <el-form-item label="客户剩余未还总额(元)：" prop="totalUnpaidAmt">
            <el-input
              v-model="tableModalForm.totalUnpaidAmt"
              disabled
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="6">
        <el-col :span="8">
          <el-form-item label="协商还款金额(元)：" prop="consultAmt">
            <el-input
              placeholder="请输入数字，支持小数后两位"
              v-model="tableModalForm.consultAmt"
              disabled
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="减免金额(元)：" prop="exemptionAmt">
            <el-input
              placeholder="请输入减免金额"
              v-model="tableModalForm.exemptionAmt"
              disabled
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="协商日期：" prop="consultDate">
            <el-date-picker
              v-model.trim="tableModalForm.consultDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="请选择协商日期"
              disabled
            ></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="6">
        <el-col :span="8">
          <el-form-item
            label="协商还款金额占本金比例："
            prop="consultAmtProportion"
          >
            <el-input
              v-model="tableModalForm.consultAmtProportion"
              disabled
              placeholder="请输入协商还款金额占本金比例"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="协商期数：" prop="consultPeriods">
            <el-input
              placeholder="请输入1-48的期数"
              disabled
              v-model="tableModalForm.consultPeriods"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="首期还款日：" prop="firstRepayDate">
            <el-date-picker
              v-model.trim="tableModalForm.firstRepayDate"
              type="date"
              value-format="yyyy-MM-dd"
              disabled
              placeholder="请选择首期还款日"
            ></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="6">
        <el-col :span="24">
          <el-form-item label="协商还款说明：" prop="description">
            <el-input
              type="textarea"
              :rows="2"
              placeholder="请输入协商还款说明"
              v-model="tableModalForm.description"
              maxlength="500"
              disabled
              show-word-limit
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row
        :gutter="6"
        v-if="tableData && tableData.length > 0"
        style="margin-top: 20px"
      >
        <el-col :span="24">
          <el-table :data="tableData" style="width: 100%" border>
            <el-table-column
              prop="consultPeriods"
              label="期数"
              width="180"
              align="center"
            ></el-table-column>
            <el-table-column
              prop="consultRepayDate"
              label="协商应还日"
              width="220"
              align="center"
            >
            </el-table-column>
            <el-table-column
              prop="consultAmt"
              label="应还金额(元)"
              align="center"
            >
            </el-table-column>
            <el-table-column
              prop="repayStatusDesc"
              label="状态"
              align="center"
              v-if="modalTitle === 'view'"
            >
            </el-table-column>
            <el-table-column
              prop="repayStatus"
              label="状态"
              align="center"
              v-else
            >
              <template slot-scope="scope">
                <el-select placeholder="请选择" v-model="scope.row.repayStatus">
                  <el-option
                    :key="index"
                    :label="name"
                    :value="code"
                    v-for="{ index, name, code } in paymentStatuOptions"
                  ></el-option>
                </el-select>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
      </el-row>
    </el-form>

    <div class="operate-buttons" style="text-align: center">
      <el-button size="small" @click="addConfigVisible = false" class="bgf">
        取消
      </el-button>
      <el-button
        v-if="modalTitle !== 'view'"
        size="small"
        @click="handleModalConfirm"
        >保存</el-button
      >
    </div>
  </el-dialog>
</template>


<script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";

@Component
export default class AddConfigModal extends Vue {
  @Prop({ default: "" }) private modalTitle;

  @Prop({
    default: () => {},
  })
  private addConfigDetail;

  @Ref("tableModalFormRef") private tableModalFormRef!: HTMLFormElement;

  private tableModalForm = {
    totalUnpaidAmt: "",
    consultAmt: "",
    exemptionAmt: "",
    consultDate: "",
    consultPeriods: "",
    consultAmtProportion: "",
    firstRepayDate: "",
    id: "",
    description: "",
  };

  private tableData: any = [];

  // 还款状态:UNDER_APPROVAL-审批中,APPROVAL_REJECTION-审批拒绝,REPAYMENT_IN_PROGRESS-还款中,SETTLED-已结清
  private paymentStatuOptions = [
    {
      name: "还款中",
      code: "REPAYMENT_IN_PROGRESS",
    },
    {
      name: "已结清",
      code: "SETTLED",
    },
  ];
  private addConfigVisible = false;

  @Watch("addConfigVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.tableModalFormRef.resetFields();
      this.tableModalForm = {
        totalUnpaidAmt: "",
        consultAmt: "",
        exemptionAmt: "",
        consultDate: "",
        consultPeriods: "",
        consultAmtProportion: "",
        firstRepayDate: "",
        id: "",
        description: "",
      };
    }
  }

  @Watch("addConfigDetail", { immediate: true }) private detailChange(
    newVal,
    oldVal
  ) {
    console.info("newVal", newVal);
    if (newVal) {
      this.tableModalForm = {
        ...this.addConfigDetail,
        description: this.addConfigDetail?.description || " ",
      };
      this.tableData = this.addConfigDetail?.stageInfos || [];
    }
  }

  private handleModalConfirm() {
    if (!this.tableData?.every((item) => item?.repayStatus)) {
      this.$message.error("请选择状态");
      return;
    }
    const reqData = {
      id: this.tableModalForm?.id,
      stageInfos: this.tableData?.map((item) => {
        return { detailId: item.detailId, repayStatus: item.repayStatus };
      }),
    };
    this.$emit("handleModalConfirm", reqData);
  }
}
</script>

<style lang="less" scoped>
.required {
  color: red;
  margin-left: 4px;
}
</style>
