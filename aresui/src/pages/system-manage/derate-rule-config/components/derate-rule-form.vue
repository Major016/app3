<template>
  <data-form
    ref="ruleForm"
    :model="formValues"
    @onSearch="handleClickSearch"
    @handleResetForm="handleResetForm"
    autoSearch
  >
    <template slot="inputs">
      <el-form-item
        label="规则代码:"
        :prop="
          formValues.ruleCodeSel && formValues.ruleCodeSel.length
            ? 'ruleCodeSel'
            : 'ruleCode'
        "
      >
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.ruleCodeSel"
          v-if="formValues.ruleCodeSel && formValues.ruleCodeSel.length"
          @remove-tag="handleTagRemove('ruleCode')"
        />
        <el-input
          placeholder="请输入内容"
          v-model.trim="formValues.ruleCode"
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('ruleCode')"
          ></i>
        </el-input>
      </el-form-item>

      <el-form-item
        label="规则名称:"
        :prop="
          formValues.ruleNameSel && formValues.ruleNameSel.length
            ? 'ruleNameSel'
            : 'ruleName'
        "
      >
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.ruleNameSel"
          v-if="formValues.ruleNameSel && formValues.ruleNameSel.length"
          @remove-tag="handleTagRemove('ruleName')"
        />
        <el-input
          placeholder="请输入内容"
          v-model="formValues.ruleName"
          clearable
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('ruleName')"
          ></i>
        </el-input>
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
</template>
      
      
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";

export interface FormValues {
  ruleCodeSel: [];
  ruleCodeList: [];
  ruleCode: string;
  ruleNameSel: [];
  ruleNameList: [];
  ruleName: string;
  status?: number;
}

@Component
export default class DerateRuleForm extends Vue {
  private formValues: FormValues = {
    ruleCodeSel: [],
    ruleCodeList: [],
    ruleCode: "",
    ruleNameSel: [],
    ruleNameList: [],
    ruleName: "",
    status: undefined,
  };

  private batchConfigVisible = false;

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

  private handleResetForm() {
    this.formValues = {
      ruleCodeSel: [],
      ruleCodeList: [],
      ruleCode: "",
      ruleNameSel: [],
      ruleNameList: [],
      ruleName: "",
      status: undefined,
    };
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleTagRemove(type) {
    this.$emit("handleTagRemove", type);
  }

  private handleClickFormBatch(type) {
    this.$emit("handleClickFormRuleConfig", type);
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