<template>
  <div>
    <data-form
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item label="操作时间:" prop="date">
          <el-date-picker
            :clearable="false"
            style="width: 350px"
            v-model="formValues.date"
            type="datetimerange"
            unlink-panels
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :default-time="['00:00:00', '23:59:59']"
          />
        </el-form-item>
        <el-form-item label="操作类型:" prop="smsType">
          <el-select
            v-model="formValues.smsType"
            clearable
            placeholder="请选择操作类型"
          >
            <el-option
              :key="index"
              :label="label"
              :value="value"
              v-for="{ value, label, index } in smsType"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发送状态:" prop="sendStatuss">
          <el-select
            v-model="formValues.sendStatuss"
            placeholder="请选择发送状态"
            multiple
            clearable
            collapse-tags
          >
            <el-option
              v-for="{ value, label, index } in smsStatusType"
              :key="index"
              :label="label"
              :value="value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人姓名:" prop="customerName">
          <el-input
            v-model="formValues.customerName"
            placeholder="请输入联系人姓名"
          />
        </el-form-item>
        <el-form-item label="对应经办:" prop="operatorRealName">
          <el-input
            v-model="formValues.operatorRealName"
            placeholder="请输入对应经办"
          />
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
      :hiddenIndex="true"
      :rowKey="'id'"
    >
      <template slot="columns">
        <el-table-column
          prop="createdAt"
          label="操作时间"
          :formatter="(row) => $filter.dateTimeFormat(row.createdAt)"
        />
        <el-table-column prop="smsType" label="操作类型">
          <template slot-scope="{ row }">
            <div>
              {{ row.smsType === "SEND" ? "发送" : null }}
              {{ row.smsType === "RECEIVE" ? "接收" : null }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="smsStatus" label="发送状态">
          <template slot-scope="{ row }">
            <div>
              {{ row.smsStatus === 2 ? "发送中" : null }}
              {{ row.smsStatus === 1 ? "失败" : null }}
              {{ row.smsStatus === 0 ? "成功" : null }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="customerName" label="联系人姓名" />
        <el-table-column prop="phone" label="联系人电话号码" />
        <el-table-column prop="simPhone" label="SIM卡号码" />
        <el-table-column
          prop="smsContent"
          label="短信内容"
          :min-width="160"
          :show-overflow-tooltip="true"
        />
        <el-table-column prop="operatorRealName" label="对应经办" />
      </template>
    </data-box>
  </div>
</template>
<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { namespace } from "vuex-class";

const MediationWorkbenchStore = namespace("mediation-workbench");

@Component
export default class TelPhoneWorkSms extends Vue {
  @Dependencies(PageService) private pageService: PageService;

  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;

  @MediationWorkbenchStore.State private caseInfo;

  private formValues = {
    date: [],
    smsType: undefined,
    sendStatuss: undefined,
    customerName: undefined,
    operatorRealName: undefined,
  };

  private tableList = [];

  //操作类型
  private get smsType() {
    return [
      { label: "发送", value: "SEND" },
      { label: "接收", value: "RECEIVE" },
    ];
  }

  //发送状态
  private get smsStatusType() {
    return [
      { label: "成功", value: 0 },
      { label: "失败", value: 1 },
      { label: "发送中", value: 2 },
    ];
  }

  private created() {
    this.setDate();
    this.requestData();
  }

  private setDate() {
    const getLastDays = (i) => {
      const today = new Date();
      const date = new Date(today);
      date.setDate(today.getDate() - i);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0"); // 月份从0开始，需要加1
      const day = String(date.getDate()).padStart(2, "0");
      return `${year}-${month}-${day}`;
    };
    this.$set(this.formValues, "date", [
      `${getLastDays(29)} 00:00:00`,
      `${getLastDays(0)} 23:59:59`,
    ]);
  }

  private requestData() {
    const startTime = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[0] : ""
    );
    const endTime = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[1] : ""
    );

    const { smsType, sendStatuss, customerName, operatorRealName } =
      this.formValues;
    const params = {
      startTime,
      endTime,
      channelCustNo: this.caseInfo?.channelCustNo,
      smsType,
      sendStatuss,
      customerName,
      operatorRealName,
    };

    this.caseOperatorPageService
      .getMedFindColSmsRecordList(params, this.pageService)
      .subscribe((res) => {
        if (Array.isArray(res?.list)) {
          this.tableList = res?.list || [];
          this.pageService.total = res.total;
        }
      });
  }

  private handleClickSearch() {
    this.pageService.pageIndex = 1;
    this.requestData();
  }

  private handleResetForm() {
    this.setDate();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestData();
  }
}
</script>
