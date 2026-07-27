<template>
  <!--基本信息-->
  <div class="page">
    <el-form :model="easyModel" ref="life-form-list" label-width="100px" align="left">
      <el-col :span="12" v-for="items in lifeCycle" :key="items.fieldCode">
        <el-form-item :label="items.fieldName + ':'" :prop="items.fieldCode">
          <el-input v-if="items.fieldType === 'text'" v-model.trim="easyModel[items.fieldCode]" size="small" ></el-input>
          <el-select clearable v-if="items.fieldType === 'selection'" v-model="easyModel[items.fieldCode]" size="small">
            <el-option v-for="item in (items.parentCode ? constantMap[easyModel[items.parentCode]] : constantMap[items.constantCode])" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
          <el-date-picker value-format="yyyy/MM/dd" v-if="items.fieldType === 'date'" v-model.trim="easyModel[items.fieldCode]" type="date" placeholder="yyyy-mm-dd"></el-date-picker>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="作业标签:" prop="jobLabel">
          <el-select v-model="userObj.jobLabel" clearable filterable>
            <el-option  v-for="v in jlbOptions" :key="v.paramCode" :label="v.paramName" :value="v.paramCode"/>
          </el-select>
        </el-form-item>
      </el-col>
    </el-form>
  </div>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Emit, Prop, Watch } from "vue-property-decorator";
import {Dependencies} from "~/core/decorator";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";

@Component({
  components: {}
})
export default class AddUserLifeinfo extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Prop() private easyModel;
  @Prop() private constantMap;
  @Prop() private changeUserStatus;
  @Prop() private lifeCycle;
  @Prop({ type: Object, default: () => {} }) private userObj;

  private jlbOptions = [];

  private mounted() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "jlb" })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {
          this.jlbOptions = res.content;
        }
      });
  }

  private dataHandler () {
    //   重置form表单
    const addForm: any = this.$refs["easy-form-list"];
    addForm.resetFields();
  }
}
</script>
<style lang="less" scoped>

</style>
