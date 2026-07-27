<!-- 客户信息 -->
<template>
  <div
    class="tab-wrapper"
    ref="userinfo-tab"
    data-area-id="237"
    :data-area-attach-value="getCaseNumber"
  >
    <el-row class="content">
      <el-col :span="6"
        ><span class="labelName_bold">年龄：</span>{{ userInfo.age }}</el-col
      >
      <el-col :span="6"
        ><span class="labelName_bold">民族：</span
        >{{ userInfo.customerNation }}</el-col
      >
      <el-col :span="6"
        ><span class="labelName_bold">婚姻状况：</span
        >{{ userInfo.marital }}</el-col
      >
      <el-col :span="6"
        ><span class="labelName_bold">学历：</span
        >{{ userInfo.educationDegree }}</el-col
      >
      <el-col :span="6"
        ><span class="labelName_bold">所属城市：</span
        >{{ userInfo.customerCity }}</el-col
      >
      <el-col :span="6"
        ><span class="labelName_bold">公司名称：</span
        ><span class="OTrackSdk-secret-node"
          >{{
            companyFlag ? userInfo.companyName : userInfo.companyNameDetail
          }}&nbsp;</span
        >
        <i
          v-if="userInfo.companyName && companyFlag"
          v-auth="auth.companyName"
          class="el-icon-view"
          @click="phoneview('companyName')"
          data-btn-id="512"
        ></i>
        <a @click="companyFlag = true" data-btn-id="513">
          <svg-icon
            v-if="!companyFlag"
            iconName="eye-slash"
            iconSize="16"
          ></svg-icon>
        </a>
      </el-col>
      <el-col :span="6">
        <span class="labelName_bold">邮箱：</span>
        <span class="OTrackSdk-secret-node">{{
          emailFlag ? userInfo.email : userInfo.emailDetail
        }}</span>
        <i
          v-if="userInfo.email && emailFlag"
          v-auth="auth.email"
          class="el-icon-view"
          @click="phoneview('email')"
          data-btn-id="238"
        ></i>
        <a @click="emailFlag = true" data-btn-id="239">
          <svg-icon
            v-if="!emailFlag"
            iconName="eye-slash"
            iconSize="16"
          ></svg-icon>
        </a>
      </el-col>
      <el-col :span="6"
        ><span class="labelName_bold">审核通过时间：</span
        >{{ userInfo.verifyTime }}</el-col
      >
      <el-col :span="6">
        <span class="labelName_bold">证件号码：</span>
        <span class="OTrackSdk-secret-node">{{
          idNumberFlag ? userInfo.idCard : userInfo.idCardDetail
        }}</span>
        <i
          v-if="userInfo.idCard && idNumberFlag"
          v-auth="auth.idCard"
          class="el-icon-view"
          @click="phoneview('idCard')"
          data-btn-id="240"
        ></i>
        <a @click="idNumberFlag = true" data-btn-id="241">
          <svg-icon
            v-if="!idNumberFlag"
            iconName="eye-slash"
            iconSize="16"
          ></svg-icon>
        </a>
      </el-col>
      <el-col :span="12">
        <span class="labelName_bold">证件地址：</span>
        <span class="OTrackSdk-secret-node">{{
          addressFlag ? userInfo.idCardAddress : userInfo.idCardAddressDetail
        }}</span>
        <i
          v-if="userInfo.idCardAddress && addressFlag"
          v-auth="auth.idCardAddress"
          class="el-icon-view"
          @click="phoneview('identAddress')"
          data-btn-id="242"
        ></i>
        <a @click="addressFlag = true" data-btn-id="243">
          <svg-icon
            v-if="!addressFlag"
            iconName="eye-slash"
            iconSize="16"
          ></svg-icon>
        </a>
      </el-col>
      <el-col :span="24"
        ><span class="labelName_bold">客户绑卡信息列表：</span></el-col
      >
    </el-row>
    <data-box :data="userBank" class="list" height="190px">
      <template slot="columns">
        <el-table-column
          label="银行卡号"
          prop="bankNum"
          align="center"
          :min-width="$helper.getColumnWidth(4.5)"
        >
          <template slot-scope="scope">
            <span :key="scope.row.bankNum" class="OTrackSdk-secret-node">{{
              scope.row.bankNum
            }}</span
            >&nbsp;&nbsp;
            <i
              v-if="viewBankList.indexOf(scope.row.cardId) < 0"
              v-auth="auth.bankNo"
              class="el-icon-view"
              @click="getCardNo(scope.row.cardId, scope.$index, scope.row)"
              data-btn-id="244"
              :data-btn-attach-value="scope.row.cardId"
            ></i>
            <a
              @click="closeNumber(scope.row)"
              data-btn-id="245"
              :data-btn-attach-value="scope.row.cardId"
            >
              <svg-icon
                v-if="viewBankList.indexOf(scope.row.cardId) >= 0"
                iconName="eye-slash"
              ></svg-icon>
            </a>
          </template>
        </el-table-column>
        <el-table-column
          label="当前状态"
          prop="bindStatusDesc"
          align="center"
        ></el-table-column>
        <el-table-column
          label="绑定渠道"
          prop="functionDesc"
          align="center"
        ></el-table-column>
        <el-table-column
          label="是否默认卡"
          prop="defaultDesc"
          align="center"
        ></el-table-column>
        <el-table-column
          label="更新时间"
          prop="updatedAt"
          align="center"
        ></el-table-column>
      </template>
    </data-box>
    <div class="box-btn">
      <span v-if="userBank.length > 5" @click="getBack">返回</span>&nbsp;&nbsp;
      <span v-if="moreBtn" @click="getMore">更多</span>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { namespace, State } from "vuex-class";
