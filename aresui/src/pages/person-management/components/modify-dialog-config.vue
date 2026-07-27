<template>
  <!-- 人员管理管理-人员变动规则配置-弹框配置规则页面 -->
   <section class="component modify-dialog-config">
    <el-form :model="formData" :rules="rules" ref="form" inline label-width="120px" :disabled="isType === 'VIEW'">
        <el-row>
            <el-col :span="8">
                <el-form-item label="规则名称:" prop="ruleName">
                    <template v-if="isType === 'VIEW'">
                        <el-tooltip :content="formData.ruleName" placement="top">
                            <el-input v-model.trim="formData.ruleName" maxlength="20"></el-input>                                      
                        </el-tooltip>
                    </template>
                    <template v-else>
                        <el-input v-model.trim="formData.ruleName" maxlength="20"></el-input> 
                    </template>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="调整类型：" prop="ruleConfigType">
                    <el-select filterable v-model="formData.ruleConfigType" size="small" clearable @change="handleChange">
                        <el-option v-for="item in TYPECONFIG" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="状态：" prop="status">
                    <el-select filterable v-model="formData.status" size="small" clearable>
                        <el-option v-for="item in STATUSCONFIG" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </el-col>
        </el-row>
        <el-row>
            <el-col :span="8" v-if="formData.ruleConfigType === 'PERSON'">
                <el-form-item label="开放替补配置：" prop="replaceConfigStatus">
                    <el-checkbox @change="handleOpenConfig" v-model="formData.replaceConfigStatus" true-label="OPEN" false-label="CLOSE" >开放替补配置</el-checkbox>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="审批流：" prop="bpmCode">
                    <el-select filterable v-model="formData.bpmCode" size="small" clearable>
                        <el-option v-for="item in BPMCODECONFIG" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="规则说明：" prop="ruleDescription">
                    <template v-if="isType === 'VIEW'">
                        <el-tooltip :content="formData.ruleDescription" placement="top">
                            <el-input
                                type="textarea"
                                placeholder="请输入内容"
                                v-model="formData.ruleDescription"
                                show-word-limit
                                maxlength="100"
                            ></el-input>                                      
                        </el-tooltip>
                    </template>
                    <template v-else>
                        <el-input
                            type="textarea"
                            placeholder="请输入内容"
                            v-model="formData.ruleDescription"
                            show-word-limit
                            maxlength="100"
                        ></el-input> 
                    </template>
                </el-form-item>
            </el-col>
        </el-row>
        <el-row>
            <el-col :span="8">
                <el-form-item label="分类摘要1：" prop="bpmSecondCategory">
                    <el-select filterable v-model="formData.bpmSecondCategory" size="small" clearable @change="handleSelectChange">
                        <el-option v-for="item in [...allListData.classifyOne,...allListData.classifySched]" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                 <el-form-item label="分类摘要2：" prop="bpmThirdCategory">
                    <el-select filterable v-model="formData.bpmThirdCategory" size="small" clearable>
                        <el-option v-for="item in enumerationData.classifyTwo" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </el-col>
        </el-row>
        <el-divider></el-divider>
        <template v-if="formData.ruleConfigType === 'PERSON'">
            <!-- 人员信息执行项配置 -->
            <el-card class="box-card">
                <div slot="header">
                    <span>人员信息执行项配置</span>
                </div>
                <div>
                    <template v-for="(item,index) in formData.itemDetails">
                        <template v-if="item.itemGroup === 'PERSON'">
                            <el-row :key="item.itemCode" style="display:flex; align-item:center;">
                                <el-col :span="2" style="text-align: right; margin-right: 20px; margin-top:3px">
                                    <el-form-item>
                                            <el-checkbox @change="handlePersonCheck(item)" v-model="item.status"></el-checkbox>
                                    </el-form-item>
                                </el-col>
                                
                                <el-col :span="22">
                                    <el-form-item :label="item.itemName + '：'">
                                        <el-select filterable size="small" v-model="item.configMode" @change="handlePersonConfig(item)" :disabled="!item.status">
                                            <el-option v-for="{ name, code } in DEFINDEFINITIONCONFIG" :key="code" :label="name" :value="code">
                                            </el-option>
                                        </el-select>
                                    </el-form-item>
                                    <template v-if="item.configMode === 'predefined' && item.status === true">
                                        <el-form-item :prop="index + ''" :rules="{ required:item.status && item.configMode === 'predefined' && (item.configValue.value === '' || item.configValue.value.length <= 0) ? true : false,message:'必填', trigger: 'blur' }">
                                            <template v-if="item.itemCode === 'PERSON_INFO_CASE_COEFFICIENT'">
                                                <el-input-number :min="0" v-model="item.configValue.value"></el-input-number>
                                            </template>
                                            <template v-else-if="item.itemCode === 'PERSON_INFO_ORG'">
                                                <el-select class="main-select-tree" ref="selectTree" clearable v-model="item.configValue.value" style="width: 200px;" @clear="handleClear(item)">
                                                    <el-option v-for="item in formatData(enumerationData.dataTree)" :key="item.value" :label="item.label" :value="item.value + ''" style="display: none;" />      
                                                    <el-tree class="main-select-el-tree" 
                                                        ref="treeSelect" 
                                                        :data="enumerationData.dataTree"
                                                        node-key="id" 
                                                        :highlight-current="true"
                                                        :props="defaultProps"
                                                        @node-click="(e) => handleNodeClick(e,item)"
                                                        :current-node-key="item.configValue.value * 1"
                                                        default-expand-all
                                                    />
                                                </el-select>
                                            </template>
                                            <template v-else>
                                                <template v-if="isType === 'VIEW' && item.itemCode === 'PERSON_INFO_ROLE'">
                                                     <el-tooltip :content="handleTooltips(item)" placement="top">
                                                        <el-select filterable size="small" clearable :multiple="item.itemCode === 'PERSON_INFO_ROLE' ? true : false" collapse-tags v-model="item.configValue.value" class="selets">
                                                            <el-option v-for="item in handleTypeData(item.itemCode)" :key="item.code" :label="item.name" :value="item.code">
                                                            </el-option>
                                                        </el-select>
                                                    </el-tooltip>
                                                </template>
                                               <template v-else>
                                                    <el-select filterable size="small" clearable :multiple="item.itemCode === 'PERSON_INFO_ROLE' ? true : false" collapse-tags v-model="item.configValue.value" class="selets">
                                                        <el-option v-for="item in handleTypeData(item.itemCode)" :key="item.code" :label="item.name" :value="item.code">
                                                        </el-option>
                                                    </el-select>
                                               </template>
                                            </template>
                                        </el-form-item>
                                        <el-form-item :prop="item.configValue.operationType+''" :rules="{ required:item.status && item.configMode === 'predefined' && (item.configValue.operationType === null || item.configValue.operationType === '') ? true : false,message:'必填', trigger: 'blur' }" v-if="item.itemName === '角色'"                                                                                  >
                                            <el-radio-group v-model="item.configValue.operationType">
                                                <el-radio label="ADD">追加</el-radio>
                                                <el-radio label="COVER">覆盖</el-radio>
                                                <el-radio label="DELETE">删除</el-radio>
                                            </el-radio-group>
                                        </el-form-item>
                                    </template>
                                </el-col>

                            </el-row>
                        </template>
                    </template>
                </div>
            </el-card>
            <!-- 其他信息执行项配置 -->
            <el-card class="box-card">
                <div slot="header">
                    <span>其他信息执行项配置</span>
                </div>
                <div>
                    <template v-for="(item,index) in formData.itemDetails">
                        <template v-if="item.itemGroup === 'OTHER'">
                            <el-row :key="item.itemCode" style="display:flex; align-item:center;">
                                <el-col :span="2" style="text-align: right; margin-right: 20px; margin-top:3px">
                                    <el-form-item>
                                            <el-checkbox v-model="item.status" @change="handlePersonCheck(item)"></el-checkbox>
                                    </el-form-item>
                                </el-col>
                                
                                <el-col :span="22">
                                    <template v-if="item.itemCode === 'PERSON_INFO_RULE_ADJUST' || item.itemCode === 'PERSON_INFO_SCHEDULE_ADJUST'">
                                        <el-form-item :label="item.itemCode === 'PERSON_INFO_MOBILE_ADJUST' ? item.itemName : item.itemName + '：'" :prop="item.configValue.operationType + ''" :rules="{ required:item.status && item.configMode === 'predefined' && (item.configValue.operationType === null || item.configValue.operationType.length <= 0) ? true : false,message:'必填' }">
                                            <el-radio-group  @change="handleOtherCheck(item)"  v-model="item.configValue.operationType" :disabled="!item.status">
                                                <el-radio v-for="{ name, code } in handleTypeData(item.itemCode)" style="width:120px;" :key="code" :label="code">{{name}}</el-radio>
                                            </el-radio-group>
                                        </el-form-item>
                                    </template>
                                     <template v-else>
                                        <el-form-item :label="item.itemCode === 'PERSON_INFO_MOBILE_ADJUST' ? item.itemName : item.itemName + '：'" :prop="item.configValue.value + ''" :rules="{ required:item.status && item.configMode === 'predefined' && (item.configValue.value === null || item.configValue.value.length <= 0) ? true : false,message:'必填' }">
                                            <el-radio-group v-model="item.configValue.value" :disabled="!item.status">
                                                <el-radio v-for="{ name, code } in handleTypeData(item.itemCode)" style="width:120px;" :key="code" :label="code">{{name}}</el-radio>
                                            </el-radio-group>
                                        </el-form-item>
                                    </template>
                                    <template v-if="item.itemCode === 'PERSON_INFO_RULE_ADJUST' && item.configValue.operationType === 'PRE_ADD'">
                                        <el-form-item :prop="index + ''" :rules="{ required:item.status && item.configValue.operationType === 'PRE_ADD' && (item.configValue.value && item.configValue.value.length <= 0) ? true : false,message:'必填' }">
                                            <template v-if="isType === 'VIEW'">
                                                <el-tooltip :content="handleTooltips(item)" placement="top">
                                                    <el-select filterable clearable multiple collapse-tags v-model="item.configValue.value" :disabled="!item.status" class="selets">
                                                        <el-option v-for="item in handleApiData.selectRuleData" :key="item.code" :label="item.name + '-' + item.code" :value="item.code"></el-option>
                                                    </el-select>
                                                </el-tooltip>
                                            </template>
                                            <template v-else>
                                                 <el-select filterable clearable multiple collapse-tags v-model="item.configValue.value" :disabled="!item.status" class="selets">
                                                    <el-option v-for="item in handleApiData.selectRuleData" :key="item.code" :label="item.code + '-' + item.name" :value="item.code"></el-option>
                                                </el-select>
                                            </template>
                                        </el-form-item>
                                    </template>
                                </el-col>
                            </el-row>
                        </template>
                    </template>
                </div>
            </el-card>
            <!-- 替补执行项配置 -->
            <el-card class="box-card" v-if="formData.replaceConfigStatus === 'OPEN'">
                <div slot="header">
                    <span>替补执行项配置</span>
                </div>
                <div>
                    <el-row style="display:flex; align-item:center;">
                        <el-col :span="2" style="text-align: right; margin-right: 20px; margin-top:3px">
                            <el-form-item label="人员信息继承："></el-form-item>                                    
                        </el-col>
                        &emsp;&emsp;&emsp;
                        <el-col :span="22">
                            <template v-for="(item,index) in formData.itemDetails" v-if="item.itemGroup === 'REPLACE' && item.configValue.code === 'PERSON'">
                                <el-form-item :key="item.itemCode" style="margin:2px 10px 0 10px">
                                    <el-checkbox v-model="item.status" :label="item.itemName"></el-checkbox>
                                </el-form-item>
                            </template>
                        </el-col>
                    </el-row>
                    <el-row style="display:flex; align-item:center;">
                        <el-col :span="2" style="text-align: right; margin-right: 20px; margin-top:3px">
                            <el-form-item label="其他继承："></el-form-item>                                    
                        </el-col>
                        &emsp;&emsp;&emsp;
                        <el-col :span="22">
                            <template v-for="(item,index) in formData.itemDetails" v-if="item.itemGroup === 'REPLACE' && item.configValue.code === 'ROLE' && (item.itemCode === 'REPLACE_ROLE' || item.itemCode === 'REPLACE_RULE_CODE')">
                                <el-form-item :key="item.itemCode" style="margin:2px 10px 0 10px">
                                    <el-checkbox v-model="item.status" :label="item.itemName"></el-checkbox>
                                </el-form-item>
                            </template>
                            <template v-for="(item,index) in formData.itemDetails" v-if="handleShowCase(item)">
                                <el-form-item :key="item.itemCode" style="margin:2px 10px 0 10px">
                                    <el-checkbox v-model="item.status" :label="item.itemName"></el-checkbox>
                                </el-form-item>
                            </template>
                            <template v-for="(item,index) in formData.itemDetails" v-if="handleShowAmout(item)">
                                <el-form-item :key="item.itemCode" style="margin:2px 10px 0 10px">
                                    <el-checkbox v-model="item.status" :label="item.itemName"></el-checkbox>
                                </el-form-item>
                            </template>
                        </el-col>
                    </el-row>
                    <el-row style="display:flex; align-item:center;">
                        <el-col :span="2" style="text-align: right; margin-right: 20px; margin-top:3px">
                            <el-form-item label="执行动作："></el-form-item>                                    
                        </el-col>
                        &emsp;&emsp;&emsp;
                        <el-col :span="22">
                            <template v-for="(item,index) in formData.itemDetails" v-if="item.itemGroup === 'REPLACE' && item.configValue.code === 'ACTION'">
                                <el-form-item :key="item.itemCode" style="margin:2px 10px 0 10px">
                                    <el-checkbox v-model="item.status" :label="item.itemName"></el-checkbox>
                                </el-form-item>
                            </template>
                        </el-col>
                    </el-row>
                    
                </div>
            </el-card>
        </template>

        <!-- 班表执行项配置 -->
        <el-card v-if="formData.ruleConfigType === 'SCHEDULE'">
            <div slot="header">
                <span>班表执行项配置</span>
            </div>
            <div class="scheduleStyle">
                <template v-for="(item,index) in formData.itemDetails" v-if="item.itemGroup === 'SCHEDULE'">
                    <el-form-item label="班表调整场景：" :key="item.itemCode">
                        <el-radio-group v-model="item.itemCode" @input="handleTiemAbleCheck">
                            <el-radio v-for="item in SCHEDULECONFIG" :label="item.code" :key="item.code">{{item.name}}</el-radio>                        
                        </el-radio-group>
                    </el-form-item>
                    <template v-if="item.itemCode === 'SCHEDULE_OVERTIME_APPLICATION' || item.itemCode === 'SCHEDULE_LEAVE_APPLICATION'">
                        <el-form-item label="加班/休假天数限制：" :rules="{ required: (item.itemCode === 'SCHEDULE_OVERTIME_APPLICATION' || item.itemCode === 'SCHEDULE_LEAVE_APPLICATION') && (item.configValue.max === '' || item.configValue.min === '') ? true : false,message:'必填' }">
                             <number-range v-model="item.configValue" minPlaceholder="最小天数" maxPlaceholder="最大天数"></number-range>
                        </el-form-item>
                    </template>
                </template>
            </div>
        </el-card>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" class="bgf">取消</el-button>
      <el-button v-if="isType !== 'VIEW'" @click="handleDebounce">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import { Form } from "element-ui";
