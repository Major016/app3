<template>
  <!-- 数禾-工单管理-转派 -->
  <section class="page workorder-manage">
    <template>
      <el-button
        slot="reference"
        v-show="showReassign()"
        @click="reassignHandlingSpecialist"
        >转派至投诉处理专员</el-button
      >
    </template>
    <data-form
      class="page own-workorder"
      :model="ownModel"
      @onSearch="refreshData"
      :page="pageService"
      ref="ownModel"
      :traceValues="searchFormTraceValues"
    >
      <template slot="inputs">
        <el-form-item label="用户名：" prop="userName">
          <el-input v-model.trim="ownModel.userName" clearable></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model.trim="ownModel.name" clearable></el-input>
        </el-form-item>
        <!-- <el-form-item label="角色" prop="roleId">
          <el-select v-model="ownModel.roleId" size="small" clearable>
            <el-option
              v-for="(item, index) in roleDataSet"
              :key="index"
              :label="item.roleName"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item> -->
        <el-form-item label="工号" prop="employeeNumber">
          <el-input v-model.trim="ownModel.employeeNumber" clearable></el-input>
        </el-form-item>
        <el-form-item label="人员类型：" prop="userType">
          <el-select v-model="ownModel.userType" size="small" clearable>
            <el-option
              v-for="item in personnelType"
              :key="item.id"
              :label="item.paramName"
              :value="item.paramCode"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="组织机构：" prop="deptId">
          <el-select
            v-model="ownModel.deptId"
            size="small"
            filterable
            remote
            reserve-keyword
            placeholder="请输入组织机构"
            :remote-method="remoteMethod"
            :loadings="loadings"
            clearable
          >
            <el-option
              v-for="item in optionsList"
              :key="item.id"
              :label="item.deptName"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="tableDataSet"
      @onPageChange="refreshData"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column
          prop="employeeNumber"
          label="工号"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="realName"
          label="姓名"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="userName"
          label="用户名"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="userType"
          label="人员类型"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            <span
              v-if="
                personnelType.find((v) => scope.row.userType === v.paramCode)
              "
              >{{
                personnelType.find((v) => scope.row.userType === v.paramCode)
                  .paramName
              }}</span
            >
            <span v-else>{{ scope.row.userType }}</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="deptName"
          label="组织机构"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="proportion"
          label="分案系数"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="roleName"
          label="角色"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="userStatus"
          label="状态"
          :formatter="
            (row) => $filter.dictConvert(row.userStatus, 'ProfessionalStatus')
          "
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
        </el-table-column>
        <el-table-column
          prop="caseSwitch"
          label="分案开关"
          :min-width="$helper.getColumnWidth(3)"
          show-overflow-tooltip
        >
          <template slot-scope="scope">
            {{ scope.row.caseSwitch === "OPEN" ? "开启" : "关闭" }}
          </template>
        </el-table-column>
        <el-table-column
          fixed="right"
          label="操作"
          :min-width="$helper.getColumnWidth(3)"
        >
          <template slot-scope="scope">
            <el-button
              type="text"
              size="small"
              @click="handleAnother(scope.row)"
              data-btn-id="120"
              :data-btn-attach-value="scope.row.employeeNumber"
              >转派</el-button
            >
          </template>
        </el-table-column>
      </template>
    </data-box>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import { PageService } from "~/utils/page.service";
import { Layout, Dependencies } from "~/core/decorator";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";
import Component from "vue-class-component";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { RoleService } from "~/services/management-service/role.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { DepartmentService } from "~/services/management-service/department.service";
// import DialogMixin from '~/mixins/dialogMixin';

@Component({
  components: {},
})
export default class AnotherPersonComponent extends Vue {
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;

  @Dependencies(PageService) private pageService: PageService;

  @Dependencies(RoleService)
  private roleService: RoleService;

  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;

  @Dependencies(DepartmentService)
  private departmentService: DepartmentService;

  private ownModel: any = {
    userName: "",
    name: "",
    roleId: "",
    employeeNumber: "",
    userType: "", // 人员类型 - option
    deptId: "",
  };
  private tableDataSet: any[] = [];
  // private roleDataSet: any = [];
  private personnelType: any = [];
  private optionsList: any = [];
  private loadings: boolean = false;
  private searchFormTraceValues = { search: 117, reset: 118 };

  /**
   * 工单ID
   */
  @Prop({ type: Array, required: true })
  private bpmNo;

  /**
   * 当前转派的工单类型
   */
  @Prop({ type: String, required: true })
  private currOrderType;

  @Emit("close")
  public dialogClose() {
    this.tableDataSet = [];
    this.ownModel = {
      userName: "",
      name: "",
      roleId: "",
      employeeNumber: "",
      userType: "", // 人员类型 - option
      deptId: "",
    };
  }

  //  @Watch("currOrderType", { immediate: true }) private currOrderTypeChange(value) {
  //     this.tableDataSet = []
  //  }

