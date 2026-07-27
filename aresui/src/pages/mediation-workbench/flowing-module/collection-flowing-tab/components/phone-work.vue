<template>
  <div class="phone-work" data-area-id="352" :data-area-attach-value="caseNumber">
    <div class="content-left">
      <el-card class="box-card">
        <ul class="chat-list" infinite-scroll-disabled="disabled">
          <li
            v-for="(v, i) in phoneWorkList"
            :key="i"
            :class="v.role === 's' ? 'list-item-right' : 'list-item-left'"
          >
            <el-tooltip effect="dark" :content="v.contactName" placement="top">
              <el-avatar size="large" v-show="v.role === 'c'" class="avatar-left">
                <span style="font-size: 12px">
                  {{ v.contactName }}
                </span>
              </el-avatar>
            </el-tooltip>

            <div class="text-content">
              <span>
                {{
                  v.role === "c"
                    ? v.socialRelation + `${"　" + v.sendTime}`
                    : v.sendTime
                }}
              </span>
              <div class="text">{{ v.content }}</div>
            </div>

            <el-tooltip effect="dark" :content="v.keFu" placement="top">
              <el-avatar
                size="large"
                v-show="v.role === 's'"
                class="avatar-right"
              >
                <span style="font-size: 12px">
                  {{ v.keFu }}
                </span>
              </el-avatar>
            </el-tooltip>
          </li>
        </ul>
        <p class="no-more">
          <el-button
            v-if="isAddData"
            type="text"
            :disabled="loading"
            @click="handleAddPage"
          >
            点击可追加50条数据
            <i :class="loading ? 'el-icon-loading' : 'el-icon-caret-bottom'">
            </i>
          </el-button>
          <el-button v-else type="text" disabled>没有更多了</el-button>
        </p>
      </el-card>
    </div>
    <div class="content-right">
      <data-form
        ref="ruleForm"
        :inline="false"
        :model="formValues"
        @onSearch="handleClickSearch"
        @handleResetForm="handleResetForm"
        autoSearch
        :traceValues="searchFormTraceValues"
      >
        <template slot="inputs">
          <el-form-item label="电话号码:" prop="mobile">
            <el-select
              clearable
              v-model="formValues.mobile"
              placeholder="请选择电话号码"
            >
              <el-option
                v-for="item in contactNumber"
                :key="item.id"
                :label="item.contValue + `（${item.contName}）`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="操作时间:" prop="date">
            <el-date-picker
              style="width: 350px"
              v-model="formValues.date"
              type="datetimerange"
              unlink-panels
              range-separator="-"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
          <el-form-item label="发送类型:" prop="role">
            <el-select
              clearable
              v-model="formValues.role"
              placeholder="请选择发送类型"
            >
              <el-option
                v-for="item in typeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </template>
      </data-form>
    </div>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { Dependencies } from "~/core/decorator";

interface FormItem {
  mobile: string;
  date?: Date[];
  role: string;
}

@Component
export default class PhoneWork extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;

  @Prop({ type: Object, default: () => {} }) private passData;
  @Prop({ type: Array, default: () => [] }) private contactNumber;
  @Prop({ default: "" }) private caseNumber;

  private formValues: FormItem = {
    mobile: "",
    date: [],
    role: "",
  };

  private pages = { pageNum: 1, pageSize: 50 };

  private phoneWorkList = [];

  private loading = false;

  private dataLength = 0;

  private telOptions = [
    {
      label: "坐席",
      value: "s",
    },
  ];

  private typeOptions = [
    {
      label: "坐席",
      value: "s",
    },
    {
      label: "客户",
      value: "c",
    },
  ];

  private searchFormTraceValues = { search: 353, reset: 354 }

  private get isAddData() {
    return this.pages.pageSize < this.dataLength ? true : false;
  }

  private created() {
    this.setDate();
    this.requestData();
  }

  private getDate(time, state) {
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
  }

  private setDate() {
    const nowTimes = new Date().getTime() - 24 * 60 * 60 * 1000;
    const oldTimes = nowTimes - 86400000 * 30;
    const oldDate = this.getDate(oldTimes, "old"); //一个月前的时间
    const nowDate = this.getDate(nowTimes, "now"); //昨天的时间
    this.$set(this.formValues, "date", [oldDate, nowDate]);
  }

  private handleResetForm() {
    this.formValues = {
      mobile: "",
      role: "",
    };
    this.setDate();
  }

  private requestData() {
    const from = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[0] : ""
    );
    const to = this.$filter.dateTimeFormat(
      this.formValues.date?.length ? this.formValues.date[1] : ""
    );
    const id = this.formValues.mobile ? this.formValues.mobile : undefined;
    const role = this.formValues.role ? this.formValues.role : undefined;
    const obj = this.contactNumber.find(
      (item) => item.id === this.formValues.mobile
    );
    const mobile = obj?.contValue;

    const params = {
      id,
      uid: this.passData.uid,
      from: from ? from : undefined,
      to: to ? to : undefined,
      mobile,
      role,
      ...this.pages,
    };

    this.caseOperatorPageService.smsRecordResult(params).subscribe((res) => {
      this.loading = false;
      this.dataLength = res.total;
      this.phoneWorkList = res.total === 0 ? [] : res.list;
    });
  }

  private handleClickSearch() {
    this.requestData();
  }

  private handleAddPage() {
    this.pages.pageSize += 50;
    this.loading = true;
    this.requestData();
  }
}
</script>

<style lang="less" scoped>
.phone-work {
  display: flex;
  justify-content: space-between;
}
.content-left {
  width: 60%;
  max-height: 600px;
  overflow-y: auto;
}

.content-right {
  width: 40%;
}

.chat-list {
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
