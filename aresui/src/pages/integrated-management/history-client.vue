// 历史客户查询
<template>
    <section class="page history-client">
        <data-form :model="model" @onSearch="refreshData" autoSearch :page="pageService" @handleResetForm="resetData">
            <template slot="inputs">
                <!-- 0100133298 -->
                <el-form-item label="客户号：" prop="customerCode">
                    <el-input v-model.trim="model.customerCode">
                    </el-input>
                </el-form-item>
                <el-form-item label="UID：" prop="uid">
                    <el-input v-model.trim="model.uid">
                    </el-input>
                </el-form-item>
                <el-form-item label="电话号码：" prop="phoneNumber">
                    <el-input v-model.trim="model.phoneNumber" clearable></el-input>
                </el-form-item>
                <el-form-item label="客户姓名：" prop="name">
                    <el-input v-model.trim="model.name" clearable></el-input>
                </el-form-item>
            </template>
        </data-form>
        <data-box @onPageChange="refreshData" :data="tableData" :page="pageService">
            <template slot="columns">
                <el-table-column prop="customerCode" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="uid" label="uid" :min-width="$helper.getColumnWidth(7)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="name" label="客户姓名" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="status" label="案件状态" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="overdueDays" label="逾期天数" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="debtSum" label="逾期总金额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
                <el-table-column prop="totalLoanAmount" label="总欠款金额" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip> </el-table-column>
                <el-table-column label="操作" :min-width="$helper.getColumnWidth(4)">
                    <template slot-scope="scope">
                        <el-button @click="enter(scope)" type="text" >进入</el-button>
                    </template>
                </el-table-column>
            </template>
        </data-box>
    </section>
</template>

<script lang="ts">
import Vue from "vue";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import Component from "vue-class-component";
import { PageService } from "~/utils/page.service";
import { CaseTurnRecordService } from "~/services/domain-service/case-turn-record.service"

const genModel = () => ({
  customerCode: "",
  phoneNumber: "",
  name: '',
  uid: ""
});

@Component({
    components: {
        HistoryClient
    }
})
@Auth(25147001023)
@Layout('workspace')
export default class HistoryClient extends Vue {

    @Dependencies(PageService) private pageService: PageService;
    @Dependencies(CaseTurnRecordService) private CaseTurnRecordService: CaseTurnRecordService

    private model: any = genModel();
    private tableData: any = []

    private resetData() {
        this.model = {
            customerCode: "",
            phoneNumber: "",
            name: '',
            uid: ""
        };
    }
    private checkRule () {
        const {customerCode, phoneNumber, name, uid} = this.model
        if (!customerCode && !phoneNumber && !name && !uid) return true
        return false
    }
    private refreshData() {
        const ruleResult = this.checkRule()
        if (ruleResult) {
            this.$message.error('请选择筛选项再搜索')
            return false
        }
        const params = { ...this.model }
        this.CaseTurnRecordService
            .queryHistoryCustList(params, this.pageService)
            .subscribe(data => {
                this.tableData = Object.prototype.toString.call(data?.infoList) === "[object Array]" ? data.infoList : [];
                console.log(this.tableData)
                this.pageService.total = data.recordTotalCount;
            });
    }

    private enter (scope) {
        this.$router.push(`/history-workbench/${this.$common.Encrypt(scope.row.customerCode)}?uid=${scope.row.uid}`)
    }
}


</script>

<style lang="less" scoped>
/deep/.isGlay {
    color: #b5b5b5;
    cursor: initial;
}
</style>