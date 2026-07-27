<template>
  <div class="ai-parameter-configuration-config">
    <page-form
      :queueCodeOptions="queueCodeOptions"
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
      :tableOptions="tableOptions"
      :phoneTypeOptions="phoneTypeOptions"
      :modalInfo="modalInfo"
      :queueCodesOptions="queueCodesOptions"
      @handleSubmitForm="handleSubmitForm"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";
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
  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;

  @Dependencies(AiSupportStrategyConfigSericve)
  private aiSupportStrategyConfigSericve: AiSupportStrategyConfigSericve;

  @Dependencies(PageService) private pageService: PageService;

  private tableList = [];

  private phoneTypeOptions = [];

  private formValues = {};

  private modalInfo: any = {};

  private queueCodeOptions = [];

  private queueCodesOptions: any = [];

  private tableOptions = [];

  private getConstantconfigQuery() {
    this.aiParameterConfigurationConfig
      .constantconfigQuery({
        parentParamCode: "role_code_group",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {
          this.queueCodeOptions = res.content.map((item) => {
            return {
              queueCode: item.paramCode,
              queueName: item.paramName,
            };
          });
        }
      });
  }

  private getList() {
    this.aiParameterConfigurationConfig
      .aiassistConfigQuery({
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
    this.getPhoneType();
    this.getList();
    this.getConstantconfigQuery();
  }

  private handleClickSearch(formValues) {
    this.pageService.pageIndex = 1;

    const { queueCode } = formValues;

    const params = {
      ...formValues,
      queueCode: queueCode.toString(),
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

  private getDlOptions(type, id?) {
    return new Promise((resolve, reject) => {
      this.aiParameterConfigurationConfig
        .aiassistConfigGetQueue({ type, id })
        .subscribe(
          (res: any) => {
            return resolve(res);
          },
          (err) => reject(err)
        );
    });
  }

  private getModalDetail(id) {
    return new Promise((resolve, reject) => {
      this.aiParameterConfigurationConfig.aiassistConfigGet({ id }).subscribe(
        (res) => {
          return resolve(res);
        },
        (err) => reject(err)
      );
    });
  }

  private getModalCopyDetail(id) {
    return new Promise((resolve, reject) => {
      this.aiParameterConfigurationConfig.aiassistConfigCopy({ id }).subscribe(
        (res) => {
          return resolve(res);
        },
        (err) => reject(err)
      );
    });
  }

  private getModeOptions() {
    return new Promise((resolve, reject) => {
      this.aiParameterConfigurationConfig
        .aiassistConfigGetStrategys({})
        .subscribe(
          (res) => {
            return resolve(res);
          },
          (err) => reject(err)
        );
    });
  }

  private handleClickAdd() {
    Promise.all([this.getModeOptions(), this.getDlOptions("ALL")]).then(
      (res: any) => {
        if (res.length === 2) {
          this.tableOptions = res[0];
          this.queueCodesOptions = res[1];
          (this.$refs["ai-modal"] as any).modalTitle = "add";
          (this.$refs["ai-modal"] as any).visible = true;
        }
      }
    );
  }

  private handleClick(code, row) {
    (this.$refs["ai-modal"] as any).modalTitle = code;
    this.queueCodesOptions = [];
    switch (code) {
      case "look":
        Promise.all([this.getModeOptions(), this.getModalDetail(row.id)]).then(
          (res: any[]) => {
            if (res.length === 2) {
              this.tableOptions = res[0];
              const Ops = this.queueCodeOptions;
              this.queueCodesOptions = Ops;

              this.modalInfo = { ...res[1] };
              const tableOps = res[1].manuals.map((item, index) => {
                const arr = res[0].filter(
                  (v: any) =>
                    v.phoneType === item.phoneType && v.mode === "MANUAL"
                );
                return {
                  ...item,
                  strategyId: item.strategyName,
                  index,
                  sOps: arr,
                };
              });

              const tableOps1 = res[1].strategys.map((item, index) => {
                const arr = res[0].filter(
                  (v: any) =>
                    v.phoneType === item.phoneType && v.mode === "STRATEGY"
                );
                return {
                  ...item,
                  strategyId: item.strategyName,
                  index,
                  sOps: arr,
                };
              });
              this.modalInfo.manuals = tableOps;
              this.modalInfo.strategys = tableOps1;
              (this.$refs["ai-modal"] as any).visible = true;
            }
          }
        );
        break;
      case "edit":
        Promise.all([
          this.getModeOptions(),
          this.getDlOptions("EXCLUDE", row.id),
          this.getModalDetail(row.id),
        ]).then((res: any[]) => {
          if (res.length === 3) {
            this.tableOptions = res[0];
            this.queueCodesOptions = res[1];
            this.modalInfo = { ...res[2] };

            const tableOps = res[2].manuals.map((item, index) => {
              const arr = res[0].filter(
                (v: any) =>
                  v.phoneType === item.phoneType && v.mode === "MANUAL"
              );
              const mArr = arr.map((v1) => v1.strategyId);
              return {
                ...item,
                strategyId: mArr.includes(item.strategyId)
                  ? item.strategyId
                  : "",
                index,
                sOps: arr,
              };
            });

            const tableOps1 = res[2].strategys.map((item, index) => {
              const arr = res[0].filter(
                (v: any) =>
                  v.phoneType === item.phoneType && v.mode === "STRATEGY"
              );
              const mArr = arr.map((v1) => v1.strategyId);
              return {
                ...item,
                strategyId: mArr.includes(item.strategyId)
                  ? item.strategyId
                  : "",
                index,
                sOps: arr,
              };
            });
            this.modalInfo.manuals = tableOps;
            this.modalInfo.strategys = tableOps1;
            (this.$refs["ai-modal"] as any).visible = true;
          }
        });
        break;
      case "copy":
        Promise.all([
          this.getModeOptions(),
          this.getDlOptions("ALL"),
          this.getModalCopyDetail(row.id),
        ]).then((res: any[]) => {
          if (res.length === 3) {
            this.tableOptions = res[0];
            this.queueCodesOptions = res[1];
            this.modalInfo = { ...res[2] };

            const tableOps = res[2].manuals.map((item, index) => {
              const arr = res[0].filter(
                (v: any) =>
                  v.phoneType === item.phoneType && v.mode === "MANUAL"
              );
              const mArr = arr.map((v1) => v1.strategyId);
              return {
                ...item,
                strategyId: mArr.includes(item.strategyId)
                  ? item.strategyId
                  : "",
                index,
                sOps: arr,
              };
            });

            const tableOps1 = res[2].strategys.map((item, index) => {
              const arr = res[0].filter(
                (v: any) =>
                  v.phoneType === item.phoneType && v.mode === "STRATEGY"
              );
              const mArr = arr.map((v1) => v1.strategyId);
              return {
                ...item,
                strategyId: mArr.includes(item.strategyId)
                  ? item.strategyId
                  : "",
                index,
                sOps: arr,
              };
            });
            this.modalInfo.manuals = tableOps;
            this.modalInfo.strategys = tableOps1;
            (this.$refs["ai-modal"] as any).visible = true;
          }
        });
        break;
      default:
        break;
    }
  }

  private handleSubmitForm(value, code) {
    const { queueCodes, time, mode, manuals, strategys } = value;
    const params = {
      ...value,
      queueCodes: queueCodes.toString(),
      applyStartTime: time[0],
      applyEndTime: time[1],
      mode: mode.toString(),
      manuals: mode.includes("MANUAL") ? manuals.map((v) => v.strategyId) : [],
      strategys: mode.includes("STRATEGY")
        ? strategys.map((v) => v.strategyId)
        : [],
    };

    switch (code) {
      case "add":
      case "copy":
        this.aiParameterConfigurationConfig
          .aiassistConfigAdd(params)
          .subscribe((res) => {
            if (res !== 422 && res !== 500 && res !== 400) {
              this.$message.success("操作成功");
              (this.$refs["ai-modal"] as any).visible = false;
              this.getList();
            }
          });
        break;
      case "edit":
        this.aiParameterConfigurationConfig
          .aiassistConfigUpdate(params)
          .subscribe((res) => {
            if (res !== 422 && res !== 500 && res !== 400) {
              this.$message.success("操作成功");
              (this.$refs["ai-modal"] as any).visible = false;
              this.getList();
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