import Component from 'vue-class-component';
import { Layout, Dependencies } from '~/core/decorator';
import { Emit, Prop, Watch } from "vue-property-decorator";
import { 
    CASECONFIG,
    ISSWITCH,
    TYPECONFIG,
    ISSEACONFIG,
    STATUSCONFIG,
    FORMDATAINIT,
    BPMCODECONFIG,
    SCHEDULECONFIG,
    DIMISSIONCONFIG,
    SEATNUMBERCONFIG,
    REGULARCODECONFIG,
    SUBSTITUTIONCONFIG,
    DEFINDEFINITIONCONFIG,
} from '../constant';
import { PersonService } from '~/services/person-service/person-management.service';
import NumberRange from "~/components/common/number-range.vue";
import debounce from 'lodash.debounce';
import clonedeep from 'lodash.clonedeep';
import { PageService } from "~/utils/page.service";
import { State } from "vuex-class";

@Layout('workspace')

@Component({
  components: { NumberRange }
})
export default class ModifyDialogConfig extends Vue {
    @Dependencies(PersonService)
    private PersonService: PersonService;
    @Dependencies(PageService)
    private pageService: PageService;
    @State private userData;

    @Prop() private isType: string; // 弹框的状态 查看/编辑/添加/复制
    @Prop() private selectRow: any; // 表格 row
    @Prop() private allListData: any; // 分类1 & 人员 & 模块
    @Prop() private copySelectRow: any; // 表格 row

