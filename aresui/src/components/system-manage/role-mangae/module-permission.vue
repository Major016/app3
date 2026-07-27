<template>
  <section class="component module-permission">
    <el-form v-show="isBatchAdjustModal">
      <el-divider content-position="left">基础类型</el-divider>
      <el-form-item prop="operationType" label="操作类型:">
        <el-radio-group v-model="form.operationType">
          <el-radio
            v-for="item in radioOptions"
            :key="item.label"
            :label="item.label"
            @change="handleChangeRadio"
          >
            {{ item.name }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <div class="row">
      <div class="resource-tree">
        <common-title title="菜单资源" />
        <resource-tree
          v-model="checkedMenuIds"
          :controlCheckedIds="controlCheckedIds"
          :filterCheckBox="filterCheckBox"
          ref="resource-tree"
          :cureentKey.sync="currentTreeKey"
        />
      </div>
      <div class="col-span">
        <div class="common-title-box">
          <common-title
            title="按钮资源"
            @click.native="
              () => {
                handleClick('buttonResource');
              }
            "
            :isActive="activeName === 'buttonResource'"
          />
          <common-title
            title="数据权限"
            @click.native="
              () => {
                handleClick('dataAuth');
              }
            "
            v-show="isShowTab()"
            :isActive="activeName === 'dataAuth'"
          />
        </div>
        <keep-alive>
          <div v-if="activeName === 'buttonResource'">
            <resource-control
              :operationType="form.operationType"
              :selectList="selectList"
              :filterCheckBox="filterCheckBox"
              :controlCheckedIds="controlCheckedIds"
              :cureentKey="currentTreeKey"
              :systemControls="systemControls"
            />
            <!-- <data-quarantine
              ref="dataQuarantine"
              v-if="isShowDataQuarantine"
              :quarantineIds="quarantineIds"
              @emitChangeCheckbox="emitChangeCheckbox"
            /> -->
          </div>
          <phone-type
            v-if="activeName === 'dataAuth'"
            :roleId="roleId"
            :phoneTypeTelList="phoneTypeTelList"
            :phoneTypeOutList="phoneTypeOutList"
            :phoneTypeMedList="phoneTypeMedList"
            :tenantByRoleList="tenantByRoleList"
            :currentClickMenu="currentClickMenu"
            @tenantSelectedElement="tenantSelectedElement"
            @telSelectedElement="telSelectedElement"
            @outSelectedElement="outSelectedElement"
            @medSelectedElement="medSelectedElement"
            @close="emitClose"
            @emitSubmitSuccess="emitSubmitSuccess"
          />
        </keep-alive>
      </div>
    </div>

    <el-form>
      <el-divider content-position="left">权限类型</el-divider>
      <el-form-item label=" " prop="dataAuth">
        <el-select v-model="form.dataAuth" clearable placeholder="请选择类型">
          <el-option
            v-for="item in authOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="支持权限类型菜单:">
        <br />
        <span class="text">
          {{ configText }}
        </span>
      </el-form-item>
    </el-form>
    <div class="operate-btns">
      <el-button class="bgf" @click="emitClose">取消</el-button>
      <el-button @click="saveModule">保存</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";
import { Emit, Prop, Watch, Ref } from "vue-property-decorator";
import { namespace } from "vuex-class";
import ResourceTree from "./resource-tree.vue";
import ResourceControl from "./resource-control.vue";
import PhoneType from "./phone-type.vue";
import CommonTitle from "~/components/common/common-title.vue";
import DataQuarantine from "./components/data-quarantine.vue";
import { MultiCallService } from "~/services/domain-service/multi-call.service";

export const rootMenuIds = [2, 800];

const systemModule = namespace("system-manage");
const judge = (bol: boolean, fn: () => void) => bol && fn();

@Component({
  components: {
    ResourceTree,
    ResourceControl,
    CommonTitle,
    DataQuarantine,
    PhoneType,
  },
})
export default class ModulePermission extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;

  @systemModule.Getter private systemControls: any[];
  @systemModule.Getter private systemMenus: any[];
  @systemModule.State private filterMenuIds: any[];

  @Prop({ type: Array, default: () => [] }) private selectionList;
  @Prop({ type: Number, default: undefined }) private roleId;
  @Prop({ type: String, default: "" }) private authType;
  @Prop({ type: String, default: "" }) private configText;
  @Prop({ type: Boolean, default: false }) private isBatchAdjustModal;

  private form = { dataAuth: "", operationType: "ADD" };
  private radioOptions = [
    {
      label: "ADD",
      name: "添加",
    },
    {
      label: "DEL",
      name: "删除",
    },
  ];
  private authOptions = [
    {
      value: "SELF",
      label: "本人",
    },
    {
      value: "DEPARTMENT",
      label: "当前机构及子机构",
    },
    {
      value: "ALL",
      label: "全部",
    },
  ];
  private checkedMenuIds: any[] = [];
  private controlCheckedIds: any[] = [];
  private quarantineIds: any[] = [];
  private selectList: any[] = [];
  private currentTreeKey = "";
  private isTelDataAuth = false;
  private isOutDataAuth = false;
  private isMedDataAuth = false;
  private isShowDataQuarantine = false;
  private currentClickMenu = "贷后催收管理系统";
  private activeName = "buttonResource";
  private isClickTelandOut = false;
  private telSelect: any = [];
  private outSelect: any = [];
  private medSelect: any = [];
  private tenants = [];
  private tenantByRoleList: any = [];
  private phoneTypeTelList: any[] = [];
  private phoneTypeOutList: any[] = [];
  private phoneTypeMedList: any[] = [];
  private phoneTypeList1: any[] = [];
  private groupByParamByCode = {};
  private checkedParamCode = {};
  private ischeckedAll = {};
  /**
   * 和其他按钮权限不是一套
   * 15:系统设置-电催, 16:系统设置-委外
   * 202:电催作业-个人案件池
   * 203:电催作业-团队案件池
   * 205:电催作业-出催案件池
   * 206:电催作业-全部案件池
   * 25156:委外作业-个人案件池
   * 25155:委外作业-团队案件池
   * 12101:综合管理-综合查询
   * 906:调解作业-个人案件池
   * 942:调解作业-团队案件池
   * 990:调解作业-全部案件池
   * 1004:调解工作台
   */
   private filterCheckBox = [15, 16, 202, 203, 205, 206, 25156, 25155, 12101, 906, 942, 990, 1004];


  @Watch("authType", { immediate: true }) private authTypeChange(newVal) {
    if (!this.isBatchAdjustModal) this.form.dataAuth = this.authType;
  }

  @Emit("close") private emitClose() {
    this.activeName = "buttonResource";
    this.isClickTelandOut = false;
    this.telSelect = [];
    this.outSelect = [];
    this.medSelect = [];
    this.tenants = [];
    this.form.dataAuth = "";
    this.form.operationType = "";
  }

  @Emit("emitSubmitSuccess") private emitSubmitSuccess() {}

  private mounted() {
    if (this.roleId) {
      this.getPhoneTypeAllByRole("ALL");
      this.getTenantByRole();
    } else {
      this.getConstantconfigQuery("ALL", false);
      this.getConfig(false);
    }
  }

  private handleChangeRadio() {
    this.controlCheckedIds = [];
    this.checkedMenuIds = [];
    this.quarantineIds = [];
    this.tenants = [];
    this.telSelect = [];
    this.outSelect = [];
    this.medSelect = [];
    this.clearPhoneTypeList("ALL");
  }

  private clearPhoneTypeList(type, isSelect?) {
    switch (type) {
      default:
      case "OUT":
        this.getConstantconfigQuery(type, isSelect);
        break;
      case "TEL":
        this.getConstantconfigQuery(type, isSelect);
        break;
      case "MED":
        this.getConstantconfigQuery(type, isSelect);
        break;
      case "ALL":
        this.getConfig(false);
        this.getConstantconfigQuery(type, isSelect);
        break;
    }
  }

  private changeControlCheckedIds(ids) {
    this.controlCheckedIds = ids;
  }

  private changeCheckedMenuIds(ids) {
    this.checkedMenuIds = ids;
    if (ids.length && this.roleId) {
      this.getTenantByRole("clickAll", true);
    }
    if (!ids.length && this.roleId) {
      this.getTenantByRole("clickAll", false);
    }
    if (ids.length && !this.roleId) {
      this.getConfig(true);
    }
    if (!ids.length && !this.roleId) {
      this.getConfig(false);
    }

    if (ids.includes(15) && !this.roleId) {
      this.clearPhoneTypeList("TEL", true);
    }
    if (!ids.includes(15) && !this.roleId) {
      this.clearPhoneTypeList("TEL", false);
    }
    if (ids.includes(16) && !this.roleId) {
      this.clearPhoneTypeList("OUT", true);
    }
    if (!ids.includes(16) && !this.roleId) {
      this.clearPhoneTypeList("OUT", false);
    }
    if (ids.includes(1004) && !this.roleId) {
      this.clearPhoneTypeList("MED", true);
    }
    if (!ids.includes(1004) && !this.roleId) {
      this.clearPhoneTypeList("MED", false);
    }

    if (ids.includes(15) && this.roleId) {
      this.getPhoneTypeAllByRole("TEL", true);
    }
    if (!ids.includes(15) && this.roleId) {
      this.getPhoneTypeAllByRole("TEL", false);
    }
    if (ids.includes(16) && this.roleId) {
      this.getPhoneTypeAllByRole("OUT", true);
    }
    if (!ids.includes(16) && this.roleId) {
      this.getPhoneTypeAllByRole("OUT", false);
    }
    if (ids.includes(1004) && this.roleId) {
      this.getPhoneTypeAllByRole("MED", true);
    }
    if (!ids.includes(1004) && this.roleId) {
      this.getPhoneTypeAllByRole("MED", false);
    }
  }

  private handleClick(activeName) {
    this.activeName = activeName;
  }

  private isShowTab() {
    const showTabArr = ["电催工作台", "委外工作台", "贷后催收管理系统", "调解工作台"];
    return showTabArr.indexOf(this.currentClickMenu) > -1;
  }

  private onCurrentChange(row) {
    this.isTelDataAuth = row.id === 15;
    this.isOutDataAuth = row.id === 16;
    this.isMedDataAuth = row.id === 1004;
    this.isShowDataQuarantine = row.id === 25147001009;
    this.selectList = this.systemControls.filter((x) => x.parent === row.id);
    this.currentClickMenu = row.name;
    this.activeName = "buttonResource";
  }

  private childCheckStatus(id) {
    return this.controlCheckedIds.includes(id);
  }

  private handleRoot(checked) {
    this.handleSpecial(checked);
    if (!checked) {
      // 工单处理
      this.quarantineIds = [];
      this.tenants = [];
    }
  }

  private handleSpecial(checked) {
    // 电催
    this.phoneTypeTelList.forEach((item, index) => {
      this.$set(this.phoneTypeOutList, index, {
        ...item,
        authFlag: checked ? true : false,
      });
    });
    const x = this.phoneTypeTelList.filter((item) => item.authFlag);
    this.telSelect = x.map((item) => item.paramCode);

    // 委外
    this.phoneTypeOutList.forEach((item, index) => {
      this.$set(this.phoneTypeOutList, index, {
        ...item,
        authFlag: checked ? true : false,
      });
    });
    const y = this.phoneTypeOutList.filter((item) => item.authFlag);
    this.outSelect = y.map((item) => item.paramCode);

    // 调解
    this.phoneTypeMedList.forEach((item, index) => {
      this.$set(this.phoneTypeMedList, index, {
        ...item,
        authFlag: checked ? true : false,
      });
    });
    const arr = this.phoneTypeMedList.filter((item) => item.authFlag);
    this.medSelect = arr.map((item) => item.paramCode);

    // 租户标识
    this.tenantByRoleList.forEach((item, index) => {
      this.$set(this.tenantByRoleList, index, {
        ...item,
        selected: checked ? true : false,
      });
    });
    const a = this.tenantByRoleList.filter((item) => item.selected);
    this.tenants = a.map((item) => item.tenantCode);
  }

  private batchCheckStatus(checked, row) {
    this.isTelDataAuth = row.id === 15;
    this.isOutDataAuth = row.id === 16;
    this.isMedDataAuth = row.id === 1004

    if (this.isTelDataAuth) {
      // 系统设置-电催
      this.phoneTypeTelList.forEach((item, index) => {
        this.$set(this.phoneTypeOutList, index, {
          ...item,
          authFlag: checked ? true : false,
        });
      });
      const x = this.phoneTypeTelList.filter((item) => item.authFlag);
      this.telSelect = x.map((item) => item.paramCode);
    }

    if (this.isOutDataAuth) {
      // 系统设置-委外
      this.phoneTypeOutList.forEach((item, index) => {
        this.$set(this.phoneTypeOutList, index, {
          ...item,
          authFlag: checked ? true : false,
        });
      });
      const y = this.phoneTypeOutList.filter((item) => item.authFlag);
      this.outSelect = y.map((item) => item.paramCode);
    }

    if (this.isMedDataAuth) {
      // 系统设置-调解
      this.phoneTypeMedList.forEach((item, index) => {
        this.$set(this.phoneTypeMedList, index, {
          ...item,
          authFlag: checked ? true : false,
        });
      });
      const y = this.phoneTypeMedList.filter((item) => item.authFlag);
      this.medSelect = y.map((item) => item.paramCode);
    }

    if (row.id === 25147001009 && !checked) {
      // 工单处理
      this.quarantineIds = [];
    }
    const selectList = this.systemControls.filter((x) => x.parent === row.id);
    selectList.forEach((row) => this.selectChange(checked, row));
  }

  private selectChange(checked, row) {
    const controlCheckedIds = this.controlCheckedIds.indexOf(row.id);
    if (checked) {
      judge(controlCheckedIds === -1, () =>
        this.controlCheckedIds.push(row.id)
      );
    } else {
      judge(controlCheckedIds > -1, () =>
        this.controlCheckedIds.splice(controlCheckedIds, 1)
      );
    }
  }

  private onCheckTreeNodeChange(checked, row) {
    const checkedMenuIdsIdx = this.checkedMenuIds.indexOf(this.currentTreeKey);
    const rootIdx = this.checkedMenuIds.indexOf("root");
    if (checked) {
      judge(checkedMenuIdsIdx === -1, () =>
        this.checkedMenuIds.push(this.currentTreeKey)
      );
    } else {
      judge(checkedMenuIdsIdx > -1, () => {
        if (this.filterMenuIds.every((id) => id !== this.currentTreeKey)) {
          this.checkedMenuIds.splice(checkedMenuIdsIdx, 1);
          const menu: any = this.systemMenus.find(
            (item) => item.id === this.currentTreeKey
          );
          if (menu) {
            // 菜单取消勾选状态必须去掉相应的一级菜单id
            const menuIndex = this.checkedMenuIds.indexOf(menu.parent);
            if (menuIndex > -1) {
              this.checkedMenuIds.splice(menuIndex, 1);
            }
          }
        } else {
          if (row.constructor === Object) {
            // 在tab页中取消勾选
            const controlCheckedIdIndex = this.controlCheckedIds.indexOf(
              row.parent
            );
            this.controlCheckedIds.splice(controlCheckedIdIndex, 1);
            const childrenIds = this.systemControls
              .filter((x) => x.parent === this.currentTreeKey)
              .map((row) => row.id);
            if (
              !this.controlCheckedIds.some((id) =>
                childrenIds.some((cid) => id === cid)
              )
            ) {
              const menu: any = this.systemMenus.find(
                (item) => item.id === this.currentTreeKey
              );
              if (menu) {
                const menuIndex = this.checkedMenuIds.indexOf(menu.parent);
                this.checkedMenuIds.splice(menuIndex, 1);
                this.checkedMenuIds.splice(checkedMenuIdsIdx, 1);
              }
            }
          }
        }
        // 多级勾选需要去掉root才会生效
        if (rootIdx > -1) {
          this.checkedMenuIds.splice(rootIdx, 1);
        }
      });
    }
  }

  private hasSiblingSelected(sibling) {
    return sibling.some((node) =>
      this.controlCheckedIds.some((id) => id === node.id)
    );
  }

  // 同步ids
  private emitChangeCheckbox(ids) {
    this.quarantineIds = ids;
  }

  private tenantSelectedElement(select) {
    this.tenants = select;
  }

  private telSelectedElement(select) {
    this.isClickTelandOut = true;
    this.telSelect = select;
    // 数据权限 勾选菜单权限
    if (select.length > 0 && this.form.operationType === "ADD") {
      this.onCheckTreeNodeChange(true, false);
    }
  }

  private outSelectedElement(select) {
    this.isClickTelandOut = true;
    this.outSelect = select;
    // 数据权限 勾选菜单权限
    if (select.length > 0 && this.form.operationType === "ADD") {
      this.onCheckTreeNodeChange(true, false);
    }
  }

  private medSelectedElement(select) {
    this.isClickTelandOut = true;
    this.medSelect = select;
    // 数据权限 勾选菜单权限
    if (select.length > 0 && this.form.operationType === "ADD") {
      this.onCheckTreeNodeChange(true, false);
    }
  }

  // 根据 paramValue 分类
  private categoryByParamValue(data = []) {
    const obj: any = {};
    const result: any[] = [];
    if (data.length) {
      data.map((item) => {
        if (item["paramValue"] && !obj[item["paramValue"]]) {
          obj[item["paramValue"]] = [];
        }
        const list: any = obj[item["paramValue"]] || [];
        list.push(item);
        obj[item["paramValue"]] = list;
      });
    }

    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const element = obj[key] || [];
        result.push({
          paramValue: key,
          list: element,
          isChecked: element.every((item) => item.authFlag),
        });
      }
    }
    return result;
  }

  private getPhoneTypeAllByRole(type, isSelect?) {
    this.multiCallService
      .getPhoneTypeAllByRole({ roleId: this.roleId })
      .subscribe((res) => {
        if (Array.isArray(res)) {
          switch (type) {
            default:
            case "TEL":
              {
                const list = res.map((item) => {
                  return {
                    ...item,
                    authFlag: isSelect ? true : false,
                  };
                });
                this.phoneTypeTelList = list;
              }
              break;
            case "OUT":
              {
                const list = res.map((item) => {
                  return {
                    ...item,
                    authFlag: isSelect ? true : false,
                  };
                });
                this.phoneTypeOutList = list;
              }
              break;
            case "ALL":
              this.phoneTypeTelList = res;
              this.phoneTypeOutList = res;
              this.phoneTypeMedList = res;
              const fArr = this.phoneTypeOutList.filter((item) => item.authFlag);
              const codeArr = fArr.map((item) => item.paramCode);
              this.outSelect = codeArr;
              this.telSelect = codeArr;
              this.medSelect = codeArr
              break;
              case "MED":
              {
                const list = res.map((item) => {
                  return {
                    ...item,
                    authFlag: isSelect ? true : false,
                  };
                });
                this.phoneTypeMedList = list;
              }
              break;
          }
        }
      });
  }

  private getConstantconfigQuery(type, isSelect?) {
    this.roleService
      .getConstantconfigQuery({
        parentParamCode: "Contact_Relation_Order",
      })
      .subscribe((res) => {
        if (Array.isArray(res.content)) {
          const list = res.content.map((item) => {
            return {
              ...item,
              authFlag: isSelect ? true : false,
            };
          });

          switch (type) {
            default:
            case "TEL":
              this.phoneTypeTelList = list;
              break;
            case "OUT":
              this.phoneTypeOutList = list;
              break;
            case "MED":
              this.phoneTypeMedList = list;
              break;
            case "ALL":
              this.phoneTypeTelList = list;
              this.phoneTypeOutList = list;
              this.phoneTypeMedList = list;
              break;
          }
        }
      });
  }

  private getConfig(isSelect) {
    this.roleService.getConfig("tenantList").subscribe((res) => {
      if (Array.isArray(res.data)) {
        const arr = res.data.map((item) => {
          return {
            ...item,
            selected: isSelect ? true : false,
          };
        });
        this.tenantByRoleList = arr;
      }
    });
  }

  private getTenantByRole(type?, isSelect?) {
    this.multiCallService
      .getTenantByRole({ roleId: this.roleId })
      .subscribe((res) => {
        if (Array.isArray(res.tenants)) {
          switch (type) {
            case "clickAll":
              {
                const list = res.tenants.map((item) => {
                  return {
                    ...item,
                    selected: isSelect ? true : false,
                  };
                });
                this.tenantByRoleList = list;
                const filterData = list.filter((item) => {
                  return item.selected;
                });
                const newData = filterData.map((item) => item.tenantCode);
                this.tenants = newData;
              }
              break;
            default:
              {
                this.tenantByRoleList = res.tenants;
                const data = res.tenants;
                const filterData = data.filter((item) => {
                  return item.selected;
                });
                const newData = filterData.map((item) => item.tenantCode);
                this.tenants = newData;
              }
              break;
          }
        }
      });
  }

  private requestUpdateRoleAllotAuth(params) {
    this.roleService
      .updateRoleAllotAuth({
        roleId: this.roleId,
        ...params,
      })
      .subscribe((res) => {
        if (res !== 422 && res !== 500) {
          this.$message.success("操作成功!");
          this.emitClose();
          this.emitSubmitSuccess();
        }
      });
  }

  private requestBatchAllotAuth(params) {
    const roleIds = this.selectionList.reduce((pre, cur) => {
      const tmpArr = pre;
      tmpArr.push(cur.id);
      return tmpArr;
    }, []);

    this.roleService
      .batchAllotAuth({
        roleIds,
        operationType: this.form.operationType,
        ...params,
      })
      .subscribe((res) => {
        if (res !== 422 && res !== 500) {
          this.$message.success("操作成功!");
          this.emitClose();
          this.emitSubmitSuccess();
        }
      });
  }

  private saveModule() {
    const treeresource: any = this.$refs["resource-tree"];
    const checkedResults = Array.from(
      new Set([
        ...treeresource.getCheckedNodes({
          isBatch: this.isBatchAdjustModal,
          type: this.form.operationType,
        }),
        ...this.controlCheckedIds,
        ...this.quarantineIds,
      ])
    );

    const contactRelations = Array.from(
      new Set([...this.telSelect, ...this.outSelect, ...this.medSelect])
    );

    const params = {
      tenants: this.tenants,
      resourceIds: checkedResults,
      contactRelations,
      dataAuth: this.form.dataAuth,
    };

    if (this.isBatchAdjustModal) {
      if (!this.form.operationType)
        return this.$message.info("请选择操作类型！");
      this.requestBatchAllotAuth(params);
    } else {
      if (!this.form.dataAuth) return this.$message.info("请选择权限类型！");
      this.requestUpdateRoleAllotAuth(params);
    }
  }
}
</script>

<style lang="less" scoped>
.component.module-permission {
  .text {
    font-size: 12px;
  }
  .resource-tree {
    flex-basis: 250px;
  }
  .col-span {
    min-height: 482px;
  }
  .common-title-box {
    display: flex;
    cursor: pointer;
  }

  .common-title {
    background-color: #e4e4e4;
  }
  .operate-btns {
    display: flex;
    justify-content: center;
  }
}
</style>
