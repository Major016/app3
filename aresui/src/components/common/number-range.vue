<template>
  <section class="component number-range">
    <el-input v-model.lazy.number="minValue" type="number" :placeholder="minPlaceholder" validate-event @input="valChange( minValue, 'min')" @keyup.native="integer" @blur="blur">
      <template slot="append">
        <slot name="min-append"></slot>
      </template>
    </el-input>
    <span>-</span>
    <el-input v-model.lazy.number="maxValue" type="number" :placeholder="maxPlaceholder" validate-event @input="valChange(maxValue, 'max')" @keyup.native="integer" @blur="blur">
      <template slot="append">
        <slot name="max-append"></slot>
      </template>
    </el-input>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit, Model } from "vue-property-decorator";

@Component({
  components: {}
})
export default class NumberRange extends Vue {
  @Prop({ default: "最小值" })
  private minPlaceholder;
  @Prop({ default: "最大值" })
  private maxPlaceholder;

  @Prop({
    type: Boolean,
    default: false
  })
  private isInteger;

  private vMin = ""
  private vMax = ""

  @Model("numberRangeChange")
  private numberRange: { min: number; max: number };

  public validate(rule, value, callback) {
    if (this.numberRange.min > this.numberRange.max) {
      callback(new Error("输入数字范围有误"));
    }
  }


  public resetField(min = "", max = "") {
    this.minValue = min
    this.maxValue = max
  }

  @Watch("numberRange", { deep: true, immediate: true })
  private onValueChange(value) {
    if (!value) return
    this.vMin = value.min;
    this.vMax = value.max
  }
  private blur(e) {
    const value = { ...this.numberRange }
    if (value.min && value.max) {
      if (Number(value.min) > Number(value.max)) { this.$message.error('输入数字范围有误') }
    }
  }

  @Emit("numberRangeChange")
  private updateNumberRange(value) {
    return
  }
  private integer(e) {
    // if (e.key === '-') { e.path[0].value = ''; return this.$message.error('请输入正整数！') }
  }
  private valChange(val, type) {
    if (val.length < 9) return
    type === 'min' ? this.minValue = JSON.stringify(val).slice(0, 9) : this.maxValue = JSON.stringify(val).slice(0, 9);
  }

  private get minValue() {
    return this.vMin;
  }

  private set minValue(value) {
    this.vMin = value
    this.updateNumberRange({
      min: this.vMin,
      max: this.vMax
    })
  }
  private get maxValue() {
    return this.vMax;
  }

  private set maxValue(value) {
    this.vMax = value
    this.updateNumberRange({
      min: this.vMin,
      max: this.vMax
    })
  }

  private parseInt(value) {
    if (this.isInteger) {
      return Math.round(Number.parseFloat(value));
    }

    return value;
  }
}
</script>

<style lang="less">
.component.number-range {
  .el-input {
    width: 87px !important;
    .el-input--inner {
      width: 50px !important;
    }
    .el-input__inner {
      &:focus,
      &:hover {
        padding-right: 1px;
      }
    }
  }
}
</style>
