<!-- 人员管理 -->
<template>
  <section class="page workforce-manage">
    <data-form :model="workforceModel" @onSearch="refreshData" :page="pageService" @handleResetForm="resetData">
      <template slot="inputs">
        <el-form-item label="姓名：" prop="realName">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple
            v-model="workforceModel.realNameValue" v-if="
              workforceModel.realNameValue &&
              workforceModel.realNameValue.length
            " @remove-tag="
              (fitleValue.realNameValue = undefined),
              (workforceModel.realNameList = undefined),
              (workforceModel.realName = ''),
              $forceUpdate()
              ">
          </el-select>
          <el-input v-model.trim="workforceModel.realName" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="
              (dialog.findMoreInfo = true),
              (fitleValue.type = 'realNameValue'),
              (fitleValue.title = '姓名'),
              (fitleValue.code = 'realNameList')
              "></i>
          </el-input>
        </el-form-item>
        <el-form-item label="用户名：" prop="userName">
          <el-select class="myselect" :popper-append-to-body="false" collapse-tags multiple
            v-model="workforceModel.userNameValue" v-if="
              workforceModel.userNameValue &&
              workforceModel.userNameValue.length
            " @remove-tag="
              (fitleValue.userNameValue = undefined),
              (workforceModel.userNameList = undefined),
              (workforceModel.userName = ''),
              $forceUpdate()
              ">
          </el-select>
          <el-input v-model.trim="workforceModel.userName" v-else>
            <i class="el-icon-notebook-2" slot="suffix" @click="
              (dialog.findMoreInfo = true),
              (fitleValue.type = 'userNameValue'),
              (fitleValue.title = '用户名'),
              (fitleValue.code = 'userNameList')
              "></i>
          </el-input>
        </el-form-item>
        <el-form-item label="组织机构：" prop="deptId">
          <el-select v-model="workforceModel.deptId" multiple collapse-tags clearable>
            <el-option v-for="item in deptList" :key="item.id" :label="item.deptName" :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分案开关：" prop="caseSwitch">
          <el-select v-model="workforceModel.caseSwitch" clearable>
            <el-option label="开启" value="OPEN"></el-option>
            <el-option label="关闭" value="CLOSE"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <div class="workforce-content">
      <div class="content-header">
        <el-date-picker @change="refreshData" v-model="currentMonth" value-format="yyyy-M" type="month"
          placeholder="选择年月" style="width: 150px; margin-right: 10px"></el-date-picker>
        <el-button @click="backToday">返回今天</el-button>
        <div class="header-right">
          <el-button v-auth="603007" @click="handleClickWorkforceManage">排班管理</el-button>
          <el-button @click="setBtn" v-auth="603001">排班设置</el-button>
          <el-button @click="dialog.batchImportFlag = true" v-auth="603003">
            批量导入
          </el-button>
          <el-button @click="downloadWorkforceData" v-auth="603004">
            导出
          </el-button>
        </div>
      </div>
      <div class="content-tips">
        <i class="green-block"></i>
        绿色底代表排班标识；
        <i class="gray-block"></i>
        灰色底代表排休标识；
        <i class="purple-block"></i>
        紫色底代表排班排休都有的标识；
        <svg-icon iconName="biaoji"></svg-icon>
        代表参与分案标识；
        <svg-icon iconName="jinyong"></svg-icon>
        代表不参与分案标识；
      </div>
      <div class="content-middle">
        <el-row style="width: 100%">
          <el-col :span="10">
            <data-box class="workforce-table" :data="workforceData" rowKey="id" :selectionList.sync="selectionList"
              @onPageChange="refreshData" :page="pageService" hiddenIndex>
              <template slot="columns">
                <el-table-column label="用户名" prop="userName" show-overflow-tooltip></el-table-column>
                <el-table-column label="姓名" prop="realName" show-overflow-tooltip></el-table-column>
                <el-table-column label="组织机构" prop="deptName" show-overflow-tooltip></el-table-column>
                <el-table-column label="分案开关" prop="caseSwitch" :formatter="(row) => $filter.dictConvert(row.caseSwitch, 'SwitchState')
                  " show-overflow-tooltip></el-table-column>
                <el-table-column label="分案系数" prop="proportion" show-overflow-tooltip></el-table-column>
                <el-table-column label="排班" prop="schedulingDays" show-overflow-tooltip></el-table-column>
                <el-table-column label="排休" prop="restDays" show-overflow-tooltip></el-table-column>
              </template>
            </data-box>
          </el-col>
          <el-col :span="14">
            <workforce-date :row="workforceData" :selectionList="selectionList" @dblclickCell="dblclickCell"
              ref="workforceDate"></workforce-date>
          </el-col>
        </el-row>
      </div>
    </div>

    <!-- 排班设置 -->
    <el-dialog title="排班设置" :center="true" :visible.sync="dialog.workforceSettingFlag" :close-on-click-modal="false"
      :close-on-press-escape="false" width="700px" @close="close">
      <el-form class="workforce-set-form" :model="workforceSetModel" :rules="workforceSetRules" label-position="left"
        ref="workforce-set">
        <el-form-item label="排班时间" prop="schedulingDateList">
          <el-date-picker class="workforce-form-datepicker" v-model="workforceSetModel.schedulingDateList"
            value-format="yyyy-M-d" :picker-options="$common.datePickDisabledDate(1)" type="daterange"
            range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
          <el-checkbox v-model="workforceSetModel.partScheduling" true-label="Y" false-label="N"
            style="margin-left: 10px">参与分案</el-checkbox>
          <el-tooltip effect="dark" content="【参与分案】只决定当前用户是否有参与分案的计划，是否决定分案根据用户[分案开关]
            状态是否为启用，启用状态且选择了[参与分案]，停用状态选择了[参与分案]也不会分案。" placement="bottom">
            <i class="el-icon-question" style="margin-left: 10px"></i>
          </el-tooltip>
        </el-form-item>
        <el-form-item label="排班类型" prop="schedulingType">
          <div>
            <span>排班：</span>
            <el-checkbox v-model="workforceSetModel.scheduling" :disabled="isDisabledTypeBtn && workforceSetModel.scheduling !== 'Y'
              " true-label="Y" false-label="" label="班" @change="changeSchedulingType('scheduling')"></el-checkbox>
          </div>
          <div>
            <span>排休：</span>
            <el-checkbox v-model="workforceSetModel.schedulingRest" :disabled="isDisabledTypeBtn && workforceSetModel.schedulingRest !== 'Y'
              " true-label="Y" false-label="" label="休" @change="changeSchedulingType"></el-checkbox>
            <el-checkbox v-model="workforceSetModel.annualLeave" :disabled="isDisabledTypeBtn && workforceSetModel.annualLeave !== 'Y'
              " true-label="Y" false-label="" label="年假" @change="changeSchedulingType"></el-checkbox>
            <el-checkbox v-model="workforceSetModel.compassionateLeave" :disabled="isDisabledTypeBtn &&
              workforceSetModel.compassionateLeave !== 'Y'
              " true-label="Y" false-label="" label="事假" @change="changeSchedulingType"></el-checkbox>
            <el-checkbox v-model="workforceSetModel.sickLeave" :disabled="isDisabledTypeBtn && workforceSetModel.sickLeave !== 'Y'
              " true-label="Y" false-label="" label="病假" @change="changeSchedulingType"></el-checkbox>
            <el-checkbox v-model="workforceSetModel.schedulingOther" :disabled="isDisabledTypeBtn && workforceSetModel.schedulingOther !== 'Y'
              " true-label="Y" false-label="" label="其他" @change="changeSchedulingType"></el-checkbox>
          </div>
        </el-form-item>
        <el-form-item label="备注" prop="remake" v-show="workforceSetModel.schedulingOther === 'Y'">
          <el-input v-model="workforceSetModel.remake" placeholder="10个字以内" :maxlength="10"
            style="width: 100%"></el-input>
        </el-form-item>
      </el-form>
      <div class="help-tips">
        帮助提示：排班类型最多可选择2种，搭配不限。当选择2种时，各类型的排班或排休天数默认计算分别为0.5天。例如-选择班和年假时，
        保存后视为当前日期排班0.5天，年假0.5天。如若排班类型不选择，则视为取消，没任何排班和排休
      </div>
      <div class="operate-buttons">
        <el-button @click="close" class="bgf">取消</el-button>
        <el-button @click="commit">确定</el-button>
      </div>
    </el-dialog>

    <workforce-manage-modal ref="workforce-manage-modal" />

    <!-- 批量导入 -->
    <el-dialog title="批量导入" :center="true" :visible.sync="dialog.batchImportFlag" :close-on-click-modal="false"
      :close-on-press-escape="false" width="700px" @close="closeImport" v-loading.fullscreen="importLoading">
      <div style="text-align: right; margin-bottom: 10px">
        <el-button type="primary" @click="downloadTemplate">下载模板</el-button>
      </div>
      <div class="import-box">
        <div class="import-com">
          <label>批量导入：</label>
          <el-upload ref="upload" :headers="headers" :action="uploadUrl" :on-success="onSucess" :on-error="onError"
            :on-change="handleChange" :show-file-list="false" :auto-upload="false">
            <el-button v-if="fileName" type="text" class="txt-btn">
              <i class="el-icon-paperclip"></i>
              {{ fileName }}
            </el-button>
            <el-button v-else slot="trigger" size="small" type="primary">选取文件</el-button>
          </el-upload>
        </div>
        <div v-show="errorDate" style="margin-top: 10px">
          上传失败，点击下载
          <span @click="downloadError" style="color: red; cursor: pointer">错误信息</span>
        </div>
      </div>
      <div class="operate-buttons">
        <el-button @click="closeImport" class="bgf">取消</el-button>
        <el-button @click="commitImport" :loading="importLoading">确定</el-button>
      </div>
    </el-dialog><el-dialog @close="(fitleValue.value = undefined), (countLimit = false)" :title="fitleValue.title"
      :center="true" :visible.sync="dialog.findMoreInfo" width="500px" :close-on-click-modal="false"
      :close-on-press-escape="false">
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="fitleValue.value" @input="countLimit = false">
        </el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{
            this.fitleValue.value.split("\n")
              ? this.fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button @click="
            (dialog.findMoreInfo = false),
            (fitleValue.value = undefined),
            (countLimit = false)
            " class="bgf">取消</el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import WorkforceDate from "~/components/system-manage/workforce-manage/workforce-date.vue";
import WorkforceManageModal from "~/pages/system-manage/components/workforce-manage-modal.vue";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { managementService, commonService } from "~/config/server";
import { WorkforceService } from "~/services/management-service/workforce-manage.service";
import { DepartmentService } from "~/services/management-service/department.service";
import { State, Getter, Action, namespace } from "vuex-class";

@Layout("workspace")
@Component({
  components: {
    WorkforceDate,
    WorkforceManageModal,
  },
})
export default class WorkforceManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(WorkforceService) private workforceService: WorkforceService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @State private controlResource;
  @Ref("workforce-manage-modal") private workforceManageModal;
  private workforceModel: any = {
    realName: "",
    realNameValue: "",
    userName: "",
    userNameValue: "",
    deptId: [],
    caseSwitch: "",
  };
  private deptList: any[] = [];
  private workforceData: any = [];
  private currentMonth: any = "";
  private selectionList: any = [];
  private importLoading: boolean = false;
  private countLimit: boolean = false;
  private dialog = {
    workforceSettingFlag: false,
    batchImportFlag: false,
    findMoreInfo: false,
  };
  // 在类成员变量区域添加
  private isSubmitted: boolean = false; // 新增提交状态标记

  private fitleValue: any = {
    value: "",
    type: "",
    code: "",
  };
  private workforceSetModel: any = {
    schedulingDateList: null,
    partScheduling: "N",
    scheduling: "",
    schedulingRest: "",
    annualLeave: "",
    compassionateLeave: "",
    sickLeave: "",
    schedulingOther: "",
    remake: "",
  };
  private workforceSetRules: any = {
    schedulingDateList: [
      {
        required: true,
        message: "请选择开始时间和结束时间",
        trigger: "change",
      },
    ],
  };
  private isDisabledTypeBtn = false;
  private file: any = null;
  private fileName = "";
  private errorDate = "";

  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        managementService.workforceManageController.importSchedulingTemplate
      ),
    ].join("/");
  }

  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getFileByName,
        window.encodeURI("排班导入模板.xlsx")
      ),
    ].join("/");
  }

  private created() {
    this.getCurrentMonth();
    this.refreshData();
    this.getAllDepartmentData();
  }

  private refreshData() {
    const params = {
      ...this.workforceModel,
      currentMonth: this.currentMonth,
    };
    Object.keys(params).map((item) => {
      if ((params[item] && params[item].length === 0) || params[item] === "") {
        delete params[item];
      }
    });
    this.workforceService
      .findScheduling(params, this.pageService)
      .subscribe((res) => {
        this.workforceData = Array.isArray(res) ? res : [];
        const workforceDate = this.$refs["workforceDate"] as any;
        this.$nextTick(() => {
          if (workforceDate) {
            workforceDate.getMonthDate(this.currentMonth);
          }
        });
      });
  }

  private resetData() {
    this.workforceModel = {
      realName: "",
      realNameValue: "",
      userName: "",
      userNameValue: "",
      deptId: [],
      caseSwitch: "",
    };
  }

  private handleClickWorkforceManage() {
    this.workforceManageModal.workforceManageModalVisible = true;
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split("\n").filter((i) => i);
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    if (!list || !list.length) {
      return;
    }
    this.workforceModel[this.fitleValue.type] = ["批量数据"];
    this.workforceModel[this.fitleValue.code] = list;
    this.workforceModel[this.fitleValue.code.replace("List", "")] = "";
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = "";
  }

  // 获取全部机构
  private getAllDepartmentData() {
    this.departmentService.querySuDepartmentGet().subscribe(
      (data) => {
        this.deptList = Array.isArray(data) ? data : [];
      },
      (err) => console.log(err)
    );
  }

  private getCurrentMonth() {
    const date = new Date();
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    this.currentMonth = `${year}-${month}`;
    this.pageService.reset();
  }

  private backToday() {
    this.getCurrentMonth();
    this.refreshData();
  }

  private dblclickCell(cell) {
    // 603001 排版设置权限
    const hasAuth: boolean =
      (this.controlResource || []).findIndex((x) => x.id === 603001) > -1;
    if (!hasAuth) {
      return;
    }
    this.selectionList = [cell];
    this.dialog.workforceSettingFlag = true;
    this.workforceSetModel = {
      schedulingDateList: [cell.schedulingDate, cell.schedulingDate],
      partScheduling: cell.partScheduling,
      scheduling: cell.scheduling,
      schedulingRest: cell.schedulingRest,
      annualLeave: cell.annualLeave,
      compassionateLeave: cell.compassionateLeave,
      sickLeave: cell.sickLeave,
      schedulingOther: cell.schedulingOther,
      remake: cell.remake,
    };
    this.changeSchedulingType();
  }

  private setBtn() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择用户");
      return;
    }
    this.dialog.workforceSettingFlag = true;
  }

  private changeSchedulingType(type?) {
    if (type === "scheduling" && this.workforceSetModel.scheduling === "Y") {
      this.workforceSetModel.partScheduling = "Y";
    }

    const arr = [
      this.workforceSetModel.scheduling,
      this.workforceSetModel.schedulingRest,
      this.workforceSetModel.annualLeave,
      this.workforceSetModel.compassionateLeave,
      this.workforceSetModel.sickLeave,
      this.workforceSetModel.schedulingOther,
    ];
    const times = arr.join("").split("Y").length - 1;
    this.isDisabledTypeBtn = times > 1;
  }

  private downloadWorkforceData() {
    if (this.workforceData.length === 0) {
      this.$message.info("无数据");
      return;
    }
    const params = {
      ...this.workforceModel,
      currentMonth: this.currentMonth,
    };
    this.workforceService.exportSchedulingTemplate(params).subscribe((res) => {
      this.$common.downloadFileByStream(
        res,
        `排班_${this.$common.formatDate("yyyymmddHHMMSS", new Date())}` +
        ".xlsx"
      );
    });
  }

  private onSucess(response) {
    this.importLoading = false;
    if (response.data) {
      this.errorDate = response.data;
    } else {
      this.$message.success("导入成功");
      this.errorDate = "";
      this.closeImport();
      this.refreshData();
    }
  }

  private onError(err) {
    this.importLoading = false;
    try {
      const errMsg = JSON.parse(err.message);
      this.$notify.error(errMsg.message);
    } catch (e) {
      this.$notify.error('批量导入失败');
    }
  }

  private downloadError() {
    const exportTxt = NetService.generateRequestUrl(
      managementService.userController.exportTxt
    );
    const url = `${app.url.server}${exportTxt}${exportTxt.indexOf("?") > -1 ? "&" : "?"
      }text=${this.errorDate}`;
    window.open(url, "_self");
  }

  private downloadTemplate() {
    window.open(`${this.downloadUrl}`, "_self");
  }

  private handleChange(file, fileList) {
    this.fileName = file.name;
    this.file = file;
    if (file.status === 'ready') {
      this.isSubmitted = false;
    }
  }

  private close() {
    this.dialog.workforceSettingFlag = false;
    const from: any = this.$refs["workforce-set"];
    from.resetFields();
    this.selectionList = [];
    this.workforceSetModel = {
      schedulingDateList: null,
      partScheduling: "N",
      scheduling: "",
      schedulingRest: "",
      annualLeave: "",
      compassionateLeave: "",
      sickLeave: "",
      schedulingOther: "",
      remake: "",
    };
    this.isDisabledTypeBtn = false;
  }

  private commit() {
    const from: any = this.$refs["workforce-set"];
    from.validate((valid) => {
      if (valid) {
        const userId = this.selectionList.map((item) => item.id || item.userId);
        const schedulingBeginDate = this.workforceSetModel.schedulingDateList
          ? this.workforceSetModel.schedulingDateList[0]
          : "";
        const schedulingEndDate = this.workforceSetModel.schedulingDateList
          ? this.workforceSetModel.schedulingDateList[1]
          : "";
        const params = {
          userId,
          schedulingBeginDate,
          schedulingEndDate,
          partScheduling: this.workforceSetModel.partScheduling,
          scheduling: this.workforceSetModel.scheduling,
          schedulingRest: this.workforceSetModel.schedulingRest,
          annualLeave: this.workforceSetModel.annualLeave,
          compassionateLeave: this.workforceSetModel.compassionateLeave,
          sickLeave: this.workforceSetModel.sickLeave,
          schedulingOther: this.workforceSetModel.schedulingOther,
          remake:
            this.workforceSetModel.schedulingOther === "Y"
              ? this.workforceSetModel.remake
              : "",
        };
        this.workforceService.saveScheduling(params).subscribe((res) => {
          this.close();
          this.refreshData();
        });
      }
    });
  }

  private closeImport() {
    this.fileName = "";
    this.file = null;
    this.errorDate = "";
    this.dialog.batchImportFlag = false;
  }

  private commitImport() {
    if (this.file) {
      if (this.isSubmitted) {
        return;
      }
      this.isSubmitted = true;
      this.importLoading = true;
      (this.$refs.upload as any).submit();
    } else {
      this.$message.info("请选择上传文件");
    }
  }
}
</script>

