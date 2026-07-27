<template>
  <div class="checkbox-container">
    <div class="checkbox" style="color: #409EFF" @click="change(!checked)">
      <svg-icon :iconName="checked ? 'checkbox-checked' : 'checkboxunchecked'" iconSize="15" />
      <div class="label" :title="label">{{ label }}</div>
      <i v-if="pulldown" class="el-icon-arrow-down pull"></i>
    </div>
  </div>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop, Emit } from "vue-property-decorator";

@Component({ name: 'Checkbox' })
export default class Checkbox extends Vue {
  @Prop({ type: Boolean, required: true, default: false }) private checked;
  @Prop({ type: Boolean, default: false }) private pulldown;
  @Prop({ type: String, required: true, default: '' }) private label;
  @Emit('change') private change(value) {};
}
</script>

<style lang="less" scoped>
  .checkbox-container {
    cursor: pointer;
    margin-top: 8px;
    width: 180px;
    text-align: left;
    .pull {
      margin-left: 5px;
      font-size: 15px;
    }
    .checkbox {
      display: flex;
      justify-content: flex-start;
      align-items: center;
    }
    .label {
      margin-left: 5px;
      max-width: 75%;
      overflow: hidden;
      text-overflow:ellipsis;
      white-space: nowrap;
    }
  }
</style>
