<!-- 预测外呼策略新增\编辑 -->
<template>
  <section class="page rules-code-config">
    <data-form myBtn="true" :rules="editRules" :model="rulesModel" ref="form">
      <template slot="inputs">
        <el-form-item label="策略名称：" prop="strategyName">
          <el-input :maxlength="20" :disabled="mode==='view'" v-model.trim="rulesModel.strategyName"></el-input>
        </el-form-item>
        <el-form-item label="规则码：" prop="ruleCode">
          <el-select
            multiple placeholder="请选择" collapse-tags :disabled="mode==='view'"
            v-model="rulesModel.ruleCode"
          >
            <el-option
              v-for="(item, index) in ruleCodeList"
              :key="index"
              :label="item.ruleCode"
              :value="item.ruleCode"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select :disabled="mode==='view'" v-model="rulesModel.status" placeholder="请选择" clearable>
            <el-option label="启用" value="ENABLED"></el-option>
            <el-option label="停用" value="DISABLED"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <el-tabs type="border-card">
      <el-tab-pane label="轮次策略">
        <data-box :data="roundStrategyList" hiddenIndex>
          <template slot="buttons">
            <el-button @click="addRulesCode('conunt', false, false)" v-if="mode!=='view'">新增</el-button>
          </template>
          <template slot="columns">
            <el-table-column label="轮次" prop="contactType" show-overflow-tooltip>
              <template slot-scope="scope">
                <span>{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="号码类型" prop="contactType" show-overflow-tooltip></el-table-column>
            <el-table-column label="过滤条件" prop="condition" show-overflow-tooltip>
              <template slot-scope="scope">
                <div v-if="typeof scope.row.condition === 'string'" v-for="(item, index) in (scope.row.condition && typeof scope.row.condition === 'string' ? JSON.parse(scope.row.condition).conditionListGroup : [])">
                  <span v-if="fitleReqList.find(i => i.key === item[0].key)">
                    {{ fitleReqList.find(i => i.key === item[0].key).value }}
                  </span>
                  <span v-if="fitleList.find(i => i.key === item[0].operator)">
                    {{
                      fitleList.find(i => i.key === item[0].operator).value
                    }}
                  </span>
                  {{ item[0].value }}
                  <span v-if="item.length === 2 && index === 0 && (item[0].relation || JSON.parse(scope.row.condition).relation)">
                    {{ item[0].relation || JSON.parse(scope.row.condition).relation }}
                  </span>
                </div>
<!--                <span>{{scope.row.condition}}}</span>-->
<!--                <span>{{scope.row.condition ? JSON.stringify(scope.row.condition) : ''}}}</span>-->
              </template>
            </el-table-column>
            <el-table-column label="活动切分标识" prop="activeFlag"></el-table-column>
            <el-table-column label="城市" prop="city" show-overflow-tooltip></el-table-column>
            <el-table-column label="推送时间" prop="pushTime" show-overflow-tooltip></el-table-column>
            <el-table-column label="操作" fixed="right" v-if="mode!=='view'">
              <template slot-scope="scope">
                <span @click="addRulesCode('conunt', scope.row, scope.$index)" :class="['el-icon-edit','fitle-icon']"></span>
                <span :class="['el-icon-delete','fitle-icon']" @click="deleteItem(scope.$index, 'roundStrategyList')"></span>
              </template>
            </el-table-column>
          </template>
        </data-box>
      </el-tab-pane>
      <el-tab-pane label="停呼策略">
        <data-box :data="stopCallStrategyList">
          <template slot="buttons">
            <el-button v-if="mode!=='view'" @click="addRulesCode('stop', false, false)">新增</el-button>
          </template>
          <template slot="columns">
            <el-table-column label="电话码" prop="phoneCode" show-overflow-tooltip>
