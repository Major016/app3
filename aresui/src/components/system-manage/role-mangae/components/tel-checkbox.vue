<template>
  <div class="tel-checkbox">
    <div class="label-checkbox">
      <el-checkbox
        :indeterminate="isIndeterminate"
        v-model="ischeckedAll"
        @change="handleCheckAllChange"
      >
        全选
      </el-checkbox>
    </div>
    <div
      class="label-checkbox"
      v-for="phoneTypeItem in phoneTypeList"
      :key="phoneTypeItem.id"
    >
      <el-checkbox
        v-model="phoneTypeItem.isChecked"
        :indeterminate="phoneTypeItem.isIndeterminate"
        @change="
          (checked) => {
            handleCategoryCheckAllChange(checked, phoneTypeItem);
          }
        "
      >
        {{ phoneTypeItem.paramValue }}类
      </el-checkbox>
      <el-checkbox-group
        v-model="checkedParamCode[phoneTypeItem.paramValue]"
        @change="
          (checked) => {
            handleCheckboxChange(checked, phoneTypeItem);
          }
        "
      >
        <el-checkbox
          v-for="{ paramName, paramCode } in phoneTypeItem.list"
          :label="paramCode"
          :key="paramCode"
        >
          {{ paramName }}
        </el-checkbox>
      </el-checkbox-group>
    </div>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { MultiCallService } from "~/services/domain-service/multi-call.service";
import { Dependencies } from "~/core/decorator";
import { RoleService } from "~/services/management-service/role.service";

@Component({
  components: {
    Checkbox: () => import("./checkbox.vue"),
    DataBox: () => import("~/components/common/data-box.vue"),
  },
})
export default class DeductMoneyForm extends Vue {
  @Dependencies(MultiCallService) private multiCallService: MultiCallService;
  @Dependencies(RoleService) private roleService: RoleService;

  @Prop({ type: Number, default: undefined }) private roleId;
  @Prop({ type: Array, default: () => [] }) private phoneTypeTelList;

  private phoneTypeList: any[] = [];
  private ischeckedAll = false;
  private isIndeterminate = true;
  private sbumitTelParams = [];

  // 每个类别勾选的paramCode
  private checkedParamCode: any = {};
  // 每个类别对应的所有的paramCode
  private groupByParamByCode: any = {};

  @Watch("checkedParamCode")
  private onChange(newCheckedParamCode: any) {
    // 处理总的全选
    const result = this.phoneTypeList.every((phoneType) => {
      const checkedCodeList = newCheckedParamCode[phoneType.paramValue];
      if (checkedCodeList && Array.isArray(checkedCodeList)) {
        return phoneType.list.length === checkedCodeList.length;
      } else {
        return false;
      }
    });
    let totalData = 0;
    let totalCheckedCode = 0;
    this.phoneTypeList.map((phoneType) => {
      totalData += phoneType.list?.length || 0;
      const checkedCode = newCheckedParamCode[phoneType.paramValue];
      if (checkedCode && Array.isArray(checkedCode)) {
        totalCheckedCode += checkedCode.length;
      }
    });
    this.ischeckedAll = result;
    this.isIndeterminate = totalCheckedCode > 0 && totalCheckedCode < totalData;

    //处理类别的全选，需要对 phoneTypeList 做处理
    const newData = this.phoneTypeList.map((phoneType) => {
      const checkedCodeList = newCheckedParamCode[phoneType.paramValue];
      if (checkedCodeList && Array.isArray(checkedCodeList)) {
        phoneType.isChecked = phoneType.list.length === checkedCodeList.length;
        // 勾选了，但没完全勾选
        phoneType.isIndeterminate =
          checkedCodeList.length > 0 &&
          checkedCodeList.length < phoneType.list.length;
      } else {
        phoneType.isChecked = false;
        phoneType.isIndeterminate = false;
      }

      return phoneType;
    });
    this.phoneTypeList = newData;

    let param = [];
    for (const key in newCheckedParamCode) {
      if (Object.prototype.hasOwnProperty.call(newCheckedParamCode, key)) {
        const element = newCheckedParamCode[key];
        param = param.concat(element);
      }
    }
    this.sbumitTelParams = param;
  }