    // 接口枚举
    private enumerationData: any = { 
        classifyTwo:[] ,// 分类摘要2数据
        dataTree:[], // 组织机构数据
    }

    private handleApiData: any = {
        selectRuleData:[], // 远程搜索规则码数据
        selectRuleLoading:false,
        roleData:[], // 远程搜索角色数据
        roleLoading:false,
    }

    // 固定枚举
    private CASECONFIG: any = CASECONFIG;// 案件调整枚举
    private ISSWITCH: any = ISSWITCH; // 开启｜关闭 枚举
    private TYPECONFIG: any = TYPECONFIG; // 调整类型枚举
    private ISSEACONFIG: any = ISSEACONFIG;// 座席辅助枚举
    private STATUSCONFIG: any = STATUSCONFIG; // 启用｜通用 枚举
    private FORMDATAINIT: any = FORMDATAINIT; // 初始化model值
    private BPMCODECONFIG: any = BPMCODECONFIG; // 审批流枚举
    private SCHEDULECONFIG: any = SCHEDULECONFIG; //班表枚举
    private DIMISSIONCONFIG: any = DIMISSIONCONFIG; // 班表枚举
    private SEATNUMBERCONFIG: any = SEATNUMBERCONFIG; // 座席号枚举
    private REGULARCODECONFIG: any = REGULARCODECONFIG;// 规则码资源枚举
    private SUBSTITUTIONCONFIG: any = SUBSTITUTIONCONFIG; // 是｜否
    private DEFINDEFINITIONCONFIG: any = DEFINDEFINITIONCONFIG; // 自定义｜预定义枚举

