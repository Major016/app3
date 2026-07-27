<template>
  <!--基本信息-->
  <div class="page">
    <el-form :rules="rules" :model="easyModel" ref="easy-form-list" label-width="100px" align="left">
      <el-row>
        <el-col :span="12">
          <el-form-item label="组织机构：" prop="deptId">
            <el-cascader v-model="easyModel.deptId" :options="departmentData" :props="{ value: 'id', label: 'deptName', checkStrictly: true }" :show-all-levels="false" @change="orgChange"></el-cascader>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用户名：" prop="userName">
            <el-input :disabled="operationType.DEFAULT === 'OPERATION_EDIT' && editFlag ? true : false" v-model.trim="easyModel.userName" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="姓名：" prop="realName">
            <el-input :disabled="operationType.DEFAULT === 'OPERATION_EDIT' && editFlag ? true : false" v-model.trim="easyModel.realName" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工号：" prop="employeeNumber">
            <el-input :disabled="operationType.DEFAULT === 'OPERATION_EDIT' && editFlag ? true : false" v-model.trim="easyModel.employeeNumber" size="small" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="职场：" prop="jobMarket">
            <el-select clearable :disabled="operationType.DEFAULT === 'OPERATION_EDIT' && editFlag ? true : false" v-model="easyModel.jobMarket" size="small">
              <el-option v-for="item in workPlace" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
<!--        <el-col :span="12">-->
<!--          <el-form-item label="手机号码：" prop="phone">-->
<!--            <el-input v-model.trim="easyModel.phone" size="small" :maxlength="11"></el-input>-->
<!--          </el-form-item>-->
<!--        </el-col>-->
        <el-col :span="12">
          <el-form-item label="邮箱：" prop="userEmail">
            <el-input :disabled="operationType.DEFAULT === 'OPERATION_EDIT' && editFlag ? true : false" v-model.trim="easyModel.userEmail" size="small"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="状态：" prop="userStatus">
            <el-select clearable v-model="easyModel.userStatus" size="small" @change="changeUserStatus">
              <el-option label="在职" value="ONTHEJOB"></el-option>
              <el-option label="离职" value="DIMISSION"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否管理员：" prop="isAdmin">
            <el-select clearable v-model="easyModel.isAdmin" size="small">
              <el-option v-for="item in administrator" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="业务类型：" prop="businessType">
            <el-select clearable v-model="easyModel.businessType" size="small">
              <el-option label="催收" value="COLLECTION"></el-option>
              <el-option label="调解" value="MEDIATION"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col v-if="isCollection" :span="12" key="userType">
          <el-form-item label="人员类型：" prop="userType">
            <el-select clearable v-model="easyModel.userType" size="small">
              <el-option v-for="item in personnelType" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col v-if="isMediation"  :span="12" key="'hangingNetFlag">
            <el-form-item label="是否挂网：" prop="hangingNetFlag">
              <el-select clearable v-model="easyModel.hangingNetFlag" size="small">
                <el-option label="是" value="1"></el-option>
                <el-option label="否" value="0"></el-option>
              </el-select>
            </el-form-item>
        </el-col>
      </el-row>
      <el-row v-if="isCollection">
        <el-col :span="12">
          <el-form-item label="坐席辅助类型：" prop="callAssistType">
            <el-select v-model="easyModel.callAssistType" size="small">
              <el-option v-for="{ index, name, code } in $dict.getDictData(
                'CallAssistType'
              )" :key="index" :label="name" :value="code"></el-option>
              <!-- <el-option label="实时坐席辅助" value="SYNC_ASSIST"></el-option>
              <el-option label="离线坐席辅助" value="OFFINE_ASSIST"></el-option>
              <el-option label="不参与" value="NO_ASSIST"></el-option> -->
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职时间：" prop="entryTime">
            <el-date-picker value-format="yyyy/MM/dd" v-model="easyModel.entryTime" type="date" placeholder="yyyy-mm-dd">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row v-if="isMediation" key="expertiseAreas">
        <el-col :span="12">
          <el-form-item label="擅长领域：" prop="expertiseAreas">
            <el-select clearable v-model="easyModel.expertiseAreas" size="small" multiple collapse-tags>
              <el-option v-for="item in expertiseAreasList" :key="item.paramCode" :label="item.paramName"
                  :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
     <el-row>
        <el-col :span="12">
          <el-form-item label="登录方式：" prop="loginWay">
            <el-select v-model="easyModel.loginWay" size="small">
              <el-option v-for="{ index, name, code } in $dict.getDictData(
                'LoginWay'
              )" :key="index" :label="name" :value="code"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Mutation, Getter, namespace } from "vuex-class";
import { UserService } from "~/services/management-service/user.service";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

const systemManageModule = namespace("system-manage");

const validUserName = (rule, value, callback) => {
  if (/^[0-9a-zA-Z]+$/.test(value)) {
    callback();
  } else {
    callback(new Error("只能输入字母和数字"));
  }
}

