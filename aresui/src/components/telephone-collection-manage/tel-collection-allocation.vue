<!-- 电催手工分配 / 上传分配 -->
<template>
  <div>
    <el-form
      :model="model"
      label-position="right"
      :rules="rules"
      ref="allocation-form"
      label-width="120px"
      class="allocation-form"
    >
      <el-form-item label="下载模板：" v-if="type === 'uploadAllocation'">
        <el-button
          @click="downloadTemplate"
          type="text"
          style="position: relative; top: -5px"
          :data-btn-id="traceValues.templateDown"
          >上传分配模板下载</el-button
        >
      </el-form-item>
      <el-form-item
        label="上传分配案件:"
        prop="uploadCase"
        v-if="type === 'uploadAllocation'"
      >
        <el-upload
          :headers="headers"
          class="upload-demo"
          drag
          :action="uploadUrl"
          :on-success="onSucess"
          :on-error="onError"
          :before-remove="onBeforeRemove"
          :multiple="false"
          :data-btn-id="traceValues.upload"
          :file-list="fileList"
          :show-file-list="fileList"
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<span>点击上传</span></div>
          <div class="el-upload__tip" slot="tip">
            请注意：请根据模板文件填写并上传，每次只能上传一个文件，且最大条数为20,000;
          </div>
        </el-upload>
        <div v-show="errorBtn" style="margin-top: 10px">
          上传失败，<span
            @click="downloadErrorInfo"
            style="color: red; cursor: pointer"
            >下载错误原因</span
          >
        </div>
      </el-form-item>
      <div style="display: flex" class="form-item-alloction">
        <el-form-item label="案件总数：" prop="caseSum">
          <div style="width: 200px">{{ model.caseSum }}</div>
        </el-form-item>
        <el-form-item label="逾期总金额合计：" prop="overdueAmountSum">
          <div style="width: 200px">{{ model.overdueAmountSum }}</div>
        </el-form-item>
      </div>
      <div style="display: flex" class="form-item-alloction">
        <el-form-item label="分配属性：" prop="turnProperty">
          <el-select
            v-model="model.turnProperty"
            :disabled="isDisabledProp"
            clearable
            style="width: 200px"
            @change="changeTurn"
          >
            <el-option
              label="普通分配"
              value="MAJOR"
              v-auth="majorBtnAuth()"
            ></el-option>
            <el-option
              label="协催分配"
              value="ASSIST"
              v-auth="assistBtnAuth()"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item
          v-if="model.turnProperty === 'ASSIST'"
          label="协催天数："
          prop="assistDays"
        >
          <el-input
            v-model="model.assistDays"
            type="number"
            style="width: 200px"
          ></el-input>
          <el-tooltip
            effect="dark"
            content="若计算出的协催到期日大于留存到期日，则同留存到期日保持一致。"
            placement="top"
          >
            <i class="el-icon-question" style="margin-left: 10px"></i>
          </el-tooltip>
        </el-form-item>
        <el-form-item v-else label="规则码：" prop="ruleCode">
          <el-select
            v-model="model.ruleCode"
            :disabled="isDisabledRuleCode"
            style="width: 200px"
            @change="changeRuleCode"
          >
            <el-option
              v-for="(item, index) in ruleCodeList"
              :key="index"
              :label="item.ruleName"
              :value="item.ruleCode"
            ></el-option>
          </el-select>
        </el-form-item>
      </div>
      <div style="display: flex" class="form-item-alloction">
         <el-form-item label="资源填充方式：" prop="distributionMode"   v-if="type === 'uploadAllocation' && model.turnProperty === 'ASSIST'"
                :rules="{ required: distributionModeChecked, message: '请选择资源填充方式' }">
          <template>
               <el-checkbox style="margin-right: 10px;"  @change="changeDistributionModeChecked" v-model="distributionModeChecked" v-show="model.turnProperty === 'ASSIST'"></el-checkbox>
                <el-select
                  v-model="model.distributionMode"
                  clearable
                  style="width: 240px"
                  :disabled="disabledDistributionMode"
                >
                  <el-option
                    v-for="item in distributionModeOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value">
                  </el-option>
                </el-select>
        </template>
        </el-form-item>
        <el-form-item label="资源填充方式：" prop="distributionMode"     v-else      :rules="{ required: true, message: '请选择资源填充方式' }">
          <el-select
            v-model="model.distributionMode"
            clearable
            style="width: 240px"
          >
            <el-option
              v-for="item in distributionModeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="已勾选资源数量：" prop="selectedNum">
          <el-input
            v-model="model.selectedNum"
            :disabled="true"
            style="width: 200px"
          ></el-input>
        </el-form-item>
      </div>
      <el-form-item label="金额维度" prop="amountType" v-if="isMonetaryDimension.includes(model.distributionMode)">
          <el-radio v-for="(v, i) in sumDimensionality" :key="i" v-model="model.amountType" :label="v.value">{{v.label}}</el-radio>
      </el-form-item>
      <el-form-item label="设置催收资源：">
        <el-radio-group v-if="model.turnProperty === 'MAJOR'" v-model="setResource" @input="changeSetResource()">
          <el-radio label="ALL">全部</el-radio>
          <el-radio label="TEL">电催</el-radio>
          <el-radio label="OUTER">委外</el-radio>
        </el-radio-group>
        <collection-resource
          v-if="isVisibleConfig && model.turnProperty === 'ASSIST'"
          @changeSelectList="(list) => (model.selectedNum = list.length)"
          :turnProperty="this.model.turnProperty"
          :departmentData="departmentData"
          :expandDefault="expandDefault"
          :loading="btnLoading"
          @close="close"
          :deptType="deptType"
          @commit="saveConfig"
        ></collection-resource>
        <!-- <add-agent v-if="model.turnProperty === 'ASSIST'" :departmentData="departmentData" :dialogVisible="isVisibleConfig"
        :expandDefault="expandDefault" :closeRefresh="false" @listenToChildEvent="saveConfig"
        @selectedNum="num => model.selectedNum = num" @close="close" queueType="SELF" ref="add-agent"></add-agent> -->
        <data-box
          v-if="model.turnProperty === 'MAJOR' || !model.turnProperty"
          rowKey="id"
          :data="agentData"
          :selectionList.sync="selectionList"
          @update:selectionList="updateSelectionList"
          @onPageChange="refreshData(model.ruleCode)"
          :page="pageService"
          ref="data-box"
        >
          <template slot="columns">
            <el-table-column
              label="员工工号"
              prop="employeeNumber"
            ></el-table-column>
            <el-table-column label="姓名" prop="realName"></el-table-column>
            <el-table-column label="所属机构" prop="deptName"></el-table-column>
            <el-table-column label="分案开关" prop="caseSwitch">
              <template slot-scope="scope">
                <div>
                  {{ scope.row.caseSwitch === "OPEN" ? "开启" : "关闭" }}
                </div>
              </template>
            </el-table-column>
            <el-table-column label="是否管理员" prop="isAdmin">
              <template slot-scope="scope">
                {{ scope.row.isAdmin == "1" ? "是" : "否" }}
              </template>
            </el-table-column>
            <el-table-column label="状态" prop="userStatus">
              <template slot-scope="scope">
                {{ scope.row.userStatus === "ONTHEJOB" ? "在职" : "离职" }}
              </template>
            </el-table-column>
          </template>
        </data-box>
      </el-form-item>
    </el-form>
    <div
      v-if="model.turnProperty === 'MAJOR' || !model.turnProperty"
      class="operate-buttons"
    >
      <el-button @click="close()" class="bgf" :data-btn-id="traceValues.cancel">取消</el-button>
      <el-button :loading="btnLoading" @click="saveConfig(selectionList)" :data-btn-id="traceValues.confirm">确定</el-button>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import AddAgent from "~/components/queue-manage/add-agent.vue";
