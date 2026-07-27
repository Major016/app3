<template>
  <div class="full-deduction-modal">
    <el-dialog
      @close="handleClickClose"
      title="全量扣款确认"
      :center="true"
      :visible.sync="visible"
      width="40%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      data-area-id="13"
      :before-close="onBeforeClose"
    >
      <section class="component">
        <div class="form-container">
          <el-form ref="modalForm" :model="ruleForm" :rules="rules">
            <el-form-item
              label-width="98px"
              label="案件扣款金额:"
              prop="deductAmount"
            >
              <el-input
                placeholder="请输入内容"
                v-model="ruleForm.deductAmount"
              >
                <i slot="suffix">元</i>
              </el-input>
              <span class="scope-price">
                ( 可扣款范围:
                <b class="money">{{ modalData.deductionMinAmount }}</b>
                -
                <b class="money">{{ modalData.deductionMaxAmount }}</b>
                元 )
              </span>
            </el-form-item>
          </el-form>
        </div>

        <div class="text-content">
          <p>注：案件的逾期金额 < 输入的金额时，按逾期金额发起扣款</p>
          <p>
            <i class="el-icon-warning"></i>将对名下{{
              modalData.caseCount
            }}笔案件进行全量扣款，是否继续？
          </p>
          <p>当日剩余全量扣款次数：{{ modalData.deductLimitLeftCount }}</p>
        </div>
        <div class="confirm-button">
          <el-button @click="handleClickClose" class="bgf" data-btn-id="15">
            取 消
          </el-button>
          <el-button @click="handleSubmitForm" data-btn-id="14"> 确 定 </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { ERROR_CODE_LIST } from "~/config/enum.config";

const NUM = /^(0|[1-9]\d*)(\.\d{1,2})?$/;

@Component
export default class AiAssistModal extends Vue {
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;

  private visible = false;

  private modalData = {
    caseCount: "",
    deductionMinAmount: "",
    deductionMaxAmount: "",
    deductLimitLeftCount: "",
  };

  private ruleForm = {
    deductAmount: "",
  };

  private rules = {
    deductAmount: [
      {
        required: true,
        validator: this.handleValidator,
        trigger: "change",
      },
    ],
  };

  @Watch("visible") private changeVisible(value) {
    if (!value) {
      (this.$refs["modalForm"] as HTMLFormElement).resetFields();
    }
  }

  private handleValidator(rule, value, callback) {
    if (value === "" || value === null) {
      callback(new Error("请输入案件扣款金额"));
    } else if (!NUM.test(value)) {
      callback(new Error("请输入最多保留两位小数"));
    } else if (Number(value) < Number(this.modalData.deductionMinAmount)) {
      callback(new Error("请输入正确的案件扣款金额范围"));
    } else if (Number(value) > Number(this.modalData.deductionMaxAmount)) {
      callback(new Error("请输入正确的案件扣款金额范围"));
    } else {
      callback();
    }
  }

  private handleClickClose(type) {
    this.visible = false;
  }

  private async handleSubmitForm() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      ).validate();

      if (valid) {
        this.telCaseManageService
          .batchFrontDataSubmit(this.ruleForm)
          .subscribe((res) => {
            if (!ERROR_CODE_LIST.includes(res)) {
              this.visible = false;
              this.$message.success("操作成功");
            }
          });
      }
    } catch (error) {
      console.log(error);
    }
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 13, xBtnId: 16 });
  }
}
</script>
    
<style lang="less" scoped>
.form-container {
  display: flex;
  justify-content: center;
}
.el-icon-warning {
  font-size: 16px;
  color: #e6a23c;
  display: inline-block;
  margin-right: 10px;
}
.scope-price {
  margin-left: 5px;
}
.money {
  color: red;
}
.text-content {
  text-align: center;
}
</style>