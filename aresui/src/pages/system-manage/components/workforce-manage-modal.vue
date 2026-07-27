<template>
  <el-dialog
    title="班表调整发起"
    :center="true"
    :visible.sync="workforceManageModalVisible"
    width="650px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <el-form
      ref="formRef"
      label-width="90px"
      size="mini"
      :model="workforceManageForm"
      :rules="rules"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item label="分类摘要1:" prop="status1">
            <el-select
              clearable
              size="small"
              v-model="workforceManageForm.status1"
              @change="handleChangeRule1"
            >
              <el-option
                v-for="item in ruleDigestOptions1"
                :key="item.paramCode"
                :label="item.paramName"
                :value="item.paramCode"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类摘要2:" prop="status2">
            <el-select
              clearable
              size="small"
              v-model="workforceManageForm.status2"
              @change="handleChangeRule2"
            >
              <el-option
                v-for="item in ruleDigestOptions2"
                :key="item.paramCode"
                :label="item.paramName"
                :value="item.paramCode"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="选择规则:" prop="ruleConfigId">
        <el-select
          clearable
          size="small"
          v-model="workforceManageForm.ruleConfigId"
          @change="handleChangeSelectRule"
        >
          <el-option
            v-for="item in ruleOptions"
            :key="item.id"
            :label="item.ruleName"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="规则说明:">
        <pre
          style="
            font-size: 12px;
            display: inline;
            font-family: inherit;
            color: #000;
            margin-left: -25px;
          "
        >
          {{ ruleDescription }}
          </pre
        >
      </el-form-item>
      <el-form-item label=" ">
        <el-radio-group v-model="workforceManageForm.resource">
          <el-radio label="1">单笔调整</el-radio>
          <el-radio label="2">批量调整</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-divider />
      <template v-if="workforceManageForm.resource === '1'">
        <div v-if="code === 'SCHEDULE_SINGLE_SHIFT'">
          <el-form-item label="用户姓名:" prop="userId">
            <el-select
              v-model="workforceManageForm.userId"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="选择日期1:" prop="schedulingDate1">
            <el-date-picker
              v-model="workforceManageForm.schedulingDate1"
              type="date"
              placeholder="选择日期时间"
              :picker-options="setDisabled"
            />
          </el-form-item>
          <el-form-item label="选择日期2:" prop="schedulingDate2">
            <el-date-picker
              v-model="workforceManageForm.schedulingDate2"
              type="date"
              placeholder="选择日期时间"
              :picker-options="setDisabled"
            />
          </el-form-item>
        </div>
        <div v-if="code === 'SCHEDULE_MULTIPLE_SHIFT'">
          <el-form-item label="用户姓名1:" prop="userId1">
            <el-select
              v-model="workforceManageForm.userId1"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="选择日期1:" prop="moreSchedulingDate1">
            <el-date-picker
              v-model="workforceManageForm.moreSchedulingDate1"
              type="date"
              placeholder="选择日期时间"
              :picker-options="setDisabled"
            />
          </el-form-item>
          <el-form-item label="用户姓名2:" prop="userId2">
            <el-select
              v-model="workforceManageForm.userId2"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="选择日期2:" prop="moreSchedulingDate2">
            <el-date-picker
              v-model="workforceManageForm.moreSchedulingDate2"
              type="date"
              placeholder="选择日期时间"
              :picker-options="setDisabled"
            />
          </el-form-item>
        </div>
        <div v-if="code === 'SCHEDULE_OVERTIME_APPLICATION'">
          <el-form-item label="用户姓名:" prop="userId">
            <el-select
              v-model="workforceManageForm.userId"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-row>
            <el-col :span="10">
              <el-form-item label="开始时间:" prop="startDate">
                <el-date-picker
                  v-model="workforceManageForm.startDate"
                  type="date"
                  placeholder="选择日期时间"
                  :picker-options="pickerOptions"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="startTime">
                <el-radio-group
                  v-model="workforceManageForm.startTime"
                  size="mini"
                >
                  <el-radio label="0">上半天</el-radio>
                  <el-radio label="1">下半天</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="10">
              <el-form-item label="结束时间:" prop="endDate">
                <el-date-picker
                  v-model="workforceManageForm.endDate"
                  type="date"
                  placeholder="选择日期时间"
                  :picker-options="pickerOptions"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="endTime">
                <el-radio-group
                  v-model="workforceManageForm.endTime"
                  size="mini"
                >
                  <el-radio label="0">上半天</el-radio>
                  <el-radio label="1">下半天</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="分案:" prop="partScheduling">
            <el-checkbox v-model="workforceManageForm.partScheduling">
              参与分案
            </el-checkbox>
          </el-form-item>
        </div>
        <div v-if="code === 'SCHEDULE_LEAVE_APPLICATION'">
          <el-form-item label="用户姓名:" prop="userId">
            <el-select
              v-model="workforceManageForm.userId"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-row>
            <el-col :span="10">
              <el-form-item label="开始时间:" prop="startDate">
                <el-date-picker
                  v-model="workforceManageForm.startDate"
                  type="date"
                  placeholder="选择日期时间"
                  :picker-options="pickerOptions"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="startTime">
                <el-radio-group
                  v-model="workforceManageForm.startTime"
                  size="mini"
                >
                  <el-radio label="0">上半天</el-radio>
                  <el-radio label="1">下半天</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row>
            <el-col :span="10">
              <el-form-item label="结束时间:" prop="endDate">
                <el-date-picker
                  v-model="workforceManageForm.endDate"
                  type="date"
                  placeholder="选择日期时间"
                  :picker-options="pickerOptions"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="endTime">
                <el-radio-group
                  v-model="workforceManageForm.endTime"
                  size="mini"
                >
                  <el-radio label="0">上半天</el-radio>
                  <el-radio label="1">下半天</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="请假类型:" prop="leaveType">
            <el-select
              clearable
              size="small"
              v-model="workforceManageForm.leaveType"
              @change="handleChangeLeaveType"
            >
              <el-option
                v-for="item in leaveOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            v-if="workforceManageForm.leaveType === 'scheduling_other'"
            label="请假说明:"
            prop="remake"
          >
            <el-input
              type="textarea"
              maxlength="10"
              show-word-limit
              :rows="2"
              v-model="workforceManageForm.remake"
            >
            </el-input>
          </el-form-item>
          <el-form-item label="分案:" prop="partScheduling">
            <el-checkbox v-model="workforceManageForm.partScheduling">
              参与分案
            </el-checkbox>
          </el-form-item>
        </div>
        <div v-if="code === 'SCHEDULE_OVERTIME_CANCEL'">
          <el-form-item label="用户姓名:" prop="userId">
            <el-select
              v-model="workforceManageForm.userId"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间:" prop="startDate">
            <el-date-picker
              v-model="workforceManageForm.startDate"
              type="date"
              placeholder="选择日期时间"
              :picker-options="pickerOptions"
            />
          </el-form-item>
          <el-form-item label="结束时间:" prop="endDate">
            <el-date-picker
              v-model="workforceManageForm.endDate"
              type="date"
              placeholder="选择日期时间"
              :picker-options="pickerOptions"
            />
          </el-form-item>
          <el-form-item label="分案:" prop="partScheduling">
            <el-checkbox v-model="workforceManageForm.partScheduling">
              参与分案
            </el-checkbox>
          </el-form-item>
        </div>
        <div v-if="code === 'SCHEDULE_LEAVE_CANCEL'">
          <el-form-item label="用户姓名:" prop="userId">
            <el-select
              v-model="workforceManageForm.userId"
              filterable
              remote
              clearable
              :remote-method="handleReplace"
              :loading="replaceLoading"
              placeholder="请搜索用户姓名"
            >
              <el-option
                v-for="item in userOptions"
                :key="item.agentId"
                :label="item.employeeNumber + '-' + item.realName"
                :value="item.agentId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间:" prop="startDate">
            <el-date-picker
              v-model="workforceManageForm.startDate"
              type="date"
              placeholder="选择日期时间"
              :picker-options="pickerOptions"
            />
          </el-form-item>
          <el-form-item label="结束时间:" prop="endDate">
            <el-date-picker
              v-model="workforceManageForm.endDate"
              type="date"
              placeholder="选择日期时间"
              :picker-options="pickerOptions"
            />
          </el-form-item>
          <el-form-item label="分案:" prop="partScheduling">
            <el-checkbox v-model="workforceManageForm.partScheduling">
              参与分案
            </el-checkbox>
          </el-form-item>
        </div>
      </template>
      <template v-if="workforceManageForm.resource === '2'">
        <el-form-item label="批量导入:" prop="file">
          <div style="display: flex">
            <div>
              <el-upload
                ref="uploadRef"
                :headers="headers"
                :action="uploadUrl"
                :limit="1"
                accept=".xls, .xlsx"
                :data="{
                  itemCode: code,
                  configId: workforceManageForm.ruleConfigId,
                }"
                :on-success="handleSuccess"
                :on-error="handleError"
                :on-remove="handleRemove"
              >
                <el-button size="small" type="primary">选取文件</el-button>
              </el-upload>
              <div
                style="margin: 5px 0; font-size: 12px"
                v-show="upload.errorAlterationBtn"
                @click="downloadErrorInfo('alteration')"
              >
                上传失败，<span style="color: red; cursor: pointer">
                  下载错误原因
                </span>
              </div>
            </div>

            <div>
              <el-button
                style="margin-left: 50px"
                @click="downloadTemplate"
                size="small"
                type="primary"
              >
                下载模版
              </el-button>
            </div>
          </div>
        </el-form-item>
      </template>
      <el-form-item label="理由:" prop="applyReason">
        <el-input
          type="textarea"
          maxlength="200"
          show-word-limit
          :rows="3"
          v-model="workforceManageForm.applyReason"
        >
        </el-input>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="workforceManageModalVisible = false" class="bgf">
        取消
      </el-button>
      <el-button @click="handleClickSubmit">确定</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Watch, Ref } from "vue-property-decorator";
