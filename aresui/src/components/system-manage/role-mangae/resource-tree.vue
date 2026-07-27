<template>
  <section class="component resource-tree">
    <el-tree
      class="resource-tree"
      highlight-current
      :data="treeData"
      :current-node-key="cureentKey"
      :props="{label:'name'}"
      @current-change="onCurrentChange"
      show-checkbox
      @check="onCheckChange"
      node-key="id"
      ref="tree">
    </el-tree>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import { Tree } from "element-ui";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { ResourceService } from "~/services/management-service/resource.service";
import { CommonService } from "~/utils/common.service";
import { Emit, Watch, Model, Prop } from "vue-property-decorator";
import { namespace } from "vuex-class";
import { rootMenuIds } from '~/components/system-manage/role-mangae/module-permission.vue';

const systemModule = namespace('system-manage')

@Component({
  components: {}
})
export default class ResourceTree extends Vue {
  @Dependencies(ResourceService) private resourceService: ResourceService;
  @systemModule.Getter private systemMenus: any[]
  @systemModule.Getter private systemControls: any[];
  @systemModule.State private filterMenuIds: any[];

  private treeData: any[] = [];

  @Prop() private cureentKey: string;

  @Prop() private controlCheckedIds: any[];
  @Prop() private filterCheckBox: any[];

  @Model('check-menu-change') private checkedMenuIds;

  @Emit('check-menu-change') private emitCheckedMenuIds(value) { }

  @Emit("update:cureentKey") private emitCurrentKey(id) { }

  @Watch('checkedMenuIds', { deep: true })
  private onCheckedMenuIdsChange(checkedMenuIds) {
    const tree = this.$refs.tree as Tree;
    tree.setCheckedKeys(checkedMenuIds);
  }

  private get parent() {
    return this.$parent as any;
  }

  private onCurrentChange(row) {
    this.emitCurrentKey(row.id);
    this.parent.onCurrentChange(row);
  }

  private onCheckChange(row) {
    const tree = this.$refs.tree as Tree;
    const parent = this.parent;
    const nodes = tree.getCheckedNodes(false, false);
    const ids = nodes.map(v => v.id);

    // 操作根元素
    if (rootMenuIds.includes(row.id)) {
      const checked = ids.indexOf(row.id) > -1;
      this.emitCheckedMenuIds(ids);
      // 过滤二级菜单
      const twoMenus = this.systemMenus.filter((v) => v.parent === row.id);
      const twoMenuIds = twoMenus.map((v) => v.id);
      // 过滤三级菜单
      const threeMenus = this.systemMenus.filter((v) => twoMenuIds.includes(v.parent));
      const threeMenuIds = threeMenus.map((v) => v.id);
      // 过滤出按钮资源
      let itemBtns = this.systemControls.filter(v => threeMenuIds.includes(v.parent));

      // aresui催收系统根元素
      if (row.id === 2) {
      // 系统设置 - 电催工作台按钮
      // const telBtnF = this.systemControls.filter((v) => v.parent === 15);
      // const telBtnIds = telBtnF.map((v) => v.id);
      // const telItemBtns = this.systemControls.filter((v) => telBtnIds.includes(v.parent));
      // 系统设置 - 委外工作台按钮
      const filterBtnF = this.systemControls.filter((v) => this.filterCheckBox.indexOf(v.parent) > -1);
      const filterBtnIds = filterBtnF.map((v) => v.id);
      const filterItemBtns = this.systemControls.filter((v) => filterBtnIds.includes(v.parent));

      itemBtns = [...itemBtns, ...filterItemBtns];
      parent.handleRoot(checked, row);
      }
      itemBtns.forEach((v) => parent.selectChange(checked, v));
    } else {
      const checked = ids.indexOf(row.id) > -1;
      this.emitCheckedMenuIds(ids);
      parent.batchCheckStatus(checked, row);
      this.batchHandleNodesStatus(row, checked);
    }
  }

  private batchHandleNodesStatus(row, status) {
    if (this.filterMenuIds.some(id => id === row.id) || this.filterCheckBox.some(id => id === row.id)) {
      this.handleFilterMenuIdsStatus(row, status);
    } else {
      if (!row.children) return;
      this.systemControls.forEach(node => {
        const children = row.children.filter(child => child.id === node.parent);
        children.forEach(item => {
          this.parent.batchCheckStatus(status, item);
          if (this.filterMenuIds.some(id => id === item.id) || this.filterCheckBox.some(id => id === item.id)) {
            this.handleFilterMenuIdsStatus(item, status);
          }
        });
      });
    }
  }

  private handleFilterMenuIdsStatus(row, status) {
    // filterMenuIds 下还有子节点，批量更改状态
    const children = this.systemControls.filter(control => control.parent === row.id);
    children.forEach(item => this.parent.batchCheckStatus(status, item));
  }

  private mounted() {
    const tmpTreeData = CommonService.generateTreeData(this.systemMenus, { keyName: 'id', parentKeyName: 'parent', sortKey: 'resoSort' });
    this.treeData = tmpTreeData;
  }

  private getCheckedNodes(data) {
    const tree = this.$refs.tree as Tree;
    // 批量操作删除 不使用半选菜单
    if (data.isBatch && data.type === 'DEL') {
      return tree.getCheckedNodes(false, false).map((x) => x.id);
    } else {
      return tree.getCheckedNodes(false, true).map((x) => x.id);
    }
  }

}
</script>

<style lang="less" scoped>
.component.resource-tree {
  .resource-tree {
    max-height: 500px;
    overflow-y: auto;
  }
}
</style>
