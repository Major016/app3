<template>
  <data-form
    ref="deductForm"
    :model="formValues"
    @onSearch="handleClickSearch"
    @handleResetForm="handleResetForm"
    autoSearch
  >
    <template slot="inputs">
      <el-form-item
        label="扣款发起人姓名:"
        :prop="
          formValues.operatorRealNamesSel &&
          formValues.operatorRealNamesSel.length
            ? 'operatorRealNamesSel'
            : 'operatorRealNames'
        "
      >
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.operatorRealNamesSel"
          v-if="
            formValues.operatorRealNamesSel &&
            formValues.operatorRealNamesSel.length
          "
          @remove-tag="handleTagRemove('operatorRealNames')"
        />
        <el-input
          placeholder="请输入扣款发起人姓名"
          v-model.trim="formValues.operatorRealNames"
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('operatorRealNames')"
          ></i>
        </el-input>
      </el-form-item>
      <el-form-item
        label="客户号:"
        :prop="
          formValues.caseNumbersSel && formValues.caseNumbersSel.length
            ? 'caseNumbersSel'
            : 'caseNumbers'
        "
      >
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.caseNumbersSel"
          v-if="formValues.caseNumbersSel && formValues.caseNumbersSel.length"
          @remove-tag="handleTagRemove('caseNumbers')"
        />
        <el-input
          placeholder="请输入客户号"
          v-model.trim="formValues.caseNumbers"
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('caseNumbers')"
          ></i>
        </el-input>
      </el-form-item>
      <el-form-item label="客户姓名:" prop="customerName">
        <el-input
          clearable
          placeholder="请输入客户姓名"
          v-model.trim="formValues.customerName"
        />
      </el-form-item>

      <el-form-item label="扣款方式:" prop="deductWay">
        <el-select
          clearable
          v-model="formValues.deductWay"
          placeholder="请选择扣款方式"
        >
          <el-option
            v-for="item in wayOptions"
            :key="item.code"
            :label="item.name"
            :value="item.code"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="扣款日期:" prop="date">
        <el-date-picker
          v-model="formValues.date"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :picker-options="pickerOptions"
        >
        </el-date-picker>
      </el-form-item>
    </template>
  </data-form>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { State } from "vuex-class";

interface FormValues {
  caseNumbersSel: string[];
  caseNumbersList: string[];
  caseNumbers: string;
  customerName: string;
  operatorRealNamesSel: string[];
  operatorRealNamesList: string[];
  operatorRealNames: string;
  deductWay: string;
  date?: Date[];
}

@Component
export default class DeductMoneyForm extends Vue {
  @State private userData;

  @Prop({
    default: () => [],
  })
  private statusOptions: [];

  @Prop({
    default: () => [],
  })
  private wayOptions: [];

  private formValues: FormValues = {
    caseNumbersSel: [],
    caseNumbersList: [],
    caseNumbers: "",
    customerName: "",
    operatorRealNamesSel: [],
    operatorRealNamesList: [],
    operatorRealNames: "",
    deductWay: "",
    date: [
      this.$common.defaultDate("start", 30),
      this.$common.defaultDate("end"),
    ],
  };

  private pickerOptions = {
    disabledDate(time) {
      return time.getTime() > Date.now();
    },
  };

  // 租户切换
  @Watch("userData.selectTenant.tenantName") private updateTenantName() {
    if (!this.userData.selectTenant) return;
    this.formValues.operatorRealNames = this.userData?.realName;
  }

  private mounted() {
    this.formValues.operatorRealNames = this.userData?.realName;
  }

  private handleTagRemove(type) {
    this.$emit("handleTagRemove", type);
  }

  private handleClickFormBatch(type) {
    this.$emit("handleClickFormRuleConfig", type);
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      caseNumbersSel: [],
      caseNumbersList: [],
      caseNumbers: "",
      customerName: "",
      operatorRealNamesSel: [],
      operatorRealNamesList: [],
      operatorRealNames: this.userData?.realName,
      deductWay: "",
      date: [
        this.$common.defaultDate("start", 30),
        this.$common.defaultDate("end"),
      ],
    };
  }
}
</script>
  
<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
</style>