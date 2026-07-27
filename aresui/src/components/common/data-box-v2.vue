<template>
  <section class="component data-box-v2">
    <div v-if="showTopSlot" class="location">
      <div class="row between-span">
        <div>
          <slot name="buttons"></slot>
        </div>
        <div>
          <slot name="append"></slot>
        </div>
      </div>

      <div>
        <slot name="caseTotalInfo"></slot>
      </div>
    </div>
    <div class="table">
      <el-table
        style="width: 100%;"
        :row-key="rowKey"
        :cell-style="cellStyle"
        :data="formatData"
        :emptyText="emptyText"
        :highlight-current-row="selectionRow != undefined"
        :row-class-name="rowClassName" :row-style="rowStyle"
        :span-method="spanMethod"
        :stripe="stripe && !showCaseMark"
        @current-change="updateSelectionRow"
        @row-click="onRowClick"
        @selection-change="updateSelectionList"
        @sort-change="onSortChange"
        border
        ref="table"
        tooltip-effect="dark"
        :height="tableHeight()"
        :max-height="maxHeight"
        @expand-change="expandChange"
        :lazy="lazy"
        @load="load"
        :expand-row-keys="expandRowKeyslist"
        :header-cell-class-name="handleHeadAddClass"
      >
        <el-table-column type="selection" v-if="selectionList && !isHiddenSelect" width="50" :selectable="checkbox" :reserve-selection="true" />
        <el-table-column :label="indexLabel" type="index" v-if="!hiddenIndex" width="60"></el-table-column>
        <slot name="columns"></slot>
      </el-table>
    </div>
    <div class="row between-span">
      <div class="databox-title">
        <slot name="footer"></slot>
      </div>
      <el-pagination :current-page="page.pageIndex" :layout="page.layout" :page-size="page.pageSize" :page-sizes="page.pageSizeOpts" :total="page.total" @current-change="pageIndexChange" @size-change="pageSizeChange" size="small" v-if="showPage && page && data && data.length > 0"></el-pagination>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch, Prop, Emit } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { SortService } from "~/utils/sort.service";
import { CaseMarkColor } from "~/config/enum.config";
import { State, namespace } from 'vuex-class';
import { mutiPage, getSort } from '~/utils/sort';

const Sort = namespace('sort');

@Component({
  components: {}
})
export default class DataBox extends Vue {
  public table: any;
  @State private userData
  @Sort.State private multiSort;
  @Sort.Mutation private setMultiSort;
  private stopRequset: boolean = false;
  @Sort.Mutation private resetRecommend;
  private rowIndex: number = -1;
  private timeout: any = null;
  private selected: any = []; // 已经选中的数据
  private list: any = []; // 真》已经选中的数据
  private sortField: any = {}
  private currentPageSelectList: any[] = []; // 记录当前页数中的初始选中列表
  private isSizeChanging: boolean = false; // 记录是否是pageSizeChange事件
  @Prop({ default: false }) private approvalUse; // 是否是审批
  @Prop({ default: false }) private customerStop; // 客户停催解除申请
  @Prop({ default: false }) private phoneStop; // 电话停催解除申请
  @Prop({ default: false }) private smsStop; // 电话停催解除申请
  @Prop({ default: false }) private isResource; // 是否是催收资源
  @Prop({ default: false }) private isSelectAll: boolean;

  @Prop({ default: "caseNumber" }) private rowKey;  //rowKey重复，sort操作会导致页面卡死

  // 数据列表
  @Prop({ default: [] }) private data: any[];
  // 分页数据
  @Prop() private page: PageService;
  // 隐藏分页
  @Prop({ default: true })
  private showPage: any;
  // 排序
  @Prop() private sort: SortService;
  // 新排序
  @Prop() private multisort: boolean;
  // 选择列表
  @Prop() private selectionList: any;
  // 是否隐藏搜索框
  @Prop( { default: false } ) private isHiddenSelect: boolean;
  // 选择项
  @Prop() private selectionRow: any;
  @Prop({ default: 528 })
  private maxHeight: number;
  @Prop() private height: any;

  @Prop({ type: Boolean })
  private hiddenIndex;

  //用来判断是否合并单元格
  @Prop({ type: Boolean })
  private isSpan;

  @Prop({
    type: String,
    default: "序号"
  })
  private indexLabel;
  // 列样式
  @Prop({
    type: Function,
    default: () => ""
  })
  private rowClassName;
  // 斑马线
  @Prop({
    default: true
  })
  private stripe: boolean;

