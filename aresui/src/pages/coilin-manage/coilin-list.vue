<!-- 呼入处理-进线列表 -->
<template>
  <section class="page" data-area-id="164">
    <data-form
      :model="settleCaseModel"
      @onSearch="refreshData('1')"
      @handleResetForm="handleResetForm"
      :page="pageService"
      :traceValues="searchFormTraceValues"
    >
      <template slot="inputs">
        <el-form-item label="客户号：" prop="caseNumber">
          <el-input v-model.trim="settleCaseModel.caseNumber"></el-input>
        </el-form-item>
        <el-form-item label="uid：" prop="uid">
          <el-input v-model.trim="settleCaseModel.uid"></el-input>
        </el-form-item>
        <el-form-item label="订单号：" prop="orderNo">
          <el-input v-model.trim="settleCaseModel.orderNo"></el-input>
        </el-form-item>
        <el-form-item label="客户姓名：" prop="customerName">
          <el-input v-model.trim="settleCaseModel.customerName"></el-input>
        </el-form-item>
        <el-form-item label="身份证：" prop="idNo">
          <el-input v-model.trim="settleCaseModel.idNo"></el-input>
        </el-form-item>
        <el-form-item label="进线号码：" prop="number">
          <el-input v-model.trim="settleCaseModel.number"></el-input>
        </el-form-item>
        <el-form-item label="进线时间：" prop="leaveDueDate">
          <el-date-picker
            type="daterange"
            :editable="false"
            v-model="settleCaseModel.leaveDueDate"
            placeholder="选择日期时间"
            :clearable="false"
            :picker-options="pickerOptions"
            @blur="onLeaveDueDateBlur"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="场景：" prop="sceneCode">
          <el-select v-model="settleCaseModel.sceneCode" clearable>
            <el-option
              v-for="item in sceneList"
              :key="item.paramCode"
              :label="item.paramName"
              :value="item.paramCode"
            ></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <template>
      <el-tabs
        type="border-card"
        v-model="activeName"
        class="eltab"
        @tab-click="changeTab"
      >
        <el-tab-pane label="已处理" name="processed" data-area-id="167">
          <coilin-list-process
            v-if="activeName === 'processed'"
            :activeName="activeName"
            ref="coilin-list-processed"
            :settleCaseModel="settleCaseModel"
            :traceValues="typeTraceValues"
            :isFirstLoad="isFirstLoad"
          />
        </el-tab-pane>
        <el-tab-pane label="未处理" name="untreated" data-area-id="173">
          <coilin-list-process
            v-if="activeName === 'untreated'"
            :activeName="activeName"
            ref="coilin-list-untreated"
            :settleCaseModel="settleCaseModel"
            :traceValues="typeTraceValues"
            :isFirstLoad="isFirstLoad"
          />
        </el-tab-pane>
      </el-tabs>
    </template>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { RoleService } from "~/services/management-service/role.service";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCaseManageService } from "~/services/domain-service/tel-case-manage.service";
import { SortService } from "~/utils/sort.service";
import CoilinListProcess from "./coilin-list-process.vue";
import { namespace, State } from "vuex-class";

const SoftphoneMutations = namespace("softphone");
let timeValue: any = "";

// @Auth(205)
@Layout("workspace")
@Component({
  components: {
    CoilinListProcess
  }
})
export default class SettleCasePool extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCaseManageService)
  private telCaseManageService: TelCaseManageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(RoleService) private roleService: RoleService;

  @State private telCodeList;
  @SoftphoneMutations.Mutation private setIsReadonly;

  private settleCaseModel: any = {
    caseNumber: "",
    uid: "",
    orderNo: "",
    customerName: "",
    idNo: "",
    number: "",
    callTimeStart: "",
    callTimeEnd: "",
    sceneCode: "",
    leaveDueDate: [new Date(), new Date()]
  };
  private activeName = "processed";
  private searchFormTraceValues = { search: 165, reset: 166 };
  private sceneList = [];
  private defaultSceneCode: any = "";
  private isFirstLoad: boolean = true;

  private pickerOptions: any = {
    disabledDate: time => {
      const beginDateVal = timeValue || "";
      if (beginDateVal) {
        // 如果已经选择了开始日期，则限制结束日期的选择范围
        const sevenDaysAfterBegin =
          new Date(beginDateVal).getTime() + 3600 * 1000 * 24 * 6;
        const sevenDaysBeforeBegin =
          new Date(beginDateVal).getTime() - 3600 * 1000 * 24 * 6;
        return (
          time.getTime() < sevenDaysBeforeBegin ||
          time.getTime() > sevenDaysAfterBegin
        );
      } else {
        // 如果没有选择开始日期，则不限制
        return false;
      }
    },
    onPick: ({ maxDate, minDate }) => {
      this.$nextTick(() => {
        timeValue = maxDate ? "" : new Date(minDate);
      });
    }
  };

  get typeTraceValues() {
    const _values = {
      processed: {
        areaId: 167,
        enter: 168,
        dial: 169,
        dial1: 170,
        dial2: 171,
        hangup: 172
      },
      untreated: {
        areaId: 173,
        enter: 174,
        dial: 175,
        dial1: 176,
        dial2: 177,
        hangup: 178
      }
    };
    return _values[this.activeName];
  }
  private onLeaveDueDateBlur() {
    timeValue = "";
  }

  private refreshData(page) {
    if (this.activeName === "untreated") {
      const evl: any = this.$refs["coilin-list-untreated"];
      if (evl && typeof evl.refreshData === "function") {
        evl.refreshData(page);
      }
    } else {
      const evl: any = this.$refs["coilin-list-processed"];
      if (evl && typeof evl.refreshData === "function") {
        evl.refreshData(page);
      }
    }
  }

  /**
   * 需要手动重置的表单项
   */
  private handleResetForm() {
    this.settleCaseModel.sceneCode = this.defaultSceneCode || "";
  }

  private mounted() {
    this.getIncomingSource();
  }

  private getIncomingSource() {
    this.roleService
      .getConstantconfigQuery({
        parentParamCode: "ibRouteCode"
      })
      .subscribe(res => {
        if (Array.isArray(res.content) && res.content.length > 0) {
          this.sceneList = res.content;
          this.getUserScene();
        }
      });
  }

  private getUserScene() {
    this.roleService.getUserScene({}).subscribe(res => {
      const index = this.sceneList.findIndex(
        (scene: any) => scene?.paramCode === res
      );
      if (index > -1) {
        this.settleCaseModel.sceneCode = res;
        this.defaultSceneCode = res;
      }
      this.$nextTick(() => {
        const evl: any = this.$refs["coilin-list-processed"];
        if (evl && typeof evl.refreshData === "function") {
          evl.refreshData();
        }
        this.isFirstLoad = false;
      });
    });
  }

  private changeTab = (tab, event) => {
    console.log(tab, event);
    this.settleCaseModel.leaveDueDate = [new Date(), new Date()];
  };
}
</script>

<style lang="less" scoped>
.eltab {
  margin: 10px 0 0 20px;
}
</style>
