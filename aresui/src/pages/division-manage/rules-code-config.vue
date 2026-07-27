<!-- 规则码配置 -->
<template>
  <section class="page rules-code-config">
    <data-form :model="rulesModel" @onSearch="refreshData" :page="pageService" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="规则代码" prop="ruleCode">
          <el-select
            class="myselect"
            @remove-tag="onComplexInpClear('ruleCode')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="batchValue.ruleCodeValue"
            v-if="batchValue.ruleCodeValue && batchValue.ruleCodeValue.length"
          ></el-select>
          <el-input v-else v-model.trim="rulesModel.ruleCode">
            <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="规则名称：" prop="ruleName">
          <el-select
            class="myselect"
            @remove-tag="onComplexInpClear('ruleName')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="batchValue.ruleNameValue"
            v-if="batchValue.ruleNameValue && batchValue.ruleNameValue.length"
          ></el-select>
          <el-input v-else v-model.trim="rulesModel.ruleName">
            <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog(false)"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option label="启用" value="ENABLED"></el-option>
            <el-option label="停用" value="DISABLED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="作业方式：" prop="ruleCategory">
          <el-select v-model="rulesModel.ruleCategory" clearable>
            <el-option
              v-for="item in ruleCategoryOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code">
            </el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box
     :data="dataSet"
     :page="pageService"
     @onPageChange="refreshData"
     :rowKey="'id'"
     hiddenIndex
     @update:selectionList="handleSelectionChange"
     :selectionList.sync="multipleSelection"
     ref="tables">
      <template slot="buttons">
        <el-button @click="addRulesCode" v-auth="2508001">新增</el-button>
        <el-button @click="addRulesCode" v-auth="25081">新增</el-button>
      </template>
      <template slot="buttons">
        <el-button @click="copyAndEdit" v-auth="25156001007">复制并编辑</el-button>
      </template>
      <template slot="buttons">
        <el-button @click="ruleCodeSome" v-auth="25156001008" v-if="!userData.isMediationTenant">规则码批量配置</el-button>
      </template>
      <template slot="buttons">
        <el-button @click="dialog.uploadFlag = true" v-auth="25156001009" v-if="!userData.isMediationTenant">资源批量配置</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="规则代码" prop="ruleCode" show-overflow-tooltip></el-table-column>
        <el-table-column label="规则名称" prop="ruleName" show-overflow-tooltip></el-table-column>
        <el-table-column label="作业方式" prop="ruleCategory" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{getRuleCategoryName(scope.row.ruleCategory)}}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status" show-overflow-tooltip>
          <template slot-scope="scope">
            <span>{{scope.row.status === 'ENABLED' ? '启用' : '停用'}}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作人" prop="updatedRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="edit(scope.row)" v-auth="2508002">编辑</el-button>
            <el v-auth="2508003">
              <el-button v-show="scope.row.ruleCategory !== 'OUTER'" type="text" size="mini" @click="configResource(scope.row)">配置资源</el-button>
            </el>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增/编辑规则码弹框 -->
    <el-dialog
      :visible.sync="isVisibleAddEdit"
      :title="editDialogTitle"
      @close="closeDialog('edit')"
      :center="true"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form :model="editRulesCodeInfo" v-if="isVisibleAddEdit" :rules="editRules" label-width="140px" size="small" ref="edit">
        <el-form-item label="规则代码" prop="ruleCode">
          <el-input v-model="editRulesCodeInfo.ruleCode" maxlength="100" style="width: 200px;" :disabled="editDialogTitle === '编辑规则码' ? true : false"></el-input>
        </el-form-item>
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model.trim="editRulesCodeInfo.ruleName" maxlength="100" style="width: 200px;"></el-input>
        </el-form-item>
        <el-form-item label="作业方式" prop="ruleCategory">
          <el-select v-model="editRulesCodeInfo.ruleCategory" style="width: 200px;"  @change="changeRuleCategory">
            <el-option
              v-for="item in ruleCategoryOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="案件分配模式" prop="codeDistributeType" v-if="editRulesCodeInfo.ruleCategory === 'TEL' || userData.isMediationTenant">
          <el-select v-model="editRulesCodeInfo.codeDistributeType" @change="changeCodeDistributeType" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="算法预分配" value="PRE_ALGORITHM_DISTRIBUTE"></el-option>
            <el-option label="智能推荐池" value="SMART_RECOMMEND" v-if="!userData.isMediationTenant"></el-option>
            <el-option label="模型预分配" value="OFF_LINE_MODEL" v-if="!userData.isMediationTenant"></el-option>
          </el-select>
          <span v-if="editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND'">
            <el-input v-model="editRulesCodeInfo.codeDistributeParam.saveLimit" style="width: 100px !important; margin-right: 10px;" placeholder="收藏上限" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
            <el-input v-model="editRulesCodeInfo.codeDistributeParam.saveDays" style="width: 100px !important; margin-right: 10px;" placeholder="收藏天数" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
            <el-input v-model="editRulesCodeInfo.codeDistributeParam.recommendNum" style="width: 100px !important; margin-right: 10px;" placeholder="推荐次数" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number"></el-input>
          </span>
        </el-form-item>
        <el-form-item label="留存天数" prop="lockEndDate" v-if="editRulesCodeInfo.ruleCategory === 'TEL' || editRulesCodeInfo.ruleCategory === 'FORECAST' || editRulesCodeInfo.ruleCategory === 'AI' || userData.isMediationTenant">
          <el-select v-model="editRulesCodeInfo.lockEndDate" @change="changeLockEndData" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="自然月固定N号" value="DAY_OF_MONTH"></el-option>
            <el-option label="设置逾期天数" value="OVERDUE_DAYS" v-if="!userData.isMediationTenant"></el-option>
            <el-option label="固定N天" value="N_DAY"></el-option>
          </el-select>
          <el-select v-show="editRulesCodeInfo.lockEndDate === 'DAY_OF_MONTH'" @change="changeMonth" v-model="editRulesCodeInfo.expireMonth" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="本月" :value="1"></el-option>
            <el-option label="下月" :value="2"></el-option>
            <el-option label="下下月" :value="3"></el-option>
          </el-select>
          <el-input v-show="editRulesCodeInfo.lockEndDate" v-model="editRulesCodeInfo.expireDay" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number" style="width: 150px !important;"></el-input>
        </el-form-item>
        <el-form-item label="分配上限" prop="aiTransferManualLimit" v-if="editRulesCodeInfo.ruleCategory === 'AI'">
          <el-input type="number" v-model="editRulesCodeInfo.aiTransferManualLimit" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" maxlength="100" style="width: 200px;"></el-input>
        </el-form-item>
        <el-form-item label="供应商" prop="aiSupplierCode" v-if="editRulesCodeInfo.ruleCategory === 'AI'">
          <el-select v-model="editRulesCodeInfo.aiSupplierCode" style="width: 200px;">
            <el-option v-for="item in aiSupplierList" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <div>
          <el-form-item label="资源填充方式" v-if="editRulesCodeInfo.ruleCategory === 'TEL' && ['SMART_RECOMMEND', 'OFF_LINE_MODEL'].includes(editRulesCodeInfo.codeDistributeType)" key="noValid">
            <el-select v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 240px; margin-right: 10px;">
              <el-option
                v-for="item in distributionModeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item
            label="资源填充方式"
            prop="distributionMode"
            v-if="(editRulesCodeInfo.ruleCategory === 'TEL' && editRulesCodeInfo.codeDistributeType === 'PRE_ALGORITHM_DISTRIBUTE') || editRulesCodeInfo.ruleCategory === 'FORECAST'"
            key="valid"
          >
            <el-select v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 240px; margin-right: 10px;">
              <el-option
                v-for="item in distributionModeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="金额维度" prop="amountType" v-if="(editRulesCodeInfo.ruleCategory === 'TEL' || editRulesCodeInfo.ruleCategory === 'FORECAST') && isMonetaryDimension.includes(editRulesCodeInfo.distributionMode)">
          <el-radio v-for="(v, i) in sumDimensionality" :key="i" v-model="editRulesCodeInfo.amountType" :label="v.value">{{v.label}}</el-radio>
        </el-form-item>
        <el-form-item label="注水线维度" prop="injectionType" v-if="(editRulesCodeInfo.ruleCategory === 'TEL' || editRulesCodeInfo.ruleCategory === 'FORECAST') && editRulesCodeInfo.distributionMode === 'INJECTION_ALGORITHM'">
          <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_OVERDUE_AMOUNT">逾期总金额</el-radio>
          <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_UNPAID_AMOUNT">欠款总金额</el-radio>
          <el-radio v-model="editRulesCodeInfo.injectionType" label="TOTAL_UNPAID_PRINCIPAL">欠款总本金</el-radio>
        </el-form-item>
        <el-form-item
          v-if="editRulesCodeInfo.ruleCategory === 'FORECAST' || (editRulesCodeInfo.ruleCategory === 'TEL' && editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND')"
          label="承诺还款留存天数"
          prop="ptpRetainedDays"
        >
          <el-input
            v-model.number="editRulesCodeInfo.ptpRetainedDays"
            oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null"
            style="width: 200px;"
            autocomplete="off">
          </el-input>
        </el-form-item>
        <el-form-item label="催收资源清空日期" prop="emptyTheDate" v-if="editRulesCodeInfo.ruleCategory === 'TEL'">
          <el-select v-model="editRulesCodeInfo.emptyType" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;" @change="changeEmptyType">
            <el-option label="固定日期" value="DAY_OF_FIXED"></el-option>
            <el-option label="自然月固定N号" value="N_DAY"></el-option>
          </el-select>
          <el-date-picker v-if="editRulesCodeInfo.emptyType === 'DAY_OF_FIXED'" v-model="editRulesCodeInfo.emptyTheDate" value-format="yyyy-MM-dd" :picker-options="$common.datePickDisabledDate(1)" type="date" placeholder="选择日期" style="width: 200px !important;"></el-date-picker>
          <el-input v-if="editRulesCodeInfo.emptyType === 'N_DAY'" v-model="editRulesCodeInfo.dateNumber" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" type="number" style="width: 150px !important;"></el-input>
          <el-checkbox
            v-model="editRulesCodeInfo.middleMonthClear"
            style="margin-left: 10px;"
            v-if="(editRulesCodeInfo.emptyType === 'DAY_OF_FIXED' && editRulesCodeInfo.emptyTheDate)
            || (editRulesCodeInfo.emptyType === 'N_DAY' && editRulesCodeInfo.dateNumber)"
          >
            清空月度累计分案金额
          </el-checkbox>
        </el-form-item>
        <el-form-item label="委外方式" prop="outSourceWay" v-if="editRulesCodeInfo.ruleCategory === 'OUTER'">
          <el-radio v-model="editRulesCodeInfo.outSourceWay" label="MANUAL">手动委外</el-radio>
          <el-radio v-model="editRulesCodeInfo.outSourceWay" label="AUTOMATIC">自动委外</el-radio>
        </el-form-item>
        <el-row>
          <el-form-item
          label="资源填充方式"
          prop="distributionMode"
          v-if="editRulesCodeInfo.outSourceWay === 'AUTOMATIC'"
          :rules="[{ required: true, message: '请输入资源填充方式', trigger: 'change' }]"
          >
          <el-col :span="8">
            <el-radio v-model="editRulesCodeInfo.distributionMode"
              label="NUM_AVG_SLICING_ALGORITHM_OUT">
              户数均分（切片算法）
            </el-radio>
          </el-col>
          <el-col :span="16">
            <el-col :span="8">
              <el-radio v-model="editRulesCodeInfo.distributionMode"
                label="BALANCE_FACTOR_AVG_OUT">
                平衡系数算法
              </el-radio>
            </el-col>
            <el-col :span="8">
              <el-form-item
              label=" "
              prop="balanceFactor"
              label-width=“20px”
              style="margin-bottom: 0;"
              v-if="editRulesCodeInfo.distributionMode === 'BALANCE_FACTOR_AVG_OUT'"
              :rules="[
                { required: true, message: '请输入平衡系数算法', trigger: 'change' },
                { pattern: /^([1-9]\d*(\.\d*[1-9][0-9])?)|(0\.\d*[1-9][0-9])|(0\.\d*[1-9])$/, message: '请输入大于0的数' }
                ]"
            >
              <el-input style="width: 60px;" v-model="editRulesCodeInfo.balanceFactor" />
              </el-form-item>
            </el-col>
          </el-col>
          </el-form-item>
        </el-row>
        <el-form-item
          label="资源填充方式"
          prop="distributionMode"
          v-if="userData.isMediationTenant"
          :rules="[{ required: true, message: '请输入资源填充方式', trigger: 'change' }]"
          >
          <el-select v-model="editRulesCodeInfo.distributionMode" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="户数均分" value="NUM_AVG_NOSTOCK_RANDOM_SNAKE"></el-option>
            <el-option label="户数均分（切片算法不考虑存量）" value="NUMBER_AVERAGE_SLICE_NO_STOCK"></el-option>
          </el-select>
          </el-form-item>
        <el-form-item label="规避算法" model="avoidType" prop="avoidType" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'">
          <el-radio  v-model="editRulesCodeInfo.avoidType" label="NOT">不规避</el-radio>
          <el-radio  v-model="editRulesCodeInfo.avoidType" label="AVOID_PRE">规避前手</el-radio>
        </el-form-item>
        <el-form-item label="金额维度" model="amountType" prop="amountType" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'">
          <el-radio v-model="editRulesCodeInfo.amountType" label="OVERDUE_AMOUNT">逾期总金额</el-radio>
          <el-radio v-model="editRulesCodeInfo.amountType" label="TOTAL_AMOUNT">欠款总金额</el-radio>
        </el-form-item>
        <el-form-item label="金额维度" model="amountType" prop="amountType" v-if="userData.isMediationTenant">
          <el-radio v-model="editRulesCodeInfo.amountType" label="MEDIATION_APPLY_AMOUNT">申请调解金额</el-radio>
        </el-form-item>
        <el-form-item label="资源比例" model="resourceType" prop="resourceType" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'">
          <el-radio v-model="editRulesCodeInfo.resourceType" checkbox label="DEPARTMENT">根据配置资源<el-button class="prompt" type="text" @click="prompts">?</el-button></el-radio>
          <el-radio v-model="editRulesCodeInfo.resourceType" :checkbox="editRulesCodeInfo.resourceType==='CONFIG_BY_MANUAL'" label="CONFIG_BY_MANUAL">手动录入比例</el-radio>
        </el-form-item>
        <!-- <el-form-item label="委外机构" prop="institutions" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'"> -->
          <el-form-item label="批次手别" prop="handLevel" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'">
            <el-select v-model="editRulesCodeInfo.handLevel" @change="changeHandLevel" clearable>
              <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
            <data-box :data="outSourceAllotModels">
              <template slot="columns">
                <el-table-column label="外包公司" prop="companyId" show-overflow-tooltip>
                  <template slot-scope="scope">
                    <el-input v-if="scope.$index === outSourceAllotModels.length - 1" @focus="focusIpt"></el-input>
                    <span v-else>{{scope.row.companyName}}</span>
                  </template>
                </el-table-column>
                <el-table-column label="组织机构" prop="companyName" width="400px">
                  <template slot-scope="scope">
                    <!-- <el-select v-model="outSourceAllotModels[scope.$index].deptId" width="400px" @clear="test(scope.$index)" @change="(value) => resourcelist(value, scope.$index)" clearable> -->
                    <template v-if="scope.$index === outSourceAllotModels.length - 1">
                      <el-input value=""></el-input>
                    </template>
                    <template v-else>
                      <el-select v-model="outSourceAllotModels[scope.$index].deptName" width="400px" @clear="test(scope.$index)" clearable>
                        <el-option v-for="(item) in outSourceAllotModels[scope.$index].departments" @click.native="resourcelist(value, scope.$index, item)" :key="item.deptId" :label="item.deptName" :value="item.deptId">
                        {{item.deptName}}
                        </el-option>
                      </el-select>
                    </template>
                  </template>
                </el-table-column>
                <el-table-column :data="percentValuedata" label="比例" prop="percentValue" show-overflow-tooltip width="100">
                  <!-- oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/^([0-9]\d{0,2}|100)(\.\d{1})?$/,'');if(value>100)value=100;if(value<0)value=null"  -->
                  <template slot-scope="scope">
                    <el-input v-if="scope.$index === outSourceAllotModels.length - 1"
                      type="text"
                      @input="(e) => resourModels(e, scope.$index)"
                      :controls="false"
                      size="mini"
                      style="width: 60px; margin: 5px 5px 5px 0;"></el-input>
                    <el-input
                      v-else
                      :disabled="editRulesCodeInfo.resourceType === 'DEPARTMENT'"
                      type="text"
                      @input="(e) => resourModels(e, scope.$index)"
                      v-model="outSourceAllotModels[scope.$index].percentValue"
                      :controls="false"
                      size="mini"
                      style="width: 60px; margin: 5px 5px 5px 0;"
                    >
                  </el-input>
                    <span>%</span>
                  </template>
                </el-table-column>
                <el-table-column label="操作">
                  <template slot-scope="scope">
                    <el-button type="text" @click="delRow(scope.$index)" v-show="scope.$index !== outSourceAllotModels.length - 1">删除</el-button>
                  </template>
                </el-table-column>
              </template>
            </data-box>
          </el-form-item>
        <!-- </el-form-item> -->
        <el-form-item label="差值范围" prop="gapLimit" v-if="editRulesCodeInfo.outSourceWay==='AUTOMATIC'">
          <el-input v-model.trim="editRulesCodeInfo.gapLimit" type="text" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value>100)value=100;if(value<1)value=null" maxlength="100" max="3" min="1" style="width: 100px;"></el-input><text>以下</text>
        </el-form-item>
        <!-- {{editRulesCodeInfo.deptId}}  -->
        <el-form-item label="委外到期日" prop="lockEndDateOuter" v-if="editRulesCodeInfo.outSourceWay === 'AUTOMATIC' && editRulesCodeInfo.ruleCategory === 'OUTER'">
          <el-select v-model="editRulesCodeInfo.lockEndDate" @change="changeLockEndData" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="固定N天" value="N_DAY"></el-option>
            <el-option label="自然月固定N号" value="DAY_OF_MONTH"></el-option>
          </el-select>
          <el-select v-show="editRulesCodeInfo.lockEndDate === 'DAY_OF_MONTH'" @change="changeMonth" v-model="editRulesCodeInfo.expireMonth" placeholder="请选择" clearable style="width: 150px; margin-right: 10px;">
            <el-option label="本月" :value="1"></el-option>
            <el-option label="下月" :value="2"></el-option>
          </el-select>
          <el-input v-show="editRulesCodeInfo.lockEndDate" oninput="if(!/^[0-9]+$/.test(value)) value=value.replace(/\D/g,'');if(value<1)value=null" v-model="editRulesCodeInfo.expireDay" type="number" style="width: 150px;"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="editRulesCodeInfo.status" size="small" style="width: 200px;">
            <el-option label="启用" value="ENABLED"></el-option>
            <el-option label="停用" value="DISABLED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="ruleRemark">
          <el-input
            v-model.trim="editRulesCodeInfo.ruleRemark"
            :rows="5"
            type="textarea"
            maxlength="500"
            show-word-limit
            size="small"
            style="width: 470px;"
          ></el-input>
        </el-form-item>
      </el-form>
      <span v-if="editRulesCodeInfo.ruleCategory === 'TEL' && editRulesCodeInfo.codeDistributeType === 'SMART_RECOMMEND'" style="color:red;">
        提示：智能推荐池模式下，未选择任何资源填充方式时，系统将不再对该模式下的案件进行自动案件的下发，请配置时注意！
      </span>
      <span v-if="editRulesCodeInfo.ruleCategory === 'TEL' && editRulesCodeInfo.codeDistributeType === 'OFF_LINE_MODEL'" style="color:red;">
        提示：模型预分配模式下，未选择任何资源填充方式时，系统将不再对该模式下的案件进行兜底自动下发，请配置时注意！
      </span>
      <span slot="footer" class="dialog-footer">
        <el-button class="bgf" @click="isVisibleAddEdit = false" size="small">取 消</el-button>
        <el-button @click="saveRulesCode" size="small">保 存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="外包公司选择" :center="true" :visible.sync="companySelectFlag" @close="closeCompany" width="700px"
      :close-on-click-modal="false" :close-on-press-escape="false" append-to-body>
      <data-form :model="companyModel" @onSearch="source" :page="pageService">
        <template slot="inputs">
          <el-form-item label="公司名称：" prop="companyName">
            <el-input v-model="companyModel.companyName"></el-input>
          </el-form-item>
          <el-form-item label="公司代码：" prop="companyCode">
            <el-input v-model="companyModel.companyCode"></el-input>
          </el-form-item>
        </template>
      </data-form>
      <data-box :data="companyList" rowKey="id" :selectionList.sync="selectionList" @onPageChange="source" :page="pageService" hiddenIndex>
        <template slot="columns">
          <el-table-column label="公司名称" prop="companyName"></el-table-column>
          <el-table-column label="公司代码" prop="companyCode"></el-table-column>
          <el-table-column label="开始作业日期" prop="startWork"></el-table-column>
        </template>
      </data-box>
      <div class="confirm-button">
      <el-button @click="closeCompany" class="bgf" size="small">取 消</el-button>
      <el-button @click="submitComapny" size="small">确 定</el-button>
    </div>
    </el-dialog>

    <!-- 资源配置弹框 -->
    <el-dialog :visible.sync="isVisibleConfig" title="资源配置" @close="closeDialog('configResource')" width="1000px" :center="true" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body>
      <el-form :model="configResourceInfo" :rules="configRules" label-width="120px" size="small" ref="configResource">
        <div style="display: flex;">
          <el-form-item label="规则代码" prop="ruleCode">
            <el-input v-model="configResourceInfo.ruleCode" style="width: 200px;" disabled></el-input>
          </el-form-item>
          <el-form-item label="作业方式" prop="ruleCategoryText">
            <el-input v-model="configResourceInfo.ruleCategoryText" style="width: 200px;" disabled></el-input>
          </el-form-item>
        </div>
        <el-form-item label="已勾选资源数量" prop="checkedNum">
          <el-input v-model="configResourceInfo.checkedNum" style="width: 200px;" disabled></el-input>
        </el-form-item>
        <collection-resource-select
          v-if="isVisibleConfig"
          :ruleId="ruleId"
          :loading="btnLoading"
          @changeSelectList="list => configResourceInfo.checkedNum = list.length"
          :departmentData="departmentData"
          :expandDefault="expandDefault"
          @close="isVisibleConfig = false"
          @commit="saveConfig"
          :selected="selectAgent">
        </collection-resource-select>
      </el-form>
    </el-dialog>
    <!-- 规则码批量配置 -->
    <el-dialog
      title="规则码批量配置"
      :center="true"
      :visible.sync="dialog.ruleCodeSomeFlag"
      width="750px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <rules-code-some
        v-if="dialog.ruleCodeSomeFlag"
        :refreshData="refreshData"
        :multipleSelection="multipleSelection"
        :ruleCodeSomeFlagClose="()=>{dialog.ruleCodeSomeFlag=false}"
      />
    </el-dialog>
    <!-- 资源批量配置 -->
    <el-dialog title="资源批量配置" :center="true" :visible.sync="dialog.uploadFlag" width="700px" :close-on-click-modal="false" :close-on-press-escape="false">
      <rules-code-upload :refreshData="refreshData" type="uploadAllocation" @success="refreshData" @close="dialog.uploadFlag = false" v-if="dialog.uploadFlag" ref="upload-dom"></rules-code-upload>
    </el-dialog>
    <!-- 规则代码、名称批量输入 -->
    <el-dialog
      :title="batchValue.title"
      :center="true"
      :visible.sync="dialog.batchEnter"
      width="500px"
      @close="batchValue.value=undefined,countLimit=false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.batchEnter">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="batchValue.value" @input="countLimit=false"></el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{this.batchValue.value.split('\n') ? this.batchValue.value.split('\n').length : ''}}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button @click="dialog.batchEnter=false, batchValue.value=undefined,countLimit=false" class="bgf">取消</el-button>
          <el-button @click="batchValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
    <el-dialog
      :visible.sync="dialog.noMatch"
      width="500px"
      @close="dialog.noMatch = false"
    >
      <span>{{ noMatchRule }}等未匹配到数据！</span>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="dialog.noMatch = false">确 定</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import BigNumber from "bignumber.js";
