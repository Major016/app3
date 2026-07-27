<template>
  <div class="tab-wrapper credit-wrapper" ref="credit-tab">
    <el-button size="small" @click="refresh" v-auth="auth">查看</el-button>
    <div v-show="isShowInfo">
      <h3 style="margin-bottom: 0;">身份信息</h3>
      <el-row style="padding: 10px;">
        <el-col :span="6">通讯地址：{{creditInfo.cttAdr}}</el-col>
        <el-col :span="6">户籍地址：{{creditInfo.idtAdr}}</el-col>
      </el-row>
      <data-box :data="creditInfo.mobList">
        <template slot="columns">
          <!-- mobVir虚拟号 -->
          <el-table-column label="手机号码" prop="mob"></el-table-column>
          <el-table-column label="信息更新日期" prop="mobUpdDte"></el-table-column>
        </template>
      </data-box>
      <h3 style="margin-bottom: 0;">职业信息</h3>
      <data-box :data="creditInfo.jobList">
        <template slot="columns">
          <!-- jobMob虚拟号 -->
          <el-table-column label="单位名称" prop="jobUnt"></el-table-column>
          <el-table-column label="单位电话" prop="jobMob"></el-table-column>
          <el-table-column label="单位地址" prop="jobAdr"></el-table-column>
          <el-table-column label="信息更新日期" prop="jobUpdDte"></el-table-column>
        </template>
      </data-box>
      <h3 style="margin-bottom: 0;">居住信息</h3>
      <data-box :data="creditInfo.liveList">
        <template slot="columns">
          <el-table-column label="居住地址" prop="livAdr"></el-table-column>
          <el-table-column label="信息更新日期" prop="livAdrUpdDte"></el-table-column>
        </template>
      </data-box>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies, Layout } from "~/core/decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { State } from "vuex-class";
import { Prop } from "vue-property-decorator";

@Component({
  components: {}
})
export default class CreditTab extends Vue {
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;

  @State private userData: any;
  @State(state => state.softphone)

  @Prop() private readInfo;
  private softphone;
  private creditInfo: any = {
    cttAdr: "上海市浦东新区****路**号",
    mobList: [],
    jobList: [],
    liveList: []
  };
  private isShowInfo = false;
  private auth?: number = getAuthBtn(this.$route.query.from);

  private refresh() {
    this.caseInfoSpaceService.credit({ caseNumber: this.$route.params.id || this.readInfo.caseNumber }).subscribe(res => {
      this.isShowInfo = true;
      if (res.result === "200") {
        this.creditInfo = res;
      } else {
        if (res.description) {
          this.$message(res.description);
        }
      }
    })
  }
  private mounted() {
    (this.$refs['credit-tab'] as any).oncopy=() => {
      if (this.userData.isOpenPaste) {
        return true;
      } else {
        this.$message.info('禁止复制！');
        return false;
      }
    };
  }
}
function getAuthBtn(path) {
    if(path === "0"){
      //从电催个人案件池页面进入
      return 20200119;
    }else if(path === "1"){
      //从电催团队案件池页面进入
      return 20300419;
    }else if(path === "2"){
      //从委外个人案件池页面进入
      return 2515600119;
    }else if(path === "3"){
      //从委外团队案件池页面进入
      return 2515500319;
    }else if(path === "4"){
      //从综合管理-综合查询页面进入
      return 1210100119;
    }else if(path === "5"){
      //从综合管理-inbound查询页面进入
      return 1210400119;
    } else {
      return -999999;
    }
  }
</script>

<style lang='less' scoped>
.credit-wrapper {
  height: 3px;
  overflow: auto;
}
</style>