import { DISTRIBUTION_MODE_OPTIONS, ORDINARY_MODE_OPTIONS } from "~/pages/division-manage/rules-code-config.vue";
import { DepartmentService } from "~/services/management-service/department.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { NetService } from "~/utils/net.service";
import { commonService, managementService } from "~/config/server";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { PageService } from "~/utils/page.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { UserService } from "~/services/management-service/user.service";
import { sumDimensionality } from '~/utils/options';
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import { State, namespace } from 'vuex-class';

const validDate = (rule, value, callback) => {
  const valueNumber = +value;
  if (valueNumber > 0 && Math.floor(valueNumber) === valueNumber) {
    callback();
  } else {
    callback(new Error("请输入大于0的整数"));
  }
};

@Component({
  components: {
    AddAgent,
    CollectionResource,
  },
})
export default class TelCollectionAllocation extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(RulesCodeConfigService)
  private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(UserService) private userService: UserService;
  @State private userData: any;
  @State private controlResource;

  @Prop({ type: String, default: '' }) private entranceType;
  @Prop() private model: any;
  @Prop() private type: any;
  @Prop() private caseNumbers: any;
  @Prop() private uploadUrl: any;
  @Prop() private urlid: number;
  @Prop() private unique: string; // 团队案件池标识
  @Prop({ type: Object, default: () => ({}) })

  private traceValues: any;
  private sumDimensionality = sumDimensionality;
  private isMonetaryDimension = ['NUMBER_AVERAGE', 'NUM_AVG_SLICING_ALGORITHM_V2', 'NUM_AVG_NOSTOCK_RANDOM_SNAKE'];

  private rules: any = {
    turnProperty: [
      { required: true, message: "请选择分配属性", trigger: "change" },
    ],
    assistDays: [
      { required: true, message: "请输入协催天数" },
      { validator: validDate, trigger: "blur" },
    ],
    ruleCode: [{ required: true, message: "请选择规则码", trigger: "change" }],
    amountType: [
      { required: true, message: "请选择金额维度", trigger: "blur" },
    ],
  };
  private agentData: any = [];
  private selectionList: any = [];
  private departmentData: any = [];
  private isVisibleConfig = true;
  private expandDefault = [];
  private ruleCodeList: any = [];
  private isDisabledProp = false;
  private isDisabledRuleCode = false;
  private btnLoading: boolean = false;
  private file: any = null;
  private fileList: any = [];
  private errorBtn = false;
  private errorMsg = '';
  private setResource = 'ALL';
  private distributionModeOptions = DISTRIBUTION_MODE_OPTIONS;
  private distributionModeChecked = true;
  private allotCases = [];

  // 获取上传文件头部信息
  private get headers() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  /**
   * 下载路径
   */
  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getFileByName,
        window.encodeURI("分配模版.xlsx")
      ),
    ].join("/");
  }

  private get disabledDistributionMode(){
    if(this.model.turnProperty === 'ASSIST'){
        return !this.distributionModeChecked ;
    }
    return false;
  }

  @Watch("entranceType", { immediate: true }) private changeIsAll(newVal, lodVal) {
    switch (newVal) {
      case "TEL_ALL":
        this.departmentControllerCurrentDepartment({
          deptType: "TEL_ALL",
          collectionType: "ASSIST",
        });
        break;
      case "TEL_TEAM":
        this.departmentControllerCurrentDepartment({
          deptType: "TEL",
          collectionType: "ASSIST",
        });
        break;
      default:
        break;
    }
  }

  @Emit("close") private close() {
    this.reset();
  }

  private created() {
    this.init();
  }

  //普通分配按钮权限设置
  private majorBtnAuth() {
    const { path } = this.$route;
    //从全部案件池页面进入
    if(path === "/telephone-collection-manage/tel-all-case-manage") {
      if (this.type === "handworkAllocation") {
        return 20600101;
      } else {
        return 20600201;
      }
    }
    //从团队案件池页面进入
    if (path === "/telephone-collection-manage/tel-team-case-manage") {
      if (this.type === "handworkAllocation") {
        return 20300101;
      } else {
        return 20300201;
      }
    }
  }

  //协催分配按钮权限设置
  private assistBtnAuth() {
    const { path } = this.$route;
    //从全部案件池页面进入
    if(path === "/telephone-collection-manage/tel-all-case-manage"){
      if (this.type === "handworkAllocation") {
        return 20600102;
      } else {
        return 20600202;
      }
    }
    //从团队案件池页面进入
    if (path === "/telephone-collection-manage/tel-team-case-manage") {
      if (this.type === "handworkAllocation") {
        return 20300102;
      } else {
        return 20300202;
      }
    }
  }

  private async init() {
    this.isDisabledProp = !!this.model.turnProperty;
    const x = (this.controlResource || []).findIndex((x) => x.id === this.majorBtnAuth()) > -1;
    const y = (this.controlResource || []).findIndex((x) => x.id === this.assistBtnAuth()) > -1;
    if (this.model.turnProperty === "MAJOR" && !x) {
      this.model.turnProperty = "";
    } else if (this.model.turnProperty === "ASSIST" && !y) {
      this.model.turnProperty = "";
    }
    this.isDisabledRuleCode = !!this.model.ruleCode;
    await this.queryRuleCodeList();
    if (this.isDisabledRuleCode) {
      this.refreshData(this.model.ruleCode);
    }
    if (this.model.turnProperty === "MAJOR" && this.unique === "team") {
      this.model.distributionMode = 'NUMBER_AVERAGE_SLICING_ALGORITHM'
    }
  }

  private refreshData(value: any) {
    const idx = this.ruleCodeList.findIndex((item) => item.ruleCode === value);
    if (idx === -1) return;
    const sourceType = this.entranceType !== '' && this.entranceType === 'TEL_ALL' ? 'ALL' : 'TEAM';
    const params: any = {
      ruleId: this.ruleCodeList[idx].id,
      collectionType: this.setResource,
      sourceType,
    }
    this.queueService
      .manualHandlerMessage(params, this.pageService)
      .subscribe((res) => {
        this.agentData = Array.isArray(res) ? res : [];
      });
  }

  private changeRuleCode() {
    this.model.selectedNum = 0;
    this.selectionList = [];
    this.pageService.reset();
    this.refreshData(this.model.ruleCode);
  }

  private changeSetResource() {
    this.model.selectedNum = 0;
    this.selectionList = [];
    this.pageService.reset();
    this.refreshData(this.model.ruleCode);
  }

  /**
   * 选择分配属性
   */
  private changeTurn(turnProperty) {
    this.model.selectedNum = 0;
    this.selectionList = [];
    this.setResource = 'ALL';
    if (turnProperty === "MAJOR") { // 普通分配
      const form: any = this.$refs['allocation-form'];
      form.clearValidate('assistDays');
      this.pageService.reset();
      this.refreshData(this.model.ruleCode);
    } else if(turnProperty === "ASSIST") { // 协催分配
      this.distributionModeChecked = true;
      this.distributionModeOptions = DISTRIBUTION_MODE_OPTIONS;
    }

    if (turnProperty === "MAJOR" && this.entranceType === 'TEL_TEAM') {
      this.distributionModeOptions = ORDINARY_MODE_OPTIONS;
    }

   this.model.distributionMode = turnProperty === "MAJOR" && this.unique === "team" ? 'NUMBER_AVERAGE_SLICING_ALGORITHM' :""

  }

