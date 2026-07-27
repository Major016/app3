<template>
  <section class="component work-message">
    <el-badge :value="businessNoticeData" :max="99" :hidden="businessNoticeData === 0">
      <a @click="messageLegalBoxVisible = true" class="business-message-icon" data-btn-id="447">
        <svg-icon iconName="business-message"  :customStyle="'width:25px; height: 25px;'"/>
      </a>
    </el-badge>

    <el-dialog :visible.sync="messageLegalBoxVisible" append-to-body title="业务跟进类消息列表" @close="closeDialog" width="1200px" data-area-id="448">
      <message-box
        :closeMessageLegalBoxVisible="closeMessageLegalBoxVisible"
        ref="message-box"
        @deleteNotice="deleteNotice"
        @deleteAllNotice="deleteAllNotice"
        v-if="messageLegalBoxVisible" />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, Mutation, Action, namespace } from "vuex-class";
import { Watch } from "vue-property-decorator";
import isEmpty from 'lodash.isempty'
import MessageBox from "~/components/workspace/message/message-box.vue";
import { Dependencies } from "~/core/decorator";
import { MessageService } from "~/services/common-service/message.service";
import {TelCaseManageService} from "~/services/domain-service/tel-case-manage.service";
import { WORK_TYPE, COLLECTION_TYPE, PEMISSION_TYPE } from "~/config/enum.config";
import { StorageService } from "~/utils/storage.service";
import axios from "axios";
import app from "~/config/app.config";
import store from "~/store";
const workspaceModule = namespace("workspace");
const SoftphoneMutations = namespace('softphone');
const CollectionWorkbenchStore = namespace('collection-workbench');
@Component({
  components: {
    MessageBox
  }
})
export default class WorkMessageLegal extends Vue {
  @CollectionWorkbenchStore.Mutation private setCaseEventType;
  @Dependencies(MessageService) private messageService: MessageService;
  @workspaceModule.Mutation private updatebBusinessNoticeData;
  @workspaceModule.State private businessNoticeData;
  @workspaceModule.State private businessNoticeList;
  @CollectionWorkbenchStore.State private caseInfo;
  @SoftphoneMutations.Mutation private setWorkRouter;
  @Dependencies(TelCaseManageService) private telCaseManageService: TelCaseManageService;
  @State private userData: any;
  private messageLegalBoxVisible = false;
  private notifyPromise = Promise.resolve();
  private notifyHistory: any[] = createLimitArray(50, 'aresBusinessNoticeHistory'); // 历史弹出 notify
  private notifications: Record<string, any> = {} // 页面显示的 notice 实例字典
  private notifyNum: number = 0; // 已打开 notify 数量
  private isNotRequest: boolean = false; // 关闭notify时不需要将消息置为已读
  private notifyPending: boolean = false;

  @Watch("businessNoticeList", { deep: true, immediate: true }) private changeList() {
    if (this.businessNoticeList.length > 0 && Array.isArray(this.businessNoticeList)) {
      this.startTraverseNoticeList();
    }
  }

  private created() {
    this.isNotRequest = false;
    this.$on('hook:destroyed', () => {
      this.isNotRequest = true;
      (this.$notify as any).closeAll();
    })
  }

  // 遍历消息列表---每次弹一条，10秒自动关闭，下架老消息上新消息
  private startTraverseNoticeList() {
    if (this.notifyPending) {
      return;
    }
    for (const msg of this.businessNoticeList) {
      if (!this.notifyHistory.some(id => id === msg.id)) {
        this.notifyPending = true;
        this.notifyHistory.push(msg.id);
        this.notifyPromise = this.promiseResolve(msg);
        break;
      } else {
        // 过滤
        const arr = this.businessNoticeList.filter((v) => v.id !== msg.id);
        const farr = this.notifyHistory.filter((v) => v !== msg.id);
        StorageService.setItem('aresBusinessNoticeHistory', farr, StorageService.session);
        store.commit("workspace/updatebBusinessNoticeList", arr);
      }
    }
  }