import { PersonService } from "~/services/person-service/person-management.service";
import { DepartmentService } from "~/services/management-service/department.service";
import { FileUploadService } from "~/services/file-service/file-upload.service";
import { WorkforceService } from "~/services/management-service/workforce-manage.service";
import { UserService } from "~/services/management-service/user.service";
import { NetService } from "~/utils/net.service";
import { StorageService } from "~/utils/storage.service";
import { commonService } from "~/config/server";
import app from "~/config/app.config";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";

interface ItemOptions {
  paramName: string;
  paramCode: string;
}

interface ItemUser {
  realName: string;
  agentId: number;
}

interface ItemParam {
  itemCode: string;
  configValue: {
    userId?: string;
    userId1?: string;
    userId2?: string;
    schedulingDate1?: string;
    schedulingDate2?: string;
    startDate?: string;
    endDate?: string;
    startDateType?: number;
    endDateType?: number;
    partScheduling?: string;
    leaveType?: string;
    remake?: string;
    ossUrl?: string;
  };
}

interface Parmas {
  ruleConfigId: string;
  applyReason: string;
  itemDetails: ItemParam[];
}

interface Config {
  min?: string;
  max?: string;
}

@Component
export default class WorkforceManageModal extends Vue {
  @Dependencies(WorkforceService) private workforceService: WorkforceService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(PersonService) private PersonService: PersonService;
  @Dependencies(FileUploadService) private fileUploadService: FileUploadService;
  @Dependencies(UserService) private userService: UserService;
  @Dependencies(PageService) private pageService: PageService;

