<template>
  <!-- 停催管理 - 停催解除 -->
  <section class="component">
    <el-form :model="model" :rules="rules" ref="stop-collection-remove" label-width="125px">
      <el-row v-if="show">
        <el-col :span="12" v-if="type==='customer'">
          <el-form-item label="客户姓名：">{{model.customerName}}</el-form-item>
        </el-col>
        <el-col :span="12" v-else>
          <el-form-item label="客户姓名：">{{model.contName}}</el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="客户号：">{{model.caseNumber}} </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type==='customer'" :label="titleByTenant+'原因：'">{{model.applyReasonStr}} </el-form-item>
          <el-form-item v-else :label="titleByTenant+'原因：'">{{model.stopReason}} </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type==='customer'" :label="titleByTenant+'到期日：'">{{$filter.dateTimeFormat(model.stopExpireDate, fmt = 'YYYY-MM-DD')}}</el-form-item>
          <el-form-item v-else-if="type==='sms'" :label="titleByTenant+'到期日：'">{{$filter.dateTimeFormat(model.stopSmsDueDate, fmt = 'YYYY-MM-DD')}}</el-form-item>
          <el-form-item v-else :label="titleByTenant+'到期日：'">{{$filter.dateTimeFormat(model.stopPhoneDueDate, fmt = 'YYYY-MM-DD')}}</el-form-item>
        </el-col>
        <el-col :span="12" v-if="type!=='customer'">
          <el-form-item :label="titleByTenant+'电话：'">{{model.contValue}} </el-form-item>
        </el-col>
        <el-col :span="12" v-if="type!=='customer'">
          <el-form-item label="社会关系：">{{model.socialRelation}} </el-form-item>
        </el-col>
      </el-row>

      <el-row>
        <el-form-item label="备注：" prop="remark">
          <el-input type="textarea" v-model.trim="model.remark" :rows="5" :maxlength="500" placeholder="请输入解除原因" show-word-limit></el-input>
        </el-form-item>
      </el-row>
      <div class="operate-buttons">
        <el-button @click="emitClose">取消</el-button>
        <el-button @click="submit">保存</el-button>
      </div>
    </el-form>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CaseOperatorPageService } from "~/services/domain-service/case-operator-page.service";
import { Message } from 'element-ui';
import { State } from "vuex-class";

@Component({
  components: {}
})
export default class StopCollectionRemove extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @State private userData

  @Prop({ type: Array }) private passData: [];
  @Prop({ type: Number, required: true }) private urlid;
  @Prop() private show;
  @Prop() private type; // 停催类型
  @Prop() private titleByTenant = "停催"; // 停催类型
  private arr: any = []
  private arrTwo: any = []
  private model: any = {
    caseNumber: '',
    customerName: '',
    contName: '',
    contValue: '',
    contactId: [],
    stopReason: '',
    applyReason: '',
    applyReasonStr: '',
    socialRelation: '',
    stopExpireDate: '',
    stopSmsDueDate: '',
    remark: '',
  };
  private rules: any = {
    remark: { required: true, message: "请输入解除原因", trigger: "blur" }
  };

  @Emit("refreshData")
  public refreshData() { }
  @Emit("close")
  private emitClose() {
    this.reset()
  }
  @Emit("submitAfter")
  private clearSelection() { }

  private created() {
    this.titleByTenant = this.userData.isMediationTenant ? "停调" : "停催"
  }

  /**
   * 重置
   */
  private reset() {
    const form: any = this.$refs["stop-collection-remove"];
    form.resetFields();
    this.model = {
      caseNumber: '',
      customerName: '',
      contName: '',
      contValue: '',
      contactId: [],
      stopReason: '',
      applyReason: '',
      applyReasonStr: '',
      socialRelation: '',
      stopExpireDate: '',
      stopSmsDueDate: '',
      remark: '',
    };
    this.arr = []
    this.arrTwo = []
  }
  /**
   * 提交审批
   */
  private submit() {
    const form: any = this.$refs["stop-collection-remove"];
    form.validate(valid => {
      if (!valid) return
      switch (this.type) {
        case 'sms':
          const sms = {
            contactId: this.model.contactId.join(','),
            caseNumberList: this.arr.length === 0 ? [this.model.caseNumber] : this.arr,
            applyCategory: 'RELEASE_SMS',
            remark: this.model.remark,
          };
          this.fn(sms)
          break;
        case 'phone':
          const phone = {
            contactId: this.model.contactId.join(','),
            caseNumberList: this.arr.length === 0 ? [this.model.caseNumber] : this.arr,
            applyCategory: 'RELEASE_PHONE',
            remark: this.model.remark,
          };
          this.fn(phone)
          break;

        default:
          const params = {
            caseNumberList: this.arr.length === 0 ? [this.model.caseNumber] : this.arr,
            applyCategory: 'RELEASE_CASE',
            remark: this.model.remark,
            applyReasonList: this.arrTwo.length === 0 ? [this.model.applyReason] : this.arrTwo
          };
          this.fn(params)
          break;
      }
    })
  }
  /**
   * @description: 短信/电话停催接口
   */
  private fn(params) {
    this.caseOperatorPageService.casePauseActive({...params, urlid: this.urlid})
      .subscribe((data) => {
        if (data.result === '200') {
          Message.success(data.description)
          this.refreshData()
          this.emitClose()
          this.clearSelection();
        } else {
          if (data.description) {
            Message.error(data.description);
          }
        }
      })
  }

  /**
   * 弹框打开时初始化页面信息
   */
  private refresh(modifyData) {
    this.reset();
    if (modifyData.length === 1) {
      switch (this.type) {
        case 'sms':
          modifyData.map(v => {
            this.model.contactId.push(v.contId)
            this.model.caseNumber = v.caseNumber
            this.model.contName = v.contName
            this.model.stopReason = v.stopReason
            this.model.stopSmsDueDate = v.stopSmsDueDate
            this.model.contValue = v.contValue
            this.model.socialRelation = v.socialRelation
          })
          break;
        case 'phone':
          modifyData.map(v => {
            this.model.contactId.push(v.contId)
            this.model.caseNumber = v.caseNumber
            this.model.contName = v.contName
            this.model.stopReason = v.stopReason
            this.model.stopPhoneDueDate = v.stopPhoneDueDate
            this.model.contValue = v.contValue
            this.model.socialRelation = v.socialRelation
          })
          break;
        default:
          modifyData.map(v => {
            this.model.contactId.push(v.contId)
            this.model.caseNumber = v.caseNumber
            this.model.customerName = v.customerName
            this.model.applyReason = v.applyReason
            this.model.applyReasonStr = v.applyReasonStr
            this.model.stopExpireDate = v.stopExpireDate
          })
          break;
      }
    } else {
      modifyData.map(v => {
        this.arr.push(v.caseNumber)
        this.arrTwo.push(v.applyReason)
        this.model.contactId.push(v.contId)
      })
    }
  }
}
</script>

<style lang="less" scoped>
.el-textarea {
  width: 85%;
}
</style>
