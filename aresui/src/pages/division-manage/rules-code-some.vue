<!-- 资源批量配置 -->
<template>
  <div>
    <el-form :model="editRulesCodeInfo" :rules="editRules" label-width="140px" size="small" ref="edit">
      <el-form-item label="催收方式" prop="ruleCategory">
        <el-select disabled v-model="editRulesCodeInfo.ruleCategory"
          @change="editRulesCodeInfo.outSourceWay = 'MANUAL'">
          <el-option label="电催" value="TEL"></el-option>
          <el-option label="委外" value="OUTER"></el-option>
          <el-option label="预测外呼" value="FORECAST"></el-option>
          <el-option label="AI" value="AI"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="案件分配模式" prop="codeDistributeType" v-if="editRulesCodeInfo.ruleCategory === 'TEL'">
        <el-select v-model="editRulesCodeInfo.codeDistributeType" @change="changeCodeDistributeType" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
          <el-option label="算法预分配" value="PRE_ALGORITHM_DISTRIBUTE"></el-option>
          <el-option label="智能推荐池" value="SMART_RECOMMEND"></el-option>
          <el-option label="模型预分配" value="OFF_LINE_MODEL"></el-option>
        </el-select>
        <span v-if="editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND'">
          <el-input v-model="editRulesCodeInfo.codeDistributeParam.saveLimit" style="width: 100px !important; margin-left: 30px;" placeholder="收藏上限" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
          <el-input v-model="editRulesCodeInfo.codeDistributeParam.saveDays" style="width: 100px !important; margin-left: 10px;" placeholder="收藏天数" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
          <el-input v-model="editRulesCodeInfo.codeDistributeParam.recommendNum" style="width: 100px !important; margin-left: 10px;" placeholder="推荐次数" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
        </span>
      </el-form-item>
      <el-form-item label="留存天数" prop="lockEndDate"
        v-if="editRulesCodeInfo.ruleCategory === 'TEL' || editRulesCodeInfo.ruleCategory === 'FORECAST' || editRulesCodeInfo.ruleCategory === 'AI'">
        <el-select v-model="editRulesCodeInfo.lockEndDate" @change="changeLockEndData" placeholder="请选择" clearable
          style="margin-right: 10px;">
          <el-option label="自然月固定N号" value="DAY_OF_MONTH"></el-option>
          <el-option label="设置逾期天数" value="OVERDUE_DAYS"></el-option>
          <el-option label="固定N天" value="N_DAY"></el-option>
        </el-select>
        <el-select v-show="editRulesCodeInfo.lockEndDate === 'DAY_OF_MONTH'" @change="changeMonth"
          v-model="editRulesCodeInfo.expireMonth" placeholder="请选择" clearable style="margin-right: 10px;">
          <el-option label="本月" :value="1"></el-option>
          <el-option label="下月" :value="2"></el-option>
          <el-option label="下下月" :value="3"></el-option>
        </el-select>
        <el-input v-show="editRulesCodeInfo.lockEndDate" v-model="editRulesCodeInfo.expireDay" type="number"
          style="width: 120px;"></el-input>
      </el-form-item>
      <el-form-item label="分配上限" prop="aiTransferManualLimit" v-if="editRulesCodeInfo.ruleCategory === 'AI'">
        <el-input type="number" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" v-model="editRulesCodeInfo.aiTransferManualLimit" maxlength="100" style="width: 200px;">
        </el-input>
      </el-form-item>
      <el-form-item label="供应商" prop="aiSupplierCode" v-if="editRulesCodeInfo.ruleCategory === 'AI'">
        <el-select v-model="editRulesCodeInfo.aiSupplierCode" style="width: 200px;">
          <el-option v-for="item in aiSupplierList" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
        </el-select>
      </el-form-item>
      <div>
        <el-form-item label="资源填充方式" v-if="(editRulesCodeInfo.ruleCategory === 'TEL' && ['SMART_RECOMMEND', 'OFF_LINE_MODEL'].includes(editRulesCodeInfo.codeDistributeType)) || editRulesCodeInfo.ruleCategory === 'FORECAST'">
          <el-select class="select_100per" popper-class="distributionMode" v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 240px; margin-right: 10px;">
            <el-option
              v-for="item in distributionModeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="资源填充方式" prop="distributionMode"
          v-if="editRulesCodeInfo.ruleCategory === 'TEL' && editRulesCodeInfo.codeDistributeType === 'PRE_ALGORITHM_DISTRIBUTE'">
          <el-select class="select_100per" v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 240px; margin-right: 10px;">
            <el-option
              v-for="item in distributionModeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="金额维度" prop="amountType" v-if="(editRulesCodeInfo.ruleCategory === 'TEL' || editRulesCodeInfo.ruleCategory === 'FORECAST') && (editRulesCodeInfo.distributionMode === 'NUMBER_AVERAGE' || editRulesCodeInfo.distributionMode === 'NUM_AVG_SLICING_ALGORITHM_V2')">
          <el-radio v-for="(v, i) in sumDimensionality" :key="i" v-model="editRulesCodeInfo.amountType" :label="v.value">{{v.label}}</el-radio>
        </el-form-item>
      </div>
      <el-form-item label="注水线维度" prop="injectionType"
        v-if="editRulesCodeInfo.distributionMode === 'INJECTION_ALGORITHM'">
        <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_OVERDUE_AMOUNT">逾期总金额</el-radio>
        <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_UNPAID_AMOUNT">欠款总金额</el-radio>
        <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_UNPAID_PRINCIPAL">欠款总本金</el-radio>
      </el-form-item>
      <div>
        <el-form-item label="承诺还款留存天数" prop="ptpRetainedDays" v-if="editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND'">
          <el-input type="number" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" v-model="editRulesCodeInfo.ptpRetainedDays" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="承诺还款留存天数" v-if="editRulesCodeInfo.ruleCategory === 'FORECAST'">
          <el-input type="number" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" v-model="editRulesCodeInfo.ptpRetainedDays"></el-input>
        </el-form-item>
      </div>
      <el-form-item label="催收资源清空日期" prop="emptyTheDate" v-if="editRulesCodeInfo.ruleCategory === 'TEL'">
        <el-select v-model="editRulesCodeInfo.emptyType" placeholder="请选择" clearable
          style="width: 150px; margin-right: 50px;" @change="changeEmptyType">
          <el-option label="固定日期" value="DAY_OF_FIXED"></el-option>
          <el-option label="自然月固定N号" value="N_DAY"></el-option>
          <el-option label="清空" value="YES"></el-option>
        </el-select>
        <el-date-picker v-if="editRulesCodeInfo.emptyType === 'DAY_OF_FIXED'" v-model="editRulesCodeInfo.emptyTheDate"
          value-format="yyyy-MM-dd" :picker-options="$common.datePickDisabledDate(1)" type="date" placeholder="选择日期"
          style="width: 200px !important;"></el-date-picker>
        <el-input v-if="editRulesCodeInfo.emptyType === 'N_DAY'"
         v-model="editRulesCodeInfo.dateNumber" type="number"
         oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null"
          style="width: 150px !important;"></el-input>
        <el-checkbox v-if="(editRulesCodeInfo.emptyType === 'DAY_OF_FIXED' && editRulesCodeInfo.emptyTheDate)
        || (editRulesCodeInfo.emptyType === 'N_DAY' && editRulesCodeInfo.dateNumber)"
          v-model="editRulesCodeInfo.middleMonthClear">清空月度累计分案金额</el-checkbox>
      </el-form-item>
      <el-form-item label="委外方式" prop="outSourceWay" v-if="editRulesCodeInfo.ruleCategory === 'OUTER'">
        <el-radio v-model="editRulesCodeInfo.outSourceWay" label="MANUAL"
          @click.native.prevent="cancelRadio('MANUAL', 'out')">手动委外</el-radio>
        <el-radio v-model="editRulesCodeInfo.outSourceWay" label="AUTOMATIC"
          @click.native.prevent="cancelRadio('AUTOMATIC', 'out')">自动委外</el-radio>
      </el-form-item>
      <el-form-item label="批次手别" prop="handLevel" v-if="editRulesCodeInfo.outSourceWay === 'AUTOMATIC'">
        <el-select v-model="editRulesCodeInfo.handLevel" @change="changeHandLevel" clearable>
          <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName"
            :value="item.paramCode"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="委外到期日" prop="lockEndDateOuter"
        v-if="editRulesCodeInfo.outSourceWay === 'AUTOMATIC' && editRulesCodeInfo.ruleCategory === 'OUTER'">
        <el-select v-model="editRulesCodeInfo.lockEndDate" @change="changeLockEndData" placeholder="请选择" clearable
          style="margin-right: 10px;">
          <el-option label="自然月固定N号" value="DAY_OF_MONTH"></el-option>
          <el-option label="固定N天" value="N_DAY"></el-option>
        </el-select>
        <el-select v-show="editRulesCodeInfo.lockEndDate === 'DAY_OF_MONTH'" @change="changeMonth"
          v-model="editRulesCodeInfo.expireMonth" placeholder="请选择" clearable style="margin-right: 10px;">
          <el-option label="本月" :value="1"></el-option>
          <el-option label="下月" :value="2"></el-option>
        </el-select>
        <el-input v-show="editRulesCodeInfo.lockEndDate" v-model="editRulesCodeInfo.expireDay" type="number"
          style="width: 100px;"></el-input>
      </el-form-item>
      <el-form-item label="外包公司" prop="outCompanyId" v-if="editRulesCodeInfo.outSourceWay === 'AUTOMATIC'">
        <el-select filterable v-model="editRulesCodeInfo.outCompanyId" @change="changeCompon" placeholder="请选择"
          clearable style="width: 150px; margin-right: 40px;">
          <el-option v-for="(item, index) in outSourceAllotModels" :key="index" :label="item.companyName"
            :value="item.id"></el-option>
        </el-select>
        <el-select filterable v-model="editRulesCodeInfo.deptId" placeholder="请选择" clearable style="width: 300px; "
          class="oversize">
          <el-option v-for="(item, index) in outSourceAllotModelsDepts" :key="index" :label="item.deptName"
            :value="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="editRulesCodeInfo.status" size="small" placeholder="请选择">
          <el-option label="启用" value="ENABLED"></el-option>
          <el-option label="停用" value="DISABLED"></el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <span v-if="editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND'" style="color:red;">
      提示：智能推荐池模式下，未选择任何资源填充方式时，系统将不再对该模式下的案件进行自动案件的下发，请配置时注意！
    </span>
    <span v-if="editRulesCodeInfo.codeDistributeType === 'OFF_LINE_MODEL'" style="color:red;">
      提示：模型预分配模式下，未选择任何资源填充方式时，系统将不再对该模式下的案件进行兜底自动下发，请配置时注意！
    </span>
    <span class="dialog-footer">
      <el-button class="bgf" @click="ruleCodeSomeFlagClose()" size="small">取 消</el-button>
      <el-button @click="saveRulesCode" size="small">保 存</el-button>
    </span>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop, Emit, Watch } from "vue-property-decorator";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import { Dependencies } from "~/core/decorator";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { DepartmentService } from "~/services/management-service/department.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";
