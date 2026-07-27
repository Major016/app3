<template>
  <div>
    <div
      class="manual-payment-deduction-wrapper"
      @click="handleOpenDialog"
      v-if="!workspace.paymenDeductionDialog.visible"
      v-show="showDeduction()"
    >
      <div class="manual-left-expand">
        <svg-icon iconSize="16" iconName="left-expand" />
      </div>
    </div>
    <el-dialog
      class="manual_payment_dialog"
      v-dialogDragPayment
      width="410px"
      :visible.sync="workspace.paymenDeductionDialog.visible"
      :modal="false"
      append-to-body
      :show-close="false"
      title="人工扣款面板"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="manual-right-expand" @click="handleModalClose">
        <svg-icon iconSize="16" iconName="right-expand" />
      </div>
      <section class="component">
        <el-form
          :model="deductMoneyForm"
          :rules="rules"
          ref="deductForm"
          label-width="110px"
        >
          <el-form-item label="扣款类型：" prop="deductType">
            <el-radio-group
              v-model="deductMoneyForm.deductType"
              @change="groupChange"
            >
              <el-radio
                v-for="(item, index) of deductTypeOptions"
                :key="index"
                :label="item.value"
                >{{ item.label }}</el-radio
              >
            </el-radio-group>
          </el-form-item>
          <el-row>
            <el-col :span="16">
              <el-form-item label="客户号：" prop="caseNumber">
                <el-input
                  v-model.trim="deductMoneyForm.caseNumber"
                  ref="caseNumberInput"
                ></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-button
                :loading="btnLoading"
                @click="startEstimate"
                data-btn-id="530"
              >
                试算
              </el-button>
            </el-col>
          </el-row>
          <el-form-item label="客户姓名：">
            {{ deductMoneyModalData.customerName }}
          </el-form-item>
          <el-form-item label="订单扣款金额:" prop="orderDeductAmount">
            <el-input
              :disabled="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
              clearable
              v-model="deductMoneyForm.orderDeductAmount"
            >
              <i slot="suffix">元</i>
            </el-input>
            <span
              class="scope-price"
              v-if="deductMoneyForm.deductType === 'OVERDUE_DEDUCT'"
            >
              可扣款范围:
              <b class="money">
                {{ deductMoneyModalData.orderDeductAmountMin }}
              </b>
              -
              <b class="money">
                {{ deductMoneyModalData.orderDeductAmountMax }}
              </b>
              元
            </span>
            <span
              class="scope-price"
              v-else-if="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
            >
              可扣款范围:
              <b class="money">{{
                deductMoneyModalData.orderDeductAmountMin
              }}</b>
              元
            </span>
          </el-form-item>
          <el-form-item label="账单扣款金额:" prop="billDeductAmount">
            <el-input
              clearable
              v-model="deductMoneyForm.billDeductAmount"
              :disabled="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
            >
              <i slot="suffix">元</i>
            </el-input>
            <span
              class="scope-price"
              v-if="deductMoneyForm.deductType === 'OVERDUE_DEDUCT'"
            >
              可扣款范围:
              <b class="money">{{
                deductMoneyModalData.billDeductAmountMin
              }}</b>
              -
              <b class="money">{{
                deductMoneyModalData.billDeductAmountMax
              }}</b>
              元
            </span>
            <span
              class="scope-price"
              v-else-if="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
            >
              可扣款范围:
              <b class="money">{{
                deductMoneyModalData.billDeductAmountMin
              }}</b>
              元
            </span>
          </el-form-item>
          <el-form-item label="是否客户要求:" prop="customerRequirement">
            <el-radio-group v-model="deductMoneyForm.customerRequirement">
              <el-radio
                v-for="(item, index) of options"
                :key="index"
                :label="item.value"
                :disabled="true"
                >{{ item.label }}</el-radio
              >
            </el-radio-group>
          </el-form-item>
        </el-form>
        <div class="deductLimitLeftCount">
          当日该客户剩余扣款次数：{{
            deductMoneyModalData.deductLimitLeftCount
          }}
        </div>
        <div class="confirm-button">
          <el-button
            :loading="btnLoading"
            @click="handleSubmitForm"
            data-btn-id="558"
            :disabled="deductMoneyModalData.deductLimitLeftCount <= 0"
          >
            扣款
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Form, Message } from "element-ui";
import { State, namespace } from "vuex-class";
import { Dependencies } from "~/core/decorator";
import { Watch, Ref } from "vue-property-decorator";
import { DeductMoneyInquireService } from "~/services/management-service/deduct-money-inquire-service";
import {
  DEDUCT_TYPE_OPTIONS,
  YES_OR_NO_OPTIONS,
  MONEYRLUE,
} from "./enum.config";
const workspaceModule = namespace("workspace");

