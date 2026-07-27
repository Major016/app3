
<template>
  <div class="order-tab">
    <div class="search-container">
      <span><em class="required">*</em>&nbsp;部分还款：</span>
      <el-select
        class="select"
        v-model="formModel.partRepayFlag"
        size="small"
        placeholder=""
      >
        <el-option
          v-for="{ index, label, value } in partRepayoptions"
          :key="index"
          :label="label"
          :value="value"
        >
        </el-option>
      </el-select>
      <div class="order-select">
        <el-select
          class="input"
          v-model="formModel.orderNo"
          multiple
          filterable
          clearable
          placeholder="请输入分期订单号"
          collapse-tags
          @change="handleOrderChange"
        >
          <el-option
            v-for="{ index, orderNo } in allOrderList"
            :key="index"
            :label="orderNo"
            :value="orderNo"
          >
          </el-option>
        </el-select>
      </div>
    </div>
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>全部待还计划</span>
        <el-button
          style="float: right; padding: 3px 0"
          type="text"
          @click="refreshData"
        >
          刷新
        </el-button>
      </div>

      <div class="table-content">
        <el-table
          :data="paginatedOrderList"
          row-key="id"
          ref="multipleTable"
          size="small"
          @select="handleSelect"
          @select-all="handleSelectAll"
        >
          <el-table-column
            type="selection"
            width="55"
            :selectable="selectable"
          />
          <el-table-column
            label="分期订单号"
            prop="orderNo"
            align="center"
            width="130"
          />
          <el-table-column label="状态" prop="statusDesc" align="center" />
          <el-table-column
            label="分期计划号"
            prop="planNo"
            align="center"
            width="150"
          />
          <el-table-column label="资方" prop="bank" align="center" />
          <el-table-column label="资金包" prop="assetId" align="center" />
          <el-table-column label="期数" prop="stageNo" align="center" />
          <el-table-column label="应还金额" prop="leftAmount" align="center" />
          <el-table-column label="还款日期" prop="repayDate" align="center" />
          <el-table-column
            label="逾期状态"
            prop="exceedStatus"
            align="center"
          />
        </el-table>
        <el-pagination
          :current-page="localPageService.pageIndex"
          :layout="localPageService.layout"
          :page-size="localPageService.size"
          :page-sizes="localPageService.pageSizeOpts"
          :total="localPageService.total"
          @current-change="pageIndexChange"
          @size-change="pageSizeChange"
          size="small"
          style="margin: 10px 0; text-align: right"
        ></el-pagination>
      </div>
    </el-card>
    <div class="add-appointment">
      <el-button
        @click="addAppointment"
        type="primary"
        size="small"
        :disabled="isSelectionEmpty"
        >添加至预约</el-button
      >
    </div>
    <el-card class="box-card" v-if="appointmentList.length > 0">
      <div slot="header" class="clearfix">
        <span>已选预约</span>
      </div>
      <div class="table-content">
        <el-table
          ref="tableData"
          show-summary
          :summary-method="getSummaries"
          :data="appointmentList"
        >
          <el-table-column
            label="分期订单号"
            prop="orderNo"
            align="center"
            width="130"
          />
          <el-table-column label="状态" prop="statusDesc" align="center" />
          <el-table-column
            label="分期计划号"
            prop="planNo"
            align="center"
            width="150"
          />
          <el-table-column label="资方" prop="bank" align="center" />
          <el-table-column label="资金包" prop="assetId" align="center" />
          <el-table-column label="期数" prop="stageNo" align="center" />
          <el-table-column label="还款日期" prop="repayDate" align="center" />
          <el-table-column label="应还金额" prop="leftAmount" align="center" />
          <el-table-column label="还款金额" prop="repayAmount" align="center" />
        </el-table>
      </div>
    </el-card>
    <div class="add-appointment" v-if="appointmentList.length > 0">
      <el-button @click="removeAppointment" type="primary" size="small"
        >移除预约</el-button
      >
    </div>
    <div class="operate-buttons">
      <el-button plain size="small" @click="cancel" class="bgf">取消</el-button>
      <el-button type="primary" size="small" @click="submitOrder">
        提交
      </el-button>
    </div>
  </div>
</template>

