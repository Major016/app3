<template>
  <data-form
    ref="ruleForm"
    :model="formValues"
    @onSearch="handleClickSearch"
    @handleResetForm="handleResetForm"
    autoSearch
  >
    <template slot="inputs">
      <el-form-item label="租户名称:" prop="name">
        <el-input
          placeholder="请输入租户名称"
          v-model="formValues.name"
          clearable
        >
        </el-input>
      </el-form-item>
      <el-form-item label="状态:" prop="status">
        <el-select clearable v-model="formValues.status" placeholder="请选择">
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData('CommonState')"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="业务类型:" prop="type">
        <el-select clearable v-model="formValues.type" placeholder="请选择">
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData(
              'TenantBusinessType'
            )"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="操作时间：" prop="updatedAt">
        <el-date-picker
          :editable="false"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          type="daterange"
          v-model="formValues.updatedAt"
        ></el-date-picker>
      </el-form-item>
    </template>
  </data-form>
</template>

<script lang="ts">
import { Vue, Component } from "vue-property-decorator";

@Component
export default class TenantConfigForm extends Vue {
  private formValues = {
    name: "",
    type: "",
    status: "",
    updatedAt: [],
  };

  private handleResetForm() {
    this.formValues = {
      name: "",
      type: "",
      status: "",
      updatedAt: [],
    };
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }
}
</script>

<style lang="less" scoped>
</style>
