<template>
  <div
    class="data-quarantine"
    v-if="systemQuantine && systemQuantine.length > 0"
  >
    <common-title title="权限说明" class="mt20"></common-title>
    <div class="quarantine-intro">
      <p>根据用户选择的功能名称，阐述该功能权限简要说明，不可编辑。</p>
      <p>
        工单处理菜单权限说明：工单处理权限配置后，明确该角色用户是否进行工单处理及处理那种类型工单。
      </p>
    </div>
    <common-title title="权限配置"></common-title>
    <el-form ref="quarantineForm" :model="quarantineForm" label-width="120px">
      <el-form-item label="是否工单处理" class="mt20 tl">
        <el-radio-group v-model="isOrderData" @change="changeIsOrder">
          <el-radio :label="false">否</el-radio>
          <el-radio :label="true">是</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="工单处理类型" v-if="isOrderData" class="mt20 tl">
        <el-checkbox-group v-model="ids">
          <el-checkbox
            v-for="row in systemQuantine"
            :key="row.id"
            :label="row.id"
            name="type"
            @change="emitChangeCheckbox"
          >
            {{ row.name }}
          </el-checkbox>
        </el-checkbox-group>
      </el-form-item>
    </el-form>
  </div>
</template>

<script lang="ts">
// 权限配置-数据隔离 (暂时只有工单模块使用)

import { Vue, Emit, Prop, Watch } from "vue-property-decorator";
import Component from "vue-class-component";
import { namespace } from "vuex-class";
import CommonTitle from "~/components/common/common-title.vue";
// @Component({ name: 'DataQuarantine' })
const systemModule = namespace("system-manage");

@Component({
  components: {
    CommonTitle,
  },
})
export default class DataQuarantine extends Vue {
  @systemModule.Getter private systemQuantine: any[];

  private quarantineForm: any = {
    isOrder: "",
  };
  private isOrderData = false;
  private ids: any = null;

  @Prop({ type: Array, required: true, default: [] }) private quarantineIds;

  @Emit("emitChangeCheckbox") private emitChangeCheckbox() {
    return this.ids;
  }

  @Watch("quarantineIds", { immediate: true })
  private init(val) {
    if (val) {
      this.isOrderData = val.length > 0;
      this.ids = val;
    }
  }

  private changeIsOrder(type) {
    if (!type) {
      this.ids = [];
      this.emitChangeCheckbox();
    }
  }
}
</script>

<style lang="less" scoped>
.data-quarantine {
  .common-title {
    background-color: #e4e4e4;
  }
  .quarantine-intro {
    margin-top: 20px;
    text-align: left;
    line-height: 1.2;
  }
  .tl {
    text-align: left;
  }
}
</style>
