<!-- 新增协商还款 -->
<template>
  <section class="component" v-loading="loading">
    <el-form
      :model="fromData"
      :rules="rules"
      label-width="160px"
      ref="form"
      size="small"
    >
      <el-row :gutter="6">
        <el-col :span="12">
          <el-form-item label="客户剩余未还总额(元)：" prop="totalUnpaidAmt">
            <el-input v-model="fromData.totalUnpaidAmt" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="8">
        <el-col :span="8">
          <el-form-item label="协商还款金额(元)：" prop="consultAmt">
            <el-input
              placeholder="请输入数字，支持小数后两位"
              v-model="fromData.consultAmt"
              @blur="handleConsultTotalAmtBlur"
              :disabled="dialogObj.type !== 'add'"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="减免金额(元)：" prop="exemptionAmt">
            <el-input
              placeholder="请输入减免金额"
              v-model="fromData.exemptionAmt"
              disabled
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="协商日期：" prop="consultDate">
            <el-date-picker
              v-model.trim="fromData.consultDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="请选择协商日期"
              :disabled="dialogObj.type !== 'add'"
              :picker-options="$common.datePickDisabledNoFuture()"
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
              v-model="fromData.consultAmtProportion"
              disabled
              placeholder="请输入协商还款金额占本金比例"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="协商期数：" prop="consultPeriods">
            <el-input
              placeholder="请输入1-48的期数"
              v-model="fromData.consultPeriods"
              :disabled="dialogObj.type !== 'add'"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="首期还款日：" prop="firstRepayDate">
            <el-date-picker
              v-model.trim="fromData.firstRepayDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="请选择首期还款日"
              :disabled="dialogObj.type !== 'add'"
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
              v-model="fromData.description"
              maxlength="500"
              :disabled="dialogObj.type !== 'add'"
              show-word-limit
            />
          </el-form-item>
        </el-col>
      </el-row>
      <div style="text-align: right" v-if="dialogObj.type === 'add'">
        <span
          class="show-try"
          v-if="
            showTry &&
            (fromData.consultAmt !== calcFormData.consultTotalAmtBefore ||
              fromData.consultPeriods !== calcFormData.consultPeriodsBefore ||
              fromData.firstRepayDate !== calcFormData.firstRepayDateBefore)
          "
          >请重新试算</span
        >
        <el-button @click="calculate" data-btn-id="607"> 试算</el-button>
      </div>
      <el-row :gutter="6" style="margin-top: 20px">
        <el-col :span="24">
          <el-table
            :data="tableData"
            style="width: 100%"
            border
            v-if="tableData.length > 0 && dialogObj.type === 'add'"
          >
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
              <template slot="header">
                <span class="required">*</span>
                <span>协商应还日</span>
              </template>
              <template slot-scope="scope">
                <el-date-picker
                  v-model="scope.row.consultRepayDate"
                  type="date"
                  value-format="yyyy-MM-dd"
                  placeholder="请选择日期"
                  style="width: 100%"
                ></el-date-picker>
              </template>
            </el-table-column>
            <el-table-column
              prop="consultAmt"
              label="应还金额(元)"
              align="center"
            >
              <template slot="header">
                <span class="required">*</span>
                <span>应还金额(元)</span>
              </template>
              <template slot-scope="scope">
                <el-input
                  v-model="scope.row.consultAmt"
                  placeholder="请输入金额"
                  @blur="handleAmountBlur(scope.row)"
                ></el-input>
              </template>
            </el-table-column>
          </el-table>
          <el-table
            :data="tableData"
            style="width: 100%"
            border
            v-else-if="tableData.length > 0 && dialogObj.type === 'view'"
          >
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
            <el-table-column prop="repayStatusDesc" label="状态" align="center">
            </el-table-column>
          </el-table>
          <el-table
            :data="tableData"
            style="width: 100%"
            border
            v-else-if="tableData.length > 0 && dialogObj.type === 'edit'"
          >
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
            <el-table-column prop="repayStatus" label="状态" align="center">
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
      <div style="color: red" class="error-txt" v-if="isNotEqualSum">
        应还金额总和不等于协商还款金额
      </div>
    </el-form>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" data-btn-id="605">取消</el-button>
      <el-button
        @click="save"
        data-btn-id="606"
        v-if="dialogObj.type !== 'view'"
        >提交</el-button
      >
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { Notification } from "element-ui";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import BigNumber from "bignumber.js";

