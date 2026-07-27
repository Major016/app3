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
    <div class="page" v-if="batchConfigVisible">
      <el-form
        :model="fitleValue"
        :rules="
          ['批量分配', '批量移除'].includes(fitleValue.title) ? rules : ''
        "
        ref="form"
      >
        <el-form-item :label="modalDescription" prop="value">
          <el-input
            type="textarea"
            :rows="5"
            v-model="fitleValue.value"
            @input="countLimit = false"
          />
        </el-form-item>
      </el-form>

      <p v-if="countLimit" style="color: red">
        已输入{{
          fitleValue.value.split("\n")
            ? fitleValue.value.split("\n").length
            : ""
        }}条, 超出最大限制{{ inputLength }}条。
      </p>
      <div class="confirm-button" style="text-align: right">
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
  @Prop({ type: Number, default: 500 }) private inputLength;
  @Prop({ type: String, default: "" }) private modalDescription;

  private fitleValue: Values = {
    value: "",
    title: "",
    type: "",
    code: "",
  };

  private rules = {
    value: [{ required: true, validator: this.validatorText, trigger: "change" }],
  };

  private countLimit = false;

  private batchConfigVisible = false;

  private handleClickClose() {
    this.batchConfigVisible = false;
    this.fitleValue.value = "";
    this.countLimit = false;
  }

  private validatorText(rule, value, callback) {
    if (value) {
      if (value.split("\n").length <= this.inputLength) {
        callback();
      } else {
        callback(new Error(`至多支持${this.inputLength}条记录，请重新填写!`));
      }
    } else {
      callback(new Error("请输入用户名"));
    }
  }

  private handleValueConfirm() {
    (this.$refs["form"] as any).validate((valid) => {
      if (valid) {
        const list: string[] = this.fitleValue?.value
          ?.split("\n")
          .filter((i) => i);
        if (list.length > this.inputLength) {
          this.countLimit = true;
          return;
        }
        if (!list || !list.length) {
          return;
        }
        this.$emit("handleBatchConfigConfirm", list, this.fitleValue.title);
      }
    });
  }
}
</script>
      
<style lang="less" scoped>
</style>