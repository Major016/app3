<template>
  <div class="copy-modal">
    <el-dialog
      title="复制"
      :center="true"
      :visible.sync="copyModalVisible"
      width="550px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form
        :model="ruleForm"
        :rules="rules"
        ref="modalFormRef"
        label-width="100px"
      >
        <el-form-item label="角色名称:" prop="roleName">
          <el-input placeholder="请输入角色名称" v-model="ruleForm.roleName" />
        </el-form-item>
        <el-form-item label="状态:" prop="roleStatus">
          <el-select
            v-model="ruleForm.roleStatus"
            clearable
            placeholder="请选择状态"
          >
            <el-option
              v-for="item in options"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述:" prop="description">
          <el-input
            style="width: 300px"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
            v-model="ruleForm.description"
          />
        </el-form-item>
      </el-form>
      <div class="text">
        点击"提交"后，系统会将复制的角色权限赋予角色，若调整请至列表页选择该角色修改！
      </div>
      <div class="operate-btns">
        <el-button class="bgf" @click="copyModalVisible = false">
          取消
        </el-button>
        <el-button @click="handleModalConfirm"> 提交 </el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Ref, Watch } from "vue-property-decorator";
@Component
export default class CopyModal extends Vue {
  @Prop({ type: Number, default: undefined }) private sourceRoleId;

  @Ref("modalFormRef") private modalFormRef;
  
  private ruleForm = {
    roleName: "",
    roleStatus: "",
    description: "",
  };

  private options = [
    {
      value: "ENABLED",
      label: "启用",
    },
    {
      value: "DISABLED",
      label: "停用",
    },
  ];

  private rules = {
    roleName: [
      { required: true, message: "角色名称不能为空", trigger: "change" },
    ],
    roleStatus: [
      { required: true, message: "状态不能为空", trigger: "change" },
    ],
  };

  private copyModalVisible = false;

  @Watch("copyModalVisible") private changeVisible(newVal, oldVal) {
    if (!newVal) this.modalFormRef.resetFields();
  }

  private handleModalConfirm() {
    this.modalFormRef.validate((valid: any) => {
      if (valid) {
        this.$emit("handleCopyModalConfirm", {
          ...this.ruleForm,
          sourceRoleId: this.sourceRoleId,
        });
      }
    });
  }
}
</script>
  
<style lang="less" scoped>
.text {
  display: flex;
  justify-content: center;
  font-size: 12px;
  margin-bottom: 40px;
  color: crimson;
}
.operate-btns {
  display: flex;
  justify-content: center;
}
</style>