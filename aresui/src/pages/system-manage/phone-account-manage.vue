<!-- 手机账号配置 -->
<template>
  <section class="page">
    <data-form ref="data-formt" :model="settleCaseModel" @onSearch="handleSearch" @handleResetForm="resetForm" :page="pageService">
      <template slot="inputs">
        <el-form-item label="" prop="type">
          <el-select v-model="settleCaseModel.type" placeholder="请选择" @change="clear">
            <el-option v-for="{index,name} in option.typeList" :key="index" :label="name" :value="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="staffUserName">
          <!-- 用户名：支持批量 -->
          <template v-if="settleCaseModel.type === 'staffUserName'">
            <el-select
              class="myselect"
              @remove-tag="onComplexInpClear('staffUserName')"
              :popper-append-to-body="false"
              collapse-tags
              multiple
              v-model="batchValue.staffUserNameValue"
              v-if="batchValue.staffUserNameValue && batchValue.staffUserNameValue.length"
            ></el-select>
            <el-input v-else v-model.trim="settleCaseModel.staffUserName" placeholder="请输入">
              <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('staffUserName')"></i>
            </el-input>
          </template>
          <!-- 姓名或工号：普通输入框 -->
          <el-input
            v-else
            v-model.trim="settleCaseModel[settleCaseModel.type]"
            placeholder="请输入">
          </el-input>
        </el-form-item>
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        <el-form-item v-auth="supplierListAuth" label="手机供应商：" prop="mobileSupplier">
          <el-select v-model="settleCaseModel.mobileSupplier" placeholder="请选择" clearable>
            <el-option v-for="item in supplierList" :key="item" :label="item" :value="item"></el-option>
          </el-select>
        </el-form-item>
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        <el-form-item label="手机账号：" prop="mobileAccount">
          <el-select
            class="myselect"
            @remove-tag="onComplexInpClear('mobileAccount')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="batchValue.mobileAccountValue"
            v-if="batchValue.mobileAccountValue && batchValue.mobileAccountValue.length"
          ></el-select>
          <el-input v-else v-model.trim="settleCaseModel.mobileAccount" placeholder="请输入">
            <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('mobileAccount')"></i>
          </el-input>
        </el-form-item>
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        &nbsp;
        <el-form-item label="" prop="deviceType">
          <el-select v-model="settleCaseModel.deviceType" placeholder="请选择" @change="deviceClear">
            <el-option v-for="{index,name} in option.deviceTypeList" :key="index" :label="name" :value="index"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="deviceValue">
          <!-- 手机号：支持批量 -->
          <template v-if="settleCaseModel.deviceType === 'mobileNumber'">
            <el-select
              class="myselect"
              @remove-tag="onComplexInpClear('mobileNumber')"
              :popper-append-to-body="false"
              collapse-tags
              multiple
              v-model="batchValue.mobileNumberValue"
              v-if="batchValue.mobileNumberValue && batchValue.mobileNumberValue.length"
            ></el-select>
            <el-input v-else v-model.trim="settleCaseModel.mobileNumber" placeholder="请输入">
              <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('mobileNumber')"></i>
            </el-input>
          </template>
          <!-- 设备号：支持批量 -->
          <template v-else>
            <el-select
              class="myselect"
              @remove-tag="onComplexInpClear('deviceId')"
              :popper-append-to-body="false"
              collapse-tags
              multiple
              v-model="batchValue.deviceIdValue"
              v-if="batchValue.deviceIdValue && batchValue.deviceIdValue.length"
            ></el-select>
            <el-input v-else v-model.trim="settleCaseModel.deviceId" placeholder="请输入">
              <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('deviceId')"></i>
            </el-input>
          </template>
        </el-form-item>
      </template>
    </data-form>
    <div :style="getStyle()">
      <el-button v-auth="2515007" @click="modify({})" class="search-button" style="height: 30px;">新增</el-button>
      <el-button v-auth="2515012" @click="dialog.uploadFlag=true" class="reset-button" style="height: 30px;">导入</el-button>
      <el-button v-auth="2515009" @click="deleteItem" class="search-button" style="height: 30px;">删除</el-button>
    </div>
    <el-table @selection-change="handleSelectionChange" :data="appData" size="small" class="out-table">
      <el-table-column
        type="selection"
        fixed
        width="55">
      </el-table-column>
      <el-table-column label="用户名" prop="staffUserName" show-overflow-tooltip></el-table-column>
      <el-table-column label="姓名" prop="staffRealName" show-overflow-tooltip></el-table-column>
      <el-table-column label="工号" prop="staffNumber" show-overflow-tooltip></el-table-column>
      <el-table-column label="手机供应商" prop="mobileSupplier" show-overflow-tooltip></el-table-column>
      <el-table-column label="手机账号" prop="mobileAccount" show-overflow-tooltip></el-table-column>
      <el-table-column label="设备号" prop="deviceId" show-overflow-tooltip></el-table-column>
      <el-table-column label="卡槽1手机号" prop="mobileNumber" show-overflow-tooltip></el-table-column>
      <el-table-column label="卡槽2手机号" prop="mobileNumber2" show-overflow-tooltip></el-table-column>
      <el-table-column :formatter="(row) => $filter.dateTimeFormat(row.updatedAt)" label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作人" prop="updatedBy" show-overflow-tooltip></el-table-column>
      <el-table-column label="操作" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" v-auth="2515006" @click="modify(scope.row)">编辑</el-button>
          <el-button type="text" v-auth="2515009" @click="deleteRole(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination :current-page="page" layout="total, sizes, prev, pager, next, jumper" :page-size="size" :page-sizes="pageSizeOpts" :total="total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" style="margin: 10px 0; text-align: right;"></el-pagination>
    <!--新增/修改賬號弹出框-->
    <el-dialog v-if="dialog.modify" :title="roleObj && roleObj.id ? '编辑手机账号': '新增手机账号'" :visible.sync="dialog.modify" width="500px" @open="$nextTick(() => $refs['phone-account-configlist'].reset())">
      <phone-account-configlist :supplierList="supplierList"  :roleData="roleObj" @close="dialog.modify = false" @refreshList="refreshData" ref="phone-account-configlist"></phone-account-configlist>
    </el-dialog>
    <!-- 导入手机账号 -->
    <el-dialog title="导入手机账号" @close="closeHandwork('upload-dom')" :center="true" :visible.sync="dialog.uploadFlag" width="700px" :close-on-click-modal="false" :close-on-press-escape="false">
      <phone-account-upload :refreshData="refreshData" :model="uploadModel" :caseNumbers="caseNumbers" type="uploadAllocation" @sendUploadParams="getUploadParams" @success="refreshData" @close="dialog.uploadFlag = false" v-if="dialog.uploadFlag" ref="upload-dom"></phone-account-upload>
    </el-dialog>
    <!-- 批量输入弹窗 -->
    <el-dialog
      :title="batchValue.title"
      :center="true"
      :visible.sync="dialog.batchEnter"
      width="500px"
      @close="batchValue.value='',countLimit=false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.batchEnter">
        支持输入多条数据，每行一条，最多200条！
        <el-input type="textarea" :rows="5" v-model="batchValue.value" @input="countLimit=false"></el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{batchValue.value.split('\n') ? batchValue.value.split('\n').length : ''}}条, 超出最大限制200条。
        </p>
        <div style="text-align: right; margin-top: 10px;">
          <el-button @click="dialog.batchEnter=false, batchValue.value='',countLimit=false" size="small">取消</el-button>
          <el-button type="primary" @click="batchEnterConfirm" size="small">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { PhoneAccountService } from "~/services/domain-service/phone-account-service";