<style lang="less" scoped>
.workforce-manage {
  padding-right: 10px;
  font-size: 12px;
  color: #606266;
}

.workforce-content {
  .content-header {
    .header-right {
      float: right;
    }
  }

  .content-tips {
    display: flex;
    align-items: center;
    padding: 10px;
    margin-top: 15px;
    background: #e6f7ff;
    border-radius: 6px;
  }

  .content-middle {
    display: flex;
  }
}

.green-block,
.gray-block,
.purple-block {
  display: inline-block;
  width: 15px;
  height: 15px;
  margin-right: 5px;
}

.green-block {
  background: #d4f7d9;
}

.gray-block {
  background: #e8e8e8;
}

.purple-block {
  background: #e5d1f6;
}

.help-tips {
  background: #e6f7ff;
  padding: 10px 25px;
  border-radius: 6px;
  border: 1px solid #91d5ff;
  line-height: 26px;
}

.import-com {
  display: flex;
  align-items: center;
}

.import-box {
  padding: 30px;
  border: 1px solid #d5d5d5;
  border-radius: 6px;
}

.txt-btn {
  font-size: 14px;
}
</style>

<style lang="less">
.workforce-form-datepicker {
  width: 220px !important;

  .el-range-separator {
    padding: 0 10px !important;
  }
}

.workforce-set-form .el-form-item>label {
  font-size: 14px !important;
  font-weight: bold;
  width: 100% !important;
  margin-bottom: 10px !important;
}

.workforce-table .el-table__header thead th {
  line-height: 40px !important;
}

.workforce-table .el-table tr {
  height: 30px !important;
}

.workforce-table .el-table,
.workforce-table .el-table__body-wrapper {
  max-height: none !important;
}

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
