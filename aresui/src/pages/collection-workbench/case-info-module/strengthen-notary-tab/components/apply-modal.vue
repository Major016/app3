<template>
  <div class="apply-modal">
    <el-dialog
      title="赋强公证申请"
      :visible.sync="modalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="modalVisiable = false"
      append-to-body
      width="1000px"
      data-area-id="298"
      :data-area-attach-value="caseNumber"
      :before-close="onBeforeClose"
    >
      <section class="component">
        <el-form
          label-width="80px"
          ref="ruleRef"
          :model="ruleForm"
          :rules="rules"
        >
          <el-form-item label="业务场景:" prop="businessScene">
            <el-radio-group v-model="ruleForm.businessScene">
              <el-radio label="STOP_CALL">停催</el-radio>
              <el-radio label="REDUCE" disabled>减免</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form
            ref="orderRef"
            label-width="30px"
            :model="orderForm"
            :rules="orderRules"
          >
            <div class="select-order">
              <h4>
                选择订单（列表中展示了可发起赋强公证的订单，发起时只允许选择单笔）
              </h4>
              <el-form-item label="" prop="orderRowSelection">
                <el-table
                  :data="queryOrderInfoList"
                  style="width: 100%"
                  max-height="195"
                >
                  <el-table-column align="center" width="40">
                    <template slot-scope="scope">
                      <el-radio
                        @change.native="
                          handleClickOrderRowRadio(scope.row, scope.$index)
                        "
                        v-model="orderForm.orderRowSelection"
                        :label="scope.$index + 'id'"
                      >
                        {{ "&nbsp;" }}
                      </el-radio>
                    </template>
                  </el-table-column>
                  <el-table-column
                    prop="orderNo"
                    width="120px"
                    label="订单编号"
                  />
                  <el-table-column prop="overdueDays" label="逾期天数" />
                  <el-table-column prop="unpaidPrincipal" label="未还本金">
                    <template slot-scope="{ row }">
                      <div style="color: red">
                        {{ row.unpaidPrincipal }}
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="interest" label="未还利息" />
                  <el-table-column prop="fee" label="未还罚息" />
                  <el-table-column prop="lateFee" label="未还违约金" />
                  <el-table-column prop="warrentyFee" label="未还担保费" />
                  <el-table-column
                    prop="prepaymentFee"
                    label="未还提前结清手续费"
                  />
                  <el-table-column prop="sumFee" label="总息费" />
                  <el-table-column prop="unpaidAmount" label="欠款总额" />
                </el-table>
              </el-form-item>
            </div>
          </el-form>

          <el-form
            label-width="30px"
            ref="contractruleFormRef"
            :model="contractruleForm"
          >
            <div
              class="selelct-contract-file"
              v-if="orderForm.orderRowSelection"
            >
              <h4>选择合同文件</h4>
              <el-form-item
                label=""
                v-for="(item, index) in contractruleForm.list"
                :key="index"
                label-width="30px"
                :prop="'list.' + index + '.radio'"
                :rules="{
                  required: true,
                  message: '请选择文件',
                  trigger: 'change',
                }"
              >
                <el-table :data="item.arr" max-height="195" style="width: 100%">
                  <el-table-column
                    prop="contractType"
                    align="center"
                    label="合同类型"
                  >
                    <template slot-scope="scope">
                      <div>
                        {{
                          scope.row.contractType === "GUARANTEE" ? "担保" : null
                        }}
                        {{ scope.row.contractType === "LOAN" ? "借款" : null }}
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" width="40">
                    <template slot-scope="scope">
                      <el-radio-group v-model="item.radio">
                        <el-radio
                          @click.native="
                            handleContractRadio(
                              $event,
                              scope.row,
                              scope.$index,
                              item
                            )
                          "
                          :label="scope.$index"
                        >
                          {{ "&nbsp;" }}
                        </el-radio>
                      </el-radio-group>
                    </template>
                  </el-table-column>
                  <el-table-column
                    prop="contractNo"
                    label="合同编号"
                    align="center"
                    show-overflow-tooltip
                  />
                  <el-table-column
                    prop="contractName"
                    align="center"
                    label="合同名称"
                  />
                  <el-table-column
                    prop="agreementDate"
                    align="center"
                    label="签署日期"
                  >
                    <template slot-scope="scope">
                      <div>
                        {{ $filter.dateFormat(scope.row.agreementDate) }}
                      </div>
                    </template>
                  </el-table-column>
                </el-table>
              </el-form-item>
            </div>
          </el-form>

          <div class="rembursement-order">
            <h4>还款明细及申办理由（与客户充分沟通后填写）</h4>
            <el-form
              label-width="80px"
              ref="detailFormRef"
              :model="detailForm"
              :rules="detailFormRules"
              style="margin-top: 20px"
            >
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="停催原因:" prop="stopCallReason">
                    <el-select
                      v-model="detailForm.stopCallReason"
                      placeholder="请选择"
                      clearable
                      @change="handleChangeSelect"
                    >
                      <el-option
                        v-for="item in options"
                        :key="item.id"
                        :label="item.paramName"
                        :value="item.paramCode"
                      >
                      </el-option>
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="停催天数:" prop="stopCallDay">
                    <el-input
                      clearable
                      v-model="detailForm.stopCallDay"
                      placeholder="请输入"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-button type="primary" @click="handleClickGeneration" data-btn-id="299">
                    生成还款明细
                  </el-button>
                  <div v-show="isRedraw" style="color: red">
                    (请重新生成还款明细)
                  </div>
                </el-col>
              </el-row>
            </el-form>
          </div>

          <el-form-item label="还款明细:" prop="repaymentList">
            <el-table
              :data="ruleForm.repaymentList"
              style="width: 100%; margin-top: 0"
            >
              <el-table-column prop="serialNo" label="序号" />
              <el-table-column prop="repayDate" label="还款日期" />
              <el-table-column prop="repayAmount" label="还款金额" />
            </el-table>
            <div
              style="
                display: flex;
                justify-content: space-between;
                margin-right: 125px;
              "
            >
              <span>总计：</span>
              <span>{{ ruleForm.sum !== "" ? ruleForm.sum : "" }}</span>
            </div>
          </el-form-item>

          <el-form-item label="发起理由:" prop="remark">
            <el-input
              style="width: 50%"
              type="textarea"
              :rows="3"
              placeholder="请输入理由"
              v-model="ruleForm.remark"
              clearable
              maxlength="20"
              show-word-limit
            >
            </el-input>
          </el-form-item>
        </el-form>

        <div class="confirm-button">
          <el-button class="bgf" @click="modalVisiable = false" data-btn-id="301">
            取 消
          </el-button>
          <el-button @click="handleSubmitForm" data-btn-id="300"> 确 定 </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import BigNumber from "bignumber.js";
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { StrengthenNotary } from "~/services/collection-workbench/strengthen-notary-service";
import { Dependencies } from "~/core/decorator";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