  @Ref("formRef") private formRef;

  @Ref("uploadRef") private uploadRef;

  private replaceLoading = false;

  private workforceManageModalVisible = false;

  private workforceManageForm = {
    status1: "",
    status2: "",
    ruleConfigId: "",
    resource: "1",
    userId: "",
    userId1: "",
    userId2: "",
    schedulingDate1: "",
    schedulingDate2: "",
    moreSchedulingDate1: "",
    moreSchedulingDate2: "",
    startDate: "",
    endDate: "",
    startTime: "0",
    endTime: "0",
    leaveType: "",
    remake: "",
    applyReason: "",
    partScheduling: "",
    file: "",
  };

  private code = "";

  private ruleDescription = "";

  private configValue: Config = {};

  private uploadData: any = {};

  private upload = {
    file: null,
    errorAlterationMsg: "",
    errorAlterationBtn: false,
  };

  private ruleDigestOptions1: ItemOptions[] = [];

  private ruleDigestOptions2: ItemOptions[] = [];

  private ruleOptions: any[] = [];

  private userOptions: ItemUser[] = [];

  private leaveOptions = [
    {
      label: "病假",
      value: "sick_leave",
    },
    {
      label: "年假",
      value: "annual_leave",
    },
    {
      label: "事假",
      value: "compassionate_leave",
    },
    {
      label: "其他",
      value: "scheduling_other",
    },
  ];

