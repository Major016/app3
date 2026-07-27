<template>
  <div class="ai-support-strategy-config">
    <page-form
      :phoneTypeOptions="phoneTypeOptions"
      @handleClickSearch="handleClickSearch"
    />
    <page-table
      :tableList="tableList"
      :pageService="pageService"
      :phoneTypeOptions="phoneTypeOptions"
      @handleClickAdd="handleClickAdd"
      @handlePageChange="handlePageChange"
      @handleClick="handleClick"
    />
    <ai-modal
      ref="ai-modal"
      :modalInfo="modalInfo"
      :phoneTypeOptions="phoneTypeOptions"
      @handleSubmitForm="handleSubmitForm"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { AiSupportStrategyConfigSericve } from "~/services/traffic-settings/ai-support-strategy-config";

@Component({
  components: {
    PageForm: () => import("./components/pageForm.vue"),
    PageTable: () => import("./components/pageTable.vue"),
    AiModal: () => import("./components/modal.vue"),
  },
})
@Layout("workspace")
export default class AiSupportStrategyConfig extends Vue {
  @Dependencies(AiSupportStrategyConfigSericve)
  private aiSupportStrategyConfigSericve: AiSupportStrategyConfigSericve;

  @Dependencies(PageService) private pageService: PageService;

  private tableList = [];

  private phoneTypeOptions = [];

  private formValues = {};

  private modalInfo = {};

  private getList() {
    this.aiSupportStrategyConfigSericve
      .aiassistStrategyQuery({
        page: this.pageService.pageIndex,
        size: this.pageService.pageSize,
        ...this.formValues,
      })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {
          this.tableList = res.content;
          this.pageService.total = res.totalElements;
        }
      });
  }

  private getPhoneType() {
    this.aiSupportStrategyConfigSericve
      .aiassistConfigGetPhoneType({})
      .subscribe((res: []) => {
        if (Array.isArray(res)) {
          this.phoneTypeOptions = res;
        }
      });
  }

  private created() {
    this.getList();
    this.getPhoneType();
  }

  private handleClickSearch(formValues) {
    this.pageService.pageIndex = 1;

    const { callTime } = formValues;
    const params = {
      ...formValues,
      callTime: formValues.callMode === "TMG" ? callTime : undefined,
    };
    for (const item in params) {
      if (params[item] === "" || !params[item]) {
        params[item] = undefined;
      }
    }
    this.formValues = params;
    this.getList();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.getList();
  }

  private handleClickAdd() {
    (this.$refs["ai-modal"] as any).modalTitle = "add";
    (this.$refs["ai-modal"] as any).visible = true;
  }

  private handleClick(code, row) {
    if (code === "copy") {
      this.aiSupportStrategyConfigSericve
        .aiassistStrategyCopy({ id: row.id })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            (this.$refs["ai-modal"] as any).modalTitle = code;
            (this.$refs["ai-modal"] as any).visible = true;
            this.modalInfo = { ...res };
          }
        });
    } else {
      this.aiSupportStrategyConfigSericve
        .aiassistStrategyGet({ id: row.id })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            (this.$refs["ai-modal"] as any).modalTitle = code;
            (this.$refs["ai-modal"] as any).visible = true;
            this.modalInfo = { ...res };
          }
        });
    }
  }

  private handleSubmitForm(value, code) {
    const { mode, hengineCode, callMode, callTime } = value;
    const params = {
      ...value,
      hengineCode: mode === "STRATEGY" ? hengineCode : "",
      callMode: mode === "STRATEGY" ? callMode : "",
      callTime: mode === "STRATEGY" && callMode === "TMG" ? callTime : "",
    };

    switch (code) {
      case "add":
      case "copy":
        this.aiSupportStrategyConfigSericve
          .aiassistStrategyAdd({ ...params })
          .subscribe((res) => {
            if (res !== 422 && res !== 500 && res !== 400) {
              this.$message.success("操作成功");
              this.getList();
              (this.$refs["ai-modal"] as any).visible = false;
            }
          });
        break;
      case "edit":
        this.aiSupportStrategyConfigSericve
          .aiassistStrategyUpdate({ ...params })
          .subscribe((res) => {
            if (res !== 422 && res !== 500 && res !== 400) {
              this.$message.success("操作成功");
              this.getList();
              (this.$refs["ai-modal"] as any).visible = false;
            }
          });
        break;
      default:
        break;
    }
  }
}
</script>
  
<style lang="less" scoped>
</style>