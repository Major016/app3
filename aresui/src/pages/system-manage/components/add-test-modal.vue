<template>
  <!--添加考试-->
  <section class="component add-test">
    <el-form
      :model="addModel"
      :rules="rules"
      ref="form"
      label-width="120px"
      class="tableInput"
    >
      <el-form-item label="考试名称：" align="left" prop="name">
        <el-input
          v-model.trim="addModel.name"
          style="width: 90%"
          placeholder="请输入名称，20字以内"
        ></el-input>
      </el-form-item>
      <el-form-item label="试卷编号：" prop="paperNo">
        <el-input
          v-model.trim="addModel.paperNo"
          style="width: 90%"
          placeholder="请输入主题"
        ></el-input>
      </el-form-item>
      <el-form-item
        label="考试有效期："
        prop="expireDate"
        :rules="{
          required: !addModel.lockAccount,
          message: '请选择日期',
        }"
      >
        <el-date-picker
          :editable="false"
          v-model="addModel.expireDate"
          placeholder="请选择日期"
          clearable
          :picker-options="expireDateOptions"
          :disabled="addModel.lockAccount"
          type="date"
          value-format="yyyy-MM-dd"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="是否锁止账号：" align="left" prop="lockAccount">
        <el-checkbox v-model="addModel.lockAccount"></el-checkbox>
        <div class="lock-account-tip">
          注意：勾选后将对参与考试的账号进行锁止，请谨慎勾选！
        </div>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" data-btn-id="595">取消</el-button>
      <el-button @click="commit" data-btn-id="596">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { UserService } from "~/services/management-service/user.service";

@Component({
  components: {},
})
export default class AddTestDialog extends Vue {
  @Dependencies(UserService)
  private userService: UserService;

  private addModel: any = {
    name: "",
    expireDate: undefined,
    lockAccount: false,
    paperNo: "",
  };
  private rules: any = {
    name: [
      { required: true, message: "请输入考试名称", trigger: "blur" },
      { max: 20, message: "长度不能超过20个字符", trigger: "blur" },
    ],
    paperNo: [{ required: true, message: "请输入主题", trigger: "blur" }],
  };

  private expireDateOptions: any = {
    disabledDate(time: Date) {
      // 禁用今日之前的日期
      return time.getTime() < Date.now() - 24 * 60 * 60 * 1000;
    },
    // 如果选择今天，则限制时间不能早于当前时间
    disabledHours() {
      const hours: any = [];
      const now = new Date();
      if (
        this.$refs.picker &&
        this.$refs.picker.date.getDate() === now.getDate()
      ) {
        for (let i = 0; i < now.getHours(); i++) {
          hours.push(i);
        }
      }
      return hours;
    },
    disabledMinutes(h: number) {
      const minutes: any = [];
      const now = new Date();
      if (
        this.$refs.picker &&
        this.$refs.picker.date.getDate() === now.getDate() &&
        h === now.getHours()
      ) {
        for (let i = 0; i < now.getMinutes(); i++) {
          minutes.push(i);
        }
      }
      return minutes;
    },
  };

  @Prop()
  private userList: any;

  @Emit("refreshList")
  public refreshList() {}
  @Emit("close")
  public close() {}

  @Watch("addModel.lockAccount")
  private onLockAccountChange(val: boolean) {
    if (val) {
      this.addModel.expireDate = undefined;
    }
  }

  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const form: any = this.$refs["form"];
    form.validate((valid) => {
      if (!valid) return;
      this.addModel.expireDate = this.addModel.expireDate
        ? this.$filter.dateTimeFormat(this.addModel.expireDate)
        : "";
      const lockAccount = this.addModel.lockAccount;
      this.userService
        .addTest({
          ...this.addModel,
          lockAccount: lockAccount ? "Y" : "N",
          userIdList: this.userList.map((item) => item.id),
        })
        .subscribe((data) => {
          if (typeof data !== "number") {
            this.$message.success("添加成功");
            this.refreshList();
            this.close();
          }
        });
    });
  }
}
</script>
<style lang="less" scoped>
.operate-buttons {
  margin-top: 20px;
  text-align: right;
}
.lock-account-tip {
  color: red;
  font-size: 12px;
  margin-top: 5px;
  text-align: right;
  width: 100%;
}
</style>
