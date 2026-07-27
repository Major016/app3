<template>
  <section class="component resource-control">
    <div class="container">
      <template v-if="isComponent">
        <keep-alive>
          <component
            :is="isComponent"
            :roleId="roleId"
            :phoneTypeTelList="phoneTypeTelList"
            :phoneTypeOutList="phoneTypeOutList"
            :phoneTypeMedList="phoneTypeMedList"
            :tenantByRoleList="tenantByRoleList"
            @tenantSelectedElement="tenantSelectedElement"
            @telSelectedElement="telSelectedElement"
            @outSelectedElement="outSelectedElement"
            @medSelectedElement="medSelectedElement"
          />
        </keep-alive>
      </template>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Prop, Watch } from "vue-property-decorator";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";

@Component({
  components: {
    TenantCheckBox: () => import("./components/tenant-checkbox.vue"),
    TelCheckBox: () => import("./components/tel-checkbox.vue"),
    OutCheckBox: () => import("./components/out-checkbox.vue"),
    MedCheckBox: () => import("./components/med-checkbox.vue"),
  },
})
export default class PhoneType extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;

  @Prop({ type: String, default: "" }) private cureentKey;
  @Prop({ type: Number, default: undefined }) private roleId;
  @Prop({ type: String, default: "" }) private currentClickMenu;
  @Prop({ type: Array, default: () => [] }) private phoneTypeTelList;
  @Prop({ type: Array, default: () => [] }) private phoneTypeOutList;
  @Prop({ type: Array, default: () => [] }) private tenantByRoleList;
  @Prop({ type: Array, default: () => [] }) private phoneTypeMedList;

  private get isComponent() {
    switch (this.currentClickMenu) {
      case "电催工作台":
        return "TelCheckBox";
      case "委外工作台":
        return "OutCheckBox";
      case "贷后催收管理系统":
        return "TenantCheckBox";
      case "调解工作台":
        return "MedCheckBox";
      default:
        return "";
    }
  }

  private tenantSelectedElement(select) {
    this.$emit("tenantSelectedElement", select);
  }

  private telSelectedElement(select) {
    this.$emit("telSelectedElement", select);
  }

  private outSelectedElement(select) {
    this.$emit("outSelectedElement", select);
  }

  private medSelectedElement(select) {
    this.$emit("medSelectedElement", select);
  }
}
</script>

<style lang="less" scoped>
.component.resource-control {
  max-height: 500px;
  overflow-y: auto;

  .data-box {
    padding: 0;

    .table {
      padding: 0;
    }
  }
  .container {
    padding: 20px;
  }
}
</style>
