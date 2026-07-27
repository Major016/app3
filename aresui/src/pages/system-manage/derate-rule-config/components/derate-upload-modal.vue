<template>
  <el-dialog
    title="减免账户月度数据上传"
    :center="true"
    :visible.sync="batchUploadVisible"
    width="700px"
    @close="batchUploadVisible = false"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
  >
    <el-form ref="numberValidateForm" label-width="100px" class="demo-ruleForm">
      <el-form-item label="上传文件:">
        <div class="operation-content">
          <el-upload
            ref="upload"
            action="#"
            :limit="1"
            accept=".xls, .xlsx"
            :on-change="handleChange"
            :on-remove="handleRemove"
            :file-list="fileList"
            :auto-upload="false"
          >
            <el-button slot="trigger" size="small" type="primary">
              选取文件
            </el-button>
          </el-upload>
          <el-button
            type="text"
            class="btn"
            size="small"
            @click="handleClickDownload"
          >
            下载导入模板
          </el-button>
        </div>
        <div style="float: left; margin-right: 15px; margin-top: 7px">
          <el-radio-group v-model="uploadType">
            <el-radio label="addition">追加</el-radio>
            <el-radio label="cover">覆盖</el-radio>
          </el-radio-group>
        </div>
      </el-form-item>
    </el-form>
    <div class="operate-buttons" style="text-align: right">
      <el-button size="small" @click="batchUploadVisible = false" class="bgf">
        取消
      </el-button>
      <el-button size="small" @click="handleUploadConfirm">确定</el-button>
    </div>
  </el-dialog>
</template>
<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";

@Component
export default class DerateRuleTable extends Vue {
  private batchUploadVisible = false;
  private fileList: any[] = [];
  private uploadType = "";

  private handleUploadConfirm() {
    if (this.fileList.length === 0) return this.$message.info("请选择文件");
    if (!this.uploadType) return this.$message.info("请选择类型");
    const formData = new FormData();
    formData.append("file", this.fileList[0].raw);
    formData.append("type", this.uploadType);
    this.$emit("handleUploadConfirm", formData);
  }

  private handleClickDownload() {
    this.$emit("handleClickDownload");
  }

  private handleChange(file, fileList) {
    this.fileList = fileList;
  }

  private handleRemove(file, fileList) {
    this.fileList = fileList;
  }

  @Watch("batchUploadVisible") private changeModalVisible(newVal, oldVal) {
    if (!newVal) {
      this.fileList = [];
      this.uploadType = "";
    }
  }
}
</script>
      
<style lang="less" scoped>
.operation-content {
  width: 100%;
  display: flex;
  align-items: center;
  position: relative;

  .btn {
    margin-left: 20px;
    position: absolute;
    left: 100px;
    top: 0;
  }
}

.dialog-footer {
  margin-top: 40px;
  text-align: center;
}

.msg {
  margin-top: 20px;
}
</style>