  private handleCaseNumber(msg, flag?) {
    if (!msg) return '';
    if (msg.match(/(?<={).*?(?=})/)) {
      return msg.match(/(?<={).*?(?=})/)[0];
    } else {
      return '';
    }
  }

  private handleText01(msg, flag?) {
    if (!msg) return '';
    const caseNumber = this.handleCaseNumber(msg, flag);
    const index = msg.indexOf(caseNumber)
    return msg.slice(0, index);
  }

  private handleText02(msg, flag?) {
    if (!msg) return '';
    const caseNumber = this.handleCaseNumber(msg, flag);
    const text01 = this.handleText01(msg, flag);
    const index = caseNumber.length + text01.length;
    return msg.slice(index);
  }

  private getTitle(msgName) {
    switch (msgName) {
      case 'UNKNOWN_CALL_IN':
        return '未知来电'
      case 'SELF_CALL_IN':
        return '本人来电'
      case 'THIRD_CALL_IN':
        return '三方来电'
      default:
        return '消息'
    }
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

  private addParam(str, obj) {
    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const element = obj[key];
        str += `&${key}=${element}`
      }
    }
    return str
  }

  private readNoticeById(id) {
     axios({
      url: `${app.url.server}api/msgNotice/readNoticeById?id=${id}`,
      method: 'GET',
      headers: {
        "X-UserToken": StorageService.getItem("userToken", StorageService.session) || "",
      }
    })
  }
  // 实时消息推送
  private promiseResolve(item) {
    return this.notifyPromise.then(this.$nextTick).then(() => {
      const handleMsgContent =  item?.msgContent?.split('====param====') || [];
      item.msgContent = handleMsgContent[0]
      const params = {...this.getParams(handleMsgContent[1]), msgName: item.msgName}
      let aStr = '';
      let bStr = '';
      let cStr = '';
      let html = '';
      if (item.msgContent.indexOf('离职') > -1 || item.msgContent.indexOf('入职') > -1) {
        aStr = this.handleText01(item.msgContent, true);
        bStr = this.handleCaseNumber(item.msgContent, true);
        cStr = this.handleText02(item.msgContent, true);
        html = `<div style="cursor: pointer" onclick="toLr()">${aStr}<span style="color: #3582fb; cursor: pointer;">${bStr}</span>${cStr}</div>`;
      } else if(item.msgName === 'UNKNOWN_CALL_IN') {
        bStr = item.msgContent.match(/^(\*+)\d+/)[0]
        cStr = item.msgContent.slice(bStr.length)
        html = `<div><span>${bStr}</span> ${cStr}</div>`;
      } else {
        aStr = this.handleText01(item.msgContent);
        bStr = this.handleCaseNumber(item.msgContent);
        cStr = this.handleText02(item.msgContent);
        bStr.length > 4 ? html = `<div>${aStr}<span onclick="toWorkbench('${bStr}')" style="color: #3582fb; cursor: pointer;">${bStr}</span>${cStr}</div>` : html = `<div>${aStr}<span>${bStr}</span>${cStr}</div>`
      }
      (window as any).toLr = () => {
        this.messageLegalBoxVisible=true
      }
      (window as any).phoneDial = (contPhone) => {
        this.readNoticeById(item.id)
        const token = StorageService.getItem("userToken", StorageService.session) || "";
        axios({
          url: `${app.url.server}api/PlcCallRecordController/callWorkPhone`,
          method: 'post',
          data: {
            uid: this.caseInfo.uid,
            caseNumber: item.caseNumber,
            contPhone,
            id: params.contId ? Number(params.contId) : undefined,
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
          console.log(error.config);
        });
      };
      (window as any).toWorkbench = (caseNumber) => {
        this.readNoticeById(item.id)
        this.telCaseManageService.msgInComeQueryCasePool({ caseNumber }).subscribe(res => {
          if(!res?.caseInfoRecord || isEmpty(res?.caseInfoRecord)) {
            this.$message('案件不存在或已流转！');
            return;
          }
          const { ruleCategory } = res?.caseInfoRecord;
          this.setWorkRouter(true);
          this.setCaseEventType(ruleCategory === COLLECTION_TYPE.OUTER ? 'OUTER-PERSON' : 'PERSONCASE');

          const from = ruleCategory === COLLECTION_TYPE.OUTER ? WORK_TYPE.OUTER_PERSON : WORK_TYPE.TEL_PERSON
          const type = ruleCategory === COLLECTION_TYPE.OUTER ? COLLECTION_TYPE.OUTER : COLLECTION_TYPE.TEL
          const permission = ruleCategory === COLLECTION_TYPE.OUTER ? PEMISSION_TYPE.OUTER_PERSONAL : PEMISSION_TYPE.TEL_PERSONAL
          if (item.msgName === 'SELF_CALL_IN' || item.msgName === 'THIRD_CALL_IN') {
            this.$router.push(this.addParam(`/${this.userData.isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(caseNumber)}?from=${from}&type=${type}&permission=${permission}`, params))
          } else {
            this.$router.push({
              path: `/${this.userData.isMediationTenant ? 'mediation-workbench': 'collection-workbench'}/${this.$common.Encrypt(caseNumber)}`,
              query: {
                from,
                type,
                permission,
              }
            });
          }
        });
      }
      const notify = this.$notify.info({
        duration: 10000,
        title: this.getTitle(item.msgName),
        dangerouslyUseHTMLString: true,
        message: html,
        position: 'bottom-right',
        onClose: () => {
          this.notifyPending = false;
          this.startTraverseNoticeList();
        },
      });
      this.notifications[item.id] = notify;
    });
  }

  private  deleteNotice(id) {
    if (this.notifications[id] && !this.notifications[id].closed) {
      this.notifications[id].close();
    }
    this.notifications[id] = null;
    delete this.notifications[id];
    this.notifyNum -= 1;
  }

  private  deleteAllNotice() {
    for (const id in this.notifications) {
      if (this.notifications.hasOwnProperty(id)) {
        if (this.notifications[id] && !this.notifications[id].closed) {
          this.notifications[id].close();
        }
        this.notifications[id] = null;
        delete this.notifications[id];
      }
    }
    this.notifyNum = 0;
  }

  private updateNoticeStatus(item) {
    if (this.isNotRequest) return;
    if (this.businessNoticeData > 0) this.updatebBusinessNoticeData(this.businessNoticeData -1);
    this.messageService.updateNoticeStatus({
      ids: [item.id],
      msgStatus: "READ",
      messageType: "BUSINESS_NOTICE",
    }).subscribe(() => {
    }, err => console.log(err));
  }

  private closeDialog() {
    const messageBox = (this.$refs["message-box"] as any);
    if (messageBox) {
      messageBox.reset();
    }
  }
  private closeMessageLegalBoxVisible () {
    this.messageLegalBoxVisible = false;
  }

  private beforeDestroy() {}
}

function createLimitArray<T = any>(limit: number = 5, sessionSign?: string) {
  const sessionSignData = StorageService.getItem(sessionSign, StorageService.session);
  const arr: any = sessionSignData || [];
  arr._isVue = true; // vue 2.6以下阻止数据响应式，以上用 __v_skip

  return new Proxy<T[]>(arr, {
    get(target, prop, receiver) {
      if (prop in target) {
        return Reflect.get(target, prop, receiver);
      } else {
        return undefined;
      }
    },
    set(target, prop, value) {
      if (prop !== 'length') {
        target.push(value);
        if (target.length > limit) {
          target.shift();
        }
        if (sessionSign) {
          StorageService.setItem(sessionSign, target, StorageService.session);
        }
      }
      return true;
    }
  });
}
</script>

<style lang="less" scoped>
.component.work-message {
  padding-top: 8px;
  margin-right: 25px;
}
.icon-style {
  font-size: 25px;
  color: #0064bf;
}
</style>
