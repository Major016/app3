<template>
  <div class="tenant-checkout">
    <div class="tenant">租户标识</div>
    <div class="label-checkbox">
      <el-checkbox
        v-for="({ tenantName, tenantCode, selected }, index) in tenantList"
        @change="(select) => tenantChange(select, index)"
        v-model="selected"
        :label="tenantCode"
        :key="tenantCode"
      >
        {{ tenantName }}
      </el-checkbox>
    </div>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { RoleService } from "~/services/management-service/role.service";
@Component
export default class DeductMoneyForm extends Vue {
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(RoleService) private roleService: RoleService;

  @Prop({ type: Number, default: undefined }) private roleId;
  @Prop({ type: Array, default: () => [] }) private tenantByRoleList;

  private tenantList: any[] = [];

  @Watch("tenantList", { immediate: true }) private changeTenantList(
    newVal,
    lodVal
  ) {
    const data = newVal;
    const a = data.filter((item) => {
      return item.selected;
    });
    const b = a.map((item) => item.tenantCode);
    this.$emit("tenantSelectedElement", b);
  }

  @Watch("tenantByRoleList", { immediate: true })
  private changeTenantByRoleList(newVal, lodVal) {
    const data = newVal;
    this.tenantList = data;
  }

  private tenantChange(select, index) {
    this.$set(this.tenantList, index, {
      ...this.tenantList[index],
      selected: select,
    });
  }
}
</script>
  
<style lang="less" scoped>
.tenant {
  text-align: left;
  padding: 5px;
  font-weight: 500;
  border-bottom: 1px solid #e4e4e4;
}

.label-checkbox {
  text-align: left;
  .label {
    padding: 5px;
    font-weight: 500;
    border-bottom: 1px solid #e4e4e4;
  }
  &:not(:first-child) {
    padding-left: 30px;
    padding-top: 15px;
    .label {
      margin-top: 10px;
    }
  }
  .el-checkbox-group {
    padding: 10px 30px;
  }
}
</style>