<template>
  <section class="component message-box">
    <div class="message-mod" v-if="!userData.isMediationTenant">
      <el-radio-group  v-model="noticeMsgType" @change="refreshData" size="mini">
        <el-radio-button label="ALL" data-btn-id="449">全部</el-radio-button>
        <el-radio-button label="REAL_TIME_REPAYMENT" data-btn-id="450">实时还款</el-radio-button>
        <el-radio-button label="APP_LOGIN" data-btn-id="451">客户登录</el-radio-button>
        <el-radio-button label="NEXT_FOLLOW_UP" data-btn-id="452">预约跟进</el-radio-button>
        <el-radio-button label="REPAY_APPOINTMENT" data-btn-id="453">预约还款</el-radio-button>
        <el-radio-button label="TRANSFER_TO_MANUAL" data-btn-id="454">转人工</el-radio-button>
        <el-radio-button label="INBOUND" data-btn-id="455">进线提醒</el-radio-button>
        <el-radio-button label="WORKORDER_PROCESSING" data-btn-id="456">工单处理</el-radio-button>
        <el-radio-button label="CALL_ALERT" data-btn-id="457">来电提醒</el-radio-button>
        <el-radio-button label="SMS_REPLY" data-btn-id="506">短信回复</el-radio-button>
        <el-radio-button label="FOLLOWUP_RECORD_REPAIR" data-btn-id="458">补充总结</el-radio-button>
        <el-radio-button label="STRATEGY_RECOMMERD" data-btn-id="459">策略推荐</el-radio-button>
        <el-radio-button label="UPLOAD" data-btn-id="460">上传材料</el-radio-button>
      </el-radio-group>
    </div>
    <data-box    ref="dataTable" rowKey="id" :data="businessData" :selectionList.sync="selectionList" @onPageChange="handlePageChange" :page="pageService">
      <template slot="buttons">
        <el-button @click="markRead" data-btn-id="461">标记已读</el-button>
        <el-button @click="del(false)" data-btn-id="462">删除</el-button>
        <el-button @click="beenRead" data-btn-id="463">一键已读</el-button>
      </template>
      <template slot="append">
        <el-radio-group v-model="msgStatus" @change="refreshData">
          <el-radio label="ALL" data-btn-id="468">全部消息</el-radio>
          <el-radio label="READ" data-btn-id="469">已读消息</el-radio>
          <el-radio label="UNREAD" data-btn-id="470">未读消息</el-radio>
        </el-radio-group>
      </template>
      <template slot="columns">
        <el-table-column label="消息类型" prop="msgType" :formatter="(row) => $filter.dictConvert(row.msgType, 'NoticeMsgType')" show-overflow-tooltip></el-table-column>
        <el-table-column label="消息名称" prop="msgName" :formatter="(row) => $filter.dictConvert(row.msgName, 'NoticeMsgName')" show-overflow-tooltip></el-table-column>
        <el-table-column label="消息内容" prop="msgContent" :min-width="$helper.getColumnWidth(10)" show-overflow-tooltip>
          <template slot-scope="{ row }">
            <span v-if="row.msgName === 'UNKNOWN_CALL_IN'">
              <span v-html="handlePhone(handleText(row.msgContent, row))"></span>
            </span>
            <span v-else-if="row.msgType!=='STAFF_ENTRY' && row.msgType!=='STAFF_LEAVE' && row.msgType !== 'WORKORDER_PROCESSING'">
              {{ handleText01(handleText(row.msgContent, row).msgContent) }}
              <template v-if="handleCaseNumber(handleText(row.msgContent, row).msgContent).length > 4">
                <span
                  style="color: #3582fb;cursor: pointer;padding: 0px;"
                  @click="toWorkbench(handleCaseNumber(handleText(row.msgContent, row).msgContent),handleText(row.msgContent, row).params,row)"
                  v-if="handleCaseNumber(handleText(row.msgContent, row).msgContent)">
                    {{ handleCaseNumber(handleText(row.msgContent, row).msgContent) }}
                </span>
              </template>
              <template v-else>
                <span v-if="handleCaseNumber(handleText(row.msgContent, row).msgContent)">
                  {{ handleCaseNumber(handleText(row.msgContent, row).msgContent) }}
                </span>
              </template>
             {{ handleText02(handleText(row.msgContent, row).msgContent) }}
            </span>
            <span v-else>
            {{ handleText(row.msgContent, row).msgContent }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="时间" prop="createdAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button @click="view(scope.row)" type="text" data-btn-id="471" :data-btn-attach-value="scope.row.id">查看</el-button>
            <el-button @click="del(scope.row)" type="text" data-btn-id="474" :data-btn-attach-value="scope.row.id">删除</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <el-dialog title="消息详情" :visible.sync="messageInfoFlag" @close="closeInfoDialog" :before-close="onBeforeClose" append-to-body width="1000px">
      <el-table :data="infoData" :show-header="false" :cell-style="changeCellStyle" size="small" border>
        <el-table-column prop="infoTitle" show-overflow-tooltip></el-table-column>
        <el-table-column prop="infoContent" :min-width="$helper.getColumnWidth(15)" show-overflow-tooltip>
            <span v-if="row.message && row.msgType !== 'WORKORDER_PROCESSING'" slot-scope="{ row }">
              <span  v-if="infoData[2].infoContent === '未知来电'">
                <span v-html="handlePhone(handleText(row.infoContent, row, infoData))"></span>
              </span>
              <span v-else>
                {{ handleText01(handleText(row.infoContent, row, infoData).msgContent) }}

                <template v-if="handleCaseNumber(handleText(row.infoContent, row).msgContent).length > 4">
                  <span
                    style="color: #3582fb;cursor: pointer;padding: 0px;"
                    @click="toWorkbench(handleCaseNumber(handleText(row.infoContent, row, infoData).msgContent),handleText(row.infoContent, row, infoData).params,currentRow)"
                    v-if="handleCaseNumber(handleText(row.infoContent, row).msgContent)">
                      {{ handleCaseNumber(handleText(row.infoContent, row).msgContent) }}
                  </span>
                </template>
                <template v-else>
                  <span v-if="handleCaseNumber(handleText(row.infoContent, row).msgContent)">
                    {{ handleCaseNumber(handleText(row.infoContent, row).msgContent) }}
                  </span>
                </template>
                {{ handleText02(handleText(row.infoContent, row).msgContent) }}
              </span>
            </span>
            <span v-else slot-scope="{ row }">
              <span>
                {{row.infoContent}}
              </span>
            </span>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-if="messageAddUserFlag" :title="title==='STAFF_ENTRY' ? '入职人员信息同步表' : '离职职人员信息同步表'" :visible.sync="messageAddUserFlag" @close="closeInfoDialog" append-to-body width="1000px">
      <message-adduser-detail :title="title" :viewRow="viewRow" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import {Emit, Prop} from "vue-property-decorator";
import Component from "vue-class-component";
import isEmpty from 'lodash.isempty'
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { MessageService } from "~/services/common-service/message.service";
import { State, namespace } from "vuex-class";
import {TelCaseManageService} from "~/services/domain-service/tel-case-manage.service";
import MessageAdduserDetail from "./message-adduser-detail.vue";
import {OutsourceCaseService} from "~/services/outsource-service/outsource-case.service";
import { CaseFollowSpaceController } from '~/services/collection-workbench/case-follow-space.service'
import { WORK_TYPE, COLLECTION_TYPE ,PEMISSION_TYPE} from "~/config/enum.config";
import axios from "axios";
import app from "~/config/app.config";
import { StorageService } from "~/utils/storage.service";
const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
@Component({
  components: {
    MessageAdduserDetail
  }
})
export default class MessageBox extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Dependencies(CaseFollowSpaceController) private CaseFollowSpaceController: CaseFollowSpaceController;
  @Dependencies(MessageService) private messageService: MessageService;
  @Prop({ type: Function }) private closeMessageLegalBoxVisible;
  @State private userData: any;
  @workspaceModule.Mutation private updatebBusinessNoticeData;
  @SoftphoneMutations.Mutation private setWorkRouter;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @CollectionWorkbenchStore.State private caseInfo;

  private businessData: any = [];
  private selectionList: any = [];
  private msgStatus = "ALL";
  private infoData: any = [];
  private messageInfoFlag = false;
  private messageAddUserFlag = false;
  private noticeMsgType = 'ALL';
  private title = 'STAFF_ENTRY';
  private viewRow = {};
  private currentRow: any;

  @Emit("deleteAllNotice") private deleteAllNotice() {}
  @Emit("deleteNotice") private deleteNotice(id) {}

  private created() {
    this.getData();
  }

  private handlePageChange(pages) {
    this.pageService.pageIndex = pages.pageIndex;
    this.pageService.pageSize = pages.pageSize;
    this.getData();
  }

  private getData() {
    const params = {
      noticeType: "BUSINESS",
      msgStatus: this.msgStatus,
      userId: this.userData.id,
      noticeMsgType: this.noticeMsgType,
      urlid: 703
    };
    this.messageService.getAllNotice(params, this.pageService).subscribe(res => {
      this.businessData = Array.isArray(res) ? res : [];
    })
  }

  private refreshData(clearSelection) {
    if(clearSelection){
      if (this.$refs.dataTable) {
        (this.$refs['dataTable'] as any).clearSelection();
      }
    }
    this.pageService.pageIndex = 1;
    this.pageService.pageSize = 20;
    this.getData();
  }

  private getParams(str) {
    return str ? str.slice(1, str.length-1).split(',').reduce((pre, next) => {
      const [key, val] = next.split(':')
      return {
        ...pre,
        [key]: val
      }
    }, {}) : {}
  }
  private handleText(msg, row, infoData) {
    if (msg) {
      const handleMsgContent = msg.split('====param====')
      const msgContent = handleMsgContent[0]
      let params
      if (row.msgName) {
        params = {...this.getParams(handleMsgContent[1]), msgName: row.msgName }
      } else if (infoData) {
        params = {...this.getParams(handleMsgContent[1]), msgName: this.handleInfoContent(infoData[2].infoContent) }
      }
      return {
        msgContent,
        params
      }
    } else {
      return {
        msgContent: '',
        params: {}
      }
    }

  }

  private handleCaseNumber(msg) {
    if (!msg) return '';
    if (msg.match(/(?<={).*?(?=})/)) {
      return msg.match(/(?<={).*?(?=})/)[0];
    } else {
      return '';
    }
  }
  private handleInfoContent(infoContent) {
    switch (infoContent) {
      case '三方来电':
        return 'THIRD_CALL_IN'
      case '本人来电':
        return 'SELF_CALL_IN'
    }
  }

  private handleText01(msg) {
    if (!msg) return '';
    const caseNumber = this.handleCaseNumber(msg);
    const index = msg.indexOf(caseNumber)
    return msg.slice(0, index);
  }

  private handlePhone(msg) {
        (window as any).phoneDial = (contPhone) => {
        const token = StorageService.getItem("userToken", StorageService.session) || "";
        axios({
          url: `${app.url.server}api/PlcCallRecordController/callWorkPhone`,
          method: 'post',
          data: {
            uid: this.caseInfo.uid,
            caseNumber: msg.params.caseNumber || undefined,
            contPhone,
            id: msg.params.contId ? Number(msg.params.contId) : undefined,
          },
          headers: {
            "X-UserToken": token,
          }
        }).then(res => {
          this.$message.info('呼叫成功');
        }).catch((error) => {
          if (error.response) {
            this.$notify.error({
              title: '',
              message: error.response.data.message
            });
          } else if (error.request) {
            console.log(error.request);
          } else {
            console.log('Error', error.message);
          }
        });
      };
    if (!msg) return '';
    const phone = msg.msgContent.match(/^(\*+)\d+/)[0]
    const text = msg.msgContent.slice(phone.length)
    return `<span>${phone}</span> ${text}`;
  }

  private handleText02(msg) {
    if (!msg) return '';
    const caseNumber = this.handleCaseNumber(msg);
    const text01 = this.handleText01(msg);
    const index = caseNumber.length + text01.length;
    return msg.slice(index);
  }
  private addParam(str, obj) {
    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const element = obj[key];
        str += `&${key}=${element}`
      }
    }
    return str
  }

  private toWorkbench(caseNumber, params, row) {
    if(["APPROVE",
      "CASE_TURN",
      "REPAY_APPOINTMENT",
      "NEXT_FOLLOW_UP",
      "APP_LOGIN",
      "REAL_TIME_REPAYMENT",
      "STAFF_ENTRY",
      "STAFF_LEAVE",
      "INBOUND",
      "TRANSFER_TO_MANUAL",
      "ALL",
      "CALL_ALERT",
      "WORKORDER_PROCESSING",
      "FOLLOWUP_RECORD_REPAIR",
      "URGE_ORDER",
      "STRATEGY_RECOMMERD",
      "UPLOAD",
      "SMS_REPLY"].includes(row.msgType)){ // 原来的类型走老逻辑
      if (!caseNumber) return;
      this.jumpToCase(caseNumber, params)
    }else{
      this.jumpToCase(row.caseNumber, params);
    }
  }

  private jumpToCase(caseNumber,params) {
     //判断补充总结 tab 是否跳转历史查询
      if (params.msgName === 'FOLLOWUP_RECORD_REPAIR') {
        this.CaseFollowSpaceController.boolChargePath(caseNumber).subscribe((res)=>{
          if(res) {
            this.pushRouter(caseNumber, params, res);
          } else {
            this.distinguish(caseNumber, params)
          }
        })
      } else {
        this.distinguish(caseNumber, params)
      }

  }

  private distinguish(caseNumber, params) {
    this.telCaseManageService.msgInComeQueryCasePool({ caseNumber }).subscribe(res => {
      if(!res?.caseInfoRecord || isEmpty(res?.caseInfoRecord)) {
        this.$message('案件不存在或已流转！');
        return;
      }
      this.pushRouter(caseNumber, params, false, res.caseInfoRecord);
    });
  }

  private pushRouter(caseNumber, params, isHistory, caseInfoRecord: any = {}) {
    console.log('debug tiaozhuan', caseNumber, params, isHistory, caseInfoRecord);
    const { ruleCategory } = caseInfoRecord
    this.setWorkRouter(true);
    this.closeMessageLegalBoxVisible();
    this.setCaseEventType(ruleCategory=== 'OUTER' ? 'OUTER-PERSON' : 'PERSONCASE');
    let permission = PEMISSION_TYPE.TEL_PERSONAL
    if(ruleCategory=== 'OUTER'){
        permission = PEMISSION_TYPE.OUTER_PERSONAL;
    }
    const from = ruleCategory === COLLECTION_TYPE.OUTER ? WORK_TYPE.OUTER_PERSON : WORK_TYPE.TEL_PERSON
    const type = ruleCategory === COLLECTION_TYPE.OUTER ? COLLECTION_TYPE.OUTER : COLLECTION_TYPE.TEL
    if (params.msgName === 'SELF_CALL_IN' || params.msgName === 'THIRD_CALL_IN') {
      this.$router.push(this.addParam(`/${ruleCategory === 'MEDIATION' ? 'mediation-workbench' : 'collection-workbench'}/${this.$common.Encrypt(caseNumber)}?from=${from}&type=${type}&permission=${permission}`, params));
    } else {
      if (isHistory) {
        this.$router.push({
          path: `/history-workbench/${this.$common.Encrypt(caseNumber)}?uid=${caseNumber}`,
          query: {
            from: WORK_TYPE.INFORMATION,
            type
          }
        })
      } else if(params.msgName === 'FOLLOWUP_RECORD_REPAIR') {
        this.$router.push({
          path: `/${ruleCategory === 'MEDIATION' ? 'mediation-workbench' : 'collection-workbench'}/${this.$common.Encrypt(caseNumber)}`,
          query: {
            from: WORK_TYPE.INFORMATION,
            type,
            permission,
          },
        });
      } else {
        this.$router.push({
          path: `/${ruleCategory === 'MEDIATION' ? 'mediation-workbench' : 'collection-workbench'}/${this.$common.Encrypt(caseNumber)}`,
          query: {
            from,
            type,
            permission,
          },
        });
      }
    }
  }

  private beenRead() {
    this.$confirm("确定要标记全部消息为已读？", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      const params = {
        "messageType": "BUSINESS_NOTICE",
        "msgStatus": "READ",
        "noticeStatus": "UNREAD",
        "noticeType": "BUSINESS"
      }

      this.messageService.updateMatchNoticeStatus(params)
        .subscribe(res => {
          if(typeof res !== 'number'){
            this.refreshData(true);
            this.updatebBusinessNoticeData(0);
            this.deleteAllNotice();
          }
        })

      window.$$TraceSdk?.trace?.({ label: '确定', xAreaId: 464, xBtnId: 465 })
    }).catch((action) => {
      if (action === "cancel") {
        window.$$TraceSdk?.trace?.({ label: '取消', xAreaId: 464, xBtnId: 466 })
      } else {
        window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 464, xBtnId: 467 })
      }
      return;
    })
  }

  private changeCellStyle(row) {
    if (row.columnIndex === 0) {
      return "background: #D7D7D7 !important;"
    }
  }

  private markRead(type?) {
    const ids = this.selectionList.map(item => item.id);
    if (type) {
      this.messageService.updateNoticeStatus({ ids, msgStatus: "READ", messageType: "BUSINESS_NOTICE" }).subscribe(res => {
          if(typeof res !== 'number'){
            ids.forEach(id => this.deleteNotice(id))
            this.refreshData(true);
          }
      }, err => console.log(err))
    } else {
      if (this.selectionList.length === 0) {
        this.$message("请选择要标记的消息");
        return;
      }
      this.messageService.updateNoticeStatus({ ids, msgStatus: "READ", messageType: "BUSINESS_NOTICE" }).subscribe(res => {
         if(typeof res !== 'number'){
            ids.forEach(id => this.deleteNotice(id))
            this.refreshData(true);
         }
      }, err => console.log(err))
    }
  }

  private view(row) {
    this.currentRow = row;
    if (row.msgType!=='STAFF_ENTRY' && row.msgType!=='STAFF_LEAVE') {
      this.messageService.getNoticeById({ id: row.id }).subscribe(res => {
          this.infoData.push({
            infoTitle: "预约跟进时间",
            infoContent: res.createdAt
          }, {
            infoTitle: "消息类型",
            infoContent: this.$filter.dictConvert(row.msgType, 'NoticeMsgType')
          }, {
            infoTitle: "消息名称",
            infoContent: this.$filter.dictConvert(row.msgName, 'NoticeMsgName')
          }, {
            infoTitle: "消息内容",
            infoContent: res.msgContent,
            message: true,
            msgType: row.msgType
          });
          this.messageInfoFlag = true;
          this.deleteNotice(row.id);
          this.refreshData(false);
      })
    } else {
      this.viewRow = row
      this.messageAddUserFlag = true;
      this.title = row.msgType;
    }
  }

  private del(row?) {
    const data = row ? [row] : this.selectionList;
    if (data.length === 0) {
      this.$message("请选择要删除的消息");
      return;
    }
    this.$confirm("确定要删除以选择的消息？", "提示", {
      distinguishCancelAndClose: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      const ids = data.map(item => item.id);
      this.messageService.updateNoticeStatus({ ids, msgStatus: "DEL", messageType: "BUSINESS_NOTICE" }).subscribe(res => {
        if(typeof res !== 'number'){
          this.refreshData(true);
          ids.forEach(id => this.deleteNotice(id));
        }
      }, err => console.log(err))
      window.$$TraceSdk?.trace?.({ label: '确定', xAreaId: 475, xBtnId: 476, xAreaAttachValue: row?.id })
    }).catch((action) => {
      if (action === "cancel") {
        window.$$TraceSdk?.trace?.({ label: '取消', xAreaId: 475, xBtnId: 477, xAreaAttachValue: row?.id })
      } else {
        window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 475, xBtnId: 478, xAreaAttachValue: row?.id })
      }
      return;
    })
  }

  private closeInfoDialog() {
    this.infoData = [];
  }

  private reset() {
    this.businessData = [];
    this.selectionList = [];
    this.msgStatus = "ALL";
    this.infoData = [];
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({ label: '关闭icon', xAreaId: 472, xBtnId: 473, xAreaAttachValue: this.currentRow?.id });
  }
}
</script>


<style lang="less">
.message-box.component {
  .data-box {
    .el-table__row {
      &.unread {
        background-color: #f2feff !important;
      }
    }
  }
}
.message-mod {
  text-align: left!important;
  padding-left: 10px!important;
}
</style>
