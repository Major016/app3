<template>
  <!--机构与用户 在职管理-->
  <section class="component add-management" v-loading="addLoading">
    <el-form
      :model="model"
      :rules="rules"
      ref="form"
      label-width="100px"
      class="text-left"
    >
      <el-form-item label="用户数量:">
        <div style="marginLeft:20px">
          {{ selectionList.length && selectionList.length }}
        </div>
      </el-form-item>
      <el-form-item label="用户姓名:">
        <el-tooltip placement="top">
          <div slot="content">
            {{
              selectionList.length &&
                selectionList.map(item => item.realName).join("、")
            }}
          </div>
          <el-button
            round
            style="color:#000;backgroundColor:#fff;borderColor:#fff;text-align:left"
            >{{
              selectionList.length &&
                selectionList
                  .map(item => item.realName)
                  .slice(0, 10)
                  .join("、") + `${selectionList.length > 10 ? "..." : ""}`
            }}</el-button
          >
        </el-tooltip>
      </el-form-item>
      <el-row>
        <el-col :span="12">
          <el-form-item label="分类摘要1:" prop="bpmSecondCategory">
            <el-select
              v-model="model.bpmSecondCategory"
              size="small"
              clearable
              filterable
            >
              <el-option
                v-for="item in allListData.classifyOne"
                :key="item.code"
                :label="item.name"
                :value="item.code"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类摘要2:" prop="bpmThirdCategory">
            <el-select
              v-model="model.bpmThirdCategory"
              size="small"
              clearable
              filterable
            >
              <el-option
                v-for="item in allListData.classifyTwo"
                :key="item.code"
                :label="item.name"
                :value="item.code"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="选择规则:" prop="selectionSort">
        <el-select
          v-model="model.selectionSort"
          size="small"
          clearable
          filterable
          @change="handleClassify"
        >
          <el-option
            v-for="item in allListData.selectClassify"
            :key="item.id"
            :value="item.id"
            :label="item.ruleName"
          ></el-option>
        </el-select>
        &emsp;
        <span style="color:red;">{{
          selectionList.length > 1 &&
          allListData.signData.replaceConfigStatus === "OPEN"
            ? "递补规则场景下，主办人员不可多选！请更换规则或重新选择用户！"
            : ""
        }}</span>
      </el-form-item>
      <el-form-item label="规则说明:" prop="ruleDescription">
        <pre
          style="font-size:12px;display:inline;font-family: inherit;color:#000;"
          v-if="model.ruleDescription && model.ruleDescription !== ''"
          >{{ model.ruleDescription }}</pre
        >
      </el-form-item>
      <template
        v-if="
          (allListData.signData &&
            allListData.signData.itemDetails &&
            allListData.signData.itemDetails.length &&
            allListData.signData.itemDetails.length > 0) ||
            allListData.signData.replaceConfigStatus === 'OPEN'
        "
      >
        <el-divider></el-divider>
        <el-row>
          <el-col
            :span="12"
            v-for="(item, index) in allListData.signData.itemDetails"
            :key="item.id"
            style="display:flex"
          >
            <el-form-item
              v-if="
                item.itemGroup === 'PERSON' && item.configMode === 'customize'
              "
              :label="item.itemName + ':'"
              :prop="index + ''"
              :rules="{
                required:
                item.configValue.value === '' || item.configValue.value.length <= 0
                    ? true
                    : false,
                message: '必填',
                trigger: 'blur'
              }"
            >
              <template v-if="item.itemCode === 'PERSON_INFO_CASE_COEFFICIENT'">
                <el-input-number
                  :min="0"
                  v-model="item.configValue.value"
                ></el-input-number>
              </template>
              <template v-else-if="item.itemCode === 'PERSON_INFO_ORG'">
                <el-select
                  class="main-select-tree"
                  ref="selectTree"
                  clearable
                  v-model="item.configValue.value"
                  @clear="handleClear"
                >
                  <el-option
                    v-for="item in allListData.flatDataTree"
                    :key="item.id"
                    :label="item.deptName"
                    :value="item.id + ''"
                    style="display: none;"
                  />
                  <el-tree
                    class="main-select-el-tree"
                    ref="treeSelect"
                    :data="allListData.dataTree"
                    node-key="id"
                    :highlight-current="true"
                    :props="defaultProps"
                    @node-click="e => handleNodeClick(e, item)"
                    :current-node-key="item.configValue.value * 1"
                    default-expand-all
                  />
                </el-select>
              </template>
              <template v-else>
                <el-select
                  v-model="item.configValue.value"
                  size="small"
                  clearable
                  :multiple="
                    item.itemCode === 'PERSON_INFO_ROLE' ? true : false
                  "
                  collapse-tags
                  filterable
                  class="selets"
                >
                  <el-option
                    v-for="item in handleTypeData(item.itemCode)"
                    :key="item.code"
                    :value="item.code"
                    :label="item.name"
                  ></el-option>
                </el-select>
              </template>
            </el-form-item>
            <el-form-item
              label-width="20px"
              :prop="item.configValue.operationType + ''"
              :rules="{
                required:
                  !item.configValue.operationType ||
                  item.configValue.operationType === ''
                    ? true
                    : false,
                message: '必填'
              }"
              v-if="item.itemCode === 'PERSON_INFO_ROLE'"
            >
              <el-radio-group v-model="item.configValue.operationType">
                <el-radio label="ADD">追加</el-radio>
                <el-radio label="COVER">覆盖</el-radio>
                <el-radio label="DELETE">删除</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 替补人 -->
        <el-form-item
          v-if="allListData.signData.replaceConfigStatus === 'OPEN'"
          label="替补人姓名:"
          prop="replaceUser"
          :rules="{
            required: !model.replaceUser ? true : false,
            message: '必填',
            trigger: 'blur'
          }"
        >
          <el-select
            v-model="model.replaceUser"
            filterable
            remote
            clearable
            :remote-method="handleDebounceReplace"
            :loading="handleApiData.replaceLoading"
            placeholder="请搜索替补人"
            @change="handleReplaceUserClear"
          >
            <el-option
              v-for="item in handleApiData.replaceData"
              :key="item.id"
              :label="item.employeeNumber + '-' + item.realName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <template v-for="(item, index) in allListData.signData.itemDetails">
          <!-- 替补人班表 -->
          <el-row
            style="display:flex;"
            v-if="
              allListData.signData.replaceConfigStatus === 'OPEN' &&
                item.itemCode === 'REPLACE_SCHEDULE_ADJUST'
            "
          >
            <el-col :span="2" style="margin-top:5px">
              <el-form-item label="替补人班表调整:"></el-form-item>
            </el-col>
            &emsp;&emsp;&emsp;
            <el-col :span="22">
              <div style="display:flex">
                <el-upload
                  ref="upload"
                  class="upload-demo"
                  :data="{
                    itemCode: item.itemCode,
                    replaceUserNames: handleValue(),
                    primaryUsersNames: selectionList.map(item => item.userName),
                    configId: allListData.signData.id
                  }"
                  :before-upload="handleBeforeUpload"
                  :action="uploadUrl"
                  :headers="headers"
                  :on-success="(res, file) => onSucess(res, file, item)"
                  :on-error="e => onError(e, item)"
                  :before-remove="() => onBeforeRemove(item)"
                  :on-change="
                    (file, fileList) => handleChange(file, fileList, item)
                  "
                  :multiple="false"
                  :limit="1"
                  accept=".xlsx"
                  :show-upload-list="false"
                  :disabled="!model.replaceUser"
                >
                  <el-button
                    v-if="uploadStatus.substitutionName"
                    type="text"
                    class="txt-btn"
                  >
                    <i class="el-icon-paperclip"></i>
                    {{ uploadStatus.substitutionName }}
                  </el-button>
                  <el-button
                    v-else
                    type="text"
                    @click="
                      !model.replaceUser
                        ? $message.warning('请选择替补人！')
                        : ''
                    "
                    >选取文件</el-button
                  >
                </el-upload>
                <div
                  style="margin-top: 10px;font-size:12px"
                  v-show="uploadStatus.errorSubstitutionBtn"
                  @click="downloadErrorInfo('substitution')"
                >
                  上传失败，<span style="color: red; cursor: pointer"
                    >下载错误原因</span
                  >
                </div>
                &emsp;&emsp;&emsp;
                <el-button
                  :style="{
                    marginTop:
                      uploadStatus.errorSubstitutionBtn ||
                      uploadStatus.substitutionName
                        ? '-34px'
                        : 0
                  }"
                  @click="downloadTemplate({ itemCode: 'PERSON' }, '模板下载')"
                  type="text"
                  >模板下载</el-button
                >
              </div>
            </el-col>
          </el-row>
          <!-- 规则码 -->
          <el-form-item
            v-if="
              item.itemGroup === 'OTHER' &&
                item.itemCode === 'PERSON_INFO_RULE_ADJUST'
            "
            :rules="{
              required:
                !item.configValue.value ||
                item.configValue.value === '' ||
                item.configValue.value.length <= 0
                  ? true
                  : false,
              message: '必填',
              trigger: 'blur'
            }"
            :prop="index + ''"
            label="规则码添加:"
          >
            <el-select
              filterable
              clearable
              multiple
              collapse-tags
              v-model="item.configValue.value"
              class="selets"
            >
              <el-option
                v-for="item in handleApiData.selectRuleData"
                :key="item.code"
                :label="item.code + '-' + item.name"
                :value="item.code"
              ></el-option>
            </el-select>
          </el-form-item>
          <!-- 变更人班表 -->
          <el-row
            style="display:flex; align-item:center;"
            v-if="
              item.itemGroup === 'OTHER' &&
                item.configValue.operationType === 'SCHEDULE'
            "
          >
            <el-col :span="2" style="margin:5px 0">
              <el-form-item label="变更人班表调整:"></el-form-item>
            </el-col>
            &emsp;&emsp;&emsp;
            <el-col :span="22">
              <div style="display:flex">
                <el-upload
                  ref="upload"
                  class="upload-demo"
                  :data="{
                    itemCode: item.itemCode,
                    primaryUsersNames: selectionList.map(item => item.userName),
                    configId: allListData.signData.id
                  }"
                  :headers="headers"
                  :action="uploadUrl"
                  :on-success="(res, file) => onSucess(res, file, item)"
                  :on-change="
                    (file, fileList) => handleChange(file, fileList, item)
                  "
                  :on-error="e => onError(e, item)"
                  :before-remove="() => onBeforeRemove(item)"
                  :multiple="false"
                  :limit="1"
                  :show-upload-list="false"
                >
                  <el-button
                    v-if="
                      uploadStatus.alterationName &&
                        uploadStatus.alterationName !== ''
                    "
                    type="text"
                    class="txt-btn"
                  >
                    <i class="el-icon-paperclip"></i>
                    {{ uploadStatus.alterationName }}
                  </el-button>
                  <el-button v-else type="text">选取文件</el-button>
                </el-upload>
                <div
                  style="margin-top:10px;font-size:12px"
                  v-show="uploadStatus.errorAlterationBtn"
                  @click="downloadErrorInfo('alteration')"
                >
                  上传失败，<span style="color: red; cursor: pointer"
                    >下载错误原因</span
                  >
                </div>
                &emsp;&emsp; &emsp;
                <el-button
                  :style="{
                    marginTop:
                      uploadStatus.errorAlterationBtn ||
                      uploadStatus.alterationName
                        ? '-34px'
                        : 0
                  }"
                  @click="downloadTemplate({ itemCode: 'PERSON' }, '模板下载')"
                  type="text"
                  >模板下载</el-button
                >
              </div>
            </el-col>
          </el-row>
        </template>

        <el-divider></el-divider>
      </template>
      <template style="display:flex;">
        <el-form-item
          label="生效时间:"
          prop="effectiveTime"
          style="display:inline-block;margin-right:10px"
        >
          <el-date-picker
            v-model="model.effectiveTime"
            :picker-options="pickerOptions"
            type="date"
            placeholder="选择日期时间"
            value-format="yyyy-MM-dd"
          >
          </el-date-picker>
        </el-form-item>
        <el-time-select
          style="width:120px"
          v-model="model.time"
          :picker-options="{
            start: '00:00',
            step: '01:00',
            end: '23:00'
          }"
          :clearable="false"
          placeholder="选择时间"
        >
        </el-time-select>
      </template>

      <el-row>
        <el-col :span="12">
          <el-form-item label="理由:" prop="applyReason">
            <el-input
              type="textarea"
              v-model="model.applyReason"
              style="width: 300px"
              show-word-limit
              maxlength="200"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <div style="display:flex">
            <el-form-item class="attachUploadUrl" label="其他附件:" style="display: flex;align-items: center;" prop="attach">
              <el-upload
                  ref="uploadRef"
                  :headers="headers"
                  :action="attachUploadUrl"
                  :limit="1"
                  :on-success="handleAttachSuccess"
                  :before-upload="beforeAvatarUpload"
                  :on-error="handleAttachError"
                  :on-remove="handleAttachRemove"
                >
                  <el-button
                    v-if="attachUpload.name"
                    type="text"
                    class="txt-btn"
                  >
                    <i class="el-icon-paperclip"></i>
                    {{ attachUpload.name }}
                  </el-button>
                  <el-button v-else type="text">选取文件</el-button>
                </el-upload>
            </el-form-item>
          </div>
        </el-col>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" class="bgf">取消</el-button>
      <el-button @click="handleDebounce">确定</el-button>
    </div>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Prop, Emit, Watch, Ref } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Form } from "element-ui";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { managementService, commonService } from "~/config/server";
