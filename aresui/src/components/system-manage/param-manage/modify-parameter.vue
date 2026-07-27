<template>
  <section class="component modify-parameter">
    <el-form class="demo-ruleForm tableInput" :rules="rules" :model="modifyParams" ref="modify-form" label-width="110px">
      <el-row>
        <el-col :span="12">
          <el-form-item label="参数名称" prop="paramName" align="left">
            <el-input v-model="modifyParams.paramName" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="参数代码" prop="paramCode" align="left">
            <el-input v-model="modifyParams.paramCode" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="参数值" prop="paramValue" align="left">
            <el-input v-model="modifyParams.paramValue" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" align="left" prop="paramStatus">
            <el-select v-model="modifyParams.paramStatus" placeholder="请选择" clearable>
              <el-option v-for="{index,name,code} in $dict.getDictData('CommonState')" :key="index" :label="name" :value="code"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="说明" prop="description" align="left">
            <el-input v-model="modifyParams.description" :maxlength="300"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div class="operate-buttons">
      <el-button @click="cancel">取消</el-button>
      <el-button @click="modifyCommit">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from '~/core/decorator';
import { SystemParamService } from '~/services/management-service/system-param.service';
import { Emit, Prop, Watch } from 'vue-property-decorator';
import clone from 'clone';

@Component({
  components: {},
})
export default class ModifyParameter extends Vue {
  @Dependencies(SystemParamService)
  private sysParamService: SystemParamService;
  @Prop({})
  private modifyData: any;

  private modifyParams: any = {
    description: '',
    id: '',
    paramCode: '',
    paramName: '',
    paramStatus: 'ENABLED',
    paramValue: '',
  };
  private rules: any = {
    paramCode: [{ required: true, message: '请输入参数代码' }],
    paramName: [{ required: true, message: '请输入参数名称' }],
    paramStatus: [{ required: true, message: '请选择是否启用' }],
    paramValue: [{ required: true, message: '请输入参数值' }],
  };

  @Emit('refreshList')
  public refreshList () { }

  @Watch('modifyData', { immediate: true })
  private modifyDataChange (value) {
    if (!value) return;
    this.modifyParams = clone(value);
  }

  /**
   * 取消
   */
  private cancel () {
    //   关闭修改参数dialog
    this.$emit('close');
    // 重置form表单
    const modifyForm: any = this.$refs['modify-form'];
    modifyForm.resetFields();
  }
  private modifyCommit () {
    const form: any = this.$refs['modify-form'];
    form.validate((result) => {
      if (!result) return;
      this.sysParamService.modifySystemParam(this.modifyParams).subscribe(
        (data) => {
          this.$message.success('操作成功');
          this.refreshList();
          this.$emit('close');
        }
      );
    });
  }
}
</script>

<style scoped>
</style>
