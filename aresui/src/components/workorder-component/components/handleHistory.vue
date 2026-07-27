<template>
    <section class="order-history">

        <el-table
            :data="tableData"
            border
            style="width: 100%">

            <el-table-column
                prop="handleType"
                :formatter="row => $filter.dictConvert(row.handleType, 'WorkOrderHandleType')"
                label="处理类型"
            >
            </el-table-column>
            <el-table-column
                prop="handleTime"
                :formatter="row => $filter.dateTimeFormat(row.handleTime)"
                label="处理时间"
            >
            </el-table-column>
            <el-table-column
                v-if="!isOrderType"
                prop="contactMobile"
                label="联络号码"
            >
            </el-table-column>
           <el-table-column
                prop="contactResult"
                label="沟通结果"
            >
            </el-table-column>
            <el-table-column
                prop="remark"
                label="备注"
            >
            </el-table-column>
            <el-table-column
                prop="operatorName"
                :label="isOrderType ? '操作人' : '处理人'"
            >
            </el-table-column>
             <el-table-column
                v-if="!isOrderType"
                prop="callRecordId"
                label="录音"
                width="250"
            >
                <template slot-scope="scope">
                    <div v-if="scope.row.isPlay">
                        <el-button v-auth="auth" v-if="
                            curPlayIdx != scope.$index " @click="playRecord(scope)" type="text" size="mini" style="font-size: 14px;">播放录音</el-button>
                        <audios v-auth="auth" ref="audio-el" v-if="curPlayIdx === scope.$index" />
                    </div>
                </template>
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
import { Prop, Watch } from "vue-property-decorator";
import Audios from "~/components/component-audio/audios.vue";
import { State } from "vuex-class";
import { StorageService } from "~/utils/storage.service";
import app from "~/config/app.config";
import { getAuthBtn } from './workorderForm.vue';

@Component({
  components: {
    Audios
  }
})

export default class HandleHistory extends Vue {

    @Prop({type: Object, default: {}}) private historyList;
    @Prop({ type: String, default: '' }) private position

    @State private userData;

    private page: any = 1;
    private size: any = 10;
    private total: any = 0;
    private pageSizeOpts: any[] = [10, 20, 30, 50];
    private tableData: any = []
    private curPlayIdx: any = -1;
    private phoneRecordSid = ''

    private isOrderType = this.historyList.orderType === 'COMPLAINT_APPEASEMENT'

    private get auth() {
       return getAuthBtn(this.position)
    };

    @Watch("historyList.handleHistory", { immediate: true })
    private isHasHistoryList (value) {
        this.resetData()
        this.total = value ? value.length : 0;
        this.setTableData()
    }

    private setTableData () {

        if (this.historyList.handleHistory && this.historyList.handleHistory.length > 0) {
            const startIndex = (this.page - 1) * this.size
            const endIndex = startIndex + this.size
            this.tableData = this.historyList.handleHistory.slice(startIndex, endIndex)
        } else {
            this.resetData()
        }

    }

    private getResponse(res) {
        const el: any = this.$refs['audio-el'];
        if (el) {
        el.initSound(res, true);
        }
    }

    private getRecordFile(id) {
        const xhr: any = new XMLHttpRequest();
        const getResponse: any = this.getResponse;
        const token = StorageService.getItem("userToken", StorageService.session) || "";
        //配置请求方式、请求地址以及是否同步

        xhr.open('post', `${app.url.server}api/PlcCallRecordController/getCallRecordFile`, true);

        //设置请求结果类型为blob

        xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");
        xhr.setRequestHeader("X-UserToken", token);
        xhr.responseType = 'blob';
        const data: any = {
            id
        };
        xhr.send(
            JSON.stringify(data)
        );
        //请求成功回调函数
        xhr.onload = function (e) {
            if (this.status === 200) {//请求成功
                //获取blob对象地址，并把值赋给容器
                getResponse(this.response);
            }
        };
    }
    private judge(data) {
        return (
            typeof data !== 'undefined' &&
            data !== "" &&
            data !== null &&
            data.indexOf("-") !== -1
        );
    }

    private playRecord(scope) {
        this.getRecordFile(scope.row.callRecordId);
        this.curPlayIdx = scope.$index;
        this.phoneRecordSid = scope.row.callRecordId
    }

    private resetData() {
        this.tableData = []
        this.page = 1
        this.size = 10
        this.total = 0
        this.pageSizeOpts = [10, 20, 30, 50];
    }

    private pageIndexChange(val) {
        this.page = val;
        this.setTableData();
    }

    private pageSizeChange(val) {
        this.size = val;
        this.setTableData();
    }
}

</script>
<style lang="less" scoped>
.order-history {
    padding-left: 100px;
}
</style>
