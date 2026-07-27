<template>
  <div class="extension-query-form">
    <data-form
      ref="derateForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item
          label-width="125px"
          label="协商还款发起人姓名:"
          :prop="
            formValues.applyNamesSel && formValues.applyNamesSel.length
              ? 'applyNamesSel'
              : 'applyNames'
          "
        >
          <el-select
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="formValues.applyNamesSel"
            v-if="formValues.applyNamesSel && formValues.applyNamesSel.length"
            @remove-tag="handleTagRemove('applyNames')"
          />
          <el-input
            placeholder="请输入"
            v-model="formValues.applyNames"
            v-else
          >
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="handleClickFormBatch('applyNames')"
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
            placeholder="请输入"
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
        <el-form-item label="客户姓名:" prop="name">
          <el-input
            placeholder="请输入"
            v-model="formValues.name"
            clearable
          />
        </el-form-item>
        <el-form-item label="协商还款订单号:" prop="orderNo">
          <el-input
            placeholder="请输入"
            v-model="formValues.orderNo"
            clearable
          />
        </el-form-item>
        <el-form-item label="BPM审批单号:" prop="bpmNo">
          <el-input
            placeholder="请输入"
            v-model="formValues.bpmNo"
            clearable
          />
        </el-form-item>
        <el-form-item label-width="125px" label="协商还款发起时间:" prop="date">
          <el-date-picker
            v-model="formValues.date"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item label="状态:" prop="status">
          <el-select v-model="formValues.status" clearable placeholder="请选择">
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
export default class Form extends Vue {
  @Prop({
    default: () => [],
  })
  private statusOptions;

  private formValues = {
    applyNames: "",
    applyNamesSel: [],
    applyNamesList: [],
    caseNumbersSel: [],
    caseNumbersList: [],
    caseNumbers: "",
    name: "",
    orderNo: "",
    bpmNo: "",
    date: [],
    status: "",
  };

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleTagRemove(type) {
    this.$emit("handleTagRemove", type);
  }

  private handleClickFormBatch(type) {
    this.$emit("handleClickFormRuleConfig", type);
  }

  private handleResetForm() {
    this.formValues = {
      applyNames: "",
      applyNamesSel: [],
      applyNamesList: [],
      caseNumbersSel: [],
      caseNumbersList: [],
      caseNumbers: "",
      name: "",
      orderNo: "",
      bpmNo: "",
      date: [],
      status: "",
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