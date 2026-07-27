<template>
    <el-dialog
      @close="handleClickClose"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="batchConfigVisible"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="batchConfigVisible">
        支持输入多条数据，每行一条，最多500条！
        <el-input
          type="textarea"
          :rows="5"
          v-model="fitleValue.value"
          @input="countLimit = false"
        />
        <p v-if="countLimit" style="color: red">
          已输入{{
            fitleValue.value.split("\n")
              ? fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons" style="text-align: right">
          <el-button size="small" @click="handleClickClose" class="bgf">
            取消
          </el-button>
          <el-button size="small" @click="handleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </template>
        
        
    <script lang="ts">
  import { Vue, Component, Prop } from "vue-property-decorator";
  
  interface Values {
    value: string;
    title: string;
    type: string;
    code: string;
  }
  
  @Component
  export default class BatchConfigModal extends Vue {
    private fitleValue: Values = {
      value: "",
      title: "",
      type: "",
      code: "",
    };
  
    private countLimit = false;
  
    private batchConfigVisible = false;
  
    private handleClickClose() {
      this.batchConfigVisible = false;
      this.fitleValue.value = "";
      this.countLimit = false;
    }
  
    private handleValueConfirm() {
      const list: string[] = this.fitleValue?.value?.split("\n").filter((i) => i);
      if (list.length > 500) {
        this.countLimit = true;
        return;
      }
      if (!list || !list.length) {
        return;
      }
      this.$emit("handleBatchConfigConfirm", list);
    }
  }
  </script>
        
  <style lang="less" scoped>
  </style>