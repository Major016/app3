<!-- 案件导入弹窗 -->
<template>
  <section class="page case-import">
    <el-form
      :model="caseImportModel"
      label-width="120px"
      :rules="rules"
      ref="import-form"
    >
      <el-form-item label="所属租户：">
        <el-input v-model="tenantName" disabled></el-input>
      </el-form-item>
      <el-form-item label="计划出催日期：" prop="outDate">
        <el-date-picker
          type="date"
          :editable="false"
          v-model="caseImportModel.outDate"
          placeholder="选择日期"
          clearable
          value-format="yyyy-MM-dd"
          :picker-options="expireTimeOPtion"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="文件模式：" prop="fileType">
        <el-select v-model="caseImportModel.fileType">
          <el-option
            v-for="item in fileTypeList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="上传文件：">
        <div v-if="caseImportModel.fileType === 'COMBINE_FILE'">
          <case-check
            buttonName="复合文件上传"
            :checkUrl="checkUrl"
            :headers="headers"
            :otherParams="otherParams"
            key="复合文件上传"
            @passFile="passFile"
            @removeFile="removeFile"
          ></case-check>
        </div>
        <div v-if="caseImportModel.fileType === 'SEPARATE_FILE'">
          <case-check
            buttonName="客户文件上传"
            :checkUrl="checkUrl"
            :headers="headers"
            :otherParams="otherParams"
            key="客户文件上传"
          ></case-check>
          <case-check
            buttonName="订单文件上传"
            :checkUrl="checkUrl"
            :headers="headers"
            :otherParams="otherParams"
            key="订单文件上传"
            style="margin-top:10px;"
          ></case-check>
        </div>
      </el-form-item>
    </el-form>
    <div class="button">
      <el-button @click="cancel">取消</el-button>
      <el-button @click="uploadAndDivisionCase">上传并执行分案策略</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Emit, Watch } from "vue-property-decorator";
import { CaseManager } from "~/services/division-service/bpo-import.service";
import { State } from "vuex-class";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { divisionService } from "~/config/server";
import CaseCheck from "./case-check.vue";
import axios from "axios";

interface CaseImportModel {
  tenantCode?: string,
  outDate?: string,
  fileType?: string
}

@Layout("workspace")
@Component({
  components: {
    CaseCheck
  }
})
export default class CaseImport extends Vue {
  @Dependencies(CaseManager) private caseManager: CaseManager;
  @State private userData: any;
  @State private userToken: string;

  private caseImportModel: CaseImportModel = {
    outDate: '',
    fileType: 'COMBINE_FILE'
  };
  private rules: any = {
    outDate: [{ required: true, message: '计划出催日期未填！' }]
  };
  private fileTypeList: any = [{
    value: 'COMBINE_FILE',
    label: '复合文件'
  }];
  private combineFilePass: boolean = false;
  // private customerFilePass: boolean = false;
  // private orderFilePass: boolean = false;
  private combineFile: any = null;
  // private customerFile: any = null;
  // private orderFile: any = null;

  @Emit('closeCaseImport') private closeCaseImport() {}
  @Emit('refreshData') private refreshData() {}

  @Watch('caseImportModel.fileType') private changeFileType() {
    this.combineFile = null;
  }

  private get tenantName() {
    return this.userData?.selectTenant?.tenantName
  }

  private get expireTimeOPtion() {
    return {
      disabledDate(time) {
        return time.getTime() < Date.now() - 8.64e7;
      }
    }
  }

  private get checkUrl() {
    return app.url.server + NetService.generateRequestUrl(divisionService.CaseManager.check)
  }

  private get uploadUrl() {
    return app.url.server + NetService.generateRequestUrl(divisionService.CaseManager.updateLoad)
  }

  // 获取上传文件头部信息
  private get headers() {
    const token = this.userToken || '';
    return {
      "X-UserToken": token,
    };
  }

  private get otherParams() {
    return {
      fileType: ['ORDER_INFO','CUSTOMER_INFO'],
    }
  }

  private cancel() {
    this.closeCaseImport();
  }

  private uploadAndDivisionCase() {
    const form: any = this.$refs['import-form'];
    form.validate(valid => {
      if (valid) {
        if (!this.combineFile) {
          this.$message.warning('文件未上传');
          return;
        }
        if (!this.combineFilePass) {
          this.$message.warning('文件校验失败，请重新上传文件');
          return;
        }
        const formData = new FormData();
        formData.append('file', this.combineFile);
        formData.append('fileType', (['ORDER_INFO','CUSTOMER_INFO']) as any);
        formData.append('outDate', String(this.caseImportModel.outDate));
        axios({
          url: this.uploadUrl,
          method: 'post',
          data: formData,
          headers: this.headers
        }).then(res => {
          const { responseCode, responseMsg } = res.data;
          if (responseCode === 200) {
            this.closeCaseImport();
            this.refreshData();
          } else {
            this.$notify.error(responseMsg)
          }
        })
      }
    })
  }

  private passFile(file, isCheckSuccess) {
    this.combineFile = file;
    this.combineFilePass = isCheckSuccess;
  }

  private removeFile() {
    this.combineFile = null;
    this.combineFilePass = false;
  }
}
</script>

<style lang='less' scoped>
.case-import {
  .button {
    margin-top: 40px;
    text-align: right;
  }
}
</style>