@Component({})
export default class ManualPaymentDeduction extends Vue {
  @Dependencies(DeductMoneyInquireService)
  private deductMoneyInquireService: DeductMoneyInquireService;

  @workspaceModule.Mutation private updatePaymenDeductionDialog;

  @State((state) => state.workspace) private workspace;
  @workspaceModule.State private workbenchPayment;

  @Ref("caseNumberInput") private readonly caseNumberInput!: HTMLInputElement;

  private options = YES_OR_NO_OPTIONS;
  private deductTypeOptions = [];

  //定时器
  private interval: any = null;
  private interCount: number = 0;
  private interMaxPollingAttempts: number = 120;
  private interPollingIntervalDuration: number = 1000;

  private deductMoneyForm = {
    caseNumber: "",
    deductType: "OVERDUE_DEDUCT",
    orderDeductAmount: "",
    billDeductAmount: "",
    customerRequirement: "NO",
  };

  private deductMoneyModalData = {
    orderDeductAmountMin: 0,
    orderDeductAmountMax: 0,
    billDeductAmountMin: 0,
    billDeductAmountMax: 0,
    deductLimitLeftCount: 0,
    customerName: "",
  };

  private btnLoading = false;
  private rules = {
    deductType: [
      { required: true, message: "请选择扣款类型", trigger: "change" },
    ],
    caseNumber: [
      { required: true, message: "请选择客户号", trigger: "change" },
    ],
    orderDeductAmount: [
      {
        required: true,
        validator: this.orderDeductAmountValidator,
        trigger: "change",
      },
    ],
    billDeductAmount: [
      {
        required: true,
        validator: this.billDeductAmountValidator,
        trigger: "change",
      },
    ],
    customerRequirement: [
      {
        required: true,
        message: "请选择是否客户要求",
        trigger: "change",
      },
    ],
  };

  private getDefaultDeductType() {
    const vm = new Vue();
    let defaultDeductType = "";
    const controlResource = vm.$store.state.controlResource || [];
    const list: any = [];
    if (controlResource.findIndex((x) => x.id === 1044) > -1) {
      // 逾期扣款
      defaultDeductType = "OVERDUE_DEDUCT";
      list.push(DEDUCT_TYPE_OPTIONS[0]);
    }

    if (controlResource.findIndex((x) => x.id === 1045) > -1) {
      // 结清扣款
      list.push(DEDUCT_TYPE_OPTIONS[1]);
      if (list.length === 1) {
        defaultDeductType = "PAID_OFF_DEDUCT";
      }
    }
    return { defaultDeductType, list };
  }

  private created() {
    const { defaultDeductType, list } = this.getDefaultDeductType();
    this.deductTypeOptions = list;
    this.deductMoneyForm.deductType = defaultDeductType;
    this.updatePaymenDeductionDialog({ visible: false });
  }

  private handleOpenDialog() {
    window.$$TraceSdk?.trace?.({ label: "人工扣款面板展开", xBtnId: "556" });
    this.updatePaymenDeductionDialog({ visible: true });
  }

  private showDeduction() {
    const vm = new Vue();
    const menuResource = vm.$store.state.menuResource || [];
    return menuResource.findIndex((x) => x.id === 1043) > -1;
  }

  private handleModalClose() {
    window.$$TraceSdk?.trace?.({ label: "人工扣款面板收起", xBtnId: "557" });
    this.updatePaymenDeductionDialog({ visible: false });
       if(this.interval){
        this.clearInter()
       }
  }

