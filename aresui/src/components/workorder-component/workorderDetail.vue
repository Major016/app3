<template>
  <!-- 数禾-工单管理-工单详情 -->
  <section class="page workorder-detail" v-loading="loading">
    <IntroTitle>工单详情</IntroTitle>
    <!-- 催收转办，投诉安抚 -->
    <div
      v-if="
        info.row.orderType === 'COMPLAINT_APPEASEMENT' ||
        info.row.orderType === 'COLLECTION_TRANSFER'
      "
    >
      <div class="show-more-info">
        <el-link
          type="primary"
          @click="showHistoryOrderFun"
          class="mr20"
          :underline="false"
          :data-btn-id="traceValues.historyOrder"
          >历史工单</el-link
        >
        <el-link
          type="primary"
          @click="showOrderIntro = true"
          :underline="false"
          >{{ orderTypeMap.get(info.row.specialOrderType) }}</el-link
        >
      </div>
      <!-- 详情Form -->
      <workorder-form
        ref="workorderForm"
        :status="info.status"
        position="workOrder"
        :row="info.row"
        :traceValues="traceValues"
        @getContactPhone="getContactPhone"
      ></workorder-form>
      <!-- 凭证 -->
      <ImageText v-if="!isOrderType" :rowInfo="info.row" :status="info.status" ></ImageText>
    </div>
    <div v-else>
      <work-ordert-complaint-form
        ref="workorderForm"
        :status="info.status"
        position="workOrder"
        :row="info.row"
        :traceValues="traceValues"
         @getContactPhone="getContactPhone"
      ></work-ordert-complaint-form>
    </div>

    <IntroTitle class="mt20 mb20">处理记录</IntroTitle>
    <handle-list position="workOrder" :row="info.row"></handle-list>

    <IntroTitle class="mt20 mb20">工单处理</IntroTitle>
    <handleWork ref="handleWorkorder" :data="info"></handleWork>

    <div class="dialog-footer">
      <el-button
        class="bg-c-white"
        @click="closeDialog"
        :data-btn-id="traceValues.back"
        >返 回</el-button
      >
      <el-button
        v-if="info.status"
        type="primary"
        @click="submitDialog"
        :data-btn-id="traceValues.submit"
        >提 交</el-button
      >
      <el-button
        type="primary"
        v-auth="1111"
        @click="createQualityInspection"
        v-if="info.row.orderType === 'COMPLAINT_DEAL' && info.status"
        >创建质检单</el-button
      >
    </div>

    <el-dialog
      :visible.sync="showOrderIntro"
      append-to-body
      title="关联订单"
      width="90%"
    >
      <associated-order-tab
        :uid="info.row.uid"
        :caseNumber="info.row.custNo"
      ></associated-order-tab>
    </el-dialog>

    <el-dialog
      :visible.sync="showHistoryOrder"
      append-to-body
      title="历史工单"
      width="60%"
      @close="closeHisroyOrder"
    >
      <order-history
        v-if="showHistoryOrder"
        :uid="info.row.uid"
      ></order-history>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";
import IntroTitle from "~/components/workorder-component/components/introTitle.vue";
import WorkorderForm from "~/components/workorder-component/components/workorderForm.vue";
import workOrdertComplaintForm from "~/components/workorder-component/components/workOrdertComplaintForm.vue";
import ImageText from "~/components/workorder-component/components/ImageText.vue";
import OrderHistory from "~/components/workorder-component/components/orderHistory.vue";
import associatedOrderTab from "~/pages/collection-workbench/case-info-module/associated-order-tab.vue";
import handleList from "~/components/workorder-component/components/handleList.vue";
import { CaseWorkorderPageService } from "~/services/domain-service/case-workorder-page.service";
import handleWork from "~/components/workorder-component/components/handleWork.vue";
import { StorageService } from "~/utils/storage.service";
import axios from "axios";

@Component({
  components: {
    IntroTitle,
    WorkorderForm,
    ImageText,
    OrderHistory,
    handleList,
    handleWork,
    workOrdertComplaintForm,
    associatedOrderTab, // 特殊订单类型描述复用之前的逻辑
  },
})
export default class WorkorderDetail extends Vue {
  @Dependencies(CaseWorkorderPageService)
  private caseWorkorderPageService: CaseWorkorderPageService;
  @Dependencies(PageService) private pageService: PageService;

  /**
   * 被选中的工单信息
   */
  @Prop({ type: Object, required: true })
  private info;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  //  弹窗开关
  private showOrderIntro: boolean = false;
  private showHistoryOrder: boolean = false;
  private loading = false;
  private currContactPhone = '';

  private orderTypeMap: any = new Map([
    ["F", "正常订单"],
    ["C", "含资处和正常订单"],
    ["D", "含法诉和正常订单"],
    ["E", "含资处，法诉和正常订单"],
    ["B", "法诉订单"],
    ["G", "含资处，法诉订单"],
    ["A", "资处订单"],
  ]);

  private isOrderType =
    this.info.row.orderType &&
    this.info.row.orderType === "COMPLAINT_APPEASEMENT";

