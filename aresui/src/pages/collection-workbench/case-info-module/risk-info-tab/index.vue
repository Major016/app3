<template>
  <div class="risk-info-tab" data-area-id="290" :data-area-attach-value="uid">
    <risk-info-form
      :businessTypesOptions="businessTypesOptions"
      :scenesOptions="scenesOptions"
      :typesOptions="typesOptions"
      @handleClickSearch="handleClickSearch"
      :traceValues="traceValues"
    />
    <risk-info-table
      :tableList="tableList"
      :pageService="pageService"
      @handlePageChange="handlePageChange"
    />
  </div>
</template>

<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Dependencies } from "~/core/decorator";
import { RiskInfo } from "~/services/collection-workbench/risk-info.service";

interface TableItem {
  createdAt: string;
  businessType: string;
  changeType: string;
  limit: string;
  scene: string[];
  adjustLimitType: string[];
  dueDate: string[];
}

export interface Values {
  date: Date[];
  businessTypes: string[];
  scenes: string[];
  types: string[];
}

@Component({
  components: {
    RiskInfoForm: () => import("./components/risk-info-form.vue"),
    RiskInfoTable: () => import("./components/risk-info-table.vue"),
  },
})
export default class RiskInfoTab extends Vue {
  @Dependencies(RiskInfo)
  private riskInfo: RiskInfo;

  @Dependencies(PageService) private pageService: PageService;

  @Prop({ type: String, default: "" }) private uid;

  private formValues: Values = {
    date: [
      this.$common.defaultDate("start", 30),
      this.$common.defaultDate("end"),
    ],
    businessTypes: [
      "HB_MICROCREDIT_LV1",
      "BUSINESS_LOAN",
      "CASH",
      "BALANCE_TRANSFE",
    ],
    scenes: [],
    types: [
      "TEMP_LIMIT_ADD",
      "TEMP_LIMIT_UPDATE",
      "TEMP_LIMIT_DEL",
      "MARKETING",
      "MARKETING_OPERATION",
      "PERPETUAL;NORMAL;FORCE_RECOVER;",
    ],
  };

  private tableList: TableItem[] = [];

  private businessTypesOptions = [
    {
      code: "HB_MICROCREDIT_LV1",
      name: "小额信用贷",
    },
  ];

  private scenesOptions = [
    {
      code: "APP",
      isHidden: false,
      name: "APP进件",
    },
  ];

  private typesOptions = [
    {
      code: "NO_CHANGE",
      name: "不变",
    },
  ];

  private traceValues: any = { search: 291, reset: 292, };

  private requestList() {
    const beginTime = this.$filter.dateFormat(
      this.formValues.date?.length ?  this.formValues.date[0] : ""
    );
    const endTime = this.$filter.dateFormat(
      this.formValues.date?.length ? this.formValues.date[1] : ""
    );

    const params = {
      uid: this.uid,
      beginTime: beginTime ? beginTime + ' 00:00:00'  : undefined,
      endTime: endTime ? endTime + ' 23:59:59' : undefined,
      businessTypes: this.formValues.businessTypes.length
        ? this.formValues.businessTypes
        : undefined,
      scenes: this.formValues.scenes.length
        ? this.formValues.scenes
        : undefined,
      types: this.formValues.types.length ? this.formValues.types : undefined,
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };

    this.riskInfo.adjustmentList({ ...params }).subscribe((res) => {
      this.pageService.total = res.totalElements;
      if (Array.isArray(res.content)) {
        this.tableList = res.content;
      }
    });
  }

  private requestOptions() {
    this.riskInfo.fieldConfig().subscribe((res) => {
      this.businessTypesOptions = res.businessTypes;
      this.typesOptions = res.adjustLimitTypes;
      this.scenesOptions = res.scenes;
    });
  }

  private created() {
    this.requestList();
    this.requestOptions();
  }

  private handleClickSearch(values) {
    this.formValues = { ...values };
    this.requestList();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestList();
  }
}
</script>

<style lang="less" scoped>
</style>
