<template>
  <!--日批手动处理-->
  <section class="page outsource-commission">
    <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService">
      <template slot="inputs">
        <el-form-item label="操作时间：" prop="operatorRealTime">
          <!-- <el-date-picker :picker-options="$common.datePickDisabledDate(1)" placeholder="请选择日期" type="date" v-model="model.visitEndDate" value-format="yyyy-MM-dd"></el-date-picker> -->
          <el-date-picker v-model="model.operatorRealTime" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="操作类型：" prop="operatorType">
          <el-select v-model="model.operatorType" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in type" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态：" prop="jobStatus">
          <el-select v-model="model.jobStatus" placeholder="请选择" clearable>
            <el-option v-for="{ index, name, code } in selectList" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box @onPageChange="refreshData" :data="dataSet" :page="pageService">
      <template slot="buttons">
        <el-button @click="dataRecovery()" v-auth="602001">数据恢复</el-button>
        <el-button @click="middleTableDataSync()" v-auth="602002">中间表数据同步</el-button>
        <el-button @click="runRuleCodeManually()" v-auth="602003">手动运行规则码</el-button>
        <el-button @click="runflag = true" v-auth="602004">补跑预测外呼策略</el-button>
        <el-button @click="AICaseMake()">AI案件补偿</el-button>
        <el-button @click="SmsFileGenerate()" :loading="smsLoading"  v-auth="602005">短信文件生成</el-button>
        <!-- <el-button @click="addClick">终止短信发送</el-button>
        <el-button @click="addClick">终止律师函发送</el-button>
        <el-button @click="addClick">批量短信发送</el-button>
        <el-button @click="addClick">批量律师函发送</el-button> -->
      </template>
      <template slot="columns">
        <el-table-column prop="operatorTime" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.operatorTime)" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="operatorRealName" label="操作人" :min-width="$helper.getColumnWidth(2)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="operatorType" label="操作类型" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
          <template slot-scope="scope">
            <span v-if="!!type.find(v=>v.code===scope.row.operatorType)">
              {{type.find(v=>v.code===scope.row.operatorType).name}}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="jobStatus" label="处理状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
          <template slot-scope="scope">
            <span v-if="!!selectList.find(v=>v.code===scope.row.jobStatus)">
              {{selectList.find(v=>v.code===scope.row.jobStatus).name}}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="jobLog" label="处理日志" :min-width="$helper.getColumnWidth(9)" show-overflow-tooltip>
        </el-table-column>
      </template>
    </data-box>

<!--    补跑预测外呼名单-->
    <el-dialog title="补跑预测外呼策略" @close="runflag = false" :visible.sync="runflag" :close-on-click-modal="false" :show-close="true" width="500px">
      <span class="runflagLabel">预测外呼策略 :</span>
      <el-select v-model="model.strategyCode" placeholder="请选择" clearable>
        <el-option key="" label="全部策略" value="全部策略"></el-option>
      </el-select>
      <div class="operate-buttons">
        <el-button class="cancel-button" @click="runflag = false">取消</el-button>
        <el-button :disabled="!model.strategyCode" @click="sendCCallList">确定</el-button>
      </div>
    </el-dialog>
    <!--新增/修改实体策略-->
    <!-- <el-dialog title="恢复数据" @close="dialog.config = false" :visible.sync="dialog.config" :close-on-click-modal="false" :show-close="true" width="500px">
      <el-form :model="runCode" :rules="rules" ref="form" label-width="90px">
        <el-form-item label="选择规则码" prop="commonState" v-if="show">
          <el-select v-model="runCode.ruleCode" placeholder="请选择" clearable multiple>
            <el-option v-for="{ index, name, code } in $dict.getDictData( 'CommonState' )" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="radio">
          <el-radio v-model="runCode.radio" v-for="item in bouncedData" :key="item.code" :label="item.code">{{item.label}}</el-radio>
        </el-form-item>
      </el-form>
      <div class="operate-buttons">
        <el-button @click="dialog.config=false">取消</el-button>
        <el-button @click="commit1">确定</el-button>
      </div>
    </el-dialog> -->

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies, Auth, Inject } from "~/core/decorator";
import { DayOfMontoringService } from '~/services/system-monitoring/day-of-monitoring-service'
import { AllocationResultService } from "~/services/division-service/allocation-result.service";
import { CommonService as utils } from '~/utils/common.service'
import { PageService } from "~/utils/page.service";
import { NetService } from "~/utils/net.service";
import axios from "axios";
import app from "~/config/app.config";
import {StorageService} from "~/utils/storage.service";