  private rules = {
    status1: [{ required: true, message: "请选择", trigger: "change" }],
    status2: [{ required: true, message: "请选择", trigger: "change" }],
    ruleConfigId: [{ required: true, message: "请选择", trigger: "change" }],
    schedulingDate1: [
      {
        type: "date",
        required: true,
        trigger: "blur",
        validator: this.handleChangeDateValidator1,
      },
    ],
    schedulingDate2: [
      {
        type: "date",
        required: true,
        trigger: "blur",
        validator: this.handleChangeDateValidator2,
      },
    ],
    moreSchedulingDate1: [
      {
        required: true,
        trigger: "blur",
        validator: this.handleChangeMoreSchedulingDate1,
      },
    ],
    moreSchedulingDate2: [
      {
        required: true,
        trigger: "blur",
        validator: this.handleChangeMoreSchedulingDate2,
      },
    ],
    startDate: [
      {
        type: "date",
        required: true,
        trigger: "blur",
        validator: this.handleChangeStateDateValidator1,
      },
    ],
    endDate: [
      {
        type: "date",
        required: true,
        trigger: "blur",
        validator: this.handleChangeStateDateValidator2,
      },
    ],
    startTime: [
      {
        required: true,
        trigger: "change",
        validator: this.handleChangeStateTimeValidator,
      },
    ],
    endTime: [
      {
        required: true,
        trigger: "change",
        validator: this.handleChangeEndTimeValidator,
      },
    ],
    userId: [{ required: true, message: "请选择", trigger: "change" }],
    userId1: [
      {
        required: true,
        trigger: "change",
        validator: this.handleChangeUserId1,
      },
    ],
    userId2: [
      {
        required: true,
        trigger: "change",
        validator: this.handleChangeUserId2,
      },
    ],
    leaveType: [{ required: true, message: "请选择", trigger: "change" }],
    remake: [{ required: true, message: "请输入请假说明", trigger: "blur" }],
    applyReason: [{ required: true, message: "请输入理由", trigger: "blur" }],
    file: [{ required: true, message: "请选择文件", trigger: "change" }],
  };

  private pickerOptions = {
    disabledDate(time) {
      return time.getTime() < Date.now() - 8.64e7;
    },
  };

  private setDisabled = {
    disabledDate(time) {
      return time.getTime() < Date.now() - 8.64e7;
    },
  };

  @Watch("workforceManageForm.resource") private changeResource(newVal, oldVal) {
    if (newVal === '1') {
      this.handleRemove();
    }
  }

  @Watch("workforceManageModalVisible") private changeVisible(newVal, oldVal) {
    if (!newVal) {
      this.formRef.resetFields();
      this.code = "";
      this.ruleDescription = "";
      this.workforceManageForm.resource = "1";
      this.upload.errorAlterationBtn = false;
    } else {
      this.getRuleOptions("schedMgrSum", "options1");
    }
  }

  @Watch("code") private changeCode(newVal, oldVal) {
    switch (oldVal) {
      case "SCHEDULE_SINGLE_SHIFT":
        this.configValue = {};
        this.uploadData = {};
        this.workforceManageForm.userId = "";
        this.workforceManageForm.applyReason = "";
        this.workforceManageForm.schedulingDate1 = "";
        this.workforceManageForm.schedulingDate2 = "";
        break;
      case "SCHEDULE_MULTIPLE_SHIFT":
        this.configValue = {};
        this.uploadData = {};
        this.workforceManageForm.userId1 = "";
        this.workforceManageForm.userId2 = "";
        this.workforceManageForm.applyReason = "";
        this.workforceManageForm.moreSchedulingDate1 = "";
        this.workforceManageForm.moreSchedulingDate2 = "";
        break;
      case "SCHEDULE_OVERTIME_APPLICATION":
        this.configValue = {};
        this.uploadData = {};
        this.workforceManageForm.userId = "";
        this.workforceManageForm.partScheduling = "";
        this.workforceManageForm.applyReason = "";
        this.workforceManageForm.startDate = "";
        this.workforceManageForm.endDate = "";
        this.workforceManageForm.startTime = "0";
        this.workforceManageForm.endTime = "0";
        break;
      case "SCHEDULE_LEAVE_APPLICATION":
        this.configValue = {};
        this.uploadData = {};
        this.workforceManageForm.leaveType = "";
        this.workforceManageForm.remake = "";
        this.workforceManageForm.userId = "";
        this.workforceManageForm.partScheduling = "";
        this.workforceManageForm.applyReason = "";
        this.workforceManageForm.startDate = "";
        this.workforceManageForm.endDate = "";
        this.workforceManageForm.startTime = "0";
        this.workforceManageForm.endTime = "0";
        break;
      case "SCHEDULE_OVERTIME_CANCEL":
      case "SCHEDULE_LEAVE_CANCEL":
        this.configValue = {};
        this.uploadData = {};
        this.workforceManageForm.userId = "";
        this.workforceManageForm.partScheduling = "";
        this.workforceManageForm.applyReason = "";
        this.workforceManageForm.startDate = "";
        this.workforceManageForm.endDate = "";
        this.workforceManageForm.startTime = "0";
        this.workforceManageForm.endTime = "0";
        break;
      default:
        break;
    }
  }

