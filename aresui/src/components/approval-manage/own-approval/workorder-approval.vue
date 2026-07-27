<template>
    <!-- 数禾-审批-审批工单 -->
    <section class="page workorder-detail" v-if="info">
        <IntroTitle>工单详情</IntroTitle>
         <!-- 催收转办，投诉安抚 -->
        <div
          v-if="
            info.orderType === 'COMPLAINT_APPEASEMENT' ||
            info.orderType === 'COLLECTION_TRANSFER'
          "
        >
         <div class="show-more-info">
            <el-link type="primary" @click="showHistortOrder = true" class="mr20" :underline="false">历史工单</el-link>
            <el-link type="primary" @click="showOrderIntro = true" :underline="false">{{orderTypeMap.get(info.specialOrderType)}}</el-link>
        </div>
          <!-- 详情Form -->
          <workorder-form :status="info.status" position="approvalWorkOrder" :row="info"></workorder-form>
          <!-- 凭证 -->
          <ImageText :rowInfo="info"   position="approvalWorkOrder" ></ImageText>
        </div>
         <div v-else>
              <work-ordert-complaint-form
                :status="info.status"
                position="approvalWorkOrder"
                :row="info"
              ></work-ordert-complaint-form>
        </div>
        <IntroTitle class="mt20 mb20">处理记录</IntroTitle>
        <handle-list position="workOrder" :row="info"></handle-list>

        <template v-if="status !== 'NO_SHOW'">
            <IntroTitle class="mt20 mb20">审批信息</IntroTitle>
            <approval-workorder-info :disable="status === 'ONLY_READ'" :status="status" :position="position" :row="info" ref="workorderInfoRef" ></approval-workorder-info>
        </template>
        <div class="dialog-footer">
            <el-button class="bg-c-white" @click="closeDialog">返 回</el-button>
            <el-button type="primary" v-if="status === 'RESULTS_READ'" @click="submitDialog">提 交</el-button>
        </div>
        <el-dialog
            :visible.sync="showOrderIntro"
            append-to-body
            title="关联订单"
            width="90%"
        >
          <associated-order-tab :uid="info.uid" :caseNumber="info.custNo"></associated-order-tab>
        </el-dialog>
        <el-dialog
            :visible.sync="showHistortOrder"
            append-to-body
            title="历史工单"
            width="60%"
        >
          <order-history :uid="info.uid"></order-history>
        </el-dialog>
    </section>
</template>
<script lang="ts">
import Vue from "vue";
import { PageService } from "~/utils/page.service";
import { Dependencies } from '~/core/decorator';
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";
import IntroTitle from '~/components/workorder-component/components/introTitle.vue'
import WorkorderForm from '~/components/workorder-component/components/workorderForm.vue'
import ImageText from '~/components/workorder-component/components/ImageText.vue'
import OrderHistory from '~/components/workorder-component/components/orderHistory.vue'
import associatedOrderTab from '~/pages/collection-workbench/case-info-module/associated-order-tab.vue'
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service' ;
import ApprovalWorkorderInfo from '~/components/approval-manage/own-approval/components/approval-workorder-info.vue'
import handleList from "~/components/workorder-component/components/handleList.vue";
import workOrdertComplaintForm from "~/components/workorder-component/components/workOrdertComplaintForm.vue";


@Component({
  components: {
    IntroTitle,
    WorkorderForm,
    ImageText,
    OrderHistory,
    workOrdertComplaintForm,
    handleList,
    ApprovalWorkorderInfo,
    associatedOrderTab // 特殊订单类型描述复用之前的逻辑
  }
})
export default class WorkorderDetail extends Vue {

    @Dependencies(CaseWorkorderPageService)
    private caseWorkorderPageService: CaseWorkorderPageService;
    @Dependencies(PageService) private pageService: PageService;

    /**
     * 被选中的工单信息-工单号 & applyNo
     */
    @Prop({ type: String, required: true })
    private bpmNo;

    @Prop({ type: String})
    private applyNo;

    @Prop({ type: Number })
    private step;

    @Prop({ type: String, required: true })
    private status

    @Prop({type: String})
    private position

    //  弹窗开关
    private showOrderIntro: boolean = false
    private showHistortOrder: boolean = false
    private checked = false

    // 工单详情储存字段
    private info: any = null
    private orderTypeMap: any = new Map([
        ['F', '正常订单'],
        ['C', '含资处和正常订单'],
        ['D', '含法诉和正常订单'],
        ['E', '含资处，法诉和正常订单'],
        ['B', '法诉订单'],
        ['G', '含资处，法诉订单'],
        ['A', '资处订单']
    ])

    @Emit("close")
    private closeDialog () {

    }

    private submitDialog () {
        const APPLY_WORKORDER :any = this.$refs['workorderInfoRef']
        const query = APPLY_WORKORDER.checkRule();
        if (query) {
            const params = {
                ...query,
                auditWorkOrder: [
                    {
                        bpmNo: this.bpmNo,
                        applyNo: this.applyNo,
                        step: this.step
                    }
                ]
            }
            this.caseWorkorderPageService
                .auditWorkOrder(params)
                .subscribe(data => {
                    if (data && data.success) {
                        this.closeDialog()
                    }
                });
        }
    }

    /**
     * @description 根据bpmNo获取工单详情
     */
    private getWorkorderInfo() {
        if(!this.bpmNo) return
        this.caseWorkorderPageService
            .queryWorkOrder({bpmNo: this.bpmNo})
            .subscribe(data => {
                if (data) {
                    this.info = data
                    if (!this.info.HandleHistory) {
                        this.info.HandleHistory = [] // 如果没有历史记录 需要手动处理一下初始化
                    }
                }
            });
    }

    private mounted() {
        this.getWorkorderInfo()
    }


}
</script>
<style lang="less" scoped>
/deep/.isGlay {
    color: #b5b5b5;
    cursor: initial;
}
.dialog-footer {
    text-align: center;
    margin-top: 20px;
}
.dialog-footer {
    .el-button {
        &.bg-c-white {
            background-color: #fff;
            color:#20a0ff;
        }
    }
}
.show-more-info {
    padding: 10px 0;
    text-align: right;
    .mr20 {
        margin-right: 20px;
    }
}

.isshow-remark {
    padding-left: 105px;
}

</style>
