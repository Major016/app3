<template>
  <div class="offline-repayment-modal">
    <el-dialog
      title="线下还款预约"
      :visible.sync="modalVisible"
      width="80%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      data-area-id="188"
      :show-close="false"
    >
      <section class="component" v-loading="isLoading">
        <el-descriptions title="客户信息" :column="4" size="medium">
          <el-descriptions-item label="客户姓名">
            {{ offlineCustomerInfo.customerName }}
          </el-descriptions-item>
          <el-descriptions-item label="注册手机号">
            {{ offlineCustomerInfo.phoneNum }}
          </el-descriptions-item>
          <el-descriptions-item label="Uid">
            {{ offlineCustomerInfo.uid }}</el-descriptions-item
          >
          <el-descriptions-item label="客户号">
            {{ offlineCustomerInfo.caseNumber }}
          </el-descriptions-item>
        </el-descriptions>

        <el-descriptions title="还款计划" :column="4" style="margin-top: 10px">
        </el-descriptions>
        <el-tabs v-model="activeName" @tab-click="handleTabClick">
          <el-tab-pane label="订单类" name="order">
            <Order
              :modalVisible="modalVisible"
              :caseNumber="caseNumber"
              @cancel="cancel"
              @setLoadingValue="setLoadingValue"
            />
          </el-tab-pane>
          <el-tab-pane label="账单类" name="payment">
            <Statement
              :modalVisible="modalVisible"
              :caseNumber="caseNumber"
              :reqPayment="reqPayment"
              @cancel="cancel"
              @setLoadingValue="setLoadingValue"
            />
          </el-tab-pane>
        </el-tabs>
      </section>
    </el-dialog>
  </div>
</template>

  <script lang="ts">
import { Vue, Component, Watch, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import Order from "./components/order.vue";
import Statement from "./components/statement.vue";
import { OfflineRepaymentService } from "~/services/collection-workbench/offline-repayment.service";

@Component({
  components: {
    Order,
    Statement,
  },
})
export default class OfflineRepaymentModal extends Vue {
  @Prop({ type: String, default: "" }) private caseNumber;
  @Prop({ type: Object, default: {} }) private offlineCustomerInfo;
  @Dependencies(OfflineRepaymentService)
  private offlineRepaymentService: OfflineRepaymentService;

  private modalVisible = false;
  private activeName = "order";
  private reqPayment = false; // 控制什么时候，调用账单类的列表接口

  private loading = {
    orderList: false,
    trailOrder: false,
    orderApply: false,
    orderApplyResult: false,
    enjoyList: false,
    trailEnjoy: false,
    enjoyApply: false,
    enjoyApplyResult: false,
  };

  private get isLoading() {
    return (
      this.loading.orderList ||
      this.loading.trailOrder ||
      this.loading.orderApply ||
      this.loading.orderApplyResult ||
      this.loading.enjoyList ||
      this.loading.trailEnjoy ||
      this.loading.enjoyApply ||
      this.loading.enjoyApplyResult
    );
  }

  private setLoadingValue(param, value) {
    this.loading[param] = value;
  }

  private handleTabClick(val) {
    if(val.name === 'payment'){
      this.reqPayment = true;
    }
    this.activeName = val.name;
  }

  @Watch("modalVisible", { immediate: true }) private changeVisiable(newVal) {
    if (!newVal) {
      this.activeName = "order";
      this.reqPayment = false;
    }
  }

  private cancel() {
    this.modalVisible = false;
  }
}
</script>
<style lang="less" scoped>
.operate-buttons {
  margin-top: 20px;
  text-align: center;
}
</style>



