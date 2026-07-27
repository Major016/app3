<template>
  <div class="modal-detail">
    <el-dialog
      title="赋强公证异常处理"
      :visible.sync="modalVisible"
      width="53%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
    >
      <section class="component">
        <el-form
          ref="modalForm"
          :rules="rules"
          :model="form"
          label-width="120px"
        >
          <el-form-item label=" ">
            <span>协商还款赋强公证流程异常</span>
          </el-form-item>

          <el-form-item label="异常原因:">
            <el-input
              disabled
              type="textarea"
              :rows="3"
              maxlength="500"
              show-word-limit
              v-model="form.textarea"
            />
          </el-form-item>

          <el-form-item label="请选择处理方案:" prop="type">
            <el-radio-group v-model="form.type">
              <el-radio label="RETRY"
                >重新发起本次协商还款的赋强公证流程</el-radio
              >
              <el-radio label="SET_FAIL">将本次协商还款置为失败</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>

        <div class="confirm-button">
          <el-button class="bgf" @click="modalVisible = false">
            取消
          </el-button>
          <el-button @click="handleClickSubmit"> 确认 </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
  <script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { IntegratedManagement } from "~/services/integrated-management/extension-query";
import { Dependencies } from "~/core/decorator";

@Component
export default class ModalDetail extends Vue {
  @Dependencies(IntegratedManagement)
  private integratedManagement: IntegratedManagement;

  private rowData: any = {};
  private modalVisible = false;

  private form = {
    textarea: "",
    type: "",
  };

  private rules = {
    type: [{ required: true, message: "请选择", trigger: "change" }],
  };

  @Watch("modalVisible") private changeRoute(value) {
    if (!value) {
      this.form = {
        textarea: "",
        type: "",
      };
    }
  }

  private async handleClickSubmit() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      ).validate();
      if (valid) {
        this.integratedManagement
          .repaymentNotaryRetry({
            negotiateNo: this.rowData.negotiateNo,
            type: this.form.type,
          })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.modalVisible = false;
              this.$emit("getList");
            }
          });
      }
    } catch (error) {
      console.log("error", error);
    }
  }
}
</script>
    
<style lang="less" scoped>
.content {
  display: flex;
  justify-content: center;
  font-weight: normal;
}
</style>
  
  
  
  