  @Emit("close")
  private closeDialog() {}

  private createQualityInspection() {
    // 创建质检单
    this.loading = true;
    this.caseWorkorderPageService
      .createQuality({ bpmNo: this.info?.row?.bpmNo })
      .subscribe((data) => {
        this.loading = false;
        if (data && ![422, 500].includes(data)) {
          this.$message.success("操作成功");
        }
      });
  }

  // 当通过工单处理页面拨打的电话，自动脱敏填入被叫号码，脱敏规则展示后两位
  private getContactPhone(phone){
    this.currContactPhone = phone
    const HANDLE_WORKORDER: any = this.$refs["handleWorkorder"];
    HANDLE_WORKORDER.setContactPhone(phone);
  }

  private submit(params) {
    // COLLECTION_TRANSFER——催收转办,COMPLAINT_APPEASEMENT——投诉安抚,COMPLAINT_DEAL——投诉处理,COMPLAINT_FILE_UPLOAD——投诉材料上传
    // 投诉安抚
    if (params.orderType && params.orderType === "COMPLAINT_APPEASEMENT") {
      delete params.contactResult; // 投诉安抚不需要传沟通结果这个字段
      this.caseWorkorderPageService
        .handleWorkOrder(params)
        .subscribe((data) => {
          if (data && data.success) {
            this.closeDialog();
          } else if (data.code !== 200 && data?.msg !== undefined) {
            this.$message.error(data.msg);
          }
        });
    } else {
      // 催收转办，投诉处理，投诉材料上传
      this.caseWorkorderPageService.handleOrder(params).subscribe((data) => {
        if (data && data.success) {
          this.closeDialog();
        } else if (data.code !== 200 && data?.msg !== undefined) {
          this.$message.error(data.msg);
        }
      });
    }
  }

  private submitDialog() {
    const { row } = this.info;
    let params: any = { ...row };
    if (this.info.status) {
      const WORKORDER_FORM: any = this.$refs["workorderForm"];
      let formData: any = null;
      formData = WORKORDER_FORM.checkRule();
      if (formData) {
        params = {
          ...params,
          ...formData,
        };
      } else {
        return false;
      }
    }

    if (this.info.status === "handle") {
      const HANDLE_WORKORDER: any = this.$refs["handleWorkorder"];
      let handleQuery: any = false;
      handleQuery = HANDLE_WORKORDER.checkFrom();
      if (handleQuery) {
        params = {
          ...params,
          ...handleQuery,
        };
        if (
          ["COMPLAINT_FILE_UPLOAD", "COMPLAINT_DEAL"].includes(params.orderType)
        ) {
          // 删除空字符串的字段
          params = Object.keys(params).reduce((acc, key) => {
            if (params[key] !== "") {
              acc[key] = params[key];
            }
            return acc;
          }, {});
        }
      } else {
        return false;
      }
    }

    if (params.reqFileList && params.reqFileList.length > 0 && params?.handleType !== 'CANCEL_WORKER_ORDER') {
      if (params.reqFileList.length > 10) {
        this.$message.error("上传的文件不能超过10个");
        return;
      }
      // 先调用上传接口
      const formData = new FormData();
      params.reqFileList.forEach((file) => {
        formData.append("files", file.raw);
      });
      formData.append("category", "WORK_ORDER_HANDLE_RECORD");
      formData.append("bpmNo", row?.bpmNo);
      const token =
        StorageService.getItem("userToken", StorageService.session) || "";
      this.loading = true;
      axios({
        url: "/aresui/ares/api/uploadFileController/multiple/commonUploadFile",
        method: "post",
        data: formData,
        headers: {
          "Content-Type": "multipart/form-data",
          "X-UserToken": token,
        },
      })
        .then((res) => {
          this.loading = false;
          if (res.status === 200) {
            delete params.reqFileList;
            this.submit({ ...params, fileIdEn: res?.data?.fileIdEn });
          } else {
            this.$message.error("文件上传失败");
          }
        })
        .catch((err) => {
          this.$message.error("文件上传失败");
        });
    } else {
      this.loading = false;
      this.submit(params);
    }
  }

  private editworker() {
    const params = {
      bpmNo: this.info?.row?.bpmNo,
      uid: this.info?.row?.uid,
    };
    this.caseWorkorderPageService.editWorkOrder(params).subscribe((data) => {});
  }

  private closeHisroyOrder() {}

  private showHistoryOrderFun() {
    this.showHistoryOrder = true;
  }
}
</script>
<style lang="less" scoped>
/deep/.isGlay {
  color: #b5b5b5;
  cursor: initial;
}
.dialog-footer {
  text-align: center;
  margin-top: 20px;
}
.dialog-footer {
  .el-button {
    &.bg-c-white {
      background-color: #fff;
      color: #20a0ff;
    }
  }
}
.show-more-info {
  padding: 10px 0;
  text-align: right;
  .mr20 {
    margin-right: 20px;
  }
}

.isshow-remark {
  padding-left: 105px;
}
</style>
