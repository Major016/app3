<template>
  <section class="component data-form">
    <el-form ref="data-form" label-width="110px" :inline="inline" :rules="rules" label-position="right" :model="model">
      <div ref="inputs" class="inputs">
        <slot name="inputs"></slot>
      </div>
      <el-form-item v-if="!myBtn" :class="formBtnPos ? 'operate-button formBtnPos' : ''" ref="operate-button">
        <el-button @click="submitForm" class="search-button" :data-btn-id="traceValues.search">搜索</el-button>
        <el-button v-if="!hiddenReset" @click="resetForm" class="reset-button" :data-btn-id="traceValues.reset">重置</el-button>
        <el-button v-if="returnBtn" @click="$router.push(returnBtn)" :data-btn-id="traceValues.back">返回</el-button>
      </el-form-item>

      <div class="row middle-span center-span collapse-icon more-container" v-if="showCollapseIcon">
        <div class="more-content" @click="changeCollapseHandle">
          <span class="more-button">{{
              `${showCollapseContext ? "收起" : "更多"}搜索`
            }}</span>
          <svg-icon :class="[showCollapseContext ? 'arrow-up' : 'arrow-down']" class="more-button" iconName="xiala"></svg-icon>
        </div>
      </div>
    </el-form>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { Form } from "element-ui";
import { PageService } from "~/utils/page.service";

@Component({
  components: {}
})
export default class DataForm extends Vue {
  // 搜索 重置按钮位置
  @Prop({ type: Boolean, default: false }) private formBtnPos;

  // 行内表单模式
  @Prop({type: Boolean, default:true})
  private inline: any;
  // 验证规则
  @Prop()
  private returnBtn: any;
  // 验证规则
  @Prop()
  private rules: any;
  // 数据模型
  @Prop()
  private model: any;
  // 数据模型
  @Prop()
  private page: PageService;
  // 自定义按钮
  @Prop()
  private myBtn: any;
  // 隐藏重置按钮
  @Prop({
    type: Boolean,
    default: false
  })
  private hiddenReset: boolean;
  @Prop({
    type: Number,
    default: 0
  })
  private showMaxCount: number;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;

  private showCollapseIcon: boolean = true;
  private showCollapseContext: boolean = false;
  private inputs: Element;

  /**
   * 重置输入表单
   */
  public resetForm() {
    const dataForm = this.$refs["data-form"] as Form;
    dataForm.resetFields();
    this.handleResetForm();
  }

  @Watch("rules")
  private onRulesChange(val) { }
  @Emit("onSearch")
  private onSearch() { }

  @Emit("handleResetForm") // 手动清空输入框
  private handleResetForm() { }

  private beforeCreate() {
    const inputSlot = this.$slots.inputs;
    if (!inputSlot) return;
  }

  /**
   * 初始化
   */
  private mounted() {
    this.inputs = this.$refs.inputs as Element;
    this.setVisiableElement();
  }

  private setVisiableElement(showFlag = false) {
    const elformItems = this.inputs.getElementsByClassName("el-form-item");
    if (!elformItems.length) return;

    if (!showFlag) {
      const itemCountInOneLine = Math.floor(
        (this.$el as HTMLElement).offsetWidth / (elformItems[0].clientWidth + 5)
      );
      const hiddenMaxCount = Math.max(Math.abs(2 * itemCountInOneLine - 1), this.showMaxCount);
      if (elformItems.length <= hiddenMaxCount) {
        this.showCollapseIcon = false;
        return;
      }
      for (let index = hiddenMaxCount; index < elformItems.length; index++) {
        const item = elformItems.item(index);
        if (item && !item.classList.contains("hidden-item"))
          item.classList.add("hidden-item");
      }
    } else {
      for (let index = 0; index < elformItems.length; index++) {
        const item = elformItems.item(index);
        if (item) item.classList.remove("hidden-item");
      }
    }
  }

  /**
   * 提交输入表单
   */
  private submitForm() {
    const dataForm = this.$refs["data-form"] as Form;
    dataForm.validate(success => {
      if (!success) {
        return;
      }

      if (this.page && this.page.pageIndex > 1) {
        this.page.reset();
      }

      this.onSearch();
    });
  }

  /**
   * 折叠状态改变
   */
  private changeCollapseHandle() {
    this.showCollapseContext = !this.showCollapseContext;
    this.setVisiableElement(this.showCollapseContext);
  }
}
</script>

<style lang="less" scoped>
.component.data-form {
  padding: 10px;
  .inputs {
    display: contents;
  }
  .formBtnPos {
    float: right;
  }
  .operate-button {
    margin-left: 60px !important;
  }
  .hidden-item {
    display: none;
  }
  .arrow-down {
    transform: rotate(0deg);
    transition: transform ease-in 0.2s;
  }

  .arrow-up {
    transform: rotate(180deg);
    transition: transform ease-in 0.2s;
  }

  .collapse-icon {
    height: 30px;
  }
  .more-button {
    font-size: 14px;
    margin-right: 5px;
  }
  .more-container {
    border-top: solid 1px #dee1e5;
    :hover {
      cursor: pointer;
    }
  }
  .more-content {
    border: solid 1px #dee1e5;
    padding: 2px 10px;
    border-top-color: white;
    margin-top: -5px;
    border-bottom-left-radius: 8px;
    border-bottom-right-radius: 8px;
  }
}
</style>
<style lang="less">
.component.data-form {
  .hidden-item {
    display: none;
  }
}
</style>
