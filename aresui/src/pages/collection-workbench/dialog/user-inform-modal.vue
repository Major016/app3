<template>
  <el-dialog
    title="用户通知"
    :visible.sync="userInformVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="userInformVisible = false"
    append-to-body
    width="600px"
    :before-close="onBeforeClose"
    data-area-id="387"
    :data-area-attach-value="caseNumber"
  >
    <span style="color: #169bd5">材料凭证</span>
    <el-divider></el-divider>
    <el-form
      ref="form"
      size="mini"
      :rules="userInformRules"
      :model="userInformForm"
      label-width="80px"
    >
      <el-form-item label="事项:" prop="paramCode">
        <el-radio-group
          v-model="userInformForm.paramCode"
          @change="handleRadioChange"
        >
          <el-radio
            v-for="v in userInfoModalData"
            :key="v.paramCode"
            :label="v.paramCode"
          >
            {{ v.paramName }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="内容:" prop="desc">
        <el-input
          disabled
          type="textarea"
          v-model="userInformForm.desc"
          :autosize="{ minRows: 4, maxRows: 6 }"
        />
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button size="mini" @click="userInformVisible = false" class="bgf" data-btn-id="389">
        取 消
      </el-button>
      <el-button size="mini" type="primary" @click="handleSubmitForm" data-btn-id="388">
        确 定
      </el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Watch, Ref, Prop } from "vue-property-decorator";

@Component
export default class PreviewImage extends Vue {
  @Prop({ type: Array, default: () => [] }) private userInfoModalData;
  @Prop({ default: '' }) private caseNumber;

  @Ref("form") private formRef!: HTMLFormElement;

  private userInformVisible = false;

  private userInformForm = {
    paramCode: "",
    desc: "",
  };

  private userInformRules = {
    paramCode: [
      {
        required: true,
        message: "请选择事项",
        trigger: "change",
      },
    ],
    desc: [
      {
        required: true,
        message: "请输入内容",
        trigger: "change",
      },
    ],
  };

  @Watch("userInformVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.formRef.resetFields();
    }
  }

  private handleRadioChange(value) {
    const item = this.userInfoModalData.find(
      (item) => item.paramCode === value
    );
    this.userInformForm.desc = item.description;
  }

  private handleSubmitForm() {
    this.formRef.validate((valid) => {
      if (valid) {
        this.$emit("handleUsersInfoSubmit", this.userInformForm.paramCode);
      }
    });
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 387, xBtnId: 390, xAreaAttachValue: this.caseNumber });
  }
}
</script>

<style lang="less" scoped>
</style>