interface ContractItem {
  contractCode: string;
  contractType: string;
}

interface RuleForm {
  businessScene: string;
  repaymentList: any[];
  remark: string;
  sum?: number | string;
}

@Component
export default class ApplyModal extends Vue {
  @Dependencies(StrengthenNotary) private strengthenNotary: StrengthenNotary;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;

  @Prop({ type: String, default: "" }) private caseNumber;
  @Prop({ type: String, default: "" }) private uid;
  @Prop({ type: Array, default: () => [] }) private queryOrderInfoList;

  private modalVisiable = false;

  private RedrawFlag = false;

  private orderNo = "";

  private businessMode = "";

  private orderInfo = {};

  private contractruleForm: any = {
    list: [],
  };

  private contractRadio = "";

  private isRedrawData = {
    contractRadio: "",
    stopCallReason: "",
    stopCallDay: "",
  };

  private ruleForm: RuleForm = {
    businessScene: "STOP_CALL",
    repaymentList: [],
    remark: "",
    sum: "",
  };

  private orderForm = {
    orderRowSelection: "",
  };

  private detailForm = {
    stopCallReason: "",
    stopCallDay: "",
  };

  private options = [];

  private contractForm: any = {
    list: [],
  };

  private rules = {
    businessScene: [
      { required: true, message: "请选择业务场景", trigger: "change" },
    ],
    repaymentList: [
      { required: true, message: "请生成还款明细", trigger: "change" },
    ],
    remark: [{ required: true, message: "请输入发起理由", trigger: "change" }],
  };