  // 合并行对应的键
  @Prop({
    type: String
  })
  private rowSpanKey;
  @Prop()
  private expandRowKeyslist
  /**
   * 是否展示caseMark
   */
  @Prop({ type: Boolean, default: false })
  private showCaseMark: boolean;

  @Prop({ type: Function })
  private cellStyle;
  @Prop({ type: Boolean, default: false })
  private lazy: boolean
  /**
   *  清除选择项
   */
  public clearSelection() {
    this.table.clearSelection();
    this.table.setCurrentRow();
  }

  @Watch("isSelectAll", { immediate: true }) private isSelect() {
    if (this.isSelectAll && this.data && this.data.length !== 0) {
      this.table.clearSelection();
    }
  }
  @Emit('load')
  private load(obj) {
    return obj
  }
  @Emit("onRowClick")
  private onRowClick(row, event, column) {
   }
  // 分页信息改变消息
  @Emit("onPageChange")
  private pageConfigChange(page) {
    return page;
  }

  @Emit("expandChange")
  private expandChange(row, expandedRows) {
    const table = this.$refs.table
    return { row, expandedRows, table }
  }
  // 更新选择项列表
  @Emit("update:selectionList")
  private updateSelectionList(list) {
    this.list = list;
    // 将当前页所有的数据在已选的队列中过滤
    this.selected = this.selected.filter(item => {
      const idx = this.data.findIndex(subItem => {
        return subItem[this.rowKey] === item[this.rowKey];
      })
      return idx === -1 ? true : false;
    })
    // 将已选的队列与当前页所选的数据合并
    this.selected = this.selected.concat(list);
    // 数组对象去重
    const obj: any = {};
    this.selected = this.selected.reduce((res, row) => {
      if (!obj[row[this.rowKey]]) {
        obj[row[this.rowKey]] = true;
        res.push(row);
      }
      return res;
    }, [])
    // 返回结果
    return this.selected;
  }
  // 更新当前选择项
  @Emit("update:selectionRow")
  private updateSelectionRow(row) {
   }

  // 监听当前选中行变化
  @Watch("selectionRow", { immediate: true })
  private onSelectionRowChange(val: string, oldVal: string) {
      if(this.table){
          this.table.setCurrentRow(val);
      }else{
        this.$nextTick(() => {
           this.table.setCurrentRow(val);
        });
      }
  }

  // 监听当前选中列表变化
  @Watch("selectionList", { immediate: true })
  private onSelectionListChanged(val: any[], oldVal: any[]) {
    if (!val) {
      return;
    }
    //  等待data 渲染完毕之后再进行选中行赋值
    this.$nextTick(() => {
      this.setSelectedDefault(this.selectionList);
    });
  }

  private setSelectedDefault(selected) {
    this.currentPageSelectList = [];
    this.selected = selected;

    if(Array.isArray(this.data)) {
      this.data.forEach(row => {
      const checkFlag = selected.some(item => item[this.rowKey] === row[this.rowKey]);
     this.table.toggleRowSelection(row, checkFlag);
      if (checkFlag) {
        this.currentPageSelectList.push(row);
      }
     });
    }
  }

  private tableHeight() {
    if (this.height === "") {
      return this.maxHeight;
    } else {
      return this.height;
    }
  }

  private get userId() {
    return this.userData.id;
  }

  private checkbox(row, rowIndex) {
    if (this.approvalUse) { // 只有审批可以勾选
      // return row.applyStatus === 'PENDING'
      return row.canApprove;
    } else if (this.customerStop || this.phoneStop || this.smsStop) {
      return row.stopStatus !== 'REMOVED'
    }
    else if (this.phoneStop) { // 电话停催
      return row.phoneStatus !== 'STOP'
    }
    else {
      return true
    }
  }

  private get showTopSlot() {
    return (
      this.$slots.buttons || this.$slots.append || this.$slots.caseTotalInfo
    );
  }

  private get emptyText() {
    return this.data ? "暂无数据" : " ";
  }
  private get formatData() {
    return Array.isArray(this.data) ? this.data : [];
  }
  /**
   * 组件初始化
   */
  private mounted() {
    this.table = this.$refs["table"] as any;
  }

  /**
   * 组件更新
   */
  private beforeUpdate() {
    this.doLayout()
  }

  /**
   * 监听绑定数据变化
   */
  @Watch("data")
  private onDataChanged(newVal: string, oldVal: string) { }

