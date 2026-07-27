<template>
  <section class="component work-password">
    <el-form :model="passwordModel" :rules="rules" ref="password-form" label-width="120px" class="text-left">
      <el-form-item label="旧密码" prop="oldPassword">
        <el-input type="password" v-model="passwordModel.oldPassword" auto-complete="off" style="width: 420px;"></el-input>
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword" style="margin-bottom: 5px;" class="new-password">
        <el-input type="password" v-model="passwordModel.newPassword" auto-complete="off" style="width: 420px;"></el-input>
        <div style="font-size: 12px; color: #606266;">8-12位，至少包含三种不同类型的字符（字母大小写、数字以及特殊字符）</div>
      </el-form-item>
      <el-form-item label="确认新密码" prop="confirmPassword">
        <el-input type="password" v-model="passwordModel.confirmPassword" style="width: 420px;"></el-input>
      </el-form-item>
    </el-form>
    <el-row type="flex" justify="center" style="margin-top:40px">
      <el-button v-if="!isHidden" @click="close" data-btn-id="498">取消</el-button>
      <el-button @click="confirm" data-btn-id="497">确定</el-button>
    </el-row>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { LoginService } from "~/services/management-service/login.service";
import { Emit, Prop } from "vue-property-decorator";
import { Form } from "element-ui";
import { State } from "vuex-class";
import md5 from "md5";

@Component({
  components: {}
})
export default class WorkPassword extends Vue {
  @Dependencies(LoginService)
  private loginService: LoginService;

  @State private userData;

  @Prop({ default: false }) private isHidden;

  private passwordForm: Form;
  private passwordModel: any = {
    oldPassword: "",
    newPassword: "",
    confirmPassword: '',
  };

  // 数据校验规则
  private rules: any = {
    oldPassword: [
      { required: true, message: "请输入原密码", trigger: "blur" },
      // {
      //   min: 6,
      //   max: 8,
      //   message: "密码长度不能小于6位大于8位",
      //   trigger: "blur"
      // }
    ],
    newPassword: [
      { required: true, message: "请输入新密码", trigger: "blur" },
      { validator: this.validateNewPassword, trigger: "blur" },
      {
        min: 8,
        max: 12,
        message: "密码长度不能小于8位大于12位",
        trigger: "blur"
      }
    ],
    confirmPassword: [
      { required: true, message: "请再次输入新密码", trigger: "blur" },
      { validator: this.validatePassword, trigger: "blur" },
      {
        min: 8,
        max: 12,
        message: "密码长度不能小于8位大于12位",
        trigger: "blur"
      }
    ]
  };

  @Emit("close")
  private close() {
    this.reset();
  }

  private reg(str, rStr) {
    const reg = new RegExp(rStr);
    return reg.test(str)
  }

  /**
   * 验证新密码
   */
  private validateNewPassword(rule, value, callback) {
    if (!(value.length >=8 && value.length <= 12)) {
      callback(new Error("请输入8-12位密码"));
    }
    if(/^(?![A-Za-z]+$)(?![A-Z\d]+$)(?![A-Z\W]+$)(?![a-z\d]+$)(?![a-z\W]+$)(?![\d\W]+$)\S{8,12}$/.test(value)){
      callback();
    } else {
      callback(new Error("密码至少包含三种不同类型的字符（字母大小写、数字以及特殊字符）"));
    }
  }

  /**
   * 验证密码
   */
  private validatePassword(rule, value, callback) {
    const pwd = this.passwordModel.newPassword;
    const repwd = this.passwordModel.confirmPassword;

    if (pwd !== "" && repwd !== "" && pwd !== repwd) {
      callback(new Error("请确认两次输入密码是否一致"));
    } else {
      callback();
    }
  }

  /**
   * 确定
   */
  private confirm() {
    this.passwordForm.validate(valid => {
      if (!valid) {
        return false;
      }
      if (this.passwordModel.oldPassword === this.passwordModel.newPassword) {
        this.$message.info('新密码和原始密码相同')
        return false
      }
      const oldPassword = md5(this.passwordModel.oldPassword);
      const newPassword = md5(this.passwordModel.newPassword);
      this.loginService.updatePassword({ oldPassword, newPassword, userId: this.userData.id })
      .subscribe(data => {
          if (data !== 422 && data !== 403 && data !== 409 && data !== 500) {
            this.$message.success("修改密码成功，请重新登录");
            this.close();
            this.$router.push("/");
          }
        }
      );
    });
  }

  private reset() {
    this.passwordForm.resetFields();
  }

  private mounted() {
    this.passwordForm = this.$refs["password-form"] as Form;
  }
}
</script>

<style lang="less">
.new-password .el-form-item__error {
  position: relative !important;
}
</style>