// @Auth(2329)
@Layout("workspace")
@Component({
  components: {}
})

export default class DailyBatchManualProcessing extends Vue {
  @Dependencies(DayOfMontoringService)
  private dayOfMontoringService: DayOfMontoringService;
  @Dependencies(AllocationResultService)
  private allocationResultService: AllocationResultService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Inject(NetService)
  private netService: NetService;
  private jobExecId: string = '';
  // 短信文件生成获取结果次数
  private intervalResNum: number = 0;
  // 短信文件生成获取 计时器
  private intervalId: any = null;
  private smsLoading: boolean = false;
  // 数据列表
  private dataSet: any[] = [];
  private model: any = {
    operatorRealTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)],
    operatorType: '',
    jobStatus: ""
  };
  private runflag: boolean = false;
  // private dialog = { config: false }
  private type: any = [
    { name: '数据恢复', code: 'DATA_RECOVER' },
    { name: '中间表数据同步', code: 'MT_TABLE_IMPORT' },
    { name: '手动运行规则码', code: 'MANUAL_RULE_CODE' },
    { name: '补跑预测外呼策略', code: 'FORECAST_PUSH_CODE' }
  ]
  private selectList: any = [
    { name: '运行中', code: 'RUNNING' },
    { name: '成功', code: 'SUCCESS' },
    { name: '失败', code: 'FAILURE' },
  ]
  // private runCode: any = {
  //   ruleCode: '',
  //   radio: '1'
  // }
  // private rules = {
  //   ruleCode: { required: true, message: "请选择规则码", trigger: "change" }
  // }
  // private bouncedData: any = [
  //   { label: '恢复到今天备份', code: '1' },
  //   { label: '恢复到昨天备份', code: '2' },
  // ]
  private dataRecovery() {
    this.$confirm('将进行数据恢复, 是否继续?', '提示', {
      confirmButtonText: '继续',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      this.dayOfMontoringService
        .recoveryData()
        .subscribe(data => {
          if (data.status === '200') {
            this.$message.success('数据恢复成功')
            this.refreshData()
          } else {
            this.$message.error(data.errorMsg)
          }
        });
    })
  }
  private middleTableDataSync() {
    this.$confirm('将进行中间表数据同步, 是否继续?', '提示', {
      confirmButtonText: '继续',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      this.dayOfMontoringService
        .checkjobStatus()
        .subscribe(data => {
          if (data === 0) {
            this.commit()
          } else {
            this.$message.error(data.message)
          }
        });
    }).catch(() => {
      this.$message({
        type: 'info',
        message: '已取消同步'
      });
    });
  }
  private commit() {
    this.dayOfMontoringService
      .startManualJob()
      .subscribe(data => {
        this.$message.success('数据同步成功')
        this.refreshData()
      });
  }
  /**
   * @description: 手动规则码运行
   */
  private runRuleCodeManually() {
    this.$confirm('将进行手动规则码运行, 是否继续?', '提示', {
      confirmButtonText: '继续',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      this.allocationResultService
        .manualRuleCode()
        .subscribe(data => {
          if (data === true) {
            this.$message.success('规则码运行成功')
          } else if (data === false) {
            this.$message.error('规则码运行失败')
          }
        });
    })
  }
  /**
   * 补推预测外呼名单
   */
  private sendCCallList() {
      this.allocationResultService.extrapushList({ strategyCode: this.model.strategyCode }).subscribe(res => {
        this.runflag = false;
        this.refreshData();
        if (res.result !== "200") {
          // this.$message.warning(res.description);
          return;
        } else {
          this.$message.success(res.description);
        }
      });
    // this.$confirm("确定要补推预测外呼名单吗？", "确定", {
    //   confirmButtonText: "确定",
    //   cancelButtonText: "取消"
    // }).then(() => {
    //   this.allocationResultService.extrapushList().subscribe(res => {
    //     if (res.result !== "200") {
    //       this.$message.warning(res.description);
    //     } else {
    //       this.refreshData();
    //       this.$message.success(res.description);
    //     }
    //   })
    // }).catch(() => {
    //   return false;
    // })
  }
  /**
   * 获取策略列表
   */
  private refreshData() {
    const params = { ...this.model }
    params.operatorRealTimeAf = this.$filter.dateRanageFormat(this.model.operatorRealTime).end;
    params.operatorRealTimePre = this.$filter.dateRanageFormat(this.model.operatorRealTime).start;
    delete params.operatorRealTime
    this.dayOfMontoringService
      .findManualLog(params, this.pageService)
      .subscribe(data => {
        this.dataSet = Array.isArray(data) ? data : [];
      });
  }
  private mounted() {
    this.refreshData();
  }

  // 获取上传文件头部信息
  private get headers() {
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private AICaseMake() {
    const header: any = this.headers;
    this.$prompt('规则码：', '', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^.+$/,
      inputErrorMessage: '规则码不能为空！'
    }).then(({ value }: any) => {
      axios({
        url: `${app.url.collection}manual/upload/${value}`,
        method: 'post',
        data: { queueId: value },
        headers: header
      }).then(res => {
        this.$message.success('操作成功');
      });
    }).catch(() => {
      return false;
    });
  }

  private SmsFileGenerate(){
    if(this.smsLoading === false){
        this.smsLoading = true;
        this.jobExecId = utils.uuid4();
        this.dayOfMontoringService
            .manualDayBatchJob({jobType:"CASE_NEED_SEND_SMS_GENERATE", jobExecId: this.jobExecId})
            .subscribe(data => {
              if (data.code === 200) {
                this.manualDayBatchJobResult()
                this.startInterval();
              } else {
                this.netService.setGlobalLoading({start:false})
                this.smsLoading = false;
                this.$message.error(data?.message||"接口异常")
              }
            },()=>{
              this.stopInterval()
            })
    }
  }

  private manualDayBatchJobResult(){
     this.dayOfMontoringService
      .manualDayBatchJobResult({jobExecId:this.jobExecId})
      .subscribe(data => {
        this.netService.setGlobalLoading({start:true})
        if (data.code === 200) {
          const result = data?.data?.result;
          if(result){
            if(result === "1"){  // 执行成功
                this.$message.success(data?.data?.description||"执行成功")
                this.stopInterval()
            }else if(result === "0"){ // 执行失败
                this.$message.error(data?.data?.description||"执行失败")
                this.stopInterval()
            }
          }else{ // 执行中的情况
                ++this.intervalResNum;
                if(this.intervalResNum >=6){
                  this.$message.error('请求超时')
                  this.stopInterval()
                }
          }
        } else {
          this.stopInterval()
          this.$message.error(data?.message||"接口异常")
        }
      },()=>{
          this.netService.setGlobalLoading({start:false})
      });
  }

  private startInterval(){
      this.stopInterval()
      this.intervalResNum = 0;
      this.intervalId = setInterval(this.manualDayBatchJobResult, 5000);
  }

  private stopInterval(){
    this.netService.setGlobalLoading({start:false})
     this.smsLoading = false;
    if (this.intervalId) {
        clearInterval(this.intervalId);
        this.intervalId = null;
    }
  }

   private beforeDestroy() {
    this.stopInterval();
  }
}
</script>

<style lang="less" scoped>
  .runflagLabel {
    display: inline-block;
    width: 120px;
    text-align: right;
    margin-right: 10px;
  }
</style>
