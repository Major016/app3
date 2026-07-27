<!-- 我的审批-私有短信模板审批弹窗 -->
<template>
  <div class="private-template">
    <el-form :model="approvalDetail" label-width="80px" :rules="rules" ref="form">
      <el-row>
        <el-col :span="12">
          <el-form-item label="申请号">
            <el-input v-model="approvalDetail.applyNo" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="审批类型">
            <el-input v-model="approvalDetail.applyCategory" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="申请人">
            <el-input v-model="approvalDetail.applyRealName" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="申请时间">
            <el-input v-model="approvalDetail.applyTime" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="20">
          <el-form-item label="申请内容">
            <el-input
              type="textarea"
              v-model="approvalDetail.applyContent"
              maxlength="500"
              :rows="5"
              show-word-limit
              disabled
            ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="20" v-if="type !== 'see'">
          <el-form-item label="审批意见" prop="approvalOpinion">
            <el-input
              type="textarea"
              v-model="approvalDetail.approvalOpinion"
              maxlength="200"
              :rows="6"
              show-word-limit
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="20">
          <el-form-item label="审批流程：">
            <el-table :data="approvalDetail.applyFlows">
              <el-table-column prop="step" label="序号" width="50px"></el-table-column>
              <el-table-column prop="roleNames" label="审批角色" show-overflow-tooltip></el-table-column>
              <el-table-column prop="operatorRealName" label="操作人"></el-table-column>
              <el-table-column prop="updatedAt" label="操作时间" width="120px"></el-table-column>
              <el-table-column prop="applyStatus" :formatter="row => $filter.dictConvert(row.applyStatus, 'ApplyStatus')" label="审批结果"></el-table-column>
              <el-table-column prop="approvalOpinion" label="审批意见" width="140px" show-overflow-tooltip></el-table-column>
            </el-table>
          </el-form-item>
        </el-col>
      </el-row>
      <div class="confirm-button">
        <el-button v-if="type !== 'see'" @click="commit('REJECT')">拒绝</el-button>
        <el-button v-if="type !== 'see'" @click="commit('PASS')">同意</el-button>
        <el-button v-if="type === 'see'" @click="close" class="cancel-button">取消</el-button>
      </div>
    </el-form>
  </div>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CaseApplyRecordService } from "~/services/domain-service/case-apply-record.service";

@Component({
  components: {
  }
})

export default class WorkorderForm extends Vue {
  @Dependencies(CaseApplyRecordService)
  private caseApplyRecordService: CaseApplyRecordService;

  @Prop() private passData: any
  @Prop({ type: String }) private type
  @Prop({ type: Number }) private step

  private approvalDetail: any = {}
  private rules: any = {
    approvalOpinion: [{ required: true, message: '请输入审批意见' }]
  };

  @Emit("close")
  private close() {}

  private getDetail() {
    this.caseApplyRecordService.applyDetail({ applyNo: this.passData.applyNo })
      .subscribe(res => {
        this.approvalDetail = res ? res : {}
        if (res) {
          if (res.applyContent) {
            const { templateName, templateContent } = res.applyContent
            this.approvalDetail.applyContent = `模板名称：${templateName}\n模板内容：${templateContent}`
          }
          const { applyFlows, applyCategory } = res
          this.approvalDetail.applyFlows = applyFlows.map(el => ({ ...el, roleNames: el.roleNames.join(',') }))
          this.approvalDetail.applyCategory = this.$filter.dictConvert(applyCategory, 'ApplyCategory')
        }
      });
  }

  private commit(applyStatus) {
    const dataForm: any = this.$refs['form'];
    dataForm.validate((val) => {
      if (val) {
        const params = {
          applys: [{
            applyNo: this.passData.applyNo,
            step: this.step
          }],
          applyStatus,
          approvalOpinion: this.approvalDetail.approvalOpinion,
        }
        this.caseApplyRecordService.dealApply(params)
          .subscribe(data => {
            if (data.result === '200') {
              this.$message.success(data.description)
            } else if (data.description) {
              this.$message.error(data.description)
            }
            this.close()
          }, err => console.log(err));
      }
    })
  }

  private reset() {
    (this.$refs['form'] as any).resetFields()
  }
}
</script>

<style lang="less" scoped>
.cancel-button {
  background-color: white !important;
  color: #3582fb !important;
  &:hover {
    background-color: #3582fb !important;
    color: white !important;
  }
}
</style>