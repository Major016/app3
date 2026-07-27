<template>
  <div class="ai-support-strategy-config-form">
    <data-form
      ref="ruleForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item label="AI辅助策略名称:" prop="name">
          <el-input placeholder="请输入" clearable v-model="formValues.name" />
        </el-form-item>
        <el-form-item label="AI外呼模版代码:" prop="templateCode">
          <el-input
            placeholder="请输入"
            clearable
            v-model="formValues.templateCode"
          />
        </el-form-item>
        <el-form-item label="AI外呼模版名称:" prop="templateName">
          <el-input
            placeholder="请输入"
            clearable
            v-model="formValues.templateName"
          />
        </el-form-item>
        <el-form-item label="号码类型:" prop="phoneType">
          <el-select
            clearable
            v-model="formValues.phoneType"
            placeholder="请选择"
          >
            <el-option
              v-for="item in phoneTypeOptions"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选案模式:" prop="mode">
          <el-select clearable v-model="formValues.mode" placeholder="请选择">
            <el-option
              v-for="item in modeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="案件筛选策略:" prop="hengineCode">
          <el-input
            placeholder="请输入"
            clearable
            v-model="formValues.hengineCode"
          />
        </el-form-item>
        <el-form-item label="拨打模式:" prop="callMode">
          <el-select
            clearable
            v-model="formValues.callMode"
            placeholder="请选择"
          >
            <el-option
              v-for="item in callModeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item
          v-if="formValues.callMode === 'TMG'"
          label="定时拨打时间:"
          prop="callTime"
        >
          <el-time-picker
            format="HH:mm"
            value-format="HH:mm"
            v-model="formValues.callTime"
            placeholder="任意时间点"
          />
        </el-form-item>
        <el-form-item label="状态:" prop="status">
          <el-select clearable v-model="formValues.status" placeholder="请选择">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
@Component
export default class AiSupportStrategyConfigTable extends Vue {
  @Prop({
    type: Array,
    default: () => [],
  })
  private phoneTypeOptions;

  private formValues = {
    name: "",
    templateCode: "",
    templateName: "",
    phoneType: "",
    mode: "",
    hengineCode: "",
    callMode: "",
    callTime: "",
    status: "",
  };

  private statusOptions = [
    {
      value: "ENABLE",
      label: "启用",
    },
    {
      value: "DISABLE",
      label: "停用",
    },
  ];

  private modeOptions = [
    {
      value: "MANUAL",
      label: "手动选案",
    },
    {
      value: "STRATEGY",
      label: "策略选案",
    },
  ];

  private callModeOptions = [
    {
      value: "STAT",
      label: "立即拨打",
    },
    {
      value: "TMG",
      label: "定时拨打",
    },
  ];

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      name: "",
      templateCode: "",
      templateName: "",
      phoneType: "",
      mode: "",
      hengineCode: "",
      callMode: "",
      callTime: "",
      status: "",
    };
  }
}
</script>

<style lang="less" scoped>
</style>