<template>
  <!-- 邮件记录查询 -->
  <section class="page case-record-query">
    <data-form :model="searchModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="账户号">
          <el-input v-model="searchModel.caseNumber" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="客户号">
          <el-input v-model.trim="searchModel.batchNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名">
          <el-input v-model.trim="searchModel.principalId" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model.trim="searchModel.personalName" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model.trim="searchModel.partnerName" maxlength="11"></el-input>
        </el-form-item>
        <el-form-item label="发送人">
          <el-input v-model.trim="searchModel.partnerName" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="发送时间" prop="bankName">
          <el-date-picker type="daterange" :editable="false" v-model="searchModel.createTime" start-placeholder="开始日期" end-placeholder="结束日期" clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="发送状态">
          <el-select v-model="searchModel.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData( 'MessageStatus' )" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱地址">
          <el-input v-model.trim="searchModel.partnerName" maxlength="50"></el-input>
        </el-form-item>
        <el-form-item label="投递状态">
          <el-select v-model="searchModel.principalId" placeholder="请选择" clearable>
            <el-option v-for="{index,name,id} in principalList.content" :key="index" :label="name" :value="id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="所属队列">
          <el-input v-model.trim="searchModel.partnerName"></el-input>
        </el-form-item>
      </template>
    </data-form>

    <data-box :data="dataSet" @onPageChange="refreshData" :page="pageService" :default-sort="{prop:'sendTime',order:'descending'}">
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column prop="name" label="账户号" :min-width="$helper.getColumnWidth(6)">
          <template slot-scope="scope">
            <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="batchNumber" label="与客户关系" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="principalName" label="手机号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="personalName" label="身份证号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="邮箱地址" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="所属队列" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="模板名称" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="邮件主题" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="邮件内容" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="经办代号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="batchNumber" label="操作员" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
        <el-table-column prop="partnerName" label="发送时间" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip sortable></el-table-column>
        <el-table-column prop="messageStatus" label="发送状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
      </template>
    </data-box>
    <!-- 查看审批记录 -->
    <el-dialog title="提示" :visible.sync="dialogVisible" width="60%" :before-close="handleClose">
      <data-box :data="dataSet" @onPageChange="refreshData">
        <template slot="columns">
          <!--数据列区域-->
          <el-table-column prop="caseNumber" label="审批人姓名" :min-width="$helper.getColumnWidth(6)">
            <template slot-scope="scope">
              <el-button type="text" @click="openExecutionPage(scope.row)">{{scope.row.caseNumber}}</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="batchNumber" label="审批状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
          <el-table-column prop="principalName" label="审批时间" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip></el-table-column>
          <el-table-column prop="personalName" label="审批结果" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
          </el-table-column>
        </template>
      </data-box>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="dialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import DataForm from "~/components/common/data-form.vue";
import DataBox from "~/components/common/data-box.vue";
import NumberRange from "~/components/common/number-range.vue";
import { SynthesizeQueryService } from "~/services/domain-service/synthesize-query.service";
import { namespace, Getter, Mutation, State } from "vuex-class";
import { MENU_CHANNEL } from "../../config/enum.config";

@Layout("workspace")
@Component({
  components: {
    NumberRange
  }
})
export default class EmailRecordQuery extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SynthesizeQueryService)
  private synthesizeQueryService: SynthesizeQueryService;
  @State private principalList: any;
  private searchModel: any = {
    caseNumber: "",
    batchNumber: "",
    principalName: "",
    personalName: "",
    idCard: "",
    messageStatus: "",
    operatorRealName: "",
    createTime: [],
    partnerName: "",
    bankName: ""
  };
  private dialogVisible: boolean = false;
  private dataSet: any[] = [{ name: 'A', sendTime: 123456 }, { name: 'B', sendTime: 132 }, { name: 'C', sendTime: 452453 }, { name: 'F', sendTime: 987252 }];

  private mounted () {
    this.refreshData();
  }

  private refreshData () {
    this.synthesizeQueryService
      .queryMessageSendRecord(this.searchModel, this.pageService)
      .subscribe(data => (this.dataSet = data));
  }
  /**
   * 进入查看执行页
   */
  private openExecutionPage (row) {
    this.$router.openCaseDetail(row.caseId, {
      menuChannel: MENU_CHANNEL.Query_case_query,
      hiddenCaseList: true,
      hiddenAction: true
    });
  }

  private handleClose () { }
}
</script>
<style lang="less">
.case-record-query {
  .el-dialog__footer {
    text-align: center !important;
  }
}
</style>
