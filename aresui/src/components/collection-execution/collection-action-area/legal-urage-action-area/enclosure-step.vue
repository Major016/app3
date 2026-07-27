<template>
  <section class="component enclosure-step">
    <el-form v-if="isShow" :model="formData" ref="enclosure-step-form" label-width="100px">
      <el-form-item label="附件名称" prop="name">
        <file-upload :fileList.sync="fileList" :showFileList="true" :AllowExtension="['avi','mp4','wmv','jpeg','jpg','png']" :buttonName="'选择文件'" @onUploadRemove="onUploadRemove">
        </file-upload>
      </el-form-item>
      <el-form-item label="附件备注：" prop="fileRemark">
        <el-input type="textarea" v-model="formData.fileRemark" maxlength="200" show-word-limit></el-input>
      </el-form-item>
    </el-form>
    <div class="text-center">
      <el-button @click="previousStepEmit">上一步</el-button>
      <el-button v-if="isShow" @click="deleteFiles">取消</el-button>
      <el-button v-if="isShow" @click="submit" :loading="submitLoading">上传</el-button>
    </div>
    <data-box :data="dataSet" :height="200" class="annex-info-data-box">
      <template slot="columns">
        <el-table-column prop="fileName" label="附件名称" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="fileRemark" label="附件备注" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" :formatter="(row) => $filter.dateTimeFormat(row.createTime)" :min-width="$helper.getColumnWidth(5)">
        </el-table-column>
        <el-table-column prop="operatorRealName" label="上传人" :min-width="$helper.getColumnWidth(4)">
        </el-table-column>
        <el-table-column label="操作" :min-width="$helper.getOperateWidth(2)">
          <template slot-scope="scope">
            <el-button type="text">
              <el-image 
                style="width:50px;height:50px;margin-top:10px"
                :src="scope.row.fileUrl" 
                placeholder="预览"
                :preview-src-list="srcList">
              </el-image>
            </el-button>
            <el-button type="text" @click="$common.downloadFile(scope.row.fileUrl,scope.row.fileName)" class="btn">下载</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

  </section>
</template>
<script lang="ts">
import Vue from 'vue'
import Component from 'vue-class-component'
import DataBox from '~/components/common/data-box.vue'
import FileUpload from '~/components/common/file-upload.vue'
import { Prop, Emit } from "vue-property-decorator";
import { Dependencies } from '~/core/decorator';
import { CaseOperatorPageService } from '~/services/domain-service/case-operator-page.service.ts';
import { FileUploadService } from "~/services/file-service/file-upload.service"
import { State, Action, Getter, namespace } from "vuex-class";
import { MENU_CHANNEL } from "~/config/enum.config";
const CollectionExecutionModule = namespace('collection-execution');
@Component({
  components: {
    DataBox,
    FileUpload
  }
})

export default class EnclosureStep extends Vue {
  @Dependencies(CaseOperatorPageService)
  private caseOperatorPageService: CaseOperatorPageService;
  @Dependencies(FileUploadService)
  private fileUploadService: FileUploadService;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @CollectionExecutionModule.State private otherData;
  @Prop({ type: String, required: false })
  private id;

  @Prop({ type: String })
  private operatorId;

  @State private userData

  private fileList: any = []
  private formData: any = {
    legalStatus: "ENCLOSURE",
    fileRemark: "",
    id: "",
    fileIds: []
  }
  private dataSet: any = []
  private submitLoading: boolean = false
  private srcList: string[] = []
  private get isShow() {
    const arr = [MENU_CHANNEL.Legal_personal, MENU_CHANNEL.Legal_team, MENU_CHANNEL.Assist_legal]
    if (arr.find(v => this.menuChannel === v)) {
      // 添加催记显示保存按钮 或编辑催记 与该登录用户一致显示
      if (!this.operatorId || this.operatorId === this.userData.id) return true
      else return false
    }
    return false
  }
  @Emit('previousStep')
  private previousStepEmit() { }

  @Emit('emitSuccess')
  private emitSuccess() {
    if (this.id) {
      this.showLegalInfoById(this.id);
    } else {
      // this.showLegalInfo();
    }
  }
  private onClickDowload(row) { }

  private mounted() {
    if (this.id) {
      this.showLegalInfoById(this.id);
    } else {
      // this.showLegalInfo();
    }
  }
  private showLegalInfo() {
    //查询上一条催记是否结案，回显数据
    this.caseOperatorPageService
      .queryUnClossCaseLegalRecord(this.caseId)
      .subscribe(
        (data) => {
          if (data) {
            this.dataSet = data.legalFiles
            this.formData.id = data.id;
            this.dataSet.forEach(item =>{
              this.srcList.push(item.fileUrl)
            })
          }
        },
        (err) => {

        },
      );
  }
  private showLegalInfoById(val) {
    this.caseOperatorPageService
      .queryCaseLegalRecordById(val)
      .subscribe(
        (data) => {
          if (data) {
            this.formData.id = data.id;
            this.formData.fileRemark = data.fileRemark;
            this.dataSet = data.legalFiles
            this.dataSet.forEach(item =>{
              this.srcList.push(item.fileUrl)
            })
          }
        },
        (err) => {

        },
      );
  }
  private submit() {
    this.fileList.forEach(element => {
      if (element.response) {
        const file: any = {}
        if (this.formData.id) {
          file.legalId = this.formData.id;
        }
        file.fileId = element.response.id;
        file.fileName = element.response.originalName;
        file.fileRemark = this.formData.fileRemark;
        file.fileUrl = element.response.url;
        this.formData.fileIds.push(file);
      }
    });
    if (this.menuChannel === MENU_CHANNEL.Assist_legal) {
      this.formData.assistId = this.otherData.assistId;
    }
    if (this.formData.fileIds.length > 0) {
      this.formData.caseId = this.caseId;
      this.caseOperatorPageService
        .addCaseLegalRecord(this.formData)
        .subscribe(
          (data) => {
            const form: any = this.$refs["enclosure-step-form"];
            form.resetFields();
            this.formData.id = "";
            this.emitSuccess();
            this.fileList = []
            this.$message.success('法催催记附件已添加成功，如需修改请在法务详情中进行修改');
          },
          (err) => {
            this.submitLoading = false;
          },
        );
    }
  }

  private onUploadRemove(file, fileList) {
    this.fileList = fileList
  }
  private deleteFiles() {
    this.fileList = []
    this.formData.fileIds = []
  }
}

</script>