<template>
  <!-- 分配角色 -->
  <section class="component allot-role">
    <data-form :model="model" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="角色名称" prop="roleName">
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
    <data-box
      :data="dataSet"
      rowKey="id"
      @onPageChange="refreshData"
      :hiddenIndex="true"
      :page="pageService"
      :selectionList.sync="selectionList"
      ref="data-box"
    >
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column
          type="index"
          :index="
            pageService.pageSize * pageService.pageIndex -
            pageService.pageSize +
            1
          "
          label="序号"
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
        />
        <el-table-column
          prop="roleName"
          label="角色名称"
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
        />
        <el-table-column
          prop="description"
          label="角色描述"
          :min-width="$helper.getColumnWidth(4)"
          show-overflow-tooltip
        />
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
import { Emit, Prop, Ref } from "vue-property-decorator";

@Component
export default class AllotRole extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(UserService)
  private userService: UserService;
  @Dependencies(RoleService)
  private roleService: RoleService;

  @Prop() private user: any;
  @Prop() private companyCode: any;

  @Ref("dataForm") private dataFormRef;

  private model: any = {
    roleName: "",
    roleStatus: "ENABLED",
  };
  private selectionList: any = [];
  // 设置角色对象
  private roleSetModel: any = {
    roleIds: [],
    userId: "",
    caseSwitch: "",
    userIds: [],
    userLevel: "A",
  };
  private loading: boolean = false;
  private dataSet: any[] = [];

  @Emit("refreshList")
  public refreshList() {
    this.selectionList = [];
  }
  @Emit("close")
  public close() {
    this.refreshList();
    this.pageService.pageIndex = 1;
    this.loading = false;
    this.model.roleName = "";
  }
  // 刷新数据
  public refreshData() {
    this.roleService
      .getAllRoles(this.model, this.pageService)
      .subscribe((res) => {
        this.dataSet = res?.data?.content;
        this.pageService.total = res?.data?.totalElements;
        this.$nextTick(() => {
          this.user.roleIds.forEach((v) => {
            const target = res?.data?.content?.find((value) => value.id === v);
            if (target) this.selectionList.push(target);
          });
        });
      });
  }

  private confirm() {
    if (this.selectionList.length === 0) {
      return this.$message.info("请选择角色！");
    }

    this.roleSetModel.userId = this.user.id;
    this.roleSetModel.roleIds = this.selectionList.map((x) => x.id);
    this.roleSetModel.userIds = [this.user.id];
    this.roleSetModel.caseSwitch = this.user.caseSwitch;

    this.loading = true;
    this.userService
      .batchAllotRole({
        ...this.roleSetModel,
        operationType: "COVER",
      })
      .subscribe((data) => {
        this.$message.success("分配成功");
        this.refreshList();
        this.close();
      });
  }
}
</script>

<style lang="less" scoped>
</style>
