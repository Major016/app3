<template>
  <!--新增用户-->
  <div class="page">
    <el-radio-group class="staffType" v-model="staffType" size="mini" @change="tabChange">
      <el-radio-button label="easyInfo">基本信息</el-radio-button>
      <!-- editFlag代表 有北森信息，OPERATION_EDIT代表 编辑页 -->
      <el-radio-button label="orbInfo" v-if="editFlag && operationType.DEFAULT === 'OPERATION_EDIT'">北森信息</el-radio-button>
      <el-radio-button label="lifeInfo">生命周期</el-radio-button>
      <el-radio-button label="charaInfo">特征信息</el-radio-button>
      <el-radio-button label="partcaseInfo">分案信息</el-radio-button>
    </el-radio-group>
    <add-user-easyinfo :departmentList="departmentList" :departmentData="departmentData" :editFlag="editFlag" :operationType="operationType" v-show="staffType==='easyInfo'" ref="easy-form" :easyModel="easyParams" :changeUserStatus="changeUserStatus"></add-user-easyinfo>
    <add-user-orbinfo v-if="editFlag" v-show="staffType==='orbInfo'" :easyModel="orbParams"></add-user-orbinfo>
    <add-user-lifeinfo :userObj="userObj" :lifeCycle="lifeCycle" :constantMap="constantMap" v-show="staffType==='lifeInfo'" :easyModel="fieldCodeList"></add-user-lifeinfo>
    <add-user-charainfo :feature="feature" :constantMap="constantMap" v-show="staffType==='charaInfo'" :easyModel="fieldCodeList"></add-user-charainfo>
    <add-user-partcaseinfo ref="easy-form-partcaseinfo" :constantMap="constantMap" v-show="staffType==='partcaseInfo'" :easyModel="easyParams"></add-user-partcaseinfo>
    <div class="confirm-button">
      <el-button @click="emitClose">取消</el-button>
      <el-button @click="addUserCommit">确定</el-button>
    </div>
  </div>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Mutation, Getter, namespace } from "vuex-class";
import { UserService } from "~/services/management-service/user.service";
import { Emit, Prop, Watch } from "vue-property-decorator";
import AddUserEasyinfo from "./add-user-easyinfo.vue";
import AddUserOrbinfo from "./add-user-orbinfo.vue";
import AddUserLifeinfo from "./add-user-lifeinfo.vue";
import AddUserCharainfo from "./add-user-charainfo.vue";
import AddUserPartcaseinfo from "./add-user-partcaseinfo.vue";
import { CALL_ASSIST_TYPE } from '~/config/enum.config';
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

const systemManageModule = namespace("system-manage");

const validProportion = (rule, value, callback) => {
  if (/^\d+(\.\d{1})?$/.test(value)) {
    callback();
  } else {
    callback(new Error("请精确到小数点后一位"));
  }
}

