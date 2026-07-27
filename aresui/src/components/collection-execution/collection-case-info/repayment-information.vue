<template>
  <!-- 催收执行页-还款信息 -->
  <section class="component repayment-information">
    <!-- 还款信息 -->
    <el-row>
      <el-form>
        <el-col :span="8">
          <el-form-item label="绑定默认扣款卡号：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="代还卡号：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="绑定扣款卡号：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
        <!-- <el-col :span="8">
          <el-form-item label="绑定扣款卡号2：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="绑定扣款卡号3：">
            <span>{{}}</span>
          </el-form-item>
        </el-col> -->
        <!-- <el-col :span="8">
          <el-form-item label="绑定扣款卡号4：">
            <span>{{}}</span>
          </el-form-item>
        </el-col> -->
        <el-col :span="8">
          <el-form-item label="最近一次还款时间：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="最近一次还款金额：">
            <span>{{}}</span>
          </el-form-item>
        </el-col>
      </el-form>
    </el-row>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Prop } from "vue-property-decorator";
import { CASE_CHANNEL, MENU_CHANNEL } from "~/config/enum.config";
import { namespace } from "vuex-class";

const CollectionExecutionModule = namespace("collection-execution");

@Component({
  components: {

  }
})
export default class CaseInfo extends Vue {
  private caseInfo: any = {};
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private caseId: string;

  private activated() {
    this.refreshData();
  }

  private refreshData() {
    
  }
}
</script>

<style lang="less">
.component.repayment-information {
  .el-form-item{
    margin-bottom: 0;
  }
}
</style>
