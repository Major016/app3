<template>
    <!-- 数禾-工单管理-工单列表 -->
    <section class="page workorder-manage" data-area-id="112">
        <data-form class="page own-workorder" :model="ownModel" @onSearch="refreshData" :page="pageService" ref="ownModel" :traceValues="searchFormTraceValues">
            <template slot="inputs">
                <el-form-item label="工单编号：" prop="bpmNo">
                    <el-input v-model.trim="ownModel.bpmNo" clearable></el-input>
                </el-form-item>
                <el-form-item label="uid" prop="uid">
                    <el-input v-model.trim="ownModel.uid" clearable></el-input>
                </el-form-item>
                <el-form-item label="手机号码" prop="mobile">
                    <el-input v-model.trim="ownModel.mobile" clearable></el-input>
                </el-form-item>
                <el-form-item label="客户号" prop="custNo">
                    <el-input v-model.trim="ownModel.custNo" clearable></el-input>
                </el-form-item>
                <el-form-item label="工单状态：" prop="orderStatus">
                    <el-select v-model="ownModel.orderStatus" size="small" clearable>
                        <el-option v-for="{ index, name, code } in WORKORDER_STATUS" :key="index" :label="name" :value="code">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="工单创建时间" prop="orderCreateTime">
                    <el-date-picker type="daterange" v-model="ownModel.orderCreateTime" placeholder="选择日期时间" clearable></el-date-picker>
                </el-form-item>
                <el-form-item label="任务摘要：" prop="taskType">
                    <el-select v-model="ownModel.taskType" size="small" clearable>
                        <el-option v-for="{ index, name, code } in workOrderTaskTypeOps" :key="index" :label="name" :value="code">
                        </el-option>
                    </el-select>
                </el-form-item>
                 <el-form-item label="处理时间" prop="handleTime">
                    <el-date-picker type="daterange" v-model="ownModel.handleTime" placeholder="选择日期时间" clearable></el-date-picker>
                </el-form-item>
                <el-form-item label="审批结果：" prop="auditResult">
                    <el-select v-model="ownModel.auditResult" size="small" clearable>
                        <el-option v-for="{ index, name, code } in $dict.getDictData(
                            'WorkOrderAuditStatus'
                        )" :key="index" :label="name" :value="code">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="是否加急：" prop="isUrgent">
                    <el-select v-model="ownModel.isUrgent" size="small" clearable>
                        <el-option v-for="item in booleanOption" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="处理人：" prop="handler">
                    <el-input v-model="ownModel.handler" clearable></el-input>
                </el-form-item>
                 <el-form-item label="工单类型：" prop="orderType">
                    <el-select v-model="ownModel.orderType" size="small" clearable>
                        <el-option v-for="item in [
                        {label:'催收转办', value:'COLLECTION_TRANSFER'},
                        {label:'投诉安抚', value:'COMPLAINT_APPEASEMENT'},
                        {label:'投诉处理', value:'COMPLAINT_DEAL'},
                        {label:'投诉材料上传', value:'COMPLAINT_FILE_UPLOAD'},
                        {label:'全部',value:'ALL'}]" :key="item.value" :label="item.label" :value="item.value">
                        </el-option>
                    </el-select>
                </el-form-item>
            </template>
        </data-form>
        <!--   -->
        <data-box
            :data="tableDataSet"
            rowKey="bpmNo"
            :selectionList="selectionList"
            isHiddenSelect="true"
            @onPageChange="refreshData"
            @update:selectionList="handleSelectionChange"
            :page="pageService"
            :hiddenIndex="true"
            >
            <template slot="buttons">
                <el-button @click="anotherPersonMush" v-auth="25147001018" data-btn-id="115">批量转派</el-button>
            </template>
            <template slot="columns">
                <el-table-column :reserve-selection='true' type="selection" v-if="selectionList" :selectable="isAssignShowButton" width="50"></el-table-column>
                <el-table-column
                    prop="source"
                    label="渠道"
                    :min-width="$helper.getColumnWidth(3)"
                    show-overflow-tooltip
                    :formatter="row => $filter.dictConvert(row.source, 'WorkOrderSource')">
                </el-table-column>
                <el-table-column
                    prop="orderType"
                    label="工单类型"
                    :min-width="$helper.getColumnWidth(3)"
                    :formatter="row => $filter.dictConvert(row.orderType, 'WorkOrderType')"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="bpmNo" label="工单编号" :min-width="$helper.getColumnWidth(5)" >
                    <template slot-scope="scope">
                    <span style="color: red;" v-if="scope.row.view">!</span>{{ scope.row.bpmNo }}
                  </template>
                </el-table-column>
                <el-table-column prop="custNo" label="客户号" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="uid" label="uid" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="mobile" label="手机号码" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="isUrgent"
                    label="是否加急"
                    :formatter="row => row.isUrgent === 1 ? '是' : '否'"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="createdAt" label="工单创建时间" :formatter="row => $filter.dateTimeFormat(row.createdAt)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="orderStatus"
                    label="工单状态"
                    :min-width="$helper.getColumnWidth(3)"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="taskType"
                    label="任务摘要"
                    :formatter="row => workOrderTaskTypeOpsMap(row.taskType)"
                    :min-width="$helper.getColumnWidth(3)"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="handler" label="处理人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="handleTime" label="处理时间" :formatter="row => $filter.dateTimeFormat(row.handleTime)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="handleResult" label="处理结果" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="auditResult"
                    label="审批结果"
                    :min-width="$helper.getColumnWidth(3)"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column label="操作" fixed="right" :width="$helper.getColumnWidth(10)">
                    <template slot-scope="scope">
                        <el-button type="text" size="small" @click="showMore(scope.row)" v-auth="25147001017" data-btn-id="126" :data-btn-attach-value="scope.row.bpmNo">查看</el-button>
                        <el-button type="text" size="small" v-if="isAssignShowButton(scope.row)" v-auth="25147001018" @click="anotherPerson(scope.row)" data-btn-id="125" :data-btn-attach-value="scope.row.bpmNo">转派</el-button>
                        <el-button type="text"  v-if="isShowDealButton(scope.row, true)" size="small" @click="handleWorkorder(scope.row)" v-auth="1115" data-btn-id="148" :data-btn-attach-value="scope.row.bpmNo">工单处理</el-button>
                    </template>
                </el-table-column>
            </template>
        </data-box>
        <!-- 转派-弹窗 -->
        <el-dialog
            :visible.sync="dialogAnotherType"
            append-to-body
            :title="$filter.dictConvert(currOrderType, 'WorkOrderType')+'工单转派'"
            width="80%"
            data-area-id="116"
            :data-area-attach-value="currentTraceBpmNo"
            :before-close="onBeforeCloseAnother"
            destroy-on-close
        >
            <another-person-component
                @close="dialogAnotherType = false;selectionList =[];refreshData()"
                :bpmNo="bpmNo"
                :currOrderType="currOrderType"
            >
            </another-person-component>
        </el-dialog>


        <!-- 详情、回复、处理 -->
        <el-dialog
            :visible.sync="detailInfo.dialogDetailType"
            append-to-body
            :title="detailInfo.title || '查看'"
            width="70%"
            @close="closeModal"
            :data-area-id="orderDetailTraceValues.areaId"
            :data-area-attach-value="orderDetailTraceValues.bpmNo"
            :before-close="onBeforeCloseDetail"
            destroy-on-close
        >
           <workorder-detail
            :info="detailInfo"
            v-if="detailInfo.dialogDetailType"
            @close="closeModal"
            :traceValues="orderDetailTraceValues"
           >
           </workorder-detail>
        </el-dialog>
    </section>
