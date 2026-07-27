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
    :data-area-attach-value="mydcOverdueMoneData && mydcOverdueMoneData.caseNumber"
    :before-close="onBeforeClose"
  >
    <section class="component mydc-overdue-money-modal">
      <el-form label-width="110px">
        <el-form-item label="客户号:">
          {{ mydcOverdueMoneData && mydcOverdueMoneData.caseNumber }}
        </el-form-item>
        <el-form-item label="客户姓名:">
          {{mydcOverdueMoneData && mydcOverdueMoneData.customerName }}
        </el-form-item>
        <el-form-item label="外部客户号:">
          {{ mydcOverdueMoneData && mydcOverdueMoneData.externalCaseNumber }}
        </el-form-item>
      </el-form>
      <div class="notice">
        注意：发起蚂蚁贷超客户扣款时，无需选择扣款订单及金额（金额默认为：剩余逾期金额及当日到期应还金额）。提交后将发指令至蚂蚁贷超平台，由平台方发起批扣。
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
import { Vue, Component, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { DeductMoneyInquireService } from "~/services/management-service/deduct-money-inquire-service";

export interface DeductMoneyData {
  caseNumber: string;
  uid: string;
  customerName: string;
  externalCaseNumber?: string;
}

@Component
export default class DeductMoneyForm extends Vue {
  @Dependencies(DeductMoneyInquireService)
  private deductMoneyInquireService: DeductMoneyInquireService;

  @Prop({
    type: Object,
    default: () => {},
  })
  private mydcOverdueMoneData: DeductMoneyData;
  private deductMoneyVisible = false;
  //定时器
  private interval: any = null;
  private interCount: number = 0;
  private interMaxPollingAttempts: number = 120;
  private interPollingIntervalDuration: number = 1000;
  //  全局loading
  private fullScreenLoading: any = null;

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

  private handleSubmitForm() {
    this.fullScreenLoading = Loading.service({
      fullscreen: true,
      lock: true,
      text: "",
    });
    this.deductMoneyInquireService
      .manualSingleFront({
        uid: this.mydcOverdueMoneData?.uid,
        caseNumber: this.mydcOverdueMoneData?.caseNumber,
        customerRequirement: "NO",
      })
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

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 202,
      xBtnId: 205,
      xAreaAttachValue: this.mydcOverdueMoneData.caseNumber,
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
.notice {
  margin-right: 30px;
  margin-left: 40px;
  color: red;
}
</style>
<style lang="less" >
.mydc-overdue-money-modal {
  .el-form-item__label {
    font-size: 14px !important;
    margin-left: -10px;
  }
}
</style>