import {
  ISSWITCH,
  ISSEACONFIG,
  SUBSTITUTIONCONFIG
} from "~/pages/person-management/constant";
import { PersonService } from "~/services/person-service/person-management.service";
import clonedeep from "lodash.clonedeep";
import { StorageService } from "~/utils/storage.service";
import debounce from "lodash.debounce";
import { UserService } from "~/services/management-service/user.service";
import { State } from "vuex-class";

@Layout("workspace")
@Component({
  components: {}
})
export default class AddManagement extends Vue {
  @Dependencies(PersonService)
  private PersonService: PersonService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(UserService)
  private userService: UserService;
  @State private userData;

  @Prop() private managementDialog;
  @Prop() private selectionList;

  @Ref("uploadRef") private uploadRef;

  // 固定枚举
  private ISSWITCH: any = ISSWITCH; // 开启｜关闭 枚举1
  private ISSEACONFIG: any = ISSEACONFIG; // 座席辅助枚举1
  private SUBSTITUTIONCONFIG: any = SUBSTITUTIONCONFIG; // 是｜否1

  private addLoading: boolean = false;

  private attachUpload: any = {
    name: "",
  };

  private handleApiData: any = {
    replaceData: [], // 远程搜索替补人数据
    replaceLoading: false,
    selectRuleData: [], // 远程搜索规则码数据
    selectRuleLoading: false,
    roleData: [], // 远程搜索角色数据
    roleLoading: false
  };

