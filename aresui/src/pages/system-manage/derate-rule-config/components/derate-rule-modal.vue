<template>
  <el-dialog
    :title="modalTitle === 'add' ? '新增减免规则配置' : '编辑减免规则配置'"
    :visible.sync="derateRuleVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    append-to-body
    @close="derateRuleVisible = false"
  >
    <el-form :model="tableModalForm" ref="tableModalFormRef" :rules="rules">
      <el-form-item prop="code" label="规则代码:" label-width="120px">
        <el-input
          :disabled="modalTitle === 'edit'"
          class="rule-input"
          clearable
          size="small"
          placeholder="请输入内容"
          v-model="tableModalForm.code"
        />
      </el-form-item>
      <el-form-item prop="name" label="规则名称:" label-width="120px">
        <el-input
          :disabled="modalTitle === 'edit'"
          class="rule-input"
          clearable
          size="small"
          placeholder="请输入内容"
          v-model="tableModalForm.name"
        />
      </el-form-item>
      <el-form-item prop="status" label="状态:" label-width="120px">
        <el-select
          class="rule-input"
          clearable
          size="small"
          v-model="tableModalForm.status"
          placeholder="请选择内容"
        >
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-table
        size="mini"
        :data="tableModalForm.reductionRuleProportions"
        :span-method="handleSpanMethod"
        :header-cell-style="rowStyle"
        :cell-style="rowStyle"
        height="490"
        border
      >
        <el-table-column prop="customerLevel" label="客户评级" />
        <el-table-column prop="planType" label="减免计划">
          <template slot-scope="{ row }">
            {{ row.planType === 1 ? "逾期计划" : null }}
            {{ row.planType === 2 ? "逾期及最近一期M0" : null }}
            {{ row.planType === 3 ? "全部计划" : null }}
          </template>
        </el-table-column>
        <el-table-column prop="interestExpenseType" label="息费类型">
          <template slot-scope="{ row }">
            {{ row.interestExpenseType === 1 ? "逾期息费" : null }}
            {{ row.interestExpenseType === 2 ? "逾期及最近一期M0息费" : null }}
            {{ row.interestExpenseType === 3 ? "全部息费" : null }}
            {{ row.interestExpenseType === 4 ? "近六个月历史贡献" : null }}
          </template>
        </el-table-column>
        <el-table-column label="减免比例">
          <template slot-scope="scope">
            <el-form-item
              :prop="
                'reductionRuleProportions.' +
                scope.$index +
                '.reductionProportion'
              "
              :rules="rules.reductionProportion"
            >
              <el-input
                size="mini"
                placeholder="请输入内容"
                v-model="scope.row.reductionProportion"
              >
                <i slot="suffix">%</i>
              </el-input>
            </el-form-item>
          </template>
        </el-table-column>
      </el-table>
    </el-form>

    <div class="operate-buttons" style="text-align: right">
      <el-button size="small" @click="derateRuleVisible = false" class="bgf">
        取消
      </el-button>
      <el-button size="small" @click="handleModalConfirm">确定</el-button>
    </div>
  </el-dialog>
</template>
  
  
<script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";

const NON_VANISHING =
  /^([1-9]\d*(\.\d*[1-9][0-9])?)|(0\.\d*[1-9][0-9])|(0\.\d*[1-9])$/;

const LAST_TWO = /([0-9]+\.[0-9]{2})[0-9]*/;

export interface GradeItem {
  customerLevel: string;
  planType: number;
  interestExpenseType: number;
  reductionProportion: string;
}

export interface RuleConfigItem {
  id?: number;
  code?: string;
  name?: string;
  status?: number;
  reductionRuleProportions?: GradeItem[];
}

@Component
export default class DerateRuleModal extends Vue {
  [x: string]: any;

  @Prop({ default: "" }) private modalTitle;

  @Prop({
    default: () => [],
  })
  private gradeList: GradeItem[];

  @Prop({
    default: () => {},
  })
  private derateRuleConfigDetail: RuleConfigItem;

  @Ref("tableModalFormRef") private tableModalFormRef!: HTMLFormElement;

  private tableModalForm: RuleConfigItem = {
    code: "",
    name: "",
    status: undefined,
    reductionRuleProportions: [],
  };

  private derateRuleVisible = false;

  private statusOptions = [
    {
      value: 0,
      label: "停用",
    },
    {
      value: 1,
      label: "启用",
    },
  ];

  private rules = {
    code: [
      {
        required: true,
        message: "请输入规格代码",
        trigger: "change",
      },
    ],
    name: [
      {
        required: true,
        message: "请输入规则名称",
        trigger: "change",
      },
    ],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
    reductionProportion: [
      {
        required: true,
        message: "请输入减免比例",
        trigger: "change",
      },
      {
        pattern: LAST_TWO,
        message: "请输入保留2位小数的正数",
        trigger: "change",
      },
    ],
  };

  @Watch("derateRuleVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.tableModalFormRef.resetFields();
      this.tableModalForm = {
        code: "",
        name: "",
        status: undefined,
      };
    }
  }

  @Watch("gradeList") private change(newVal, oldVal) {
    if (newVal) {
      this.tableModalForm.reductionRuleProportions = this.gradeList;
    }
  }

  @Watch("derateRuleConfigDetail", { immediate: true }) private detailChange(
    newVal,
    oldVal
  ) {
    if (newVal) {
      this.tableModalForm = { ...this.derateRuleConfigDetail };
    }
  }

  private rowStyle() {
    return "text-align:center";
  }

  private filterData(arr, value) {
    const spanOneArr: number[] = [];
    let concatOne = 0;
    arr.forEach((item, index) => {
      if (index === 0) {
        spanOneArr.push(1);
      } else {
        // name 修改
        if (item[value] === arr[index - 1][value]) {
          spanOneArr[concatOne] += 1;
          spanOneArr.push(0);
        } else {
          spanOneArr.push(1);
          concatOne = index;
        }
      }
    });
    return spanOneArr;
  }

  private handleSpanMethod({ row, column, rowIndex, columnIndex }) {
    const data = [
      { columnIndex: 0, value: "customerLevel" },
      { columnIndex: 1, value: "planType" },
    ];

    for (const item of data) {
      if (columnIndex === item.columnIndex) {
        const curRow = this.filterData(
          this.tableModalForm.reductionRuleProportions,
          item.value
        )[rowIndex];
        const curCol = curRow > 0 ? 1 : 0;
        return {
          rowspan: curRow,
          colspan: curCol,
        };
      }
    }
  }

  private handleModalConfirm() {
    this.tableModalFormRef.validate((valid: any) => {
      if (valid) {
        this.$emit("handleModalConfirm", this.tableModalForm);
      }
    });
  }
}
</script>
  
<style lang="less" scoped>
.rule-input {
  width: 200px;
}
</style>