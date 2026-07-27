<template>
  <!-- 批量分配角色 -->
  <section class="component batch-allot-role">
    <data-form
      :model="model"
      @onSearch="refreshData"
      ref="data-form"
      :page="pageService"
    >
      <template slot="inputs">
        <el-form-item label="角色名称：" prop="roleName">
          <el-input v-model="model.roleName"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="roleStatus">
          <el-select v-model="model.roleStatus" size="small" clearable="">
            <el-option
              v-for="{ index, name, code } in $dict.getDictData('CommonState')"
              :key="index"
              :label="name"
              :value="code"
            >
            </el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <el-form :model="typeModel" :rules="typeRules" ref="type-form">
      <el-form-item label="操作类型：" prop="operationType">
        <el-radio-group v-model="typeModel.operationType">
          <el-radio label="COVER">覆盖</el-radio>
          <el-radio label="ADD">追加</el-radio>
          <el-radio label="DEL">删除</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <data-box
      :data="dataSet"
      rowKey="id"
      @onPageChange="refreshData"
      :page="pageService"
      :selectionList.sync="selectionRow"
      ref="data-box"
    >
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column
          prop="roleName"
          label="角色名称"
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="description"
          label="角色描述"
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
        >
        </el-table-column>
      </template>
    </data-box>
    <el-row type="flex" justify="center" style="margin-top: 20px">
      <el-button @click="close">取消</el-button>
      <el-button @click="confirm" :loading="loading">确定</el-button>
    </el-row>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";

import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { UserService } from "~/services/management-service/user.service";
import { RoleService } from "~/services/management-service/role.service";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class BatchAllotRole extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(UserService)
  private userService: UserService;
  @Dependencies(RoleService)
  private roleService: RoleService;

  @Prop() private userList: any;
  @Prop() private companyCode: any;

  private model: any = {
    roleName: "",
    // companyCode: this.companyCode,
    roleStatus: "",
  };
  private typeModel: any = {
    operationType: "COVER",
  };
  private typeRules: any = {
    operationType: { required: true, trigger: "blur" },
  };
  private loading: boolean = false;
  private selectionRow: any = [];
  private dataSet: any[] = [];
  
  get mapOperationType() {
    switch (this.typeModel.operationType) {
      case "COVER":
        return "覆盖";
      case "ADD":
        return "追加";
      case "DEL":
        return "删除";
      default:
        return "";
    }
  }

  @Emit("refreshList") public refreshList() {}
  @Emit("close") public close() {}

  public refresh() {
    this.model.roleName = "";
    this.refreshData();
    this.selectionRow = [];
  }

  public confirm() {
    if (!this.selectionRow.length) {
      this.$message.warning("请选择至少一个您要分配的角色！");
      return;
    }
    this.$confirm(`您确定要${this.mapOperationType}选择用户的角色？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.confirmRepeat();
    });
  }

  public confirmRepeat() {
    const roleIds = this.selectionRow.map((row) => row.id);
    const userIds = this.userList.map((v) => v.id);
    this.loading = true;
    this.userService
      .batchAllotRole({ roleIds, userIds, ...this.typeModel })
      .subscribe((data) => {
        this.loading = false;
        if (data !== 500 && data !== 422) {
          this.$message.success("分配成功");
          this.close();
          this.refreshList();
        }
      });
  }

  public refreshData() {
    this.roleService
      .getAllRoles(this.model, this.pageService)
      .subscribe((res) => {
        this.dataSet = res?.data?.content;
        this.pageService.total = res?.data?.totalElements;
      });
  }
}
</script>

<style lang="less" scoped>
</style>
