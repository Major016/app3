<template>
  <div class="ai-parameter-configuration-config-form">
    <data-form
      ref="ruleForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item label-width="90px" label="队列:" prop="queueCode">
          <el-select
            class="select-multiple-tag"
            v-model="formValues.queueCode"
            multiple
            clearable
            filterable
          >
            <el-option
              v-for="item in queueCodeOptions"
              :key="item.queueCode"
              :label="item.queueName"
              :value="item.queueCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label-width="90px" label="选案模式:" prop="mode">
          <el-select clearable v-model="formValues.mode" placeholder="请选择">
            <el-option
              v-for="item in modeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label-width="90px" label="状态:" prop="status">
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

  @Prop({
    type: Array,
    default: () => [],
  })
  private queueCodeOptions;

  private formValues = {
    queueCode: [],
    mode: "",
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

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      queueCode: [],
      mode: "",
      status: "",
    };
  }
}
</script>

<style lang="less">
.select-multiple-tag {
  .el-input {
    height: auto !important;
  }
}
</style>