  private showReassign() {
    return this.currOrderType === "COMPLAINT_DEAL" || this.currOrderType === "COMPLAINT_FILE_UPLOAD";
  }

  /**
   * 转派至投诉专员
   */
  private reassignHandlingSpecialist() {
    this.$prompt("转派原因", "您确认将此工单转派给该用户吗?", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "返回",
      inputPlaceholder: "50个汉字简要描述",
      inputValidator: (value) => {
        if (!value) {
          return "请输入转派原因";
        }
        if (value.length > 50) {
          return "最多50个字符";
        }
        return true;
      },
    })
      .then((ret: any) => {
        const params = {
          bpmNos: this.bpmNo,
          remark: ret ? ret.value : "",
          transferByOrderType: this.currOrderType,
        };
        this.caseWorkorderPageService
          .orderTransfer({ ...params })
          .subscribe((res) => {
            if (res.code === 200 && res.success) {
              this.$message.success("工单转派成功");
              this.dialogClose();
            } else {
              this.$message.error("工单转派失败，请重试！");
            }
          });
        window.$$TraceSdk?.trace?.({
          label: "确定",
          xAreaId: 121,
          xBtnId: 122,
          xAreaAttachValue: "转派至投诉处理专员",
        });
      })
      .catch((action) => {
        this.$message({
          type: "info",
          message: "已取消转派",
        });
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "返回",
            xAreaId: 121,
            xBtnId: 123,
            xAreaAttachValue: "转派至投诉处理专员",
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "关闭icon",
            xAreaId: 121,
            xBtnId: 124,
            xAreaAttachValue: "转派至投诉处理专员",
          });
        }
      });
  }

  private refreshData() {
    const reqData = { ...this.ownModel, workOrderType: this.currOrderType };
    // if(reqData.roleId){
    //   reqData.roleName = this.roleDataSet?.find(item=>item.id === reqData.roleId).roleName
    // }
    this.caseWorkorderPageService
      .queryTransferUser(
        reqData ,
        this.pageService
      )
      .subscribe((data) => {
        if (data) {
          this.tableDataSet = data;
        }
      });
  }

  /**
   * 远程查询机构
   */

  private remoteMethod(query) {
    if (query !== "") {
      this.loadings = true;
      this.departmentService
        .queryDepartment({ deptName: query })
        .subscribe((res) => {
          this.optionsList = res;
        });
    } else {
      this.optionsList = [];
    }
  }

  private handleAnother(row) {
    this.$prompt("转派原因", "您确认将此工单转派给该用户吗?", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "返回",
      inputPlaceholder: "50个汉字简要描述",
      inputValidator: (value) => {
        if (!value) {
           if (!value) {
          return "请输入转派原因";
        }
        }
        if (value.length > 50) {
          return "最多50个字符";
        }
        return true;
      },
    })
      .then((ret: any) => {
        const params = {
          userName: row.userName,
          bpmNos: this.bpmNo,
          remark: ret ? ret.value : "",
        };
        this.caseWorkorderPageService
          .orderTransfer({ ...params })
          .subscribe((res) => {
            if (res.code === 200 && res.success) {
              // 转派成功就什么都不返回～
              this.$message.success("工单转派成功");
              this.dialogClose();
            } else {
              this.$message.error("工单转派失败，请重试！");
            }
          });
        window.$$TraceSdk?.trace?.({
          label: "确定",
          xAreaId: 121,
          xBtnId: 122,
          xAreaAttachValue: row.employeeNumber,
        });
      })
      .catch((action) => {
        this.$message({
          type: "info",
          message: "已取消转派",
        });
        if (action === "cancel") {
          window.$$TraceSdk?.trace?.({
            label: "返回",
            xAreaId: 121,
            xBtnId: 123,
            xAreaAttachValue: row.employeeNumber,
          });
        } else {
          window.$$TraceSdk?.trace?.({
            label: "关闭icon",
            xAreaId: 121,
            xBtnId: 124,
            xAreaAttachValue: row.employeeNumber,
          });
        }
      });
  }

  private getRoleList() {
    // this.roleService.getAllRolesList().subscribe((data) => {
    //   this.roleDataSet = Array.isArray(data) ? data : [];
    // });
    this.constantConfigService
      .queryConstant({ parentParamCode: "personnelType", paramStatus: 1 })
      .subscribe((res) => {
        this.personnelType = Array.isArray(res.content) ? res.content : [];
      });
  }

  private created() {
    this.getRoleList();
    this.remoteMethod("");
  }
}
</script>
<style lang="less" scoped>
/deep/.isGlay {
  color: #b5b5b5;
  cursor: initial;
}
.dialog-footer {
  text-align: center;
}
.dialog-footer {
  .el-button {
    &.bg-c-white {
      background-color: #fff;
      color: #20a0ff;
    }
  }
}
</style>