</template>
<script lang="ts">
import Vue from "vue";
import { PageService } from "~/utils/page.service";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service' ;
import Component from "vue-class-component";
import AnotherPersonComponent from '~/components/workorder-component/anotherPerson.vue'
import WorkorderDetail from '~/components/workorder-component/workorderDetail.vue'
import { WORKORDER_STATUS } from '~/config/dictionaries/dictionaries.config'


@Auth(25147001009)
@Layout('workspace')
@Component({
    components: {
        WorkorderList,
        AnotherPersonComponent,
        WorkorderDetail
    }
})
export default class WorkorderList extends Vue {
    @Dependencies(CaseWorkorderPageService)
    private caseWorkorderPageService: CaseWorkorderPageService;
    @Dependencies(PageService) private pageService: PageService;

    private currOrderType:any =''; //用于记录当前的转派类型，转派和批量转派的时候需要用到
    private workOrderTaskTypeOps: any = [];
    private selectionList: any = [];
    private dialogAnotherType: boolean = false
    private WORKORDER_STATUS: any = WORKORDER_STATUS
    private detailInfo: any = {
        dialogDetailType: false,
        row: null,
        title: '',
        status: null
    }
    private bpmNo: any = []
    private booleanOption: any = [
        {
            value: 1,
            label: '是'
        },
        {
            value: 0,
            label: '否'
        }
    ]
    private ownModel: any = {
        bpmNo: "",
        uid: "",
        mobile: "",
        custNo: "",
        orderStatus: '', // 工单状态 - option
        orderCreateTime: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)], // 工单创建时间
        taskType: '', // 任务摘要-option
        handleTime: [], // 处理时间
        auditResult: '', //审批结果 - option
        isUrgent: null, // 是否加急 - option
        handler: '',
        orderType:'ALL',
    };
    private tableDataSet: any[] = [];
    private searchFormTraceValues = { search: 113, reset: 114 };
    private currentTraceBpmNo = null;
    private orderDetailTraceValues: any = {};

    private workOrderTaskTypeOpsMap(taskType) {
        const index = this.workOrderTaskTypeOps.findIndex((v)=> v.code === taskType);
        if (index !== -1) {
          return this.workOrderTaskTypeOps[index].name;
        } else {
            return null;
        }
    }

    private closeModal() {
        this.detailInfo.dialogDetailType = false;
        this.refreshData()
    }
    private refreshData() {
        const params = { ...this.ownModel }
        params.orderBeginTime = this.$filter.dateRanageFormat(params.orderCreateTime).start;
        params.orderEndTime = this.$filter.dateRanageFormat(params.orderCreateTime).end;

        params.handleBeginTime = this.$filter.dateRanageFormat(params.handleTime).start;
        params.handleEndTime = this.$filter.dateRanageFormat(params.handleTime).end;
        delete params.orderCreateTime;
        delete params.handleTime;
        if (params.orderType === 'ALL') delete params.orderType;

        this.caseWorkorderPageService
            .queryWorkOrderList(params, this.pageService)
            .subscribe(data => {
                if (data) {
                    this.tableDataSet = data;
                    this.selectionList = []
                }
            });
    }

    // 校验转派按钮是否展示 && 是否可以被多选
    private isAssignShowButton(row) {
       if(['待分配', '待处理', '处理中'].includes(row.orderStatus)){
           return true;
      }
      return false;
    }

    // 处理工单的按钮展示逻辑
    private isShowDealButton(row){
        // 0：展示 查看、转派
        // 1：展示 查看、转派、工单处理
        // 2：展示 查看、转派、工单处理
        // 3、4、5、6、7：展示 查看
      if(['待处理','处理中'].includes(row.orderStatus)){
           return true;
      }
      return false;
    }

     private viewAndDealCom(row,title,status,orderDetailTraceValues){
        this.detailInfo.status = status
        this.detailInfo.title = title;
        this.orderDetailTraceValues = orderDetailTraceValues;

        if(["COMPLAINT_DEAL","COMPLAINT_FILE_UPLOAD"].includes(row.orderType)){
        this.caseWorkorderPageService.getOrderDetail({ bpmNo:row.bpmNo }).subscribe(data => {
              if(typeof data !== 'number'){
                const { complaintDeal= {} } =data;
                delete data.callId;
                this.detailInfo.row = {...data,...complaintDeal };
                this.detailInfo.dialogDetailType = true
              }
          });
        }else{
          const newRow =  JSON.parse(JSON.stringify(row || {}));
          newRow.audioCallId = newRow.callId;
          delete newRow.callId;
          this.detailInfo.row = newRow
          this.detailInfo.row.handleResult = newRow.otherHandleResult || '';
          this.detailInfo.dialogDetailType = true
        }
     }

    // 查看更多
    private showMore(row) {
        const orderDetailTraceValues = {
          areaId: 127,
          bpmNo: row?.bpmNo,
          historyOrder: 128,
          playRecord: 129,
          back: 130,
          closeIcon: 131
        }
        this.viewAndDealCom(row,'查看','',orderDetailTraceValues);
    }


    private handleSelectionChange(val) {
        this.selectionList = val;
    }
    // 批量转派
    private anotherPersonMush() {
        if (!this.selectionList || this.selectionList.length === 0) {
             this.$message.error("请选择一条数据进行转派");
            return false
        }
        const orderTypeList:any = []
        this.selectionList.forEach(item => {
          orderTypeList.push(item.orderType);
        });
        const uniqueArr = Array.from(new Set(orderTypeList));
        if(uniqueArr.length > 1){
          this.$message.error("所选工单中存在多类工单类型的工单，不可发起【批量转派】。请选择同一类型工单重新发起！");
          return;
        }
        this.currOrderType = uniqueArr[0] ||'';
        this.anotherPerson(null)
        this.currentTraceBpmNo = null;
    }

    // 转派
    private anotherPerson(row) {
        this.dialogAnotherType = true
        if(row){
           this.currOrderType = row.orderType;
        }
        this.bpmNo = row ? [row.bpmNo] : this.selectionList.map(i => i.bpmNo)
        this.currentTraceBpmNo = row?.bpmNo;
    }

     // 调用作废接口
    private confirmWorkCancel(row){
        this.caseWorkorderPageService.workCancel({ bpmNo:row.bpmNo })
        .subscribe(data => {
              this.refreshData();
        });

    }

    // 作废
    private workCancel(row){
           this.$confirm(`您确定要作废吗？`, "提示", {
              confirmButtonText: "确定",
              cancelButtonText: "取消",
              type: "warning",
            }).then(() => {
              this.confirmWorkCancel(row);
            });
    }


    // 回复申请
    private revert (row) {
        this.detailInfo.row = row;
        this.detailInfo.status = 'revert'
        this.detailInfo.title = '回复申请'
        this.detailInfo.dialogDetailType = true
        this.orderDetailTraceValues = {
          areaId: 133,
          bpmNo: row?.bpmNo,
          historyOrder: 134,
          look: 135,
          edit: 136,
          save: 137,
          phoneDial1: 138,
          phoneHangUp: 139,
          contactDial1: 140,
          contactHangUp: 141,
          eyeOpen: 142,
          eyeClose: 143,
          playRecord: 144,
          back: 145,
          submit: 146,
          closeIcon: 147,
        }
    }

    // 工单处理
    private handleWorkorder (row) {
      if(!row.handleOrder){
          this.$message.error("无处理工单权限，请选择属于自己或所负责机构下的工单！");
          return;
      };
      const orderDetailTraceValues = {
          areaId: 149,
          bpmNo: row?.bpmNo,
          historyOrder: 150,
          look: 151,
          edit: 152,
          save: 153,
          phoneDial1: 154,
          phoneHangUp: 155,
          contactDial1: 156,
          contactHangUp: 157,
          eyeOpen: 158,
          eyeClose: 159,
          playRecord: 160,
          back: 161,
          submit: 162,
          closeIcon: 163,
      }
      this.viewAndDealCom(row,'工单处理','handle',orderDetailTraceValues);
    }

    private onBeforeCloseAnother(done) {
      done();
      window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 116, xBtnId: 119, xAreaAttachValue: this.currentTraceBpmNo })
    }

    private onBeforeCloseDetail(done) {
      done();
      window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: this.orderDetailTraceValues.areaId, xBtnId: this.orderDetailTraceValues.closeIcon, xAreaAttachValue: this.orderDetailTraceValues.bpmNo })
    }

    private mounted () {
        this.refreshData();
        this.caseWorkorderPageService.constantconfigGetConfig('workOrderTaskType').then((res)=>{
            if(res && Array.isArray(res.data)) {
                this.workOrderTaskTypeOps = res.data;
            }
        })
    }

}
</script>
<style lang="less" scoped>
/deep/.isGlay {
    color: #b5b5b5;
    cursor: initial;
}
</style>