  /**
   * 页码数量变化回调
   */
  private pageSizeChange(value) {
    // size-change触发时，如果当前就在第一页，就不会触发current-change，也就没必要标记this.isSizeChanging: true
    this.isSizeChanging = this.page.pageIndex !== 1;
    this.page.pageIndex = 1;
    this.page.pageSize = value;
    this.pageConfigChange(this.page);
  }

  /**
   * 页码位置变化回调
   */
  private pageIndexChange(value) {
    // 如果是size-change触发的，就不重复处理了
    if (this.isSizeChanging) {
      this.isSizeChanging = false;
      return
    }
    if (this.timeout) {
      clearTimeout(this.timeout);
    }
    this.timeout = setTimeout(() => {
      this.page.pageIndex = value;
      this.pageConfigChange(this.page);
    }, 800)
  }


  private handleHeadAddClass({ column }) {
    if (this.sortField[column.property]) {
      column.order = this.sortField[column.property]
    }
  }
  /**
   * 排序改变
   */
  private onSortChange({ column, prop, order }) {
    if (this.sort) {
      this.sort.update(prop, order);
      this.pageConfigChange(this.page);
    }
    if (this.multisort) {
      const path = this.$route.path
      // 电催个人清除推荐排序
      if (path === '/telephone-collection-manage/tel-person-case-manage') {
        this.resetRecommend()
      }
      if (mutiPage.includes(path)) {
        // 触发的排序和缓存的排序相同时，取消该字段的排序
        this.sortField[prop] = (!order || this.sortField[prop] === order) ? null : order
      }

      const oldSort = this.multiSort[path]
      this.setMultiSort({ path, sort: getSort(prop, order, path, oldSort) })
      if (!this.stopRequset) this.pageConfigChange(this.page)
    }
  }

  /**
   * 清除排序组合排序
   */
  private resetSort(isRecommend) {
    this.stopRequset = true
    const table: any = this.$refs['table']
    Object.keys(this.sortField).forEach((prop) => {
      table.sort(prop, null)
    })
    if (!isRecommend) this.pageConfigChange(this.page)
    this.stopRequset = false
  }

  /**
   * 案件池默认排序
   */
  private defaultSort(sortField, notAllow) {
    this.stopRequset = true
    sortField.filter(el => {
      const key = Object.keys(el)[0]
      this.table.sort(key, el[key])
    })
    if (!notAllow) this.pageConfigChange(this.page)
    this.stopRequset = false
  }

  private doLayout(){
    this.$nextTick(() => {
      if (this.table) this.table.doLayout();
    })
  }

  private rowStyle({ row, rowIndex }) {
    if (!this.showCaseMark) return;
    if (!row.caseMark) return;
    const color = CaseMarkColor.find(x => x.value === row.caseMark);
    if (color) {
      return {
        backgroundColor: color.color
      };
    }
  }

  private spanMethod({ row, column, rowIndex, columnIndex }) {
    if (!this.rowSpanKey) return;
    const columnProperty = this.rowSpanKey;
    if (column.property !== columnProperty) return;
    // 当前单元格的值
    const currentValue = row[columnProperty];
    const span = {
      rowspan: 0,
      colspan: 0
    };
    const beforRow = rowIndex > 0 ? this.data[rowIndex - 1] : null;
    if (beforRow && beforRow[columnProperty] === currentValue) return span;

    // 如果当前单元格的值与上一行的对应单元格的值一致，则合并行已经计算过
    span.colspan = 1;
    span.rowspan = 1;
    let nextRowIndex = rowIndex + 1;
    while (nextRowIndex < this.data.length) {
      // 如果下一行对应单元格的值与当前单元格的值一致
      const nextRowValue = this.data[nextRowIndex][columnProperty];
      if (nextRowValue === currentValue) span.rowspan += 1;
      nextRowIndex += 1;
    }
    return span;
  }
}
</script>

<style lang="less" scoped>
.component.data-box-v2 {
  padding: 10px;
  & > * {
    margin-bottom: 10px;
  }
}
/deep/.table {
  .el-table__body {
    width: 100%!important;
  }
}
</style>
<style lang="less">
.data-box-v2.component {
  @line-height: 26px;
  .el-input-number {
    line-height: @line-height;
    width: inherit;
    &__decrease,
    &__increase {
      height: calc(@line-height - 2px);

      width: 35px;
    }
    &__increase {
      right: 5px;
    }
    &__decrease {
      left: 5px;
    }
  }
  .disabledCheck > .cell .el-checkbox__inner {
    display: none !important;
  }
}
.location {
  position: relative;
}
</style>
