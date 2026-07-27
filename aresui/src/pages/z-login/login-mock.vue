 <template>
  <section>
    <el-form :model="loginModel" :rules="rules" ref="login-mock-form"  @submit.native.prevent>
      <el-row
        class="form-item"
        justify="center"
        style="margin-top: 20px"
        type="flex"
      >
        <el-form-item label="用户名">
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
      <el-row class="form-item" justify="center" type="flex">
        <el-form-item class="remember">
          <el-checkbox class="remember_cb" v-model="remember"
            >记住密码</el-checkbox
          >
        </el-form-item>
      </el-row>
      <el-row justify="center" type="flex">
        <el-form-item label-width="0px" style="text-align: center">
          <el-button @click="onPreviousStep" class="reset-button btn btns"
            >上一步</el-button
          >
          <el-button @click="handleDebounce"  class="btn"
            >登录</el-button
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
import { Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class LoginFirst extends Vue {
  @Prop() private userName;

  private remember = false;
  private loginForm: any = {};
  private loginModel: any = {
    password: "",
  };

  private rules: any = {
    password: {
      required: true,
      message: "请输入密码！",
      trigger: "change",
    },
  };

  private handleDebounce = debounce(() => {
    this.loginForm = this.$refs["login-mock-form"];
    if (this.loginForm && typeof this.loginForm.validate === "function") {
      this.loginForm.validate((success) => {
        if (!success) {
          return;
        }
        this.$message.error("用户名或密码错误！");
      });
    }
  }, 500);

  private onPreviousStep() {
    this.$emit("onFirst");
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

.btn {
  width: 173px;
  height: 35px;
  padding: 0px 20px;
}
</style>