import PhoneAccountTable from './phone-account-table.vue';
import PhoneAccountConfiglist from './phone-account-configlist.vue';
import PhoneAccountUpload from "~/pages/system-manage/phone-account-upload.vue";
import { LoginService } from "~/services/management-service/login.service";
import {State} from "vuex-class";

@Auth(2515)
@Layout("workspace")
@Component({
  components: {
    PhoneAccountUpload,
    PhoneAccountTable,
    PhoneAccountConfiglist
  }
})
export default class PhoneAccountManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(PhoneAccountService) private PhoneAccountService: PhoneAccountService;
  @Dependencies(LoginService) private loginService: LoginService;
  @State private controlResource: any[];
  @State private userData;
  @State private userToken: string;

  private settleCaseModel: any = {
    type: "staffUserName",
    deviceType: "mobileNumber",
    staffUserName: "",
    staffRealName: "",
    staffNumber: "",
    mobileSupplier: "",
    deviceId: "",
    mobileAccount: "",
    mobileNumber: "",
    // 批量查询时使用的复数字段（传递数组）
    staffUserNames: [],
    mobileAccounts: [],
    mobileNumbers: [],
    deviceIds: [],
  };
  private option: any = {
    typeList: [{index: 'staffUserName', name: '用户名'},{index: 'staffRealName', name: '姓名'},{index: 'staffNumber', name: '工号'}],
    deviceTypeList: [{index: 'mobileNumber', name: '手机号'},{index: 'deviceId', name: '设备号'}],
  };
  // 批量查询字段配置：title-弹窗标题，type-batchValue中存储批量标签的键名，code-批量时使用的复数字段名
  private batchFieldConfig = {
    staffUserName: { title: '用户名', type: 'staffUserNameValue', code: 'staffUserNames' },
    mobileAccount: { title: '手机账号', type: 'mobileAccountValue', code: 'mobileAccounts' },
    mobileNumber: { title: '手机号', type: 'mobileNumberValue', code: 'mobileNumbers' },
    deviceId: { title: '设备号', type: 'deviceIdValue', code: 'deviceIds' },
  };
  private dialog: any = {
    modify: false,
    module: false,
    list: false,
    uploadFlag: false,
    batchEnter: false
  };
  private countLimit: boolean = false; // 批量输入是否超出数量限制
  // 批量输入弹窗状态：value-文本域内容，type-当前字段在batchValue中的键名，fieldName-对应settleCaseModel中的字段名
  private batchValue: any = {
    value: '',
    type: ''
  };
  private roleObj: any = {};

  private uploadModel: any = {
    caseSum: 0,
    overdueAmountSum: 0,
    turnProperty: "",
    ruleCode: "",
    helpDate: "",
    distributionMode: "",
    selectedNum: 0
  };
  private caseNumbers: any = [];
  private appData: any = [];
  private page: any = 1;
  private size: any = 20;
  private total: any = 0;
  private pageSizeOpts: any[] = [20, 40, 60, 100, 200];
  private multipleSelection: any = [];
  private supplierList: any = []; // 供应商列表
  private supplierListAuth: number = 2515001;

  private created() {
    this.refreshData();
    if (this.controlResource.some(button => button.id === this.supplierListAuth)) {
      this.getMobileSupplier();
    }
  }

  private getMobileSupplier() {
    return new Promise<void>(resolve => {
      if (this.supplierList.length) {
        return resolve();
      } else {
        // 获取供应商列表
        this.PhoneAccountService.getMobileSupplier({}).subscribe(res => {
          if (res && Array.isArray(res.data)) {
            this.supplierList = res.data;
          }
          resolve();
        });
      }
    });
  }

  private modify(row) {
    this.getMobileSupplier()
    .then(() => {
      this.dialog.modify = true;
      this.roleObj = { ...row };
    })
  }


  /**
   * 切换第一组下拉（用户名/姓名/工号）时，清空输入值和批量状态
   */
  private clear(e) {
    this.settleCaseModel.type = e;
    this.settleCaseModel.staffUserName = "";
    this.settleCaseModel.staffRealName = "";
    this.settleCaseModel.staffNumber = "";
    this.settleCaseModel.staffUserNames = [];
    this.batchValue.staffUserNameValue = undefined;
  }

  /**
   * 切换第二组下拉（手机号/设备号）时，清空输入值和批量状态
   */
  private deviceClear(e) {
    this.settleCaseModel.deviceType = e;
    this.settleCaseModel.deviceId = "";
    this.settleCaseModel.mobileNumber = "";
    this.settleCaseModel.deviceIds = [];
    this.settleCaseModel.mobileNumbers = [];
    this.batchValue.deviceIdValue = undefined;
    this.batchValue.mobileNumberValue = undefined;
  }

  /**
   * 搜索按钮点击处理：重置分页参数后刷新数据
   */
  private handleSearch() {
    this.page = 1;
    this.refreshData();
  }

  private refreshData() {
    this.settleCaseModel.pageSize = this.size;
    this.settleCaseModel.pageNumber = this.page - 1;
    this.PhoneAccountService.mobileAccount(this.settleCaseModel).subscribe(res => {
      if (res && res.data && Array.isArray(res.data.data)) {
        this.appData = res.data.data;
        this.total = res.data.total;
      }
    });
  }

  /**
   * 提交输入表单
   */
  private submitForm() {
    this.page = 1;
    const dataform: any = this.$refs["data-formt"];
    dataform.submitForm();
  }

  /**
   * 重置输入表单
   */
  private resetForm() {
    const dataform: any = this.$refs["data-formt"];
    dataform.resetForm();
    this.settleCaseModel = {
      type: "staffUserName",
      deviceType: "mobileNumber",
      staffUserName: "",
      staffRealName: "",
      staffNumber: "",
      mobileSupplier: "",
      deviceId: "",
      mobileAccount: "",
      mobileNumber: "",
      staffUserNames: [],
      mobileAccounts: [],
      mobileNumbers: [],
      deviceIds: [],
    };
    this.batchValue = {
      value: '',
      type: ''
    };
  }

  /**
   * 关闭弹框
   */
  private closeHandwork(ref) {
    const el = (this.$refs[ref] as any);
    if (el) {
      el.reset();
    }
    this.uploadModel = {
      caseSum: 0,
      overdueAmountSum: 0,
      turnProperty: "",
      ruleCode: "",
      helpDate: "",
      distributionMode: "",
      selectedNum: 0
    };
    this.caseNumbers = [];
  }
  /**
   * 接收上传分配数据
   */
  private getUploadParams(params) {
    this.uploadModel = {
      caseSum: params.caseSum,
      overdueAmountSum: params.overdueAmountSum,
      turnProperty: params.turnProperty,
      ruleCode: params.ruleCode,
      helpDate: params.helpDate,
      distributionMode: params.distributionMode,
      selectedNum: params.selectedNum
    };
    this.caseNumbers = params.caseNumbers;
  }

  // 批量删除
  private deleteItem() {
    if (this.multipleSelection.length === 0) {
      this.$message({
        type: 'error',
        message: '请先选择要删除的项！'
      });
    } else {
      this.$confirm('确认删除该记录吗?', '提示', {
        cancelButtonText: '取消',
        confirmButtonText: '确定',
        type: 'info'
      }).then(() => {
        let ids: any = `delete?ids=`
        this.multipleSelection.map((item, index) => {
          if (item.id) {
            ids = ids + item.id + (this.multipleSelection.length === index + 1 ? '' : ',');
          }
        });
        this.PhoneAccountService.deleteListRole({ ids }).subscribe(res => {
          this.$message({
            type: 'success',
            message: '删除成功!'
          });
          // 若删除的记录中包含当前登录用户，刷新 userData
          const hasSelf = this.multipleSelection.some(item => item.staffUserName === this.userData.userName);
          if (hasSelf) {
            this.refreshUserData();
          }
          this.refreshData();
        });
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        });
      });
    }
  }
  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private pageSizeChange(val) {
    this.size = val;
    // 每次更新siez重置page（当size不够的时候page会重置为1，如果不手动重置，会导致pageIndexChange触发，调两次接口）
    this.page = 1;
    this.refreshData();
  }
  private handleSelectionChange(val) {
    this.multipleSelection = val;
  }
  private deleteRole(row) {
    this.$confirm('确认删除该记录吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }).then(() => {
      const ids: any = `delete?ids=${row.id}`
      this.PhoneAccountService.deleteListRole({ ids }).subscribe(res => {
        this.$message({
          type: 'success',
          message: '删除成功!'
        });
        // 若删除的是当前登录用户的记录，刷新 userData
        if (row.staffUserName === this.userData.userName) {
          this.refreshUserData();
        }
        this.refreshData();
      });
    }).catch(() => {
      this.$message({
        type: 'info',
        message: '已取消删除'
      });
    });
  }
  private workout(val) {
    let lable = '';
    this.option.typeList.map((item) => {
      if (item.index === val) {
        lable = item.name;
      }
    });
    return lable;
  }
  /**
   * 打开批量输入弹窗
   */
  private showBatchDialog(name: string) {
    const config = this.batchFieldConfig[name];
    this.dialog.batchEnter = true;
    this.batchValue.title = config.title;
    this.batchValue.type = config.type;
    this.batchValue.fieldName = name;
  }

  /**
   * 批量输入确认：将换行分隔的文本转为数组赋值到复数字段（如 staffUserNames），同时清空单数字段
   * 批量搜索用 xxxs 传递数组，非批量搜索用 xxx 传递字符串
   */
  private batchEnterConfirm() {
    // 按换行拆分，去除空白行
    const list: any[] = this.batchValue.value.split('\n').map(el => el.trim()).filter(item => item);
    if (!list || !list.length) {
      this.$message.warning('请输入内容');
      return;
    }
    if (list.length > 200) {
      this.countLimit = true;
      return;
    }
    const config = this.batchFieldConfig[this.batchValue.fieldName];
    // 设置 el-select 显示的标签，用于展示批量状态
    this.batchValue[this.batchValue.type] = ['批量数据'];
    // 批量数组写入复数字段（如 staffUserNames）
    this.settleCaseModel[config.code] = list;
    // 清空单数字段（如 staffUserName）
    this.settleCaseModel[this.batchValue.fieldName] = '';
    this.dialog.batchEnter = false;
    this.batchValue.value = '';
  }

  /**
   * 清除批量输入内容：清空复数字段数组，恢复单数字段为空字符串
   * 因 batchValue 的动态属性非响应式，需调用 $forceUpdate 强制刷新视图
   */
  private onComplexInpClear(name: string) {
    const config = this.batchFieldConfig[name];
    this.batchValue[config.type] = undefined;
    // 清空复数字段（如 staffUserNames）
    this.settleCaseModel[config.code] = [];
    // 恢复单数字段为空字符串
    this.settleCaseModel[name] = '';
    this.$forceUpdate();
  }

  private getStyle() {
    const length: any = screen.width  - 300;
    return 'margin-left: 10px; margin: 10px 0 10px 10px; width: ' + length + 'px';
  }

  /**
   * 若操作的是当前登录用户的记录，重新获取用户数据以刷新 Store
   */
  private refreshUserData() {
    this.loginService.getUserByToken(this.userToken).subscribe((user) => {
      if (typeof user === 'object') {
        this.$store.dispatch('updateUserLoginData', user);
      }
    });
  }
}
</script>

<style lang="less" scoped>
.eltab {
  margin: 10px 0 0 20px;
}
.el-form-item__content {
  width: 100%;
}
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/.myselect {
  .el-icon-arrow-up:before {
    content: none!important;
  }
  .el-select-dropdown {
    display: none!important;
  }
}
</style>
