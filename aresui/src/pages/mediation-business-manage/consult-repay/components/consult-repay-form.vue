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
        label="客户号:"
        :prop="
          formValues.caseNumberSel && formValues.caseNumberSel.length
            ? 'caseNumberSel'
            : 'caseNumber'
        "
      >
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.caseNumberSel"
          v-if="formValues.caseNumberSel && formValues.caseNumberSel.length"
          @remove-tag="handleTagRemove('caseNumber')"
        />
        <el-input
          placeholder="请输入内容"
          v-model.trim="formValues.caseNumber"
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('caseNumber')"
          ></i>
        </el-input>
      </el-form-item>
      <el-form-item label="客户姓名:" prop="customerName">
        <el-input
          placeholder="请输入客户姓名"
          v-model="formValues.customerName"
          clearable
        >
        </el-input>
      </el-form-item>
      <el-form-item label="渠道客户标识:" prop="channelCustNo">
        <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model="formValues.channelCustNoSel"
          v-if="
            formValues.channelCustNoSel && formValues.channelCustNoSel.length
          "
          @remove-tag="handleTagRemove('channelCustNo')"
        />
        <el-input
          placeholder="请输入内容"
          v-model.trim="formValues.channelCustNo"
          v-else
        >
          <i
            class="el-icon-notebook-2"
            slot="suffix"
            @click="handleClickFormBatch('channelCustNo')"
          ></i>
        </el-input>
      </el-form-item>
      <el-form-item label="申请人名称:" prop="applyName">
        <el-input
          placeholder="请输入申请人名称"
          v-model="formValues.applyName"
          clearable
        >
        </el-input>
      </el-form-item>
      <!-- <el-form-item label="案件状态:" prop="caseStatus">
        <el-select
          clearable
          v-model="formValues.caseStatus"
          placeholder="请选择"
        >
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData('MedCaseStatus')"
          ></el-option>
        </el-select>
      </el-form-item> -->
      <el-form-item label="协商日期：" prop="consultDate">
        <el-date-picker
          :editable="false"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          type="daterange"
          v-model="formValues.consultDate"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="协商还款状态:" prop="repayStatus">
        <el-select
          clearable
          v-model="formValues.repayStatus"
          placeholder="请选择"
        >
          <el-option
            :key="index"
            :label="name"
            :value="code"
            v-for="{ index, name, code } in $dict.getDictData(
              'ConsultRepayStatus'
            )"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间：" prop="createdAt">
        <el-date-picker
          :editable="false"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          type="daterange"
          v-model="formValues.createdAt"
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
    caseNumberSel: [],
    caseNumberList: [],
    channelCustNoSel: [],
    channelCustNoList: [],
    caseNumber: "",
    customerName: "",
    channelCustNo: "",
    applyName: "",
    repayStatus: "",
    consultDate: [],
    createdAt: [],
  };

  private handleResetForm() {
    this.formValues = {
      caseNumberSel: [],
      caseNumberList: [],
      channelCustNoSel: [],
      channelCustNoList: [],
      caseNumber: "",
      customerName: "",
      channelCustNo: "",
      applyName: "",
      repayStatus: "",
      consultDate: [],
      createdAt: [],
    };
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleTagRemove(type) {
    this.$emit("handleTagRemove", type);
  }

  private handleClickFormBatch(type) {
    this.$emit("handleClickFormBatch", type);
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
