<!-- 添加注记弹框 -->
<template>
  <section class="component">
    <el-form :model="model" :rules="rules" ref="form">
      <el-form-item label="注记内容：" prop="remark">
        <el-input v-model="model.remark" type="textarea" :rows="5" maxlength="500" show-word-limit></el-input>
      </el-form-item>
    </el-form>
    <div class="confirm-button">
      <el-button @click="save" data-btn-id="227">保存</el-button>
      <el-button class="bgf" @click="reset" data-btn-id="228">重置</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { Prop } from "vue-property-decorator";

const validateRemark = (rule, value, callback) => {
  if (/\d{7}/g.test(value)) {
    callback(new Error("不能含有连续7位及以上的阿拉伯数字"));
  } else {
    callback();
  }
}

@Component({
  components: {}
})
export default class AddReamrk extends Vue {
  @Dependencies(CaseInfoSpaceService) private caseInfoSpaceService: CaseInfoSpaceService;
  @Prop({ type: Number }) private urlid;

  private model:any = {
    remark: ""
  };
  private rules:any = {
    remark: [
      { required: true, message: '请输入注记内容' },
      { validator: validateRemark, trigger: 'blur' }
    ]
  };

  private save() {
    const form: any = this.$refs['form'];
    form.validate(valid => {
      if (valid) {
        this.caseInfoSpaceService.addCaseRemark({
          contents: this.model.remark,
          caseNumber: this.$route.params.id
        }).subscribe(res => {
          this.$message.success("新增注记成功");
          this.reset();
          this.$emit('addSuccess')
        })
      }
    })
  }

  private reset() {
    this.$nextTick(() => {
      const form: any = this.$refs["form"];
      if (form) {
        form.resetFields();
      }
    });
  }
}
</script>

<style lang='less' scoped>
</style>
