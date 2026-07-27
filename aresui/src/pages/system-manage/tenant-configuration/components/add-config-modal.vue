<template>
  <el-dialog
    title="租户配置"
    :visible.sync="addConfigVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    append-to-body
    @close="addConfigVisible = false"
  >
    <el-form :model="tableModalForm" ref="tableModalFormRef" :rules="rules">
      <el-row>
        <el-col :span="12">
          <el-form-item prop="code" label="租户代码:" label-width="120px">
            <el-input
              :disabled="modalTitle === 'edit' || modalTitle === 'view'"
              class="rule-input"
              clearable
              size="small"
              placeholder="请输入"
              v-model="tableModalForm.code"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item prop="name" label="租户名称:" label-width="120px">
            <el-input
              class="rule-input"
              :disabled="modalTitle === 'view'"
              clearable
              size="small"
              placeholder="请输入"
              v-model="tableModalForm.name"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item prop="type" label="业务类型:" label-width="120px">
            <el-select
              class="rule-input"
              clearable
              size="small"
              :disabled="modalTitle === 'view'"
              v-model="tableModalForm.type"
              placeholder="请选择"
            >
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
        </el-col>
        <el-col :span="12">
          <el-form-item
            prop="integrationMode"
            label="集成方式:"
            label-width="120px"
          >
            <el-select
              :disabled="modalTitle === 'view'"
              class="rule-input"
              clearable
              size="small"
              v-model="tableModalForm.integrationMode"
              placeholder="请选择"
            >
              <el-option
                :key="index"
                :label="name"
                :value="code"
                v-for="{ index, name, code } in $dict.getDictData(
                  'TenantIntegrationMode'
                )"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item prop="status" label="状态:" label-width="120px">
            <el-select
              class="rule-input"
              clearable
              size="small"
              :disabled="modalTitle === 'view'"
              v-model="tableModalForm.status"
              placeholder="请选择"
            >
              <el-option
                :key="index"
                :label="name"
                :value="code"
                v-for="{ index, name, code } in $dict.getDictData(
                  'CommonState'
                )"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <div class="operate-buttons" style="text-align: center">
      <el-button size="small" @click="addConfigVisible = false" class="bgf">
        取消
      </el-button>
      <el-button
        v-if="modalTitle !== 'view'"
        size="small"
        @click="handleModalConfirm"
        >保存</el-button
      >
    </div>
  </el-dialog>
</template>


<script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";

@Component
export default class DerateRuleModal extends Vue {
  @Prop({ default: "" }) private modalTitle;

  @Prop({
    default: () => {},
  })
  private addConfigDetail;

  @Ref("tableModalFormRef") private tableModalFormRef!: HTMLFormElement;

  private tableModalForm = {
    code: "",
    name: "",
    status: undefined,
    integrationMode: undefined,
    type: undefined,
  };

  private addConfigVisible = false;
  private rules = {
    code: [
      {
        required: true,
        message: "请输入租户代码",
        trigger: "change",
      },
    ],
    name: [
      {
        required: true,
        message: "请输入租户名称",
        trigger: "change",
      },
    ],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
    integrationMode: [
      { required: true, message: "请选择集成方式", trigger: "change" },
    ],
    type: [{ required: true, message: "请选择业务类型", trigger: "change" }],
  };

  @Watch("addConfigVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.tableModalFormRef.resetFields();
      this.tableModalForm = {
        code: "",
        name: "",
        status: undefined,
        integrationMode: undefined,
        type: undefined,
      };
    }
  }

  @Watch("addConfigDetail", { immediate: true }) private detailChange(
    newVal,
    oldVal
  ) {
    if (newVal) {
      this.tableModalForm = { ...this.addConfigDetail };
    }
  }

  private handleModalConfirm() {
    this.tableModalFormRef.validate((valid: any) => {
      if (valid) {
        this.$emit("handleModalConfirm", this.tableModalForm);
      }
    });
  }
}
</script>

<style lang="less" scoped>
.rule-input {
  width: 200px;
}
</style>
