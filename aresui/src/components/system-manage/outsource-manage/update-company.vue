<!-- 新增/编辑外包公司 -->
<template>
  <section class="page">
    <el-form :model="model" :rules="rules" ref="update-company" label-width="105px" label-position="left" align="left">
      <el-form-item label="组织机构：" prop="deptIdList">
        <el-cascader
          :disabled="addOrUpdate === 'view'"
          v-model="model.deptIdList"
          :options="outDepartmentData"
          :props="{ value: 'id', label: 'deptName', multiple: true }"
          collapse-tags
          @change="orgChange"></el-cascader>
      </el-form-item>
      <h4>基本信息</h4>
      <el-row>
        <el-col :span="12">
          <el-form-item label="公司名称：" prop="companyName">
            <el-input v-model.trim="model.companyName" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公司代码：" prop="companyCode">
            <el-input v-model="model.companyCode" :disabled="addOrUpdate === 'update' || addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="联系人姓名：" prop="contactName">
            <el-input v-model.trim="model.contactName" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系人电话：" prop="contactPhone">
            <el-input v-model="model.contactPhone" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="联系邮箱：" prop="contactEmail">
            <el-input v-model="model.contactEmail" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开始作业时间：" prop="startWork">
            <el-date-picker :disabled="addOrUpdate === 'view'" v-model="model.startWork" value-format="yyyy-MM-dd HH:mm:ss" type="datetime" placeholder="选择日期时间"></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="适用手别：" prop="handLevel">
            <el-select v-model="model.handLevel" :disabled="addOrUpdate === 'view'" multiple collapse-tags>
              <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态：" prop="companyStatus">
            <el-select v-model="model.companyStatus" :disabled="addOrUpdate === 'view'">
              <el-option label="启用" value="ENABLED"></el-option>
              <el-option label="停用" value="DISABLED"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
          <el-form-item label="备注：" prop="remark">
            <el-input type="textarea" v-model.trim="model.remark" :rows="3" maxlength="200" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <h4>SFTP信息</h4>
      <el-row>
        <el-col :span="12">
          <el-form-item label="Sftp地址：" prop="sftpHost">
            <el-input v-model="model.sftpHost" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="Sftp账号：" prop="sftpAccount">
            <el-input v-model="model.sftpAccount" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="Sftp端口：" prop="sftpPort">
            <el-input v-model="model.sftpPort" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="Sftp密码：" prop="sftpPassword">
            <el-input v-if="addOrUpdate === 'view'" v-model="model.sftpPassword" disabled />
            <el-input v-if="addOrUpdate === 'update'" v-model="model.sftpPassword" :disabled="isPhoneEdit" />
            <el-input v-if="addOrUpdate === 'add'" v-model="model.sftpPassword" />
            <i class="el-icon-edit" v-if="addOrUpdate === 'update'" @click="handleEditPhone"></i>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="Sftp路径：" prop="sftpPath">
            <el-input v-model="model.sftpPath" :disabled="addOrUpdate === 'view'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="是否催记回传" prop="followupFlag">
            <el-select v-model="model.followupFlag" :disabled="addOrUpdate === 'view'">
              <el-option label="否" value="N"></el-option>
              <el-option label="是" value="Y"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <h4>委外文件配置</h4>
      <el-form-item label="案件自定义状态：" prop="caseFile" class="row-item">
        <el-checkbox :disabled="addOrUpdate === 'view'" class="checkall-box" :indeterminate="isIndeterminateCase" v-model="checkAllCase" @change="handleCheckAllChangeCase">全选</el-checkbox>
        <el-checkbox-group :disabled="addOrUpdate === 'view'" v-model="model.caseFile" @change="handleCheckedCaseChange">
          <el-checkbox v-for="item in caseField" :label="item.paramCode" :key="item.paramCode" class="check-box">{{item.paramName}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <el-form-item label="订单自定义状态：" prop="orderFile" class="row-item">
        <el-checkbox :disabled="addOrUpdate === 'view'" class="checkall-box" :indeterminate="isIndeterminateOrder" v-model="checkAllOrder" @change="handleCheckAllChangeOrder">全选</el-checkbox>
        <el-checkbox-group :disabled="addOrUpdate === 'view'" v-model="model.orderFile" @change="handleCheckedOrderChange">
          <el-checkbox v-for="item in orderFields" :label="item.paramCode" :key="item.paramCode" class="check-box">{{item.paramName}}</el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      <h4>其他配置</h4>
      <el-form-item label="日更开关：" prop="dailySwitch">
        <el-select v-model="model.dailySwitch" :disabled="addOrUpdate === 'view'">
          <el-option label="关" value="DISABLED"></el-option>
          <el-option label="开" value="ENABLED"></el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button @click="closeDialog" class="bgf">取 消</el-button>
      <el-button @click="submitUpload" v-show="addOrUpdate !== 'view'">确 定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { State, Mutation, Getter, namespace } from "vuex-class";
import { OutsourceCompanyService } from "~/services/outsource-service/outsource-company.service";
import { DepartmentService } from '~/services/management-service/department.service'
import { CommonService } from "~/utils/common.service";

const validateCaseStauts = (rule, value, callback) => {
  if (!value || value.length === 0) {
    callback(new Error("请选择案件自定义状态"));
  } else {
    callback();
  }
}

const validateOrderStauts = (rule, value, callback) => {
  if (!value || value.length === 0) {
    callback(new Error("请选择订单自定义状态"));
  } else {
    callback();
  }
}

@Component({
  components: {}
})
export default class UpdateCompany extends Vue {
  @Dependencies(OutsourceCompanyService) private outsourceCompanyService: OutsourceCompanyService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService
  // @Dependencies(CommonService) private commonService: CommonService

  @Prop({ default: [] }) private handLevelList;
  @Prop({ default: [] }) private caseField;
  @Prop({ default: [] }) private orderFields;
  @Prop() private addOrUpdate;
  @Prop() private companyId;
  @Prop() private updateInfo;

  @State private outerDepartmentList;

  private outDepartmentData: any = [];

  private isPhoneEdit = true;

  private model: any = {
    collectionAreaId: 1,
    deptIdList: [],
    companyName: "",
    companyCode: "",
    contactName: "",
    contactPhone: "",
    contactEmail: "",
    startWork: "",
    handLevel: [],
    companyStatus: "",
    remark: "",
    sftpHost: "",
    sftpAccount: "",
    sftpPort: "",
    sftpPassword: "",
    sftpPath: "",
    followupFlag: "N",
    caseFile: [],
    orderFile: [],
    dailySwitch: "DISABLED"
  };
  private rules = {
    deptIdList: [
      { required: true, message: "请选择组织机构", trigger: "change" }
    ],
    companyName: [
      { required: true, message: "请输入公司名称", trigger: "blur" }
    ],
    companyCode: [
      { required: true, message: "请输入公司代码", trigger: "blur" }
    ],
    contactName: [
      { required: true, message: "请输入联系人姓名", trigger: "blur" }
    ],
    contactPhone: [
      { required: true, message: "请输入联系人电话" },
      { validator: this.$validator.phoneNumber, trigger: "blur"}
    ],
    contactEmail: [
      { required: true, message: "请输入联系邮箱" },
      { validator: this.$validator.email, trigger: "blur"}
    ],
    startWork: [
      { required: true, message: "请选择开始作业时间", trigger: "change" }
    ],
    handLevel: [
      { required: true, message: "请选择适用手别", trigger: "change" }
    ],
    companyStatus: [
      { required: true, message: "请选择状态", trigger: "change" }
    ],
    followupFlag: [
      { required: true, message: "请选择是否催记回传", trigger: "change"}
    ],
    caseFile: [
      { required: true, validator: validateCaseStauts, trigger: "change" }
    ],
    orderFile: [
      { required: true, validator: validateOrderStauts, trigger: "change" }
    ],
    dailySwitch: [
      { required: true, message: "请选择日更开关", trigger: "change" }
    ]
  };
  private deptIds: any = [];
  private checkAllCase = false;
  private isIndeterminateCase = true;
  private checkAllOrder = false;
  private isIndeterminateOrder = true;

  @Emit("close") private closeDialog() {
    this.model = {
      collectionAreaId: 1,
      deptIdList: [],
      companyName: "",
      companyCode: "",
      contactName: "",
      contactPhone: "",
      contactEmail: "",
      startWork: "",
      handLevel: [],
      companyStatus: "",
      remark: "",
      sftpHost: "",
      sftpAccount: "",
      sftpPort: "",
      sftpPassword: "",
      sftpPath: "",
      caseFile: [],
      orderFile: [],
      dailySwitch: "DISABLED"
    };
    const form: any = this.$refs['update-company'];
    if (form) {
      form.resetFields();
    }
    this.checkAllCase = false;
    this.isIndeterminateCase = true;
    this.checkAllOrder = false;
    this.isIndeterminateOrder = true;
  }

  @Watch('model.companyCode') private noBlankCode(newVal) {
    this.model.companyCode = newVal.replace(/\s/g, '')
  }
  @Watch('model.contactPhone') private noBlankPhone(newVal) {
    this.model.contactPhone = newVal.replace(/\s/g, '')
  }
  @Watch('model.contactEmail') private noBlankEmail(newVal) {
    this.model.contactEmail = newVal.replace(/\s/g, '')
  }
  @Watch('model.sftpHost') private noBlankHost(newVal) {
    this.model.sftpHost = newVal.replace(/\s/g, '')
  }
  @Watch('model.sftpAccount') private noBlankAccount(newVal) {
    this.model.sftpAccount = newVal.replace(/\s/g, '')
  }
  @Watch('model.sftpPort') private noBlankPort(newVal) {
    this.model.sftpPort = newVal.replace(/\s/g, '')
  }
  @Watch('model.sftpPassword') private noBlankPassword(newVal) {
    this.model.sftpPassword = newVal.replace(/\s/g, '')
  }
  @Watch('model.sftpPath') private noBlankPath(newVal) {
    this.model.sftpPath = newVal.replace(/\s/g, '')
  }

  private handleEditPhone() {
    this.isPhoneEdit = false;
    this.model.sftpPassword = "";
  }

  private outerDepartmentTreeData(state) {
    const list = Array.isArray(state) ? state : [];
      const outerDepartmentList: any[] = list.filter(x => {
        return x.deptType === 'OUTER'
      }).map(v => ({ ...v }))
      return CommonService.generateTreeData(outerDepartmentList, {
        keyName: 'id',
        parentKeyName: 'parentId'
      })
  }

// , outer: 'Y'
  private created() {
    this.departmentService.departmentForOuter({ deptType: "OUTER", companyId: this.updateInfo?.id || -1 }).subscribe(data => {
      if (data instanceof Array) {
        this.outDepartmentData = this.outerDepartmentTreeData(data)
      }
    })
    if (this.addOrUpdate === "update" || this.addOrUpdate === "view") {
      this.model = {
        id: this.updateInfo.id,
        collectionAreaId: 1,
        deptIdList: this.updateInfo.deptIdList,
        companyName: this.updateInfo.companyName,
        companyCode: this.updateInfo.companyCode,
        contactName: this.updateInfo.contactName,
        contactPhone: this.updateInfo.contactPhone,
        contactEmail: this.updateInfo.contactEmail,
        startWork: this.updateInfo.startWork,
        handLevel: this.updateInfo.handLevel.split(","),
        companyStatus: this.updateInfo.companyStatus,
        remark: this.updateInfo.remark,
        sftpHost: this.updateInfo.sftpHost,
        sftpAccount: this.updateInfo.sftpAccount,
        sftpPort: `${this.updateInfo.sftpPort}`,
        sftpPassword: this.updateInfo.sftpPassword,
        sftpPath: this.updateInfo.sftpPath,
        followupFlag: this.updateInfo.followupFlag || 'N',
        caseFile: this.updateInfo.caseFile.split(","),
        orderFile: this.updateInfo.orderFile.split(","),
        dailySwitch: this.updateInfo.dailySwitch
      };
    }
  }
  // carl
  private submitUpload() {
    const form: any = this.$refs['update-company'];
    form.validate(valid => {
      if (valid) {
        const params = JSON.parse(JSON.stringify(this.model));
        const seList: any = [];
        this.model.deptIdList.map((item) => {
          seList.push(item[item.length - 1]);
        });
        params.deptIdList = seList;
        const deptModel: any = this.outerDepartmentList.find(x => x.id === params.deptIdList);
        if (deptModel) {
          params.deptCode = deptModel.deptCode;
          params.deptName = deptModel.deptName;
        }
        params.handLevel = params.handLevel.join(",");
        params.caseFile = params.caseFile.join(",");
        params.orderFile = params.orderFile.join(",");

        if (this.addOrUpdate === "add") {
          this.add(params);
        } else if (this.addOrUpdate === "update") {
          if (params.sftpPassword === '') {
            params.sftpPassword = undefined;
          }
          if (this.isPhoneEdit) {
            delete params.sftpPassword;
          }

          this.update(params);
        }
      }
    })
  }

  private add(params) {
    this.outsourceCompanyService.addOutSourceCompany(params).subscribe(res => {
      if (res === 422 || res === 500) {
        return
      }
      this.closeDialog();
      this.$emit("success");
    })
  }

  private update(params) {
    this.outsourceCompanyService.updateOutSourceCompany(params).subscribe(res => {
      if (res === 422 || res === 500) {
        return
      }
      this.closeDialog();
      this.$emit("success");
    })
  }

  /**
   * 机构改变
   */
  private orgChange (e) {
    // this.deptIds = e;
    // if (this.deptIds.length < 1) {
    //   return;
    // }
    // const deptId = this.deptIds[this.deptIds.length - 1];
    // this.model.deptIdList = deptId;
  }

  private handleCheckAllChangeCase(val) {
    const caseFiled = this.caseField.map(item => item.paramCode)
    this.model.caseFile = val ? caseFiled : [];
    this.isIndeterminateCase = false;
  }

  private handleCheckAllChangeOrder(val) {
    const orderFields = this.orderFields.map(item => item.paramCode)
    this.model.orderFile = val ? orderFields : [];
    this.isIndeterminateOrder = false;
  }

  private handleCheckedCaseChange(value) {
    const checkedCount = value.length;
    this.checkAllCase = checkedCount === this.caseField.length;
    this.isIndeterminateCase = checkedCount > 0 && checkedCount < this.caseField.length;
  }

  private handleCheckedOrderChange(value) {
    const checkedCount = value.length;
    this.checkAllOrder = checkedCount === this.orderFields.length;
    this.isIndeterminateOrder = checkedCount > 0 && checkedCount < this.orderFields.length;
  }
}
</script>

<style lang="less" scoped>
</style>

<style lang="less">
.el-icon-edit {
  color: #409eff;
  cursor: pointer;
}
.row-item > label {
  width: 100% !important;
  padding-bottom: 5px !important;
  border-bottom: 1px solid #606266;
}

.row-item > .el-form-item__content {
  margin-left: 0 !important;
}

.row-item .checkall-box {
  position: absolute !important;
  top: 0 !important;
  left: 110px !important;
}

.row-item .check-box {
  margin-top: 10px !important;
}
</style>