  @Watch("workspace.paymenDeductionDialog.visible", { deep: true })
  private onDialogVisibleChange(visible: boolean) {
    if (visible) {
      this.$nextTick(() => {
        this.caseNumberInput.focus();
      });
    }
  }

  @Watch("workbenchPayment", { deep: true }) private needCalcChanged(newValue) {
    if (newValue) {
      this.updatePaymenDeductionDialog({ visible: true });
      this.deductMoneyForm.caseNumber = newValue.caseNumber;
      this.startEstimate();
    }
  }

  private handleSubmitForm() {
    window.$$TraceSdk?.trace?.({ label: "扣款", xBtnId: "558" });
    if (this.btnLoading) {
      return;
    }
    const deductForm: any = this.$refs["deductForm"];
    deductForm.validate((valid) => {
      if (valid) {
        this.btnLoading = true;
        this.deductMoneyInquireService
          .manualSingleFront({ ...this.deductMoneyForm })
          .subscribe((res) => {
            if (res?.code === 200) {
              this.interval = setInterval(() => {
                if (this.interCount >= this.interMaxPollingAttempts) {
                  this.$notify.error("系统请求超时，请稍后再试");
                  this.clearInter();
                  return;
                }
                this.handleSubmitResult(res?.data?.requestSerial);
                this.interCount++;
              }, this.interPollingIntervalDuration);
            } else {
              this.btnLoading = false;
            }
          });
      }
    });
  }

  private handleSubmitResult(requestSerial) {
    this.deductMoneyInquireService
      .manualSingleFrontResult({ requestSerial })
      .subscribe((res) => {
        if (typeof res === "number") {
          this.clearInter();
        } else if (res?.code !== 10000015) {
          Message.success("扣款成功！");
          this.clearInter();
          this.deductMoneyModalData = {
            orderDeductAmountMin: 0,
            orderDeductAmountMax: 0,
            billDeductAmountMin: 0,
            billDeductAmountMax: 0,
            deductLimitLeftCount: 0,
            customerName: "",
          };
          const { defaultDeductType } = this.getDefaultDeductType();
          this.deductMoneyForm = {
            caseNumber: "",
            deductType: defaultDeductType,
            orderDeductAmount: "",
            billDeductAmount: "",
            customerRequirement: "NO",
          };
        }
      });
  }

  private groupChange(val) {
    if (val && this.deductMoneyForm.caseNumber) {
      this.startEstimate();
    }
  }

  private clearInter() {
    clearInterval(this.interval);
    this.interval = null;
    this.interCount = 0;
    this.btnLoading = false;
  }

