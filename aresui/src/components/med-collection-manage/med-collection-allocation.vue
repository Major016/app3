<!-- 调解手工分配 -->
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
              label="助理调解员分配"
              value="ASSIST"
              v-auth="assistBtnAuth()"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item
          v-if="model.turnProperty === 'ASSIST'"
          label="调解天数："
          prop="assistDays"
        >
          <el-input
            v-model="model.assistDays"
            type="number"
            style="width: 200px"
          ></el-input>
          <el-tooltip
            effect="dark"
            content="若助理调解到期日大于调解截止日期，则同调解截止日期保持一致。"
            placement="top"
          >
            <i class="el-icon-question" style="margin-left: 10px"></i>
          </el-tooltip>
        </el-form-item>
      </div>
      <div style="display: flex" class="form-item-alloction">
        <el-form-item label="资源填充方式：" prop="distributionMode">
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
      <el-form-item label="设置资源：" v-if="isShowResource">
        <collection-resource-select
          v-if="isVisibleConfig && model.turnProperty === 'ASSIST'"
          :loading="btnLoading"
          :expandDefault="expandDefault"
          :departmentData="departmentData"
          @changeSelectList="(list) => (model.selectedNum = list.length)"
          @commit="saveConfig"
          @close="close()"
          :medResourceParams="medResourceParams"
        ></collection-resource-select>
        <data-box
          v-if="!model.turnProperty"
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
import { Dependencies } from "~/core/decorator";
import AddAgent from "~/components/queue-manage/add-agent.vue";
import { MEDIATION_DISTRIBUTION_MODE_OPTIONS } from "~/pages/division-manage/rules-code-config.vue";
import { DepartmentService } from "~/services/management-service/department.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import app from "~/config/app.config";
import { PageService } from "~/utils/page.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { UserService } from "~/services/management-service/user.service";
import { mediationSumDimensionality } from '~/utils/options';
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import CollectionResourceSelect from "~/components/queue-manage/collection-resource-select.vue";
import { State, namespace } from 'vuex-class';
import { MedCaseManageService } from "~/services/domain-service/med-case-manage.service";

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
    CollectionResourceSelect
  },
})
export default class MedCollectionAllocation extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(RulesCodeConfigService)
  private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(UserService) private userService: UserService;
  @Dependencies(MedCaseManageService) private medCaseManageService: MedCaseManageService;
  @State private userData: any;
  @State private controlResource;

  @Prop({ type: String, default: '' }) private entranceType;
  @Prop() private model: any;
  @Prop() private type: any;
  @Prop() private caseNumbers: any;
  @Prop() private urlid: number;
  @Prop() private unique: string; // 团队案件池标识
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;
  private medResourceParams: any = {
    userStatus: "ONTHEJOB"
  }

  private sumDimensionality = mediationSumDimensionality;

  private isMonetaryDimension = ['NUM_AVG_NOSTOCK_RANDOM_SNAKE'];

  private rules: any = {
    turnProperty: [
      { required: true, message: "请选择分配属性", trigger: "change" },
    ],
    assistDays: [
      { required: true, message: "请输入调解天数" },
      { validator: validDate, trigger: "blur" },
    ],
    distributionMode: [
      { required: true, message: "请选择资源填充方式", trigger: "change" },
    ],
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
  private setResource = 'ALL';
  private isShowResource: boolean = false;
  private distributionModeOptions = MEDIATION_DISTRIBUTION_MODE_OPTIONS;

  @Watch("entranceType", { immediate: true }) private changeIsAll(newVal, lodVal) {
    //  调解租户
    if (this.userData.isMediationTenant) {
        this.departmentControllerCurrentDepartment({
          deptType: "MEDIATION",
          collectionType: "ASSIST",
        });
        return
    }

    // 非调解租户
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
        this.isShowResource = true;
        break;
    }
  }

  @Emit("close") private close() {
    this.reset();
  }
/**
 * 初始化
 */
  private created() {
    this.init();
    // this.model.turnProperty = "ASSIST"
  }

  //助理调解员分配按钮权限设置
  private assistBtnAuth() {
    const { path } = this.$route;
    //从全部案件池页面进入
    if(path === "/mediation-business-manage/mediation-all-case-manage"){
      if (this.type === "handworkAllocation") {
        return 996;
      } else {
        return 20600202;
      }
    }
    //从团队案件池页面进入
    if (path === "/mediation-business-manage/mediation-team-case-manage") {
      if (this.type === "handworkAllocation") {
        return 948;
      } else {
        return 20300202;
      }
    }
  }

  /**
   * 初始化
   */
  private async init() {
    this.isDisabledProp = !!this.model.turnProperty;
    const y = (this.controlResource || []).findIndex((x) => x.id === this.assistBtnAuth()) > -1;
    if (this.model.turnProperty === "ASSIST" && !y) {
      this.model.turnProperty = "";
    }
    this.isDisabledRuleCode = !!this.model.ruleCode;
    await this.queryRuleCodeList();
    if (this.isDisabledRuleCode) {
      this.refreshData(this.model.ruleCode);
    }
  }

  /**
   * 刷新数据
   * @param value 值
   */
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

  /**
   * 选择分配属性
   */
  private changeTurn(turnProperty) {
    this.model.selectedNum = 0;
    this.selectionList = [];
    this.setResource = 'ALL';
    if (turnProperty === "ASSIST") {
      this.distributionModeOptions = MEDIATION_DISTRIBUTION_MODE_OPTIONS;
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
        this.isShowResource = true;
      });
  }

  /**
   * 调解选择调解资源
   */
  private updateSelectionList(list) {
    this.model.selectedNum = list.length;
  }

  /**
   * 保存配置
   * @param selectionList 选择列表
   */
  private saveConfig(selectionList?) {
    this.selectionList = selectionList;
    if (this.selectionList.length === 0) {
      this.$message.info("请选择资源");
      return;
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
          ruleCategory: "MEDIATION"
        };
        this.model.turnProperty === "ASSIST"
          ? (params.assistDays = this.model.assistDays)
          : (params.ruleId = ruleId);
        if (this.type === "uploadAllocation" && !this.file) {
          this.$message.info("请上传分配案件");
          this.btnLoading = false;
          return;
        }
        this.medCaseManageService.allotCase({ ...params, urlid: this.urlid })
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

  /**
   * 查询规则代码列表
   * @returns 规则代码列表
   */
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
