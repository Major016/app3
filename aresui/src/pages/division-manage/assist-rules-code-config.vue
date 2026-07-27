<!-- 协催码配置 -->
<template>
  <section class="page rules-code-config">
    <data-form :model="rulesModel" @onSearch="refreshData" :page="pageService" @handleResetForm="resetSearchForm">
      <template slot="inputs">
        <el-form-item label="协催代码" prop="ruleCode">
          <el-input v-model.trim="rulesModel.ruleCode"></el-input>
        </el-form-item>
        <el-form-item label="协催码名称：" prop="ruleName">
          <el-input v-model.trim="rulesModel.ruleName"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option
              v-for="item in ruleCodeStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box-v2
     :data="assistRuleCodeList"
     :page="pageService"
     @onPageChange="refreshData"
     :rowKey="'id'"
     hiddenIndex
     ref="tables">
      <template slot="buttons">
        <el-button @click="addRulesCode" v-auth="1041">新增</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="协催代码" prop="ruleCode" show-overflow-tooltip></el-table-column>
        <el-table-column label="协催码名称" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" prop="statusDesc" show-overflow-tooltip></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作人" prop="updatedBy" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="edit(scope.row)" v-auth="1042">编辑</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box-v2>

    <!-- 新增/编辑协催码弹框 -->
    <el-dialog
      :visible.sync="isVisibleAddEdit"
      :title="editDialogTitle"
      @close="closeDialog"
      :center="true"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form :model="editRulesCodeInfo" :rules="editRules" label-width="140px" size="small" ref="edit">
        <el-form-item label="协催代码" prop="ruleCode">
          <el-input v-model="editRulesCodeInfo.ruleCode" maxlength="100" style="width: 470px;" :disabled="editDialogTitle === '编辑协催码' ? true : false"></el-input>
        </el-form-item>
        <el-form-item label="协催码名称" prop="ruleName">
          <el-input v-model.trim="editRulesCodeInfo.ruleName" maxlength="100" style="width: 470px;"></el-input>
        </el-form-item>
        <el-form-item label="资源填充方式" prop="distributionMode">
          <el-select v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 470px;">
            <el-option
              v-for="item in distributionModeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="金额维度" prop="amountType" v-if="editRulesCodeInfo.distributionMode === 'NUM_AVG_NOSTOCK_RANDOM_SNAKE'">
          <el-radio-group v-model="editRulesCodeInfo.amountType">
            <el-radio v-for="(v, i) in sumDimensionality" :key="i" :label="v.value">{{v.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="协催天数" prop="expireDay" >
          <el-input
            v-model="editRulesCodeInfo.expireDay"
            @input="handleNumberInput"
            type="number"
            style="width: 470px;"
            autocomplete="off">
          </el-input>
          <el-tooltip
            content="若计算出的协催到期日大于留存到期日，则同留存到期日保持一致。"
            placement="top"
          >
            <i class="el-icon-question" style="margin-left: 10px"></i>
          </el-tooltip>
        </el-form-item>
        <el-form-item label="资源的机构类型" prop="ruleCategories">
          <el-select v-model="editRulesCodeInfo.ruleCategories" placeholder="请选择" multiple clearable style="width: 470px;">
            <el-option
              v-for="item in ruleCategoryOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="资源的人员类型" prop="userTypes">
          <el-select v-model="editRulesCodeInfo.userTypes" placeholder="请选择" multiple clearable style="width: 470px;">
            <el-option
              v-for="item in userTypeOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="资源的排班" prop="schedulingType">
          <el-select v-model="editRulesCodeInfo.schedulingType" placeholder="请选择" clearable style="width: 470px;">
            <el-option
              v-for="item in schedulingTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
          <el-tooltip
            effect="dark"
            content="分配当天，在排班管理的状态（加班也属于排班）；
              1、仅限排班：只有排班，且无排休；
              2、包含排班：有排班，且有无排休均可；
              3、不设限：任何排班状态都不限制；"
            placement="top"
          >
            <i class="el-icon-question" style="margin-left: 10px"></i>
          </el-tooltip>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="editRulesCodeInfo.status" size="small" style="width: 470px;">
            <el-option
              v-for="item in ruleCodeStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model.trim="editRulesCodeInfo.description"
            :rows="5"
            type="textarea"
            maxlength="500"
            show-word-limit
            size="small"
            style="width: 470px;"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button class="bgf" @click="isVisibleAddEdit = false" size="small">取 消</el-button>
        <el-button @click="saveRulesCode" size="small">保 存</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import AddAgent from "~/components/queue-manage/add-agent.vue";
import DataBoxV2 from "~/components/common/data-box-v2.vue";
import { Watch } from "vue-property-decorator";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { AssistRulesCodeConfigService } from "~/services/division-service/assist-rules-code-config.service";
import CollectionResourceSelect from "~/components/queue-manage/collection-resource-select.vue";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import RulesCodeUpload from "~/pages/division-manage/rules-code-upload.vue";
import RulesCodeSome from "~/pages/division-manage/rules-code-some.vue";
import { State } from "vuex-class";
import { sumDimensionality, ruleCategoryOptions, schedulingTypeOptions, ruleCodeStatusOptions } from '~/utils/options';

interface IOption {
  label: string;
  value: string;
};

@Auth(1040)
@Layout("workspace")
@Component({
  components: {
    AddAgent,
    CollectionResourceSelect,
    CollectionResource,
    RulesCodeUpload,
    RulesCodeSome,
    DataBoxV2
  }
})
export default class RulesCodeConfig extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(AssistRulesCodeConfigService) private assistRulesCodeConfigService: AssistRulesCodeConfigService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @State private userData

  private sumDimensionality: any = sumDimensionality;
  private ruleCategoryOptions: any = ruleCategoryOptions;
  private schedulingTypeOptions: any = schedulingTypeOptions;
  private ruleCodeStatusOptions: any = ruleCodeStatusOptions;

  private assistRuleCodeList: any = [];
  private userTypeOptions: any = [];
  private distributionModeOptions: any = [];
  private isVisibleAddEdit: any = false;
  /**
   * 搜索栏表单
   */
  private rulesModel:any = {};

  private editDialogTitle = '';
  private editRulesCodeInfo: any = {
    ruleCode: '',
    ruleName: '',
    distributionMode: '',
    amountType:'',
    expireDay: '',
    ruleCategories: [],
    userTypes: [],
    schedulingType: '',
    status: '',
    description: '',
  };
  private editRules: any = {
    ruleCode: [
      { required: true, message: '请输入协催代码', trigger: 'blur' },
      { validator: this.$validator.assistRulesCode, trigger: 'blur' }
    ],
    ruleName: [
      { required: true, message: '请输入协催码名称', trigger: 'blur' }
    ],
    distributionMode: [
      { required: true, message: '请选择资源填充方式', trigger: 'change' }
    ],
    amountType: [
      { required: true, message: '请选择金额维度' }
    ],
    expireDay: [
      { required: true, message: '请输入协催天数', trigger: 'change' }
    ],
    ruleCategories: [
      { required: true, message: '请选择资源的机构类型', trigger: 'change' }
    ],
    userTypes: [
      { required: true, message: '请选择资源的人员类型', trigger: 'change' }
    ],
    schedulingType: [
      { required: true, message: '请选择资源的排班', trigger: 'change'}
    ],
    status: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ],
  };
  private editId:any = '';

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newMessage) {
    if (!this.userData.selectTenant) return;
    this.resetSearchForm();
    this.pageService.reset();
    (this.$refs['tables'] as any).clearSelection();
    this.refreshData();
  }

  @Watch('rulesModel.ruleCode') private noBlankRule(newVal) {
    this.rulesModel.ruleCode = newVal.replace(/\s/g, '')
  }

  private created() {
    this.refreshData();
    this.getConstant();
  }


  private refreshData() {
    const page:any = this.pageService.getConfig();
    const params = {
      ...this.rulesModel,
      page: page.page + 1,
      size: page.size,
    }
    this.assistRulesCodeConfigService.searchAssistRuleCodeList(params).subscribe(res => {
      this.assistRuleCodeList = Array.isArray(res.data.content) ? res.data.content : [];
      this.pageService.total = res.data.totalElements;
    }, err => console.log(err))
  }

  private resetSearchForm() {
    this.rulesModel = {};
  }

  private addRulesCode() {
    this.editDialogTitle = '新增协催码';
    this.isVisibleAddEdit = true;
    this.editRulesCodeInfo = {
      ...this.editRulesCodeInfo,
      status: 'DISABLED',
    }
  }

  private async edit(row) {
    this.assistRulesCodeConfigService.getAssistRuleCodeDetails({ id: row.id }).subscribe(res => {
      if (res === 422 || res === 500) {
        return
      }
      this.editDialogTitle = '编辑协催码';
      this.editRulesCodeInfo = {
        ...res.data,
        id: row.id,
        userTypes: res.data.userTypes.map((item) => item.code),
        ruleCategories: res.data.ruleCategories.map((item) => item.code),
      }
      this.editId = row.id;
      this.isVisibleAddEdit = true;
    }, err => console.log(err))
  }

  private getConstant() {
    // 获取 人员类型 枚举
    this.constantConfigService.queryConstant({ parentParamCode: "personnelType", paramStatus: 1 }).subscribe(res => {

      if (Array.isArray(res.content)) {
        const resData = JSON.stringify(res.content)
          .replace(/"paramName":/g, '"name":')
          .replace(/"paramCode":/g, '"code":');
        this.userTypeOptions = JSON.parse(resData);
      }
      // this.userTypeOptions = Array.isArray(res.content) ? res.content : [];
    })
    // 获取 资源填充方式 枚举
    this.assistRulesCodeConfigService.getDistributionModeOptions().subscribe(res => {
      console.log('debug Object.entries(res.data)',Object.entries(res.data));
      this.distributionModeOptions = Object.entries(res.data).map((item) => ({ label: item[1], value: item[0] }));
    })
  }

  private handleNumberInput (value) {
    if (!/^[0-9]+$/.test(value)) {
      value = value.replace(/\D/g,'');
    }

    if (value<1)  {
      value=null
    }
    this.editRulesCodeInfo.expireDay = value;
  }

  private saveRulesCode() {
      const editForm:any = this.$refs.edit;

      editForm.validate(valid => {
        if (valid) {
          const params = { ...this.editRulesCodeInfo };
          params.userTypes = this.editRulesCodeInfo.userTypes.map((key) => this.userTypeOptions.filter(user => user.code === key)[0]);
          params.ruleCategories = this.editRulesCodeInfo.ruleCategories.map((key) => this.ruleCategoryOptions.filter(item => item.code === key)[0]);
          if (this.editDialogTitle === '新增协催码') {
            this.editRulesCodeInfo.id = undefined;
            this.assistRulesCodeConfigService.addAssistRuleCode(params).subscribe(res => {
                if(res === 422) {
                  return
                }
                this.isVisibleAddEdit = false;
                this.refreshData();
                this.$message.success('操作成功');
            }, err => console.log(err));
            } else if (this.editDialogTitle === '编辑协催码') {
              this.editRulesCodeInfo.id = this.editId;
              this.assistRulesCodeConfigService.editAssistRuleCode(params).subscribe(res => {
                  if(res === 422) {
                    return
                  }
                  this.isVisibleAddEdit = false;
                  this.refreshData();
                  this.$message.success('操作成功');
              }, err => console.log(err))
            }
        }
      })
}

  private closeDialog() {
    this.editRulesCodeInfo = {
      ruleCode: '',
      ruleName: '',
      distributionMode: '',
      amountType:'',
      expireDay: '',
      ruleCategories: [],
      userTypes: [],
      schedulingType: '',
      status: 'DISABLED',
      description: '',
    }
    const form: any = this.$refs.edit;
    form.resetFields();
  }

}
</script>

<style lang='less' scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none!important;
  }
  .el-select-dropdown {
    display: none!important;
  }
}
.cell >.el-select&.el-select--small{
  width: 470px;
}
</style>
