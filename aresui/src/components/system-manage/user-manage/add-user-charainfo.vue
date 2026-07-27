<template>
  <!--基本信息-->
  <div class="page">
    <el-form :model="easyModel" ref="life-form-list" label-width="120px" align="left">
      <el-row>
        <el-col :span="12" v-for="items in feature" :key="items.fieldCode">
          <el-form-item :label="items.fieldName + ':'" :prop="items.fieldCode">
            <el-input v-if="items.fieldType === 'text'" v-model.trim="easyModel[items.fieldCode]" size="small" ></el-input>
            <el-select clearable v-if="items.fieldType === 'selection'" v-model="easyModel[items.fieldCode]" size="small">
              <el-option v-for="item in constantMap[items.constantCode]" :key="item.paramCode" :label="item.paramName" :value="item.paramCode"></el-option>
            </el-select>
            <el-date-picker value-format="yyyy/MM/dd" v-if="items.fieldType === 'date'" v-model.trim="easyModel[items.fieldCode]" type="date" placeholder="yyyy-mm-dd"></el-date-picker>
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
export default class AddUserCharainfo extends Vue {
  @Prop() private easyModel;
  @Prop() private changeUserStatus;
  @Prop() private constantMap;
  @Prop() private feature;
  private administrator = [
    { value: "1", label: "是" },
    { value: "0", label: "否" }
  ];

  private dataHandler () {
    //   重置form表单
    const addForm: any = this.$refs["easy-form-list"];
    addForm.resetFields();
  }
}
</script>
<style lang="less" scoped>

</style>
