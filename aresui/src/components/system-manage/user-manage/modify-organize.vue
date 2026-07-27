<template>
  <!--修改机构-->
  <section class="component modify-organize">
    <el-form
      :rules="editOrganizeRules"
      :model="editOrgModel"
      ref="editOrg"
      label-width="90px"
    >
      <el-form-item label="机构名称" prop="deptName">
        <el-input
          v-model.trim="editOrgModel.deptName"
          size="small"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item
        v-if="editOrgModel.parentId"
        label="父级机构"
        prop="parentId"
      >
        <el-input
          v-show="editData.isRoot"
          disabled
          :placeholder="editData.parentDeptName"
          size="small"
          style="width: 100%"
        />
        <el-cascader
          v-show="!editData.isRoot"
          clearable
          class="el-cascader-style"
          v-model="editOrgModel.arrId"
          :options="handleFilterData(departmentData, editOrgModel.id)"
          :props="{ value: 'id', label: 'deptName', checkStrictly: true }"
        />
      </el-form-item>
      <el-form-item
        label="机构类型"
        prop="deptType"
        v-if="editOrgModel.parentId"
      >
        <el-select
          v-model="editOrgModel.deptType"
          :disabled="isDisabledType"
          size="small"
          style="width: 100%"
          class="select-wrapper"
        >
          <el-option label="电催" value="TEL"></el-option>
          <el-option label="委外" value="OUTER"></el-option>
          <el-option label="调解" value="MEDIATION"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="机构负责人" prop="deptOwnerUserName">
        <el-input
          v-model.trim="editOrgModel.deptOwnerUserName"
          size="small"
          :maxlength="20"
          style="width: 100%"
        ></el-input>
      </el-form-item>
      <el-form-item label="机构描述" prop="description">
        <el-input
          type="textarea"
          v-model.trim="editOrgModel.description"
          :autosize="{ minRows: 2, maxRows: 4 }"
          :maxlength="200"
          show-word-limit
        ></el-input>
      </el-form-item>
      <el-form-item label-width="0px">
        <el-row type="flex" justify="center" style="margin-top: 10px">
          <el-button @click="close()">取消</el-button>
          <el-button @click="editOrganizeCommit()" :loading="loading">
            确定
          </el-button>
        </el-row>
      </el-form-item>
    </el-form>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Getter } from "vuex-class";
import { DepartmentService } from "~/services/management-service/department.service";
import { Emit, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {},
})
export default class ModifyOrganize extends Vue {
  @Dependencies(DepartmentService)
  private departmentService: DepartmentService;

  @State
  private companyList;
  @Getter
  private isSupperAdmin: boolean;
  @State
  private principalList: any;
  @Prop()
  private editData: any;
  @Prop() private parentList;
  @Prop({ type: Array, default: () => [] }) private departmentData;

  // 修改机构参数
  private editOrgModel: any = {
    id: "",
    deptName: "",
    deptOwnerUserName: "",
    deptType: "",
    description: "",
    parentId: "",
    arrId: [],
  };
  private loading: boolean = false;
  /**
   * 添加机构信息校验规则
   */
  private editOrganizeRules: any = {
    deptName: [{ required: true, message: "请输入机构名称", trigger: "blur" }],
    parentId: [
      { required: true, message: "请选择父级机构", trigger: "change" },
    ],
    deptType: [
      { required: true, message: "请选择催收方式", trigger: "change" },
    ],
    deptOwnerUserName: [
      { required: true, message: "请选择机构负责人", trigger: "change" },
    ],
  };
  private isDisabledOrg = false;
  private isDisabledType = false;

  /**
   * 获取要修改的当前行数据
   */
  public refresh() {
    Object.keys(this.editOrgModel).forEach((x) => {
      if (this.editData[x] !== undefined) {
        this.editOrgModel[x] = this.editData[x];
        this.editOrgModel.arrId = this.handleShowData(
          this.departmentData,
          this.editOrgModel.parentId
        );
      }
    });
    const isMoreTree = this.departmentData.some((v) => v.isRoot);
    if (isMoreTree) this.editOrgModel.arrId.splice(0, 1);
    this.isDisabledOrg = true;
    this.isDisabledType = true;
  }

  /**
   * 递归 关闭所有下级 disabled == true
   */
  private recDisabled(arr) {
    arr.forEach((val) => {
      val.disabled = true;
      if (Array.isArray(val.children)) {
        val.children = this.recDisabled(val.children);
      }
    });
    return arr;
  }

  /**
   * 递归查找
   */
  private handleFilterData(arr, id) {
    arr.forEach((val, index) => {
      if (val.id === id) {
        val.disabled = true;
        if (Array.isArray(val.children)) {
          val.children = this.recDisabled(val.children);
        }
      } else {
        val.disabled = false;
        if (Array.isArray(val.children)) {
          val.children = this.handleFilterData(val.children, id);
        }
      }
    });
    return arr;
  }

  /**
   * 回显数据
   */
  private handleShowData(object, value) {
    for (const key in object) {
      if (object.hasOwnProperty(key)) {
        if (object[key].parentId === value) return [object[key].parentId];
        if (
          object[key].children &&
          Object.keys(object[key].children).length > 0
        ) {
          const temp = this.handleShowData(object[key].children, value);
          if (temp)
            return [object[key].parentId, temp]
              .flat()
              ?.filter((item) => item !== undefined);
        }
      }
    }
  }

  /**
   * 关闭窗口
   */
  private close() {
    const form: any = this.$refs["editOrg"];
    this.editOrgModel = {
      // 清空editOrgModel
      id: "",
      deptName: "",
      deptOwnerUserName: "",
      deptType: "",
      description: "",
      parentId: "",
      arrId: [],
    };
    form.resetFields();
    this.loading = false;
    this.$emit("close");
  }

  /**
   * 修改机构确认
   */
  private editOrganizeCommit() {
    const form: any = this.$refs["editOrg"];
    form.validate((valid) => {
      if (valid) {
        const params = {
          ...this.editOrgModel,
          parentId: this.editOrgModel.arrId?.at(-1),
        };
        delete params.arrId;
        this.loading = true;
        this.departmentService
          .updateDepartment({ ...params })
          .subscribe((data) => {
            // 刷新机构数
            this.$emit("refresh");
            //   关闭dialog
            this.close();
          });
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
</style>

