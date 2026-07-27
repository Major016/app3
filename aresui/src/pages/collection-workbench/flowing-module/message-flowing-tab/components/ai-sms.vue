<template>
  <div>
    <data-form
      ref="deductForm"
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
          />
        </el-form-item>
        <el-form-item label="手机号:" prop="contId">
          <el-select v-model="formValues.contId" placeholder="请选择手机号">
            <el-option
              v-for="item in contactNumber"
              :key="item.id"
              :label="item.contValue + `（${item.contactRelation}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="短信码:" prop="templateCode">
          <el-input
            v-model="formValues.templateCode"
            placeholder="请输入短信码"
          />
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="tableList"
      @onPageChange="handlePageChange"
      :page="pageService"
    >
      <template slot="columns">
        <el-table-column prop="sendOrReveivedTime" label="操作时间" />
        <el-table-column prop="smsSerial" label="短信流水号" />
        <el-table-column prop="sendTargetName" label="发送对象" />
        <el-table-column prop="receivePhone" label="手机号" />
        <el-table-column prop="templateCode" label="短信码" />
        <el-table-column prop="nluResult" label="NUL识别结果" />
        <el-table-column prop="templateName" label="短信模版名称" />
        <el-table-column prop="sendRole" label="交互方向">
          <template slot-scope="{ row }">
            <div>
              {{ row.sendRole === "SEND" ? "发送" : null }}
              {{ row.sendRole === "RECEIVE" ? "接收" : null }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="smsContext" label="发送/接受内容" />
        <el-table-column prop="oprateor" label="操作人" />
        <el-table-column label="操作">
          <template slot-scope="{ row }">
            <el-button type="text" @click="handleClickDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <el-dialog
      title="短信详情"
      :visible.sync="modalVisible"
      width="50%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
    >
      <ul class="chat-list" infinite-scroll-disabled="disabled">
        <li
          v-for="(v, i) in detail.aiSmsSessionDetailVoList"
          :key="i"
          :class="v.sendRole === 'AI' ? 'list-item-right' : 'list-item-left'"
        >
          <el-avatar
            size="large"
            v-show="v.sendRole === 'C'"
            class="avatar-left"
          >
            <span style="font-size: 12px"> 客 </span>
          </el-avatar>

          <div class="text-content">
            <span>
              {{
                v.sendRole === "C"
                  ? detail.sendTargetName + `${"　" + v.sendOrReveivedTime}`
                  : v.sendOrReveivedTime
              }}
            </span>
            <div class="text">{{ v.smsContext }}</div>
          </div>

          <el-avatar
            size="large"
            v-show="v.sendRole === 'AI'"
            class="avatar-right"
          >
            <span style="font-size: 12px"> AI </span>
          </el-avatar>
        </li>
      </ul>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";

@Component
export default class AiSms extends Vue {
  @Dependencies(PageService) private pageService: PageService;

  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;

  @Prop({ default: "" }) private caseNumber;
  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;

  private formValues = {
    date: [],
    contId: "",
    templateCode: "",
  };

  private tableList = [];

  private detail = {};

  private List = [
    {
      role: "s",
      contactName: "人",
      socialRelation: "内容内容内容",
      sendTime: "12:59 59",
      content: "长内容内容内长内容内容内长内容内容内",
    },
    {
      role: "c",
      contactName: "人",
      socialRelation: "内容内容内容",
      sendTime: "12:59 59",
      content: "长内容内容内长内容内容内长内容内容内",
    },
  ];

  private modalVisible = false;

  private created() {
    this.setDate();
    this.requestData();
  }

  private setDate() {
    const nowTimes = new Date(Date.now());
    const getDate = (time, state) => {
      if (time) {
        const val = new Date(time);
        const Y = val.getFullYear();
        const M =
          val.getMonth() + 1 < 10
            ? "0" + (val.getMonth() + 1)
            : val.getMonth() + 1;
        const D = val.getDate() < 10 ? "0" + val.getDate() : val.getDate();
        return state === "old"
          ? Y + "-" + M + "-" + D + ` 00:00:00`
          : Y + "-" + M + "-" + D + ` 23:59:59`;
      }
    };
    const oldDate = getDate(nowTimes, "old");
    const nowDate = getDate(nowTimes, "now");
    this.$set(this.formValues, "date", [oldDate, nowDate]);

    console.log("contactNumbercontactNumbercontactNumber", this.contactNumber);

    const index = this.contactNumber.findIndex(
      (v) => v.contactRelation === "本人(注册号码)"
    );

    if (index !== -1) {
      this.$set(this.formValues, "contId", this.contactNumber[index].id);
    }
  }

  private requestData() {
    const startDate = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[0] : ""
    );
    const endDate = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[1] : ""
    );
    const contId = this.formValues.contId ? this.formValues.contId : undefined;
    const templateCode = this.formValues.templateCode
      ? this.formValues.templateCode
      : undefined;

    const params = {
      startDate,
      endDate,
      contId,
      caseNumber: this.passData.caseNumber,
      templateCode,
      pageNo: this.pageService.pageIndex,
      pageSize: this.pageService.pageSize,
    };

    this.caseOperatorPageService.getAiSmsRecordList(params).then((res) => {
      if (Array.isArray(res?.data?.list)) {
        this.tableList = res.data.list;
        this.pageService.total = res.data.total;
      }
    });
  }

  private handleClickSearch() {
    this.pageService.pageIndex = 1;
    // this.pageService.pageSize = 20;
    this.requestData();
  }

  private handleResetForm() {
    this.setDate();
    this.formValues.templateCode = "";
  }

  private handleClickDetail(row) {
    this.caseOperatorPageService.getAiSmsDetail({ id: row.id }).then((res) => {
      this.modalVisible = true;
      this.detail = res.data;
    });
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestData();
  }
}
</script>

<style lang="less" scoped>
.chat-list {
  margin: 0;
  padding: 0;

  li {
    margin-bottom: 20px;
  }

  li:last-child {
    margin-bottom: 0;
  }
}

.text {
  margin: 10px;
  padding: 10px;
  border-radius: 5px;
  max-width: 550px;
  word-break: break-word;
}

.text-content {
  > span:nth-child(1) {
    font-size: 12px;
    color: #5e6d82;
  }
}

.list-item-right {
  display: flex;
  justify-content: flex-end;

  .text-content {
    text-align: right;

    & > span {
      margin-right: 10px;
    }
  }
  .text {
    background: #bdf286;
    text-align: left;
  }
}

.list-item-left {
  display: flex;
  justify-content: flex-start;

  .text-content {
    text-align: left;

    & > span {
      margin-left: 10px;
    }
  }
  .text {
    background: #f2f2f2;
  }
}
.avatar-left {
  color: #65cdff;
  background: #c9edff;
}

.avatar-right {
  color: #fff;
  background: #783887;
}
.no-more {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  i {
    font-size: 20px;
  }
}
</style>