  private contractRules = {
    radio: [{ required: true, message: "请选择文件", trigger: "change" }],
  };

  private orderRules = {
    orderRowSelection: [
      { required: true, message: "请选择订单", trigger: "change" },
    ],
  };

  private detailFormRules = {
    stopCallReason: [
      { required: true, message: "请选择停催原因", trigger: "change" },
    ],
    stopCallDay: [
      { required: true, message: "请输入停催天数", trigger: "change" },
      {
        pattern: /^[1-9]\d*$/,
        message: "请输入大于0的停催天数",
        trigger: "change",
      },
    ],
  };

  get isRedraw() {
    if (
      this.isRedrawData.contractRadio === this.contractRadio &&
      this.isRedrawData.stopCallDay === this.detailForm.stopCallDay &&
      this.isRedrawData.stopCallReason === this.detailForm.stopCallReason &&
      this.RedrawFlag
    ) {
      return false;
    } else if (!this.RedrawFlag) {
      return false;
    } else {
      return true;
    }
  }

  @Watch("modalVisiable") private changeVisiable(newVal, lodVal) {
    if (!newVal) {
      this.RedrawFlag = false;
      this.contractRadio = "";
      this.orderNo = "";
      this.businessMode = "";
      this.orderInfo = {};
      this.contractForm = {
        list: [],
      };
      this.isRedrawData = {
        contractRadio: "",
        stopCallReason: "",
        stopCallDay: "",
      };
      this.ruleForm.repaymentList = [];
      this.ruleForm.sum = "";

      (this.$refs["orderRef"] as HTMLFormElement).resetFields();
      (this.$refs["detailFormRef"] as HTMLFormElement).resetFields();
      (this.$refs["ruleRef"] as HTMLFormElement).resetFields();
      (this.$refs["contractruleFormRef"] as HTMLFormElement).resetFields();

      this.$emit("getList");
    } else {
      this.queryConstant();
    }
  }

