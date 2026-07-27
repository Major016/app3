<template>
  <!--云手机重启 -->
  <section class="component">
    <el-form :model="form" label-width="20px" ref="model" :rules="rules">
      <el-form-item label=" " prop="reason">
        <el-input
          type="textarea"
          :rows="5"
          placeholder="请输入内容"
          v-model="form.reason"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" :data-btn-id="537">取消</el-button>
      <el-button @click="handleClickSubmit" :data-btn-id="536">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { Emit, Prop, Ref } from "vue-property-decorator";

@Component({
  components: {},
})
export default class CloudPhoneRestart extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;

  private form = {
    reason: "", // 审批意见
  };

  @Ref("model") private model: any; // 表单

  private rules = {
    reason: [{ required: true, message: "请输入内容" }], // 审批意见
  };

  @Emit("close")
  public close() {
    this.model.resetFields(); // 重置表单
  }

  private handleClickSubmit() {
     // 表单验证
    this.model.validate((valid) => {
      if (valid) {
        this.caseFollowSpaceService
          .cloudWorkPhoneOperate({
            reason: this.form.reason, // 审批意见
            workPhoneOpType: "RESTART", // 重启
          })
          .subscribe((res) => {
            if (res !== 422 && res !== 500 && res.msg) {
              this.close(); // 关闭弹窗
              this.model.resetFields(); // 重置表单
              this.$message.success(
                `申请号：${res.msg}；申请成功！请至我的申请查看审批进度。` // 提示
              );
            }
          });
      }
    });
  }
}
</script>

<style lang="less" scoped>
</style>
