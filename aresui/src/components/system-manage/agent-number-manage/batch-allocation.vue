<!-- 批量分配 -->
<template>
  <div class="page">
    <el-form :model="model" :rules="rules" ref="form">
      <el-form-item
        label="请输入需要分配的员工工号，每行一条，最大支持200条！"
        prop="employeeNums"
      >
        <el-input
          v-model="model.employeeNums"
          type="textarea"
          :rows="5"
        ></el-input>
      </el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button @click="emitClose">取 消</el-button>
      <el-button @click="confirm">确 定</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { SelfNumberService } from "~/services/management-service/self-number.service";
import { AgentNumberService } from "~/services/management-service/agent-number.service";

const validatorText = (rule, value, callback) => {
  if (value) {
    if (value.split("\n").length <= 200) {
      callback();
    } else {
      callback(new Error("最大不超过200条"));
    }
  } else {
    callback(new Error("请输入需要分配的员工工号"));
  }
};

@Component({
  components: {},
})
export default class BatchAllocationDialog extends Vue {
  @Dependencies(AgentNumberService)
  private agentNumberService: AgentNumberService;
  @Dependencies(SelfNumberService) private selfNumberService: SelfNumberService;

  private model = {
    employeeNums: "",
  };
  private rules = {
    employeeNums: [
      { required: true, validator: validatorText, trigger: "blur" },
    ],
  };

  @Prop({ default: "" }) private isHecc;

  @Emit("close") private emitClose() {}
  @Emit("success") private success() {}

  private confirm() {
    const form: any = this.$refs["form"];
    form.validate((valid) => {
      if (valid) {
        const employeeNums = this.model.employeeNums
          .split("\n")
          .filter((item) => item)
          .map((item) => item.trim())
          .join("|");
        if (this.isHecc) {
          this.selfNumberService
            .batchAllocate({
              employeeNums,
            })
            .subscribe((res) => {
               if (Array.isArray(res)) {
                if (res.length && res.join) {
                  this.$message.info({
                    message: res.join("、"),
                    duration: 5000,
                    showClose: true,
                  });
                } else {
                  this.$message.success("操作成功");
                }
              }
              this.success();
              this.emitClose();
              this.model.employeeNums = "";
            });
        } else {
          this.agentNumberService
            .batchAllocation({ employeeNums })
            .subscribe((res) => {
              if (Array.isArray(res)) {
                if (res.length && res.join) {
                  this.$message.info({
                    message: res.join("、"),
                    duration: 5000,
                    showClose: true,
                  });
                } else {
                  this.$message.success("操作成功");
                }
              }
              this.success();
              this.emitClose();
              this.model.employeeNums = "";
            });
        }
      }
    });
  }
}
</script>

<style lang='less' scoped>
</style>