    private rules: any = {
        ruleDescription: { required: true, message: "请输入内容",  trigger: 'blur'},
        ruleName: { required: true, message: "请输入内容",  trigger: 'blur'},
        bpmSecondCategory: { required: true, message: "请选择下拉内容", trigger: 'blur' },
        bpmThirdCategory: { required: true, message: "请选择下拉内容", trigger: 'blur' },
        ruleConfigType: { required: true, message: "请选择下拉内容", trigger: 'blur' },
        bpmCode: { required: true, message: "请选择下拉内容", trigger: 'blur' },
        status: { required: true, message: "请选择下拉内容", trigger: 'blur' },
    };
    
    private formData: any = {
        ruleName: "",
        ruleConfigType: "",
        status: "",
        replaceConfigStatus: "CLOSE",
        bpmCode:"",
        bpmSecondCategory: "",
        bpmThirdCategory: "",
        ruleDescription:"",
        itemDetails: [
            {
                itemCode: "PERSON_INFO_ORG",
                itemName: "组织机构",
                configMode: "predefined",
                itemGroup:'PERSON',
                status: false,
                index:1,
                configValue: {
                    value: null
                },
            },
            {
                itemCode: "PERSON_INFO_TYPE",
                itemName: "人员类型",
                configMode: "predefined",
                itemGroup:'PERSON',
                status: false,
                index:2,
                configValue: {
                    value: null
                },
                
            },
            {
                itemCode: "PERSON_INFO_MODEL",
                itemName: "模块",
                configMode: "predefined",
                itemGroup:'PERSON',
                status: false,
                index:3,
                configValue: {
                    value: null
                },
            },
            {
                itemCode: "PERSON_INFO_ADMIN",
                itemName: "是否管理员",
                itemGroup:'PERSON',
                status: false,
                index:4,
                configMode: "predefined",
                configValue: {
                    value: 'CLOSE'
                },
            },
            {
                itemCode: "PERSON_INFO_ASSIST",
                itemName: "座席辅助类型",
                itemGroup:'PERSON',
                status: false,
                index:5,
                configMode: "predefined",
                configValue: {
                    value: 'NO_ASSIST'
                },
            },
            {
                itemCode: "PERSON_INFO_CASE_SWITCH",
                itemName: "分案开关",
                itemGroup:'PERSON',
                status: false,
                index:6,
                configMode: "predefined",
                configValue: {
                    value: 'CLOSE'
                },
            },
            {
                itemCode: "PERSON_INFO_CASE_COEFFICIENT",
                itemName: "分案系数",
                itemGroup:'PERSON',
                status: false,
                index:7,
                configMode: "predefined",
                configValue: {
                    value: '0'
                },
            },
            {
                itemCode: "PERSON_INFO_ROLE",
                itemName: "角色",
                configMode: "predefined",
                itemGroup:'PERSON',
                status: false,
                index:8,
                configValue: {
                    value: [],
                    operationType: null
                },
            },
            {
                itemCode: "PERSON_INFO_CASE_ADJUST",
                itemName: "案件调整",
                configMode: "predefined",
                itemGroup:'OTHER',
                status: false,
                index:9,
                configValue: {
                    value: null,
                },
                
            },
            {
                itemCode: "PERSON_INFO_RULE_ADJUST",
                itemName: "规则码资源调整",
                configMode: "predefined",
                itemGroup:'OTHER',
                status: false,
                index:10,
                configValue: {
                    value: [],
                    operationType: null,
                },
            },
            {
                itemCode: "PERSON_INFO_AGENT_ADJUST",
                itemName: "座席号调整",
                configMode: "predefined",
                itemGroup:'OTHER',
                status: false,
                index:11,
                configValue: {
                    value: null,
                    operationType: null,
                },
            },
            {
                itemCode: "PERSON_INFO_SCHEDULE_ADJUST",
                itemName: "班表调整",
                configMode: "predefined",
                itemGroup:'OTHER',
                status: false,
                index:12,
                configValue: {
                    value: null,
                },
            },
            {
                itemCode: "PERSON_INFO_MOBILE_ADJUST",
                itemName: "手机账号移除",
                configMode: "predefined",
                itemGroup:'OTHER',
                status: false,
                index:13,
                configValue: {
                    value: null,
                },
            },
            {
                itemCode: "REPLACE_ORG_SWITCH",
                itemName: "组织机构继承",
                itemGroup:'REPLACE',
                status: false,
                index:14,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_PERSON_TYPE_SWITCH",
                itemName: "人员类型继承",
                itemGroup:'REPLACE',
                status: false,
                index:15,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_ADMIN_SWITCH",
                itemName: "管理员继承",
                itemGroup:'REPLACE',
                status: false,
                index:16,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_MODLE_SWITCH",
                itemName: "模块继承",
                itemGroup:'REPLACE',
                status: false,
                index:17,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_CASE_SWITCH",
                itemName: "分案开关继承",
                itemGroup:'REPLACE',
                status: false,
                index:18,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_CASE_PROPORTION",
                itemName: "分案系数继承",
                itemGroup:'REPLACE',
                status: false,
                index:19,
                configValue: {
                    code: 'PERSON',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_ROLE",
                itemName: "角色信息继承",
                itemGroup:'REPLACE',
                status: false,
                index:20,
                configValue: {
                    code: 'ROLE',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_RULE_CODE",
                itemName: "规则码继承",
                itemGroup:'REPLACE',
                status: false,
                index:21,
                configValue: {
                    code: 'ROLE',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_CASE",
                itemName: "案件继承",
                itemGroup:'REPLACE',
                status: false,
                index:22,
                configValue: {
                    code: 'ROLE',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_MONTH_ALLOCATED_AMOUNT",
                itemName: "月度累计金额覆盖",
                itemGroup:'REPLACE',
                status: false,
                index:23,
                configValue: {
                    code: 'ROLE',
                    value: '',
                },
            },
            {
                itemCode: "REPLACE_SCHEDULE_ADJUST",
                itemName: "替补人班表调整",
                configMode: "customize",
                itemGroup:'REPLACE',
                status: false,
                index:24,
                configValue: {
                    code: 'ACTION',
                    value: '',
                },
            },
            {
                itemCode: "",
                itemName: "班表调整场景",
                configMode: "customize",
                itemGroup:'SCHEDULE',
                status: false,
                index: 25,
                configValue: {
                    min: "", 
                    max: ""
                },
            },
        ],
    };

    private defaultProps: object =  {
        children: 'children',
        label: 'deptName',
        value: 'id'
    };

    private handleDebounce = debounce(() => {
        this.handleCommit()
    }, 500);

         // 租户切换
    @Watch('userData.selectTenant.tenantName') 
    private updateTenantName(newMessage) {
        if (!this.userData.selectTenant) return;
        this.hanldeData();
    };
    
    @Emit('close') 
    private close() {
        this.formData = clonedeep(this.FORMDATAINIT);
        const templateForm = this.$refs["form"] as Form;
        templateForm?.resetFields();
        this.enumerationData.classifyTwo = [];
    };
    @Emit('refreshData')
    private refreshData() {}

    private handleSelectChange(val) {
        this.formData.bpmThirdCategory = '';
        this.enumerationData.classifyTwo = [];
        const res = [...this.allListData.classifyOne,...this.allListData.classifySched].find(item => item.code === val);
        if(res) {
            this.handleServiceData(res)
        }
    }

    private async handleServiceData(res) {
        return new Promise((resolve, reject) => {
            this.PersonService
            .constantQuery({ parentParamCode: res.code, paramStatus: 1 })
            .subscribe((res) => {
                if (Array.isArray(res)) {
                    const resData = JSON.stringify(res)
                    .replace(/"paramName":/g, '"name":')
                    .replace(/"paramCode":/g, '"code":')
                    this.enumerationData.classifyTwo = JSON.parse(resData);
                    resolve(this.enumerationData.classifyTwo);
                } else {
                    reject(new Error('接口异常'));
                }
            });
        });
    }

    private hanldeData() {
        this.PersonService
        .getEnableRule({ status:'ENABLED', ruleCategoryList:["TEL","FORECAST","AI"]},{...this.pageService,pageSize:10000})
        .subscribe(res => {
            if (Array.isArray(res?.content)) {
                this.handleApiData.selectRuleLoading = false;
                const resData = JSON.stringify(res.content)
                .replace(/"ruleName":/g, '"name":')
                .replace(/"ruleCode":/g, '"code":');
                this.handleApiData.selectRuleData = JSON.parse(resData);
            }
        });
    }

    private created() {
        this.PersonService
        .queryAllDepartment()
        .subscribe((res) => {
            if (Array.isArray(res)) {
                this.enumerationData.dataTree = this.$common.generateTreeData(res || [], {
                    keyName: "id",
                    parentKeyName: "parentId",
                });
            }
        }); 
        this.PersonService
        .getAllRoles({ roleStatus:'ENABLED' },{...this.pageService,pageSize:10000})
        .subscribe(res => {
            if (Array.isArray(res?.data?.content)) {
                this.handleApiData.roleLoading = false;
                const resData = JSON.stringify(res.data.content)
                .replace(/"roleName":/g, '"name":')
                .replace(/"id":/g, '"code":');
                this.handleApiData.roleData = JSON.parse(resData);
            }
        });
        this.hanldeData();
    }

    // 根据每组code返回数据
    private handleTypeData(params) {
        switch(params) {
            case 'PERSON_INFO_ADMIN':
                return SUBSTITUTIONCONFIG;
            case 'PERSON_INFO_ASSIST':
                return ISSEACONFIG;  
            case 'PERSON_INFO_CASE_ADJUST':
                return CASECONFIG;
            case 'PERSON_INFO_AGENT_ADJUST':
                return SEATNUMBERCONFIG;
            case 'PERSON_INFO_SCHEDULE_ADJUST':
                return DIMISSIONCONFIG;
            case 'PERSON_INFO_CASE_SWITCH':
                return ISSWITCH;
            case 'PERSON_INFO_TYPE':
                return this.allListData.personData;
            case 'PERSON_INFO_MODEL':
                return this.allListData.moduleData;
            case 'PERSON_INFO_ROLE':
                return this.handleApiData.roleData;
            case 'PERSON_INFO_RULE_ADJUST':
                return REGULARCODECONFIG;
        }
        return '';
    }

    private async refresh() {
        if (this.isType === 'ADD' && !this.selectRow) {
            const templateForm = this.$refs["form"] as Form;
            templateForm?.resetFields();
            this.formData = clonedeep(this.FORMDATAINIT);
            
        } else {
            
            const res = [...this.allListData.classifyOne,...this.allListData.classifySched]?.find(item => item.name === this.selectRow.bpmSecondCategory);
            await this.handleServiceData(res);
            const classTwoData = this.enumerationData.classifyTwo.find(item => item.name === this.selectRow.bpmThirdCategory);
            this.formData = { ...this.copySelectRow, bpmSecondCategory:res?.code, bpmThirdCategory:classTwoData?.code };
        }
    }
    
    private handleCommit() {
        const templateForm = this.$refs["form"] as Form;
            templateForm.validate(validate => {
            if (!validate) return;
            if(this.formData.ruleConfigType !== 'SCHEDULE') {
                const filteredData = this.formData.itemDetails?.filter(item => item.itemGroup === 'PERSON' || item.itemGroup === 'OTHER');
                const allTrue = filteredData.some(item => item.status);
                const filterReplace = this.formData.itemDetails?.filter(item => item.itemGroup === 'REPLACE');
                const replaceAllTrue = filterReplace.some(item => item.status);
                if(!allTrue) {
                    this.$message.error('至少选择一条配置项！');
                    return;
                } 
                if(this.formData.replaceConfigStatus !== 'OPEN') {
                    this.handleSubmit();
                } else {
                    replaceAllTrue ? this.handleSubmit() : this.$message.error('替补配置至少选择一条配置项！')
                }
            } else {
                const res = this.formData.itemDetails.find(item => item.itemGroup === 'SCHEDULE');
                if(res.itemCode === 'SCHEDULE_OVERTIME_APPLICATION' || res.itemCode === 'SCHEDULE_LEAVE_APPLICATION') {
                    if(res.configValue.min === "" && res.configValue.max === "") {
                        this.$message.error('请填写时间范围！');
                        return;
                    }
                    if(res.configValue.min.length > 0 && res.configValue.max.length > 0) {
                        if(Number(res.configValue.min) > 0 && Number(res.configValue.max) > 0 && this.handletoFixeld(res.configValue.min) && this.handletoFixeld(res.configValue.max)) {
                            if(Number(res.configValue.min) > Number(res.configValue.max)){
                                this.$message.error('输入数字范围有误');
                            }else {
                                this.handleSubmit();
                            }     
                        } else {
                            this.$message.error('只允许填正浮点数 保留一位数！');
                        }
                    } else {
                         if((Number(res.configValue.min) > 0 || Number(res.configValue.max) > 0) && (this.handletoFixeld(res.configValue.min) || this.handletoFixeld(res.configValue.max))) {
                            this.handleSubmit();
                        } else {
                            this.$message.error('只允许填正浮点数 保留一位数！');
                        }
                    }
                } else {
                    this.handleSubmit();
                }
            }
        });
    }

    private handleSubmit() {
        switch(this.isType) {
            case 'ADD':
                this.PersonService
                .save({ ...this.formData})
                .subscribe((res) => {
                    this.responseCode(res,'新增规则成功!')
                });
                break;
            case 'EDIT':
                this.PersonService
                .update({ ...this.formData, id:this.selectRow.id  })
                .subscribe((res) => {
                    this.responseCode(res,'编辑规则成功!')
                });
                break;
            case 'COPY':
                const newParam = { ...this.formData  };
                delete newParam.id;
                delete newParam.updatedAt;
                this.PersonService
                .save(newParam)
                .subscribe((res) => {
                    this.responseCode(res,'新增规则成功!')
                });
                break;
        }
    }

    private responseCode(res, txt) {
        if (!res) {
            this.$message.success(txt);
            this.close();
            this.refreshData();
        }
    }

    // 切换调整类型重置渲染数据
    private handleChange(e) {
        this.formData.replaceConfigStatus = 'CLOSE';
        this.formData.itemDetails.map(item => {
            item.status = false;
            if(item.itemGroup === 'OTHER') item.configValue.value = '';
            item.configValue.operationType = null;
            // 切换调整类型给排班信息赋默认值
            if( e === 'SCHEDULE' && item.itemGroup === 'SCHEDULE') {
                item.itemCode = "SCHEDULE_SINGLE_SHIFT";
                item.status = true;
                item.configValue.operationType = null;
            }
            if(item.itemCode === 'PERSON_INFO_RULE_ADJUST') item.configValue.value = [];
            item.itemGroup === 'SCHEDULE' || item.itemCode === 'REPLACE_SCHEDULE_ADJUST' ? item.configMode = "customize" : item.configMode = "predefined"; 
            item.itemCode === 'PERSON_INFO_RULE_ADJUST' ? item.configValue.operationType = [] : item.configValue.operationType = '';
        })
    }

    private handleOpenConfig() {
        this.formData.itemDetails.map(item => {
            if(item.configValue.code) item.status = false;
        })
    }

    private handlePersonConfig(item) {
        if(item.configMode === 'customize') {
            item.itemCode === 'PERSON_INFO_RULE_ADJUST' || item.itemCode === 'PERSON_INFO_ROLE' ? item.configValue.value = [] : item.configValue.value = ''; 
            item.configValue.operationType = '';
        } else {
            this.handlePersonCheck(item);
        }
    }

    private handlePersonCheck(item) {
        if(item.status) {
            switch(item.itemCode) {
                case 'PERSON_INFO_CASE_ADJUST':
                    return item.configValue.value = 'NEXT_DAY_AVERAGE';
                case 'PERSON_INFO_RULE_ADJUST':
                    return item.configValue.operationType = 'REMOVE';
                case 'PERSON_INFO_AGENT_ADJUST':
                    return item.configValue.value = 'REMOVE';
                case 'PERSON_INFO_SCHEDULE_ADJUST':
                    return item.configValue.operationType = 'DIMISSION';
                case 'PERSON_INFO_MOBILE_ADJUST':
                    return item.configValue.value = 'CLOSE';
                case 'PERSON_INFO_ADMIN':
                    return item.configValue.value = 'CLOSE';
                case 'PERSON_INFO_ASSIST':
                    return item.configValue.value = 'NO_ASSIST';
                case 'PERSON_INFO_CASE_SWITCH':
                    return item.configValue.value = 'CLOSE';
                case 'PERSON_INFO_CASE_COEFFICIENT':
                    return item.configValue.value = '0';
                case 'PERSON_INFO_ROLE':
                    item.configValue.operationType = 'ADD';
                    item.configValue.value = [];
                    break;

            }
        } else {
            if(item.itemCode === 'PERSON_INFO_RULE_ADJUST') {
                item.configValue.value = [];
                item.configValue.operationType = null;
            }
            if(item.itemCode === 'PERSON_INFO_SCHEDULE_ADJUST') {
                item.configValue.operationType = null;
                item.configValue.value = '';
            }
        }

        return item.configValue.value = '';
    }

    private handleOtherCheck(item) {

        if(item.itemCode === 'PERSON_INFO_RULE_ADJUST' ) {
            if(item.configValue.operationType === 'CUSTOMIZE_ADD') {
                item.configMode = 'customize';
                item.configValue.value = '';
            } else {
                item.configMode = 'predefined';
                item.configValue.value = [];
            }
        }
        if(item.itemCode === 'PERSON_INFO_SCHEDULE_ADJUST' ) {
            if(item.configValue.operationType === 'SCHEDULE') {
                item.configMode = 'customize';
                item.configValue.value = '';
            } else {
                item.configMode = 'predefined';
                item.configValue.value = '';
            }
        }
    }

    // tree结构数据处理成list
    private formatData(treeData){
        const list: any = [];
        for (const node of treeData) {
            // 将列表项添加到列表中
            list.push({ label: node.deptName,value: node.id });
            // 如果节点有子节点，则递归处理子节点
            if (node.children && node.children.length > 0) {
            const childrenList = this.formatData(node.children);
            list.push(...childrenList);
            }
        }
        return list;
    }

    // 选中组织机构内的树关闭下拉并网formdata添加对应id
    private handleNodeClick(node,code){
        this?.$refs?.selectTree?.[0]?.blur();
        code.configValue.value = node.id + '';
    }

    private handleTiemAbleCheck(e) {
        if( e && (e !== 'SCHEDULE_OVERTIME_APPLICATION' || e !== 'SCHEDULE_LEAVE_APPLICATION')) {
            this.formData.itemDetails.map(item => {   
                if(item.itemGroup === 'SCHEDULE' ) {
                    item.configValue.min = ''
                    item.configValue.max = ''
                }  
            })
        }
    }

    private handleShowCase(item,type) {
        let flag = false;
        if(item.itemCode === 'REPLACE_CASE') {
            this.formData.itemDetails.map(el => {
                if(el.itemCode === 'REPLACE_RULE_CODE') {
                    if(el.status) {
                        flag = true
                    } else {
                        flag = false
                        item.status = false
                    }
                }
            })
        }
        return flag;
    }

    private handleShowAmout(item,type) {
        let flag = false;
        if(item.itemCode === 'REPLACE_MONTH_ALLOCATED_AMOUNT') {
            this.formData.itemDetails.map(el => {
                if(el.itemCode === 'REPLACE_CASE') {
                    if(el.status) {
                        flag = true
                    } else {
                        flag = false
                        item.status = false
                    }
                }
                if(el.itemCode === 'REPLACE_RULE_CODE') {
                    if(!el.status) flag = false;
                }
            })
        }
        return flag;
    }

    //正则匹配1位浮点数
    private handletoFixeld(val) {
        const reg = /^\d+(\.\d{1})?$/;
        return reg.test(val);
    }

    private handleClear(val) {
         this?.$refs?.treeSelect?.[0]?.setCurrentKey(null);
    }

    private handleTooltips = (item) => {
        const result: any[] = [];
        if(item.configValue.value && item.configValue.value.length && ((this.handleApiData.roleData && this.handleApiData.roleData.length) || (this.handleApiData.selectRuleData && this.handleApiData.selectRuleData.length))) {
           if(item.itemCode === 'PERSON_INFO_ROLE') {
                item.configValue.value?.forEach(item => {
                    this.handleApiData.roleData?.forEach(v => {
                        if (v.code === item) {
                            return result.push(v.name)
                        }
                    })
                })
            } 
            if(item.itemCode === 'PERSON_INFO_RULE_ADJUST') {
                item.configValue.value?.forEach(item => {
                    this.handleApiData.selectRuleData?.forEach(v => {
                        if (v.code === item) {
                            return result.push(v.name)
                        }
                    })
                })
            } 
        }
        return result?.join(',');
    }
}
</script>

<style lang="less">
.box-card {
    margin: 20px 0;
}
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
.scheduleStyle {
    .el-form-item__label {
        width:150px !important;
    }
}
.main-select-el-tree .el-tree-node .is-current > .el-tree-node__content {
    font-weight: bold; color: #007FFF;
}
.main-select-el-tree .el-tree-node.is-current > .el-tree-node__content {
    font-weight: bold; color: #000000;
}
</style>
