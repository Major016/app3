<template>
  <section class="page">
  <data-box :data="userDataSet" rowKey="id" :page="pageService" ref="data-box">
    <template slot="columns">
      <el-table-column prop="employeeNumber" label="工号" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="realName" label="姓名" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="userName" label="用户名" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="userType" label="人员类型" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        <template slot-scope="scope">
          <span v-if="personnelType.find(v=>scope.row.userType===v.paramCode)">{{(personnelType.find(v=>scope.row.userType===v.paramCode)).paramName}}</span>
          <span v-else>{{ scope.row.userType }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="deptName" label="组织机构" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="module" label="模块" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        <template slot-scope="scope">
          <span v-if="module.find(v=>scope.row.module===v.paramCode)">{{(module.find(v=>scope.row.module===v.paramCode)).paramName}}</span>
          <span v-else>{{ scope.row.module }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="proportion" label="分案系数" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="roleName" label="角色" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="userStatus" label="状态" :min-width="$helper.getColumnWidth(2)">
        <template slot-scope="scope">
          <span>{{scope.row.userStatus === 'ONTHEJOB' ? '在职' : '离职'}}</span>
        </template>
      </el-table-column>
      <el-table-column prop="caseSwitch" label="分案开关" :min-width="$helper.getColumnWidth(4)" :formatter="
                row => $filter.dictConvert(row.caseSwitch, 'SwitchState')
              " show-overflow-tooltip>
      </el-table-column>
      <el-table-column prop="isAdmin" label="是否管理员" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        <template slot-scope="scope">
          <span>{{scope.row.isAdmin === 1 ? '是' : '否'}}</span>
        </template>
      </el-table-column>
      <el-table-column prop="operatorRealName" label="操作人" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="updatedAt" label="更新时间" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column prop="entryTime" label="入职时间" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" :min-width="$helper.getOperateWidth(3)" fixed="right">
        <template slot-scope="scope">
          <!-- v-auth="32" -->
          <el-button type="text" @click="edit(scope.row)" v-auth="13009">修改用户</el-button>
          <!-- v-auth="33" -->
          <el-button type="text" @click="(dialog.roleAllot = true), (userObj = scope.row)" v-auth="13010">分配角色</el-button>
          <!-- v-auth="34" -->
          <el-button type="text" size="small" @click="resetClick(scope, 0)" v-auth="13011">重置密码</el-button>
          <el-button type="text" size="small" @click="deleteUser(scope)">删除</el-button>
        </template>
      </el-table-column>
      <!--修改用户-->
      <el-dialog append-to-body title="修改用户" :center="true" width="700px" :visible.sync="dialog.modify" @open="$nextTick(() => $refs['add-user'].refreshData())" :close-on-click-modal="false" :show-close="true" :close-on-press-escape="false">
        <add-user ref="add-user" @close="dialog.modify = false" :deptId="deptId" :userObj="userObj" @refreshData="refreshData" :operationType="operationType"></add-user>
      </el-dialog>
      <!--分配角色-->
      <el-dialog
        append-to-body
        title="分配角色"
        :center="true"
        :visible.sync="dialog.roleAllot"
        width="900px"
        @open="$nextTick(() => {
        const allotRole = $refs['allot-role'];
        allotRole.refreshData();
        allotRole.refreshList();
      })"
        :close-on-click-modal="false"
        :close-on-press-escape="false">
        <allot-role ref="allot-role" :companyCode="companyCode" :user="userObj" @refreshList="refreshData" @close="dialog.roleAllot = false"></allot-role>
      </el-dialog>
    </template>
  </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import { Component, Prop,Watch } from "vue-property-decorator";
import { State, Mutation, Action, namespace } from "vuex-class";
import {Dependencies} from "~/core/decorator";
import {PageService} from "~/utils/page.service";
import {OPERATION_TYPE} from "~/config/enum.config";
import {UserService} from "~/services/management-service/user.service";
import AddUser from "~/components/system-manage/user-manage/add-user.vue"; // 新增/修改用户
import AllotRole from "~/components/system-manage/user-manage/allot-role.vue";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";
const workspaceModule = namespace("workspace")

@Component({
  components: {
    AddUser,
    AllotRole
  }
})
export default class MessageAdduserDetail extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @workspaceModule.Action private updateUnReadCount
  @Dependencies(UserService)
  private userService: UserService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Prop() private title;
  @Prop() private viewRow;
  private userDataSet = [];
  // 页面按钮类型
  private operationType: any = OPERATION_TYPE;
  private userObj: any = {};
  private dialog: any = {
    modify: false,
    batchRole: false,
    roleAllot: false,
    facility: false,
    batchFacility: false,
    addUser: false,
    editOrganizeFlag: false,
    addOrganizeFlag: false,
    batchImportFlag: false,
    errorInfoFlag: false
  };
  private deptId: string = "";
  private companyCode: any = "";
  private selectionList: any[] = [];
  private personnelType: any = [];
  private module: any = [];
  /**
   * 修改用户
   */
  private edit (row) {
    this.operationType.DEFAULT = "OPERATION_EDIT";
    this.userObj = { ...row };
    this.dialog.modify = true;
  }

  private refreshData () {
    const request: string = this.title === 'STAFF_LEAVE' ? 'getLeaveEmp' : 'getEntryEmp';
    this.userService[request]({date: this.viewRow.createdAt})
      .subscribe(data => {
        this.userDataSet = data.content;
        this.companyCode = data.content && data.content[0] ? data.content[0].companyCode : "";
      });
  }

  /**
   * 重置密码
   */
  private resetClick (scope, type) {
    if (type === 1 && this.selectionList.length === 0) {
      this.$message('请选择要操作的用户');
      return;
    }
    const userIds = type === 0 ? [scope.row.id] : this.selectionList.map(item => item.id);
    const msgText = type === 0 ? `您确定要对用户${scope.row.userName}重置密码吗?` : '您确定对选中的用户重置密码吗?';
    this.$confirm(msgText, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.userService
        .modifyUserPassword({
          userIds
        })
        .subscribe(data => {
          this.$message.success("重置密码成功");
        });
    })
      .catch(() => {
        this.$message({
          type: "info",
          message: "已取消重置"
        });
      });
  }

  /**
   * 删除
   */
  private deleteUser(scope) {
    this.$confirm('您确定要执行该操作吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      this.userService.delUser(`${scope.row.id}`).subscribe(res => {
        this.refreshData();
      })
    }).catch(() => {
      return false
    })
  }

  private getRoleList() {
    this.constantConfigService.queryConstant({ parentParamCode: "personnelType", paramStatus: 1 }).subscribe(res => {
      this.personnelType = Array.isArray(res.content) ? res.content : [];
    })
    this.constantConfigService.queryConstant({ parentParamCode: "module", paramStatus: 1 }).subscribe(res => {
      this.module = Array.isArray(res.content) ? res.content : [];
    })
  }

  private created() {
    this.refreshData();
    this.getRoleList();
  }
}
</script>
