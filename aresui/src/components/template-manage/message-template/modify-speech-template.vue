<template>
  <section class="component modify-speech-template">
    <el-form :model="messageModel" :rules="rules" ref="form" inline label-width="120px" class="text-left">
      <el-form-item label="话术编号:" prop="templateCode">
        <el-input :disabled="data" v-model="messageModel.templateCode" clearable></el-input>
      </el-form-item>
      <el-form-item label="话术名称:" prop="templateName">
        <el-input v-model="messageModel.templateName" clearable></el-input>
      </el-form-item>
      <el-form-item label="逾期阶段" prop="overduePeriod">
        <el-select v-model="messageModel.overduePeriod">
          <el-option v-for="{code,name,index} in $dict.getDictData('OverduePeriodStatus')" :key="index" :label="name" :value="code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="messageModel.templateStatus" clearable>
          <el-option v-for="{code,name,index} in $dict.getDictData('CommonState')" :key="index" :label="name" :value="code">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="话术内容: " prop="templateContent">
        <el-input class="template-content" type="textarea" v-model="messageModel.templateContent" :autosize="{ minRows: 3}" :maxlength="500" show-word-limit></el-input>
        <p class="readme">提示：话术内容不超过500个字符，其中包括标点符合或空格等！</p>
      </el-form-item>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="close">取消</el-button>
      <el-button @click="commit">确定</el-button>
    </div>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { TemplateService } from "~/services/domain-service/template.service";
import { State, Action, Getter } from "vuex-class";
import { Emit, Prop, Watch } from "vue-property-decorator";
import { Form } from "element-ui";
import { CommonService } from "~/utils/common.service";
@Component({
  components: {}
})
export default class ModifyMessageTemplete extends Vue {
  
  @Dependencies(TemplateService) 
  private templateService: TemplateService;

  @Prop()
  private data: any

  private messageModel: any = {
    templateCode: "", // 模版编号
    templateName: "", // 模版名称
    templateStatus: "ENABLED", // 模版状态
    templateContent: "", // 模版内容
    templateCategory: "SPEECH",
    overduePeriod: "",
  }

  private rules: any = {
    templateCode: { required: true, message: "请输入模板编号" },
    templateName: { required: true, message: "请输入模板名称" },
  };

  public refresh() {
    if (!this.data) {
      const modifyForm = this.$refs["form"] as Form;
      modifyForm.resetFields();
      this.messageModel.id=''

    } else {
      this.messageModel.templateCode = this.data.templateCode
      this.messageModel.templateName = this.data.templateName
      this.messageModel.templateStatus = this.data.templateStatus
      this.messageModel.templateContent = this.data.templateContent
      this.messageModel.overduePeriod = this.data.overduePeriod
      this.messageModel.id = this.data.id
    }
  }

  @Emit("close")
  private close() {}

  /**
   * 提交新建模板按钮
   */
  private commit(type) {
    const templateForm = this.$refs["form"] as Form;
    templateForm.validate(validate => {
      if (!validate) return;
      const request: any = {
        ...this.messageModel,
        id: this.data ? this.data.id : null
      }
      this.templateService.createTemplate(this.messageModel).subscribe(
        data => {
          this.$message.success("操作成功")
          this.close()
        }
      );
    });
  }

}
</script>
<style lang="less" scoped>
.component.modify-speech-template {
  .readme {
    color: #ff3122;
  }

  .btns {
    text-align: center;
  }
  .template-content {
    width: 550px;
  }
}
</style>
