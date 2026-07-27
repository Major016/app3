<!-- 预测外呼策略新增\编辑 -->
<template>
  <section class="page rules-code-config">
    <el-form :rules="editRule" :model="rulesModel" label-width="200px" ref="form">
      <el-form-item label="号码类型：" prop="contactType" v-if="tabMode==='conunt'">
        <el-select multiple collapse-tags v-model="rulesModel.contactType" placeholder="请选择" class="fitle-select" clearable>
          <el-option label="本人(注册号码)" value="本人(注册号码)"></el-option>
          <el-option label="一般联系人" value="一般联系人"></el-option>
          <el-option label="紧急联系人" value="紧急联系人"></el-option>
        </el-select>
      </el-form-item>
      <el-row v-for="(items, index) in rulesModel.condition" :key="index" v-if="tabMode==='conunt'">
        <el-col :span="5">
          <el-form-item :label="index === 0 ? '过滤条件：' : ''" :prop="'key' + index">
            <el-select v-model="rulesModel.condition[index].key" placeholder="请选择" clearable class="fitle-input">
              <el-option v-for="item in fitleReqList" :key="item.key" :label="item.value" :value="item.key"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="3">
          <el-form-item label="" :prop="'operator' + index">
            <el-select v-model="rulesModel.condition[index].operator" placeholder="请选择" clearable class="fitle-input2">
              <el-option v-for="item in fitleList"
               v-show="rulesModel.condition[index].key === 'strategyCode' ? item['ruleCode'] : (rulesModel.condition[index].key ? item['fitle'] : false)"
              :label="item.value"
              :key="item.key"
              :value="item.key"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="5">
          <el-form-item label="" :prop="'value' + index">
            <el-input :type="rulesModel.condition[index].key === 'strategyCode'|| rulesModel.condition[index].operator === 'BETWEEN' ? 'text' : 'number'" v-model.trim="rulesModel.condition[index].value" class="fitle-input"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="5">
          <el-form-item>
            <span @click="rulesModel.condition.push({}), rulesModel.condition[0].relation='AND';" v-if="rulesModel.condition.length===1" :class="['el-icon-circle-plus','fitle-icon']"></span>
            <span @click="rulesModel.condition.splice(index, 1)" v-if="rulesModel.condition.length===2" :class="['el-icon-delete-solid','fitle-icon']"></span>
          </el-form-item>
        </el-col>
        <el-row :span="5" style="clear: both">
          <el-form-item label="过滤关系：" v-if="index === 0 && rulesModel.condition.length === 2 && tabMode==='conunt'" :prop="'relation0'">
            <el-select v-if="rulesModel.condition.length === 2" v-model="rulesModel.condition[0].relation" placeholder="请选择" clearable class="fitle-se">
              <el-option label="AND" value="AND"></el-option>
              <el-option label="OR" value="OR"></el-option>
            </el-select>
          </el-form-item>
        </el-row>
      </el-row>
      <el-form-item label="时间" prop="pushTime" v-if="tabMode==='conunt'">
        <el-input v-model.trim="rulesModel.pushTime" format="HH:mm" placeholder="HH:mm" style="width: 180px"></el-input>
      </el-form-item>
      <el-form-item label="电话码：" prop="phoneCode" v-if="tabMode==='stop'">
        <el-select placeholder="请选择" v-model="rulesModel.phoneCode" multiple collapse-tags @change="phoneCodeChange">
          <el-option
            :key="index"
            :label="value"
            :value="code"
            v-for="{ index, value, code } in telCodeList"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="电话码释义：" prop="phoneCodeParaphrase" v-if="tabMode==='stop'">
        <el-input v-model="rulesModel.phoneCodeParaphrase"></el-input>
      </el-form-item>
      <el-form-item label="停呼类型：" prop="stopType" v-if="tabMode==='stop'">
        <el-select v-model="rulesModel.stopType" placeholder="请选择" clearable class="fitle-input3">
          <el-option label="停呼电话" value="STOP_PHONE"></el-option>
          <el-option label="停呼客户" value="STOP_CUSTOMER"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="活动切分标示" prop="activeFlag" v-if="tabMode==='conunt'">
        <el-select placeholder="请选择" clearable v-model="rulesModel.activeFlag">
          <el-option
          v-for="(item, index) in activeFlagOption"
            :key="index"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="城市"  :prop="`${rulesModel.activeFlag === 'Y' ? 'city' : null}`" v-if="tabMode==='conunt'">
        <el-select placeholder="请选择" multiple collapse-tags :disabled="rulesModel.activeFlag === 'N'" v-model="rulesModel.city">
          <el-option
          v-for="(item, index) in cityOption"
            :key="index"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button class="cancel-button" @click="closeDial">取消</el-button>
      <el-button @click="save">保存</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { DepartmentService } from "~/services/management-service/department.service";
