<template>
  <section class="component resource-control">
    <div v-if="isChangelayout" class="container">
      <div
        class="label-checkbox"
        v-for="(label, index) in selectList"
        :key="index"
      >
        <div class="label" v-if="returnNodes(label).length">
          {{ label.name }}
        </div>
        <div class="auth-checkbox">
          <Checkbox
            v-for="row in returnNodes(label)"
            :key="row.id"
            @change="(value) => checkboxChange(value, row, returnNodes(label))"
            :checked="$parent.childCheckStatus(row.id)"
            :label="row.name"
          />
        </div>
      </div>
    </div>
    <div class="auth-checkbox" v-else>
      <div v-for="row in selectList" :key="row.id">
        <div v-if="row.isMore === 'Y'">
          <el-popover placement="bottom-start" width="400" trigger="hover">
            <div class="popover">
              <Checkbox
                v-for="child in returnNodes(row)"
                :key="child.id"
                @change="
                  (value) => childCheckboxChange(value, child, returnNodes(row))
                "
                :checked="$parent.childCheckStatus(child.id)"
                :label="child.name"
              />
            </div>
            <div slot="reference" class="checkbox">
              <Checkbox
                @change="
                  (value) => parentCheckboxChange(value, row, returnNodes(row))
                "
                :checked="$parent.childCheckStatus(row.id)"
                :pulldown="true"
                :label="row.name"
              />
            </div>
          </el-popover>
        </div>
        <div v-else>
          <Checkbox
            @change="(value) => checkboxChange(value, row, selectList)"
            :checked="$parent.childCheckStatus(row.id)"
            :label="row.name"
          />
        </div>
      </div>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import DataBox from "~/components/common/data-box.vue";
import { Prop } from "vue-property-decorator";
import { namespace } from "vuex-class";
import Checkbox from "./components/checkbox.vue";

const systemModule = namespace("system-manage");

@Component({
  components: {
    DataBox,
    Checkbox,
  },
})
export default class ResourceControl extends Vue {
  @systemModule.Getter private systemControls: any[];
  @systemModule.State private filterMenuIds: any[];

  @Prop({ type: String, default: "" }) private operationType;
  @Prop({ type: Array, required: true, default: [] }) private filterCheckBox;
  @Prop({ type: Array, required: true, default: [] }) private controlCheckedIds;
  @Prop({ type: Array, required: true, default: [] }) private selectList;
  @Prop({ required: true, default: "" }) private cureentKey: number | string;

  get isChangelayout() {
    return this.filterCheckBox.some((id) => this.cureentKey === id);
  }

  private parentCheckboxChange(checked, row, sibling) {
    const parent = this.$parent as any;
    parent.batchCheckStatus(checked, row);
    this.checkboxChange(checked, row, sibling);
  }

  private childCheckboxChange(checked, row, sibling) {
    this.checkboxChange(checked, row, sibling);
  }

  private checkboxChange(checked, row, sibling, isParent = false) {
    const parent = this.$parent as any;
    parent.selectChange(checked, row);
    const notSelected = !parent.hasSiblingSelected(sibling);
    console.log(`当前${notSelected ? "没" : ""}有同级元素被选中`);
    if (
      checked &&
      this.operationType === "ADD" &&
      this.operationType !== "DEL"
    ) {
      // 当前有同级元素被选中，勾选上级元素
      if (!notSelected) parent.onCheckTreeNodeChange(checked, row);
      // 按钮层级展示场景，叶子元素被勾选时，勾选上级元素
      if (this.isChangelayout && !isParent) {
        const parentRow = this.selectList.filter(item => item.id === row.parent)[0]
        this.checkboxChange(checked, parentRow, sibling, true);
      }
    } else {
      // 没有同级元素被选中则上级元素取消勾选
      // if (notSelected) parent.onCheckTreeNodeChange(checked, row);
    }
  }

  private get returnNodes() {
    return (row) => {
      const selectList = this.systemControls.filter((x) => x.parent === row.id);
      return selectList;
    };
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
    .label-checkbox {
      text-align: left;
      .label {
        padding: 5px;
        font-weight: 500;
        border-bottom: 1px solid #e4e4e4;
      }
      &:not(:first-child) {
        .label {
          margin-top: 10px;
        }
      }
    }
    .auth-checkbox {
      padding: 10px;
    }
  }
}
.popover {
  display: flex;
  flex-wrap: wrap;
}
.auth-checkbox {
  padding: 20px 0 0 20px;
  display: flex;
  flex-wrap: wrap;
}
</style>