  private queryConstant() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "stopUrgingReason", paramStatus: 1 })
      .subscribe((res) => {
        this.options = Array.isArray(res.content) ? res.content : [];
      });
  }

  private handleChangeSelect(value) {
    if (value) {
      const findObj: any = this.options.find(
        (item: any) => item.paramCode === value
      );

      this.detailForm.stopCallDay = findObj.paramValue;
    } else {
      this.detailForm.stopCallDay = "";
    }
  }

  private handleClickOrderRowRadio(row, index) {
    (this.$refs["orderRef"] as HTMLFormElement).clearValidate(
      "orderRowSelection"
    );
    this.orderNo = row.orderNo;
    this.businessMode = row.businessMode;
    this.orderInfo = row;

    (this.$refs["contractruleFormRef"] as HTMLFormElement).resetFields();
    (this.$refs["detailFormRef"] as HTMLFormElement).resetFields();
    this.ruleForm.repaymentList = [];
    this.ruleForm.sum = "";

    this.strengthenNotary
      .queryContractByOrderNo({
        caseNumber: this.caseNumber,
        orderNo: row.orderNo,
        businessMode: row.businessMode,
        uid: this.uid,
      })
      .subscribe((res) => {
        if (Array.isArray(res)) {
          this.contractruleForm.list = this.handleList(res);
        }
      });
  }

  private handleList(list) {
    let temp: any[] = [];
    const temp1: any[] = [];

    list.forEach((a, i) => {
      temp.push({ arr: [a], type: a.contractType, radio: "", id: i });
      temp1.push({ arr: [a], type: a.contractType, radio: "", id: i });
    });

    temp.forEach((item) => {
      temp1.forEach((v, i) => {
        if (item.type === v.type) {
          item.arr.push(v.arr[0]);
        }
      });
    });

    temp.forEach((item) => {
      item.arr.splice(0, 1);
    });

    const obj = {};

    temp = temp.reduce((a, b) => {
      if (!obj[b.type]) {
        obj[b.type] = true && a.push(b);
      }
      return a;
    }, []);

    return temp;
  }

  private handleContractRadio(e, row, index, item) {
    if (e.target.tagName === "INPUT") {
      const obj = this.contractruleForm.list.find((v) => v.id === item.id);
      if (obj.radio === "") {
        this.$set(obj, "radio", index);
      } else if (obj.radio === index) {
        this.$set(obj, "radio", "");
      } else {
        this.$set(obj, "radio", index);
      }

      if (obj.radio !== "") {
        this.strengthenNotary
          .reconContract({
            orderNo: this.orderNo,
            contractCode: row.contractCode,
            uid: this.uid,
          })
          .subscribe((res) => {});
      }
    }
  }

  private async handleClickGeneration() {
    try {
      const valid = await Promise.all([
        (this.$refs["orderRef"] as HTMLFormElement).validate(),
        (this.$refs["detailFormRef"] as HTMLFormElement).validate(),
      ]);
      if (valid) {
        this.RedrawFlag = true;
        this.isRedrawData = {
          contractRadio: this.contractRadio,
          ...this.detailForm,
        };

        this.strengthenNotary
          .createRepayPlant({
            orderNo: this.orderNo,
            ...this.detailForm,
          })
          .subscribe((res) => {
            if (Array.isArray(res)) {
              this.ruleForm.repaymentList = res;
              const sum: any = res.reduce((total, item) => {
                const x = new BigNumber(total);
                const y = new BigNumber(
                  item.repayAmount ? item.repayAmount : 0
                );
                return x.plus(y);
              }, 0);

              this.ruleForm.sum = Number(Number(sum).toFixed(2));
              (this.$refs["ruleRef"] as HTMLFormElement).clearValidate(
                "repaymentList"
              );
            }
          });
      }
    } catch (error) {
      console.log("error", error);
    }
  }

  private async handleSubmitForm() {
    try {
      const valid = await Promise.all([
        (this.$refs["orderRef"] as HTMLFormElement).validate(),
        (this.$refs["ruleRef"] as HTMLFormElement).validate(),
        (this.$refs["detailFormRef"] as HTMLFormElement).validate(),
        (this.$refs["contractruleFormRef"] as HTMLFormElement).validate(),
      ]);

      if (valid && !this.isRedraw) {
        let arr: ContractItem[] = [];
        this.contractruleForm.list.map((val) => {
          if (val.radio !== "") {
            arr.push(val.arr[val.radio]);
          }
        });

        arr = arr.map((item) => {
          return {
            contractCode: item.contractCode,
            contractType: item.contractType,
          };
        });
        const params = {
          ...this.ruleForm,
          businessMode: this.businessMode,
          caseNumber: this.caseNumber,
          orderInfo: this.orderInfo,
          contractList: arr,
          repaymentList: this.ruleForm.repaymentList,
          stopCallInfo: { ...this.detailForm },
        };
        this.$emit("handleModalSubmitForm", params);
      }
    } catch (error) {
      console.log(error);
    }
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 298, xBtnId: 302, xAreaAttachValue: this.caseNumber });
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
