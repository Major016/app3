<template>
  <div class="upload-list__container">
    <div v-for="file in fileList" :key="file.uid" class="upload-list__item">
      <div class="upload-list__item-name">
        <i class="el-icon-tickets file-prev-icon"></i>
        <div class="file-name" :title="file.name">
          <span>{{ file.name }}</span>
        </div>
        <div class="after-icon-box">
          <div class="file-after-icon">
            <div v-if="file.status === 'uploading'">
              {{ parsePercentage(file.percentage) + "%" }}
            </div>
            <div v-else-if="file.status === 'success'">
              <i class="el-icon-success"></i>
            </div>
            <div v-else-if="file.status === 'fail'">
              <i class="el-icon-error"></i>
              <span class="error-text">补充上传失败！</span>
            </div>
          </div>
          <div class="hover-delete" v-if="file.status !== 'uploading'">
            <i class="el-icon-close" @click="handleDelete(file)"></i>
          </div>
        </div>
      </div>
      <el-progress
        class="progress-box"
        v-if="file.status === 'uploading'"
        :type="'line'"
        :stroke-width="2"
        :percentage="parsePercentage(file.percentage)"
        :show-text="false"
      >
      </el-progress>
    </div>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
@Component
export default class UploadList extends Vue {
  @Prop({ type: Array, default: () => [] }) private fileList;

  private parsePercentage(val) {
    return parseInt(val, 10);
  }

  private handleDelete(file) {
    this.$emit("handleDelete", file);
  }
}
</script>
  
<style lang="less" scoped>
.error-text {
  font-size: 13px;
  color: #f66969;
}
.upload-list__container {
  width: 70%;
}
.upload-list__item {
  margin-top: 5px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  position: relative;
  font-size: 12px;
  color: #606266;
  overflow: hidden;
  transition: all 0.5s cubic-bezier(0.55, 0, 0.1, 1);
}
.upload-list__item-name {
  display: flex;
  align-items: center;
  padding: 0 8px;
  height: 100%;
  width: 100%;
  .el-icon-tickets:before {
    font-size: 14px;
  }
}
.file-after-icon,
file-prev-icon,
hover-delete {
  flex-shrink: 0;
}
.after-icon-box {
  display: inline-block;
}
.file-name {
  font-size: 13px;
  flex: 1;
  margin-right: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
  overflow: hidden;
}
.file-prev-icon {
  margin-right: 10px;
}

.progress-box {
  position: absolute;
  left: 0;
  bottom: 0;
  width: 100%;
  transition: all 0.5s cubic-bezier(0.55, 0, 0.1, 1);
}
.hover-delete {
  font-size: 14px;
  display: none;
  .el-icon-close {
    color: #c1cfe0;
    cursor: pointer;
  }
  .el-icon-refresh-right {
    margin-right: 5px;
    cursor: pointer;
  }
}
.upload-list__item-name:hover {
  color: #409eff;
  background: #eff7ff;
  .file-after-icon {
    display: none;
  }
  .hover-delete {
    display: block;
  }
}
.file-after-icon {
  font-size: 14px;
  .el-icon-success {
    color: #7cd4ab;
  }
  .el-icon-error {
    color: #f66969;
  }
}
</style>


