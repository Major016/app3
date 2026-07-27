<template>
  <div class="derate-apply-inquire">
    <derate-apply-form
      ref="derateApplyForm"
      :activeName="activeName"
      :statusOptions="statusOptions"
      :adjustmentRangeOptions="adjustmentRangeOptions"
      :adjustmentCategoryOptions="adjustmentCategoryOptions"
      @handleClickSearch="handleClickSearch"
      @updateValue="updateValue"
    />
    <el-tabs type="border-card" v-model="activeName">
      <el-tab-pane label="历史数据" name="first">
        <derate-apply-table
          ref="derateApplyTable"
          :tableList="tableList"
          :statusOptions="statusOptions"
          :adjustmentRangeOptions="adjustmentRangeOptions"
          :pageService="pageService"
          @handleTablePageChange="handleTablePageChange"
        />
      </el-tab-pane>
      <el-tab-pane label="新数据" name="second">
        <new-derate-apply-table
          ref="derateApplyTable"
          :tableList="tableList"
          :statusOptions="options"
          :adjustmentRangeOptions="adjustmentRangeOptions"
          :pageService="pageService"
          @handleTablePageChange="handleTablePageChange"
          @handleSendTextMes="handleSendTextMes"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
      
      
<script lang="ts">
import { Vue, Component, Watch } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { FormValues } from "./components/derate-apply-form.vue";
import { RuleConfigService } from "~/services/management-service/derate-rule-config.service";
import { DerateApplyModalService } from "~/services/collection-workbench/derate-apply-modal.service";

interface DataItem {
  uid: string;
  adjustmentRange: string;
  adjustmentCategory: string;
  bpmNo: string;
  adjustmentAmountMin: string;
  adjustmentAmountMax: string;
  status: number;
  createdAtStart: string;
  createdAtEnd: string;
}

interface OptionItem {
  name: string;
  code: string;
}