  private uploadStatus: any = {
    errorAlterationMsg: "",
    errorSubstitutionMsg: "",
    errorAlterationBtn: false,
    errorSubstitutionBtn: false,
    alterationName: "",
    substitutionName: ""
  };

  private allListData: any = {
    classifyOne: [], //分类1
    classifyTwo: [], //分类2
    moduleData: [], //模块数据
    personData: [], //人员数据
    selectClassify: [], //选择规则
    signData: {}, //单个数据
    dataTree: [], //组织结构数据Tree
    flatDataTree: [] //组织结构数据拉平
  };

  private model: any = {
    bpmSecondCategory: "",
    bpmThirdCategory: "",
    selectionSort: "",
    ruleDescription: "",
    effectiveTime: "",
    applyReason: "",
    replaceUser: "",
    time: "20:00"
  };

  private defaultProps: object = {
    children: "children",
    label: "deptName",
    value: "id"
  };

  private rules: any = {
    bpmSecondCategory: { required: true, message: "必填", trigger: "blur" },
    bpmThirdCategory: { required: true, message: "必填", trigger: "blur" },
    selectionSort: { required: true, message: "必填", trigger: "blur" },
    effectiveTime: { required: true, message: "必填", trigger: "blur" },
    replaceUser: { required: true, message: "必填", trigger: "blur" },
    applyReason: { required: true, message: "必填", trigger: "blur" }
  };

