<template>
  <section class="component legal-urge-action-area">
    <el-steps :space="200" :active="activeIndex" finish-status="success" :center="true">
      <el-step :title="name" :key="name" v-for="{label,name} in stepsArray"></el-step>
    </el-steps>
    <component :is="activeComponent" :ref="activeComponent" :topInfo="topInfo" @emitSuccess="emitSuccess" @nextStep="nextStep" @finishCase="finishCase" @previousStep="previousStep" :id="id" :operatorId="operatorId"></component>

  </section>
</template>
<script lang="ts">
import Vue from 'vue'
import Component from 'vue-class-component'
import { component, steps } from './legal-urage-action-area/'
import { Prop, Emit } from "vue-property-decorator";
import { namespace } from 'vuex-class';
const CollectionExecutionModule = namespace('collection-execution');

@Component({
  components: {
    ...component
  }
}) 

export default class LegalUrgeActionArea extends Vue {
  @CollectionExecutionModule.Getter
  private collectonData;
  @CollectionExecutionModule.State private caseId;
  @CollectionExecutionModule.State private menuChannel;
  @Prop({ type: String, required: false })
  private id: string;
  @Prop({ type: String }) private operatorId
  @Prop() private topInfo
  private stepsArray = steps
  private activeIndex: number = 0;
  private submitLoading: boolean = false;

  @Emit('close') private emitClose() { }

  @Emit("success")
  private emitSuccess() {
    this.emitClose()
  }
  @Emit("refreshData")
  private refreshData() { }

  private get activeComponent() {
    return steps[this.activeIndex].component
  }

  /**
   * 下一步
   */
  private nextStep() {
    this.activeIndex++
  }
  /**
   * 上一步
   */
  private previousStep() {
    this.activeIndex--
  }

  /**
   * 结案
   */
  private finishCase() {
    this.activeIndex = 3
  }

}

</script>

<style lang="less">
.el-steps--horizontal {
  margin-left: 70px;
}
</style>