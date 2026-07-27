<template>
  <section class="component tel-admin">
    <div class='overview-box'>
      <case-overview-component :menuType="'tel-admin'"></case-overview-component>
    </div>
    <div>
      <rank-data-box :menuType="'tel-admin'"></rank-data-box>
    </div>

  </section>
</template>
<script lang="ts">
import { Vue, Component } from 'vue-property-decorator'
import CaseOverviewComponent from '~/components/dashboard/admin/case-overview-component.vue'
import {Auth,  Layout, Dependencies } from "~/core/decorator";
import RankDataBox from '~/components/dashboard/admin/rank-data-box.vue'

@Layout("workspace")
@Component({
  components: {
    CaseOverviewComponent,
    RankDataBox
  }
})

export default class TelAdmin extends Vue { }
</script>
<style lang="less">
.component.tel-admin {
  .overview-box {
    border-bottom: 5px solid #f2f2f2;
    padding-bottom: 15px;
  }
}
</style>