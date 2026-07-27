<template>
    <section class="order-history">
        <el-table
            :data="tableData"
            class="order-history-table"
            border
            style="width: 100%">
            <el-table-column
                prop="orderType"
                label="工单类型"
                :formatter="row => $filter.dictConvert(row.orderType, 'WorkOrderType')" 
            >
            </el-table-column>
            <el-table-column
                prop="bpmNo"
                show-overflow-tooltip
                label="工单编号"
            >
            </el-table-column>
            <el-table-column
                prop="uid"
                show-overflow-tooltip
                label="uid"
            >
            </el-table-column>
            <el-table-column
                prop="mobile"
                :min-width="$helper.getColumnWidth(4)"
                label="手机号码"
            >
            </el-table-column>
            <el-table-column
                prop="createdAt"
                show-overflow-tooltip
                :formatter="row => $filter.dateTimeFormat(row.createdAt)"
                label="工单创建时间"
            >
            </el-table-column>
            <el-table-column
                prop="orderStatus"
                label="工单状态"
            >
            </el-table-column> 
            <el-table-column
                prop="taskType"
                :formatter="row => workOrderTaskTypeOpsMap(row.taskType)"
                label="任务摘要"
            >
            </el-table-column> 
            <el-table-column
                prop="handler"
                label="处理人"
            >
            </el-table-column> 
            <el-table-column
                prop="handleTime"
                :formatter="row => $filter.dateTimeFormat(row.handleTime)"
                label="处理时间"
            >
            </el-table-column> 
            <el-table-column
                prop="handleResult"
                label="处理结果"
            >
            </el-table-column> 
            <el-table-column
                prop="auditResult"
                label="审批结果"
            >
            </el-table-column>
        </el-table> 
        <el-pagination 
            :current-page="page" 
            layout="total, sizes, prev, pager, next, jumper" 
            :page-size="size" 
            :page-sizes="pageSizeOpts" 
            :total="total" 
            @current-change="pageIndexChange" 
            @size-change="pageSizeChange" 
            size="small" 
            style="margin: 10px 0; text-align: right;"
        ></el-pagination>
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Dependencies } from '~/core/decorator';
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service';
import { Prop, Emit } from "vue-property-decorator";

@Component({
  components: {
  }
})

export default class OrderHistory extends Vue {

    @Dependencies(CaseWorkorderPageService)
    private caseWorkorderPageService: CaseWorkorderPageService;

    @Prop({ type: String }) private uid 

    private workOrderTaskTypeOps:any = [];
    private tableData: any = null
    private page: any = 1;
    private size: any = 10;
    private total: any = 0;
    private pageSizeOpts: any[] = [10, 20, 30, 50];


    private workOrderTaskTypeOpsMap(taskType) {
        const index = this.workOrderTaskTypeOps.findIndex((v)=> v.code === taskType);
        if (index !== -1) {
          return this.workOrderTaskTypeOps[index].name;
        } else {
            return null;
        }
    }

    private refreshData () {
        const params = {
            uid: this.uid,
            page: this.page - 1,
            size: this.size
        }
        this.caseWorkorderPageService
            .queryWorkOrderHistory(params)
            .subscribe(res => {
                if (res) {
                    this.tableData = res.content
                    this.total = res.totalElements
                } 
            });
    }

    private pageIndexChange(val) {
        this.page = val;
        this.refreshData();
    }

    private pageSizeChange(val) {
        this.size = val;
        this.page = 1;
        this.refreshData();
    }

    private mounted () {
        this.refreshData();
        this.caseWorkorderPageService.constantconfigGetConfig('workOrderTaskType').then((res)=>{
            if(res && Array.isArray(res.data)) {
                this.workOrderTaskTypeOps = res.data;
            }
        })
    }

    private resetData() {
        this.tableData = null
        this.page = 1;
        this.size = 10;
        this.total = 0;
        this.pageSizeOpts = [10, 20, 30, 50];
    }
}

</script>
<style lang="less" scoped>
.intro-title {
    display: flex;
    align-items: center;
    span {
        font-size: 16px;
        font-weight: bold;
        margin-right: 20px;
    }
    .intro-title-hr {
        flex: 1;
    }
}
.order-history-table {
    max-height: 600px;
    overflow: auto;
}
</style>