<!--              <template slot-scope="scope">-->
<!--                <span v-for="item in scope.row.phoneCode ? scope.row.phoneCode.split(',') : [] ">-->
<!--                {{-->
<!--                  $dict.getDictData('PhoneStatus').find(i => i.code === item).name-->
<!--                }}/-->
<!--                  </span>-->
<!--              </template>-->
            </el-table-column>
            <el-table-column label="电话码释义" prop="phoneCodeParaphrase" show-overflow-tooltip></el-table-column>
            <el-table-column label="停呼类型" prop="stopType" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ scope.row.stopType === 'STOP_PHONE' ? '停呼电话' : '' }}
                {{ scope.row.stopType === 'STOP_CUSTOMER' ? '停呼客户' : '' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" fixed="right" v-if="mode!=='view'">
              <template slot-scope="scope">
                <span @click="addRulesCode('stop', scope.row, scope.$index)" :class="['el-icon-edit','fitle-icon']"></span>
                <span :class="['el-icon-delete','fitle-icon']" @click="deleteItem(scope.$index, 'stopCallStrategyList')"></span>
              </template>
            </el-table-column>
          </template>
        </data-box>
      </el-tab-pane>
    </el-tabs>
    <div class="operate-buttons">
      <el-button class="cancel-button" @click="closeVlog" v-if="mode!=='view'">取消</el-button>
      <el-button @click="save" v-if="mode!=='view'">保存</el-button>
    </div>
    <el-dialog v-if="isVisibleAddEdit" :visible.sync="isVisibleAddEdit" width="800px" @close="closeDialog()" :center="true" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body>
      <predictive-outbound-call-addcondition :tabMode="tabMode" @closeDial="closeDial" :editMode="editMode" @save="saveSingle" :fitleList="fitleList" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { DepartmentService } from "~/services/management-service/department.service";
import PredictiveOutboundCallAddcondition from './predictive-outbound-call-addcondition.vue'
import { Prop } from "vue-property-decorator";
import axios from "axios";
import app from "~/config/app.config";
import {State} from "vuex-class";
import { StorageService } from "~/utils/storage.service";

const token = StorageService.getItem("userToken", StorageService.session) || "";

@Layout("workspace")
@Component({
  components: {
    PredictiveOutboundCallAddcondition
  }
})
export default class PredictiveOutboundCallAdd extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RulesCodeConfigService) private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(QueueService) private queueService: QueueService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Prop() private closeVlog;
  @Prop() private mode;
  @Prop() private dataColums;
  @Prop() private ruleCodeList;
  @State private userData: any;
  private rulesModel:any = {
    strategyName: '',
    ruleCode: '',
    status: 'ENABLED'
  };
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
  private indexEdit: any = false;
  private fitleList: any[] = [
    {
      key: 'EQUALS',
      value: '等于',
      fitle: true,
      ruleCode: true
    }, {
      key: 'NOT_EQUALS',
      value: '不等于',
      fitle: true,
      ruleCode: true
    }, {
      key: 'BETWEEN',
      value: '介于',
      fitle: true
    }, {
      key: 'LESS',
      value: '小于',
      fitle: true
    }, {
      key: 'LESS_OR_EQUALS',
      value: '小于等于',
      fitle: true
    }, {
      key: 'GREATER',
      value: '大于',
      fitle: true
    }, {
      key: 'GREATER_OR_EQUALS',
      value: '大于等于',
      fitle: true
    }, {
      key: 'IN',
      value: '在n个值中一个',
      ruleCode: true
    }, {
      key: 'FIRST_CHAR_MATCH',
      value: '首位匹配'
    }, {
      key: 'AND',
      value: '并且'
    }, {
      key: 'OR',
      value: '或者'
    }, {
      key: 'TOP_TWO_CHAR_MATCH',
      value: '头两位匹配'
    }, {
      key: 'LAST_CHAR_MATCH',
      value: '最后一位匹配'
    }, {
      key: 'AFTER_TWO_CHAR_MATCH',
      value: '最后两位匹配'
    }, {
      key: 'NOT_BETWEEN',
      value: '不介于'
    }, {
      key: 'NOT_IN',
      value: '不在n个值中一个'
    }
  ];
  private roundStrategyList: any[] = [];
  private stopCallStrategyList: any[] = [];
  private isVisibleAddEdit = false;
  private tabMode: string = 'count';
  private editMode: any = '';
  private editDialogTitle = '';
  private editRules: any = {
    strategyName: [
      { required: true, message: '请输入策略名称', trigger: 'blur' },
    ],
    ruleCode: [
      { required: true, message: '请输入规则码', trigger: 'blur' }
    ],
    status: [
      { required: true, message: '请选择状态', trigger: 'change' }
    ]
  };
  private multipleSelection: any[] = [];

  private closeDial () { this.isVisibleAddEdit = false }

  private created() {
    this.rulesModel = this.dataColums;
    this.roundStrategyList = [ ...this.dataColums.roundStrategyList ];
    this.stopCallStrategyList = [ ...this.dataColums.stopCallStrategyList ];
  }

  private addRulesCode(type: string, model: any, index: any) {
    this.editDialogTitle = '新增规则码';
    this.isVisibleAddEdit = true;
    this.tabMode = type;
    this.indexEdit = index;
    this.editMode = typeof model === 'string' ? JSON.parse(model) : JSON.parse(JSON.stringify(model));
    if (this.editMode.condition && typeof this.editMode.condition === 'string') {
      const data: any = JSON.parse(this.editMode.condition);
      this.editMode.relation = data.relation;
      this.editMode.condition = data.conditionListGroup;
    }
    if (this.editMode.contactType && typeof this.editMode.contactType === 'string') {
      this.editMode.contactType = this.editMode.contactType.split(',');
    }
    if (this.editMode.city && typeof this.editMode.city === 'string') {
      this.editMode.city = this.editMode.city.split(',');
    }
    if (this.editMode.phoneCode && typeof this.editMode.phoneCode === 'string') {
      this.editMode.phoneCode = this.editMode.phoneCode.split(',');
    }
    if (this.editMode.phoneCode) {
      let phoneCodeParaphrase = '';
      this.editMode.phoneCode.map((item) => {
        const str: any = this.$dict.getDictData('PhoneStatus').find(i => i.code === item);
        phoneCodeParaphrase = phoneCodeParaphrase + (str && str.name ? (str + '/') : '');
      });
      this.editMode.phoneCodeParaphrase = phoneCodeParaphrase;
    }
  }

  private saveSingle (data, list) {
    if (this.indexEdit !== false) {
      this[list].splice(this.indexEdit, 1, { ...data, roundNumber: this.indexEdit + 1 });
    } else {
      this[list].push({ ...data, roundNumber: data.roundNumber ? data.roundNumber : this[list].length + 1  });
    }
    this[list].map((item, index) => {
      if(typeof item.condition !== 'string') {
        this[list][index].condition = JSON.stringify(item.condition);
        return JSON.stringify(item.condition)
      }
    })
    this.isVisibleAddEdit = false;
  }

  private handleSelectionChange() {
    this.multipleSelection = (this.$refs["tables"] as any).list;
  }

  private save() {
    const Form: any = (this.$refs["form"] as any).$refs['data-form'];
    Form.validate(valid => {
      if (!valid) return;
      const roundStrategyList = JSON.parse(JSON.stringify(this.roundStrategyList));
      const stopCallStrategyList = [...this.stopCallStrategyList];
      roundStrategyList.map((item, index) => {
        item.roundNumber = index + 1;
        if (item.condition === "") {
          item.condition = {
            conditionListGroup: []
          }
        }
        if (item.condition && typeof item.condition === 'string') {
          item.condition = JSON.parse(item.condition);
        }
        item.condition.conditionListGroup.map((i) => {
          if (i[0] && Array.isArray(i[0].value)) {
            i[0].value = i[0].value.join(',');
          }
        });
      });
      if (roundStrategyList.length === 0) {
        this.$message.error('轮次策略不能为空');
        return;
      }
      stopCallStrategyList.map((i, index) => {
        i.serialNumber= index + 1;
      });
      axios({
        url: `${app.url.server}api/predict/call/strategy`,
        method: this.mode === 'add' ? 'post' : 'put',
        data: {
          ...this.rulesModel,
          id: this.mode === 'add' ? undefined : this.rulesModel.id,
          operatorName: this.userData.userName,
          roundStrategyList,
          stopCallStrategyList,
          ruleCode: this.rulesModel.ruleCode.join(',')
        },
        headers: {
          "X-UserToken": token
        }
      }).then(res => {
        this.$message.success('保存成功！');
        this.closeVlog(true);
      }).catch((res) => {
        this.$message.error(res.response.data.message);
      });
    });
  }

  private deleteItem(index, list) {
    this[list].splice(index, 1);
  }

}
</script>

<style lang='less' scoped>
.fitle-icon {
  font-size: 20px;
  display: inline-block;
  cursor: pointer;
  color: #00bbca;
  margin: 10px 5px;
}
.fitle-icon:hover {
  color: #0d79ff;
}
</style>