  private get attachUploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.attachment
      ),
    ].join("/");
  }

  private handleDebounce = debounce(() => {
    this.handleCommit();
  }, 200,{
    leading:true,
    trailing:false
  });
  private handleDebounceReplace = debounce(query => {
    this.handleReplace(query);
  }, 500);

  // 租户切换
  @Watch('userData.selectTenant.tenantName')
  private updateTenantName(newMessage) {
      if (!this.userData.selectTenant) return;
      this.handleData();
  };

  private created() {
    this.PersonService.constantQuery({
      parentParamCode: "personMgrSum",
       paramStatus: 1
    }).subscribe(res => {
      if (Array.isArray(res)) {
        const resData = JSON.stringify(res)
          .replace(/"paramName":/g, '"name":')
          .replace(/"paramCode":/g, '"code":');
        this.allListData.classifyOne = JSON.parse(resData);
      }
    });
    this.PersonService.queryAllDepartment().subscribe(res => {
      if (Array.isArray(res)) {
        this.allListData.flatDataTree = res;
        this.allListData.dataTree = this.$common.generateTreeData(res || [], {
          keyName: "id",
          parentKeyName: "parentId"
        });
      }
    });
    this.PersonService.constantQuery({
      parentParamCode: "personnelType",
       paramStatus: 1
    }).subscribe(res => {
      if (Array.isArray(res)) {
        const resData = JSON.stringify(res)
          .replace(/"paramName":/g, '"name":')
          .replace(/"paramCode":/g, '"code":');
        this.allListData.personData = JSON.parse(resData);
      }
    });
    this.PersonService.constantQuery({ parentParamCode: "module",  paramStatus: 1 }).subscribe(
      res => {
        if (Array.isArray(res)) {
          const resData = JSON.stringify(res)
            .replace(/"paramName":/g, '"name":')
            .replace(/"paramCode":/g, '"code":');
          this.allListData.moduleData = JSON.parse(resData);
        }
      }
    );
    this.PersonService.getEnableRule({
      status: "ENABLED",
      ruleCategoryList: ["TEL", "FORECAST", "AI"],
    },{...this.pageService,pageSize:10000}).subscribe(res => {
      if (Array.isArray(res?.content)) {
        this.handleApiData.selectRuleLoading = false;
        const resData = JSON.stringify(res.content)
          .replace(/"ruleName":/g, '"name":')
          .replace(/"ruleCode":/g, '"code":');
        this.handleApiData.selectRuleData = JSON.parse(resData);
      }
    });
    this.handleApiData.roleLoading = true;
    this.PersonService.getAllRoles({
      roleStatus: "ENABLED",
    },{...this.pageService,pageSize:10000}).subscribe(res => {
      if (Array.isArray(res?.data?.content)) {
        this.handleApiData.roleLoading = false;
        const resData = JSON.stringify(res.data.content)
          .replace(/"roleName":/g, '"name":')
          .replace(/"id":/g, '"code":');
        this.handleApiData.roleData = JSON.parse(resData);
      }
    });
    this.handleData()
  }

  private beforeAvatarUpload(file) {
    const isLt10M = file.size / 1024 / 1024 < 10;
    if (!isLt10M) {
        this.$message.error("上传文件大小不能超过 10MB!");
        return false
      }
  }

  private handleAttachSuccess(response, file, fileList) {
    this.attachUpload = response.data;
    this.attachUpload.name = file.name;
  }

  private handleAttachError(error) {
    const err = JSON.parse(error.message);
    if (err.message) {
      this.$notify.error(err.message);
    }
  }

  private handleAttachRemove() {
    this.uploadRef.clearFiles();
    this.attachUpload = {};
  }

  private handleData() {
    this.PersonService.getEnableRule({
      status: "ENABLED",
      ruleCategoryList: ["TEL", "FORECAST", "AI"],
    },{...this.pageService,pageSize:10000}).subscribe(res => {
      if (Array.isArray(res?.content)) {
        this.handleApiData.selectRuleLoading = false;
        const resData = JSON.stringify(res.content)
          .replace(/"ruleName":/g, '"name":')
          .replace(/"ruleCode":/g, '"code":');
        this.handleApiData.selectRuleData = JSON.parse(resData);
      }
    });
  }

  // 根据每组code返回数据
  private handleTypeData(params) {
    switch (params) {
      case "PERSON_INFO_ADMIN":
        return SUBSTITUTIONCONFIG;
      case "PERSON_INFO_ASSIST":
        return ISSEACONFIG;
      case "PERSON_INFO_CASE_SWITCH":
        return ISSWITCH;
      case "PERSON_INFO_TYPE":
        return this.allListData.personData;
      case "PERSON_INFO_MODEL":
        return this.allListData.moduleData;
      case "PERSON_INFO_ROLE":
        return this.handleApiData.roleData;
    }
    return "";
  }

  private refresh() {
    const templateForm = this.$refs["form"] as Form;
    templateForm?.resetFields();
  }

  @Emit("close")
  private close() {
    this.allListData.signData.itemDetails = [];
  }

  @Watch("model.bpmSecondCategory")
  private change(val: string) {
    this.model.applyReason = "";
    this.model.effectiveTime = "";
    this.uploadRef.clearFiles();
    this.attachUpload = {};

    this.model.bpmThirdCategory = "";
    this.model.ruleDescription = "";
    this.model.selectionSort = "";
    this.allListData.classifyTwo = [];
    this.allListData.selectClassify = [];
    this.allListData.signData = {};
    if (val || val !== "") {
      const res = this.allListData.classifyOne.find(item => item.code === val);
      if (res) {
        this.PersonService.constantQuery({
          parentParamCode: res.code,
           paramStatus: 1
        }).subscribe(res => {
          if (Array.isArray(res)) {
            const resData = JSON.stringify(res)
              .replace(/"paramName":/g, '"name":')
              .replace(/"paramCode":/g, '"code":');
            this.allListData.classifyTwo = JSON.parse(resData);
          }
        });
      }
    }
  }

  @Watch("model.bpmThirdCategory")
  private onValuesChange(val: string) {
    this.model.applyReason = "";
    this.model.effectiveTime = "";
    this.uploadRef.clearFiles();
    this.attachUpload = {};

    this.model.ruleDescription = "";
    this.model.selectionSort = "";
    this.allListData.selectClassify = [];
    this.allListData.signData = {};
    if (val || val !== "") {
      this.PersonService.query(
        { ...this.model, allSize: 0, ruleConfigType: "PERSON", status: "OPEN", },
        this.pageService
      ).subscribe(res => {
        if (Array.isArray(res)) {
          this.model.e = "";
          this.allListData.selectClassify = res;
        }
      });
    }
  }

  @Watch("allListData.signData.itemDetails")
  private itemDetailChange(data) {
    if (data && data.length && data.length > 0) {
      data.map(item => {
        switch (item.itemCode) {
          case "PERSON_INFO_ADMIN":
            return (item.configValue.value = "CLOSE");
          case "PERSON_INFO_ASSIST":
            return (item.configValue.value = "NO_ASSIST");
          case "PERSON_INFO_CASE_SWITCH":
            return (item.configValue.value = "CLOSE");
          case "PERSON_INFO_ROLE":
            return (item.configValue.operationType = "ADD");
        }
        return "";
      });
    }
  }

  private handleClassify(val) {
    this.model.applyReason = "";
    this.model.effectiveTime = "";
    this.uploadRef.clearFiles();
    this.attachUpload = {};

    this.uploadStatus.alterationName = "";
    this.uploadStatus.substitutionName = "";
    this.uploadStatus.errorSubstitutionMsg = "";
    this.uploadStatus.errorAlterationMsg = "";
    this.uploadStatus.errorSubstitutionBtn = false;
    this.uploadStatus.errorAlterationBtn = false;

    this.$refs?.upload?.[0]?.clearFiles();
    this.$refs?.upload?.[1]?.clearFiles();
    if (val || val !== "") {
      this.model.replaceUser = "";
      const res = this.allListData.selectClassify.find(item => item.id === val);
      const findData = clonedeep(res);
      this.model.ruleDescription = findData?.ruleDescription;
      const filterTrueData = findData.itemDetails.filter(
        item => item.status && item.configMode === "customize"
      );
      const obj = findData;
      delete obj.itemDetails;
      this.allListData.signData = { ...obj, itemDetails: filterTrueData };
    } else {
      this.allListData.signData.itemDetails = [];
      this.model.ruleDescription = "";
    }
  }

  // 选中组织机构内的树关闭下拉并网formdata添加对应id
  private handleNodeClick(node, code) {
    this?.$refs?.selectTree?.[0]?.blur();
    code.configValue.value = node.id + "";
  }

  private handleSubmit() {
    const params = {
      applyReason: this.model.applyReason,
      effectiveTime: `${this.model.effectiveTime} ${this.model.time}:00`,
      replaceUser: this.model.replaceUser,
      primaryUsers: this.selectionList.map(item => item.id),
      itemDetails: this.allListData.signData.itemDetails,
      ruleConfigId: this.allListData.signData.id,
      attach: this.attachUpload?.name ? this.attachUpload : undefined,
    };

    this.PersonService.create(params).subscribe(res => {
      if (res.code === 200) {
        this.close();
        this.refresh();
        this.$message.success("操作成功！");
      }
    });
  }

  private handleCommit() {
    const templateForm = this.$refs["form"] as Form;
    templateForm?.validate(validate => {
      if (!validate) return;
      const filterData = this.allListData.signData.itemDetails?.filter(
        item =>
          item.itemCode === "REPLACE_SCHEDULE_ADJUST" ||
          item.itemCode === "PERSON_INFO_SCHEDULE_ADJUST"
      );
      if (filterData.length && filterData.length > 0) {
        const res = filterData.every(item => item.configValue.size);
        if (res) {
          const times = `${this.$filter.dateFormat(this.model.effectiveTime)} ${
            this.model.time
          }:00`;
          const newDate = new Date();
          if (new Date(times)?.getTime() > newDate.getTime()) {
            this.handleSubmit();
          } else {
            this.$message.warning("不可选择当前小时之前的时间!");
          }
        } else {
          this.$message.warning("请选择上传文件!");
        }
      } else {
        const times = `${this.$filter.dateFormat(this.model.effectiveTime)} ${
          this.model.time
        }:00`;
        const newDate = new Date();
        if (new Date(times)?.getTime() > newDate.getTime()) {
          this.handleSubmit();
        } else {
          this.$message.warning("不可选择当前小时之前的时间!");
        }
      }
    });
  }

  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getFileByName,
        window.encodeURI("排班导入模板.xlsx")
      )
    ].join("/");
  }

  /**
   * 上传路径
   */
  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getImportSchedulingTemplate
      )
    ].join("/");
  }

  /**
   * 下载错误信息
   */
  private downloadErrorInfo(type) {
    this.addLoading = true;
    const res =
      type === "alteration"
        ? this.uploadStatus.errorAlterationMsg
        : this.uploadStatus.errorSubstitutionMsg;
    this.userService
      .exportErrorTxt({
        errorMsg: res.split(",")
      })
      .subscribe(
        res => {
          this.addLoading = false;
          this.$common.downloadFileByStream(res, "错误信息.txt");
        },
        err => {
          this.addLoading = false;
          this.$message.error("文件获取失败");
        }
      );
  }

  /**
   * 获取上传文件头部信息
   */
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token
    };
  }

  /**
   * 上传失败
   */
  private onError(error, item) {
    if (item.itemCode === "REPLACE_SCHEDULE_ADJUST") {
      const err = JSON.parse(error.message);
      if (err.message) {
        this.$notify.error(err.message);
      }
    }
    if (item.itemCode === "PERSON_INFO_SCHEDULE_ADJUST") {
      const err = JSON.parse(error.message);
      if (err.message) {
        this.$notify.error(err.message);
      }
    }
  }
  /**
   * 文件文件名
   */
  private handleChange(file, fileList, item) {
    if (item.itemCode === "PERSON_INFO_SCHEDULE_ADJUST") {
      this.uploadStatus.alterationName = file.name;
    } else {
      this.uploadStatus.substitutionName = file.name;
    }
  }

  /**
   * 文件上传成功
   */
  private onSucess(res, file, item) {
    // 变更人
    if (item.itemCode === "PERSON_INFO_SCHEDULE_ADJUST") {
      if (res.msg === "failure") {
        this.uploadStatus.errorAlterationMsg = res.data;
        this.uploadStatus.errorAlterationBtn = true;
        return;
      } else {
        this.uploadStatus.errorAlterationBtn = false;
        item.configValue.bucketName = file?.response?.bucketName;
        item.configValue.fileName = file?.response?.fileName;
        item.configValue.fileType = file?.response?.fileType;
        item.configValue.fileUrl = file?.response?.fileUrl;
        item.configValue.folder = file?.response?.folder;
        item.configValue.size = file?.response?.size;
      }
    }
    // 替补人
    if (item.itemCode === "REPLACE_SCHEDULE_ADJUST") {
      if (res.msg === "failure") {
        this.uploadStatus.errorSubstitutionMsg = res.data;
        this.uploadStatus.errorSubstitutionBtn = true;
        return;
      } else {
        this.uploadStatus.errorSubstitutionBtn = false;
        item.configValue.bucketName = file?.response?.bucketName;
        item.configValue.fileName = file?.response?.fileName;
        item.configValue.fileType = file?.response?.fileType;
        item.configValue.fileUrl = file?.response?.fileUrl;
        item.configValue.folder = file?.response?.folder;
        item.configValue.size = file?.response?.size;
      }
    }
  }

  /**
   * 替补人班表调整上传前校验替补人是否选中
   */
  private handleBeforeUpload() {
    const status = !this.model.replaceUser;
    if (status) this.$message.warning("请选择替补人！");
    return !status;
  }

  /**
   * 移除文件
   */
  private onBeforeRemove(item) {
    if (item.itemCode === "PERSON_INFO_SCHEDULE_ADJUST") {
      delete item.configValue?.bucketName;
      delete item.configValue?.fileName;
      delete item.configValue?.fileType;
      delete item.configValue?.fileUrl;
      delete item.configValue?.folder;
      delete item.configValue?.size;
      this.uploadStatus.errorAlterationBtn = false;
      this.uploadStatus.alterationName = "";
    }

    if (item.itemCode === "REPLACE_SCHEDULE_ADJUST") {
      delete item.configValue?.bucketName;
      delete item.configValue?.fileName;
      delete item.configValue?.fileType;
      delete item.configValue?.fileUrl;
      delete item.configValue?.folder;
      delete item.configValue?.size;
      this.uploadStatus.errorSubstitutionBtn = false;
      this.uploadStatus.substitutionName = "";
    }
  }

  /**
   * 模板下载
   */
  private downloadTemplate(type, file) {
    window.open(`${this.downloadUrl}`, "_self");
  }

  private handleClear(val) {
    this?.$refs?.treeSelect?.[0]?.setCurrentKey(null);
  }

  private handleReplaceUserClear() {
    this.allListData?.signData?.itemDetails?.map(item=> {
      if(item.itemCode === 'REPLACE_SCHEDULE_ADJUST') {
        delete item.configValue?.bucketName;
        delete item.configValue?.fileName;
        delete item.configValue?.fileType;
        delete item.configValue?.fileUrl;
        delete item.configValue?.folder;
        delete item.configValue?.size;
      }
    })
    this.uploadStatus.substitutionName = "";
    this.uploadStatus.errorSubstitutionMsg = "";
    this.uploadStatus.errorSubstitutionBtn = false;
    this.$refs?.upload?.[1]?.clearFiles();
  }

  private handleValue() {
    let res;
    if (
      this.handleApiData.replaceData &&
      this.handleApiData.replaceData.length &&
      this.handleApiData.replaceData.length > 0
    ) {
      res = this.handleApiData.replaceData.find(
        item => item.id === this.model.replaceUser
      );
    }
    return res?.userName;
  }

  private get pickerOptions() {
    return {
      disabledDate(time) {
        const date = new Date();
        const oneday = date.getTime();
        return time.getTime() < new Date().getTime() - 86400000;
      }
    };
  }

  // 远程搜索替补人
  private handleReplace(query) {
    if (query !== "") {
      this.handleApiData.replaceLoading = true;
      this.PersonService.getUserController({
        userStatus: "ONTHEJOB",
        realName: query,
        page: 0,
        size: 20
      }).subscribe(res => {
        if (Array.isArray(res.content)) {
          this.handleApiData.replaceLoading = false;

          this.handleApiData.replaceData = res.content;
        }
      });
    } else {
      this.handleApiData.replaceLoading = false;
      this.handleApiData.replaceData = [];
    }
  }
}
</script>

<style lang="less">
.selets {
  .tags-select-input {
    height: 40px;
    .el-select__tags {
      height: 40px;
      white-space: nowrap;
      overflow: hidden;
      flex-wrap: nowrap;
    }
  }

  .el-select__tags-text {
    display: inline-block;
    max-width: 35px;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
}
.main-select-el-tree .el-tree-node .is-current > .el-tree-node__content {
  font-weight: bold;
  color: #007fff;
}
.main-select-el-tree .el-tree-node.is-current > .el-tree-node__content {
  font-weight: bold;
  color: #000000;
}
.attachUploadUrl {
  .el-form-item__content {
    margin-left: 0 !important;
  }
}
</style>