@Component({
  components: {},
})
export default class AddDebtRepayment extends Vue {
  @Dependencies(MedCaseInfoSpaceService)
  private medCaseInfoSpaceService: MedCaseInfoSpaceService;
  @Prop() private dialogObj;
  @Prop() private permissionTextUrl;
  @Prop() private caseNumber;

  private loading = false;
  private showTry = false;
  private consultFirstPayDateNumLimit = "";
  private inputTableSum: any = undefined;
  private isNotEqualSumValue = false;

  private fromData: any = {
    totalUnpaidAmt: "",
    consultAmt: "",
    exemptionAmt: "",
    consultDate: "",
    consultPeriods: "",
    consultAmtProportion: "",
    firstRepayDate: "",
    description: "",
  };

  private calcFormData = {
    consultTotalAmtBefore: "",
    consultPeriodsBefore: "",
    firstRepayDateBefore: "",
  };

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

  private tableData: any = [];

  private rules = {
    consultAmt: [
      { required: true, message: "请输入协商还款金额", trigger: "blur" },
      { validator: this.validateAmount, trigger: "blur" },
    ],
    consultDate: [
      { required: true, message: "请选择协商日期", trigger: "blur" },
    ],
    consultPeriods: [
      { required: true, message: "请输入协商期数", trigger: "blur" },
      { validator: this.validatePeriods, trigger: "blur" },
    ],
    firstRepayDate: [
      { required: true, message: "请选择首期还款日", trigger: "blur" },
    ],
  };

  private mounted() {
    if (this.dialogObj?.id) {
      this.medCaseInfoSpaceService
        .medCommon(
          {
            id: this.dialogObj?.id,
          },
          `${this.permissionTextUrl}consult/repayment/get`
        )
        .subscribe((res) => {
          if (typeof res !== "number") {
            const { stageInfos, consultAmtProportion, description } =
              res?.data || {};

            this.fromData = {
              ...res?.data,
              description: description || " ",
            };
            this.tableData = stageInfos || [];
          }
        });
    } else {
      this.fromData.totalUnpaidAmt = this.dialogObj?.totalUnpaidAmt;
    }
  }

  private onAmountsChanged() {
    if (!this.inputTableSum || !this.fromData.consultAmt) {
      this.isNotEqualSumValue = false;
      return;
    }
    try {
      const tableSum = new BigNumber(this.inputTableSum.toString());
      const consultTotal = new BigNumber(this.fromData.consultAmt.toString());
      this.isNotEqualSumValue = !tableSum.eq(consultTotal);
    } catch (error) {
      this.isNotEqualSumValue = false;
    }
  }

  get isNotEqualSum() {
    return this.isNotEqualSumValue;
  }

  private validateAmount(rule: any, value: string, callback: any) {
    if (!value) {
      callback(new Error("请输入内容"));
      return;
    }
    // 正则表达式验证：支持整数或最多两位小数
    const reg = /^(\d+)(\.\d{1,2})?$/;
    if (!reg.test(value)) {
      callback(new Error("请输入≥0正数，支持小数点后两位"));
    } else {
      callback();
    }
  }

  private validateTableData() {
    for (let i = 0; i < this?.tableData?.length; i++) {
      const row = this.tableData[i];
      const value = row?.consultAmt;

      // 检查是否为空
      if (value === "" || value === null || value === undefined) {
        return {
          valid: false,
          message: `第${i + 1}期应还金额不能为空`,
        };
      }

      // 检查是否为有效数字
      const reg = /^(\d+)(\.\d{1,2})?$/;
      if (!reg.test(value.toString())) {
        return {
          valid: false,
          message: `第${
            i + 1
          }期应还金额格式不正确，请输入≥0正数，支持小数点后两位`,
        };
      }
    }

    return { valid: true };
  }

