<!-- 客服小结 -->
<template>
  <div class="tab-wrapper" ref="customer-tab" data-area-id="267" :data-area-attach-value="getUid">
    <data-form
      ref="form"
      :model="formValues"
      label-width="80px"
      @onSearch="onSearch"
      @handleResetForm="handleResetForm"
      autoSearch
      :page="pageService"
      :traceValues="searchFormTraceValues"
    >
      <template slot="inputs">
        <el-form-item label="创建时间:" prop="date">
          <el-date-picker
            :picker-options="pickerOptions"
            v-model="formValues.date"
            type="datetimerange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          >
          </el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="notList"
      :maxHeight="350"
      @onPageChange="onPageChange"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column label="渠道" prop="channel" align="center" />
        <el-table-column label="来源" prop="source" align="center" />
        <el-table-column label="呼入/出" prop="direction" align="center" />
        <el-table-column label="客户姓名" prop="userName" align="center" />
        <el-table-column label="电话号码" prop="mobile" align="center" />
        <el-table-column
          label="通话开始时间"
          prop="callStartTime"
          align="center"
        >
          <template slot-scope="{ row }">
            {{ $filter.dateTimeFormat(row.callStartTime) }}
          </template>
        </el-table-column>
        <el-table-column label="通话结束时间" prop="callEndTime" align="center">
          <template slot-scope="{ row }">
            {{ $filter.dateTimeFormat(row.callEndTime) }}
          </template>
        </el-table-column>
        <el-table-column label="完成时间" prop="completeTime" align="center">
          <template slot-scope="{ row }">
            {{ $filter.dateTimeFormat(row.completeTime) }}
          </template>
        </el-table-column>
        <el-table-column label="是否接通" align="center">
          <template slot-scope="{ row }">
            {{ row.isConnected ? "是" : "否" }}
          </template>
        </el-table-column>
        <el-table-column label="服务类型" prop="serviceType" align="center" />
        <el-table-column
          min-width="160"
          label="小结详情"
          prop="evaluation"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column label="是否疫情" align="center">
          <template slot-scope="{ row }">
            {{ row.isEpidemic ? "是" : "否" }}
          </template>
        </el-table-column>
        <el-table-column label="抱怨升级" align="center">
          <template slot-scope="{ row }">
            {{ row.isComplain ? "是" : "否" }}
          </template>
        </el-table-column>
      </template>
    </data-box>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { namespace, State } from "vuex-class";
import { Prop, Component, Ref } from "vue-property-decorator";

const SoftphoneMutations = namespace("softphone");
const CollectionWorkbenchStore = namespace("collection-workbench");

interface Pages {
  current: number;
  pageSize: number;
  total?: number;
}

@Component
export default class CustomerTab extends Vue {
  @Dependencies(PageService) private pageService: PageService;

  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;

  @Dependencies(SoftphoneService)
  private softphoneService: SoftphoneService;

  @CollectionWorkbenchStore.State private caseInfo;

  @SoftphoneMutations.State private incomingInfo;

  @State private userData: any;

  @Prop() private readInfo;

  @Ref("form") private formRef: HTMLFormElement;

  private notList: any[] = [];

  private formValues: any = {
    date: [],
  };

  private searchFormTraceValues = { search: 268, reset: 269 }

  private get getUid() {
    return this.caseInfo.uid || this.readInfo.uid;
  }

  private mounted() {
    this.formValues.date = [
      this.$common.defaultDate("start", 180),
      this.$common.defaultDate("end"),
    ];
    this.requestTableList();
    (this.$refs["customer-tab"] as any).oncopy = () => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info("禁止复制！");
        return false;
      }
    };
  }

  private onPageChange(page) {
    this.pageService.pageIndex = page.pageIndex;
    this.pageService.pageSize = page.pageSize;
    this.requestTableList();
  }

  private onSearch() {
    this.pageService.pageIndex = 1;
    if (!this.formValues?.date) {
      return this.$message.warning("请选择创建时间！");
    }
    this.requestTableList();
  }

  private handleResetForm() {
    this.formValues.date = [
      this.$common.defaultDate("start", 180),
      this.$common.defaultDate("end"),
    ];
  }

  private requestTableList() {
    const params = {
      uid: this.caseInfo.uid || this.readInfo.uid,
      startTime: this.$filter.dateTimeFormat(
        this.formValues.date ? this.formValues.date[0] : ""
      ),
      endTime: this.$filter.dateTimeFormat(
        this.formValues?.date ? this.formValues.date[1] : ""
      ),
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    this.softphoneService.businessService(params).subscribe((res) => {
      if (res && Array.isArray(res.content)) {
        this.notList = res.content;
        this.pageService.total = res.totalElements;
      }
    });
  }
}
</script>

<style lang='less' scoped>
.paginn {
  margin-top: 20px;
  text-align: right;
}
/deep/.el-table--scrollable-x .el-table__body-wrapper {
  overflow-y: auto;
}
</style>
