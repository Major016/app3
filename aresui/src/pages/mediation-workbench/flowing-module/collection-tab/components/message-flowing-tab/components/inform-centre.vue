<!-- 短信流水 -->
<template>
  <div
    class="tab-wrapper"
    ref="message-tab"
    data-area-id="348"
    :data-area-attach-value="caseNumber"
  >
    <time-search
      :formModelOption="formModelOption"
      :searchTime="handleClickSearch"
      ref="time-search"
      @handleReset="handleReset"
      @handleChangeRadio="handleChangeRadio"
      @searchDate="getSearchDate"
      :traceValues="searchFormTraceValues"
      :isInformCentre="true"
    />
    <data-box
      v-if="radio === '1'"
      :data="list"
      @onPageChange="refresh"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column
          label="操作时间"
          prop="createdAt"
          align="center"
          :formatter="(row) => $filter.dateTimeFormat(row.createdAt)"
        />
        <el-table-column
          label="联系人姓名"
          prop="customerName"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          label="社会关系"
          prop="customerRelationship"
          align="center"
        />
        <el-table-column
          label="电话号码"
          prop="phone"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column label="短信码" prop="templateCode" align="center" />
        <el-table-column label="标签" prop="tag" align="center" />
        <el-table-column
          label="短信模板标题"
          prop="templateName"
          align="center"
        />
        <el-table-column
          label="发送内容"
          prop="smsContent"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column label="发送渠道" prop="channel" align="center">
          <template slot-scope="{ row }">
            <div>
              {{ row.channel === "AO_CHUANG" ? "工作手机" : null }}
              {{ row.channel === "ORIGINAL" ? "通知中心" : null }}
            </div>
          </template>
        </el-table-column>
        <el-table-column
          label="操作人"
          prop="operatorRealName"
          align="center"
        />
      </template>
      <template v-if="radio === '2'" slot="columns">
        <el-table-column label="编号" prop="id" align="center" />
        <el-table-column label="时间" prop="time" align="center" />
        <el-table-column label="号码" prop="mobile" align="center" />
        <el-table-column label="内容" prop="content" align="center" />
      </template>
    </data-box>
    <data-box
      v-if="radio === '2'"
      :data="list"
      @onPageChange="handleChangePage"
      :page="pageServices"
    >
      <template slot="columns">
        <el-table-column label="编号" prop="id" align="center" />
        <el-table-column label="时间" prop="time" align="center" />
        <el-table-column label="号码" prop="mobile" align="center" />
        <el-table-column label="内容" prop="content" align="center" />
      </template>
    </data-box>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import TimeSearch from "~/components/common/time-search.vue";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { namespace, State } from "vuex-class";
import { Prop } from "vue-property-decorator";
import { PageServices } from "~/utils/page.services";

const MediationWorkbenchStore = namespace('mediation-workbench');

@Component({
  components: {
    TimeSearch,
  },
})
export default class InformCentre extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(PageServices) private pageServices: PageServices;

  @MediationWorkbenchStore.State private caseInfo;

  @State private userData: any;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  private list: any[] = [];

  private radio = "1";

  private model: any = { time: [] };

  private formModelOption: any = {
    contName: "customerName", // 联系人姓名
    relationShip: "customerRelationship", // 社会关系
    templateName: "templateName", // 短信模板标题
    operatorRealName: "operatorRealName", // 操作人
    templateCode: "templateCode", // 短信码
    radio: "radio",
  };

  private searchFormTraceValues = { search: 349, reset: 350 };

  private handleClickSearch() {
    if (this.radio === "1") {
      this.refresh();
    } else {
      this.pageServices.pageIndex = 1;
      this.replyRecord();
    }
  }

  private handleReset() {
    this.pageService.reset();
    this.list = [];
    this.pageServices.pageIndex = 1;
    this.pageServices.pageSize = 20;
    this.radio = "1";
    this.refresh();
  }

  private refresh(flag=false) {
    const timeSearch: any = this.$refs["time-search"];

    if (!flag) {
      this.pageService.pageIndex = 1;
      // this.pageService.pageSize = 20;
    }

    const params = {
      customerName: timeSearch.formInline.customerName,
      customerRelationship: timeSearch.formInline.customerRelationship,
      templateName: timeSearch.formInline.templateName,
      operatorRealName: timeSearch.formInline.operatorRealName,
      templateCode: timeSearch.formInline.templateCode,
      caseNumber: this.$route.params.id || this.caseNumber,
      channelCustNo: this.caseInfo.channelCustNo,
      ...this.model,
    };
    params.endTime = this.$filter.dateRanageFormat(this.model.time).end;
    params.startTime = this.$filter.dateRanageFormat(this.model.time).start;
    delete params.time;
    this.caseOperatorPageService
      .findMedSmsRecordLog(params, this.pageService)
      .subscribe((data) => {
        this.list = Array.isArray(data) ? data : [];
      });
  }

  private mounted() {
    (this.$refs["message-tab"] as any).oncopy = () => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info("禁止复制！");
        return false;
      }
    };
    this.refresh();
  }

  private handleChangePage(page) {
    this.pageServices = { ...page };
    this.replyRecord();
  }

  private replyRecord() {
    const params = {
      caseNumber: this.$route.params.id || this.caseNumber,
      channelCustNo: this.caseInfo.channelCustNo,
      // ids: this.contactNumber.map((v) => v.id),
      timeEnd: this.$filter.dateRanageFormat(this.model.time).end,
      timeStart: this.$filter.dateRanageFormat(this.model.time).start,
      page: this.pageServices.pageIndex,
      size: this.pageServices.pageSize,
    };
    for (const item in params) {
      if (params[item] === "" || !params[item]) {
        params[item] = undefined;
      }
    }
    this.caseOperatorPageService.medReplyRecord(params).then((res) => {
      this.list = Array.isArray(res.content) ? res.content : [];
      this.pageServices.total = res.totalElements;
    });
  }

  private getSearchDate(date) {
    const passdata = { ...date };
    this.model.time = passdata.date;
  }

  private handleChangeRadio(value) {
    this.list = [];
    this.model.time = [];
    this.radio = value;
    if (value === "1") {
      this.pageService.reset();
      this.refresh();
    } else {
      this.pageServices.pageIndex = 1;
      this.pageServices.pageSize = 20;
      this.replyRecord();
    }
  }
}
</script>

<style lang='less' scoped>
.smsDataForm .el-form /deep/.el-form-item {
  margin-bottom: 0px !important;
}
</style>
