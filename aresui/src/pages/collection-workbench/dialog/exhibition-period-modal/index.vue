<template>
  <div class="exhibition-period-modal">
    <el-dialog
      title="协商还款申请"
      :visible.sync="modalVisible"
      width="45%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
    >
      <section class="component">
        <el-form
          ref="modalForm"
          :model="form"
          :rules="rules"
          :inline="true"
          label-width="100px"
        >
          <el-row>
            <el-col :span="12">
              <el-form-item label="客户号:">
                <div>{{ infoModal.caseNumber }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="客户姓名:">
                <div>{{ infoModal.name }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item prop="checked" v-if="authControlMethod" label=" ">
                <el-checkbox
                  class="checkbox_checked"
                  disabled
                  v-model="checked"
                >
                  需签署赋强公证
                </el-checkbox>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="orderNo" label="协商还款订单:">
                <el-select v-model="form.orderNo" @change="handleChangeOrder">
                  <el-option
                    v-for="item in orderOptions"
                    :key="item.orderNo"
                    :label="item.orderNo"
                    :value="item.orderNo"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="剩余未还总额:">
                <div>{{ changeOrderInfo.leftAmount }}元</div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item prop="negotiateAmount" label="协商还款金额:">
                <el-input
                  clearable
                  v-model="form.negotiateAmount"
                  @change="handleChangePrice"
                  placeholder="请输入"
                >
                  <i slot="suffix">元</i>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="">
                <div>
                  （可协商还款金额范围：<span class="textPrice">
                    {{ changeOrderInfo.minNegotiateAmount }}
                  </span>
                  -
                  <span class="textPrice">
                    {{ changeOrderInfo.maxNegotiateAmount }}
                  </span>
                  元）
                </div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item label="减免金额:">
                <el-input
                  disabled
                  clearable
                  v-model="form.damount"
                  placeholder="请输入"
                >
                  <i slot="suffix">元</i>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="negotiateStage" label="协商还款期数:">
                <el-select clearable v-model="form.negotiateStage">
                  <el-option
                    v-for="item in this.changeOrderInfo.orderPlans"
                    :key="item.stageNo"
                    :label="item.stageNo + '期'"
                    :value="item.stageNo"
                /></el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row>
            <el-col :span="12">
              <el-form-item prop="firstRepaymentDate" label="首期还款日:">
                <el-date-picker
                  :disabled="!this.firstRepaymentDate"
                  :picker-options="pickerOptions"
                  v-model="form.firstRepaymentDate"
                  type="date"
                  placeholder="选择日期"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-button @click="handleClickTrial"> 试 算 </el-button>
              <span v-show="isRedraw" style="color: red">请重新试算</span>
            </el-col>
          </el-row>
        </el-form>

        <el-form label-width="100px" ref="form1" :rules="rules" :model="form">
          <el-form-item prop="trialArr" label="协商还款还款计划:">
            <el-table
              :data="form.trialArr"
              max-height="300"
              style="width: 100%"
            >
              <el-table-column prop="stageNo" label="期数" />
              <el-table-column prop="totalAmount" label="还款金额" />
              <el-table-column prop="repaymentDate" label="还款日期" />
            </el-table>
          </el-form-item>
          <el-form-item prop="remark" label="备注:">
            <el-input
              clearable
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              placeholder="请输入备注"
              v-model="form.remark"
            >
            </el-input>
          </el-form-item>
          <el-form-item label="上传附件:">
            <el-upload
              ref="uploadRef"
              :headers="headers"
              :action="uploadUrl"
              :limit="10"
              :on-progress="handleProgress"
              :on-success="handleSuccess"
              :on-error="handleError"
              :before-upload="handleBeforeUpload"
              :on-remove="handleRemove"
              multiple
            >
              <el-button
                size="small"
                type="primary"
                :disabled="loading"
                :loading="loading"
              >
                选取文件
              </el-button>
              <div slot="tip" class="el-upload__tip">
                格式支持.pdf、.zip、.png、.jpg、.jpeg
              </div>
            </el-upload>
          </el-form-item>
        </el-form>

        <div class="confirm-button">
          <el-button
            class="bgf"
            @click="modalVisible = false"
            :disabled="loading"
            :loading="loading"
          >
            取 消
          </el-button>
          <el-button
            @click="handleSubmitForm"
            :disabled="loading"
            :loading="loading"
          >
            确 定
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { IntegratedManagement } from "~/services/integrated-management/extension-query";
import { Dependencies } from "~/core/decorator";
import BigNumber from "bignumber.js";
import { authControl } from "~/utils/authControl";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { State } from "vuex-class";

const PRICE = /^(0|[1-9]\d*)(\.\d{1,2})?$/;

const req = {
  service: "",
  controller: "negotiate",
  action: "repayment/upload",
  type: "POST",
};

interface Info {
  caseNumber: string;
  name: string;
  orders: Array<{ orderNo: string; supportNotary: boolean; inNotary: boolean }>;
}

interface ChangeItem {
  maxStageNo: number;
  leftAmount: string;
  minNegotiateAmount: string;
  maxNegotiateAmount: string;
  orderPlans: Array<{ stageNo: string; firstRepaymentDate: string }>;
}

@Component
export default class ExhibitionPeriodModal extends Vue {
  @Dependencies(IntegratedManagement)
  private integratedManagement: IntegratedManagement;

  @State private controlResource;

  private acceptType = [".jpg", ".jpeg", ".png", ".pdf", ".zip"];

  private loading = false;

  private modalVisible = false;

  private infoModal: Info = {
    caseNumber: "",
    name: "",
    orders: [],
  };

  private changeOrderInfo: ChangeItem = {
    leftAmount: "",
    minNegotiateAmount: "",
    maxNegotiateAmount: "",
    orderPlans: [],
    maxStageNo: 0,
  };

  private checked = true;

  private fileIds: any[] = [];

  private RedrawFlag = false;

  private firstRepaymentDate = "";

  private form = {
    damount: "",
    orderNo: "",
    negotiateAmount: "",
    negotiateStage: "",
    firstRepaymentDate: "",
    trialArr: [],
    remark: "",
  };

  private isRedrawData = {
    firstRepaymentDate: "",
    negotiateAmount: "",
    negotiateStage: "",
    orderNo: "",
  };

  private rules = {
    orderNo: [{ required: true, message: "请选择", trigger: "change" }],
    negotiateAmount: [
      {
        required: true,
        validator: this.negotiateAmountValidator,
        trigger: "change",
      },
    ],
    negotiateStage: [{ required: true, message: "请选择", trigger: "change" }],
    firstRepaymentDate: [
      { required: true, message: "请选择", trigger: "change" },
    ],
    trialArr: [{ required: true, message: "请试算", trigger: "change" }],
  };

  private get pickerOptions() {
    const _this = this;
    return {
      disabledDate(time) {
        const today = new Date(_this.firstRepaymentDate);
        if (_this.firstRepaymentDate) {
          return (
            time.getTime() < new Date().getTime() || time.getTime() > today
          );
        }
      },
    };
  }

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private get uploadUrl() {
    return [app.url.server, NetService.generateRequestUrl(req)].join("/");
  }

  private get authControlMethod() {
    return (
      (this.controlResource || []).findIndex(
        (x) => x.id === authControl(this.$route.query.from).checkBox
      ) > -1
    );
  }

  private get orderOptions() {
    if (this.authControlMethod) {
      return this.infoModal.orders.filter(
        (v) => v.supportNotary === this.checked && v.inNotary === false
      );
    } else {
      return this.infoModal.orders;
    }
  }

  private get isRedraw() {
    if (
      this.isRedrawData.firstRepaymentDate === this.form.firstRepaymentDate &&
      this.isRedrawData.negotiateAmount === this.form.negotiateAmount &&
      this.isRedrawData.negotiateStage === this.form.negotiateStage &&
      this.isRedrawData.orderNo === this.form.orderNo &&
      this.RedrawFlag
    ) {
      return false;
    } else if (!this.RedrawFlag) {
      return false;
    } else {
      return true;
    }
  }

  @Watch("modalVisible") private changeVisiable(newVal, lodVal) {
    if (!newVal) {
      (this.$refs["uploadRef"] as HTMLFormElement).clearFiles();
      (this.$refs["modalForm"] as HTMLFormElement).resetFields();
      (this.$refs["form1"] as HTMLFormElement).resetFields();
      this.firstRepaymentDate = "";
      this.checked = true;
      this.fileIds = [];
      this.loading = false;
      this.RedrawFlag = false;

      this.infoModal = {
        caseNumber: "",
        name: "",
        orders: [],
      };
      this.isRedrawData = {
        firstRepaymentDate: "",
        negotiateAmount: "",
        negotiateStage: "",
        orderNo: "",
      };
      this.changeOrderInfo = {
        leftAmount: "",
        minNegotiateAmount: "",
        maxNegotiateAmount: "",
        orderPlans: [],
        maxStageNo: 0,
      };
      this.form = {
        damount: "",
        orderNo: "",
        negotiateAmount: "",
        negotiateStage: "",
        firstRepaymentDate: "",
        trialArr: [],
        remark: "",
      };
    }
  }

  private handleProgress(event, file, fileList) {
    this.loading = true;
  }

  private handleBeforeUpload(file) {
    this.loading = true;
    const fileName = file.name
      .substring(file.name.lastIndexOf("."))
      .toLowerCase();
    if (!this.acceptType.includes(fileName)) {
      this.$message.error("文件类型错误，请重新上传");
      this.loading = false;
      return false;
    }
    const isLt20M = file.size / 1024 / 1024 < 10;
    if (!isLt20M) {
      this.$message.error("上传文件大小不能超过 10MB!");
      this.loading = false;
      return false;
    }
  }

  private handleRemove(file, fileList) {
    this.fileIds = fileList.map((v) => v?.response?.fileId);
  }

  private handleSuccess(response, file, fileList) {
    this.loading = false;
    this.fileIds = fileList.map((v) => v?.response?.fileId);
  }

  private handleError(error) {
    this.loading = false;
    const err = JSON.parse(error.message);
    if (err.message) {
      this.$notify.error(err.message);
    }
  }

  private negotiateAmountValidator(rule, value, callback) {
    if (!value || value === "" || value === null) {
      callback(new Error("请输入协商还款金额！"));
    } else if (!PRICE.test(value)) {
      callback(new Error("请输入数字，支持小数后两位！"));
    } else if (value > this.changeOrderInfo.maxNegotiateAmount) {
      callback(new Error("输入金额大于可协商还款金额范围！"));
    } else if (value < this.changeOrderInfo.minNegotiateAmount) {
      callback(new Error("输入金额小于可协商还款金额范围！"));
    } else {
      callback();
    }
  }

  private handleChangeOrder(value) {
    this.integratedManagement
      .negotiateRepaymentTrialOrder({
        orderNo: value,
        caseNumber: this.infoModal.caseNumber,
      })
      .subscribe((res) => {
        if (res !== 500 && res !== 422) {
          this.changeOrderInfo = { ...res };
          this.form.firstRepaymentDate = res.maxFirstRepaymentDate;
          this.firstRepaymentDate = res.maxFirstRepaymentDate;
        }
      });
  }

  private handleChangePrice(value) {
    const x = new BigNumber(this.changeOrderInfo.leftAmount);
    const price = x.minus(value);
    this.form.damount = String(price);
  }

  private async handleClickTrial() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      ).validate();
      if (valid) {
        this.integratedManagement
          .negotiateRepaymentTrialPlan({
            orderNo: this.form.orderNo,
            caseNumber: this.infoModal.caseNumber,
            negotiateAmount: this.form.negotiateAmount,
            negotiateStage: this.form.negotiateStage,
            firstRepaymentDate: this.form.firstRepaymentDate,
          })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.isRedrawData = {
                firstRepaymentDate: this.form.firstRepaymentDate,
                negotiateAmount: this.form.negotiateAmount,
                negotiateStage: this.form.negotiateStage,
                orderNo: this.form.orderNo,
              };
              this.RedrawFlag = true;
              this.form.trialArr = res.orderPlans;
              (this.$refs["form1"] as HTMLFormElement).clearValidate(
                "trialArr"
              );
            }
          });
      }
    } catch (error) {
      console.log(error);
    }
  }

  private async handleSubmitForm() {
    try {
      const valid = await Promise.all([
        (this.$refs["modalForm"] as HTMLFormElement).validate(),
        (this.$refs["form1"] as HTMLFormElement).validate(),
      ]);
      if (valid && !this.isRedraw) {
        const params = {
          orderNo: this.form.orderNo,
          caseNumber: this.infoModal.caseNumber,
          leftAmount: this.changeOrderInfo.leftAmount,
          negotiateAmount: this.form.negotiateAmount,
          deductAmount: this.form.damount,
          stageNo: this.form.negotiateStage,
          firstRepaymentDate: this.form.firstRepaymentDate,
          orderPlans: this.form.trialArr,
          fileIds: this.fileIds,
          notaryChooseFlag: !!this.authControlMethod,
          remark: this.form.remark,
        };
        this.integratedManagement
          .repaymentSubmit({ ...params })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.$message.success("操作成功");
              this.modalVisible = false;
            }
          });
      }
    } catch (error) {
      console.log(error);
    }
  }
}
</script>
  
<style lang="less">
.textPrice {
  color: red;
  font-weight: bold;
}
.checkbox_checked {
  .el-checkbox__label {
    color: #606266 !important;
  }
}
</style>