// 资源填充方式，复选框
private  changeDistributionModeChecked(checked){
  // 当勾选未被选中时，算法下拉选组件内容清空并置灰禁选
  if(!checked){
    this.distributionModeOptions =[]
    this.model.distributionMode = ''
  }else{
      this.distributionModeOptions = DISTRIBUTION_MODE_OPTIONS;
  }
}
  /**
   * 获取机构以及用户
   */
   private departmentControllerCurrentDepartment(params) {
    this.departmentService
      .departmentControllerCurrentDepartment({ ...params })
      .subscribe((res) => {
        this.departmentData = this.$common.generateTreeData(res, {
          keyName: "id",
          parentKeyName: "parentId",
        });
        if (Array.isArray(this.departmentData)) {
          const [departmentData = {}] = this.departmentData;
          const { deptCode = this.expandDefault } = departmentData;
          // 树选中高亮
          departmentData._selected = true;
          this.expandDefault = deptCode;
        }
      });
  }

  private get deptType() {
    const { departmentType } = this.userData;
    return departmentType === 'OUTER' ? 'OUTER' : 'TEL';
  }

  /**
   * 主催选择催收资源
   */
  private updateSelectionList(list) {
    this.model.selectedNum = list.length;
  }

  /**
   * 下载模板
   */
  private downloadTemplate() {
    window.open(`${this.downloadUrl}`, "_self");
  }

  /**
   * 下载错误信息
   */
  private downloadErrorInfo() {
    this.userService
      .exportErrorTxt({
        errorMsg: this.errorMsg.split(","),
      })
      .subscribe((res) => {
        this.$common.downloadFileByStream(res, "错误信息.txt");
      });
  }

  /**
   * 上传失败
   */
  private onError(error) {
    const err = JSON.parse(error.message);
    this.fileList = [];
    this.allotCases = [];
    this.errorBtn = false;
    this.file = null;
    if (err.message) {
      this.$notify.error(err.message);
    }
  }

  /**
   * 文件上传成功
   */
  private onSucess(res, file) {
    this.fileList = [file];
    if (res.errorMsg) {
      this.errorMsg = res.errorMsg;
      this.errorBtn = true;
      return;
    } else {
      this.errorBtn = false;
    }
    this.file = file;
    this.allotCases = res.allotCases || [];
    this.telCaseManageService.isCanAllot(res).subscribe((data) => {
      if (data === 422) {
        return;
      }
      const uploadParams = {
        caseSum: data.caseSum,
        overdueAmountSum: data.overdueAmountSum,
        turnProperty: data.turnProperty,
        ruleCode: data.ruleCode ? data.ruleCode.ruleCode : "",
        helpDate: "",
        distributionMode: "",
        selectedNum: 0,
        caseNumbers: data.caseNumbers,
      };
      this.$emit("sendUploadParams", uploadParams);
      this.$nextTick(() => {
        this.init();
      });
    });
  }

  /**
   * 移除文件
   */
  private onBeforeRemove(file, fileList) {
    this.file = null;
  }

  private saveConfig(selectionList?) {
    this.selectionList = selectionList;
    // 上传分配，分配属性是协催分配时，资源填充方式不可选的时候，不效验是否催收资源
    if(!(this.type === 'uploadAllocation' && this.model.turnProperty === 'ASSIST' && !this.distributionModeChecked)){
      if (this.selectionList.length === 0) {
            this.$message.info("请选择催收资源");
            return;
      }
    }
    this.btnLoading = true;
    if (this.model.turnProperty === "ASSIST") {
      this.selectionList = this.selectionList.map((item) => {
        return {
          caseSwitch: item.caseSwitch,
          deptName: item.deptName,
          employeeNumber: item.employeeNumber,
          id: item.id,
          realName: item.realName,
          userId: item.id,
          userStatus: item.userStatus,
          proportion: item.proportion,
        };
      });
    }
    const form: any = this.$refs["allocation-form"];
    form.validate((valid) => {
      if (valid) {
        const idx = this.ruleCodeList.findIndex(
          (item) =>
            item.ruleCode === this.model.ruleCode ||
            this.model.ruleCode.ruleCode
        );
        const ruleId = idx > -1 ? this.ruleCodeList[idx].id : "";

        const params: any = {
          amountType: this.isMonetaryDimension.includes(this.model.distributionMode) ? this.model.amountType : undefined,
          distributionMode: this.model.distributionMode,
          turnProperty: this.model.turnProperty,
          caseNumbers: this.caseNumbers,
          handleResponses: this.selectionList,
          customAllot: 'NO',
          allotCases: this.allotCases,
        };
        this.model.turnProperty === "ASSIST"
          ? (params.assistDays = this.model.assistDays)
          : (params.ruleId = ruleId);

        if(this.model.turnProperty === "ASSIST" && !this.distributionModeChecked){
            params.customAllot = 'YES'
        }
        if (this.type === "uploadAllocation" && !this.file) {
          this.$message.info("请上传分配案件");
          this.btnLoading = false;
          return;
        }
        this.telCaseManageService.allotCase({ ...params, urlid: this.urlid })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            this.$emit("success");
            this.close();
          }
        }, () => this.btnLoading = false);
      } else {
        this.btnLoading = false;
      }
    });
  }

  private queryRuleCodeList() {
    return new Promise<void>((resolve) => {
      this.rulesCodeConfigService.getAllRulesCodeList().subscribe((res) => {
        this.ruleCodeList = Array.isArray(res) ? res : [];
        resolve();
      });
    });
  }

  /**
   * 清空表单验证
   */
  private reset() {
    const form: any = this.$refs["allocation-form"];
    if (form && form.resetFields) {
      form.resetFields();
    }
  }
}
</script>

<style lang="less" scoped>
</style>

<style>
.form-item-alloction .el-select div {
  width: 100% !important;
}
.upload-demo .el-upload__text span {
  color: #409EFF;
  font-style: normal
}
</style>