<script lang="ts">
import BigNumber from "bignumber.js";
import { Vue, Component, Watch, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { Notification } from "element-ui";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";

@Component({})
export default class Order extends Vue {
  @Prop({ type: String, default: "" }) private caseNumber;
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;

  @Prop()
  private modalVisible;

  private partRepayoptions = [
    { label: "否", value: "N" },
    { label: "是", value: "Y" },
  ];

  private formModel = {
    partRepayFlag: "N",
    orderNo: "",
  };

  private allList: any = []; // 所有原始数据
  private orderList: any = []; // 筛选后的原始数据
  private currentPage = 1;
  private pageSize = 20;
  private appointmentList: any = [];

  // 存储所有选中的行数据，使用 Map 保证唯一性
  private allSelectedRows: any = {};
  private isPolling = false;
  private pollingTimer: any = null;

  // 本地分页服务
  private get localPageService() {
    return {
      pageIndex: this.currentPage,
      size: this.pageSize,
      total: this.orderList.length,
      pageSizeOpts: [20, 40, 60, 100, 200],
      layout: "prev, pager, next, sizes",
    };
  }

  private get isSelectionEmpty() {
    return Object.keys(this.allSelectedRows).length === 0;
  }

  private get allOrderList() {
    // 去重之后的订单编号
    const seen = new Set();
    return this.allList.filter((item) => {
      if (seen.has(item.orderNo)) {
        return false;
      } else {
        seen.add(item.orderNo);
        return true;
      }
    });
  }

  // 恢复当前页的选中状态
  private restoreSelection() {
    if (this.$refs.multipleTable) {
      // 先清空当前选择
      (this.$refs.multipleTable as any).clearSelection();

      // 设置当前页应该选中的行
      this.$nextTick(() => {
        this.paginatedOrderList.forEach((row) => {
          if (this.allSelectedRows.hasOwnProperty(row.id)) {
            (this.$refs.multipleTable as any).toggleRowSelection(row, true);
          }
        });
      });
    }
  }

  @Watch("modalVisible", { immediate: true }) private changeVisiable(newVal) {
    if (!newVal) {
      this.allList = [];
      this.orderList = [];
      this.currentPage = 1;
      this.pageSize = 20;
      this.formModel = {
        partRepayFlag: "N",
        orderNo: "",
      };
      this.allSelectedRows = {};
      (this.$refs.multipleTable as any)?.clearSelection();
      // 停止轮询
      if (this.pollingTimer) {
        clearTimeout(this.pollingTimer);
      }
      this.isPolling = false;
    } else {
      this.refreshData();
    }
  }

  // 计算分页后的数据
  private get paginatedOrderList() {
    const start = (this.currentPage - 1) * this.pageSize;
    const end = start + this.pageSize;
    return this.orderList.slice(start, end);
  }

  // 复选框禁用
  private selectable(row) {
    return row.setGray ? false : true;
  }

  private handleOrderChange(selectedOrderList) {
    // 清除表格的所有勾选
    (this.$refs.multipleTable as any).clearSelection();
    this.allSelectedRows = {};
    this.currentPage = 1;
    if (selectedOrderList?.length > 0) {
      this.orderList = this.allList.filter(
        (item) =>
          selectedOrderList?.includes(item?.orderNo) &&
          !this.appointmentList?.some((citem) => citem.id === item.id)
      );
    } else {
      this.orderList = this.allList.filter(
        (item) => !this.appointmentList?.some((citem) => citem.id === item.id)
      );
    }
  }

  // 处理单个选择
  private handleSelect(selection, row) {
    const isSelected = selection.includes(row);

    if (isSelected) {
      // === 选中操作 ===
      this.handleSelectRow(row);
    } else {
      // === 取消选中操作 ===
      this.handleDeselectRow(row);
    }
  }
  // 处理全选
  private handleSelectAll(selection) {
    if (selection.length === 0) {
      // 取消全选：只移除当前页的选中状态
      this.paginatedOrderList.forEach((row) => {
        if (this.allSelectedRows.hasOwnProperty(row.id)) {
          this.$delete(this.allSelectedRows, row.id);
        }
      });
    } else {
      // 全选：添加当前页中所有可选的行
      this.paginatedOrderList.forEach((row, index) => {
        if (
          this.selectable(row) &&
          !this.allSelectedRows.hasOwnProperty(row.id)
        ) {
          this.$set(this.allSelectedRows, row.id, row);
        }
      });
    }
  }

  // 选中行的处理
  private handleSelectRow(row) {
    // 1. 添加当前行
    this.$set(this.allSelectedRows, row.id, row);
    // 2. 自动选中当前行之前的所有可选行（跨页）
    this.autoSelectPreviousRows(row.id);
    this.restoreSelection();
  }

  // 取消选中行的处理
  private handleDeselectRow(row) {
    // 1. 移除当前行
    this.$delete(this.allSelectedRows, row.id);
    // 2. 自动取消选中当前行及之后的所有行（跨页）
    this.autoDeselectFollowingRows(row.id);
    this.restoreSelection();
  }

  // 自动选中前面的所有行（跨页）
  private autoSelectPreviousRows(currentId) {
    // 遍历所有数据中ID小于当前ID的行
    for (const dataRow of this.orderList) {
      if (
        dataRow.id < currentId &&
        this.selectable(dataRow) &&
        !this.allSelectedRows.hasOwnProperty(dataRow.id)
      ) {
        this.$set(this.allSelectedRows, dataRow.id, dataRow);
      }
      if (dataRow.id >= currentId) {
        break;
      }
    }
  }

  // 自动取消选中后面的所有行（跨页）
  private autoDeselectFollowingRows(currentId) {
    // 遍历所有数据中ID大于等于当前ID的行
    for (const dataRow of this.orderList) {
      if (
        dataRow.id >= currentId &&
        this.allSelectedRows.hasOwnProperty(dataRow.id)
      ) {
        this.$delete(this.allSelectedRows, dataRow.id);
      }
    }
  }

  private pageIndexChange(val) {
    this.currentPage = val;
    this.$nextTick(() => {
      this.restoreSelection();
    });
  }

  private pageSizeChange(val) {
    this.currentPage = 1;
    this.pageSize = val;
    this.$nextTick(() => {
      this.restoreSelection();
    });
  }

  private refreshData() {
    this.$emit("setLoadingValue", "orderList", true);
    this.formModel.orderNo = "";
    this.allSelectedRows = {};
    // 刷新的时候，需要清空已选预约列表
    this.appointmentList = [];
    (this.$refs.multipleTable as any)?.clearSelection();
    this.offlineRepaymentService
      .getOrderList({
        caseNumber: this.caseNumber,
      })
      .then((res) => {
        if (res.code !== 200) return;
        const planInfos = (res?.data?.planInfos || []).map((item, index) => {
          return {
            ...item,
            id: index + 1,
          };
        });
        this.allList = [...planInfos];
        this.orderList = [...planInfos];
        this.currentPage = 1;
      })
      .finally(() => {
        this.$emit("setLoadingValue", "orderList", false);
      });
  }

  private calculateTotalAmount(list: any): number {
    const total = list
      ?.map((e) => new BigNumber(e || 0))
      .reduce((a, b) => a.plus(b), new BigNumber(0));
    return parseFloat(total.toFixed(2));
  }

  private getSummaries(param) {
    const { columns, data } = param;
    const sums: any = [];
    columns.forEach((column, index) => {
      const values = data.map((item) => item[column.property]);
      sums[index] =
        index === 0
          ? "汇总金额："
          : ["leftAmount", "repayAmount"].includes(column.property)
          ? this.calculateTotalAmount(values)
          : "";
    });
    return sums;
  }

  private addAppointment() {
    // 获取选中的行数据
    const selectedRows: any = Object.values(this.allSelectedRows);
    if (selectedRows.length <= 0) {
      this.$message.warning("请先勾选需要预约的项");
      return;
    }

    const allList = [...this.appointmentList, ...selectedRows];
    // 将选中项添加到预约列表
    const planInfos = allList?.map((item) => ({
      orderNo: item.orderNo,
      planNo: item.planNo,
      repayDate: item.repayDate,
    }));
    this.$emit("setLoadingValue", "trailOrder", true);
    this.offlineRepaymentService
      .trailOrder({
        caseNumber: this.caseNumber,
        planInfos,
      })
      .then((res) => {
        if(!res || typeof res !== 'object') return;
        const { planInfos } = res?.data || {};
        const newList = planInfos?.map((item) => {
          const target = allList.find(
            (e) => e.orderNo === item.orderNo && e.planNo === item.planNo
          );
          return { ...item, ...target };
        });
        this.appointmentList = [...newList];
        // 从orderList中移除已添加到预约的项
        const selectedIds = allList.map((row: any) => row.id);
        this.orderList = this.orderList.filter(
          (item) => !selectedIds.includes(item.id)
        );

        // 清空选中项
        this.allSelectedRows = {};

        // 清空表格的选择状态
        if (this.$refs.multipleTable) {
          (this.$refs.multipleTable as any).clearSelection();
        }

        // 重置到第一页
        this.currentPage = 1;
      })
      .finally(() => {
        this.$emit("setLoadingValue", "trailOrder", false);
      });
  }

  private removeAppointment() {
    // 清空预约列表
    this.appointmentList = [];
    // 恢复orderList为原始数据，并根据搜索条件过滤
    if (this.formModel.orderNo && this.formModel.orderNo.length > 0) {
      // 如果有选中的订单号，则只显示这些订单号相关的数据
      this.orderList = this.allList.filter((item) =>
        this.formModel.orderNo.includes(item.orderNo)
      );
    } else {
      // 如果没有选中的订单号，则显示所有数据
      this.orderList = [...this.allList];
    }
    // 重置到第一页
    this.currentPage = 1;
    // 清空选中项
    this.allSelectedRows = {};
    // 清空表格的选择状态
    if (this.$refs.multipleTable) {
      (this.$refs.multipleTable as any).clearSelection();
    }
  }

  private submitOrder() {
    // 订单类
    if (this.appointmentList.length <= 0) {
      this.$message.warning("请先添加需要预约的项");
      return;
    }
    // 防止重复提交
    if (this.isPolling) {
      this.$message.warning("正在处理中，请勿重复提交");
      return;
    }
    this.$emit("setLoadingValue", "orderApply", true);
    const repayAmount = this.calculateTotalAmount(
      this.appointmentList?.map((e) => e.repayAmount)
    );

    const leftAmount = this.calculateTotalAmount(
      this.appointmentList?.map((e) => e.leftAmount)
    );

    this.offlineRepaymentService
      .orderApply({
        caseNumber: this.caseNumber,
        planInfos: this.appointmentList,
        partRepayFlag: this.formModel.partRepayFlag,
        leftAmount,
        repayAmount,
      })
      .then((res) => {
        if (res?.data?.requestSerial) {
          // 开始轮询
          this.startPolling(res.data?.requestSerial);
        } else {
          this.$message.error("提交失败，请稍后重试");
        }
      })
      .finally(() => {
        this.$emit("setLoadingValue", "orderApply", false);
      });
  }

  private startPolling(requestSerial: string) {
    // 设置轮询状态
    this.isPolling = true;

    let pollCount = 0;
    const maxPollCount = 30;
    const pollInterval = 1000; // 1秒
    this.$emit("setLoadingValue", "orderApplyResult", true);

    const poll = () => {
      // 保存定时器引用，便于取消
      this.pollingTimer = setTimeout(() => {
        pollCount++;

        this.offlineRepaymentService
          .orderApplyResult({
            requestSerial,
          })
          .then(
            (res) => {
              // 如果返回code = 15000015，继续轮询
              if (res?.code === 15000015) {
                if (pollCount < maxPollCount) {
                  poll();
                } else {
                  // 轮询30次仍未成功
                  this.$message.error("系统请求超时，请稍后再试！");
                  this.isPolling = false;
                  this.$emit("setLoadingValue", "orderApplyResult", false);
                }
              } else if (res.success) {
                // 成功处理
                this.$message.success("提交成功");
                this.isPolling = false;
                this.$emit("setLoadingValue", "orderApplyResult", false);
                this.$emit("cancel");
              } else {
                // 其他错误情况
                Notification.error(res?.message || "处理失败，请稍后重试");
                this.isPolling = false;
                this.$emit("setLoadingValue", "orderApplyResult", false);
              }
            },
            (error) => {
              // 接口调用出错
              this.isPolling = false;
              this.$emit("setLoadingValue", "orderApplyResult", false);
            }
          );
      }, pollInterval);
    };

    // 启动轮询
    poll();
  }
  // 在组件销毁前清除定时器
  private beforeDestroy() {
    if (this.pollingTimer) {
      clearTimeout(this.pollingTimer);
    }
  }

  private cancel() {
    // 停止轮询
    if (this.pollingTimer) {
      clearTimeout(this.pollingTimer);
    }
    this.isPolling = false;
    this.$emit("cancel");
  }
}
</script>

<style lang="less" scoped>
.search-container {
  display: flex;
  justify-content: end;
  align-items: center;
  .required {
    color: red;
  }
  .select {
    width: 65px;
    margin-right: 10px;
  }
  .input {
    width: 260px;
  }
}
.box-card {
  margin-top: 10px;
  padding: 6px;
  .table-content {
    margin-top: 10px;
  }
}
.add-appointment {
  margin-top: 10px;
}
.order-select {
  .el-input .el-input__inner {
    height: 26px !important;
  }
}
</style>
<style lang="less">
.order-select {
  .el-input .el-input__inner {
    height: 26px !important;
  }
}
</style>