  private startEstimate() {
    window.$$TraceSdk?.trace?.({ label: "试算", xBtnId: "530" });
    if (this.btnLoading) {
      return;
    }
    if (this.deductMoneyForm.caseNumber) {
      const { caseNumber, deductType } = this.deductMoneyForm;
      if (!deductType) {
        Message.error("请输入选择扣款类型！");
        return;
      }
      this.btnLoading = true;
      this.deductMoneyInquireService
        .manualPaymentFrontData({ caseNumber, deductType })
        .subscribe((res) => {
          if (res?.code === 200) {
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.handleEstimate(res?.data?.requestSerial);
              this.interCount++;
            }, this.interPollingIntervalDuration);
          } else {
            this.btnLoading = false;
          }
        });
    } else {
      Message.error("请输入客户号！");
    }
  }

  private handleEstimate(requestSerial) {
    this.deductMoneyInquireService
      .manualFrontResultData({ requestSerial })
      .subscribe((res) => {
        if (typeof res === "number") {
          // 接口抛错，异常了
          this.deductMoneyModalData = {
            orderDeductAmountMin: 0,
            orderDeductAmountMax: 0,
            billDeductAmountMin: 0,
            billDeductAmountMax: 0,
            deductLimitLeftCount: 0,
            customerName: "",
          };
          this.deductMoneyForm = {
            ...this.deductMoneyForm,
            orderDeductAmount: "",
            billDeductAmount: "",
            customerRequirement: "NO",
          };
          this.clearInter();
        } else if (res?.code !== 10000015) {
          const { data } = res;
          this.deductMoneyModalData = data;
          this.deductMoneyForm.orderDeductAmount =
            data.orderDeductAmountMin || 0;
          this.deductMoneyForm.billDeductAmount = data.billDeductAmountMin || 0;
          this.clearInter();
        }
      });
  }

  private orderDeductAmountValidator(rule, value, callback) {
    if (value === "" || value === null) {
      callback(new Error("请输入订单扣款金额"));
    } else if (!MONEYRLUE.test(value)) {
      callback(new Error("请输入保留两位的正数 如:9.99"));
    } else if (
      Number(value) < this.deductMoneyModalData?.orderDeductAmountMin
    ) {
      callback(new Error("请输入正确的可扣款范围"));
    } else if (
      Number(value) > this.deductMoneyModalData?.orderDeductAmountMax
    ) {
      callback(new Error("请输入正确的可扣款范围"));
    } else {
      callback();
    }
  }

  private billDeductAmountValidator(rule, value, callback) {
    if (value === "" || value === null) {
      callback(new Error("请输入账单扣款金额"));
    } else if (!MONEYRLUE.test(value)) {
      callback(new Error("请输入保留两位的正数 如:9.99"));
    } else if (Number(value) < this.deductMoneyModalData?.billDeductAmountMin) {
      callback(new Error("请输入正确的可扣款范围"));
    } else if (Number(value) > this.deductMoneyModalData?.billDeductAmountMax) {
      callback(new Error("请输入正确的可扣款范围"));
    } else {
      callback();
    }
  }

  private beforeDestroy() {
    if(this.interval){
       clearInterval(this.interval);
    }
  }

}
</script>
<style lang="less">
.manual_payment_dialog {
  pointer-events: none;
  .component.data-box {
    padding: 0 !important;
  }
  .el-dialog {
    pointer-events: auto;
    box-shadow: -5px 0 15px rgba(50, 50, 50, 0.15),
      5px 0 15px rgba(50, 50, 50, 0.15), 0 -5px 15px rgba(50, 50, 50, 0.15),
      0 5px 15px rgba(50, 50, 50, 0.15);
    border-radius: 10px;
  }
  .el-dialog__headerbtn {
    width: 20px;
    height: 20px;
    border: 1px solid #909399;
    border-radius: 50%;
    right: 5px;
    top: 6px;
    margin-bottom: 16px;
  }
  .el-dialog__body {
    padding: 0;
    .el-form-item {
      margin-bottom: 10px;
      .el-input {
        width: 120px !important;
        .el-input__inner {
          height: 22px;
          line-height: 22px;
        }
      }
      .el-form-item__error {
        padding-top: 0px;
      }
    }
  }
  .el-dialog__footer {
    padding: 0 6px 6px;
  }
  .dialog-footer {
    margin: 0;
  }
  .el-table__body {
    .el-table__row.current-row td {
      color: #3582fb !important;
      font-weight: bolder;
    }
  }
}
</style>

<style lang="less" scoped>
.scope-price {
  font-size: 12px;
}
.manual-payment-deduction-wrapper {
  position: fixed;
  z-index: 999;
  right: 0;
  width: 18px;
  height: 100px;
  cursor: pointer;
  top: 70%;
  background-color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;

  /* 添加左边灰色阴影 */
  box-shadow: -5px 0 10px rgba(50, 50, 50, 0.3);
  /* 设置左边圆角 */
  border-top-left-radius: 10px;
  border-bottom-left-radius: 10px;
}
.money {
  color: red;
}
.manual-right-expand {
  position: absolute;
  left: -18px;
  top: 50%;
  background-color: #fff;
  height: 100px;
  width: 18px;
  cursor: pointer;
  z-index: 999;
  /* 添加左边灰色阴影 */
  box-shadow: -5px 0 10px rgba(50, 50, 50, 0.3);
  /* 设置左边圆角 */
  border-top-left-radius: 10px;
  border-bottom-left-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.deductLimitLeftCount {
  text-align: center;
}
.component {
  padding-bottom: 10px;
}
</style>


