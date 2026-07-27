<template>
  <!--角色管理-新增/修改角色-->
  <section class="component modify-role">
    <el-form :model="addModel" :rules="rules" ref="form" label-width="100px" class="tableInput">
       <el-form-item label="用户名：" align="left" prop="staffUserName">
        <el-select
         @change="changeStaffUserName"
         filterable
         remote
         clearable
         :remote-method="queryUserList"
         :loading="userSelectLoading"
         v-model.trim="addModel.staffUserName"
         :disabled="Object.keys(roleData).length !== 0 ? true : false"
         class="select-wrapper"
         placeholder="请输入用户名搜索">
          <el-option
              v-for="item in filteredUserList"
              :key="item.staffUserName"
              :label="item.staffUserName"
              :value="item.staffUserName">
            </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="员工姓名：" prop="staffRealName">
        <el-input v-model.trim="addModel.staffRealName" :disabled="true" style="width: 90%;"></el-input>
      </el-form-item>
      <el-form-item label="员工工号：" prop="staffNumber">
        <el-input v-model.trim="addModel.staffNumber" :disabled="true" style="width: 90%;"></el-input>
      </el-form-item>
      <el-form-item label="手机供应商：" align="left" prop="mobileSupplier">
        <el-select v-model="addModel.mobileSupplier" class="select-wrapper">
          <el-option v-for="item in supplierList" :key="item" :label="item" :value="item"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="手机账号：" prop="mobileAccount">
        <el-input v-model.trim="addModel.mobileAccount" style="width: 90%;"></el-input>
      </el-form-item>
      <el-form-item label="设备号：" prop="mobileAccount">
        <el-input v-model.trim="addModel.deviceId" style="width: 90%;"></el-input>
      </el-form-item>
      <el-form-item label="卡槽1手机号：" prop="mobileNumber">
        <el-input placeholder="请输入卡槽1手机号" v-model.trim="addModel.mobileNumber" style="width: 90%;"></el-input>
      </el-form-item>
      <el-form-item label="卡槽2手机号：" prop="mobileNumber2">
        <el-input  placeholder="请输入卡槽2手机号" v-model.trim="addModel.mobileNumber2" style="width: 90%;"></el-input>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="commit">保存</el-button>
      <el-button @click="close">取消</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Getter } from "vuex-class";
import { PhoneAccountService } from "~/services/domain-service/phone-account-service";
import { LoginService } from "~/services/management-service/login.service";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {}
})
export default class PhoneAccountConfiglist extends Vue {
  @Getter
  private isSupperAdmin: boolean;
  @State
  private companyList: any;
  @State
  private userData: any;

  @Dependencies(PhoneAccountService)
  private PhoneAccountService: PhoneAccountService;

  @Dependencies(LoginService)
  private loginService: LoginService;

  @State
  private userToken: string;

  @Prop({ type: Object })
  private roleData: any;

  @Prop({ type: Array })
  private supplierList: any;

  private addModel: any = {
    staffUserName: "",
    mobileSupplier: "",
    mobileAccount: "",
    mobileNumber: "",
    mobileNumber2: "",
    staffRealName: "",
    staffNumber: "",
  };

  private userSelectLoading = false;
  private filteredUserList: any[] = [];

  private rules: any = {
    staffUserName: [{ required: true, message: "请选择用户名", trigger: "blur" }],
    mobileSupplier: [{ required: true, message: "请选择手机供应商", trigger: "blur" }],
    mobileAccount: [{ required: true, message: "请输入手机账号", trigger: "change" }],
    mobileNumber: [
      {
        validator: (rule, value, callback) => {
          if (/^\s*1\d{10}\s*$/.test(value) || !value) {
            callback();
          } else {
            callback(new Error("请输入正确的手机号"))
          }
        },
        trigger: "blur"
      }
    ],
    mobileNumber2: [
      {
        validator: (rule, value, callback) => {
          if (/^\s*1\d{10}\s*$/.test(value) || !value) {
            callback();
          } else {
            callback(new Error("请输入正确的手机号"))
          }
        },
        trigger: "blur"
      }
    ],
  };
  @Emit("refreshList")
  public refreshList () { }
  @Emit("close")
  public close () { }

  private mounted() {
    const form: any = this.$refs["form"];
    form.resetFields();
    this.addModel = this.roleData && Object.keys(this.roleData).length !== 0 ? this.roleData : this.addModel;
  }

  /**
   * 查询用户列表（远程搜索）
   */
  private queryUserList(query: string) {
    if (!query) {
      this.filteredUserList = [];
      return;
    }
    this.userSelectLoading = true;
    this.PhoneAccountService.getUserInfoByUserName({ userName: query }).subscribe(res => {
        this.userSelectLoading = false;
        if (res && Array.isArray(res)) {
           this.filteredUserList = Array.isArray(res) ? res : [];
        }
      });
  }



  /**
   * 提交验证并并与数据库交互
   */
  private commit () {
    const Form: any = this.$refs["form"];
    Form.validate(valid => {
      if (!valid) return;
      const val1 = this.addModel.mobileNumber
      const val2 = this.addModel.mobileNumber2
      if (!val1 && !val2) {
        this.$message({ type: 'error', message: '卡槽1手机号和卡槽2手机号不能同时为空' });
        return;
      }
      if (val1 && val2 && val1 === val2) {
        this.$message({ type: 'error', message: '两个卡槽手机号不能相同，请检查！' });
        return;
      }

      // mobileNumber/mobileNumber2 为空时不传递该字段到服务端
      if (!val1) delete this.addModel.mobileNumber;
      if (!val2) delete this.addModel.mobileNumber2;

      // 判断新增或编辑
      if (Object.keys(this.roleData).length !== 0) {
        this.updateRole();
      } else {
        this.addRole();
      }
    })
  }

  /**
   * 新增角色
   */
  private addRole (): boolean {
    this.PhoneAccountService.createRole(this.addModel).subscribe(
      (data) => {
        this.refreshUserDataIfSelf();
        this.addModel = {
          roleName: "",
          roleStatus: "",
          description: "",
          id: ""
        };
        this.refreshList();
        this.close();
      }
    );
    return true;
  }

  /**
   * 修改角色
   */
  private updateRole (): boolean {
    this.PhoneAccountService.editRole(this.addModel).subscribe(
      (data) => {
        this.refreshUserDataIfSelf();
        this.addModel = {
          roleName: "",
          roleStatus: "",
          description: "",
          id: ""
        };
        this.refreshList();
        this.close();
      }
    );
    return true;
  }
  private changeStaffUserName(e) {
    if(!e){
      this.addModel.staffRealName = '';
      this.addModel.staffNumber = ''
    }else{
      this.filteredUserList.map((item) => {
        if (item.staffUserName && item.staffUserName === e) {
          this.addModel.staffRealName = item.staffRealName;
          this.addModel.staffNumber = item.staffNumber;
        }
      });
    }

  }

  /**
   * 若修改的是当前登录用户的信息，重新获取用户数据以刷新 Store
   */
  private refreshUserDataIfSelf() {
    if (this.addModel.staffUserName === this.userData.userName) {
      this.loginService.getUserByToken(this.userToken).subscribe((user) => {
        if (typeof user === 'object') {
          this.$store.dispatch('updateUserLoginData', user);
        }
      });
    }
  }
}
</script>

<style lang="less" scoped>
.select-wrapper {
  width: 90%;
}
.select-wrapper /deep/ .el-input {
  width: 100% !important;
}
</style>
