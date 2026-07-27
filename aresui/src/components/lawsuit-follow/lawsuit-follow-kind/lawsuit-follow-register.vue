<template>
  <section class="component lwasuit-follow-normal">
    <el-form label-width="90px" :model="model" :rules="rules" ref="form">
      <el-row>
        <el-col :span="12">
          <el-form-item label="法院" prop="lawsuit">
            <el-input v-model="model.lawsuit" :disabled="isView"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="立案时间" prop="createCaseTime">
            <el-date-picker v-model="model.createCaseTime" type="datetime" placeholder="选择日期时间" clearable :disabled="isView">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="诉讼案件号" prop="lawerCaseNumber">
            <el-input v-model="model.lawerCaseNumber" :disabled="isView"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="诉讼立案标的" prop="lawsuitRecord">
            <el-input v-model="model.lawsuitRecord" :disabled="isView"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="办理公告" prop="isNotice">
            <el-radio-group v-model="model.isNotice" :disabled="isView">
              <el-radio v-for="{index,name,code} in $dict.getDictData('CommonFlag')" :key="index" :label="code" @change="($event) => model.noticeTime = $event === 'NO'? '' : model.noticeTime">{{name}}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="办理公告时间" prop="noticeTime" :rules="model.isNotice === 'YES' ? { required: true, message: '请输入办理公告时间', trigger: 'blur' } : {}">
            <el-date-picker v-model="model.noticeTime" type="datetime" placeholder="选择日期时间" clearable :disabled="model.isNotice === 'NO' || !model.isNotice || isView">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="诉讼保全" prop="isLawerProtect">
            <el-radio-group v-model="model.isLawerProtect" :disabled="isView">
              <el-radio v-for="{index,name,code} in $dict.getDictData('CommonFlag')" :key="index" :label="code">{{name}}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="保全财产信息" prop="protectDetail" :rules="model.isLawerProtect === 'YES' ? { required: true, message: '请输入保全财产信息', trigger: 'blur' } : {}">
            <el-input v-model="model.protectDetail" :disabled="model.isLawerProtect === 'NO' || isView"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="更新人" prop="updateRealName">
            <el-input v-model="model.updateRealName" disabled></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="跟进人" prop="operatorRealName">
            <el-input v-model="model.operatorRealName" disabled></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注" prop="recordRemark">
        <el-input type="textarea" v-model="model.recordRemark" :maxlength="500" :disabled="isView" show-word-limit></el-input>
      </el-form-item>
      <el-form-item label="附件" prop="fileIds">
        <file-upload v-model="model.fileIds" :fileList.sync="fileList" :disabled="isView"></file-upload>
      </el-form-item>
    </el-form>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State } from "vuex-class";
import { Emit, Prop, Watch } from "vue-property-decorator";
import FileUpload from "~/components/common/file-upload.vue";
import { FileUploadService } from "~/services/file-service/file-upload.service";

@Component({
  components: {
    FileUpload
  }
})
export default class LawsuitFollowRegister extends Vue {
  @Dependencies(FileUploadService)
  private fileUploadService: FileUploadService
  @Prop({default: false})
  private isView
  @Prop()
  private follower
  @State
  private userData

  private fileList: any[] = []

  private initModel: any = {
    lawsuit: '',
    judge: '',
    createCaseTime: '',
    lawerCaseNumber: '',
    lawsuitRecord: '',
    isNotice: 'NO',
    noticeTime: '',
    isLawerProtect: 'NO',
    protectDetail: '',
    updateRealName: '',
    operatorRealName: '',
    recordRemark: '',
  }

  private model: any = {...this.initModel}

  private rules: any = {
    lawsuit: [{ required: true, message: "请输入法院", trigger: "blur" }],
    createCaseTime: [{ required: true, message: "请输入立案时间", trigger: "blur" }],
    lawerCaseNumber: [{ required: true, message: "请输入诉讼案件号", trigger: "blur" }],
    lawsuitRecord: [{ required: true, message: "请输入诉讼立案标的", trigger: "blur" }],
    isNotice: [{ required: true, message: "请选择是否办理公告", trigger: "blur" }],
    isLawerProtect: [{ required: true, message: "请选择是否诉讼保全", trigger: "blur" }],
    recordRemark: [{ required: true, message: "请输入备注", trigger: "blur" }],
  }

  public revertData(data){
    this.model.lawsuit = data.lawsuit
    this.model.judge = data.judge
    this.model.createCaseTime = data.createCaseTime
    this.model.lawerCaseNumber = data.lawerCaseNumber
    this.model.lawsuitRecord = data.lawsuitRecord
    this.model.isNotice = data.isNotice
    this.model.noticeTime = data.noticeTime
    this.model.isLawerProtect = data.isLawerProtect
    this.model.protectDetail = data.protectDetail
    this.model.updateRealName = this.userData.realName
    this.model.recordRemark = data.recordRemark
    this.model.operatorRealName = this.follower
    this.callbackFileList(data.recordFileIds)
  }

  
   public reset(){
    const form: any = this.$refs['form']
    form.resetFields()
    this.fileList = []
    this.model.operatorRealName = this.follower
    this.model.updateRealName = this.userData.realName
  }


  private async getData() {
    const form: any = this.$refs['form']
    const result =  await form.validate().then(resolve => {
      const tepmFileIds = this.fileList.length === 0 ? "" : this.fileList.map(v => v.response.id).join(",")
      return {...this.model, recordFileIds: tepmFileIds}
    }).catch(rejected => {
      return false
    })
    return result
  }

  private callbackFileList(fileIds: string) {
    if (!fileIds) return 
    this.fileUploadService.getAllUploadFileByIds(fileIds).subscribe(
      data => {
        if (!data || data.length === 0) return
        this.fileList = data.map(v => {
          return {name: v.originalName, response: {id: v.id}}
        })
      }
    )
  }

}
</script>

<style lang="less" scoped>
</style>