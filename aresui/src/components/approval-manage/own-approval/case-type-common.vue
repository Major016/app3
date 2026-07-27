<template>
  <!--我的审批-公共审批-组件 -->
  <section class="component case-approval-common">
    <el-form :model="applyModel" :rules="rules" label-width="90px" ref="form">
      <el-row>
        <el-col :span="8">
          <el-form-item label="类型名称">
            <span>{{ applyModel.name }}</span>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="申请状态" class="status">
            <el-select v-model="applyModel.status" disabled>
              <el-option :key="index" :label="name" :value="code" v-for="{index,name,code} in $dict.getDictData('CommonState')"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="审批状态" class="status">
            <el-select v-model="applyModel.applyStatus" disabled>
              <el-option
                :key="index"
                :label="item.name"
                :value="item.code"
                v-for="(item, index) in $dict.getDictData('ApplyStatus')"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <span class="choise-tag">选择需联动的标签字段</span>
        <el-col :span="24">
          <el-col :span="12">
            <span class="tune-tag">AT调整</span>
            <el-col :span="24">
              <el-form-item label="添加">
                <el-tooltip class="item" effect="dark" :content="applyModel.at" placement="top-start" v-if="applyModel.at && applyModel.at.length !== 0">
                  <el-input v-model.trim="applyModel.at" disabled></el-input>
                </el-tooltip>
                <el-input v-model.trim="applyModel.at" disabled v-else></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="删除">
                <el-tooltip class="item" effect="dark" :content="applyModel.delAt" placement="top-start" v-if="applyModel.delAt && applyModel.delAt.length !== 0">
                  <el-input v-model.trim="applyModel.delAt" disabled></el-input>
                </el-tooltip>
                <el-input v-model.trim="applyModel.delAt" disabled v-else></el-input>
              </el-form-item>
            </el-col>
          </el-col>
          <el-col :span="12">
            <span class="tune-tag">CT调整</span>
            <el-col :span="24">
              <el-form-item label="添加">
                <el-tooltip class="item" effect="dark" :content="applyModel.ct" placement="top-start" v-if="applyModel.ct && applyModel.ct.length !== 0">
                  <el-input v-model.trim="applyModel.ct" disabled></el-input>
                </el-tooltip>
                <el-input v-model.trim="applyModel.ct" disabled v-else></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="删除">
                <el-tooltip class="item" effect="dark" :content="applyModel.delCt" placement="top-start" v-if="applyModel.delCt && applyModel.delCt.length !== 0">
                  <el-input v-model.trim="applyModel.delCt" disabled></el-input>
                </el-tooltip>
                <el-input v-model.trim="applyModel.delCt" disabled v-else></el-input>
              </el-form-item>
            </el-col>
          </el-col>
        </el-col>
      </el-row>
      <el-form-item label="申请人代号" class="applicant">
        <el-input :value="applyModel.agentCode" disabled></el-input>
      </el-form-item>
      <el-form-item label="申请原因">
        <el-input :value="applyModel.note" type="textarea" disabled :maxlength="300" show-word-limit></el-input>
      </el-form-item>
      <el-form-item label="审批意见" prop="approvalOpinion" v-if="rowData.applyStatus==='PENDING'  && rowData.checkUserLinkedList.includes(userId) && type === '审批'">
        <el-input :disabled="applyModel.applyStatus!=='PENDING'" type="textarea" v-model.trim="applyModel.approvalOpinion" clearable :maxlength="300" show-word-limit></el-input>
      </el-form-item>
      <el-form-item label="审批历史">
        <data-box :data="recordHistory" class="data-box-padding">
          <template slot="columns">
            <el-table-column :min-width="$helper.getColumnWidth(3)" label="审批人" prop="approvalRealName" show-overflow-tooltip></el-table-column>
            <el-table-column :formatter="(row) => $filter.dateTimeFormat(row.approvalTime)" :min-width="$helper.getColumnWidth(5)" label="审批时间" prop="approvalTime" show-overflow-tooltip></el-table-column>
            <el-table-column :formatter="(row) => $filter.dictConvert(row.applyStatus,'ApplyStatus')" :min-width="$helper.getColumnWidth(3)" label="审批结果" prop="applyStatus" show-overflow-tooltip></el-table-column>
            <el-table-column :min-width="$helper.getColumnWidth(3)" label="审批意见" prop="approvalOpinion" show-overflow-tooltip></el-table-column>
          </template>
        </data-box>
      </el-form-item>
    </el-form>
    <div class="confirm-button" v-if="applyModel.applyStatus==='PENDING'  && applyModel.checkUserLinkedList.includes(userId) && type === '审批'">
      <el-button @click="commit('REJECT')">拒绝</el-button>
      <el-button @click="commit('PASS')">同意</el-button>
    </div>
    <div class="confirm-button" v-else>
      <el-button @click="close">关闭</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue"