import { DepartmentService } from "~/services/management-service/department.service";
import { Prop } from "vue-property-decorator";
import { PEMISSION_TYPE, WORK_TYPE } from "~/config/enum.config";

const CollectionWorkbenchStore = namespace("collection-workbench");

@Component({
  components: {},
})
export default class UserInfoTab extends Vue {
  @State((state) => state.softphone)
  private softphone;
  private userInfo = {
    age: "",
    customerNation: "",
    idCardAddressDetail: "",
    emailDetail: "",
    idCardDetail: "",
    marital: "",
    education: "",
    idCard: "",
    idCardAddress: "",
    city: "",
    companyName: "",
    companyNameDetail: "",
    email: "",
    verifyTime: "",
    bankName: "",
    cardNo: "",
    appTime: "",
    lbs: "",
  };
  private userBank: any[] = [];
  private userBankList: any[] = [];
  private size: number = 10;
  private moreBtn: boolean = false;
  private auth: any = getAuthBtn(
    this.$route.query.from,
    this.$route.query.permission
  );
  private viewBankList: any = [];
  @CollectionWorkbenchStore.State private caseEventType;
  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @State private userData: any;

  @Prop({
    type: Object,
    default() {
      return { caseNumber: null, uid: null };
    },
  })
  private readInfo;
  @Prop({ type: String, default: "" }) private uid;
  private addressFlag: boolean = true;
  private emailFlag: boolean = true;
  private idNumberFlag: boolean = true;
  private companyFlag: boolean = true;

  private get tenantCode() {
    return this.userData?.selectTenant?.tenantCode;
  }
  private get getCaseNumber() {
    return this.$route.params.id || this.readInfo.caseNumber;
  }

