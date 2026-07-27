<template>
  <!-- 法务待分配-个人分案-确认分案-组件 -->
  <section class="component legal-confirm-distribution">
    <distribution-pattern v-model="model.distributeMode"></distribution-pattern>
    <data-box :data="userDataSet" ref="data-box">
      <template slot="columns">
        <el-table-column prop="userName" label="用户名11" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="realName" label="催收员" :min-width="$helper.getColumnWidth(3)">
        </el-table-column>
        <el-table-column prop="currentNum" label="当前持有案件数" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="currentAmt" label="当前持有案件欠款总数" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column label="确认分配案件数" :min-width="$helper.getColumnWidth(4)">
          <template slot-scope="scope">
            <el-input :disabled="model.distributeMode!=='BY_CUSTOMIZE'" type="number" :maxlength="2" v-model="scope.row.num" :min="0" :max="inputMax()"></el-input>
          </template>
        </el-table-column>
        <el-table-column prop="sumCapital" label="案件本金" :min-width="$helper.getColumnWidth(3)">
          <template slot-scope="scope">
            <span>{{ scope.row.sumCapital}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sumAmt" v-if="!again" label="案件总金额" :min-width="$helper.getColumnWidth(4)">
          <template slot-scope="scope">
            <span>{{ scope.row.sumAmt}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sumNum" v-if="!again" label="案件总数量" :min-width="$helper.getColumnWidth(4)">
          <template slot-scope="scope">
            <span>{{ scope.row.sumNum}}</span>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <div style="text-align:center;margin-top:30px;">
      <el-button @click="back">上一步</el-button>
      <el-button @click="cancle">取消</el-button>
      <el-button @click="next">确定</el-button>
    </div>
  </section>
</template>
<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';

import { Dependencies } from '~/core/decorator';
import { PageService } from '~/utils/page.service';
import { Prop, Emit, Watch } from 'vue-property-decorator';
import { LegalCaseManageService } from '~/services/domain-service/legal-case-manage.service';
import DistributionPattern from "~/components/distribution-common/distribution-pattern.vue";

@Component({
  components: {
    
    DistributionPattern
  },
})
export default class LegalConfirmDistribution extends Vue {
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(LegalCaseManageService)
  private legallyCaseManageServiceTestC: LegalCaseManageService;
  private model: any = {
    distributeCategory: 'TO_COLLECTOR',
    commonFlag: 'YES',
    distributeMode: 'BY_CUSTOMIZE',
    distributeNumber: [],
  };
  private radio: any = '';
  private userDataSet: any[] = [];
  @Prop({ required: true })
  private distributionData: any;
  @Prop({ required: false, type: Boolean })
  private again: boolean;
  @Emit('refreshList')
  private refreshList() { }

  @Watch('model.distributeMode')
  private distributeModeChange(value) {
    this.legallyCaseManageServiceTestC.reviewDistributeCase(this.model).subscribe(
      (data) => {
        this.userDataSet = data.resDistModel;
        this.model.analyseId = data.analyseId;
      }
    );
  }

  @Watch('distributionData', { immediate: true })
  private distributionDataChange(value) {
    if (!value) return;
    this.userDataSet = value.selectedUser;
    this.model.userIds = value.selectedUser.map((v) => v.id);
    this.model.caseIds = value.selectedCase.map((v) => v.id);
    this.legallyCaseManageServiceTestC.reviewDistributeCase(this.model).subscribe(
      (data) => {
        this.userDataSet = data.resDistModel;
      }
    );
  }


  private refresh(distributionData, collectionType) {
    this.userDataSet = distributionData.userData;
    this.model.caseIds = distributionData.caseIds;
    this.model.collectionType = collectionType;
  }
  //取消
  @Emit('close')
  private cancle() {
    //close
  }
  //上一步
  @Emit('back')
  private back() { }
  //重置分配方式
  private reset() {
    this.model.distributeMode = 'BY_CUSTOMIZE';
  }

  //下一步
  private next() {
    this.model.outsourceIds = this.userDataSet.map((v) => v.id)
    this.model.distributeNumber = this.userDataSet.map((v) => parseInt(v.num));
    this.legallyCaseManageServiceTestC.confirmDistributeCase(this.model).subscribe(
      (data) => {
        this.$message.success('分配成功');
        this.cancle();
        this.refreshList();
      }
    );
  }


  /**
   * 输入框最大值
   */
  private inputMax() {
    const max = this.model.caseIds.length;
    return max;
  }

}
</script>
<style lang="less" scoped>
</style>