import Component from "vue-class-component"
import { Dependencies } from "~/core/decorator"
import { Emit, Prop, Watch } from "vue-property-decorator"
import { State, Getter, Action, namespace } from "vuex-class"
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service"
import { CustomerGroupManageService } from "~/services//domain-service/customer-group-manage.service"
import { Form } from 'element-ui'

@Component({
  components: {}
})

export default class CaseApprovalCommon extends Vue {
  public $refs: { form: Form }
  @Dependencies(CaseApplyRecordService) private caseApplyRecordService: CaseApplyRecordService
  @Dependencies(CustomerGroupManageService) private customerGroupManageService: CustomerGroupManageService

  @State private userData

  private checked: boolean = false
  private tagList: any = []
  private perDueDate
  private applyModel: any = {
    applyStatus: "PASS",
    approvalOpinion: "",
    id: ""
  }
  private rules: any = {
    applyStatus: [{ required: true, message: "请选择审批状态" }],
    approvalOpinion: [{ required: true, message: "请输入审批意见" }]
  }

  @Prop({ required: true }) private type: string
  @Prop({ required: true }) private rowData: any
  @Prop({ required: true }) private rowName: string
  @Prop({ required: true }) private rowId: string
  @Prop({ required: true }) private recordHistory: any

  @Watch("rowData", { immediate: true }) private idChange(value) {
    this.applyModel = { ...this.rowData }
  }

  private mounted() {
    this.applyModel = { ...this.rowData }
  }

  @Emit("close") private close() {
    this.reset()
  }

  private get userId() {
    return this.userData.id
  }
  
  private reset() {
    this.$refs.form.resetFields()
  }

  private async commit(applyStatus) {
    const result = await this.$refs.form.validate().then(() => true).catch(() => false)
    if (!result) return
    this.applyModel.applyStatus = applyStatus
    this.applyModel.id = this.rowId.split(',')
    this.caseApplyRecordService.dealApply(this.applyModel).subscribe(
      data => {
        this.$message.success("操作成功")
        this.close()
      },
      err => {
        this.applyModel.id = this.rowData.id
        this.close()
      }
    )
  }
  
  private annexCheckClick(row) { // 附件查看
    window.open(row.url, row.fileName)
  }
}
</script>

<style lang="less" scoped>
.tune-tag{
  font-size: 12px;
  margin-left: 28px;
  padding-bottom: 10px;
  display: block;
}
.choise-tag{
  font-size: 12px;
  margin-left: 28px;
  margin-bottom: 16px;
  display: inline-block;
}
.data-box-padding{
  padding: 0 !important;
}
/*deep*/.form-name{
  display: inline-block;
  min-width: 40%;
}
/*deep*/.el-select, /*deep*/.el-input{
  width: 100% !important;
}
/*deep*/.el-select-dropdown{
  width: 100% !important;
}
.month-input{
  width: 50px !important;
  margin-left: 30px;
  margin-right: 10px;
}
</style>
<style lang="less">
/*deep*/.choise-checkbox .el-form-item__label{
  width: 160px !important;
  margin-right: 26px;
}
.component.case-approval-common {
  .data-box > * {
    padding: 0 !important;
  }
}
</style>
