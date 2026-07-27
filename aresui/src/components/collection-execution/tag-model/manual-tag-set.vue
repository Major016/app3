<template>
  <section  class="component manual-tag-set">
    <el-form :model="model" :rules="rules" label-width="100px" >
      <el-form-item label="已有标识" prop="name">
        <tag-component :isClosable="true" />
      </el-form-item>
      <el-form-item label="新增标识" prop="name">
        <el-select clearable placeholder="请选择" v-model="model.leaveCaseFlag" multiple>
          <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('CommonFlag')"></el-option>
        </el-select>
      </el-form-item>
    </el-form>

    <div class="confirm-button">
      <el-button @click="emitClose">取消</el-button>
      <el-button @click="onClickCommit">设定</el-button>
    </div>
    
  </section>
</template>

<script lang="ts">
import { Vue, Component, Emit } from 'vue-property-decorator'
import TagComponent from './tag-component.vue'
@Component({
  components: {
    TagComponent
  }
})
export default class ManualTagSet extends Vue {
  private model:any = {
    leaveCaseFlag: []
  }
  private rules:any = {}

  @Emit('close') private emitClose() {}

  /**
   * 提交
   */
  private onClickCommit() {
  }
}
</script>
<style lang="less" >
 .manual-tag-set .select{
  width: 400px;
  /*deep*/.el-input{
    width: 100% !important;
  }
}
</script>