  @Watch("sbumitTelParams", { immediate: true }) private changeParams(newVal) {
    this.$emit("telSelectedElement", newVal);
  }

  @Watch("phoneTypeTelList", { immediate: true }) private changeTelAndOutList(
    newVal,
    lodVal
  ) {
    const data = newVal;
    this.telouterdata(data);
  }

  // 点击类别的全选
  private handleCategoryCheckAllChange(isChecked, phoneTypeItem) {
    const paramValue = phoneTypeItem.paramValue;
    if (isChecked) {
      this.checkedParamCode = {
        ...this.checkedParamCode,
        [paramValue]: this.groupByParamByCode[paramValue],
      };
    } else {
      this.checkedParamCode = {
        ...this.checkedParamCode,
        [paramValue]: [],
      };
    }
  }

  // 总的全选
  private handleCheckAllChange(val) {
    const checkedParamCode: any = {};
    const emptyParamCode: any = {};
    for (const key in this.groupByParamByCode) {
      if (Object.prototype.hasOwnProperty.call(this.groupByParamByCode, key)) {
        const element = this.groupByParamByCode[key];
        checkedParamCode[key] = element;
        emptyParamCode[key] = [];
      }
    }
    this.checkedParamCode = val ? checkedParamCode : emptyParamCode;
  }

  private handleCheckboxChange(value, phoneTypeItem) {
    const paramValue = phoneTypeItem.paramValue;
    this.checkedParamCode = {
      ...this.checkedParamCode,
      [paramValue]: value,
    };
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

  private judgeCheckedAll() {
    let flag = true;
    for (const key in this.checkedParamCode) {
      if (Object.prototype.hasOwnProperty.call(this.checkedParamCode, key)) {
        const element = this.checkedParamCode[key];
        if (element.length !== this.groupByParamByCode[key].length) {
          flag = false;
          break;
        }
      }
    }
    return flag;
  }

  private getPhoneTypeAllByRole() {
    return new Promise<Record<string, any>>((resolve, reject) => {
      this.multiCallService
        .getPhoneTypeAllByRole({ roleId: this.roleId })
        .subscribe(
          (data) => {
            if (Array.isArray(data)) {
              resolve(data);
            } else {
              reject();
            }
          },
          () => reject()
        );
    });
  }

  private mounted() {
    this.telouterdata(this.phoneTypeTelList);
  }

  private telouterdata(list) {
    const data = list.map((item) => {
      return {
        ...item,
        name: item.paramName,
        id: item.paramCode,
      };
    });
    const categoryData = this.categoryByParamValue(data);
    const groupByParamByCode = {};
    const checkedParamCode = {};
    // 某个类别的所有 paramCode
    categoryData.map((item) => {
      const list = item["list"].map((phoneType) => phoneType["paramCode"]);
      groupByParamByCode[item["paramValue"]] = list;
    });
    this.groupByParamByCode = groupByParamByCode;

    // 某个类别下所有要勾选的paramCode
    categoryData.map((item) => {
      const paramValue = item["paramValue"];
      const phoneTypeList = item["list"] || [];
      const checkedParamCodeList = phoneTypeList
        .filter((phoneType) => {
          return phoneType["authFlag"];
        })
        .map((filterPhoneType) => {
          return filterPhoneType["paramCode"];
        });
      checkedParamCode[paramValue] = checkedParamCodeList;
    });
    this.checkedParamCode = checkedParamCode;
    this.phoneTypeList = categoryData;
    this.ischeckedAll = this.judgeCheckedAll();
  }
}
</script>
  
<style lang="less" scoped>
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

.auth-checkbox {
  padding: 10px;
}
</style>