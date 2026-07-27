<template>
  <!--云短信文案测试-->
  <section class="component"  data-area-id="528">
    <el-form label-width="50px" ref="templateForm" :model="templateModalForm">
      <el-form-item label="" prop="tspType">
        <el-button
          class="test-detail"
          type="text"
          @click="handleClickCloudTestDetail"
        >
          点击查看测试明细
        </el-button>
      </el-form-item>
      <el-form-item
        label="内容:"
        prop="content"
        :rules="[{ required: true, message: '请输入内容' }]"
      >
        <el-input
          type="textarea"
          :rows="5"
          placeholder="请输入内容"
          v-model="templateModalForm.content"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
      <el-form-item>
        <p class="content-text">
          <span>
            {{ templateModalForm.content.length || 0 }}个字符，预计将按{{
              (templateModalForm.content &&
                Math.ceil(templateModalForm.content.length / 70)) ||
              0
            }}条计费<br />
            说明：非行业短信话术后需要加“退订回T”<br />
            注：一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br />
            即为三条短信；以此类推<br />
          </span>
        </p>
      </el-form-item>
      <el-form-item
        label="场景:"
        prop="scene"
        :rules="[{ required: true, message: '请输入内容' }]"
      >
        <el-input
          type="text"
          placeholder="请输入内容"
          v-model="templateModalForm.scene"
          maxlength="20"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" data-btn-id="529">取消</el-button>
      <el-button @click="handleClickTemplateForm" data-btn-id="530">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Getter } from "vuex-class";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {},
})
export default class CloudSmsTemplateTest extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;

  private templateModalForm = {
    tspType: "CU", // 短信
    content: "",
    scene: "",
  };

  @Emit("close")
  public close() { // 关闭弹窗
    // (this.$refs["templateForm"] as any).resetFields();
  }

  @Emit("handleClickTestDetail")
  public handleClickCloudTestDetail() {} // 点击查看测试明细

  private handleClickTemplateForm() {
    // 提交表单
    (this.$refs["templateForm"] as any).validate((valid) => {
      if (valid) {
        // 发送短信
        this.caseFollowSpaceService
          .cloudPhoneTmpltSendMsg({ ...this.templateModalForm })
          .then((res) => {
            // 提示
            this.$message.success("操作成功");
            // 关闭弹窗
            this.close();
          });
      }
    });
  }
}
</script>

<style lang="less" scoped>
.test-detail {
  float: right;
}
</style>
