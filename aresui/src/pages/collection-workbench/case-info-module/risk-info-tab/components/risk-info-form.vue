<template>
  <div class="risk-info-form">
    <data-form
      ref="ruleForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
      :traceValues="traceValues"
    >
      <template slot="inputs">
        <el-form-item label="发起时间:" prop="date">
          <el-date-picker
            v-model="formValues.date"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="账户类型:" prop="businessTypes">
          <el-select
            size="small"
            multiple
            collapse-tags
            clearable
            v-model="formValues.businessTypes"
          >
            <el-option
              v-for="(item, index) in businessTypesOptions"
              :key="index"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="调额场景:" prop="scenes">
          <el-select
            size="small"
            multiple
            collapse-tags
            clearable
            v-model="formValues.scenes"
          >
            <el-option
              v-for="(item, index) in scenesOptions"
              :key="index"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="调额额度类型:" prop="types">
          <el-select
            size="small"
            multiple
            collapse-tags
            clearable
            v-model="formValues.types"
          >
            <el-option
              v-for="(item, index) in typesOptions"
              :key="index"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Values } from "../index.vue";

@Component
export default class RiskInfoForm extends Vue {
  @Prop({ type: Array, default: () => [] }) private businessTypesOptions;

  @Prop({ type: Array, default: () => [] }) private scenesOptions;

  @Prop({ type: Array, default: () => [] }) private typesOptions;

  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private formValues: Values = {
    date: [
      this.$common.defaultDate("start", 30),
      this.$common.defaultDate("end"),
    ],
    businessTypes: [],
    scenes: [],
    types: [],
  };

  @Watch("businessTypesOptions", { immediate: true })
  private changeBusinessTypes(newVal, lodVal) {
    if (newVal) {
      this.formValues.businessTypes = [
        "HB_MICROCREDIT_LV1",
        "BUSINESS_LOAN",
        "CASH",
        "BALANCE_TRANSFER",
      ];
    }
  }

  @Watch("typesOptions", { immediate: true })
  private changeTypesOptions(newVal, lodVal) {
    if (newVal) {
      this.formValues.types = [
        "TEMP_LIMIT_ADD",
        "TEMP_LIMIT_UPDATE",
        "TEMP_LIMIT_DEL",
        "MARKETING",
        "MARKETING_OPERATION",
        "PERPETUAL;NORMAL;FORCE_RECOVER;",
      ];
    }
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues.date = [
      this.$common.defaultDate("start", 30),
      this.$common.defaultDate("end"),
    ];
  }
}
</script>

<style lang="less" scoped>
</style>