import { Emit, Prop, Watch } from "vue-property-decorator";
import {TelCodeManageService} from "~/services/management-service/tel-code-manage.service";

// @Auth(2508)
@Layout("workspace")
@Component({
  components: {
  }
})
export default class PredictiveOutboundCallAddcondition extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;
  @Prop() private editMode;
  @Prop() private fitleList;
  @Prop() private tabMode;

  private telCodeList: any = [];
  private rulesModel:any = {
    contactType: [],
    condition: [{
      relation: 'AND'
    }],
    pushTime: '08:00',
    stopType: 'STOP_CUSTOMER',
    activeFlag: 'N',
    city: [],
  };

  private cityOption = [
    {
      label: "上海市",
      value: "上海市",
    },
    {
      label: "重庆市",
      value: "重庆市",
    },
    {
      label: "郑州市",
      value: "郑州市",
    },
    {
      label: "武汉市",
      value: "武汉市",
    },
  ];

  private activeFlagOption = [
    {
      label: "Y",
      value: "Y",
    },
    {
      label: "N",
      value: "N",
    },
  ];

  private fitleReqList: any[] = [
    {
      key: 'overdueDays',
      value: '逾期天数'
    }, {
      key: 'strategyCode',
      value: '决策码'
    }, {
      key: 'totalOverdueAmount',
      value: '客户逾期总金额(逾期部分(单位:元))'
    }, {
      key: 'totalUnpaidAmount',
      value: '客户总欠款金额(逾期+未抛(单位:元))'
    }, {
      key: 'totalUnpaidPrincipal',
      value: '客户总欠款本金(单位:元)'
    },
  ]
  private editRule: any = {
    city :[{ required: true, message: ' ', trigger: 'change' }],
    activeFlag:[{ required: true, message: ' ', trigger: 'change' }],
    contactType: [
      { required: true, message: ' ', trigger: 'blur' },
    ],
    phoneCode: [
      { required: true, message: ' ', trigger: 'blur' },
    ],
    pushTime: [
      { required: true, message: ' ', trigger: 'blur' },
      { validator: this.validatePass }
    ],
    // key0: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 0, 'key')} }
    // ],
    // key1: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 1, 'key')} }
    // ],
    // value0: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 0, 'value')} }
    // ],
    // value1: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 1, 'value')} }
    // ],
    // relation0: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 0, 'relation')} }
    // ],
    // operator0: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 0, 'operator')} }
    // ],
    // operator1: [
    //   { validator: (rule: any, value: any, callback: any) => {this.vaReg(callback, 1, 'operator')} }
    // ]
  };
  private multipleSelection: any[] = [];

  @Watch("rulesModel.activeFlag") private changeAcitveFlag(newVal) {
    if(newVal === 'N'){
      this.rulesModel.city = [];
    }
  };

  private validatePass(rule: any, value: any, callback: any) {
    if ( /^([0-1][0-9]\:[0-5][0-9]|2[0-3]\:[0-5][0-9]|24\:00)$/.test(value) ) {
      callback()
    } else { callback(new Error('格式错误！')) }
  }
  private vaReg(callback: any, index: number, type: string) {
    if (this.rulesModel.condition[index][type] === undefined) {
      callback(new Error(' '));
    } else {
      callback();
    }
  }

  private closeDial() {
    this.$emit('closeDial');
  }

  private phoneCodeChange(e) {
    let phoneCodeParaphrase = '';
    e.map((item) => {
      phoneCodeParaphrase = phoneCodeParaphrase + this.telCodeList.find(i => i.code === item).value + '/';
    });
    this.rulesModel.phoneCodeParaphrase = phoneCodeParaphrase;
  }

  private save() {
    const Form: any = this.$refs["form"];
    Form.validate(valid => {
      if (!valid) return;
      if (this.tabMode !== 'stop') {
        const contactType: string = this.rulesModel.contactType.join(',');
        const city: string = this.rulesModel.city ? this.rulesModel.city.join(',') : '';

        const condition: any = {
          contactType,
          pushTime: this.rulesModel.pushTime,
          condition: {
            contactType,
            pushTime: this.rulesModel.pushTime,
            conditionListGroup: []
          }
        };
        this.rulesModel.condition.map((item, index) => {
          if (item.relation && index === 0) {
            condition.condition.relation = item.relation;
          }
          if (item.key) {
            condition.condition.conditionListGroup.push([item]);
          }
        });
        condition.condition = JSON.stringify(condition.condition);
        this.$emit('save', { ...condition, activeFlag: this.rulesModel.activeFlag, city }, 'roundStrategyList');
      } else {
        this.$emit('save', { ...this.rulesModel, phoneCode: this.rulesModel.phoneCode.join(',')  }, 'stopCallStrategyList');
      }
    });
  }

  private mounted() {
    if (this.editMode) {
      this.rulesModel = this.editMode;
      this.rulesModel.condition = !this.editMode.condition || this.editMode.condition.length === 0 ? [{}] : this.editMode.condition;
      if (this.rulesModel.condition.conditionListGroup && Array.isArray(this.rulesModel.condition.conditionListGroup)) {
        this.rulesModel.condition = this.rulesModel.condition.conditionListGroup;
      }
      if (this.editMode.phoneCode) {
        this.phoneCodeChange(this.editMode.phoneCode);
      }
      if (Array.isArray(this.rulesModel.condition) && this.rulesModel.condition[0] && Array.isArray(this.rulesModel.condition[0])) {
        this.rulesModel.condition.map((item, index) => {
          if (Array.isArray(item[0].value)) {
            item[0].value = item[0].value.join(',');
          }
          this.rulesModel.condition.splice(index, 1, { ...item[0], relation: this.editMode.relation ? this.editMode.relation : item[0].relation});
        });
      }
    }
  }

  private created() {
    this.telCodeManageService.getTelCodeList({
      enabledStatus: "ENABLED"
    }).subscribe(res => {
      this.telCodeList = [];
      const content = res.content || [];
      content.forEach(item => {
        this.telCodeList.push({
          value: item.phoneCodeParaphrase,
          code: item.telephoneCode,
          moneyTimeRequire: item.moneyTimeRequire
        })
      })
    })
  }

  private handleSelectionChange() {
    this.multipleSelection = (this.$refs["tables"] as any).list;
  }

}
</script>

<style lang='less' scoped>
 .fitle-select {
   width: 250px !important;
   /deep/ .el-input {
     width: 250px !important;
   }
 }
 .fitle-se {
   clear: both;
   width: 250px !important;
   /deep/ .el-input {
     width: 250px !important;
   }
 }
 .fitle-input {
   width: 150px !important;
   /deep/ .el-input {
     width: 150px !important;
   }
 }
 .fitle-input2 {
   width: 90px !important;
   /deep/ .el-input {
     width: 90px !important;
   }
 }
 .fitle-input3 {
   margin: 5px 0!important;
   /deep/ .el-input {
     margin: 5px 0!important;
   }
 }
.fitle-icon {
  font-size: 22px;
  display: inline-block;
  cursor: pointer;
  margin: 0 0 0 10px;
}
 .fitle-icon:hover {
   color: #00bbca;
 }
 .el-form-item.is-required:not(.is-no-asterisk)>.el-form-item__label:before {
   display: none;
 }
</style>
