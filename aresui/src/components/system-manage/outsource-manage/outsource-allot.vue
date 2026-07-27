<!-- 委外分配 -->
<template>
  <section class="page">
    <el-form :model="allotModel" :rules="rules" ref="out-allot" label-width="105px" label-position="left" align="left">
      <h4 style="margin-top: 0;">基本信息</h4>
      <el-row>
        <el-col :span="12">
          <el-form-item label="客户总数：" prop="caseAmount">
            <span>{{caseAmount}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="欠款总金额：" prop="totalUnpaidAmount">
            <span>{{totalUnpaidAmount}}</span>
          </el-form-item>
          <!--<el-form-item label="欠款总金额：" prop="allocatedUnpaidAmount">
            <span>{{allocatedUnpaidAmount}}</span>
          </el-form-item>
          -->
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="批次件均：" prop="totalUnpaidAverage">
            <span>{{(0 === this.caseAmount ||  0 === this.totalUnpaidAmount ? 0 : (this.totalUnpaidAmount/this.caseAmount).toFixed(2)) + ''}}</span>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="批次手别：" prop="handLevel">
            <el-select v-model="allotModel.handLevel" @change="changeHandLevel" clearable>
              <el-option v-for="(item, index) in handLevelList" :key="index" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="委外到期日期：" prop="entrustEndDate">
            <el-date-picker v-model="allotModel.entrustEndDate" :picker-options="$common.datePickDisabledDate(1)" value-format="yyyy-MM-dd" type="date" placeholder="请选择日期"></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="人工标识：" prop="manualFlag">
            <el-input v-model="allotModel.manualFlag" disabled="disabled"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="规避算法：" prop="isPrior">
            <el-radio-group v-model="allotModel.isPrior">
              <el-radio :label="false">不规避</el-radio>
              <el-radio :label="true">规避前手</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
      <h4 style="margin-top: 0;">分案信息</h4>
      <data-box :data="outSourceAllotModels">
        <template slot="buttons">
          <el-radio-group v-model="distributionMode" @change="changeMode">
            <el-radio label="PROPORTION">按比例分配</el-radio>
            <el-radio label="QUANTITY">优先数量分配</el-radio>
          </el-radio-group>
        </template>
        <template slot="append">
          <el-button @click="trial">试算</el-button>
        </template>
        <template slot="columns">
          <el-table-column label="外包公司" prop="companyName" show-overflow-tooltip>
            <template slot-scope="scope">
              <el-input v-if="scope.$index === outSourceAllotModels.length - 1" @focus="focusIpt"></el-input>
              <span v-else>{{scope.row.companyName}}</span>
            </template>
          </el-table-column>
          <el-table-column label="组织机构" prop="companyName" show-overflow-tooltip>
            <template slot-scope="scope">
              <!-- {{outSourceAllotModels.length}} -->
              <el-select v-model="outSourceAllotModels[scope.$index].deptId" clearable>
                <el-option v-for="(item, index) in outSourceAllotModels[scope.$index].departments" :key="index" :label="item.deptName" :value="item.id"></el-option>
              </el-select>
            </template>
          </el-table-column>
          <el-table-column :label="distributionMode === 'PROPORTION' ? '计划分配比例' : '计划分配数量'" prop="planProportion" show-overflow-tooltip width="100">
            <template slot-scope="scope">
              <el-input-number v-show="distributionMode === 'QUANTITY'" v-model="scope.row.needToAllot" :controls="false" size="mini" style="width: 60px; margin: 5px 5px 5px 0;"></el-input-number>
              <el-input-number v-show="distributionMode === 'PROPORTION'" v-model="scope.row.planProportion" :controls="false" size="mini" style="width: 60px; margin: 5px 5px 5px 0;"></el-input-number>
              <span v-show="distributionMode === 'PROPORTION'">%</span>
            </template>
          </el-table-column>
          <el-table-column label="试算分配结果">
            <el-table-column label="分配比例" prop="allocatedProportion" show-overflow-tooltip></el-table-column>
            <el-table-column label="分配数量" prop="allocatedCount" show-overflow-tooltip></el-table-column>
            <!-- <el-table-column label="分配金额" prop="allocatedAmount" show-overflow-tooltip></el-table-column> -->
            <el-table-column label="分配金额" prop="allocatedUnpaidAmount" show-overflow-tooltip></el-table-column>
            <el-table-column label="件均金额" prop="allocatedUnpaidAverage" show-overflow-tooltip :formatter="formatter.allocatedUnpaidAverage"></el-table-column>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="text" @click="delRow(scope.$index)" v-show="scope.$index !== outSourceAllotModels.length - 1">删除</el-button>
            </template>
          </el-table-column>
        </template>
      </data-box>
    </el-form>
    <div class="confirm-button">
      <el-button @click="closeDialog" class="bgf">取 消</el-button>
      <el-button @click="submit" :loading="loading" :disabled="isDisabledSubmit">确 定</el-button>
    </div>

    <el-dialog title="外包公司选择" :center="true" :visible.sync="companySelectFlag" @close="closeCompany" width="700px"
      :close-on-click-modal="false" :close-on-press-escape="false" append-to-body>
      <data-form :model="companyModel" @onSearch="refreshData" :page="pageService">
        <template slot="inputs">
          <el-form-item label="公司名称：" prop="companyName">
            <el-input v-model="companyModel.companyName"></el-input>
          </el-form-item>
          <el-form-item label="公司代码：" prop="companyCode">
            <el-input v-model="companyModel.companyCode"></el-input>
          </el-form-item>
        </template>
      </data-form>
      <data-box :data="companyList" rowKey="id" :selectionList.sync="selectionList" @onPageChange="refreshData" :page="pageService" hiddenIndex>
        <template slot="columns">
          <el-table-column label="公司名称" prop="companyName"></el-table-column>
          <el-table-column label="公司代码" prop="companyCode"></el-table-column>
          <el-table-column label="开始作业日期" prop="startWork"></el-table-column>
        </template>
      </data-box>
      <div class="confirm-button">
      <el-button @click="closeCompany" class="bgf" size="small">取 消</el-button>
      <el-button @click="submitComapny" size="small">确 定</el-button>
    </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { Emit, Prop } from "vue-property-decorator";
import { State, Mutation, Getter, namespace } from "vuex-class";
import { SoftphoneService } from '~/services/common-service/softphone.service';
import { PageService } from "~/utils/page.service";
import { OutsourceCompanyService } from "~/services/outsource-service/outsource-company.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { OutsourceCaseService } from "~/services/outsource-service/outsource-case.service";

@Component({
  components: {}
})
export default class OutsourceAllot extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(OutsourceCompanyService) private outsourceCompanyService: OutsourceCompanyService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(OutsourceCaseService) private outsourceCaseService: OutsourceCaseService;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;

  @Prop() private caseAmount;
  @Prop() private totalUnpaidAmount;
  @Prop() private caseNumbers;
  @Prop() private isFullData;
  @Prop() private poolModel;

  private allotModel: any = {
    handLevel: "",
    manualFlag: "",
    entrustEndDate: "",
    isPrior: true
  };
  private rules = {
    handLevel: [
      { required: true, message: "请选择批次手别", trigger: "change" }
    ],
    manualFlag: [
      { required: true, message: "请输入人工标识", trigger: "change" },
      // { validator: this.$validator.numAndZh, trigger: "blur" }
    ],
    entrustEndDate: [
      { required: true, message: "请选择委外到期日期", trigger: "change" }
    ],
    isPrior: [
      { required: true, message: "请选择规避算法", trigger: "change" }
    ],
  };
  private formatter = {
    allocatedUnpaidAverage (item) {
      let val = '0';
      // console.log(item)
      if (item.allocatedUnpaidAmount && item.allocatedCount) {
        val = (item.allocatedUnpaidAmount / item.allocatedCount).toFixed(2) + '';
      }
      return val
    }
  }
  private handLevelList = [];
  private outSourceAllotModels: any = [];
  private distributionMode = "PROPORTION";
  private companySelectFlag = false;
  private companyModel: any = {
    companyName: "",
    companyCode: ""
  };
  private companyList: any = [];
  private selectionList = [];
  private isDisabledSubmit = true;
  private totalUnpaidAverage = 0;
  private loading = false;
  @Emit("close") private closeDialog() {
    const form: any = this.$refs["out-allot"];
    form.resetFields();
    this.outSourceAllotModels = [];
    this.distributionMode = "PROPORTION";
    this.isDisabledSubmit = true;
  }

  private async created() {
    await this.getConstant();
    this.setManualFlag()
  }

  private setManualFlag() {
    if (this.allotModel.handLevel) {
      const dateValue = this.$common.getDateAddZero()
      const handName: any = this.handLevelList.filter((item: any) => {
        return item && item.paramCode === this.allotModel.handLevel
      })

      this.allotModel.manualFlag = `${dateValue[0]}${dateValue[1]}${dateValue[2]}_${handName[0]?.paramName}`;
    }
  }

  private async getConstant() {
    this.constantConfigService.queryConstant({ parentParamCode: "collectionHand", paramStatus: 1 }).subscribe(res => {
      this.handLevelList = Array.isArray(res.content) ? res.content : [];
    })
  }

  private refreshData() {
    const codes = this.outSourceAllotModels.map(item => item.companyCode);
    codes.pop();
    this.outsourceCaseService.sourceCompanies({ codes: codes.join(","), handLevel: this.allotModel.handLevel, ...this.companyModel }, this.pageService).subscribe(res => {
      this.companyList = Array.isArray(res) ? res : [];
    })
  }

  private changeHandLevel(val) {
    if (val) {
      this.setManualFlag()
      this.outsourceCaseService.sourceCompanies({ handLevel: val, page: 0, size: 1000 }).subscribe(res => {
        if (Array.isArray(res.content)) {
          res.content.forEach(item => {
            item.needToAllot = undefined;
          })
          this.outSourceAllotModels = res.content;
          this.outSourceAllotModels.push({});
        }
      })
    } else {
      this.outSourceAllotModels = [];
    }
  }

  private trial() {
    const flag = this.validTable();
    if (!flag) return;
    const modes = JSON.parse(JSON.stringify(this.outSourceAllotModels));
    modes.pop();
    modes.map(item => item.companyId = item.id);
    let params: any = {
      ...this.allotModel,
      outSourceAllotModels: modes,
      caseNumbers: this.caseNumbers,
      distributionMode: this.distributionMode,
      isFullData: this.isFullData,

    };
    if (this.isFullData) {
      const overdueStatus = Array.isArray(this.poolModel.overdueStatus) ? this.poolModel.overdueStatus.join(",") : '';
      params = { ...this.poolModel, ...params, overdueStatus };
      const { caseNumberList, uidList } = this.poolModel;
      if (caseNumberList?.length) {
        params.caseNumber = caseNumberList.join(',');
        delete params.caseNumberList;
      }
      if (uidList?.length) {
        params.uid = uidList.join(',');
        delete params.uidList;
      }
    }

    this.outsourceCaseService.outSourceAllot(params).subscribe(res => {
      const arr: any = [];
      this.outSourceAllotModels.forEach((item, idx) => {
        if (item.companyCode && Array.isArray(res.outSourceAllotModels)) {
          const index = res.outSourceAllotModels.findIndex(subItem => item.companyCode === subItem.companyCode);
          if (index !== -1) {
            arr.push({ ...item, ...res.outSourceAllotModels[index]});
          }
        }
      });
      // arr.forEach( iua => {
      //     iua.allocatedUnpaidAverage = !iua.allocatedCount || !iua.allocatedCount === "" || !iua.allocatedUnpaidAmount || iua.allocatedUnpaidAmount === "" ?  "" : (iua.allocatedUnpaidAmount / iua.allocatedCount).toFixed(2);
      //   }
      // )
      arr.push({});
      this.outSourceAllotModels = arr;
      this.isDisabledSubmit = false;
    })
  }

  private changeMode() {
    const arr = JSON.parse(JSON.stringify(this.outSourceAllotModels));
    arr.forEach(item => {
      item.planProportion = undefined;
      item.needToAllot = undefined;
      item.allocatedProportion = "";
      item.allocatedCount = "";
      item.allocatedAmount = "";
      item.allocatedUnpaidAmount = "";
      item.allocatedUnpaidAverage = "";
      item.companyId = "";
    })
    this.isDisabledSubmit = true;
  }

  private focusIpt() {
    this.companySelectFlag = true;
    this.refreshData();
  }

  private delRow(index) {
    this.outSourceAllotModels.splice(index, 1);
  }

  private validTable() {
    const arr = JSON.parse(JSON.stringify(this.outSourceAllotModels));
    arr.pop();
    let flag;
    let flagNum;
    let flagDepartments;
    if (this.distributionMode === "PROPORTION") {
      flag = arr.every(item => item.planProportion);
      flagDepartments = arr.every(item => item.deptId);
      flagNum = arr.every(item => /(^[1-9]\d*$)/.test(item.planProportion));
    } else if (this.distributionMode === "QUANTITY") {
      flag = arr.every(item => item.needToAllot);
      flagNum = arr.every(item => /(^[1-9]\d*$)/.test(item.needToAllot));
    }
    if (this.distributionMode === "PROPORTION" && !flagDepartments) {
      this.$message("请选择组织机构");
      return false;
    } else if (this.distributionMode === "PROPORTION" && !flag) {
      this.$message("请输入计划分配比例");
      return false;
    } else if (this.distributionMode === "QUANTITY" && !flag) {
      this.$message("请输入计划分配数量");
      return false;
    }
    if (!flagNum) {
      this.$message("请输入正整数");
      return false;
    }
    const planProportionSum = arr.map(item => item.planProportion).reduce((prev, curr) => {
      return prev + curr;
    }, 0);
    const allotNumber = arr.map(item => item.needToAllot).reduce((prev, curr) => {
      return prev + curr;
    }, 0);
    if (this.distributionMode === "PROPORTION" && planProportionSum !== 100) {
      this.$message("分案比例相加等于100%");
      return false;
    } else if (this.distributionMode === "QUANTITY" && allotNumber !== this.caseAmount) {
      this.$message("分案数量相加需等于本次待分案数量");
      return false;
    }
    return true;
  }

  private submit() {
    const form: any = this.$refs["out-allot"];
    form.validate(valid => {
      if (valid && this.validTable()) {
        this.loading = true;
        const arr = JSON.parse(JSON.stringify(this.outSourceAllotModels));
        arr.pop();
        const params: any = {
          caseNumbers: this.caseNumbers,
          ...this.allotModel,
          distributionMode: this.distributionMode,
          outSourceAllotModels: arr,
          isFullData: this.isFullData
        };
        this.outsourceCaseService.outSourceAllotConfirm(params).subscribe(res => {
          this.closeDialog();
          this.$emit("success");
          this.loading = false;
        }, (e) => {
          this.loading = false
          window.$logReport(`委外分配出错了, ${e ? JSON.stringify(e) : ''}`);
          this.$message(`委外分配出错了, ${e ? JSON.stringify(e) : ''}`);
        });
      }
    })
  }

  private closeCompany() {
    this.selectionList = [];
    this.companyModel = {
      companyName: "",
      companyCode: ""
    };
    this.companySelectFlag = false;
  }

  private submitComapny() {
    if (this.selectionList.length === 0) {
      this.$message("请选择外包公司");
      return;
    }
    this.outSourceAllotModels.pop();
    this.outSourceAllotModels = this.outSourceAllotModels.concat(this.selectionList);
    this.outSourceAllotModels.push({});
    this.closeCompany();
  }
}
</script>

<style lang="less" scoped>
</style>
