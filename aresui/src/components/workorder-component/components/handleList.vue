<template>
  <section class="order-handle-list">
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column prop="handleTypeDesc" label="处理类型">
      </el-table-column>
      <el-table-column
        prop="handleTime"
        :formatter="(row) => $filter.dateTimeFormat(row.handleTime)"
        label="处理时间"
      >
      </el-table-column>
      <el-table-column prop="contactMobile" label="联系号码"> </el-table-column>
      <el-table-column prop="contactResult" label="处理结果"> </el-table-column>
      <el-table-column
        prop="handleResult"
        label="处理意见"
        show-overflow-tooltip
      >
      </el-table-column>
      <el-table-column prop="operatorName" label="处理人"> </el-table-column>
      <el-table-column prop="callRecordId" label="操作" width="250">
        <template slot-scope="scope">
          <div>
            <el-button
              v-if="curPlayIdx != scope.$index && scope.row.isPlay"
              @click="playRecord(scope)"
              type="text"
              size="mini"
              style="font-size: 14px"
              v-auth="auth"
              >播放录音</el-button
            >
            <audios
              ref="audio-el"
              v-auth="auth"
              v-if="curPlayIdx === scope.$index && scope.row.isPlay"
            />
            <el-button
              @click="downFile(scope)"
              v-auth="auth"
              type="text"
              size="mini"
              style="font-size: 14px"
              v-if="scope.row.isDownload"
            >
              下载</el-button
            >
          </div>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      :current-page="page"
      layout="total, sizes, prev, pager, next, jumper"
      :page-size="size"
      :page-sizes="pageSizeOpts"
      :total="total"
      @current-change="pageIndexChange"
      @size-change="pageSizeChange"
      size="small"
      style="margin: 10px 0; text-align: right"
    ></el-pagination>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import axios from "axios";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Prop, Watch } from "vue-property-decorator";
import Audios from "~/components/component-audio/audios.vue";
import { State } from "vuex-class";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { getAuthBtn } from "./workorderForm.vue";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";

@Component({
  components: {
    Audios,
  },
})
export default class HandleHistory extends Vue {
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;

  @Prop({ type: Object, default: {} }) private row;
  @Prop({ type: String, default: "" }) private position;

  @State private userData;

  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];
  private tableData: any = [];
  private curPlayIdx: any = -1;
  private phoneRecordSid = "";

  private get auth() {
    return getAuthBtn(this.position);
  }

  private getList() {
    this.caseWorkorderPageService
      .getOrderRecordList({
        bpmNo: this.row?.bpmNo,
        page: this.page,
        size: this.size,
      })
      .subscribe((data) => {
        if (data && data.content) {
          this.tableData = data.content || [];
          this.total = data.totalElements || 0;
        } else {
          this.$message.error(data.msg);
        }
      });
  }

  private mounted() {
    this.resetData();
    this.getList();
  }

  private getResponse(res) {
    const el: any = this.$refs["audio-el"];
    if (el) {
      el.initSound(res, true);
    }
  }

  private getRecordFile(id) {
    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    //配置请求方式、请求地址以及是否同步

    xhr.open(
      "post",
      `${app.url.server}api/PlcCallRecordController/getCallRecordFile`,
      true
    );

    //设置请求结果类型为blob
    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");
    xhr.setRequestHeader("X-UserToken", token);
    xhr.responseType = "blob";
    const data: any = {
      id,
    };
    xhr.send(JSON.stringify(data));
    //请求成功回调函数
    xhr.onload = function (e) {
      if (this.status === 200) {
        //请求成功
        //获取blob对象地址，并把值赋给容器
        getResponse(this.response);
      }
    };
  }

  private playRecord(scope) {
    this.getRecordFile(scope.row.callRecordId);
    this.curPlayIdx = scope.$index;
    this.phoneRecordSid = scope.row.callRecordId;
  }

  private downFile(scope) {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";

    axios({
      url: `${app.url.server}api/workOrder/download?fileIdEn=${scope.row.downloadFileId}`,
      method: "GET",
      headers: {
        "X-UserToken": token,
        "Content-Type": "application/json",
      },
      responseType: "blob",
    })
      .then((response) => {
        const contentDisposition = response.headers["content-disposition"];
        let fileName = "default.zip"; // 默认文件名
        if (contentDisposition) {
          const fileNameMatch = contentDisposition.split('=');
          if (fileNameMatch.length === 2) {
            fileName = decodeURIComponent(fileNameMatch[1]); // 解码文件名
          }
        }
        const blob = new Blob([response.data], { type: "application/zip" });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();

        // 释放 URL 对象
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);

        this.$message.success("下载成功!");
      })
      .catch((error) => {
        console.error("下载失败:", error);
        this.$message.error("下载失败，请稍后再试！");
      });
  }

  private judge(data) {
    return (
      typeof data !== "undefined" &&
      data !== "" &&
      data !== null &&
      data.indexOf("-") !== -1
    );
  }

  private resetData() {
    this.tableData = [];
    this.page = 1;
    this.size = 10;
    this.total = 0;
    this.pageSizeOpts = [10, 20, 30, 50];
  }

  private pageIndexChange(val) {
    this.page = val;
    this.getList();
  }

  private pageSizeChange(val) {
    this.size = val;
    this.getList();
  }
}
</script>
<style lang="less" scoped>
.order-handle-list {
  padding-left: 100px;
}
</style>