@Component({
  components: {
    AddUserEasyinfo,
    AddUserOrbinfo,
    AddUserLifeinfo,
    AddUserCharainfo,
    AddUserPartcaseinfo
  }
})
export default class AddUser extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(UserService)
  private userService: UserService;

  @Prop({ type: Array, default: () => [] }) private departmentData;
  @Prop({ type: Array, default: () => [] }) private departmentList;
  @Prop() private deptId: any;
  @Prop() private password: any;

  @State private companyList: any;
  @systemManageModule.State
  private orgInfo;
  @State
  private userData;
  @Prop() private userObj: any;
  @Prop() private operationType;
  private show: boolean = false; // 隐藏经办代号
  private editFlag: boolean = false; // 编辑时控制基本信息是否禁用
  private staffType = 'easyInfo';
  private constantMap: any = {};
  private lifeCycle: any = [];
  private feature: any = [];
  private easyParams: any = {
    deptId: "",
    userName: "",
    realName: "",
    employeeNumber: "",
    phone: "",
    userEmail: "",
    isAdmin: "0",
    userStatus: "",
    userType: "1",
    jobMarket: "",
    entryTime: "",
    callAssistType: CALL_ASSIST_TYPE.NO_ASSIST,
    caseSwitch: "OPEN",
    proportion: "",
    businessType: "COLLECTION", // 业务类型
    hangingNetFlag: "", // 是否挂网
    expertiseAreas: [], // 擅长领域
    loginWay:"FACE"
  };
  private orbParams: any = {
    deptId: "",
    userName: "",
    realName: "",
    employeeNumber: "",
    phone: "",
    userEmail: "",
    isAdmin: "",
    userStatus: "",
    userType: "1",
    jobMarket: "",
    entryTime: "",
    caseSwitch: "",
    proportion: ""
  };
  private fieldCodeList: any = {};
  private deptIds: any = [];

  @Emit("close") private emitClose () { }
  @Emit("refreshData") private emitRefreshData () { }

  private created() {
    this.getConstant();
  }

  /**
   * 编辑时初始化页面
   */
  private refreshData () {
    const fieldCodeList: object = {};
    (this.userObj.fieldCodeList || []).map((item) => {
      fieldCodeList[item.fieldCode] = item.fieldValue;
    });
    this.fieldCodeList = fieldCodeList;
    this.show = true;
    this.easyParams = { ...this.userObj, isAdmin: this.userObj.isAdmin !== undefined ? String(this.userObj.isAdmin) : '' };
    this.easyParams = {
      ...this.easyParams,
      entryTime: this.easyParams?.entryTime?.replace(/\-/g, '/')
    }
    // this.easyParams.deptId = this.deptId;
  }

  /**
   * 新增初始化页面
   */
  private refresh (dept) {
    // const addForm: any = (this.$refs["easy-form"] as any).$refs["easy-form-list"];
    // addForm.dataHandler();
    // this.fieldCodeList = {};
    this.easyParams.deptId = this.deptId;
    this.show = false;
  }

  private getConstant() {
    const getCont: any = (parentParamCode, flag) => {
      this.constantConfigService.queryConstant({ parentParamCode, paramStatus: 1 }).subscribe(data => {
        if (flag) {
          data.content.map((i) => {
            getCont(i.paramCode);
          });
        }
        this.$set(this.constantMap, parentParamCode, data.content);
      });
    }
    this.constantConfigService.getFieldConfigs({ page: 'life_cycle' }).subscribe(res => {
      if(!res || !Array.isArray(res)) return;
      res.map((item) => {
        if (item.constantCode) {
          item.isParent ? getCont(item.constantCode, true) : getCont(item.constantCode);
        }
      });
      getCont('caseDiscount');
      this.lifeCycle = res;
    });
    this.constantConfigService.getFieldConfigs({ page: 'feature' }).subscribe(res => {
      if(!res || !Array.isArray(res)) return;
      res.map((item) => {
        if (item.constantCode) {
          getCont(item.constantCode);
        }
      });
      this.feature = res;
    });
    if (this.operationType.DEFAULT === "OPERATION_EDIT") {
      this.refreshData();
      this.getInnerssoUser(this.userObj.userName);
    } else {
      this.fieldCodeList = {};
      this.easyParams = {
        deptId: "",
        userName: "",
        realName: "",
        employeeNumber: "",
        phone: "",
        userEmail: "",
        isAdmin: "0",
        userStatus: "",
        userType: "",
        jobMarket: "",
        entryTime: "",
        callAssistType: CALL_ASSIST_TYPE.NO_ASSIST,
        caseSwitch: "OPEN",
        proportion: "",
        businessType: "COLLECTION", // 业务类型
        hangingNetFlag: "", // 是否挂网
        expertiseAreas: [], // 擅长领域
        loginWay:"FACE"
      };
    }
  }

  private tabChange(tab) {
    if (tab === 'orbInfo' && this.easyParams.userName) {
      this.getInnerssoUser();
    }
  }

  // 获取北森信息
  private getInnerssoUser(userName?) {
    const list: any = [
      'userName', 'employeeNumber', 'realName',
      'email', 'city',
      'sex', 'dept', 'resignationTime', 'secondEntry',
      'email', 'userUid', 'userEmail',
      'entryTime', 'active',
    ];
    this.constantConfigService.getInnerssoUser({ userName: userName ? userName : this.easyParams.userName }).subscribe(data => {
      this.editFlag = data.userUid && this.operationType.DEFAULT === "OPERATION_EDIT" ? true : false;
      this.orbParams = {};
      data = {
        ...data,
        employeeNumber: data.empNo,
        realName: data.fullName,
        userEmail: data.email,
      }
      if (data.active === 0) {
        data.userStatus = 'DIMISSION';
      } else if (data.active === 1) {
        data.userStatus = 'ONTHEJOB';
      }
      list.map((item) => {
        if(data[item] !== undefined) {
          // this.easyParams[item] = data[item];
          this.orbParams[item] = data[item];
        }
      });
    });
  }

  private changeUserStatus(val) {
    if (val === 'DIMISSION') {
      this.easyParams.caseSwitch = 'CLOSE';
    }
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
    const deptModel: any = this.departmentList.find(x => x.id === deptId);
    this.easyParams.department = deptModel;
    this.easyParams.deptCode = deptModel.deptCode;
    this.easyParams.deptId = deptId;
  }

  /**
   * 新增/编辑用户
   */
  private addUserCommit () {
    const fieldCodeList: any = [];
    const requestType = this.operationType.DEFAULT === "OPERATION_EDIT" ? 'modifyUser' : 'createUser';
    Object.keys(this.fieldCodeList).map((item) => {
      fieldCodeList.push({
        fieldCode: item,
        fieldValue: this.fieldCodeList[item]
      })
    });
    /** 验证基础信息 */
    const promise: any = ()=> new Promise<void>((resolve, reject) => {
      const addForm: any = (this.$refs["easy-form"] as any)?.$refs["easy-form-list"];
      addForm?.validate().then(resolve).catch(reject);
    });
    /** 验证分案信息 */
    const promise2: any = ()=> new Promise<void>((resolve, reject) => {
      const addForm2: any = (this.$refs["easy-form-partcaseinfo"] as any)?.$refs["life-form-part"];
      addForm2?.validate().then(resolve).catch(reject);
    });
    promise().then(() => {
      promise2().then(() => {
        if (this.operationType.DEFAULT !== "OPERATION_EDIT") {
          this.easyParams.password = this.password;
        }

        // 预处理表单传参
        const easyParams = {
          ...this.easyParams,
          expertiseAreas: this.easyParams.expertiseAreas?.join(","),
        }
        // 催收业务类型
        if(easyParams.businessType === 'COLLECTION'){
          Object.assign(easyParams, {
            hangingNetFlag: '', // 是否挂网
            expertiseAreas: '', // 擅长领域
          });
        } else if(easyParams.businessType === 'MEDIATION'){
          Object.assign(easyParams, {
            userType: '', // 人员类型
            callAssistType: '', // 坐席辅助类型
            entryTime: '', // 入职时间
          });
        }

        this.userService[requestType]({...easyParams, fieldCodeList, jobLabel: this.userObj.jobLabel}).subscribe(data => {
          if(data!==500 && data!==422) {
            this.staffType = 'easyInfo';
            this.handler();
            this.fieldCodeList = {};
            this.easyParams = {
              deptId: "",
              userName: "",
              realName: "",
              employeeNumber: "",
              phone: "",
              userEmail: "",
              isAdmin: "0",
              userStatus: "",
              userType: "",
              jobMarket: "",
              entryTime: "",
              callAssistType: CALL_ASSIST_TYPE.NO_ASSIST,
              caseSwitch: "OPEN",
              proportion: "",
              businessType: "COLLECTION", // 业务类型
              hangingNetFlag: "", // 是否挂网
              expertiseAreas: [], // 擅长领域
              loginWay:"FACE"
            };
          }
        });
      }).catch(() => {
        /** 跳转到分案信息tab */
        this.staffType = "partcaseInfo";
        this.$message.error('分案信息还有必填项未填写！')
      });
    }).catch(() => {
      this.$message.error('基本信息还有必填项未填写！')
    });
    // if (this.operationType.DEFAULT === "OPERATION_EDIT") {
    //   this.editBtn(fieldCodeList);
    // } else {
    //   this.createBtn(fieldCodeList);
    // }
  }
  /**
   * 保存编辑用户
   */
  // private editBtn () {
  //   const modifyForm: any = this.$refs["easy-form"];
  //   if (modifyForm.validate()) {
  //     this.userService.modifyUser(this.easyParams).subscribe(data => {
  //       this.handler();
  //     });
  //   }
  // }

  private handler () {
    this.emitClose();
    this.deptIds = [];
    //   刷新databox
    this.emitRefreshData();
  }
  /**
   * 保存新增用户
   */
  // private createBtn () {
  //   // if (typeof this.easyParams.deptId !== 'string') {
  //   //   this.easyParams.deptId = this.easyParams.deptId[this.easyParams.deptId.length - 1]
  //   // }
  //   const addForm: any = this.$refs["easy-form"];
  //   if (addForm.validate()) {
  //     this.easyParams.password = this.password;
  //     this.userService.createUser(this.easyParams).subscribe(data => {
  //       this.handler();
  //     });
  //   }
  // }
}
</script>
<style lang="less" scoped>
.data-grid {
  margin-bottom: 10px;
}

.header {
  border: solid 1px #dee1e5;
  border-bottom: 0;
  height: 40px;
  line-height: 40px;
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
