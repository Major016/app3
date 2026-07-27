<template>
  <!--用户管理 添加机构-->
  <section class="component add-organize">
    <el-form :rules="addOrganizeRules" :model="addOrgModel" ref="addOrg" label-width="90px">
      <el-form-item label="机构名称" prop="deptName">
        <el-input v-model.trim="addOrgModel.deptName" size="small" :maxlength="20" style="width: 100%"></el-input>
      </el-form-item>
      <el-form-item label="父级机构" prop="parentId">
        <el-select v-model="addOrgModel.parentId" @change="handleChange" :disabled="isDisabledOrg" size="small" style="width: 100%" class="select-wrapper">
          <el-option v-for="(item, index) in parentList" :label="item.deptName" :value="item.id" :key="index"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="机构类型" prop="deptType">
        <el-select v-model="addOrgModel.deptType" :disabled="isDisabledType" size="small" style="width: 100%" class="select-wrapper">
          <el-option label="电催" value="TEL"></el-option>
          <el-option label="委外" value="OUTER"></el-option>
          <el-option label="AI" value="AI"></el-option>
          <el-option label="调解" value="MEDIATION"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="机构负责人" prop="deptOwnerUserName">
        <el-input v-model.trim="addOrgModel.deptOwnerUserName" size="small" :maxlength="20" style="width: 100%"></el-input>
      </el-form-item>
      <el-form-item label="机构描述">
        <el-input type="textarea" v-model.trim="addOrgModel.description" :autosize="{ minRows:2, maxRows:4}" :maxlength="200" show-word-limit></el-input>
      </el-form-item>
      <el-form-item label-width="0px">
        <el-row type="flex" justify="center">
          <el-button @click="close()">取消</el-button>
          <el-button @click="addOrganizeCommit">确定</el-button>
        </el-row>
      </el-form-item>
    </el-form>
  </section>
</template>
<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from '~/core/decorator';
import { State, Getter } from 'vuex-class';
import { Prop } from 'vue-property-decorator';
import { format as DateFormat } from "date-fns";
import { DepartmentService } from '~/services/management-service/department.service';
import { CompanyService } from '~/services/management-service/company.service';
import CommissionSet from '~/components/case-import/client-manage/commission-set.vue'

@Component({
  components: {
    CommissionSet
  },
})
export default class AddOrganize extends Vue {
  @Dependencies(DepartmentService)
  private departmentService: DepartmentService;
  @Dependencies(CompanyService)
  private companyService: CompanyService;

  @Prop() private parentList;

  @State
  private companyList: any;
  @Getter
  private isSupperAdmin: boolean;
  @State
  private principalList: any;
  @State
  private userData;

  @Getter
  private departmentData;

  private addOrgModel: any = {
    deptName: '',
    deptOwnerUserName: '',
    deptType: '',
    description: '',
    parentId: ''
  };
  private commissionData: any = [];
  private isDisabledOrg = false;
  private isDisabledType = false;

  /**
   * 添加机构信息校验规则
   */
  private addOrganizeRules: any = {
    deptName: [{ required: true, message: '请输入机构名称', trigger: 'blur' }],
    parentId: [{ required: true, message: '请选择父级机构', trigger: 'change' }],
    deptType: [{ required: true, message: '请选择催收方式', trigger: 'change' }],
    deptOwnerUserName: [{ required: true, message: '请选择机构负责人', trigger: 'change' }]
  };

  /**
   * 关闭窗口
   */
  public close() {
    const form: any = this.$refs['addOrg'];
    form.resetFields();
    this.$emit('close');
  }

  public refresh (adddata) {
    if (Object.keys(adddata).length === 0) return;
    this.addOrgModel.parentId = adddata.id;
    if (adddata.deptType === 'UNIVERSAL') {
      this.isDisabledType = false;
      this.addOrgModel.deptType = '';
    } else {
      this.isDisabledType = true;
      this.addOrgModel.deptType = adddata.deptType;
    }
    this.isDisabledOrg = true;
  }

  private handleChange(value) {
    const index = this.parentList.findIndex((v)=> v.id === value);
    if (index !== -1) {
      this.addOrgModel.deptType = this.parentList[index].deptType !== 'UNIVERSAL' ? this.parentList[index].deptType : '';
      this.isDisabledType = this.parentList[index].deptType === 'UNIVERSAL' ? false : true;
    }
  }

  private mounted () {
    this.addOrgModel.time = DateFormat(Date.now(), "YYYY-MM-DD HH:mm:ss")
  }
  /**
   * 添加机构确认
   */
  private addOrganizeCommit () {
    const form: any = this.$refs['addOrg'];
    form.validate((valid) => {
      if (valid) {
        this.departmentService.createDepartment(this.addOrgModel).subscribe(
          (data) => {
            this.$emit('refresh');
            this.close();
          }
        );
      }
    });
  }
}
</script>
<!-- Add "scoped" attribute to limit CSS to this component only -->
<style lang="less" scoped>
.data-grid {
  margin-bottom: 10px;
}

.header {
  border: solid 1px #dee1e5;
  border-bottom: 0px;
  height: 40px;
  line-height: 40px;
}
.el-select-dropdown__item.selected {
  font-weight: normal;
}
</style>

<style>
.select-wrapper .el-input {
  width: 100% !important;
}
</style>