  // 添加失焦处理方法
  private handleAmountBlur(row: any) {
    const value = row?.consultAmt;
    if (value === "" || value === null || value === undefined) {
      Notification.error("应还金额不能为空");
    }

    const reg = /^(\d+)(\.\d{1,2})?$/;
    if (!reg.test(value.toString())) {
      Notification.error("请输入≥0正数，支持小数点后两位");
    }

    // 触发总金额重新计算
    this.handleConsultAmtBlur();
  }

  // 添加验证函数
  private validatePeriods(rule: any, value: string, callback: any) {
    if (!value) {
      callback(new Error("请输入协商期数"));
      return;
    }
    const num = parseInt(value, 10);
    if (isNaN(num) || num < 1 || num > 48 || String(num) !== value) {
      callback(new Error("必须是1-48之间的正整数"));
    } else {
      callback();
    }
  }

  // 当金额改变的时候，重新计算
  private handleConsultAmtBlur() {
    const sum = this.tableData
      ?.map((item: any) => item?.consultAmt)
      .reduce((total, consultAmt) => {
        const x1 = new BigNumber(total);
        const y1 = new BigNumber(consultAmt ? consultAmt : 0);
        return x1.plus(y1);
      }, new BigNumber(0));

    this.inputTableSum = sum.toString();
    this.$nextTick(() => {
      this.onAmountsChanged();
    });
  }

  private amountNotExceedTotal(consultAmt, totalUnpaidAmt) {
    const consultAmtBig = new BigNumber(consultAmt);
    const totalUnpaidAmtBig = new BigNumber(totalUnpaidAmt);
    if (consultAmtBig.gt(totalUnpaidAmtBig)) {
      Notification.error("协商还款金额不可大于客户剩余未还总额");
      return false;
    }
    return true;
  }

  //  验证首期还款日 - 协商日期 ≤ consultFirstPayDateNumLimit天
  private validFirstRepayDate(consultDate, firstRepayDate) {
    if (consultDate && firstRepayDate) {
      const consultDateNew = new Date(consultDate);
      const firstRepayDateNew = new Date(firstRepayDate);
      const timeDiff = firstRepayDateNew.getTime() - consultDateNew.getTime();
      const daysDiff = timeDiff / (1000 * 3600 * 24);

      // 获取限制天数，默认为30天
      const limitDays = this.consultFirstPayDateNumLimit
        ? parseInt(this.consultFirstPayDateNumLimit, 10)
        : 30;
      if (daysDiff > limitDays) {
        Notification.error(`首期还款日不能晚于协商日期超过${limitDays}天`);
        return false;
      }

      if (daysDiff < 0) {
        Notification.error("首期还款日不能早于协商日期");
        return false;
      }
    }
    return true;
  }

  private handleConsultTotalAmtBlur(): Promise<boolean> {
    return new Promise((resolve) => {
      const { consultAmt, totalUnpaidAmt } = this.fromData;
      if (!consultAmt) {
        resolve(false);
        return;
      }
      if (!this.amountNotExceedTotal(consultAmt, totalUnpaidAmt)) {
        resolve(false);
        return;
      }
      this.medCaseInfoSpaceService
        .medCommon(
          {
            caseNumber: this.caseNumber,
            consultAmt,
          },
          `${this.permissionTextUrl}consult/repayment/autoCalculate`
        )
        .subscribe((res) => {
          if (typeof res !== "number") {
            const {
              consultAmtProportion,
              exemptionAmt,
              consultFirstPayDateNumLimit,
              totalUnpaidAmt,
            } = res?.data || {};
            this.fromData.totalUnpaidAmt = totalUnpaidAmt;
            this.fromData.exemptionAmt = exemptionAmt;
            this.fromData.consultAmtProportion = consultAmtProportion;
            this.consultFirstPayDateNumLimit = consultFirstPayDateNumLimit;
            resolve(true);
          } else {
            resolve(false);
          }
        });
    });
  }

