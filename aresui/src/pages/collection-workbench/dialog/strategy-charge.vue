<!-- 任务标记弹框 -->
<template>
  <section class="component">
    <el-form :model="model" :rules="rules" ref="model" label-width="100px">
      <el-form-item label="客户号：">{{ caseNumber }}</el-form-item>
      <el-form-item label="扣款类型：" prop="chargeType">
        <el-select v-model="model.chargeType" placeholder="请选择扣款类型">
          <el-option
            v-for="item in chargeTypeList"
            :key="item.value"
            :label="item.label"
            :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="剩余扣款次数：">{{ model.leftCount }}</el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button @click="closeDialog" data-btn-id="198">取消</el-button>
      <el-button @click="charge" :disabled="forbidCharge" data-btn-id="197">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { StrategyService } from "~/services/domain-service/strategy-charge.service";
import { Emit } from "vue-property-decorator";

@Component({
  components: {}
})
export default class StrategyCharge extends Vue {
  @Dependencies(StrategyService) private strategyService: StrategyService;

  private model: any = {
    chargeType: '',
    leftCount: ''
  };
  private rules: any = {
    chargeType: [{ required: true, message: "请选择扣款类型" }],
  };
  private forbidCharge: boolean = true;

  @Emit("close") private closeDialog() {}

  private get chargeTypeList() {
    return this.$dict.getDictData('DeductType').map(el => ({ value: el.name, name: el.code }));
  }

  private get caseNumber() {
    return this.$route.params.id;
  }

  private created() {
    this.getDeductCount();
  }

  /**
   * 获取剩余次数
   */
  private getDeductCount() {
    this.strategyService.getDeductCount({}, this.caseNumber)
      .subscribe(res => {
        const { leftCount } = res
        this.model.leftCount = leftCount;
        if (leftCount !== 0) this.forbidCharge = false;
      });
  }

  /**
   * 策略扣款
   */
  private charge() {
    const form: any = this.$refs.model;
    form.validate(valid => {
      if (!valid) return;

      const typeChange = {
        '逾期扣款': 1,
        '结清扣款': 2
      }
      this.strategyService.deduct({ deductType: typeChange[this.model.chargeType], caseNumber: this.caseNumber })
        .subscribe((res) => {
          if(res !== 422 && res !== 500) {
            this.closeDialog();
          }
        });
    });
  }
}
</script>

<style lang='less' scoped>
</style>
