<template>
  <section class="page tenant-config-manage">
    <tenant-config-form
      ref="tenantConfigForm"
      @handleClickSearch="handleClickSearch"
    />

    <tenant-config-table
      :pageService="pageService"
      :tableList="tenantConfigList"
      @handleClickEdit="handleClickEdit"
      @handlePageChange="handlePageChange"
      @handleClickAddList="handleClickModalAdd"
      @handleClickView="handleClickView"
    />

    <add-config-modal
      :modalTitle="modalTitle"
      ref="addConfigModal"
      :addConfigDetail="addConfigDetail"
      @handleModalConfirm="handleModalConfirm"
    />
  </section>
</template>

<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TenantConfigService } from "~/services/management-service/tenant-config.service";

@Layout("workspace")
@Component({
  components: {
    TenantConfigForm: () => import("./components/tenant-config-form.vue"),
    AddConfigModal: () => import("./components/add-config-modal.vue"),
    TenantConfigTable: () => import("./components/tenant-config-table.vue"),
  },
})
export default class TenantConfiguration extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TenantConfigService)
  private tenantConfigService: TenantConfigService;

  @Ref("addConfigModal") private addConfigModal!: any;

  private modalTitle = "add";
  private tenantConfigList = [];
  private addConfigDetail = {};
  private Values: any = {};

  private requestList() {
    const pages = {
      page: this.pageService.pageIndex,
      size: this.pageService.pageSize,
    };
    const reqData = { ...this.Values, ...pages };
    const updatedAt = this.Values?.updatedAt;
    if (updatedAt?.length > 0) {
      reqData.updatedAtStart = this.$filter.dateRanageFormat(updatedAt).start;
      reqData.updatedAtEnd = this.$filter.dateRanageFormat(updatedAt).end;
    }
    delete reqData.updatedAt;
    this.tenantConfigService.getTenantConfigList(reqData).subscribe((res) => {
      if (typeof res !== "number") {
        this.tenantConfigList = res.data?.content;
        this.pageService.total = res.data?.totalElements;
      }
    });
  }

  private requestAdd(data) {
    this.tenantConfigService.tenantAdd(data).subscribe((res) => {
      if (typeof res !== "number") {
        this.addConfigModal.addConfigVisible = false;
        this.requestList();
        this.addConfigModal.tableModalFormRef.resetFields();
      }
    });
  }

  private requestDetail(detailId) {
    this.tenantConfigService
      .tenantDetail({ code: detailId })
      .subscribe((res) => {
        if (typeof res !== "number") {
          this.addConfigDetail = res?.data;
          this.addConfigModal.addConfigVisible = true;
        }
      });
  }

  private requestEdit(row) {
    this.tenantConfigService.tenantUpdate(row).subscribe((res) => {
      if (typeof res !== "number") {
        this.addConfigModal.addConfigVisible = false;
        this.requestList();
      }
    });
  }

  private created() {
    this.requestList();
  }

  private handleClickSearch(formValues) {
    const { name, status, type, updatedAt } = formValues;
    this.Values = { name, status, type, updatedAt };
    this.pageService.pageIndex = 1;
    this.requestList();
  }

  private handlePageChange(pages) {
    this.pageService = { ...pages };
    this.requestList();
  }

  private handleClickModalAdd() {
    this.modalTitle = "add";
    this.addConfigModal.addConfigVisible = true;
  }

  private handleClickEdit(row) {
    this.modalTitle = "edit";
    this.requestDetail(row.code);
  }

  private handleClickView(row) {
    this.modalTitle = "view";
    this.requestDetail(row.code);
  }

  private handleModalConfirm(modalValues) {
    if (this.modalTitle === "add") {
      this.requestAdd(modalValues);
    } else {
      this.requestEdit(modalValues);
    }
  }
}
</script>

<style lang="less" scoped>
</style>
