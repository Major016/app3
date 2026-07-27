<!-- 设置催收资源 -->
<template>
  <section class="page">
    <el-row class="resource-container">
      <el-col :span="4" class="container-left">
        <data-tree @select-change="onChange" :props="{ title: 'deptName' }" :default-expand-all="true"
          :default-expanded-keys="expandDefault" :highlight-current="true" node-key="id" ref="orgTree"
          :data="departmentData"></data-tree>
      </el-col>
      <el-col :span="20" class="container-right">
        <data-form :model="userModel" @onSearch="changePage" :page="pageService" :traceValues="traceValues">
          <template slot="inputs">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model.trim="userModel.realName" clearable :maxlength="20"></el-input>
            </el-form-item>
            <el-form-item label="员工工号" prop="employeeNumber">
              <el-input v-model.trim="userModel.employeeNumber" :maxlength="20" clearable></el-input>
            </el-form-item>
          </template>
        </data-form>
        <data-box :data="userDataSet" rowKey="id" :selectionList.sync="selectionList" @update:selectionList="updateSelectionList"
          @onPageChange="changePage" :page="pageService" :isResource="true" ref="data-box">
          <template slot="columns">
            <el-table-column label="员工工号" prop="employeeNumber" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
            <el-table-column label="姓名" prop="realName" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
            <el-table-column label="所属机构" prop="deptName" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
            <el-table-column label="分案开关" prop="caseSwitch" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
              <template slot-scope="scope">
                <div>
                  {{scope.row.caseSwitch === 'OPEN' ? "开启" : '关闭'}}
                </div>
              </template>
            </el-table-column>
            <el-table-column label="是否管理员" prop="isAdmin" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ scope.row.isAdmin == "1" ? "是" : "否" }}
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="userStatus" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ scope.row.userStatus === "ONTHEJOB" ? "在职" : "离职" }}
              </template>
            </el-table-column>
          </template>
        </data-box>
      </el-col>
    </el-row>
    <div class="operate-buttons">
      <el-button @click="close" class="bgf" :data-btn-id="traceValues.cancel">取消</el-button>
      <el-button :loading="loading" @click="commit" :data-btn-id="traceValues.confirm">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { Emit, Prop, Watch } from "vue-property-decorator";
import DataTree from "~/components/common/data-tree.vue";
import { UserService } from "~/services/management-service/user.service";

@Layout("workspace")
@Component({
  components: {
    DataTree
  }
})
export default class CollectionResource extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(UserService) private userService: UserService;

  @Prop() private turnProperty;
  @Prop() private departmentData;
  @Prop() private expandDefault;
  @Prop() private selected;
  @Prop() private loading;
  @Prop() private checkSelection;
  @Prop({ type: String, default: '' }) private deptType;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private userModel: any = {
    realName: "",
    employeeNumber: "",
    userStatus: "ONTHEJOB"
  };
  private deptId: string = "";
  private dept: any = "";
  private userDataSet: any = [];
  private selectionList: any = [];

  @Emit("changeSelectList") private emitSelectedNum(list) {
    return list;
  }

  @Emit("close") private close() {
    // const dataBox: any = this.$refs["data-box"];
    // dataBox.reset();
  }

  @Watch('expandDefault') private change(newVal, lodVal) {
    if(newVal && this.deptType === "TEL") {
      this.userModel.deptCode = newVal;
      this.refreshData();
    }
  }

  private mounted() {
    if (this.deptType === "OUTER" || this.turnProperty === 'ASSIST' && !Array.isArray(this.expandDefault)) {
      this.userModel.deptCode = this.expandDefault;
      this.refreshData();
    }
    if (this.selected) {
      this.emitSelectedNum(this.selected);
      this.$nextTick(() => {
        const dataBox: any = this.$refs["data-box"];
        if (dataBox) {
          dataBox.setSelectedDefault(this.selected);
        }
        this.selectionList = this.selected;
      })
    }
  }

  private refreshData() {
    return new Promise<void>(resolve => {
      const params = {};
      Object.keys(this.userModel).map((item) => {
        if (this.userModel[item] !== undefined && this.userModel[item].length !== 0 && this.userModel[item] !== '') {
          params[item] = this.userModel[item];
        }
      });
      if (this.deptType) params['deptType'] = this.deptType;
      this.userService.getAllUsers(params, this.pageService).subscribe(res => {
        if (Array.isArray(res)) {
          this.userDataSet = res.map(item => {
            return { proportion: "", userId: item.id, ...item, fixedCount: "" };
          });
        }
        resolve();
      })
    })
  }

  private async changePage() {
    await this.refreshData();
    this.$nextTick(() => {
      const dataBox: any = this.$refs["data-box"];
      if (dataBox) {
        dataBox.setSelectedDefault(this.selectionList);
      }
    })
  }

  /**
   * 点击获取机构id
   */
  private async onChange(value) {
    this.pageService.reset();
    this.userModel.deptCode = value.deptCode;
    this.deptId = value.id;
    this.dept = value;
    await this.refreshData();
    this.$nextTick(() => {
      const dataBox: any = this.$refs["data-box"];
      if (dataBox) {
        dataBox.setSelectedDefault(this.selectionList);
      }
    })
  }

  /**
   * 选中复选框
   */
  private updateSelectionList(list) {
    this.emitSelectedNum(list);
  }

  private commit() {
    if (this.selectionList.length === 0 && this.checkSelection) {
      this.$message("请选择催收资源");
      return;
    }
    this.$emit("commit", this.selectionList);
  }
}
</script>

<style lang="less" scoped>
.resource-container {
  border: 1px solid #e4e4e4;
  .container-left {
    border-right: 1px solid #e4e4e4;
  }
}
</style>
