<!-- 客户信息 -->
<template>
  <div class="tab-wrapper" ref="userinfo-tab" data-area-id="237" :data-area-attach-value="getCaseNumber">
    <el-row class="content">
      <el-col :span="6"><span class="labelName_bold">年龄：</span>{{userInfo.age}}</el-col>
      <el-col :span="6"><span class="labelName_bold">民族：</span>{{userInfo.customerNation}}</el-col>
      <el-col :span="6"><span class="labelName_bold">婚姻状况：</span>{{userInfo.marital}}</el-col>
      <el-col :span="6"><span class="labelName_bold">学历：</span>{{userInfo.educationDegree}}</el-col>
      <el-col :span="6"><span class="labelName_bold">所属城市：</span>{{userInfo.customerCity}}</el-col>
      <el-col :span="6"><span class="labelName_bold">公司名称：</span><span class="OTrackSdk-secret-node">{{companyFlag ? userInfo.companyName: userInfo.companyNameDetail}}&nbsp;</span>
         <i v-if="userInfo.companyName && companyFlag"  v-auth="auth.companyName" class="el-icon-view" @click="phoneview('companyName')" data-btn-id="514"></i>
        <a @click="companyFlag = true" data-btn-id="515">
          <svg-icon v-if="!companyFlag" iconName="eye-slash" iconSize="16"></svg-icon>
        </a>
      </el-col>
      <el-col :span="6">
        <span class="labelName_bold">邮箱：</span> <span class="OTrackSdk-secret-node">{{emailFlag ? userInfo.email : userInfo.emailDetail}}</span>
        <i v-if="userInfo.email && emailFlag" v-auth="auth.email" class="el-icon-view" @click="phoneview('email')" data-btn-id="238"></i>
        <a @click="emailFlag = true" data-btn-id="239">
          <svg-icon v-if="!emailFlag" iconName="eye-slash" iconSize="16"></svg-icon>
        </a>
      </el-col>
      <el-col :span="6">
        <span class="labelName_bold">证件号码：</span> <span class="OTrackSdk-secret-node">{{idNumberFlag ? userInfo.idCard : userInfo.idCardDetail}}</span>
        <i v-if="userInfo.idCard && idNumberFlag"  v-auth="auth.idCard" class="el-icon-view" @click="phoneview('idCard')" data-btn-id="240"></i>
        <a @click="idNumberFlag = true" data-btn-id="241">
          <svg-icon v-if="!idNumberFlag" iconName="eye-slash" iconSize="16"></svg-icon>
        </a>
      </el-col>
      <el-col :span="12">
        <span class="labelName_bold">证件地址：</span> <span class="OTrackSdk-secret-node">{{addressFlag ? userInfo.idCardAddress : userInfo.idCardAddressDetail}}</span>
        <i v-if="userInfo.idCardAddress && addressFlag"  v-auth="auth.idCardAddress" class="el-icon-view" @click="phoneview('identAddress')" data-btn-id="242"></i>
        <a @click="addressFlag = true" data-btn-id="243">
          <svg-icon v-if="!addressFlag" iconName="eye-slash" iconSize="16"></svg-icon>
        </a>
      </el-col>
    </el-row>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from "~/core/decorator";
import { MedCaseInfoSpaceService } from "~/services/mediation-workbench/case-info-space.service";
import {namespace, State} from "vuex-class";
import {DepartmentService} from "~/services/management-service/department.service";
import { Prop } from "vue-property-decorator";
import { PEMISSION_TYPE } from "~/config/enum.config";

const MediationWorkbenchStore = namespace('mediation-workbench');

@Component({
  components: {}
})
export default class UserInfoTab extends Vue {
  @State(state => state.softphone)
  private softphone;
  private userInfo = {
    age: '',
    customerNation: '',
    idCardAddressDetail: '',
    emailDetail: '',
    idCardDetail:'',
    marital: '',
    education: '',
    idCard: '',
    idCardAddress: '',
    city: '',
    companyName: '',
    companyNameDetail:'',
    email: '',
    verifyTime: '',
    bankName: '',
    cardNo: '',
    appTime: '',
    lbs: ''
  };
  private userBank: any[] = []
  private userBankList: any[] = []
  private size: number = 10
  private moreBtn: boolean = false
  private auth: any = getAuthBtn(
    this.$route.query.from,
    this.$route.query.permission
  );
  private viewBankList: any = [];
  @MediationWorkbenchStore.State private caseEventType;
  @Dependencies(MedCaseInfoSpaceService) private medCaseInfoSpaceService: MedCaseInfoSpaceService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @State private userData: any;

  @Prop({
    type: Object,
    default() {
      return { caseNumber: null, uid: null }
    }
  }) private readInfo;
  @Prop({ type: String, default: '' }) private uid;
  private addressFlag: boolean = true;
  private emailFlag: boolean = true;
  private idNumberFlag: boolean = true;
  private companyFlag: boolean = true;