  private getQueryPlainTextUrl(permission, path) {
    if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
      //从电催个人案件池页面进入
      return "tel/personal/";
    } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
      //从电催团队案件池页面进入
      return "tel/team/";
    } else if (permission === PEMISSION_TYPE.TEL_ALL) {
      //从电催全部案件池页面进入
      return "tel/all/";
    } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
      //从委外个人案件池页面进入
      return "outer/personal/";
    } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
      //从委外团队案件池页面进入
      return "outer/team/";
    } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
      //从综合查询进入
      return "synthesize/";
    } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
      //从进线列表进入
      return "inbound/";
    } else if (permission === PEMISSION_TYPE.OUT_CASE) {
      //从出催案件进入
      return "tel/out/";
    } else if (permission === PEMISSION_TYPE.OUTER_CUSTOMER_LIST) {
      //从委外客户列表进入
      return "outer/manage/case/";
    } else if (permission === PEMISSION_TYPE.OUTER_WAIT_ALLOCATION_POOL) {
      //从待分配案件池进入
      return "outer/manage/wait/";
    } else if (path === WORK_TYPE.INBOUND) {
      //从综合查询-inbound查询进入
      return "inbound/";
    } else {
      return "";
    }
    // else if (path === WORK_TYPE.OUTER_ALL) {
      //从委外全部案件池进入， 没找到使用的地方
      // return {
      //   ...tempObj,
      //   bankNo: 25156001016,
      // };
    //   return "";
    // } 
  }

  private phoneview(attribute) {
    const append = this.getQueryPlainTextUrl(
      this.$route.query.permission,
      this.$route.query.from
    );
   if(!append){
      this.$message.info("您暂无权限！");
      return ;
    }
    this.caseInfoSpaceService
      .queryPlainText(
        {
          caseNumber: this.$route.params.id || this.readInfo.caseNumber,
          attribute,
        },
        `${append}${attribute}/get`
      )
      .subscribe((res) => {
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
        if (res && res.idCard) {
          this.idNumberFlag = false;
          this.userInfo.idCardDetail = res.idCard;
        }
      });
  }

  private created() {
    this.getUserInfo();
    this.getUserBank();
  }


  private mounted() {
    (this.$refs["userinfo-tab"] as any).oncopy = () => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info("禁止复制！");
        return false;
      }
    };
  }
  private getUserInfo() {
    this.caseInfoSpaceService
      .queryPersonalInfo({
        caseNumber: this.$route.params.id || this.readInfo.caseNumber,
      })
      .subscribe((res) => {
        this.userInfo = res;
      });
  }
  private getUserBank() {
    this.caseInfoSpaceService
      .queryDesensitizationCardList({ uid: this.uid })
      .subscribe((res) => {
        if ([400, 422, 500].includes(res)) {
          return;
        }
        this.userBankList = res.cards;
        this.viewBankList = [];

        if (Array.isArray(this.userBankList)) {
          this.userBankList?.forEach((el, key) => {
            const { cardTypeDesc, cardNo, bankName } = el;
            el.bankNum = cardTypeDesc
              ? `${cardNo}（${bankName} | ${cardTypeDesc}）`
              : `${cardNo}（${bankName}）`;
          });
          if (this.userBankList?.length > 5) this.moreBtn = true;
          this.userBank = this.userBankList.slice(0, 5);
        }
      });
  }

  private getMore() {
    this.userBank = this.userBankList.slice(0, this.size);
    if (this.userBank.length < this.size) this.moreBtn = false;
    this.size += 5;
  }

  private getBack() {
    this.size = 10;
    this.userBank = this.userBankList.slice(0, 5);
    this.moreBtn = true;
  }

  private getCardNo(cardId, index, row) {
    const append = this.getQueryPlainTextUrl(
      this.$route.query.permission,
      this.$route.query.from
    );
     if(!append){
      this.$message.info("您暂无权限！");
      return ;
    }
    this.caseInfoSpaceService
      .queryPlainText(
        {
          cardId,
          uid: this.uid,
          attribute: "cardNo",
        },
        `${append}cardNo/get`
      )
      .subscribe((res) => {
        const { cardNo, observerNext } = res;
        if (observerNext) {
          for (const key in this.userBank) {
            if (this.userBank[key].cardId === cardId) {
              const { bankName, cardTypeDesc } = this.userBank[key];
              row.bankNum = cardTypeDesc
                ? `${cardNo}（${bankName} | ${cardTypeDesc}）`
                : `${cardNo}（${bankName}）`;
              this.viewBankList.push(cardId);
            }
          }
        }
        this.$set(this.userBank, index, row); // 触发表格更新
      });
  }

  private closeNumber(row) {
    const index: number = this.viewBankList.findIndex((i) => i === row.cardId);
    if (index !== -1) {
      this.viewBankList.splice(index, 1);
      const { cardNo, bankName, cardTypeDesc } = row;
      row.bankNum = cardTypeDesc
        ? `${cardNo}（${bankName} | ${cardTypeDesc}）`
        : `${cardNo}（${bankName}）`;
    }
  }
}
function getAuthBtn(path, permission) {
  const tempObj = {
    companyName: -999999,
    email: -999999,
    idCard: -999999,
    idCardAddress: -999999,
    bankNo: -999999,
  };
  if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
    //从电催个人案件池页面进入
    return {
      companyName: 251560010330,
      email: 20200126,
      idCard: 25147001067,
      idCardAddress: 20200125,
      bankNo: 25156001010,
    };
  } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
    //从电催团队案件池页面进入
    return {
      companyName: 251560010331,
      email: 20300426,
      idCard: 25147001068,
      idCardAddress: 20300425,
      bankNo: 25156001011,
    };
  } else if (permission === PEMISSION_TYPE.TEL_ALL) {
    //从电催全部案件池页面进入
    return {
      companyName: 251560010332,
      email: 20600206,
      idCard: 25147001069,
      idCardAddress: 20600205,
      bankNo: 25156001013,
    };
  } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
    //从委外个人案件池页面进入
    return {
      companyName: 251560010334,
      email: 25156001006,
      idCard: 25147001071,
      idCardAddress: 25156001005,
      bankNo: 25156001015,
    };
  } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
    //从委外团队案件池页面进入
    return {
      companyName: 251560010333,
      email: 25155001006,
      idCard: 25147001070,
      idCardAddress: 25155001005,
      bankNo: 25156001014,
    };
  } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
    //从综合查询进入
    return {
      companyName: 251560010335,
      email: 251560010337,
      idCard: 25147001072,
      idCardAddress: 251560010336,
      bankNo: 25156001017,
    };
  } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
    //从进线列表进入
    return {
      companyName: 1136,
      email: 1133,
      idCard: 1134,
      idCardAddress: 1135,
      bankNo: 1137,
    };
  } else if (permission === PEMISSION_TYPE.OUT_CASE) {
    //从出催案件进入
    return {
      ...tempObj,
      bankNo: 25156001012,
    };
  } else if (permission === PEMISSION_TYPE.OUTER_CUSTOMER_LIST) {
    //从委外客户列表进入
    return {
      ...tempObj,
      bankNo: 25156001020,
    };
  } else if (permission === PEMISSION_TYPE.OUTER_WAIT_ALLOCATION_POOL) {
    //从待分配案件池进入
    return {
      ...tempObj,
      bankNo: 25156001019,
    };
  } else if (path === WORK_TYPE.INBOUND) {
    //从综合查询-inbound查询进入
    return {
      ...tempObj,
      bankNo: 25156001018,
    };
  } else if (path === WORK_TYPE.OUTER_ALL) {
    //从委外全部案件池进入， 没找到使用的地方
    return {
      ...tempObj,
      bankNo: 25156001016,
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