  // 获取上传文件头部信息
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
        commonService.uploadFileController.getImportSchedulingTemplate
      ),
    ].join("/");
  }

  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getFileByName,
        window.encodeURI("班表调整模板.xlsx")
      ),
    ].join("/");
  }

  private handleRemove() {
    this.uploadRef.clearFiles();
    this.upload.errorAlterationBtn = false;
    this.upload.file = null;
    this.workforceManageForm.file = '';
  }

  private handleSuccess(response, file, fileList) {
    if (response.msg === "failure") {
      this.upload.errorAlterationMsg = response.data;
      this.upload.errorAlterationBtn = true;
    } else if (response.msg === "succeed") {
      this.upload.errorAlterationBtn = false;
      this.upload.file = file;
      this.workforceManageForm.file = file;
      this.uploadData = response;
    }
  }

  private handleError(error) {
    const err = JSON.parse(error.message);
    if (err.message) {
      this.$notify.error(err.message);
    }
  }

  /**
   * 下载错误信息
   */
  private downloadErrorInfo(type) {
    this.userService
      .exportErrorTxt({
        errorMsg: this.upload.errorAlterationMsg.split(","),
      })
      .subscribe((res) => {
        this.$common.downloadFileByStream(
          this.upload.errorAlterationMsg,
          "错误信息.txt"
        );
      });
  }

  private downloadTemplate() {
    window.open(`${this.downloadUrl}`, "_self");
  }

  private getRuleOptions(parentParamCode, type) {
    this.PersonService.constantQuery({
      parentParamCode,
      paramStatus: 1
    }).subscribe((res) => {
      if (Array.isArray(res)) {
        type === "options1"
          ? (this.ruleDigestOptions1 = res)
          : (this.ruleDigestOptions2 = res);
      }
    });
  }

  private getRuleConfig() {
    this.PersonService.query(
      {
        bpmSecondCategory: this.workforceManageForm.status1,
        bpmThirdCategory: this.workforceManageForm.status2,
        status: "OPEN",
        ruleConfigType: "SCHEDULE",
        allSize: 0,
      },
      this.pageService
    ).subscribe((res: any[]) => {
      if (Array.isArray(res)) {
        this.ruleOptions = res;
      }
    });
  }

  // 远程搜索替补人
  private handleReplace(query) {
    if (query !== "") {
      this.replaceLoading = true;
      this.replaceLoading = false;
      this.PersonService.getAllUserBaseInfo({
        userStatus: "ONTHEJOB",
        realName: query,
        page: 0,
        size: 20,
      }).subscribe((res) => {
        if (Array.isArray(res.content)) {
          this.userOptions = res.content;
        }
      });
    } else {
      this.userOptions = [];
    }
  }

  private handleChangeRule1(paramCode) {
    if (this.uploadRef) {
      this.uploadRef.clearFiles();
      this.upload.errorAlterationBtn = false;
      this.upload.file = null;
      this.workforceManageForm.file = '';
    }

    this.workforceManageForm.status2 = "";
    this.workforceManageForm.ruleConfigId = "";
    this.ruleDigestOptions2 = [];
    this.ruleOptions = [];
    if (paramCode) this.getRuleOptions(paramCode, "options2");
  }

  private handleChangeRule2(code) {
    if (this.uploadRef) {
      this.uploadRef.clearFiles();
      this.upload.errorAlterationBtn = false;
      this.upload.file = null;
      this.workforceManageForm.file = '';
    }

    this.workforceManageForm.ruleConfigId = "";
    this.code = "";
    this.ruleDescription = "";
    this.ruleOptions = [];
    if (code) this.getRuleConfig();
  }

  private handleChangeSelectRule(id) {
    if (this.uploadRef) {
      this.uploadRef.clearFiles();
      this.upload.errorAlterationBtn = false;
      this.upload.file = null;
      this.workforceManageForm.file = '';
    }

    const Item = this.ruleOptions.find((item) => item.id === id);
    this.ruleDescription = Item?.ruleDescription;
    const rule = Item?.itemDetails.find(
      (item) => item.itemGroup === "SCHEDULE"
    );
    this.code = rule?.itemCode;
    this.configValue = rule?.configValue;
  }

  private handleChangeLeaveType(value) {
    if (value !== "scheduling_other") {
      this.workforceManageForm.remake = "";
    }
  }

  private requestSubmit(submitParams) {
    this.workforceService.taskInfoCreate(submitParams).subscribe((res) => {
      if (res.code === 200 && res.msg === "成功") {
        this.$message.success("执行成功");
        this.workforceManageModalVisible = false;
      }
    });
  }

  private taskInfoCreate(parmas, code) {
    const submitParams: Parmas = {
      ...parmas,
      itemDetails: [],
    };
    switch (code) {
      case "SCHEDULE_SINGLE_SHIFT":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: {
              ...this.configValue,
              userId: this.workforceManageForm.userId,
              schedulingDate1: this.$filter.dateFormat(
                this.workforceManageForm.schedulingDate1
              ),
              schedulingDate2: this.$filter.dateFormat(
                this.workforceManageForm.schedulingDate2
              ),
            },
          },
        ];
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_MULTIPLE_SHIFT":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: {
              ...this.configValue,
              userId1: this.workforceManageForm.userId1,
              schedulingDate1: this.$filter.dateFormat(
                this.workforceManageForm.moreSchedulingDate1
              ),
              userId2: this.workforceManageForm.userId2,
              schedulingDate2: this.$filter.dateFormat(
                this.workforceManageForm.moreSchedulingDate2
              ),
            },
          },
        ];
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_OVERTIME_APPLICATION":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: {
              ...this.configValue,
              userId: this.workforceManageForm.userId,
              partScheduling: this.workforceManageForm.partScheduling
                ? "Y"
                : "N",
              startDate: this.$filter.dateFormat(
                this.workforceManageForm.startDate
              ),
              startDateType: Number(this.workforceManageForm.startTime),
              endDate: this.$filter.dateFormat(
                this.workforceManageForm.endDate
              ),
              endDateType: Number(this.workforceManageForm.endTime),
            },
          },
        ];
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_LEAVE_APPLICATION":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: {
              ...this.configValue,
              userId: this.workforceManageForm.userId,
              partScheduling: this.workforceManageForm.partScheduling
                ? "Y"
                : "N",
              startDate: this.$filter.dateFormat(
                this.workforceManageForm.startDate
              ),
              startDateType: Number(this.workforceManageForm.startTime),
              endDate: this.$filter.dateFormat(
                this.workforceManageForm.endDate
              ),
              endDateType: Number(this.workforceManageForm.endTime),
              leaveType: this.workforceManageForm.leaveType,
              remake: this.workforceManageForm.remake,
            },
          },
        ];
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_OVERTIME_CANCEL":
      case "SCHEDULE_LEAVE_CANCEL":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: {
              ...this.configValue,
              userId: this.workforceManageForm.userId,
              startDate: this.$filter.dateFormat(
                this.workforceManageForm.startDate
              ),
              endDate: this.$filter.dateFormat(
                this.workforceManageForm.endDate
              ),
              partScheduling: this.workforceManageForm.partScheduling
                ? "Y"
                : "N",
            },
          },
        ];
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_SINGLE_SHIFT_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_MULTIPLE_SHIFT_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_OVERTIME_APPLICATION_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_LEAVE_APPLICATION_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_OVERTIME_CANCEL_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      case "SCHEDULE_LEAVE_CANCEL_BATCH":
        submitParams.itemDetails = [
          {
            itemCode: code,
            configValue: { ...this.configValue, ...this.uploadData },
          },
        ];
        if (this.upload.errorAlterationBtn) {
          return this.$message.warning("文件上传有误!");
        }
        this.requestSubmit(submitParams);
        break;
      default:
        break;
    }
  }

  private handleClickSubmit() {
    this.formRef.validate((valid: any) => {
      if (valid) {
        this.taskInfoCreate(
          {
            ruleConfigId: this.workforceManageForm.ruleConfigId,
            applyReason: this.workforceManageForm.applyReason,
          },
          this.workforceManageForm.resource === "1"
            ? this.code
            : this.code + "_BATCH"
        );
      }
    });
  }

  private handleChangeUserId1(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择"));
    } else if (
      value &&
      value === this.workforceManageForm.userId2 &&
      Date.parse(this.workforceManageForm.moreSchedulingDate1) ===
        Date.parse(this.workforceManageForm.moreSchedulingDate2)
    ) {
      callback(new Error("用户姓名相同时，日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeUserId2(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择"));
    } else if (
      value &&
      value === this.workforceManageForm.userId1 &&
      Date.parse(this.workforceManageForm.moreSchedulingDate1) ===
        Date.parse(this.workforceManageForm.moreSchedulingDate2)
    ) {
      callback(new Error("用户姓名相同时，日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeMoreSchedulingDate1(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      value &&
      this.workforceManageForm.userId1 === this.workforceManageForm.userId2 &&
      Date.parse(value) ===
        Date.parse(this.workforceManageForm.moreSchedulingDate2)
    ) {
      callback(new Error("用户姓名相同时，日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeMoreSchedulingDate2(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      value &&
      this.workforceManageForm.userId2 === this.workforceManageForm.userId1 &&
      Date.parse(value) ===
        Date.parse(this.workforceManageForm.moreSchedulingDate1)
    ) {
      callback(new Error("用户姓名相同时，日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeDateValidator1(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      value &&
      Date.parse(value) === Date.parse(this.workforceManageForm.schedulingDate2)
    ) {
      callback(new Error("换班日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeDateValidator2(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      value &&
      Date.parse(value) === Date.parse(this.workforceManageForm.schedulingDate1)
    ) {
      callback(new Error("换班日期不可相同"));
    } else {
      callback();
    }
  }

  private handleChangeStateDateValidator1(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      Date.parse(value) === Date.parse(this.workforceManageForm.endDate) &&
      this.workforceManageForm.endTime === "0" &&
      this.workforceManageForm.startTime === "1"
    ) {
      callback(new Error("开始日期 时间段不能为下半天"));
    } else if (
      Date.parse(value) > Date.parse(this.workforceManageForm.endDate)
    ) {
      callback(new Error("结束日期不能小于开始日期"));
    } else {
      callback();
    }
  }

  private handleChangeStateDateValidator2(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择日期"));
    } else if (
      Date.parse(value) === Date.parse(this.workforceManageForm.startDate) &&
      this.workforceManageForm.endTime === "0" &&
      this.workforceManageForm.startTime === "1"
    ) {
      callback(new Error("开始日期 时间段不能为下半天"));
    } else if (
      Date.parse(value) < Date.parse(this.workforceManageForm.startDate)
    ) {
      callback(new Error("结束日期不能小于开始日期"));
    } else {
      callback();
    }
  }

  private handleChangeStateTimeValidator(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择开始日期时间段"));
    } else if (
      Date.parse(this.workforceManageForm.endDate) ===
        Date.parse(this.workforceManageForm.startDate) &&
      value === "1" &&
      this.workforceManageForm.endTime === "0"
    ) {
      callback(new Error("开始日期 时间段不能为下半天"));
    } else {
      callback();
    }
  }

  private handleChangeEndTimeValidator(rule, value, callback) {
    if (!value) {
      callback(new Error("请选择结束日期时间段"));
    } else if (
      Date.parse(this.workforceManageForm.endDate) ===
        Date.parse(this.workforceManageForm.startDate) &&
      value === "0" &&
      this.workforceManageForm.startTime === "1"
    ) {
      callback(new Error("开始日期 时间段不能为下半天"));
    } else {
      callback();
    }
  }
}
</script>
  
<style lang="less" scoped>
</style>