const validProportion = (rule, value, callback) => {
  if (/^\d+(\.\d{1})?$/.test(value)) {
    callback();
  } else {
    callback(new Error("请精确到小数点后一位"));
  }
}

@Component({
  components: {}
})
export default class AddUserEasyinfo extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(UserService)
  private userService: UserService;

  @Prop({ type: Array, default: () => [] }) private departmentData;
  @Prop({ type: Array, default: () => [] }) private departmentList;
  @Prop()
  private deptId: any;
  @Prop()
  private editFlag: any;
  @Prop()
  private password: any;
  @State
  private companyList: any;
  @systemManageModule.State
  private orgInfo;
  @State
  private userData;
  @Prop() private userObj: any;
  @Prop() private operationType;
  @Prop() private easyModel;
  @Prop() private changeUserStatus;
  private deptIds: any = [];
  private personnelType: any = [];
  private workPlace: any = [];
  private administrator = [
    { value: "1", label: "是" },
    { value: "0", label: "否" }
  ];
  private expertiseAreasList: any = []; // 擅长领域下拉项
  private rules: any = {
    userName: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
    ],
    deptId: [
      { required: true, message: '请选择组织机构', trigger: 'change' },
    ],
    realName: [
      { required: true, message: "请输入姓名", trigger: "blur" },
    ],
    employeeNumber: [
      { required: true, message: '请输入工号', trigger: 'blur' }
    ],
    idCard: [
      { required: true, message: "请输入身份证号", trigger: "blur" },
      {
        message: "请输入正确的身份证号码",
        trigger: "blur",
        validator: this.$validator.idCard
      }
    ],
    phone: [
      {
        message: "请输入正确的手机号码",
        validator: this.$validator.phoneNumber,
        trigger: "blur"
      }
    ],
    userEmail: [
      {
        validator: this.$validator.email,
        trigger: "blur"
      }
    ],
    isAdmin: [
      { required: true, message: '请选择管理员状态', trigger: 'change' }
    ],
    callAssistType: [
      { required: true, message: '请选择坐席辅助类型', trigger: 'change' }
    ],
    caseSwitch: [
      { required: true, message: '请选择分案开关', trigger: 'change' }
    ],
    proportion: [
      { required: true, message: '请输入分案系数' },
      { validator: validProportion, trigger: "blur" }
    ],
    userStatus: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ],
    entryTime: [
      { required: true, message: '请选择入职时间', trigger: 'change' }
    ],
    businessType: [
      { required: true, message: '请选择业务类型', trigger: 'change' }
    ],
    hangingNetFlag: [
      { required: true, message: '请选择是否挂网', trigger: 'change' }
    ],
    expertiseAreas: [
      { required: true, message: '请选择擅长领域', trigger: 'change' }
    ],
     loginWay: [
      { required: true, message: '请选择登录方式', trigger: 'blur' }
    ],
  };

  // 业务类型-催收
  get isCollection(): boolean {
    return this.easyModel.businessType === 'COLLECTION';
  }
  // 业务类型-调解
  get isMediation(): boolean {
    return this.easyModel.businessType === 'MEDIATION';
  }

  private created() {
    this.getConstant();
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "personnelType", paramStatus: 1 }).subscribe(res => {
      this.personnelType = Array.isArray(res.content) ? res.content : [];
    })
    this.constantConfigService.queryConstant({ parentParamCode: "workPlace", paramStatus: 1 }).subscribe(res => {
      this.workPlace = Array.isArray(res.content) ? res.content : [];
    })
    /** 获取擅长领域下拉 */
    this.constantConfigService.queryConstant({ parentParamCode: "expertiseAreas", paramStatus: 1 }).subscribe(res => {
      this.expertiseAreasList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private dataHandler () {
    //   重置form表单
    const addForm: any = this.$refs["easy-form-list"];
    addForm.resetFields();
  }

  private validate() {
    const addForm: any = this.$refs["easy-form-list"];
    addForm.validate(valid => {
      if (!valid) return false;
      return true;
    });
  }

  private findObjectById(tree, id) {
    for (const node of tree) {
      if (node.id === id) {
        return node;
      }

      if (Array.isArray(node.children)) {
        const foundInChildren = this.findObjectById(node.children, id);
        if (foundInChildren !== undefined) {
          return foundInChildren;
        }
      }
    }
    return undefined;
  }

  /**
   * 机构改变
   */
  private orgChange (e) {
    this.deptIds = e
    if (this.deptIds.length < 1) {
      return;
    }
    const deptId = this.deptIds[this.deptIds.length - 1];
    const deptModel = this.findObjectById(this.departmentList,deptId);
    this.easyModel.department = deptModel;
    this.easyModel.deptCode = deptModel.deptCode;
    this.easyModel.deptId = deptId;
  }
}
</script>
<style lang="less" scoped>
.data-grid {
  margin-bottom: 10px;
}

.pad {
  padding-bottom: 10px;
  font-weight: bold;
}

.el-select-dropdown__item.selected {
  font-weight: normal;
}
.staffType {
  margin: 0 0 20px
}
</style>
