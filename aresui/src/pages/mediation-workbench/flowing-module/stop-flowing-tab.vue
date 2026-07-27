<!-- 停调流水 -->
<template>
  <div class="tab-wrapper" ref="stop-tab" data-area-id="343" :data-area-attach-value="caseNumber">
    <time-search :searchTime="refresh" @searchDate="getSearchDate" :show="true" :traceValues="searchFormTraceValues"></time-search>
    <data-box :data="list" @onPageChange="()=>refresh(true)" :page="pageService" rowKey="id" maxHeight="10000000px">
      <template slot="columns">
        <el-table-column label="停调/解禁日" prop="stopReleaseTime" align="center" :formatter="row => $filter.dateTimeFormat(row.stopReleaseTime, fmt = 'YYYY-MM-DD')">
        </el-table-column>
        <el-table-column label="停调类型" prop="stopCollectionCategory" align="center" :formatter="(row) => $filter.dictConvert(row.stopCollectionCategory,'StopCollectionCategory')">
        </el-table-column>
        <el-table-column label="动作" prop="actionType" align="center">
        </el-table-column>
        <el-table-column label="联络号码" prop="phone" align="center">
        </el-table-column>
        <el-table-column label="停调原因" prop="stopCollectionReason" align="center">
          <template slot-scope="scope">
            <span v-if="!!socialRelationList.find(v=>scope.row.stopCollectionReason===v.paramCode)">
              {{(socialRelationList.find(v=>scope.row.stopCollectionReason===v.paramCode)).paramName}}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="停调到期日" prop="stopExpireDate" align="center" :formatter="row => $filter.dateTimeFormat(row.stopExpireDate, fmt = 'YYYY-MM-DD')">
        </el-table-column>
        <el-table-column label="发起人" prop="realName" align="center">
        </el-table-column>
        <el-table-column label="操作时间" prop="createdAt" align="center" :formatter="row => $filter.dateTimeFormat(row.createdAt)">
        </el-table-column>
      </template>
    </data-box>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import TimeSearch from '~/components/common/time-search.vue';
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { State } from "vuex-class";
import { Prop } from "vue-property-decorator";

@Component({
  components: {
    TimeSearch
  }
})
export default class StopFlowingTab extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Dependencies(PageService)
  private pageService: PageService;
  @State(state => state.softphone)
  private softphone;
  @State private userData: any;

  @Prop({ default: '' }) private caseNumber;
  private socialRelationList: [] = [] // 停调原因
  private list: any[] = []
  private model: any = {}
  private searchFormTraceValues = { search: 344, reset: 345 }

  private refresh(flag=false) {
    if (!flag) {
      this.pageService.pageIndex = 1;
      // this.pageService.pageSize = 20;
    }

    const params = {
      caseNumber: this.$route.params.id || this.caseNumber,
      ...this.model
    }
    params.stopCollectionDateEnd = this.$filter.dateRanageFormat(this.model.date).end
    params.stopCollectionDateStart = this.$filter.dateRanageFormat(this.model.date).start
    delete params.date
    this.caseOperatorPageService
      .queryStopList(params, this.pageService)
      .subscribe(data => {
        this.list = data
      });
  }
  private mounted() {
    (this.$refs['stop-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
    this.constantConfigService.queryConstant({ parentParamCode: "stopMediationReason", paramStatus: 1 }).subscribe(res => {
      this.socialRelationList = Array.isArray(res.content) ? res.content : [];
    })
    this.refresh();
  }
  private getSearchDate(data) {
    this.model = { ...data }
    // this.model.time = [...data]
  }
}
</script>

<style lang='less' scoped>
.el-table--scrollable-y .el-table__body-wrapper{
  overflow-y: none;
}
</style>