import AddAgent from "~/components/queue-manage/add-agent.vue";
import { Watch } from "vue-property-decorator";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { Tree } from "element-ui";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { DepartmentService } from "~/services/management-service/department.service";
import CollectionResourceSelect from "~/components/queue-manage/collection-resource-select.vue";
import CollectionResource from "~/components/queue-manage/collection-resource.vue";
import RulesCodeUpload from "~/pages/division-manage/rules-code-upload.vue";
import RulesCodeSome from "~/pages/division-manage/rules-code-some.vue";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";
import {OutsourceCaseService} from "~/services/outsource-service/outsource-case.service";
import { State } from "vuex-class";
import { sumDimensionality } from '~/utils/options';
import { DISTRIBUTION_TYPE } from "~/config/enum.config";

interface IOption {
  label: string;
  value: string;
};

export const ORDINARY_MODE_OPTIONS: IOption[] = [{
  value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
  label: '户数均分（不考虑存量）'
}, {
  value: 'NUMBER_AVERAGE_SLICING_ALGORITHM',
  label: '户数均分（切片算法）'
}, {
  value: 'NUMBER_AVERAGE_SLICE_NO_STOCK',
  label: '户数均分（切片算法不考虑存量）'
}];

export const DISTRIBUTION_MODE_OPTIONS: IOption[] = [{
  value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
  label: '户数均分（不考虑存量）'
}, {
  value: 'NUMBER_AVERAGE',
  label: '户数均分'
}, {
  value: 'NUMBER_AVERAGE_SLICING_ALGORITHM',
  label: '户数均分（切片算法）'
}, {
  value: 'NUM_AVG_SLICING_ALGORITHM_V2',
  label: '户数均分（切片算法）V2'
}, {
  value: 'NUMBER_AVERAGE_SLICE_NO_STOCK',
  label: '户数均分（切片算法不考虑存量）'
}, {
  value: 'NUMBER_WATER',
  label: '金额注水'
}, {
  value: 'INJECTION_ALGORITHM',
  label: '注水线算法'
}, {
  value: 'CASE_HANDLE',
  label: '人案匹配（考虑存量）'
}, {
  value: 'CASE_HANDLE_NO_STOCK',
  label: '人案匹配（不考虑存量）'
}];
export const MEDIATION_DISTRIBUTION_MODE_OPTIONS: IOption[] = [{
  value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
  label: '户数均分'
}];

