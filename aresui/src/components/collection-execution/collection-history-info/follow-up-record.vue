<template>
  <!-- 催收执行页-历史信息模块-跟进记录 -->
  <section class="component follow-up-record">
    <!-- 搜索区域 -->
    <data-form
      :model="searchModel"
      @handleResetForm="handleResetForm"
      @onSearch="refreshData"
      ref="form"
    >
      <template slot="inputs">
        <el-form-item label="跟进对象" prop="relationship">
          <el-select
            clearable
            placeholder="请选择"
            v-model="searchModel.relationship"
          >
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData('Relationship')"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="行动码" prop="channelCode">
          <el-select
            clearable
            placeholder="请选择"
            v-model="searchModel.channelCode"
          >
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData(
                'QueueCategory'
              )"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="客观码" prop="objectiveCode">
          <el-select
            clearable
            placeholder="请选择"
            v-model="searchModel.objectiveCode"
          >
            <el-option
              :key="index"
              :label="name"
              :value="id"
              v-for="{ index, name, id } in objectiveCode"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="经办代号" prop="currentCollectorCode">
          <el-input
            clearable
            v-model.trim="searchModel.currentCollectorCode"
          ></el-input>
        </el-form-item>
        <el-form-item label="跟进时间" prop="followTime">
          <el-date-picker
            :editable="false"
            placeholder="请选择日期"
            type="daterange"
            v-model="searchModel.followTime"
          ></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <!-- 数据列区域 -->
    <data-box
      :data="dataSet"
      :height="200"
      :page="pageService"
      @onPageChange="refreshData"
      :rowClassName="rowClassNameStyle"
    >
      <template slot="columns">
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="跟进对象"
          prop="relationship"
          :formatter="
            row => $filter.dictConvert(row.relationship, 'Relationship')
          "
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="姓名"
          prop="targetName"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="电话"
          prop="targetPhone"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(3)"
          label="行动码"
          prop="queueCategory"
          :formatter="
            row => $filter.dictConvert(row.queueCategory, 'QueueCategory')
          "
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(3)"
          label="客观码"
          prop="objectiveCode"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(3)"
          label="修饰码"
          prop="modifierCode"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="经办代号"
          prop="currentCollectorCode"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="操作员号"
          prop="operatorCode"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(5)"
          label="跟进时间"
          prop="followTime"
          :formatter="row => $filter.dateTimeFormat(row.followTime)"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(7)"
          label="记录内容"
          prop="followContent"
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(5)"
          label="下次跟进时间"
          prop="checkTime"
          :formatter="row => $filter.dateFormat(row.checkTime)"
        ></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(6)" label="操作">
          <template slot-scope="scope">
            <el-button
              type="text"
              @click="onClickPlay(scope.row)"
              v-if="scope.row.callUrl"
              v-auth="2410"
              >播放录音</el-button
            >
            <el-button
              type="text"
              @click="onClickExport(scope.row)"
              v-if="scope.row.callUrl"
              v-auth="2411"
              >下载录音</el-button
            >
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      show-close
      title="播放录音"
      :visible.sync="dialog"
      append-to-body
      width="350px"
    >
      <audio controls :src="audioSrc" ref="audio"></audio>
      <div class="confirm-button">
        <el-button @click="onClickClose">关闭</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Prop } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";

import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import NumberRange from "~/components/common/number-range.vue";
import { namespace } from "vuex-class";
import { CODE_PARAMETERS } from "~/config/enum.config";
const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {
    NumberRange
  }
})
export default class FollowUpRecord extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(SortService)
  private sortService: SortService;
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private objectiveCode;
  @CollectionExecutionModule.State private modifierCode;

  private searchModel: any = {
    followTime: [],
    currentCollectorCode: "",
    channelCode: "",
    objectiveCode: "",
    relationship: ""
  };
  private dataSet: any[] = [];
  private audioSrc: string = "";
  private dialog: boolean = false;
  /**
   * 范围组件数据重置
   */
  private handleResetForm() {}

  //获取历史
  private refreshData() {
    this.searchModel.caseId = this.caseId;
    const params = { ...this.searchModel };
    params.followTimeMax = this.$filter.dateRanageFormat(
      this.searchModel.followTime
    ).end;
    params.followTimeMin = this.$filter.dateRanageFormat(
      this.searchModel.followTime
    ).start;
    delete params.followTime;
    this.caseOperatorPageService
      .caseFollowupRecord(params, this.pageService, this.sortService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }

  private activated() {
    this.refreshData();
  }

  private onClickPlay(row) {
    this.dialog = true;
    this.audioSrc = row.callUrl;
  }

  private onClickClose() {
    this.dialog = false;
    const audio: any = this.$refs.audio;
    audio.pause();
  }

  private onClickExport(row) {
    this.$common.downloadFile(row.callUrl);
  }

  private rowClassNameStyle({ row, rowIndex }) {
    if (!row.selfFlag) return "blue-style";
    return "";
  }
}
</script>

<style lang="less">
.component.follow-up-record {
  .el-table {
    .blue-style {
      color: #409eff;
    }
  }
}
</style>