  private async calculate() {
    // 表单验证
    const form: any = this.$refs.form;
    form.validate(async (valid) => {
      if (!valid) return;

      const blurResult = await this.handleConsultTotalAmtBlur();
      if (!blurResult) {
        this.loading = false;
        return;
      }

      try {
        this.loading = true;
        const {
          consultAmt,
          consultPeriods,
          consultDate,
          firstRepayDate,
          totalUnpaidAmt,
          consultAmtProportion,
        } = this.fromData || {};

        if (!this.amountNotExceedTotal(consultAmt, totalUnpaidAmt)) {
          return;
        }
        if (!this.validFirstRepayDate(consultDate, firstRepayDate)) {
          return;
        }

        if (
          consultAmtProportion &&
          consultAmtProportion.replace("%", "") < 60
        ) {
          Notification.error("协商还款金额占本金比例必须 >= 60%");
        }

        const x = new BigNumber(consultAmt);
        const y = new BigNumber(consultPeriods);
        const div = x.div(y);
        const arr: any = [];
        let pre = new BigNumber(0);

        const getNextMonthSameDay = (date, index) => {
          const year = date.getFullYear();
          const month = date.getMonth();
          const day = date.getDate();
          let new_year = year; // 初始化新的年份
          let new_month = month + index; // 初始化新的月份
          if (new_month > 12) {
            // 如果当前大于12月，则年份转到下一年
            new_month -= 12; // 月份减
            new_year++; // 年份加
          }
          let new_date = new Date(new_year, new_month - 1, day); // 下个月的同一天
          if (new_date.getMonth() + 1 !== new_month) {
            // 如果下个月没有这一天
            new_date = new Date(new_year, new_month, 0); // 下个月的最后一天
          }
          return new_date;
        };

        for (let index = 1; index <= consultPeriods; index++) {
          if (index === 1) {
            pre = pre.plus(div.toFixed(2));
            arr.push({
              consultPeriods: index,
              consultRepayDate: firstRepayDate,
              consultAmt: Number(div.toFixed(2)),
            });
          } else if (index === Number(consultPeriods)) {
            const date = getNextMonthSameDay(new Date(firstRepayDate), index);

            const lastNum = x.minus(pre);
            arr.push({
              consultPeriods: index,
              consultRepayDate: this.$filter.dateFormat(date),
              consultAmt: Number(lastNum.toFixed(2)),
            });
          } else {
            const date = getNextMonthSameDay(new Date(firstRepayDate), index);

            pre = pre.plus(div.toFixed(2));
            arr.push({
              consultPeriods: index,
              consultRepayDate: this.$filter.dateFormat(date),
              consultAmt: Number(div.toFixed(2)),
            });
          }
        }

        const sum = arr?.reduce((total, item) => {
          const x1 = new BigNumber(total);
          const y1 = new BigNumber(item.consultAmt ? item.consultAmt : 0);
          return x1.plus(y1);
        }, new BigNumber(0));

        this.tableData = arr;
        this.calcFormData = {
          consultTotalAmtBefore: consultAmt,
          consultPeriodsBefore: consultPeriods,
          firstRepayDateBefore: firstRepayDate,
        };
        this.inputTableSum = sum.toString();
        this.showTry = true;
        this.$nextTick(() => {
          this.onAmountsChanged();
        });
      } catch (error) {
        Notification.error("试算失败");
      } finally {
        this.loading = false;
      }
    });
  }

  private editSave() {
    if (!this.tableData?.every((item) => item?.repayStatus)) {
      Notification.error("请选择状态");
      return;
    }
    const reqData = {
      id: this.dialogObj?.id,
      stageInfos: this.tableData?.map((item: any) => {
        return { detailId: item?.detailId, repayStatus: item?.repayStatus };
      }),
    };
    this.medCaseInfoSpaceService
      .medCommon(reqData, `${this.permissionTextUrl}consult/repayment/update`)
      .subscribe((res) => {
        if (typeof res !== "number") {
          this.close();
          this.$emit("addSuccess");
        }
      });
  }

