<template>
  <!--基本信息-->
  <div class="page">
    <el-form :rules="rules" :model="easyModel" ref="life-form-part" label-width="100px" align="left">
      <el-row>
        <el-col :span="12">
          <el-form-item label="分案开关：" prop="caseSwitch">
            <el-select clearable v-model="easyModel.caseSwitch" size="small">
              <el-option v-for="{ index, name, code } in $dict.getDictData(
                  'SwitchState'
                )" :key="index" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分案系数：" prop="proportion">
            <el-input v-model.trim="easyModel.proportion" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="分案情况：" prop="caseDiscount">
            <el-select clearable v-model="easyModel.caseDiscount" size="small">
              <el-option v-for="item in constantMap.caseDiscount" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { State, Mutation, Getter, namespace } from "vuex-class";
import { Emit, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {}
})
export default class AddUserPartcaseinfo extends Vue {
  @Prop() private easyModel;
  @Prop() private changeUserStatus;
  @Prop() private constantMap;
  private rules: any = {
    caseSwitch: [
      { required: true, message: '请输入分案开关', trigger: 'blur' },
    ],
    proportion: [
      { required: true, message: '分案系数', trigger: 'blur' }
    ],
  };

  private dataHandler () {
    //   重置form表单
    const addForm: any = this.$refs["easy-form-list"];
    addForm.resetFields();
  }
}
</script>
<style lang="less" scoped>

</style>
