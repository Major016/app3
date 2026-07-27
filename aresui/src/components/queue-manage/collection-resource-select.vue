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
        <data-form :model="userModel" @onSearch="changePage" :page="pageService">
          <template slot="inputs">
            <el-form-item label="姓名" prop="realName">
              <el-input v-model.trim="userModel.realName" clearable :maxlength="20"></el-input>
            </el-form-item>
            <el-form-item label="员工工号" prop="employeeNumber">
              <el-input v-model.trim="userModel.employeeNumber" :maxlength="20" clearable></el-input>
            </el-form-item>
          </template>
        </data-form>
        <data-box
          v-loading="tableLoading"
          :data="dataSourece"
          :hiddenIndex="true"
          :showPage="false"
          rowKey="id"
          :selectionList.sync="selectionList"
          @update:selectionList="updateSelectionList"
          @onPageChange="changePage"
          :page="pageService"
          :isResource="true"
          ref="data-box">
          <template slot="columns">
            <el-table-column label="序号" prop="index" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
              <!-- {{ pageService.limit * listQuery.page - listQuery.limit + 1 }} -->
              <template slot-scope="{ row }">
                {{ row.index }}
                <!-- {{(pageService.pageIndex - 1) * pageService.pageSize + row.index + 1}} -->
              </template>
            </el-table-column>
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
        <div style="text-align: right;margin-bottom: 10px;" v-if="userDataSet.length">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pageService.pageIndex"
            :page-sizes="[20, 40, 60, 100, 200]"
            :page-size="pageService.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pageService.total">
          </el-pagination>
        </div>
      </el-col>
    </el-row>
    <div class="operate-buttons">
      <el-button @click="close" class="bgf">取消</el-button>
      <el-button :loading="loading" @click="commit">确定</el-button>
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
import { State } from "vuex-class";

@Layout("workspace")
@Component({
  components: {
    DataTree
  }
})
export default class CollectionResource extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(UserService) private userService: UserService;
  @State private userData

  @Prop() private departmentData;
  @Prop() private expandDefault;
  @Prop() private selected;
  @Prop() private ruleId;
  @Prop() private loading;
  @Prop() private medResourceParams;

  private userModel: any = {
    realName: "",
    employeeNumber: "",
    ruleId: "",
    businessType: "",
  };
  private deptId: string = "";
  private dept: any = "";
  private userDataSet: any = [];
  private selectionList: any = [];
  private dataSourece: any = [];
  private tableLoading = false;

  @Emit("changeSelectList") private emitSelectedNum(list) {
    return list;
  }

  @Emit("close") private close() {
    // const dataBox: any = this.$refs["data-box"];
    // dataBox.reset();
  }

  private async created() {
    this.userModel.deptCode = this.expandDefault;
    this.userModel.ruleId = this.ruleId;
    this.userModel.businessType = this.userData.isMediationTenant ? "MEDIATION" : "COLLECTION";
    if (this.medResourceParams) {
      Object.keys(this.medResourceParams).map((item) => {
         this.userModel[item] = this.medResourceParams[item];
      });
    }
    await this.refreshData();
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
    this.tableLoading = true;
    return new Promise<void>(resolve => {
      this.userService.getRuleAllUsers(this.userModel).subscribe(res => {
        const selectedList: any[] = [];
        const list = Array.isArray(res) ? res : [];
        this.selected?.forEach(select => {
          const index = list?.findIndex(item => select.id === item.id);
          if (index > -1) {
            const [target] = list?.splice(index, 1);
            selectedList.push(target);
          }
        });
        this.userDataSet = selectedList?.concat(list)?.map((item, index) => {
          return { proportion: "", userId: item.id, ...item, fixedCount: "", index: index +1 };
        });
        this.dataSourece = this.userDataSet?.slice(0, this.pageService.pageSize);
        this.pageService.total = this.userDataSet?.length;
        this.tableLoading = false;
        resolve();
      })
    })
  }

  private handleSizeChange(size) {
    this.pageService.pageSize = size;
    const start = (this.pageService.pageIndex-1) * this.pageService.pageSize;
    const end = start + this.pageService.pageSize;
    this.dataSourece = this.userDataSet.slice(start, end);
    this.setSelectedDefault();
  }

  private handleCurrentChange(current) {
    this.pageService.pageIndex = current;
    //比如点击是2，并且pageSize是10的时候 那么数据下标是 10开始就是10
    current = (current-1) * this.pageService.pageSize;
    const length = this.userDataSet.length;
    // 当点击2的时候如果第二页是最后一页进入else全部展示
    this.dataSourece = length > current + this.pageService.pageSize ? this.userDataSet.slice(current, current + this.pageService.pageSize) : this.userDataSet.slice(current, this.userDataSet.length);
    this.setSelectedDefault();
  }

  private async changePage() {
    await this.refreshData();
    this.setSelectedDefault();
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
    this.setSelectedDefault();
  }

  private setSelectedDefault() {
    this.$nextTick(() => {
      const dataBox: any = this.$refs["data-box"];
      if (dataBox) {
        dataBox.setSelectedDefault(this.selectionList);
      }
    });
  }

  /**
   * 选中复选框
   */
  private updateSelectionList(list) {
    this.emitSelectedNum(list);
  }

  private commit() {
    if (this.selectionList.length === 0) {
      this.$message(this.userData.isMediationTenant ? "请选择调解资源" : "请选择催收资源");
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