@Layout("workspace")
@Component({
  components: {
    DerateApplyForm: () => import("./components/derate-apply-form.vue"),
    DerateApplyTable: () => import("./components/derate-apply-table.vue"),
    NewDerateApplyTable: () =>
      import("./components/new-derate-apply-table.vue"),
  },
})
export default class DerateApplyInquire extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(RuleConfigService) private ruleConfigService: RuleConfigService;
  @Dependencies(DerateApplyModalService)
  private derateApplyModalService: DerateApplyModalService;

  private activeName = "second";
  private tableList: DataItem[] = [];
  private formValues: FormValues = {
    createdAtStart: this.$common.defaultDate("start", 90),
    createdAtEnd: this.$common.defaultDate("end"),
  };
  private adjustmentRangeOptions: OptionItem[] = [];
  private adjustmentCategoryOptions: OptionItem[] = [];
  private statusOptions: OptionItem[] = [];
  private options = [
    {
      name: "审批中",
      code: "ARES_PENDING,APPLIED",
    },
    {
      name: "审批不通过",
      code: "ARES_REJECT,BPM_APPROVAL_FAIL",
    },
    {
      name: "处理中",
      code: "NOTARY_APPLY,NOTARY_SUCCESS,BPM_APPROVED_WAIT",
    },
    {
      name: "审批过期",
      code: "ARES_OVERDUE,BPM_APPROVED_OVERDUE",
    },
    {
      name: "减免失败",
      code: "APPLY_EXP,APPLIED_FAIL,FAIL,APPLY_WAIT,ARES_APPLY_WAIT,NOTARY_EXCEPTION",
    },
    {
      name: "赋强协议待签署",
      code: "NOTARY_WAIT",
    },
    {
      name: "减免成功",
      code: "SUCCESS",
    },
    {
      name: "部分成功",
      code: "PART_SUCCESS",
    },
  ];

  @Watch("activeName") private changeActiveName(newVal, lodVal) {
    this.tableList = [];
    this.pageService.total = 0;
    this.pageService.pageSize = 20;
    this.statusOptions = [];
    if (newVal === "first") {
      this.formValues = {
        createdAtStart: this.$common.defaultDate("start", 90),
        createdAtEnd: this.$common.defaultDate("end"),
      };
      (this.$refs["derateApplyForm"] as any).handleResetForm();
      this.pageService.pageIndex = 0;
      this.requestList();
      this.requestStatusOptions();
    } else if (newVal === "second") {
      this.formValues = {
        createdAtStart: this.$common.defaultDate("start", 90),
        createdAtEnd: this.$common.defaultDate("end"),
      };
      (this.$refs["derateApplyForm"] as any).handleResetForm();
      this.pageService.pageIndex = 1;
      this.statusOptions = this.options;
      this.newgetList();
    }
  }

  private requestList() {
    const pages = {
      page: this.pageService.pageIndex ? this.pageService.pageIndex - 1 : 0,
      size: this.pageService.pageSize,
    };

    this.ruleConfigService
      .getRecordList({ ...this.formValues, ...pages })
      .subscribe((res) => {
        this.tableList = res.content;
        this.pageService.total = res.totalElements;
      });
  }

  private newgetList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };

    this.derateApplyModalService
      .getApplyRecord({ ...this.formValues, ...pages })
      .subscribe((res) => {
        this.tableList = res.list;
        this.pageService.total = res.total;
      });
  }

  private requestAdjustmentRangeOptions() {
    this.ruleConfigService.adjustmentRangeOptions({}).subscribe((res) => {
      this.adjustmentRangeOptions = res.data;
    });
  }

  private requestAdjustmentCategoryOptions() {
    this.ruleConfigService.adjustmentCategoryOptions({}).subscribe((res) => {
      this.adjustmentCategoryOptions = res.data;
    });
  }

  private requestStatusOptions() {
    this.ruleConfigService.statusOptions({}).subscribe((res) => {
      this.statusOptions = res.data;
    });
  }

  private updateValue(values) {
    this.formValues = { ...values };
  }

  private mounted() {
    this.requestAdjustmentRangeOptions();
    this.requestAdjustmentCategoryOptions();
    this.newgetList();
    this.statusOptions = this.options;
  }

  private handleSendTextMes(row) {
    this.$confirm("确认再次给客户发送“赋强公证协议签署”短信?", "发送短信", {
      confirmButtonText: "发送",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.derateApplyModalService
          .signSmsSend({ applyNo: row.applyNo })
          .subscribe((res) => {
            if (res !== 422 && res !== 500) {
              this.$message.success("操作成功");
              this.newgetList();
            }
          });
      })
      .catch((err) => {
        console.log("errr", err);
      });
  }

  private handleClickSearch(formValues: FormValues) {
    const {
      uid,
      adjustmentRange,
      adjustmentCategory,
      bpmNo,
      adjustmentAmountMin,
      adjustmentAmountMax,
      status,
      date,
      operatorName,
    } = formValues;

    const createdAtStart = this.$filter.dateTimeFormat(
      date?.length ? date[0] : ""
    );

    const createdAtEnd = this.$filter.dateTimeFormat(
      date?.length ? date[1] : ""
    );

    const status1 = status ? status?.split(",") : undefined;

    const Values = {
      uid: uid ? uid : undefined,
      adjustmentRange: adjustmentRange ? adjustmentRange : undefined,
      adjustmentCategory: adjustmentCategory ? adjustmentCategory : undefined,
      bpmNo: bpmNo ? bpmNo : undefined,
      adjustmentAmountMin,
      adjustmentAmountMax,
      status: this.activeName === "second" ? status1 : status,
      createdAtStart: createdAtStart ? createdAtStart : undefined,
      createdAtEnd: createdAtEnd ? createdAtEnd : undefined,
      operatorName,
    };

    this.formValues = { ...Values };
    if (this.activeName === "first") {
      this.pageService.pageIndex = 0;
      this.requestList();
    } else if (this.activeName === "second") {
      this.pageService.pageIndex = 1;
      this.newgetList();
    }
  }

  private handleTablePageChange(pages) {
    this.pageService = { ...pages };
    if (this.activeName === "first") {
      this.requestList();
    } else if (this.activeName === "second") {
      this.newgetList();
    }
  }
}
</script>
      
<style lang="less" scoped>
</style>