import { DISTRIBUTION_MODE_OPTIONS, NO_SMART_RECOMMEND_OPTIONS } from "~/pages/division-manage/rules-code-config.vue";
import { sumDimensionality } from '~/utils/options';
import clonedeep from 'lodash.clonedeep';
import isEqual from 'lodash.isequal';

@Component({
  components: {
    CollectionResource
  }
})
export default class RulesCodeSome extends Vue {
  @Prop() private model: any;
  @Prop() private multipleSelection: any;
  @Prop() private ruleCodeSomeFlagClose: any;
  @Prop() private refreshData: any;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;

  private sumDimensionality = sumDimensionality;

  private editRulesCodeInfo: any = {
    ruleCategory: '',
    lockEndDate: '',
    lockEndDateOuter: '',
    expireMonth: '',
    aiSupplierCode: '',
    aiTransferManualLimit: '',
    expireDay: '',
    status: '',
    entrustEndDate: '',
    outSourceWay: '',
    handLevel: '',
    outCompanyId: '',
    ruleRemark: '',
    distributionMode: '',
    emptyType: undefined,
    emptyTheDate: undefined,
    dateNumber: undefined,
    injectionType: undefined,
    amountType: '',
    deptId: '',
    middleMonthClear: false,
    ptpRetainedDays: '',
    codeDistributeType: '',
    codeDistributeParam: {
      saveLimit: '',
      saveDays: '',
      recommendNum: '',
    }
  };
  private aiSupplierList: any = [];
  private outSourceAllotModels: any = [];
  private outSourceAllotModelsDepts: any = [];
  private handLevelList = [];
  private editRules: any = {
    ruleCode: [
      { required: true, message: '请输入规则码', trigger: 'blur' },
      { validator: this.$validator.ruleCode }
    ],
    lockEndDate: [
      { required: false, message: '请选择留存天数', trigger: 'change' },
      { validator: this.validatorSaveDay }
    ],
    lockEndDateOuter: [
      { required: true, message: '请选择委外到期日', trigger: 'change' },
      { validator: this.validatorSaveDay }
    ],
    expireMonth: [
      { required: true, message: '', trigger: 'change' }
    ],
    expireDay: [
      { required: true, message: '', trigger: 'blur' }
    ],
    handLevel: [
      { required: true, message: '请选择批次手别', trigger: 'change' }
    ],
    outCompanyId: [
      { required: true, message: '请选择外包公司', trigger: 'change' }
    ],
    injectionType: [
      { required: true, message: '请选择注水线维度', trigger: 'change' }
    ],
    ptpRetainedDays: [
      { required: true, message: '承诺还款留存天数只允许填入大于0的整数' },
      { validator: this.validatorPtpRetainedDays, trigger: 'change' }
    ],
    distributionMode: [
      { required: true, message: '请选择资源填充方式', trigger: 'change' }
    ],
    codeDistributeType: [
      { validator: this.validatorCodeDistributeType }
    ],
    amountType:[
      { required: true, message: '请选择金额维度', trigger: 'change' }
    ]
  };
  // 缓存该变量，在用户操作完后判断变量是否被修改
  private editRulesCodeInfoCache: any = clonedeep(this.editRulesCodeInfo)
  private distributionModeOptions = NO_SMART_RECOMMEND_OPTIONS;

