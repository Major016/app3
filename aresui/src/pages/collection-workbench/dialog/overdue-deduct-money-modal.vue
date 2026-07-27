<template>
  <el-dialog
    title="扣款确认"
    :visible.sync="deductMoneyVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="deductMoneyVisible = false"
    append-to-body
    width="500px"
    data-area-id="202"
    :data-area-attach-value="deductMoneyModalData.caseNumber"
    :before-close="onBeforeClose"
  >
    <section class="component">
      <el-form
        ref="form"
        size="mini"
        :rules="tenantCode === 'zxxj' ? zxRules : rules"
        :model="deductMoneyForm"
        label-width="110px"
      >
        <el-form-item label="客户号:">
          {{ deductMoneyModalData.caseNumber }}
        </el-form-item>
        <el-form-item label="客户姓名:">
          {{ deductMoneyModalData.customerName }}
        </el-form-item>

        <template>
          <div v-if="tenantCode === 'zxxj'">
            <el-form-item label="外部客户号:">
              {{ deductMoneyModalData.externalCaseNumber }}
            </el-form-item>
            <el-form-item label="还款订单号:" prop="loanNo">
              <el-select
                style="width: 30%"
                v-model="deductMoneyForm.loanNo"
                placeholder="请选择还款订单号"
                clearable
                @change="handleChangeLoanNo"
              >
                <el-option
                  v-for="item in loansOptions"
                  :key="item.loanNo"
                  :label="item.loanNo"
                  :value="item.loanNo"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="扣款银行卡:" prop="cardId">
              <el-select
                style="width: 30%"
                v-model="deductMoneyForm.cardId"
                placeholder="请选择活动区域"
                clearable
              >
                <el-option
                  v-for="item in cardsOptions"
                  :key="item.cardId"
                  :label="`${item.bankName} (${item.cardNo})`"
                  :value="item.cardId"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="扣款类型:" prop="deductType">
              <el-select
                style="width: 30%"
                v-model="deductMoneyForm.deductType"
                placeholder="请选择扣款类型"
                disabled
              >
                <el-option
                  v-for="item in deductTypeOptions"
                  :key="item.label"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="订单扣款金额:" prop="orderDeductAmount">
              <el-input
                :disabled="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
                clearable
                style="width: 30%"
                v-model="deductMoneyForm.orderDeductAmount"
              >
                <i slot="suffix">元</i>
              </el-input>
              <span
                class="scope-price"
                v-if="deductMoneyForm.deductType === 'OVERDUE_DEDUCT'"
              >
                ( 可扣款范围:
                <b class="money">
                  {{ deductMoneyForm.orderDeductAmountMin }}
                </b>
                -
                <b class="money">
                  {{ deductMoneyForm.orderDeductAmountMax }}
                </b>
                元 )
              </span>
            </el-form-item>
          </div>
        </template>

        <template>
          <div v-if="tenantCode !== 'zxxj'">
            <el-form-item label="扣款类型:" prop="deductType">
              <el-select
                style="width: 30%"
                v-model="deductMoneyForm.deductType"
                placeholder="请选择扣款类型"
                @change="handleChangeDeductType"
              >
                <el-option
                  v-for="item in deductType1Options"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="订单扣款金额:" prop="orderDeductAmount">
              <el-input
                clearable
                style="width: 30%"
                v-model="deductMoneyForm.orderDeductAmount"
                :disabled="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
              >
                <i slot="suffix">元</i>
              </el-input>
              <span
                class="scope-price"
                v-if="deductMoneyForm.deductType === 'OVERDUE_DEDUCT'"
              >
                ( 可扣款范围:
                <b class="money">{{
                  deductMoneyModalData.orderDeductAmountMin
                }}</b>
                -
                <b class="money">{{
                  deductMoneyModalData.orderDeductAmountMax
                }}</b>
                元 )
              </span>
            </el-form-item>
            <el-form-item label="账单扣款金额:" prop="billDeductAmount">
              <el-input
                clearable
                style="width: 30%"
                v-model="deductMoneyForm.billDeductAmount"
                :disabled="deductMoneyForm.deductType === 'PAID_OFF_DEDUCT'"
              >
                <i slot="suffix">元</i>
              </el-input>
              <span
                class="scope-price"
                v-if="deductMoneyForm.deductType === 'OVERDUE_DEDUCT'"
              >
                ( 可扣款范围:
                <b class="money">{{
                  deductMoneyModalData.billDeductAmountMin
                }}</b>
                -
                <b class="money">{{
                  deductMoneyModalData.billDeductAmountMax
                }}</b>
                元 )
              </span>
            </el-form-item>
          </div>
        </template>

        <el-form-item label="是否客户要求:" prop="customerRequirement">
          <el-select
            style="width: 30%"
            v-model="deductMoneyForm.customerRequirement"
            placeholder="请选择活动区域"
            clearable
          >
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="deductLimitLeftCount">
        当日该客户剩余人工扣款次数：{{
          deductMoneyModalData.deductLimitLeftCount
        }}
      </div>
      <div class="confirm-button">
        <el-button @click="deductMoneyVisible = false" data-btn-id="204">
          取 消
        </el-button>
        <el-button @click="handleSubmitForm" data-btn-id="203">
          确 定
        </el-button>
      </div>
    </section>
  </el-dialog>
