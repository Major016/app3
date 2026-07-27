 <template>
  <section>
    <el-form
      :model="loginModel"
      :rules="rules"
      ref="login-pwd-form"
      @submit.native.prevent
    >
      <el-row class="form-item" justify="center" type="flex">
        <el-form-item label="用户名:">
          {{ userName }}
        </el-form-item>
      </el-row>
      <el-row class="form-item" justify="center" type="flex">
        <el-form-item prop="password">
          <el-input
            placeholder="密码"
            type="password"
            v-model="loginModel.password"
            @keyup.enter.native="handleDebounce"
          >
            <template slot="prefix">
              <svg-icon
                :iconSize="22"
                iconName="mima"
                style="margin-top: 8px"
              ></svg-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-row>
      <el-row v-if="isShowCode" class="form-item" justify="center" type="flex">
        <el-form-item style="width: 58%" prop="code">
          <el-input
            style="width: 100%"
            placeholder="请输入验证码"
            v-model="loginModel.code"
            @keyup.enter.native="handleDebounce"
          >
            <template slot="prefix">
              <svg-icon
                :iconSize="22"
                iconName="verification-code"
                style="margin-top: 8px"
              />
            </template>
          </el-input>
        </el-form-item>
        <el-image
          @click="handleClickImgCode"
          class="imageCode"
          style="width: 100px; height: 40px; margin-left: 20px"
          :src="`data:image/jpg;base64,${code.imgBase64}`"
          fit="cover"
        />
      </el-row>
      <el-row class="form-item" justify="center" type="flex">
        <el-form-item class="remember">
          <el-checkbox class="remember_cb" v-model="remember"
            >记住密码</el-checkbox
          >
        </el-form-item>
      </el-row>
      <el-row justify="center" type="flex">
        <el-form-item
          label-width="0px"
          style="text-align: center; margin-bottom: 10px"
        >
          <el-button @click="onPreviousStep" class="reset-button btn btns"
            >上一步</el-button
          >
          <el-button @click="handleDebounce" :loading="loading" class="btn"
            >登录</el-button
          >
        </el-form-item>
      </el-row>
      <el-row justify="center" type="flex">
        <el-form-item label="更多方式:">
          <a class="face-login-btn" @click="handleFaceLoginDebounce"
            >人脸登录</a
          >
        </el-form-item>
      </el-row>
    </el-form>
  </section>
</template>


<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import debounce from "lodash.debounce";
import { Base64 } from "js-base64";
import { LoginService } from "~/services/management-service/login.service";
import { Dependencies } from "~/core/decorator";
import { StorageService } from "~/utils/storage.service";
import { Watch, Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class LoginPwd extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;
  @Prop() private userName;

  private remember = false;
  private loginForm: any = {};
  private isShowCode = false;
  private loading = false;
  private loginModel: any = {
    password: "",
    code: "",
  };

  private rules: any = {
    password: {
      required: true,
      message: "请输入密码！",
      trigger: "blur",
    },
    code: { required: true, message: "请输入验证码！", trigger: "blur" },
  };

  private code = {
    codeId: "",
    imgBase64: "",
  };

  private handleDebounce = debounce(() => {
    this.submitForm();
  }, 500);

  // 人脸登录
  private handleFaceLoginDebounce = debounce(() => {
    this.$emit("onLoginFace");
  }, 500);

  public async submitForm() {
    this.loginForm = this.$refs["login-pwd-form"];
    if (this.loginForm && typeof this.loginForm.validate === "function") {
      this.loginForm.validate((success) => {
        if (!success) {
          return;
        }
        this.onSetLocalUserPwd(this.remember, this.loginModel.password);
        this.$emit("onLoginPwd", {
          ...this.loginModel,
          codeId: this.code.codeId,
        });
      });
    }
  }

  private onShowCode() {
    this.isShowCode = true;
    this.handleClickImgCode();
  }

  private mounted() {
    const rememberPwd = StorageService.getItem("ares-remeber-pwd");
    if (rememberPwd) {
      this.loginModel = {
        password: Base64.decode(rememberPwd),
      };
      this.remember = true;
    }
  }

  private handleClickImgCode() {
    this.loginService.validCodeGenerate().subscribe((res) => {
      this.code = {
        codeId: res?.codeId ? res?.codeId : "",
        imgBase64: res?.imgBase64 ? res?.imgBase64 : "",
      };
    });
  }

  private onPreviousStep() {
    this.$emit("onFirst");
  }

  // 记住密码
  private onSetLocalUserPwd(remember, pwd) {
    if (remember) {
      localStorage.setItem("ares-remeber-pwd", Base64.encode(pwd));
    } else {
      localStorage.removeItem("ares-remeber-pwd");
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

.face-login-btn {
  color: #409eff;
  text-decoration: underline;
}

.btns {
  background-color: white !important;
  color: #265bb0 !important;
}

.btn {
  width: 173px;
  height: 35px;
  padding: 0px 20px;
}
</style>


