<template>
  <section class="page outsource-commission">
    <data-form
      ref="data-formt"
      :model="cloudPhoneModel"
      @onSearch="searchData"
      @handleResetForm="resetForm"
      :page="pageService"
    >
      <template slot="inputs">
        <el-form-item label="员工姓名：" prop="realName">
          <el-input
            v-model="cloudPhoneModel.realName"
            placeholder="请输入"
          ></el-input>
        </el-form-item>
        <el-form-item label="用户名：" prop="userName">
          <el-select
            class="myselect"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="cloudPhoneModel.userNameValue"
            v-if="
              cloudPhoneModel.userNameValue &&
              cloudPhoneModel.userNameValue.length
            "
            @remove-tag="
              (cloudPhoneModel.userNameValue = undefined),
                (cloudPhoneModel.userNames = undefined),
                (cloudPhoneModel.userName = ''),
                $forceUpdate()
            "
          >
          </el-select>
          <el-input v-model.trim="cloudPhoneModel.userName" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="onShowMoreDialog"
            ></i>
          </el-input>
        </el-form-item>

        <el-form-item label="云手机账号：" prop="mobileAccount">
          <el-select
            class="myselect"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="cloudPhoneModel.mobileAccountValue"
            v-if="
              cloudPhoneModel.mobileAccountValue &&
              cloudPhoneModel.mobileAccountValue.length
            "
            @remove-tag="
              (cloudPhoneModel.mobileAccountValue = undefined),
                (cloudPhoneModel.mobileAccounts = undefined),
                (cloudPhoneModel.mobileAccount = ''),
                $forceUpdate()
            "
          >
          </el-select>
          <el-input v-model.trim="cloudPhoneModel.mobileAccount" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="
                (dialog.findMoreInfo = true),
                  (fitleValue.type = 'mobileAccountValue'),
                  (fitleValue.title = '云手机账号'),
                  (fitleValue.code = 'mobileAccounts')
              "
            ></i>
          </el-input>
        </el-form-item>
      </template>
    </data-form>

    <div :style="getStyle()">
      <el-button @click="importExcel"  type="primary" class="search-button" v-auth="251560010338"
        style="height: 30px"
        >导入Excel</el-button
      >
    </div>

    <el-table :data="list" size="small" class="out-table">
      <el-table-column prop="step" label="序号" width="50px" />
      <el-table-column
        label="员工姓名"
        prop="realName"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="用户名"
        prop="userName"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="所属机构"
        prop="deptName"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="云手机账号"
        prop="mobileAccount"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="创建时间"
        prop="createdAt"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="操作人"
        prop="createdBy"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column label="操作" fixed="right">
        <template slot-scope="scope">
          <el-button
            v-auth="251560010304"
            v-show="!!scope.row.mobileAccount"
            v-if="!!scope.row.mobileAccount"
            type="text"
            @click="removePhone(scope.row)"
            >移除</el-button
          >
          <el-button
            v-auth="251560010305"
            v-show="!scope.row.mobileAccount"
            v-if="!scope.row.mobileAccount"
            type="text"
            @click="assignmentPhone(scope.row)"
            >分配</el-button
          >
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      :current-page="page"
      layout="total, sizes, prev, pager, next, jumper"
      :page-size="size"
      :page-sizes="pageSizeOpts"
      :total="total"
      @current-change="pageIndexChange"
      @size-change="pageSizeChange"
      size="small"
      style="margin: 10px 0; text-align: right"
    ></el-pagination>
    <el-dialog
      @close="(fitleValue.value = undefined), (countLimit = false)"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="dialog.findMoreInfo"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input
          type="textarea"
          :rows="5"
          v-model="fitleValue.value"
          @input="countLimit = false"
        ></el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{
            this.fitleValue.value.split("\n")
              ? this.fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button
            @click="
              (dialog.findMoreInfo = false),
                (fitleValue.value = undefined)
                (countLimit = false)
            "
            class="bgf"
            >取消</el-button
          >
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 导入Excel -->
    <el-dialog
      title="导入Excel"
      v-if="importDialog.visible"
      :visible.sync="importDialog.visible"
      :close-on-click-modal="false"
      width="500px"
    >
      <import-excel-modal @close="importDialog.visible = false" @refresh="refreshData">
      </import-excel-modal>
    </el-dialog>

    <!--分配-->
    <el-dialog
      title="分配"
      v-if="assignedDialog.visible"
      :visible.sync="assignedDialog.visible"
      :close-on-click-modal="false"
      width="500px"
    >
      <add-phone-account
        :addData="addData"
        @close="assignedDialog.visible = false"
        @refreshList="searchData"
      >
      </add-phone-account>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import AddPhoneAccount from "./components/add-phone-account.vue";
import ImportExcelModal from "./components/import-excel-modal.vue";
import { CloudPhoneAccountService } from "~/services/domain-service/cloud-phone-account-service";
import { Watch } from "vue-property-decorator";

@Layout("workspace")
@Component({
  components: {
    AddPhoneAccount,
    ImportExcelModal
  },
})
export default class CloudPhoneAccount extends Vue {
  @Dependencies(CloudPhoneAccountService)
  private CloudPhoneAccountService: CloudPhoneAccountService;

  @Dependencies(PageService) private pageService: PageService;

  private cloudPhoneModel: any = {
    realName: "",
    userName: "",
    userNameValue: "",
    userNames: undefined,
    mobileAccount: "",
    mobileAccounts: undefined,
    mobileAccountValue: "",
  };

  private list: any = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  private dialog: any = {
    findMoreInfo: false,
  };

  private assignedDialog: any = {
    visible: false,
  };

  private importDialog: any = {
    visible: false,
  };
  private addData: any = {};

  // 用户名或云手机账号输入多个时，是否有超出500
  private countLimit: boolean = false;

  private fitleValue: any = {
    value: "",
    type: "",
    code: "",
  };

  private created() {
    this.refreshData();
  }

  private onShowMoreDialog() {
    this.dialog.findMoreInfo = true;
    this.fitleValue.type = "userNameValue";
    this.fitleValue.title = "用户名";
    this.fitleValue.code = "userNames";
  }


  // 批量搜索
  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split("\n").filter((i) => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.cloudPhoneModel[this.fitleValue.type] = ["批量数据"];
    this.cloudPhoneModel[this.fitleValue.code] = list;
    this.cloudPhoneModel[this.fitleValue.code.slice(0, -1)] = "";
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = "";
  }

  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    this.refreshData();
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private searchData() {
    this.page = 1;
    this.refreshData();
  }
  /**
   * 刷新数据
   */
  private refreshData() {
    const { mobileAccounts, userNames, realName, userName, mobileAccount } =
      this.cloudPhoneModel;
    const reqObj: any = { realName };
    if (mobileAccount) {
      reqObj.mobileAccount = mobileAccount;
    } else if (mobileAccounts?.length > 0) {
      reqObj.mobileAccounts = mobileAccounts;
    }
    if (userName) {
      reqObj.userName = userName;
    } else if (userNames?.length > 0) {
      reqObj.userNames = userNames;
    }

    this.CloudPhoneAccountService.mobileAccount({
      data: reqObj,
      pageObj: { pageSize: this.size, pageNumber: this.page },
    }).subscribe((res) => {
      if (res && res.content) {
        this.total = res.totalElements;
        this.list =
          res.content.map((item, index) => {
            return { step: index + 1, ...item };
          }) || [];
      } else {
        this.list = [];
      }
    });
  }

  /**
   * 重置输入表单
   */
  private resetForm() {
    this.cloudPhoneModel = {
      realName: "",
      userName: "",
      userNameValue: "",
      userNames: undefined,
      mobileAccount: "",
      mobileAccounts: undefined,
      mobileAccountValue: "",
    };
    this.page = 1;
  }

  /**
   * 移除
   */
  private removePhone(row) {
    this.$confirm("确定要移除吗", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.CloudPhoneAccountService.removeMobileAccount({
          userName: row.userName,
        }).subscribe((res) => {
          if (!res) {
            this.$message({
              type: "success",
              message: "移除成功!",
            });
            this.refreshData();
          }
        });
      })
      .catch();
  }

  /**
   * 分配
   */
  private assignmentPhone(row) {
    this.assignedDialog = {
      visible: true,
    };
    this.addData = row;
  }

  /**
   * 导入Excel
   */
  private importExcel() {
    // 打开导入Excel弹窗
    this.importDialog = { visible: true };
  }
   private getStyle() {
    const length: any = screen.width  - 300;
    return 'margin-left: 10px; margin: 10px 0 10px 10px; width: ' + length + 'px';
  }
}
</script>

<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none !important;
  }
  .el-select-dropdown {
    display: none !important;
  }
}
</style>
