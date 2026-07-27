<template>
  <section class="component add-queue">
    <el-form
      :model="model"
      :rules="rules"
      ref="add-form"
      label-width="100px"
      class="text-left"
    >
      <el-row>
        <el-col :span="9">
          <el-form-item label="客户号">
            <el-input v-model.trim="model.queueCode" style="width: 80%" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="3">
            <el-button class="btncls">查询</el-button>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户姓名">
            <el-input
              v-model.trim="model.queueName"
               :maxlength="20"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="投诉人类型">
            <el-select v-model="model.queueCategory" clearable>
              <el-option
                v-for="{ code, name, index } in $dict.getDictData(
                  'QueueCategory'
                )"
                :key="index"
                :label="name"
                :value="code"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="投诉人姓名" prop="status">
            <el-input
              v-model.trim="model.queueName"
               :maxlength="20"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="changeHandType">
            <el-input
              v-model.trim="model.queueName"
               :maxlength="20"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="投诉来源" prop="queueCategory">
            <el-select v-model="model.queueCategory" clearable>
              <el-option
                v-for="{ code, name, index } in $dict.getDictData(
                  'QueueCategory'
                )"
                :key="index"
                :label="name"
                :value="code"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="投诉类型" prop="changeHandType">
            <el-select v-model="model.queueCategory" clearable>
              <el-option
                v-for="{ code, name, index } in $dict.getDictData(
                  'QueueCategory'
                )"
                :key="index"
                :label="name"
                :value="code"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="投诉模块">
            <el-select v-model="model.queueCategory" clearable>
              <el-option
                v-for="{ code, name, index } in $dict.getDictData(
                  'QueueCategory'
                )"
                :key="index"
                :label="name"
                :value="code"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="9">
          <el-form-item label="投诉人员">
            <el-input
              v-model.trim="model.queueCode"
              style="width: 80%"
              :maxlength="20"
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="3">
            <el-button class="btncls">查询</el-button>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
            <el-form-item label="跟进情况" prop="desc">
                <el-input type="textarea" v-model.trim="model.desc" :rows="4"></el-input>
            </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="处理状态" prop="changeHandType">
            <el-select v-model="model.queueCategory" clearable>
              <el-option
                v-for="{ code, name, index } in $dict.getDictData(
                  'QueueCategory'
                )"
                :key="index"
                :label="name"
                :value="code"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row class="history-table">
        <el-form-item label="历史跟进记录">
          <data-box
            :data="signHistoryPageList"
            @onPageChange="refreshSignHistoryData"
          >
            <template slot="columns">
              <el-table-column
                prop="createTime"
                label="时间"
                :formatter="row => $filter.dateTimeFormat(row.createTime)"
                :min-width="$helper.getColumnWidth(3)"
                show-overflow-tooltip
              ></el-table-column>
              <el-table-column
                prop="operatorRealName"
                label="处理人代号"
                :min-width="$helper.getColumnWidth(3)"
                show-overflow-tooltip
              ></el-table-column>
              <el-table-column
                prop="signContent"
                label="处理人姓名"
                show-overflow-tooltip
              ></el-table-column>
              <el-table-column
                prop="signContent"
                label="跟进情况"
                show-overflow-tooltip
              ></el-table-column>
              <el-table-column
                prop="signContent"
                label="处理进度"
                show-overflow-tooltip
              ></el-table-column>
            </template>
          </data-box>
        </el-form-item>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close" v-if="edit || readOnly">{{edit ? '取消' : '关闭'}}</el-button>
      <el-button @click="close" v-else>取消</el-button>
      <el-button v-if="!readOnly" @click="commit">{{
        edit ? "提交审批" : "确定"
      }}</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { QueueService } from "~/services/domain-service/queue-manage.service";
import { CaseQueueService } from "~/services/domain-service/case-queue.service";
import { PageService } from "~/utils/page.service";

@Component({
  components: {}
})
export default class AddQueue extends Vue {
  @Prop() private readOnly;
  @Prop() private edit;
  @Prop() private queueType;
  @Prop() private queueId;
  @Dependencies(QueueService)
  @Dependencies(QueueService)
  private queueService: QueueService;
  @Dependencies(CaseQueueService)
  private caseQueueService: CaseQueueService;
  @Dependencies(PageService)
  private pageSignHistoryService: PageService;

