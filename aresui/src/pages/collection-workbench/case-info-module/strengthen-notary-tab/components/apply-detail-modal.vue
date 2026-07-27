<template>
  <div class="apply-modal">
    <el-dialog
      title="赋强公证执行"
      :visible.sync="modalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="modalVisiable = false"
      append-to-body
      width="1300px"
      data-area-id="312"
      :data-area-attach-value="rowItem.id"
      :before-close="onBeforeClose"
    >
      <section class="component">
        <el-form label-width="90px">
          <h4 class="title">
            公证信息（展示赋强公证发起时的订单金额，还款协议及发起理由）
          </h4>
          <el-form-item label="业务场景:">
            {{ modalDetail.businessScene === "STOP_CALL" ? "停催" : null }}
            {{ modalDetail.businessScene === "REDUCE" ? "减免" : null }}
            {{
              modalDetail.businessScene === "NEGOTIATE_REPAYMENT"
                ? "协商还款"
                : null
            }}
          </el-form-item>
          <el-form-item label="订单:">
            <el-table :data="[modalDetail.notaryOrderModel]">
              <el-table-column prop="orderNo" width="120px" label="订单编号" />
              <el-table-column
                prop="overdueDays"
                width="120px"
                label="逾期天数（公证）"
              />
              <el-table-column
                prop="unpaidPrincipal"
                width="120px"
                label="未还本金（公证）"
              />
              <el-table-column
                prop="interest"
                width="120px"
                label="未还利息（公证）"
              />
              <el-table-column
                prop="fee"
                width="120px"
                label="未还罚息（公证）"
              />
              <el-table-column
                prop="lateFee"
                width="130px"
                label="未还违约金（公证）"
              />
              <el-table-column
                prop="warrentyFee"
                width="130px"
                label="未还担保费（公证）"
              />
              <el-table-column
                prop="prepaymentFee"
                width="180px"
                label="未还提前结清手续费（公证）"
              />
              <el-table-column
                prop="unpaidAmount"
                width="120px"
                label="欠款总额（公证）"
              >
                <template slot-scope="scope">
                  <span style="color: red">
                    {{ scope.row.unpaidAmount }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </el-form-item>

          <el-row :gutter="20" v-if="modalDetail.businessScene === 'REDUCE'">
            <el-col :span="10">
              <el-form-item label="调整范围:">
                <div
                  v-if="
                    modalDetail.notaryReductionModel !== undefined &&
                    modalDetail.notaryReductionModel.adjustExceed !== undefined
                  "
                >
                  {{ modalDetail.notaryReductionModel.adjustExceed }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="调整分类:">
                <div
                  v-if="
                    modalDetail.notaryReductionModel !== undefined &&
                    modalDetail.notaryReductionModel.adjustType !== undefined
                  "
                >
                  {{ modalDetail.notaryReductionModel.adjustType }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="调整原因:">
                <div
                  v-if="
                    modalDetail.notaryReductionModel !== undefined &&
                    modalDetail.notaryReductionModel.adjustReason !== undefined
                  "
                >
                  {{ modalDetail.notaryReductionModel.adjustReason }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="调整金额:">
                <div
                  v-if="
                    modalDetail.notaryReductionModel !== undefined &&
                    modalDetail.notaryReductionModel.adjustAmount !== undefined
                  "
                >
                  {{ modalDetail.notaryReductionModel.adjustAmount }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row
            :gutter="20"
            v-if="modalDetail.businessScene === 'NEGOTIATE_REPAYMENT'"
          >
            <el-col :span="10">
              <el-form-item label="协商还款金额:">
                <div
                  v-if="
                    modalDetail.negotiateRepayment !== undefined &&
                    modalDetail.negotiateRepayment.negotiateAmount !== undefined
                  "
                >
                  {{ modalDetail.negotiateRepayment.negotiateAmount }}元
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="减免金额:">
                <div
                  v-if="
                    modalDetail.negotiateRepayment !== undefined &&
                    modalDetail.negotiateRepayment.deductAmount !== undefined
                  "
                >
                  {{ modalDetail.negotiateRepayment.deductAmount }}
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="协商还款期数:">
                <div
                  v-if="
                    modalDetail.negotiateRepayment !== undefined &&
                    modalDetail.negotiateRepayment.negotiateStage !== undefined
                  "
                >
                  {{ modalDetail.negotiateRepayment.negotiateStage }}期
                </div>
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="首期还款日:">
                <div
                  v-if="
                    modalDetail.negotiateRepayment !== undefined &&
                    modalDetail.negotiateRepayment.firstRepaymentDate !==
                      undefined
                  "
                >
                  {{ modalDetail.negotiateRepayment.firstRepaymentDate }}
                </div>
              </el-form-item>
            </el-col>
          </el-row>

          <div class="rembursement-order">
            <el-form label-width="90px" style="margin-top: 20px">
              <el-row
                :gutter="20"
                v-if="modalDetail.businessScene === 'STOP_CALL'"
              >
                <el-col :span="8">
                  <el-form-item label="停催原因:">
                    {{
                      modalDetail.stopCallInfo
                        ? mapOptions(modalDetail.stopCallInfo.stopCallReason)
                        : ""
                    }}
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="停催天数:">
                    {{
                      modalDetail.stopCallInfo
                        ? modalDetail.stopCallInfo.stopCallDay
                        : ""
                    }}
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="还款明细:">
                <el-table :data="modalDetail.repaymentList" style="width: 100%">
                  <el-table-column prop="serialNo" label="序号" />
                  <el-table-column prop="repayDate" label="还款日期" />
                  <el-table-column prop="repayAmount" label="还款金额" />
                </el-table>
                <div
                  style="
                    display: flex;
                    justify-content: space-between;
                    margin-right: 166px;
                  "
                >
                  <span>总计：</span>
                  <span>{{ sumPrice !== "" ? sumPrice : "" }}</span>
                </div>
              </el-form-item>
            </el-form>
          </div>
          <el-form-item label="发起理由:" prop="remark">
            {{ modalDetail.remark }}
          </el-form-item>
          <h4>执行信息</h4>
          <el-row :gutter="20">
            <el-col :span="10">
              <el-form-item label="逾期日期:">
                {{ modalDetail.dueDate }}
              </el-form-item>
            </el-col>
            <el-col :span="10">
              <el-form-item label="执行本金余额:">
                {{ modalDetail.amount }}
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <div class="confirm-button" v-show="isModalDetail !== 'detail'">
          <el-button
            class="bgf"
            @click="modalVisiable = false"
            data-btn-id="314"
          >
            取 消
          </el-button>
          <el-button @click="handleSubmitForm" data-btn-id="313">
            确 定
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
  <script lang="ts">
import BigNumber from "bignumber.js";
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

@Component
export default class ApplyDetailModal extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;

  @Prop({ type: Object, default: () => {} }) private modalDetail;
  @Prop({ type: String, default: "" }) private isModalDetail;
  @Prop({ type: Object, default: () => {} }) private rowItem;

  private modalVisiable = false;

  private options = [];

  private sumPrice: number | string = "";

  @Watch("modalDetail", { deep: true }) private changeModal(newVal, lodVal) {
    if (newVal) {
      const sum = newVal.repaymentList.reduce((total, item) => {
        const x = new BigNumber(total);
        const y = new BigNumber(item.repayAmount ? item.repayAmount : 0);
        return x.plus(y);
      }, 0);

      this.sumPrice = Number(Number(sum).toFixed(2));
    }
  }

  private mapOptions(value) {
    const obj: any = this.options.find((item: any) => item.paramCode === value);
    return obj?.paramName ? obj.paramName : value;
  }

  private created() {
    this.queryConstant();
  }

  private queryConstant() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 })
      .subscribe((res) => {
        this.options = Array.isArray(res.content) ? res.content : [];
      });
  }

  private handleSubmitForm() {
    this.strengthenNotary
      .execute({
        businessNo: this.modalDetail.businessNo,
        amount: this.modalDetail.amount,
        dueDate: this.modalDetail.dueDate,
      })
      .then(() => {
        this.$message.success("操作成功");
        this.modalVisiable = false;
        this.$emit("handleDetailSubmitForm");
      })
      .catch((err) => {
        if (err.code === 150069) {
          this.$confirm(`${err.message}, 是否继续?`, "提示", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
          }).then(() => {
            this.strengthenNotary
              .execute({
                businessNo: this.modalDetail.businessNo,
                amount: this.modalDetail.amount,
                dueDate: this.modalDetail.dueDate,
                isContinued: 1,
              })
              .then(() => {
                this.$message.success("操作成功");
                this.modalVisiable = false;
                this.$emit("handleDetailSubmitForm");
              });
          });
        }
      });
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 312,
      xBtnId: 315,
      xAreaAttachValue: this.rowItem.id,
    });
  }
}
</script>

  <style lang="less" scoped>
.selelct-contract-file {
  margin-top: 20px;
}
.rembursement-order {
  margin-top: 30px;
}
.rembursement-order-table {
  margin-top: 0;
}
</style>