  private save() {
    // 验证是否已生成还款计划
    if (this.tableData?.length <= 0) {
      Notification.error("请先进行试算生成还款计划");
      return;
    }

    if (this.dialogObj?.type === "edit") {
      this.editSave();
      return;
    }

    const tableValidation = this?.validateTableData();
    if (!tableValidation?.valid) {
      Notification.error(tableValidation?.message || "应还金额格式有问题，请检查！");
      return;
    }

    const form: any = this.$refs.form;
    form.validate((valid) => {
      if (!valid) return;

      const {
        consultAmt,
        consultPeriods,
        firstRepayDate,
        description,
        totalUnpaidAmt,
        consultAmtProportion,
      } = this.fromData;
      if (
        !(
          this.calcFormData.consultTotalAmtBefore === consultAmt &&
          this.calcFormData.consultPeriodsBefore === consultPeriods &&
          this.calcFormData.firstRepayDateBefore === firstRepayDate &&
          this.showTry
        )
      ) {
        Notification.error("请重新试算");
        return;
      }

      const { consultDate, exemptionAmt } = this.fromData || {};

      if (!this.amountNotExceedTotal(consultAmt, totalUnpaidAmt)) {
        return;
      }
      if (!this.validFirstRepayDate(consultDate, firstRepayDate)) {
        return;
      }

      if (consultAmtProportion && consultAmtProportion.replace("%", "") < 60) {
        Notification.error("协商还款金额占本金比例必须 >= 60%");
        return;
      }

      if (this.inputTableSum !== consultAmt) {
        Notification.error("应还金额总和不等于协商还款金额");
        return;
      }

      // 验证还款计划期数与协商还款期数是否一致
      const consultPeriodsNew = parseInt(consultPeriods);
      if (this.tableData?.length !== consultPeriodsNew) {
        Notification.error(
          `还款计划期数(${this.tableData?.length})与协商还款期数(${consultPeriodsNew})不一致，请重新试算`
        );
        return;
      }

      // 验证还款计划日期顺序：期数较大的还款日需大于期数较小的还款日
      for (let i = 0; i < this.tableData?.length - 1; i++) {
        const currentDate = new Date(
          this.tableData[i].consultRepayDate
        ).getTime();
        const nextDate = new Date(
          this.tableData[i + 1].consultRepayDate
        ).getTime();
        console.info(currentDate, nextDate);
        if (currentDate >= nextDate) {
          Notification.error(
            `第${i + 1}期还款日(${this.tableData[i].consultRepayDate})应早于第${
              i + 2
            }期还款日(${this.tableData[i + 1].consultRepayDate})`
          );
          return;
        }
      }

      const reqData = {
        caseNumber: this.caseNumber,
        stageInfos: this.tableData,
        consultAmt,
        firstRepayDate,
        consultDate,
        exemptionAmt,
        consultPeriods,
        totalUnpaidAmt,
        description,
      };
      this.subForm(reqData);
    });
  }

  private subForm(reqData) {
    this.medCaseInfoSpaceService
      .medCommon(reqData, `${this.permissionTextUrl}consult/repayment/add`)
      .subscribe((res) => {
        if (typeof res !== "number") {
          if (res?.data?.autoLeaveCase === "Y") {
            this.$confirm(
              `您目前提交的协商还款，因其协商应还日超过了目前案件的调解截止日期，审批后将自动留案至“${res.data.medLeaveDate}”。是否确认提交？`,
              {
                confirmButtonText: "是",
                cancelButtonText: "否",
                type: "warning",
                closeOnClickModal: false,
              }
            )
              .then(() => {
                this.subForm({ ...reqData, agreeLeaveCase: "Y" });
              })
              .catch(() => {});
          } else {
            this.close();
            this.$emit("addSuccess");
          }
        }
      });
  }

  private close() {
    this.reset();
    this.$emit("close");
  }

  private reset() {
    const form: any = this.$refs.form;
    if (form) {
      form.resetFields();
    }
  }
}
</script>

<style lang='less' scoped>
.show-try {
  color: red;
  display: inline-block;
  margin-right: 10px;
}
.required {
  color: red;
  margin-left: 4px;
}
.error-txt {
  margin-top: 10px;
  color: red;
}
</style>
