 <template>
  <section>
    <el-form :model="model" :rules="rules" ref="login-face-form"  @submit.native.prevent>
      <el-row
        class="form-item chinese-use-name-item"
        justify="center"
        style="margin-top: 20px"
        type="flex"
      >
        <el-form-item label="本人姓名">
          <el-tooltip
            effect="dark"
            content="若非本人姓名，请检查用户名或联系运营人员"
            placement="top"
            ><i class="el-icon-question" style="color: #0064bf"></i></el-tooltip
          >：
          {{ chineseUserName }}
        </el-form-item>
      </el-row>
      <el-row class="form-item" justify="center" type="flex">
        <el-form-item prop="idNumber">
          <el-input
            auto-complete="off"
            placeholder="身份证号码"
            v-model="model.idNumber"
            @keyup.enter.native="handleDebounce"
          >
          </el-input>
        </el-form-item>
      </el-row>
      <el-row justify="center" type="flex">
        <el-form-item label-width="0px" style="text-align: center;margin-top:10px;">
          <el-button @click="onPreviousStep" class="reset-button btn btns"
            >上一步</el-button
          >
          <el-button
            @click="handleDebounce"
            :loading="loading"
            class="btn"
            :disabled="!chineseUserName"
            >下一步</el-button
          >
        </el-form-item>
      </el-row>

      <el-row
        class="form-item"
        justify="center"
        type="flex"
        v-show="contractSign === 'NO'"
      >
        <el-form-item class="rememberUser">
          <el-checkbox class="remember_cb" v-model="agreeSign"
            >我已阅读并同意签署</el-checkbox
          >
          <a class="face-agreement" @click="viewAgreementContent">{{
            faceAgreementObj.name
          }}</a>
        </el-form-item>
      </el-row>
    </el-form>
  </section>
</template>


<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import debounce from "lodash.debounce";
import { Dependencies } from "~/core/decorator";
import { LoginService } from "~/services/management-service/login.service";
import { Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class LoginFace extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Prop() private chineseUserName;
  @Prop() private userName;
  @Prop() private contractSign;
  @Prop() private faceAgreementObj;

  private loginForm: any = {};
  private loading = false;
  private agreeSign = false;
  private model: any = {
    idNumber: "",
  };
  private rules: any = {
    idNumber: [
      {
        required: true,
        message: "请输入身份证号码！",
        trigger: "blur",
      },
      {
        pattern: /^(?:\d{15}|\d{18}|\d{17}[\dXx])$/,
        message: "身份证号码格式不正确！",
        trigger: "blur",
      },
    ],
  };

  private handleDebounce = debounce(() => {
    this.onLogin();
  }, 500);

  private onPreviousStep() {
    this.$emit("onFirst");
  }

  private onLogin() {
    this.loginForm = this.$refs["login-face-form"];
    this.loginForm.validate((success) => {
      if (!success) {
        return;
      }
      if (this.contractSign === "NO" && !this.agreeSign) {
        this.$message.error("请勾选协议");
        return;
      }
      const req = {
        callbackUrl: `${window.location.origin}/aresui/loginLoading?userName=${this.userName}`,
        userName: this.userName,
        idCard: this.model.idNumber,
        ...(this.agreeSign && {
          agreeSign: "YES",
        }),
      };
      this.toFaceRecognize(req);
    });
  }

  private toFaceRecognize(reqData) {
    this.loading = true;
    this.loginService.faceRecognizeUrl(reqData).subscribe((res) => {
      this.loading = false;
      if (typeof res === "number") {
        return;
      }
      location.href = res?.data?.url;
    });
  }

  private viewAgreementContent() {
    const newWindow = window.open("", "_blank");
    if (newWindow) {
      newWindow.document.write(this.faceAgreementObj?.content);
      newWindow.document.close();
    } else {
      alert("无法打开新标签页，请检查浏览器设置。");
    }
  }
}
</script>

<style lang="less" scoped>
.el-form-item {
  width: 366px;
  height: 44px;
}

.form-item {
  height: 55px;
}

.remember_cb {
  color: #333;
}

.btns {
  background-color: white !important;
  color: #265bb0 !important;
}

.face-agreement {
  color: #409eff;
}

.btn {
  width: 173px;
  height: 35px;
  padding: 0px 20px;
}

.chinese-use-name-item .el-form-item__label {
  padding: 0 2px 0 0 !important;
}
</style>


<style lang="less" >
.login-form .chinese-use-name-item .el-form-item__label {
  padding: 0 2px 0 0 !important;
}

.rememberUser .el-checkbox__input.is-checked + .el-checkbox__label {
  color: #333 !important;
}
</style>