export const NO_SMART_RECOMMEND_OPTIONS: IOption[] = [{
  value: 'NUM_AVG_NOSTOCK_RANDOM_SNAKE',
  label: '户数均分（不考虑存量）'
}, {
  value: 'NUMBER_AVERAGE',
  label: '户数均分'
}, {
  value: 'NUMBER_AVERAGE_SLICING_ALGORITHM',
  label: '户数均分（切片算法）'
}, {
  value: 'NUM_AVG_SLICING_ALGORITHM_V2',
  label: '户数均分（切片算法）V2'
}, {
  value: 'NUMBER_AVERAGE_SLICE_NO_STOCK',
  label: '户数均分（切片算法不考虑存量）'
}, {
  value: 'NUMBER_WATER',
  label: '金额注水'
}, {
  value: 'INJECTION_ALGORITHM',
  label: '注水线算法'
}, {
  value: 'NUMBER_WATER_RANDOM',
  label: '户数注水'
},{
  value: 'NUMBER_WATER_RANDOM_DEPT',
  label: '户数注水（机构切片算法）'
}];

@Auth(2508)
@Layout("workspace")
@Component({
  components: {
    AddAgent,
    CollectionResourceSelect,
    CollectionResource,
    RulesCodeUpload,
    RulesCodeSome
  }
})
export default class RulesCodeConfig extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @State private userData

  private isMonetaryDimension = ['NUMBER_AVERAGE', 'NUM_AVG_SLICING_ALGORITHM_V2', 'NUM_AVG_NOSTOCK_RANDOM_SNAKE'];
  private sumDimensionality = sumDimensionality;
  private aiSupplierList: any = [];
  private companyModel: any = {
    companyName: "",
    companyCode: ""
  };
  private rulesModel:any = {
    ruleCode: '',
    ruleCodes: [],
    ruleName: '',
    ruleNames: [],
    ruleCategory: '',
    status: '',
    gapLimit: '',
    percentValue:''
  };
  private dialog: any = {
    uploadFlag: false,
    ruleCodeSomeFlag: false,
    batchEnter: false,
    noMatch: false
  };
  private outSourceAllotModels: any = [];
  private outSourceAllotModelsDepts: any = [];
  private percentValuedata: any = [];

  private selectionList = [];
  private avoidType = ['NOT'];
  private amountType = ['OVERDUE_AMOUNT'];
  private resourceType = ['DEPARTMENT'];
  private handLevelList = [];
  private dataSet: any[] = [];
  private aiSupplier: any[] = [];
  private handList:any = [];
  private ruleCategoryOptions: any[] = [];
  private isVisibleAddEdit = false;
  private btnLoading: boolean = false;
  private editDialogTitle = '';
  private editRulesCodeInfo: any = {
    balanceFactor: '',
    totalPages:'',
    ruleCode: '',
    expireDay: '',
    ruleName: '',
    gapLimit: '',
    ruleCategory: '',
    aiSupplierCode: '',
    aiTransferManualLimit: '',
    lockEndDate: '',
    lockEndDateOuter: '',
    entrustEndDate: '',
    outSourceWay: '',
    avoidType:'',
    amountType:'',
    resourceType:'',
    proportion:'',
    handLevel: '',
    outCompanyId: '',
    deptId: '',
    companyId:'',
    percentValue:[],
    expireMonth: '',
    status: 'DISABLED',
    ruleRemark: '',
    distributionMode: '',
    injectionType: undefined,
    emptyType: undefined,
    emptyTheDate: undefined,
    dateNumber: undefined,
    ptpRetainedDays: '',
    middleMonthClear: false,
    codeDistributeType: 'PRE_ALGORITHM_DISTRIBUTE',
    codeDistributeParam: {
      saveLimit: '',
      saveDays: '',
      recommendNum: '',
    }
  };
  private mediationDefaultEditRulesCodeInfo: any = {
    status: "ENABLED",
    codeDistributeType: ""
  }
  private editRules: any = {
    ruleCode: [
      { required: true, message: '请输入规则码', trigger: 'blur' },
      { validator: this.$validator.ruleCode }
    ],
    ruleName: [
      { required: true, message: '请输入规则名称', trigger: 'blur' }
    ],
    avoidType: [
      { required: true, message: '规避算法', trigger: 'blur' }
    ],
    amountType: [
      { required: true, message: '请选择金额维度', trigger: 'blur' }
    ],
    institutions: [
      { required: true, message: '委外机构', trigger: 'blur' }
    ],
    resourceType: [
      { required: true, message: '资源比例', trigger: 'blur'}
    ],
    ruleCategory: [
      { required: true, message: '请选择作业方式', trigger: 'change' }
    ],
    aiSupplierCode: [
      { required: true, message: '请选择供应商', trigger: 'change' }
    ],
    handLevel: [
      { required: true, message: '请选择批次手别', trigger: 'change' }
    ],
    outCompanyId: [
      { required: true, message: '请选择公司', trigger: 'change' }
    ],
    status: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ],
    lockEndDate: [
      { required: true, message: '请选择留存天数', trigger: 'change' },
      { validator: this.validatorSaveDay }
    ],
    lockEndDateOuter: [
      { required: true, message: '请选择委外到期日', trigger: 'change' },
      { validator: this.validatorSaveDay }
    ],
    ptpRetainedDays: [
      { type: 'number', message: '承诺还款留存天数只允许填入大于0的整数', trigger: 'change' },
      { required: true, message: '承诺还款留存天数只允许填入大于0的整数' },
      { validator: this.validatorPtpRetainedDays, trigger: 'change' }
    ],
    injectionType: [
      { required: true, message: '请选择注水线维度', trigger: 'change' }
    ],
    codeDistributeType: [
      { required: true, message: '请设置案件分配模式', trigger: 'change' },
      { validator: this.validatorCodeDistributeType }
    ],
    // outSourceWay: [
    //   { required: true, message: '请选择委外方式', trigger: 'change' }
    // ],
    // distributionMode: [
    //   { required: true, message: '请选择资源填充方式', trigger: 'change' }
    // ]
  };
  private companySelectFlag = false;
  private companyList: any = [];
  private isVisibleConfig = false;
  private configResourceInfo: any = {
    ruleCode: '',
    ruleCategory: '',
    checkedNum: 0
  };
  private configRules = {
    ruleCode: [{ required: true }],
    ruleCategoryText: [{ required: true }],
    checkedNum: [{ required: true }]
  };
  private departmentData: any = [];
  private allotModel: any = {
    handLevel: "",
    manualFlag: "",
    entrustEndDate: "",
    isPrior: true
  };
  private expandDefault = [];
  private terrProps = {
    children: 'children',
    label: 'deptName'
  };
  private filterText = '';
  private editId:any = '';
  private handleSet:any = [];
  private ruleId = '';
  private selectAgent: any[] = [];
  private multipleSelection: any[] = [];
  private countLimit: boolean = false;
  private batchValue: any = {
    value: '',
    type: '',
    code: ''
  };
  private noMatchRule: string = ''
  private valListTemp: any[] = []
  private distributionModeOptions = NO_SMART_RECOMMEND_OPTIONS;

  @Watch("editRulesCodeInfo.codeDistributeType") private changeType(
    newVal,
    lodVal
  ) {
    this.distributionModeOptions = NO_SMART_RECOMMEND_OPTIONS;
    if (newVal === "SMART_RECOMMEND") {
      this.distributionModeOptions = DISTRIBUTION_MODE_OPTIONS;
    }
  }

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newMessage) {
    if (!this.userData.selectTenant) return;
    this.queryRuleCategoryOptions();
    this.follFeedback();
    this.pageService.reset();
    (this.$refs['tables'] as any).clearSelection();
    this.refreshData();
  }

  @Watch('filterText') private filterTextChange(val) {
    (this.$refs.tree as Tree).filter(val);
  }

  @Watch('editRulesCodeInfo.ruleCategory') private updateRuleCategory(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate()
      }
    })
    if (val === 'TEL' || val === 'FORECAST') {
      this.editRules.distributionMode = [{ required: true, message: '请选择资源填充方式', trigger: 'change' }];
      delete this.editRules.outSourceWay;
    } else {
      this.editRules.outSourceWay = [{ required: true, message: '请选择委外方式', trigger: 'change' }];
      delete this.editRules.distributionMode;
    }
  }
  @Watch('editRulesCodeInfo.distributionMode') private changeDistributionMode(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('distributionMode')
      }
    })
  }
  @Watch('editRulesCodeInfo.injectionType') private changeInjectionType(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('injectionType')
      }
    })
  }
  @Watch('editRulesCodeInfo.lockEndDate') private changeLockEndDate(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('lockEndDate')
      }
    })
  }

  @Watch('editRulesCodeInfo.avoidType') private changeAvoidType(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('avoidType')
      }
    })
  }
  @Watch('editRulesCodeInfo.amountType') private changeAmountType(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('amountType')
      }
    })
  }
  @Watch('editRulesCodeInfo.resourceType') private changeResourceType(val) {
    this.$nextTick(() => {
      if(this.$refs['edit']) {
        (this.$refs['edit'] as any).clearValidate('resourceType')
      }
    })
  }

  @Watch('editRulesCodeInfo.ptpRetainedDays') private changePtpRetainedDays(val) {
    if (val) {
      this.$nextTick(() => {
        if(this.$refs['edit']) {
          (this.$refs['edit'] as any).clearValidate('ptpRetainedDays')
        }
      })
    }
  }

  @Watch('rulesModel.ruleCode') private noBlankRule(newVal) {
    this.rulesModel.ruleCode = newVal.replace(/\s/g, '')
  }
  @Watch('editRulesCodeInfo.ruleCode') private noBlankEdit(newVal) {
    this.editRulesCodeInfo.ruleCode = newVal.replace(/\s/g, '')
  }
  @Watch('editRulesCodeInfo.avoidType') private avoidTypeChange(newVal) {
    this.editRulesCodeInfo.avoidType = newVal
  }
  @Watch('editRulesCodeInfo.resourceType') private resourceTypeChange(newVal) {
    if (newVal === 'DEPARTMENT') {
      if(this.editRulesCodeInfo.resourceType === 'DEPARTMENT'){
      this.rulesCodeConfigService.calculatePercentByDeptList({deptIdList: this.valListTemp}).subscribe(res => {
        if(Array.isArray(res)) {
          const outSourceAllotModelsTemp = [...this.outSourceAllotModels]
          res.forEach((item, index) => {
            if(outSourceAllotModelsTemp[index]) outSourceAllotModelsTemp[index].percentValue = item
          })
          this.outSourceAllotModels = outSourceAllotModelsTemp
        }
      }, err => console.log(err))
    }
    }
  }

  private created() {
    this.refreshData();
    this.queryAllDepartment();
    this.queryRuleCategoryOptions();
    // 调解租户下新增弹框默认值修改
    if(this.userData.isMediationTenant){
      this.editRulesCodeInfo = {
        ...this.editRulesCodeInfo,
        ...this.mediationDefaultEditRulesCodeInfo
      }
    }
  }

  private queryRuleCategoryOptions() {
    this.rulesCodeConfigService.getRuleCategoryOptions().subscribe(res => {
      this.ruleCategoryOptions = this.formatRuleCategoryOptions(res);
    }, err => console.log(err))
  }

  private formatRuleCategoryOptions(data) {
    if (Array.isArray(data)) {
      return data
    }
    return [];
  }

  private getRuleCategoryName(code) {
    const option = this.ruleCategoryOptions.find(item => item.code === code);
    return option ? option.name : code;
  }

  private focusIpt() {
    this.companySelectFlag = true;
    this.source();
  }

  private changeDeptId (val) {
    this.$set(this.editRulesCodeInfo, 'deptId', val)
    this.$forceUpdate()
  }

  private closeCompany() {
    this.selectionList = [];
    this.companyModel = {
      companyName: "",
      companyCode: ""
    };
    this.companySelectFlag = false;
  }

  private changeCompon(val, type) {
    if (Array.isArray(this.outSourceAllotModels)) {
      if (!type) {
        this.editRulesCodeInfo.deptId = ''
      }
      this.outSourceAllotModels.forEach ((item) => {
        if (item.id === val) {
          this.outSourceAllotModelsDepts = item?.departments
          this.$forceUpdate();
        }
      })
    }
  }

  private source(){
    const codes = this.outSourceAllotModels.map(item => item.companyCode);
    codes.pop();
    this.outsourceCaseService.sourceCompanies({ codes: codes.join(","), handLevel: this.editRulesCodeInfo.handLevel, ...this.companyModel }, this.pageService).subscribe(res => {
      this.companyList = Array.isArray(res) ? res : [];
    })
  }

  private setManualFlag() {
    if (this.allotModel.handLevel) {
      const dateValue = this.$common.getDateAddZero()
      const handName: any = this.handLevelList.filter((item: any) => {
        return item && item.paramCode === this.allotModel.handLevel
      })

      this.allotModel.manualFlag = `${dateValue[0]}${dateValue[1]}${dateValue[2]}_${handName[0]?.paramName}`;
    }
  }
  private resourModels(e, index){
    let value = e;
    value = value.replace(/^\D*(\d*(?:\.\d{0,1})?).*$/g, '$1');
    const tempOutSourceAllotModels = [...this.outSourceAllotModels];
    tempOutSourceAllotModels[index].percentValue = value;
    this.outSourceAllotModels = tempOutSourceAllotModels;
    if(e > 100){
      this.$message.error('不能大于100');
    }else if(e < 0){
      this.$message.error('不能小于0');
    }
  }
  private test(index) {
    this.outSourceAllotModels[index].deptId=0
    this.resourcelist(-1)
  }

  private delRow(index) {
    const outSourceAllotModelsLength = this.outSourceAllotModels.length
    this.outSourceAllotModels = [...this.outSourceAllotModels.slice(0,index), ...this.outSourceAllotModels.slice(index+1, outSourceAllotModelsLength-1), {}]
    this.resourcelist(-1)
  }

  private resourcelist(val, index?, resource?){
    const temp = [...this.outSourceAllotModels]
    if(index !== undefined) {
      temp[index].deptId = resource.id
      temp[index].deptName = resource.deptName
      this.outSourceAllotModels = temp.map((item,index) => {
        if (item.deptId === resource.id) {
          return {
            ...item,
            selected: true
          }
        } else {
          return item
        }
      })
      this.outSourceAllotModels.forEach((item,index) => {
        this.valListTemp[index] = item && item.selected ? item.deptId : 0
      })
    } else {
      temp.forEach((item,index) => {
        this.valListTemp[index] = item && item.deptId ? item.deptId : 0
      })
    }
    if(this.editRulesCodeInfo.resourceType === 'DEPARTMENT'){
      this.rulesCodeConfigService.calculatePercentByDeptList({deptIdList: this.valListTemp}).subscribe(res => {
        const outSourceAllotModelsTemp = [...this.outSourceAllotModels]
        res.forEach((item, index) => {
          if(outSourceAllotModelsTemp[index]) outSourceAllotModelsTemp[index].percentValue = item
        })
        this.outSourceAllotModels = outSourceAllotModelsTemp
      }, err => console.log(err))
    }
  }

  // 比例展示
  private prompts (){
    this.$alert('该组织机构（在职、分案开关为开）分案数值累加/所有（在职、分案开关为开）分案系数累加', {
      confirmButtonText: '确定'
    });
  }

  private changeHandLevel(val, type?) {
    if (val) {
      this.setManualFlag()
      this.$set(this.editRulesCodeInfo, 'outCompanyId', '')
      this.$forceUpdate()
      this.valListTemp=[]
      this.outsourceCaseService.sourceCompanies({ handLevel: val, page: 0, size: 1000 }).subscribe(res => {
        this.handList = res.content
        if (Array.isArray(res.content)) {
          res.content.forEach(item => {
            item.needToAllot = undefined;
          })
          this.outSourceAllotModels = res.content.map(item => {
            this.valListTemp.push(0)
            return {
              ...item,
              deptId: '',
              deptName: ''
            }
          });
          this.outSourceAllotModels.push({});
        }
      })
    }
  }

  private changeLockEndData(e) {
    this.editRulesCodeInfo.expireMonth = '';
    this.editRulesCodeInfo.expireDay = '';
    this.editRulesCodeInfo.lockEndDateOuter = e;
  }

  private changeRuleCategory() {
    this.editRulesCodeInfo.lockEndDate = '';
    this.editRulesCodeInfo.outSourceWay = 'MANUAL';
    this.editRulesCodeInfo.emptyType='';
  }

  private changeMonth(val) {
    this.$forceUpdate();
  }

  /**
   * 案件案件分配模式切换回调
   */
  private changeCodeDistributeType(val) {
    if (val === 'SMART_RECOMMEND') {
      this.$nextTick(() => {
        const edit: any = this.$refs['edit'];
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

  private filterNode(value, data) {
    if (!value) return true;
    return data.label.indexOf(value) !== -1;
  }

  private onCheckChange() {
    const tree = this.$refs.tree as Tree;
    const nodes = tree.getCheckedNodes(true, false);
    this.handleSet = nodes;
    this.configResourceInfo.checkedNum = nodes.length;
  }

  private validatorSaveDay(rule, value, callback) {
    if (this.editRulesCodeInfo.lockEndDate === 'DAY_OF_MONTH') {
      if (!this.editRulesCodeInfo.lockEndDate || !this.editRulesCodeInfo.expireMonth || !this.editRulesCodeInfo.expireDay) {
        callback(new Error(this.editRulesCodeInfo.ruleCategory === 'OUTER' ? '请设置委外到期日' : '请设置留存天数'));
      } else if (this.editRulesCodeInfo.expireDay <= 0) {
        callback(new Error("需要大于0天"));
      } else if (this.editRulesCodeInfo.expireDay < new Date().getDate() && this.editRulesCodeInfo.expireMonth === 1) {
        callback(new Error("需要大于当前日期"))
      } else {
        callback();
      }
    }

    if (this.editRulesCodeInfo.lockEndDate === 'N_DAY' || this.editRulesCodeInfo.lockEndDate === 'OVERDUE_DAYS') {
      if (!this.editRulesCodeInfo.expireDay) {
        callback(new Error("请设置留存天数"));
      } else if (this.editRulesCodeInfo.expireDay <= 0) {
        callback(new Error("需要大于0天"));
      } else {
        callback();
      }
    }

    if (!this.editRulesCodeInfo.lockEndDate || !this.editRulesCodeInfo.expireDay) {
      callback(new Error('请设置留存天数'));
    } else {
      callback();
    }
  }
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

  private refreshData() {
    this.rulesCodeConfigService.searchRulesCodeList(this.rulesModel, this.pageService).subscribe(res => {
      this.dataSet = Array.isArray(res) ? res : [];
      if(this.multipleSelection.length) {
        const arr = this.multipleSelection.reduce((pre, cur) => {
          const obj = this.dataSet.find((item) => item.id === cur.id);
          pre.push({...cur, ...obj});
          return pre;
        },[]);
        this.multipleSelection = arr;
      };
      this.noMatchDialog(res);
    }, err => console.log(err))
  }

  /**
   * 规则代码、名称未匹配到的数据将弹窗
   */
  private noMatchDialog(data) {
    const ruleLen = this.rulesModel.ruleCodes.length
    const nameLen = this.rulesModel.ruleNames.length
    if (!ruleLen && !nameLen) return
    this.noMatchRule = ''
    this.rulesCodeConfigService.getAllRuleNotMatch(this.rulesModel, this.pageService).subscribe(res => {
      if (!res) return
      const { ruleCodes, ruleNames } = res
      this.noMatchRule = [...ruleCodes, ...ruleNames].join(',')
      if (this.noMatchRule?.length) this.dialog.noMatch = true
    }, err => console.log(err))
    return
  }

  private submitComapny() {
    if (this.selectionList.length === 0) {
      this.$message("请选择外包公司");
      return;
    }
    this.outSourceAllotModels.pop();
    this.outSourceAllotModels = this.outSourceAllotModels.concat(this.selectionList.map((item:any) => {
      return {
        ...item,
        deptId: '',
        deptName: '',
        percentValue: '',
        departments: item.departments.map(item => {
          return {
            ...item,
            deptId: item.id
          }
        })
      }
    }));
    this.outSourceAllotModels = [...this.outSourceAllotModels, {}]
    this.closeCompany();
  }

  private follFeedback() {
    this.rulesModel = {
      ruleCode: '',
      ruleCodes: [],
      ruleName: '',
      gapLimit: '',
      percentValue:'',
      ruleNames: [],
      ruleCategory: '',
      status: ''
    };
    this.batchValue = {}
  }

  private addRulesCode() {
    this.editDialogTitle = '新增规则码';
    this.isVisibleAddEdit = true;
  }

  private handleSelectionChange() {
    this.multipleSelection = (this.$refs["tables"] as any).list;
  }
  /**
   * 规则码批量配置
   */
  private ruleCodeSome(row) {
    if(this.rulesModel.ruleCategory === "OUTER" || this.multipleSelection.some(item => item.ruleCategory === "OUTER")) {
      this.$message.error('作业方式包含委外时不可批量配置规则码');
      return;
    }
    if (this.multipleSelection.length === 0) {
      this.$message.error('请选择规则码！');
      return;
    }
    let isSame = true
    const method = this.multipleSelection[0].ruleCategory
    this.multipleSelection.forEach(el => {
      if (el.ruleCategory !== method) isSame = false
    })
    if (isSame) {
      this.dialog.ruleCodeSomeFlag = true;
    } else {
      this.$message.error('您选择的作业方式不同，请重新选择！');
    }
  }
  /**
   * 复制并编辑
   */
  private async copyAndEdit(row) {
    if (this.multipleSelection.length === 0) {
      this.$message.error('请选择规则码！');
    } else if (this.multipleSelection.length > 1) {
      this.$message.error('只可选择一条记录！');
    } else {
      const { algorithm, id, codeDistributeParam } = this.multipleSelection[0];
      this.editDialogTitle = '新增规则码';
      this.isVisibleAddEdit = true;
      this.editRulesCodeInfo = {
        ...this.editRulesCodeInfo,
        ...this.multipleSelection[0],
        ...algorithm,
        ruleCode: '',
        id,
        codeDistributeParam: codeDistributeParam && JSON.parse(codeDistributeParam)
      }

      if(this.editRulesCodeInfo.algorithm && this.editRulesCodeInfo.algorithm.companyList) {
        this.valListTemp = this.editRulesCodeInfo.algorithm.companyList.map((item) => item.deptId)
      }
      this.outsourceCaseService.sourceCompanies({ handLevel: this.editRulesCodeInfo.handLevel, page: 0, size: 1000 }).subscribe(res => {
        if(this.editRulesCodeInfo.algorithm && this.editRulesCodeInfo.algorithm.companyList) {
          this.outSourceAllotModels = [...this.editRulesCodeInfo.algorithm.companyList.map((item, index) => {
            return {
              ...item,
              selected: true,
              departments: res.content[index].departments
            }
          }), {}]
        }
      })
      this.editRulesCodeInfo.lockEndDateOuter = this.editRulesCodeInfo.lockEndDate;
    }
  }

  private async edit(row) {
    this.editDialogTitle = '编辑规则码';
    this.isVisibleAddEdit = true;
    this.editRulesCodeInfo = {
       ...this.editRulesCodeInfo,
       ...row,
       ...row.algorithm,
       id: row.id,
       codeDistributeParam: row.codeDistributeParam && JSON.parse(row.codeDistributeParam)
    };
    const { handLevel, algorithm, lockEndDate } = this.editRulesCodeInfo;
    if(row.algorithm && row.algorithm.companyList) {
      this.valListTemp = row.algorithm.companyList.map((item) => item.deptId)
    }
    this.outsourceCaseService.sourceCompanies({ handLevel, page: 0, size: 1000 }).subscribe(res => {
      if(algorithm && algorithm.companyList) {
        this.outSourceAllotModels = [...algorithm.companyList.map((item, index) => {
          const temp = res.content.filter(contentItem => {
            return contentItem.id === item.companyId
          })
          return {
            ...item,
            selected: true,
            departments:temp[0].departments
          }
        }), {}]
      }
    })
    this.editRulesCodeInfo.lockEndDateOuter = lockEndDate;
    this.editId = row.id;
  }

  /**
   * 获取机构以及用户
   */
  private queryAllDepartment() {
    this.departmentService.queryAllDepartment().subscribe(res => {
      if (Array.isArray(res)) {
        this.departmentData = this.$common.generateTreeData(res, {
          keyName: "id",
          parentKeyName: "parentId"
        });
        const [departmentData = {}] = this.departmentData;
        const { deptCode = this.expandDefault } = departmentData;
        this.expandDefault = deptCode;
      }
    })
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = res.content;
    });
    this.constantConfigService.queryConstant({ parentParamCode: "aiSupplier"}).subscribe(res => {
      this.aiSupplierList = res.content;
    });
  }

  /**
   * 获取资源树形数据
   */
  private configResource(row) {
    this.ruleId = row.id;
    const params = {
      ruleId: row.id
    }
    this.queueService.viewHandlerMessage(params).subscribe(res => {
      this.selectAgent = res;
      this.isVisibleConfig = true;
    }, err => console.log(err))
    this.configResourceInfo.ruleCode = row.ruleCode;
    this.configResourceInfo.ruleCategory = row.ruleCategory
    this.configResourceInfo.ruleCategoryText = this.getRuleCategoryName(row.ruleCategory);
    this.configResourceInfo.checkedNum = 0;
  }

  private getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "aiSupplier", paramStatus: 1 }).subscribe(res => {
      this.aiSupplier = Array.isArray(res.content) ? res.content : [];
    })
  }

  private saveRulesCode() {
    const {
          balanceFactor,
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
          ptpRetainedDays,
          injectionType,
          outSourceWay,
          handLevel,
          outCompanyId,
          deptId,
          ruleCode,
          ruleName,
          status,
          ruleRemark,
          middleMonthClear,
          gapLimit,
          resourceType,
          avoidType,
          amountType,
          codeDistributeType,
          codeDistributeParam
        } = this.editRulesCodeInfo;
    if(this.editRulesCodeInfo.avoidType === 'AVOID_PRE' && this.outSourceAllotModels.length===2){
      this.$message('规避前手需配置多家委外机构，请修改！')
    } else {
      const editForm:any = this.$refs.edit;
      const tempEditRulesCodeInfo = {
            ...this.editRulesCodeInfo,
            resourceType: this.editRulesCodeInfo.resourceType
          }

      this.editRulesCodeInfo = tempEditRulesCodeInfo
      editForm.validate(valid => {
        if (valid) {
          const copyEmptyType = emptyType || undefined;
          let total = new BigNumber(0);
          const sum = new BigNumber(100);
          if (emptyType === 'DAY_OF_FIXED' && !emptyTheDate) {
            this.$message.error('请选择固定日期！');
            return false;
          }
          if(emptyType === 'N_DAY' && !dateNumber) {
            this.$message.error('请输入自然月固定N号！');
            return false;
          }
          let params: any = {
            ruleCode, // 规则码
            ruleName, // 规则名称
            gapLimit,
            status, // 状态
            ruleCategory, // 作业方式
            ruleRemark, // 描述
          }
          if (ruleCategory === "TEL") {
            // 只有电催传
            params.middleMonthClear = middleMonthClear;
            params.codeDistributeType = codeDistributeType;
            params.codeDistributeParam = codeDistributeParam;
          }
          if (ruleCategory === "TEL" || ruleCategory === "FORECAST" || ruleCategory === 'AI') {
            params.distributionMode = distributionMode; // 资源填充方式
            params.aiSupplierCode = aiSupplierCode; // 资源填充方式
            params.aiTransferManualLimit = aiTransferManualLimit; // 资源填充方式
            params.lockEndDate = lockEndDate; // 留案天数
            params.expireMonth = expireMonth; // 留存月
            params.expireDay = expireDay; // 留存天
            params.emptyType = copyEmptyType; // 催收资源清空日期类型
            params.emptyTheDate = copyEmptyType ? emptyTheDate : undefined; // 固定日期
            params.dateNumber = copyEmptyType ? dateNumber : undefined; // 自然月固定N号
            params.ptpRetainedDays = ptpRetainedDays || null; // 承诺还款留存天数
            params.injectionType = params.distributionMode === 'INJECTION_ALGORITHM' ? injectionType : undefined; // 注水算法
            params.algorithm ={ amountType: this.isMonetaryDimension.includes(this.editRulesCodeInfo.distributionMode) ? amountType : undefined } // 用户均分、用户均分(切片算法)V2
          } else if (ruleCategory === "OUTER") {
            params.distributionMode = distributionMode; //资源填充方式
            params.outSourceWay = outSourceWay; // 委外方式
            // params.avoidType = avoidType; //规避方式
            params.handLevel = handLevel; // 委外方式
            // params.outCompanyId = outCompanyId; // 委外方式
            params.lockEndDate = lockEndDate; //
            params.expireMonth = expireMonth; // 留存月
            params.expireDay = expireDay; // 留存天
            params.deptId = deptId; // 机构
            params.algorithmFlag = resourceType === 'DEPARTMENT' ? true : false;
            const outSourceAllotModelsSlice = this.outSourceAllotModels.slice(0, this.outSourceAllotModels.length-1)
            params.algorithm = {
              avoidType,
              amountType,
              resourceType,
              companyList: outSourceAllotModelsSlice.map(item => {
                const {
                  id,
                  deptId,
                  percentValue,
                  companyId
                } = item
                return {
                  companyId: id || companyId,
                  deptId,
                  percentValue,
                }
              }),
              gapLimit,
            }
            if(distributionMode === 'BALANCE_FACTOR_AVG_OUT'){
              params.algorithm = {
                ...params.algorithm,
                balanceFactor,
              }
            }
          if(outSourceWay !== 'MANUAL') {
            if(params.algorithm.companyList.some(item => !item.deptId)) {
              this.$message.error('请选择外包公司');
              return
            }
            total = params.algorithm.companyList.reduce((total, item) => {
                const x = new BigNumber(total);
                const y = new BigNumber(item.percentValue ? item.percentValue : 0);
                return x.plus(y);
              }, 0);
            if (params.resourceType === 'CONFIG_BY_MANUAL' || (params.algorithm && params.algorithm.resourceType === 'CONFIG_BY_MANUAL')) {
              if(params.algorithm.companyList.some(item => Number(item.percentValue) === 0)) {
                this.$message.error('您配置的机构分案比例不能为0，请修改');
                return
              } else if(!total.isEqualTo(sum)) {
                this.$message.error('您配置的机构比例未达到100%，请修改！');
                return;
              }
            }
            if(params.resourceType === 'DEPARTMENT' || (params.algorithm && params.algorithm.resourceType === 'DEPARTMENT')) {
              if(params.algorithm.companyList.some(item => Number(item.percentValue) === 0)) {
                this.$message.error('您配置的机构分案比例不能为0，请修改');
                return
              }
            }

            } else {
              params = {
                ...params,
                algorithmFlag: false,
                algorithm: undefined,
                handLevel: undefined,
                gapLimit: undefined,
                lockEndDateOuter: undefined,
                expireDay: undefined,
              }
            }
          }else if(this.userData.isMediationTenant) {
            params.distributionMode = distributionMode; // 资源填充方式
            params.lockEndDate = lockEndDate; // 留案天数
            params.expireMonth = expireMonth; // 留存月
            params.expireDay = expireDay; // 留存天
            params.emptyTheDate = copyEmptyType ? emptyTheDate : undefined; // 固定日期
            params.dateNumber = copyEmptyType ? dateNumber : undefined; // 自然月固定N号
            params.algorithm ={ amountType } // 用户均分

          }
          if (this.editDialogTitle === '新增规则码') {
              params.id = undefined;
              params.deptId = 0
              this.rulesCodeConfigService.addRulesCode(params).subscribe(res => {
                  if(res === 422 || res === 500) {
                    return
                  }
                  this.isVisibleAddEdit = false;
                  this.refreshData();
                  this.$message.success('新增成功');
              }, err => console.log(err));
            } else if (this.editDialogTitle === '编辑规则码') {
                params.id = this.editId;
                if (!params.deptId) {
                  params.deptId = 0
                }
                this.rulesCodeConfigService.editRulesCode(params).subscribe(res => {
                    if(res === 422 || res === 500) {
                      return
                    }
                    this.isVisibleAddEdit = false;
                    this.refreshData();
                    this.$message.success('编辑成功');
                }, err => console.log(err))
            }
        }
      })
  }
}

  private saveConfig(selectedData) {
    this.btnLoading = true;
    const handleSet = selectedData.map(item => {
      return {
        id: this.ruleId,
        ruleId: this.ruleId,
        userId: item.id
      }
    })
    const params = {
      handleSet,
      ruleId: this.ruleId
    }
    this.rulesCodeConfigService.configResource(params).subscribe(res => {
      this.isVisibleConfig = false;
      this.btnLoading = false;
      this.$message.success('操作成功');
    }, () => this.btnLoading = false)
  }

  private closeDialog(type) {
    if (type === 'edit') {
      this.editRulesCodeInfo = {
        totalPages:'',
        ruleCode: '',
        expireDay: '',
        ruleName: '',
        gapLimit: '',
        ruleCategory: '',
        aiSupplierCode: '',
        aiTransferManualLimit: '',
        lockEndDate: '',
        lockEndDateOuter: '',
        entrustEndDate: '',
        outSourceWay: '',
        avoidType:'',
        amountType:'',
        resourceType:'',
        proportion:'',
        handLevel: '',
        outCompanyId: '',
        deptId: '',
        companyId:'',
        percentValue:[],
        expireMonth: '',
        status: 'DISABLED',
        ruleRemark: '',
        distributionMode: '',
        injectionType: undefined,
        emptyType: undefined,
        emptyTheDate: undefined,
        dateNumber: undefined,
        ptpRetainedDays: '',
        middleMonthClear: false,
        codeDistributeType: 'PRE_ALGORITHM_DISTRIBUTE',
        codeDistributeParam: {
          saveLimit: '',
          saveDays: '',
          recommendNum: '',
        },
        ...this.mediationDefaultEditRulesCodeInfo
      };
      this.outSourceAllotModels= []
    } else if (type === 'configResource') {
      this.configResourceInfo = {
        ruleCode: '',
        ruleCategory: '',
        checkedNum: 0,
        resoureceData: []
      };
    }
    const form: any = this.$refs[type];
    form.resetFields();
  }

  private changeEmptyType(val) {
    if (val === 'DAY_OF_FIXED') this.editRulesCodeInfo.dateNumber = undefined;
    if(val === 'N_DAY') this.editRulesCodeInfo.emptyTheDate = undefined;
  }

  /**
   * 打开批量配置规则代码、名称弹窗
   */
  private showBatchDialog(isCode = true) {
    this.dialog.batchEnter = true
    this.batchValue.title = isCode ? '规则代码' : '规则名称'
    this.batchValue.type = isCode ? 'ruleCodeValue' : 'ruleNameValue'
    this.batchValue.code = isCode ? 'ruleCodes' : 'ruleNames'
  }
  /**
   * 确认按钮校验
   */
  private batchValueConfirm() {
    const list: any[] = this.batchValue.value.split('\n').filter(i => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.batchValue[this.batchValue.type] = ['批量数据'];
    this.rulesModel[this.batchValue.code] = list;
    this.rulesModel[this.batchValue.code.replace('s', '')] = '';
    this.dialog.batchEnter = false;
    this.batchValue.value = '';
  }
  /**
   * 清除批量输入内容
   */
  private onComplexInpClear(name) {
    this.batchValue[name + 'Value'] = undefined;
    this.rulesModel[name + 's'] = [];
    this.rulesModel[name] = '';
    this.$forceUpdate();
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
.prompt{
  margin-left: 7px;
}
.cell >.el-select&.el-select--small{
  width: 400px;
}
</style>
