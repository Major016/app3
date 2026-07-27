<template>
  <!-- 工作台 - 短信停调 -->
  <section class="component modify-role">
    <el-form :model="stopSmsModel" :rules="rules" ref="form" label-width="100px">
      <el-row>
        <el-form-item label="停调到期时间" prop="time">
          <el-date-picker v-model="stopSmsModel.time" type="datetime" placeholder="请选择日期" value-format="yyyy-MM-dd HH:mm:ss" default-time="23:59:59">
          </el-date-picker>
        </el-form-item>
      </el-row>
      <el-row>
        <el-form-item label="停调原因" prop="remark">
          <el-input style="width:320px" type="textarea" v-model.trim="stopSmsModel.remark" :rows="4" :maxlength="500" placeholder="请输入停调原因" show-word-limit></el-input>
        </el-form-item>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close">取消</el-button>
      <el-button @click="commit">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { DateStrategyService } from "~/services/management-service/date-strategy.service";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service"
import { Emit, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {}
})
export default class StopSms extends Vue {
  @Dependencies(DateStrategyService)
  private dateStrategyService: DateStrategyService;
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;
  private stopSmsModel: any = {
    time: "",
    remark: '',
  };
  private rules: any = {
    time: [{ required: true, message: "请选择停调到期时间", trigger: "change" }],
    remark: [{ required: true, message: "请输入停调原因", trigger: "blur" }],
  };

  @Emit("close")
  public close() {
    this.rest();
  }
  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const Form: any = this.$refs["form"];
    Form.validate(valid => {
      if (!valid) return
      // const result = this.stopSmsModel.id ? this.updateStrategy() : this.addStrategy();
    })
  }

  /**
   * 新增日期策略
   */
  private addStrategy(): boolean {
    this.dateStrategyService.saveDateStrategy(this.stopSmsModel).subscribe(
      (data) => {
        this.$message.success('新增成功!');
        this.close();
      }
    );
    return true;
  }
  private rest() {
    const form: any = this.$refs['form']
    form.resetFields()
  }
}
</script>