  @Emit("close") private close() {
    this.reset();
  }

  @Watch("editRulesCodeInfo.codeDistributeType") private changeType(
    newVal,
    lodVal
  ) {
    this.distributionModeOptions = NO_SMART_RECOMMEND_OPTIONS;
    if (newVal === "SMART_RECOMMEND") {
      this.distributionModeOptions = DISTRIBUTION_MODE_OPTIONS;
    }
  }

  private created() {
    this.editRulesCodeInfo.ruleCategory = this.multipleSelection[0].ruleCategory
    this.editRulesCodeInfoCache.ruleCategory = this.multipleSelection[0].ruleCategory
    this.constantConfigService.queryConstant({ parentParamCode: "aiSupplier"}).subscribe(res => {
      this.aiSupplierList = res.content;
    });
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = res.content;
    });
  }

  private validatorSaveDay(rule, value, callback) {
    const { lockEndDate, expireMonth, expireDay, ruleCategory } = this.editRulesCodeInfo
    if (!lockEndDate) callback()
    if (lockEndDate === 'DAY_OF_MONTH') {
      if (!lockEndDate || !expireMonth || !expireDay) {
        callback(new Error(ruleCategory === 'OUTER' ? '请设置委外到期日' : '请设置留存天数'));
      } else if (expireDay <= 0) {
        callback(new Error("需要大于0天"));
      } else if (expireDay < new Date().getDate() && expireMonth === 1) {
        callback(new Error("需要大于当前日期"))
      } else {
        callback();
      }
    }

    if (lockEndDate === 'N_DAY' || lockEndDate === 'OVERDUE_DAYS') {
      if (!expireDay) {
        callback(new Error(ruleCategory === 'OUTER' ? '请设置委外到期日' : '请设置留存天数'));
      } else if (expireDay <= 0) {
        callback(new Error("需要大于0天"));
      } else {
        callback();
      }
    }

    if (!this.editRulesCodeInfo.lockEndDate || !this.editRulesCodeInfo.expireDay) {
      callback(new Error(this.editRulesCodeInfo.ruleCategory === 'OUTER' ? '请设置委外到期日' : '请设置留存天数'));
    } else {
      callback();
    }
  }
  /**
   * 承诺还款方式校验
   */
  private validatorPtpRetainedDays(rule, value, callback) {
    if (/\D/g.test(this.editRulesCodeInfo.ptpRetainedDays)) {
      callback(new Error('承诺还款留存天数只允许填入大于0的整数'))
    } else {
      callback()
    }
  }

  /**
   * 案件分配模式校验
   */
  private validatorCodeDistributeType(rule, value, callback) {
    const { ruleCategory, codeDistributeType, codeDistributeParam } = this.editRulesCodeInfo;
    if (ruleCategory === 'TEL' && codeDistributeType === 'SMART_RECOMMEND') {
      const { saveLimit, saveDays, recommendNum } = codeDistributeParam;
      if (!saveLimit) {
        callback(new Error("请设置收藏上限，正整数"));
      } else if (!saveDays) {
        callback(new Error("请设置收藏天数，正整数"));
      } else if (!recommendNum) {
        callback(new Error("请设置推荐次数，正整数"));
      } else {
        callback()
      }
    } else {
      callback();
    }
  }

  private changeHandLevel(val) {
    if (val) {
      // 更改批次手别需要重置外包公司和组织机构
      this.editRulesCodeInfo.outCompanyId = ''
      this.editRulesCodeInfo.deptId = ''
      this.outsourceCaseService.sourceCompanies({ handLevel: val, page: 0, size: 1000 }).subscribe(res => {
        if (Array.isArray(res.content)) {
          res.content.forEach(item => {
            item.needToAllot = undefined;
          })
          this.outSourceAllotModels = res.content;
          this.outSourceAllotModels.push({});

        }
      })
    } else {
      this.outSourceAllotModels = [];
    }
  }

  /**
   * 案件案件分配模式切换回调
   */
  private changeCodeDistributeType(val) {
    if (val === 'SMART_RECOMMEND') {
      this.$nextTick(() => {
        const edit: any = this.$refs.edit;
        if(edit) {
          edit.clearValidate('codeDistributeType');
        }
      })
    }
    this.editRulesCodeInfo.distributionMode = ''; // 清空资源填充方式
    this.editRulesCodeInfo.ptpRetainedDays = ''; // 清空承诺还款天数
    this.editRulesCodeInfo.codeDistributeParam = {
      saveLimit: '',
      saveDays: '',
      recommendNum: '',
    }
  }

  /**
   * 清空表单验证
   */
  private reset() {
    const form: any = this.$refs['allocation-form'];
    form.resetFields();
  }

  private changeMonth(val) {
    this.$forceUpdate();
  }
  private changeCompon(val) {
    if (Array.isArray(this.outSourceAllotModels)) {
      this.editRulesCodeInfo.deptId = ''
      this.outSourceAllotModels.forEach(item => {
        if (item.id === val) {
          this.outSourceAllotModelsDepts = item?.departments
        }
      })
    }
  }
  private changeLockEndData(e) {
    this.editRulesCodeInfo.expireMonth = '';
    this.editRulesCodeInfo.expireDay = '';
    this.editRulesCodeInfo.lockEndDateOuter = e;
  }

  /**
   * 批量编辑弹窗校验
   */
  private saveValidate() {
    let isTrue
    const editForm: any = this.$refs.edit
    editForm.validate(valid => {
      isTrue = valid ? true : false
    })
    if (!isTrue) return false
    const { emptyType, emptyTheDate, dateNumber, outCompanyId, deptId } = this.editRulesCodeInfo
    if (emptyType === 'DAY_OF_FIXED' && !emptyTheDate) {
      this.$message.error('请选择固定日期！');
      return false;
    }
    if (emptyType === 'N_DAY' && !dateNumber) {
      this.$message.error('请输入自然月固定N号！');
      return false;
    }
    if (outCompanyId && !deptId) {
      this.$message.error('请选择组织机构！')
      return false
    }
    return true
  }

  /**
   * 如果批量编辑弹窗的值不改变，不发起请求
   */
  private noRequest() {
    if (isEqual(this.editRulesCodeInfoCache, this.editRulesCodeInfo)) {
      this.ruleCodeSomeFlagClose()
      this.refreshData()
      this.$message.success('批量配置成功')
      return false
    }
    return true
  }

  private saveRulesCode() {
    if (!this.noRequest()) return false
    if (!this.saveValidate()) return false
    const {
      ruleCategory,
      distributionMode,
      aiSupplierCode,
      aiTransferManualLimit,
      lockEndDate,
      expireMonth,
      expireDay,
      emptyType,
      emptyTheDate,
      dateNumber,
      outSourceWay,
      handLevel,
      outCompanyId,
      deptId,
      status,
      ruleRemark,
      middleMonthClear,
      injectionType,
      ptpRetainedDays,
      codeDistributeType,
      codeDistributeParam,
      amountType,
    } = this.editRulesCodeInfo

    const ids: any[] = this.multipleSelection.map(el => el.id)
    let params: any = { ids, status, ruleCategory, ruleRemark }
    const copyEmptyType = emptyType || undefined

    if (ruleCategory === 'TEL') {
      params = {
        ...params,
        codeDistributeType, // 案件分配模式
        codeDistributeParam // 案件分配模式参数
      }
    }
    if (ruleCategory === 'TEL' || ruleCategory === 'FORECAST' || ruleCategory === 'AI') {
      params = {
        ...params,
        distributionMode, // 资源填充方式
        aiSupplierCode, // 供应商
        aiTransferManualLimit, // 供应商
        lockEndDate, // 留案天数
        expireMonth, // 留存月
        expireDay, // 留存天
        emptyType, // 催收资源清空日期类型
        emptyTheDate: copyEmptyType ? emptyTheDate : undefined, // 固定日期
        dateNumber: copyEmptyType ? dateNumber : undefined, // 自然月固定N号
        injectionType: distributionMode === 'INJECTION_ALGORITHM' ? injectionType : undefined, // 注水算法
        algorithm :{ amountType: distributionMode === 'NUMBER_AVERAGE' || distributionMode === 'NUM_AVG_SLICING_ALGORITHM_V2'? amountType : undefined}, // 用户均分、用户均分(切片算法)V2
        ptpRetainedDays
      }
      if (emptyType === 'DAY_OF_FIXED' || emptyType === 'N_DAY') {
        params.middleMonthClear = middleMonthClear
      } else if (emptyType === 'YES') {
        // 若催收资源选了清空，添加/去除这些字段
        params.clearEmptyData = 'YES'
        delete params.emptyType
        delete params.emptyTheDate
        delete params.dateNumber
        delete params.middleMonthClear
      }
    } else if (ruleCategory === "OUTER") {
      params = {
        ...params,
        outSourceWay,
        handLevel,
        outCompanyId,
        lockEndDate,
        expireMonth,
        expireDay,
        deptId,
      }
    }
    this.rulesCodeConfigService.batchUpdate(params).subscribe(res => {
      this.ruleCodeSomeFlagClose()
      this.refreshData();
      this.$message.success('批量配置成功');
    })
  }

  private changeEmptyType(val) {
    if (val === 'DAY_OF_FIXED') this.editRulesCodeInfo.dateNumber = undefined;
    if (val === 'N_DAY') this.editRulesCodeInfo.emptyTheDate = undefined;
  }

  /**
   * 单选框可取消，委外方式
   */
  private cancelRadio(e, method) {
    const { outSourceWay } = this.editRulesCodeInfo
    if (method === 'out') this.editRulesCodeInfo.outSourceWay = e === outSourceWay ? '' : e
  }
}
</script>

<style lang="less" scoped>
.select_100per /deep/ .el-input {
  width: 100% !important;
}
</style>

<style>
.dialog-footer {
  display: block;
  margin: 40px auto 0;
  text-align: center;
}

.oversize

/*deep*/
.el-input {
  width: 100% !important;
}
</style>