  /**
   * 获取当前租户的tenantCode
   * @returns tenantCode
   */
  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode;
  }
  /**
   * 获取案件编号
   * @returns 案件编号
   */
  private get getCaseNumber() {
    return this.$route.params.id || this.readInfo.caseNumber
  }

  /**
   * 获取查询文本URL
   * @param permission 权限
   * @returns 查询文本URL
   */
   private getQueryPlainTextUrl(permission) {
    if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
      //从电催个人案件池页面进入
      return "med/personal/";
    } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
      //从电催团队案件池页面进入
      return "med/team/";
    } else if (permission === PEMISSION_TYPE.TEL_ALL) {
      //从电催全部案件池页面进入
      return "med/all/";
    }else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
      //从进线列表进入
      return "inbound/";
    } else {
      return "";
    }
  }

  /**
   * 查看邮箱、证件地址、证件号码
   * @param row
   */
  private phoneview (attribute) {
    const append = this.getQueryPlainTextUrl(
      this.$route.query.permission,
    );
    if(!append){
      this.$message.info("您暂无权限！");
      return ;
    }
    this.medCaseInfoSpaceService.queryPlainText({
      "caseNumber": this.$route.params.id || this.readInfo.caseNumber,
      attribute
    } ,`${append}${attribute}/get`).subscribe(res => {
      if (res && res.identAddress) {
        this.addressFlag = false;
        this.userInfo.idCardAddressDetail = res.identAddress;
      }
      if (res && res.email) {
        this.emailFlag = false;
        this.userInfo.emailDetail = res.email;
      }
      if (res && res.companyName) {
        this.companyFlag = false;
        this.userInfo.companyNameDetail = res.companyName;
      }
      if(res && res.idCard) {
        this.idNumberFlag = false;
        this.userInfo.idCardDetail = res.idCard;
      }
    });
  }
  /**
   * 初始化
   */
  private created() {
    this.getUserInfo()
    this.getUserBank()
  }
  /**
   * 初始化
   */
  private mounted() {
    (this.$refs['userinfo-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
  }
  /**
   * 获取用户信息
   */
  private getUserInfo() {
    this.medCaseInfoSpaceService.queryPersonalInfo(
      { caseNumber: this.$route.params.id || this.readInfo.caseNumber }
    ).subscribe(res => {
      this.userInfo = res;
    })
  }
  /**
   * 获取用户银行卡
   */
  private getUserBank() {
    this.medCaseInfoSpaceService.queryDesensitizationCardList(
      { uid: this.uid }
    ).subscribe(res => {
      if ([400, 422, 500].includes(res)) {
        return;
      }
      this.userBankList = res.cards;
      this.viewBankList = [];

      if (Array.isArray(this.userBankList)) {
        this.userBankList?.forEach((el, key) => {
          const { cardTypeDesc, cardNo, bankName } = el;
          el.bankNum = cardTypeDesc ? `${cardNo}（${bankName} | ${cardTypeDesc}）` : `${cardNo}（${bankName}）`;
        })
        if (this.userBankList?.length > 5) this.moreBtn = true
        this.userBank = this.userBankList.slice(0, 5)
      }
    })
  }

  /**
   * 获取更多
   */
  private getMore() {
    this.userBank = this.userBankList.slice(0, this.size)
    if (this.userBank.length < this.size) this.moreBtn = false
    this.size += 5
  }

  /**
   * 获取返回
   */
  private getBack() {
    this.size = 10
    this.userBank = this.userBankList.slice(0, 5)
    this.moreBtn = true
  }

  /**
   * 获取卡号
   * @param cardId 卡号
   * @param index 索引
   * @param row 行数据
   */
  private getCardNo(cardId, index, row) {
    const params = {
      cardId,
      uid: this.uid
    }
    this.medCaseInfoSpaceService.queryNotDesensitizationCard(params).subscribe(res => {
      const { cardNo, observerNext } = res
      if (observerNext) {
        for (const key in this.userBank) {
          if (this.userBank[key].cardId === cardId) {
            const { bankName, cardTypeDesc } = this.userBank[key];
            row.bankNum = cardTypeDesc ? `${cardNo}（${bankName} | ${cardTypeDesc}）` : `${cardNo}（${bankName}）`;
            this.viewBankList.push(cardId);
          }
        }
      }
      this.$set(this.userBank, index, row) // 触发表格更新
    })
  }
  /**
   * 关闭卡号
   * @param row 行数据
   */
  private closeNumber(row) {
    const index: number = this.viewBankList.findIndex(i => i === row.cardId);
    if (index !== -1) {
      this.viewBankList.splice(index, 1);
      const { cardNo, bankName, cardTypeDesc } = row;
      row.bankNum = cardTypeDesc ? `${cardNo}（${bankName} | ${cardTypeDesc}）` : `${cardNo}（${bankName}）`;
    }
  }
}


/**
 * 权限配置
 * @param path
 */
function getAuthBtn(path, permission) {
   const tempObj = {
    companyName: -999999,
    email: -999999,
    idCard: -999999,
    idCardAddress: -999999,
  };
   if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
    //从个人案件池页面进入
    return {
      companyName: 251560010327,
      email: 937,
      idCard: 938,
      idCardAddress: 936,
    };
  } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
    //从团队案件池页面进入
    return {
      companyName: 251560010328,
       email: 985,
      idCard: 986,
      idCardAddress: 984,
    };
  } else if (permission === PEMISSION_TYPE.TEL_ALL) {
    //从全部案件池页面进入
    return {
      companyName: 251560010329,
       email: 999,
      idCard: 1000,
      idCardAddress: 998,
    };
  }  else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
    //从进线列表进入
    return {
      companyName: 1136,
      email: 1133,
      idCard: 1134,
      idCardAddress: 1135,
    };
  } else {
    return {
      ...tempObj,
    };
  }
}
</script>

<style lang='less' scoped>
.content {
  div {
    padding: 10px;
  }
  .el-icon-view {
    color: #409eff;
    cursor: pointer;
    font-size: 16px;
  }
}
.box-btn {
  text-align: center;
  color: #409eff;
  cursor: pointer;
  font-size: 16px;
  margin-bottom: 10px;
  span {
    text-decoration: underline;
  }
}
</style>
