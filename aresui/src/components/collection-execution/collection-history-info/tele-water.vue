<template>
  <!--执行页-电话簿-电话流水 -->
  <section class="component tel-water">
    <data-form :model="searchModel" @onSearch="refreshData" ref="form">
      <template slot="inputs">
        <el-form-item label="与客户关系" prop="relationship">
          <el-input v-model="searchModel.relationship"></el-input>
          <!-- <el-select placeholder="请选择" v-model="searchModel.relationship">
            <el-option v-for="{index,name,code} in $dict.getDictData('Relationship')" :key="index" :label="name" :value="code">
            </el-option>
          </el-select>-->
        </el-form-item>
        <el-form-item label="姓名" prop="targetName">
          <el-input v-model.trim="searchModel.targetName"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="targetPhone">
          <el-input v-model.trim="searchModel.targetPhone"></el-input>
        </el-form-item>
        <el-form-item label="电话码" prop="phoneStatus">
          <el-select placeholder="请选择" v-model="searchModel.phoneStatus">
            <el-option
              :key="index"
              :label="name"
              :value="code"
              v-for="{ index, name, code } in $dict.getDictData('PhoneStatus')"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box
      :data="dataSet"
      :page="pageService"
      @onPageChange="refreshData"
      ref="data-box"
    >
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="与客户关系"
          prop="relationship"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="姓名"
          prop="targetName"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(4)"
          label="电话"
          prop="targetPhone"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :formatter="
            row => $filter.dictConvert(row.phoneStatus, 'PhoneStatus')
          "
          :min-width="$helper.getColumnWidth(4)"
          label="电话码"
          prop="phoneStatus"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :formatter="row => $filter.dateTimeFormat(row.phoneStatusDate)"
          :min-width="$helper.getColumnWidth(4)"
          label="电话码时间"
          prop="phoneStatusDate"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          :min-width="$helper.getColumnWidth(8)"
          label="电话码备注"
          prop="remark"
          show-overflow-tooltip
        ></el-table-column>
      </template>
    </data-box>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop } from "vue-property-decorator";
import { State, Getter, Action, namespace } from "vuex-class";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { PageService } from "~/utils/page.service";

const CollectionExecutionModule = namespace("collection-execution");

@Component
export default class TelWater extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(PageService)
  private pageService: PageService;
  @CollectionExecutionModule.State private caseId;

  private searchModel: any = {
    caseId: "",
    relationship: "",
    targetName: "",
    targetPhone: "",
    phoneStatus: ""
  };
  private dataSet: any[] = [];
  // 刷新数据
  private refreshData() {
    this.searchModel.caseId = this.caseId;
    this.caseOperatorPageService
      .findCaseTelRecord(this.searchModel, this.pageService)
      .subscribe(data => {
        this.dataSet = data;
      });
  }

  private activated() {
    this.refreshData();
  }
}
</script>

<style scoped lang="less"></style>
