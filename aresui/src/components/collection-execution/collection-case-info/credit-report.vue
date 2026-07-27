<template>
  <!-- 催收执行页-案件信息模块-征信报告 -->
  <section class="component credit-report">
    <el-collapse accordion style="width:98%;" v-model="activeName">
      <el-collapse-item name="1" title="个人身份信息">
        <div>个人身份信息</div>
      </el-collapse-item>
      <el-collapse-item name="2" title="联系人信息">
        <div>联系人信息</div>
      </el-collapse-item>
      <el-collapse-item name="3" title="居住信息">
        <div>居住信息</div>
      </el-collapse-item>
      <el-collapse-item name="4" title="职业信息">
        <div>职业信息</div>
      </el-collapse-item>
      <el-collapse-item name="5" title="信用卡汇总信息">
        <div>信用卡汇总信息</div>
      </el-collapse-item>
      <el-collapse-item name="6" title="贷款汇总信息">
        <div>贷款汇总信息</div>
      </el-collapse-item>
      <el-collapse-item name="7" title="信用卡明细信息">
        <div>信用卡明细信息</div>
      </el-collapse-item>
      <el-collapse-item name="8" title="信用卡最近24个月每个月的还款">
        <div>信用卡最近24个月每个月的还款</div>
      </el-collapse-item>
      <el-collapse-item name="9" title="贷款明细信息">
        <div>贷款明细信息</div>
      </el-collapse-item>
      <el-collapse-item name="10" title="贷款最近24个月每个月的还款状态记录">
        <div>贷款最近24个月每个月的还款状态记录</div>
      </el-collapse-item>
      <el-collapse-item name="11" title="个人住房公积金信息">
        <div>个人住房公积金信息</div>
      </el-collapse-item>
      <el-collapse-item name="12" title="查询记录">
        <div>查询记录</div>
      </el-collapse-item>
      <el-collapse-item name="13" title="逾期记录明细">
        <div>逾期记录明细</div>
      </el-collapse-item>
      <el-collapse-item name="14" title="最近24个月缴交记录">
        <div>最近24个月缴交记录</div>
      </el-collapse-item>
    </el-collapse>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop } from "vue-property-decorator";
import { CASE_CHANNEL } from "~/config/enum.config";

@Component({
  components: {}
})
export default class CreditReport extends Vue {
  private activeName: string = "1";
}
</script>

<style lang="less" scoped>
.page.credit-report {
  max-height: 400px;
  overflow-y: auto;
  padding-left: 20px;
}
</style>
