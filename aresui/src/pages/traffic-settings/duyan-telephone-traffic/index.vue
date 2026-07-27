<template>
  <div class="duyan-telephone-traffic">
    <duyan-telephone-traffic-form
      ref="duyan-telephone-traffic-form"
      @handleClickFormBatch="handleClickFormBatch"
      @handleClickSearch="handleClickSearch"
    />
    <duyan-telephone-traffic-table
      ref="duyan-telephone-traffic-table"
      :tableList="tableList"
      :pageService="pageService"
      @handlePageChange="handlePageChange"
      @handleClickAllot="handleClickAllot"
      @handleClickRemove="handleClickRemove"
      @handleClickBatchAllot="handleClickBatchAllot"
      @handleClickBatchRemove="handleClickBatchRemove"
    />
    <batch-config-modal
      ref="batch-config-modal"
      :inputLength="inputLength"
      :modalDescription="modalDescription"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Ref } from "vue-property-decorator";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { DuyanTelephoneTrafficService } from "~/services/common-service/duyan-telephone-traffic-service";

@Component({
  components: {
    DuyanTelephoneTrafficForm: () =>
      import("./components/duyan-telephone-traffic-form.vue"),
    DuyanTelephoneTrafficTable: () =>
      import("./components/duyan-telephone-traffic-table.vue"),
    BatchConfigModal: () => import("./components/batch-config-modal.vue"),
  },
})
@Layout("workspace")
export default class DuyanTelephoneTraffic extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(DuyanTelephoneTrafficService)
  private duyanTelephoneTrafficService: DuyanTelephoneTrafficService;

  @Ref("batch-config-modal") private batchConfigModal;
  @Ref("duyan-telephone-traffic-form") private duyanTelephoneTrafficForm;
  @Ref("duyan-telephone-traffic-table") private duyanTelephoneTrafficTable;

  private inputLength = 500;

  private values = {};

  private tableList = [];

  private modalDescription = "";

  private created() {
    this.requestList();
  }

  private requestList() {
    this.duyanTelephoneTrafficService
      .getAllUserList(this.values, this.pageService)
      .subscribe((res) => {
        if (Array.isArray(res?.data?.content)) {
          this.tableList = res.data.content;
          this.pageService.total = res.data.totalElements;
        }
      });
  }

  private handleClickSearch(values) {
    const { realName, userNames, userNamesList, accountIds, accountIdsList } =
      values;

    const params = {
      realName: realName ? realName : undefined,
      userName: userNames ? userNames : undefined,
      userNames: userNamesList.length ? userNamesList : undefined,
      accountId: accountIds ? accountIds : undefined,
      accountIds: accountIdsList.length ? accountIdsList : undefined,
    };

    this.values = { ...params };
    this.pageService.pageIndex = 1;
    this.requestList();
  }

  private handlePageChange(page) {
    this.requestList();
  }

  private batchAllocation(params) {
    this.duyanTelephoneTrafficService
      .batchAllocation({ userNames: params })
      .subscribe((res) => {
        if (res.code === 200) {
          this.$message.success("分配度言账号成功");
          this.requestList();
        } else {
          this.requestList();
        }
      });
  }

  private batchRemove(params) {
    this.duyanTelephoneTrafficService
      .batchRemove({ userNames: params })
      .subscribe((res) => {
        if (res.code === 200) {
          this.$message.success("移除度言账号成功");
          this.requestList();
        } else {
          this.requestList();
        }
      });
  }

  private handleClickAllot(userName) {
    this.$confirm("确认要分配吗?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.duyanTelephoneTrafficService
        .allocation({ userName })
        .subscribe((res) => {
          if (res.code === 200) {
            this.$message.success("分配度言账号成功");
            this.requestList();
          } else {
            this.requestList();
          }
        });
    });
  }

  private handleClickRemove(userName) {
    this.$confirm("确认要移除吗?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.duyanTelephoneTrafficService
        .remove({ userName })
        .subscribe((res) => {
          if (res.code === 200) {
            this.$message.success("移除度言账号成功");
            this.requestList();
          } else {
            this.requestList();
          }
        });
    });
  }

  private handleClickBatchAllot() {
    this.inputLength = 200;
    this.batchConfigModal.fitleValue.title = "批量分配";
    this.batchConfigModal.fitleValue.type = "BatchAllotSel";
    this.batchConfigModal.fitleValue.code = "BatchAllotList";
    this.modalDescription = `请输入需要分配的用户名，每行一条，最大支持${this.inputLength}条!`;
    this.batchConfigModal.batchConfigVisible = true;
  }

  private handleClickBatchRemove() {
    this.inputLength = 200;
    this.batchConfigModal.fitleValue.title = "批量移除";
    this.batchConfigModal.fitleValue.type = "BatchRemoveSel";
    this.batchConfigModal.fitleValue.code = "BatchRemoveList";
    this.modalDescription = `请输入需要移除的用户名，每行一条，最大支持${this.inputLength}条!`;
    this.batchConfigModal.batchConfigVisible = true;
  }

  private handleClickFormBatch(type) {
    this.inputLength = 500;
    this.batchConfigModal.batchConfigVisible = true;
    this.modalDescription = `支持输入多条数据，每行一条，最多${this.inputLength}条！`;

    if (type === "userNames") {
      this.batchConfigModal.fitleValue.type = "userNameSel";
      this.batchConfigModal.fitleValue.title = "用户名";
      this.batchConfigModal.fitleValue.code = "userNamesList";
    } else if (type === "accountIds") {
      this.batchConfigModal.fitleValue.type = "accountIdSel";
      this.batchConfigModal.fitleValue.title = "度言账号";
      this.batchConfigModal.fitleValue.code = "accountIdsList";
    }
  }

  private handleBatchConfigConfirm(list, title) {
    this.batchConfigModal.batchConfigVisible = false;
    this.duyanTelephoneTrafficForm.formValues[
      this.batchConfigModal.fitleValue.type
    ] = ["批量数据"];
    this.duyanTelephoneTrafficForm.formValues[
      this.batchConfigModal.fitleValue.code
    ] = list;
    this.duyanTelephoneTrafficForm.formValues[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";

    if (title === "批量分配") {
      this.batchAllocation(list);
    } else if (title === "批量移除") {
      this.batchRemove(list);
    }
  }
}
</script>

<style lang="less" scoped>
</style>
