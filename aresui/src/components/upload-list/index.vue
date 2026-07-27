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
              <span class="error-text">上传失败！</span>
            </div>
          </div>
          <div class="hover-delete" v-if="file.status !== 'uploading'">
            <i
              v-if="file.status === 'success'"
              style="cursor: pointer"
              class="el-icon-download"
              @click="handleClickDownload(file.response.data.fileId, file.name)"
            ></i>
            <i class="el-icon-close" @click="handleDelete(file)"></i>
          </div>
        </div>
      </div>
      <div
        class="familiarity-query"
        v-if="isImageFile(file.name) && file.status === 'success'"
        @click="handleSimilarityQuery(file)"
      >
        <a>相似度查询</a>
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
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="similarityDialog"
      append-to-body
      title="相似度查询"
      width="700px"
      destroy-on-close
    >
      <similarity-query
        v-if="similarityDialog"
        scene="减免申请"
        @close="similarityDialog = false"
        :similarityList="similarityList"
      />
    </el-dialog>
  </div>
</template>
  <script lang="ts">
import axios from "axios";
import { Vue, Component, Prop } from "vue-property-decorator";
import { Dependencies, Inject } from "~/core/decorator";
import { StorageService } from "~/utils/storage.service";
import { DerateApplyModalService } from "~/services/collection-workbench/derate-apply-modal.service";
import SimilarityQuery from "~/components/similarity-query/index.vue";
import { fileDownload } from "~/utils/fileDownload";
import { NetService } from "~/utils/net.service";

@Component({
  components: { SimilarityQuery },
})
export default class UploadList extends Vue {
  @Dependencies(DerateApplyModalService)
  private derateApplyModalService: DerateApplyModalService;
  @Inject(NetService)
  private netService: NetService;
  @Prop({ type: Array, default: () => [] }) private fileList;
  @Prop() private uid;
  private similarityDialog = false;
  private similarityList: any = [];

  private parsePercentage(val) {
    return parseInt(val, 10);
  }

  private handleDelete(file) {
    this.$emit("handleDelete", file);
  }

  private handleClickDownload(id, name) {
    this.derateApplyModalService.downloadFile({ id }).subscribe((res) => {
      if (res !== 422 && res !== 500) {
        fileDownload(res, name);
      }
    });
  }

  private isImageFile(fileName: string): boolean {
    if (!fileName) return false;
    const extension = fileName.split(".").pop()?.toLowerCase() || "";
    return ["jpg", "jpeg", "png"].includes(extension) && this.uid;
  }

  private handleSimilarityQuery(file) {
    const formData = new FormData();
    formData.append("file", file.raw);
    formData.append("scene", "减免申请");
    formData.append("uid", this.uid || "");
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    this.netService.setGlobalLoading({ start: true });
    axios({
      url: "/ares/api/aiModel/view/similarity/file",
      method: "post",
      data: formData,
      headers: {
        "Content-Type": "multipart/form-data",
        "X-UserToken": token,
      },
    })
      .then((res) => {
        this.netService.setGlobalLoading({ start: false });
        if (typeof res === "number") return;
        this.similarityList = res.data || [];
        this.similarityDialog = true;
      })
      .catch((error) => {
        this.netService.setGlobalLoading({ start: false });
        if (error.response) {
          const responseData = error.response.data;
          const errorMessage: any =
            responseData.message ||
            responseData.error ||
            responseData.msg ||
            error.response.statusText ||
            "接口异常";
          this.$message.error(`${errorMessage}`);
        } else {
          this.$message.error("接口异常");
        }
      });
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
  width: 60%;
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
.familiarity-query {
  margin-left: 10px;
  display: inline-block;
  width: 100px;
}
</style>