</template>
<script lang="ts">
import { Loading } from "element-ui";
import { Vue, Component, Ref, Watch, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { DeductMoneyInquireService } from "~/services/management-service/deduct-money-inquire-service";
import BigNumber from "bignumber.js";
import { State } from "vuex-class";

const MONEYRLUE = /^(0|[1-9]\d*)(\.\d{1,2})?$/;

export interface DeductMoneyData {
  loans?: [];
  cards?: [];
  caseNumber: string;
  customerName: string;
  orderDeductAmountMin: number | string;
  orderDeductAmountMax: number | string;
  billDeductAmountMin: number | string;
  billDeductAmountMax: number | string;
}

interface FilterItem {
  loanNo: string;
  orderDeductAmountMin: string;
  orderDeductAmountMax: string;
  isDefaultSelect: string;
}

interface ItemLoans {
  loanNo: string;
  orderDeductAmount: string;
}

interface FormItem {
  cardId: string;
  loanNo?: string;
  deductType: string;
  orderDeductAmount: number | string;
  billDeductAmount: number | string;
  customerRequirement?: number | string;
  orderDeductAmountMin: string;
  orderDeductAmountMax: string;
}

@Component
export default class DeductMoneyForm extends Vue {
  @Dependencies(DeductMoneyInquireService)
  private deductMoneyInquireService: DeductMoneyInquireService;

  @Prop({
    type: String,
    default: "",
  })
  private caseInfoUid;

  @Prop({
    type: Object,
    default: () => {},
  })
  private deductMoneyModalData: DeductMoneyData;

  @State private userData: any;

  @Ref("form") private formRef!: HTMLFormElement;

  private deductMoneyVisible = false;
  //定时器
  private interval: any = null;
  private interCount: number = 0;
  private interMaxPollingAttempts: number = 120;
  private interPollingIntervalDuration: number = 1000;
  //  全局loading
  private fullScreenLoading: any = null;

  private deductMoneyForm: FormItem = {
    cardId: "",
    loanNo: "",
    deductType: "",
    orderDeductAmount: "",
    billDeductAmount: "",
    customerRequirement: "NO",
    orderDeductAmountMin: "",
    orderDeductAmountMax: "",
  };

  private deductTypeOptions = [
    {
      label: "逾期扣款",
      value: "OVERDUE_DEDUCT",
    },
    {
      label: "结清扣款",
      value: "PAID_OFF_DEDUCT",
    },
  ];

  private deductType1Options = [];
  private loansOptions = [];
  private cardsOptions = [];
  private options = [
    {
      label: "是",
      value: "YES",
    },
    {
      label: "否",
      value: "NO",
    },
  ];

  private rules = {
    deductType: [
      { required: true, message: "请选择扣款类型", trigger: "change" },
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

  private zxRules = {
    loanNo: [
      { required: true, message: "请选择还款订单号", trigger: "change" },
    ],
    cardId: [
      { required: true, message: "请选择扣款银行卡", trigger: "change" },
    ],
    deductType: [
      { required: true, message: "请选择扣款类型", trigger: "change" },
    ],
    orderDeductAmount: [
      {
        required: true,
        validator: this.zxOrderDeductAmountValidator,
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

  @Watch("deductMoneyVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.formRef.resetFields();
    } else {
      this.deductMoneyInquireService.getConfigDeductType().subscribe((res) => {
        if (Array.isArray(res?.data)) {
          this.deductType1Options = res?.data;
          this.deductMoneyForm.deductType = "OVERDUE_DEDUCT";
        }
      });
    }
  }

  @Watch("deductMoneyModalData", { deep: true }) private changeData(
    newVal,
    oldVal
  ) {
    if (this.tenantCode !== "zxxj") {
      this.deductMoneyForm.orderDeductAmount = newVal.orderDeductAmountMax;
      this.deductMoneyForm.billDeductAmount = newVal.billDeductAmountMax;
    }
    if (newVal) {
      this.loansOptions = newVal.loans;
      this.cardsOptions = newVal.cards;
      this.deductMoneyForm.loanNo = this.getLoanNoKey;

      if (this.tenantCode === "zxxj") {
        const obj: any = this.loansOptions?.find(
          (item: any) => item.loanNo === this.getLoanNoKey
        );
        this.deductMoneyForm.deductType = obj?.deductType
          ? obj?.deductType
          : null;

        if (obj?.deductType === "PAID_OFF_DEDUCT") {
          this.deductMoneyForm.orderDeductAmount = obj?.orderDeductAmountMax
            ? obj?.orderDeductAmountMax
            : null;
        }
      }
    }
  }

  get deductMoney() {
    const x = new BigNumber(this.deductMoneyForm.orderDeductAmount);
    const sum: any = x.plus(this.deductMoneyForm.billDeductAmount);
    return isNaN(sum) ? "0.00" : sum.toFixed(2);
  }

  get money() {
    return (
      !this.deductMoneyForm.orderDeductAmount &&
      this.deductMoneyForm.orderDeductAmount === "" &&
      !this.deductMoneyForm.billDeductAmount &&
      this.deductMoneyForm.billDeductAmount === ""
    );
  }

  get getLoanNoKey() {
    const Item: any = this.loansOptions?.find(
      (item: { isDefaultSelect: string }) => item.isDefaultSelect === "YES"
    );
    this.deductMoneyForm.orderDeductAmountMin = Item?.orderDeductAmountMin;
    this.deductMoneyForm.orderDeductAmountMax = Item?.orderDeductAmountMax;
    return Item?.loanNo;
  }

  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode;
  }

  private handleChangeDeductType(value) {
    this.$emit("manualSingleFrontData", value);
  }

  private getLoanNoKeyInfo(loanNo, arr) {
    const Item: any = arr?.find(
      (item: { loanNo: string }) => item.loanNo === loanNo
    );
    this.deductMoneyForm.orderDeductAmountMin = Item?.orderDeductAmountMin;
    this.deductMoneyForm.orderDeductAmountMax = Item?.orderDeductAmountMax;
    if (this.tenantCode === "zxxj") {
      this.deductMoneyForm.deductType = Item?.deductType
        ? Item?.deductType
        : null;
      if (this.deductMoneyForm.deductType === "PAID_OFF_DEDUCT") {
        this.deductMoneyForm.orderDeductAmount = Item?.orderDeductAmountMax
          ? Item?.orderDeductAmountMax
          : null;
      }
    }
  }

  private trialResult(requestSerial, loanNo) {
    this.deductMoneyInquireService
      .deductManualSingleTrialResult({
        requestSerial,
      })
      .subscribe((res) => {
        if (typeof res === "number") {
          this.clearInter();
        } else if (res?.code !== 10000015) {
          this.clearInter();
          if (Array.isArray(res?.data?.loans)) {
            this.getLoanNoKeyInfo(loanNo, res?.data?.loans);
          }
        }
      });
  }

  private handleChangeLoanNo(loanNo) {
    if (this.tenantCode === "zxxj") {
      this.deductMoneyForm.orderDeductAmount = "";
    }
    if (loanNo) {
      this.fullScreenLoading = Loading.service({
        fullscreen: true,
        lock: true,
        text: "",
      });
      this.deductMoneyInquireService
        .deductManualSingleTrial({ loans: [{ loanNo }], uid: this.caseInfoUid })
        .subscribe((res) => {
          if (res?.code === 200) {
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.trialResult(res?.data?.requestSerial, loanNo);
              this.interCount++;
            }, this.interPollingIntervalDuration);
          } else {
            this.fullScreenLoading?.close();
          }
        });
    } else {
      this.deductMoneyForm.orderDeductAmountMin = "";
      this.deductMoneyForm.orderDeductAmountMax = "";
    }
  }

  private zxOrderDeductAmountValidator(rule, value, callback) {
    if (this.deductMoneyForm.orderDeductAmount && value === "") {
      callback();
    } else if (!MONEYRLUE.test(value)) {
      callback(new Error("请输入保留两位的正数 如:9.99"));
    } else if (
      Number(value) < Number(this.deductMoneyForm.orderDeductAmountMin)
    ) {
      callback(new Error("请输入正确的可扣款范围"));
    } else if (
      Number(value) > Number(this.deductMoneyForm.orderDeductAmountMax)
    ) {
      callback(new Error("请输入正确的可扣款范围"));
    } else {
      callback();
    }
  }

  private orderDeductAmountValidator(rule, value, callback) {
    if (value === "" || value === null) {
      callback(new Error("请输入订单扣款金额"));
    } else if (!MONEYRLUE.test(value)) {
      callback(new Error("请输入保留两位的正数 如:9.99"));
    } else if (Number(value) < this.deductMoneyModalData.orderDeductAmountMin) {
      callback(new Error("请输入正确的可扣款范围"));
    } else if (Number(value) > this.deductMoneyModalData.orderDeductAmountMax) {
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
    } else if (Number(value) < this.deductMoneyModalData.billDeductAmountMin) {
      callback(new Error("请输入正确的可扣款范围"));
    } else if (Number(value) > this.deductMoneyModalData.billDeductAmountMax) {
      callback(new Error("请输入正确的可扣款范围"));
    } else {
      callback();
    }
  }

  private clearInter() {
    clearInterval(this.interval);
    this.interval = null;
    this.interCount = 0;
    this.fullScreenLoading?.close();
  }

  private submitResult(requestSerial) {
    this.deductMoneyInquireService
      .manualSingleFrontResult({
        requestSerial,
      })
      .subscribe((res) => {
        if (typeof res === "number") {
          this.clearInter();
        } else if (res?.code !== 10000015) {
          this.deductMoneyVisible = false;
          this.$message.success("扣款提交成功");
          this.clearInter();
        }
      });
  }

  private requestSubmit() {
    const params: any = {
      ...this.deductMoneyForm,
      loans: [
        {
          loanNo: this.deductMoneyForm.loanNo,
          orderDeductAmount: this.deductMoneyForm.orderDeductAmount,
        },
      ],
    };

    if (this.tenantCode === "zxxj") {
      delete params["billDeductAmount"];
      delete params["loanNo"];
      delete params["orderDeductAmount"];
      delete params["orderDeductAmountMax"];
      delete params["orderDeductAmountMin"];
    } else {
      delete params["loanNo"];
      delete params["loans"];
    }

    this.fullScreenLoading = Loading.service({
      fullscreen: true,
      lock: true,
      text: "",
    });
    this.deductMoneyInquireService
      .manualSingleFront({ ...params, uid: this.caseInfoUid })
      .subscribe((res) => {
        if (res?.code === 200) {
          this.interval = setInterval(() => {
            if (this.interCount >= this.interMaxPollingAttempts) {
              this.$notify.error("系统请求超时，请稍后再试");
              this.clearInter();
              return;
            }
            this.submitResult(res?.data?.requestSerial);
            this.interCount++;
          }, this.interPollingIntervalDuration);
        } else {
          this.fullScreenLoading?.close();
        }
      });
  }

  private submitModalHint() {
    const obj: any = this.cardsOptions?.find(
      (item: any) => item.cardId === this.deductMoneyForm.cardId
    );

    const content =
      this.tenantCode === "zxxj"
        ? `本次扣款订单号为${this.deductMoneyForm.loanNo}， 扣款银行卡为：${obj?.bankName} (${obj?.cardNo})，订单扣款金额为${this.deductMoneyForm.orderDeductAmount}，是否确认提交申请？`
        : `本次扣款金额：${this.deductMoney}元，订单扣款金额：${this.deductMoneyForm.orderDeductAmount}元，账单扣款金额：${this.deductMoneyForm.billDeductAmount}元，是否提交`;

    this.$confirm(content, "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.requestSubmit();
        window.$$TraceSdk?.trace?.({
          label: "确定",
          xAreaId: 206,
          xBtnId: 207,
          xAreaAttachValue: this.deductMoneyModalData.caseNumber,
        });
      })
      .catch((action) => {
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "取消",
            xAreaId: 206,
            xBtnId: 208,
            xAreaAttachValue: this.deductMoneyModalData.caseNumber,
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "关闭icon",
            xAreaId: 206,
            xBtnId: 209,
            xAreaAttachValue: this.deductMoneyModalData.caseNumber,
          });
        }
      });
  }

  private handleSubmitForm() {
    this.formRef.validate((valid) => {
      if (valid) {
        this.submitModalHint();
      }
    });
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 202,
      xBtnId: 205,
      xAreaAttachValue: this.deductMoneyModalData.caseNumber,
    });
  }

  private beforeDestroy() {
    if (this.interval) {
      clearInterval(this.interval);
    }
  }
}
</script>

<style lang="less" scoped>
.scope-price {
  margin-left: 10px;
}
.money {
  color: red;
}
.deductLimitLeftCount {
  text-align: center;
}
</style>
