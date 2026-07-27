<template>
  <!--分配云手机账号-->
  <section class="component add-cloud-phone-account">
    <el-form
      :model="addModel"
      :rules="rules"
      ref="form"
      label-width="100px"
      class="tableInput"
    >
      <el-form-item label="员工姓名：" align="left" prop="realName">
        <el-input
          v-model.trim="addModel.realName"
          :disabled="true"
          style="width: 90%"
        ></el-input>
      </el-form-item>
      <el-form-item label="用户名：" prop="userName">
        <el-input
          v-model.trim="addModel.userName"
          :disabled="true"
          style="width: 90%"
        ></el-input>
      </el-form-item>
      <el-form-item label="云手机账号：" prop="mobileAccount">
        <el-input
          v-model.trim="addModel.mobileAccount"
          style="width: 90%"
        ></el-input>
      </el-form-item>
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
import { State, Getter } from "vuex-class";
import { CloudPhoneAccountService } from "~/services/domain-service/cloud-phone-account-service";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class AddPhoneAccount extends Vue {
  @Dependencies(CloudPhoneAccountService)
  private CloudPhoneAccountService: CloudPhoneAccountService;

  @Prop({ type: Object })
  private addData: any;

  private addModel: any = {
    realName: "",
    userName: "",
    mobileAccount: "",
  };

  private rules: any = {
    mobileAccount: [
      // { required: true, message: "请输入云手机账号", trigger: "change" },
      {
        required: true,
        validator: (rule, value, callback) => {
          if(!value){
            callback(
              new Error("请输入云手机账号")
            );
          }
          if (
            /^[A-Za-z0-9!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/? ]{1,100}$/.test(
              value
            )
          ) {
            callback();
          } else {
            callback(
              new Error("仅限大小写字母、阿拉伯数字、半角符号，至多100字！")
            );
          }
        },
        trigger: "blur",
      },
    ],
  };

  @Emit("refreshList")
  public refreshList() {}

  @Emit("close")
  public close() {}

  private mounted() {
    if (this.addData) {
      this.addModel = { ...this.addData };
    }
  }

  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const form: any = this.$refs["form"];
    form.validate((valid) => {
      if (valid) {
        const { userName, mobileAccount } = this.addModel;
        this.CloudPhoneAccountService.addMobileAccount({
          userName,
          mobileAccount,
        }).subscribe((res) => {
          if (!res) {
            this.$message({
              type: "success",
              message: "分配成功!",
            });

            this.close();
            this.refreshList();
          }
        });
      }
    });
  }
}
</script>

<style lang="less" scoped>
.operate-buttons {
  margin-top: 20px;
  text-align: right;
}
</style>