  private strategy: any = [];
  private signHistoryList = [];
  private signHistoryPageList = [];
  private SignHisqueueId : any = '';
  //队列实体
  private model: any = {
    queueCode: "",
    queueName: "",
    queueCategory: "",
    status: "ENABLED",
    changeHandType: "",
    lockEndDate: "",
    expireMonth: "",
    expireDay: "",
    expireDate: "",
    distributionMode: "",
    balanceWay: "",
    balanceDimension: "",
    state: "",
    divisionStrategyId: "",
    // strategyDate: "",
    strategyName: "",
    queueRemark: "",
    desc: ""
  };
  //数据校验
  private rules: any = {
    queueCode: [
      { required: true, message: "请输入队列代码", trigger: "blur" },
      { max: 20, message: "队列代码不能超过20字符", trigger: "blur" }
    ],
    queueName: [
      { required: true, message: "请输入队列名称", trigger: "blur" },
      { max: 20, message: "队列名称不能超过20字符", trigger: "blur" }
    ],
    queueCategory: [
      { required: true, message: "请选择队列类型", trigger: "change" }
    ],
    status: [
      { required: true, message: "请选择队列状态：", trigger: "change" }
    ],
    changeHandType: [
      { required: true, message: "请选择转手标识", trigger: "change" }
    ],
    lockEndDate: [
      { required: true, message: "请选择锁定到期日期", trigger: "change" }
    ],
    expireDay: [{ validator: this.validateExpireDay, trigger: "blur" }],
    expireDate: [{ validator: this.validateExpireDate, trigger: "blur" }],
    distributionMode: [
      { required: true, message: "请选择分配模式", trigger: "change" }
    ],
    balanceWay: [
      { required: true, message: "请选择配平方式", trigger: "change" }
    ],
    balanceDimension: [
      { required: true, message: "请选择配平维度", trigger: "change" }
    ],
    desc: [
      { required: true, message: "请输入跟进情况", trigger: "blur" }
    ],
    state: [
      {
        required: true,
        message: "请选择非延滞账户是否参与配平",
        trigger: "change"
      }
    ]
  };
  @Emit("refreshList")
  public refreshList() {}
  @Emit("close")
  public close() {
    this.reset();
  }

  /**
   * 重置组件
   */
  private reset() {
      console.log('111')
    this.model.id = "";
    const addForm: any = this.$refs["add-form"];
    addForm.resetFields();
  }

  /**
   * 刷新历史主机数据
   */
  private refreshSignHistoryData() {
    const pageIndex = this.pageSignHistoryService.pageIndex;
    const pageSize = this.pageSignHistoryService.pageSize;
    this.signHistoryPageList = this.signHistoryList.slice(
      (pageIndex - 1) * pageSize,
      pageIndex * pageSize
    );
  }

  /**
   * 提交验证并并与数据库交互
   */
  private commit() {
    const addForm: any = this.$refs["add-form"];
    addForm.validate(valid => {
      if (valid) {
        const strategy = this.strategy.find(
          item => item.id === this.model.divisionStrategyId
        );
        this.model.strategyName = strategy ? strategy.strategyName : "";
        if (this.edit) {
          // 编辑
          this.edBtn()
        } else {
          this.cfmBtn()
        }
      }
    });
  }
  private edBtn(){
    this.queueService.update(this.model).subscribe(
      data => {
        this.$message.success("编辑队列成功!");
        // 刷新列表
        this.refreshList();
        this.close();
      },
      ({ msg }) => {}
    );
  }
  private cfmBtn(){
    this.queueService.add(this.model).subscribe(
      data => {
        this.$message.success("提交审批成功!");
        this.refreshList();
        this.close();
      },
      ({ msg }) => {}
    );
  }
  

  private validateExpireDay(rule, value, callback) {
    if (!["MONTH_DAY", "DAY"].includes(this.model.lockEndDate)) {
      callback();
    } else {
      if (this.model.lockEndDate === "DAY") {
        if (/^[1-9][0-9]*$/.test(value)) {
          this.model.expireDay = Number(value);
          callback();
        } else {
          callback(new Error("请输入正整数"));
        }
      } else {
        //正则匹配1-30
        const reg = /^([12][0-9]|30|[1-9])$/;
        //正则匹配1-31
        // const reg = /^([1-9]|[12][0-9]|30|31)$/
        if (reg.test(value)) {
          this.model.expireDay = Number(value);
          callback();
        } else {
          callback(new Error("请输入1-30的整数"));
        }
      }
    }
  }
  private validateExpireDate(rule, value, callback) {
    if ("SOME" !== this.model.lockEndDate) {
      callback();
    } else {
      if (value) {
        callback();
      } else {
        callback(new Error("日期不能为空"));
      }
    }
  }
  private created() {
    this.model.queueCategory = this.queueType;
    // 查询所有日期策略
    this.queueService.queryAllDateStrategy().subscribe(data => {
      this.strategy = data;
    });
  }
}
</script>

<style lang="less" scoped>
.add-queue-title {
  padding-bottom: 30px;
  padding-left: 30px;
  font-size: 18px;
  font-weight: bold;
}
.agent-box {
  margin-bottom: 22px;
  .text-right {
    text-align: right;
  }
}
.calendar {
  overflow: hidden;
  margin: 0 200px 22px;
  border-top: 1px solid #dcdfe6;
  border-left: 1px solid #dcdfe6;
  .calendarItem {
    float: left;
    width: 10%;
    box-sizing: border-box;
    line-height: 20px;
    text-align: center;
    border-bottom: 1px solid #dcdfe6;
    border-right: 1px solid #dcdfe6;
    &.active {
      background-color: #e4e7ed;
    }
  }
}
.history-table {
  /deep/ .el-pagination .el-select .el-input {
    width: 100px !important;
  }
  /deep/ .el-pagination__editor.el-input {
    width: 50px !important;
  }
}
.inpTextarea {
  width: 505px;
}

.btncls {
    margin-left: -26px;
    padding: 0 20px;
    min-width: 63px;
}
</style>
