<!-- 坐席号管理 -->
<template>
  <section class="page agent-number-manage">
    <data-form :model="agentModel" @onSearch="refreshData" :page="pageService" @handleResetForm="resetForm">
      <template slot="inputs">
        <el-form-item label="员工姓名：" prop="realName">
          <el-input v-model="agentModel.realName"></el-input>
        </el-form-item>
        <el-form-item label="员工工号：" prop="employeeNumber">
          <el-select
            class="myselect"
            @remove-tag="onComplexInpClear('employeeNumber')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="batchValue.employeeNumberValue"
            v-if="batchValue.employeeNumberValue && batchValue.employeeNumberValue.length"
          ></el-select>
          <el-input v-else v-model.trim="agentModel.employeeNumber">
            <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('employee')"></i>
          </el-input>
        </el-form-item>
        <el-form-item label="员工坐席号：" prop="agentId">
          <el-select
            class="myselect"
            @remove-tag="onComplexInpClear('agentId')"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="batchValue.agentIdValue"
            v-if="batchValue.agentIdValue && batchValue.agentIdValue.length"
          ></el-select>
          <el-input v-else v-model.trim="agentModel.agentId">
            <i class="el-icon-notebook-2" slot="suffix" @click="showBatchDialog('agent')"></i>
          </el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="agentList" @onPageChange="refreshData" :page="pageService" ref="data-box">
      <template slot="buttons">
        <el-button @click="batchAllocation" v-auth="251560010354">批量分配</el-button>
        <el-button @click="batchDelete" v-auth="251560010355">批量删除</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="话务商" prop="telService" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="员工姓名" prop="realName" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="员工工号" prop="employeeNumber" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="员工坐席号" prop="agentId" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="所属机构" prop="deptName" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="员工分机号" prop="agentExt" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建时间" prop="createdAt" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" v-if="scope.row.agentId" @click="remove(scope.row.employeeNumber)" v-auth="251560010356">移除</el-button>
            <el-button type="text" v-else @click="allocation(scope.row.employeeNumber)" v-auth="251560010357">分配</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <!-- 批量分配 -->
    <el-dialog title="批量分配" @close="close('batchAllocationFlag')" :center="true" :visible.sync="dialog.batchAllocationFlag" width="600px" :close-on-click-modal="false" :close-on-press-escape="false">
      <batch-allocation v-if="dialog.batchAllocationFlag" @success="refreshData" isHecc="true" @close="close('batchAllocationFlag')" ref="batch-allocation"></batch-allocation>
    </el-dialog>
    <!-- 批量移除 -->
    <el-dialog title="批量移除" @close="close('batchRemoveFlag')" :center="true" :visible.sync="dialog.batchRemoveFlag" width="600px" :close-on-click-modal="false" :close-on-press-escape="false">
      <batch-remove v-if="dialog.batchRemoveFlag" @success="refreshData" isHecc="true" @close="close('batchRemoveFlag')" ref="batch-remove"></batch-remove>
    </el-dialog>

    <!-- 员工工号、坐席号批量输入 -->
    <el-dialog
      :title="batchValue.title"
      :center="true"
      :visible.sync="dialog.batchEnter"
      width="500px"
      @close="batchValue.value=undefined,countLimit=false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.batchEnter">
        支持输入多条数据，每行一条，最多500条！
        <el-input type="textarea" :rows="5" v-model="batchValue.value" @input="countLimit=false"></el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{this.batchValue.value.split('\n') ? this.batchValue.value.split('\n').length : ''}}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button @click="dialog.batchEnter=false, batchValue.value=undefined,countLimit=false" class="bgf">取消</el-button>
          <el-button @click="batchEnterConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import {  Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { SelfNumberService } from "~/services/management-service/self-number.service";
import BatchAllocation from "~/components/system-manage/agent-number-manage/batch-allocation.vue";
import BatchRemove from "~/components/system-manage/agent-number-manage/batch-remove.vue"

@Layout("workspace")
@Component({
  components: {
    BatchAllocation,
    BatchRemove
  }
})
export default class AgentNumberManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SelfNumberService) private selfNumberService: SelfNumberService;

  private agentModel: any = {
    realName: '',
    employeeNumber: '',
    employeeNumbers: [],
    agentId: '',
    agentIds: []
  };
  private agentList: any[] = [];
  private dialog: any = {
    batchAllocationFlag: false,
    batchRemoveFlag: false,
    batchEnter: false
  };
  private countLimit: boolean = false;
  private batchValue: any = {
    value: '',
    type: '',
    code: ''
  };

  private created() {
    this.refreshData();
  }

  private refreshData() {
    this.selfNumberService.searchAgentList(this.agentModel, this.pageService).subscribe(res => {
      if(typeof res === 'number') return;
      const { data } = res;
      this.agentList = Array.isArray(data.content) ? data.content : [];
      if (typeof res === 'object') this.noMatchDialog(res);
    })
  }

  private remove(employeeNums) {
    this.$confirm('确定要移除吗？', '提示', {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.selfNumberService.batchRemove({
        employeeNums
      }).subscribe(res => {
        if (Array.isArray(res)) {
            if (res.length && res.join) {
              this.$message.info({
                message: res.join("、"),
                duration: 5000,
                showClose: true,
              });
            } else {
              this.$message.success("操作成功");
            }
          }
        this.refreshData();
      })
    }).catch(() => {
      return false
    })
  }

  private allocation(employeeNums) {
    this.$confirm('确定要分配吗？', '提示', {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.selfNumberService.batchAllocate({
        employeeNums
      }).subscribe(res => {
         if (Array.isArray(res)) {
            if (res.length && res.join) {
              this.$message.info({
                message: res.join("、"),
                duration: 5000,
                showClose: true,
              });
            } else {
              this.$message.success("操作成功");
            }
          }
        this.refreshData();
      })
    }).catch(() => {
      return false
    })
  }

  private batchAllocation() {
    this.dialog.batchAllocationFlag = true;
  }

  private batchDelete() {
    this.dialog.batchRemoveFlag = true;
  }

  private close(str: string) {
    this.dialog[str] = false;
  }

  private resetForm() {
    this.agentModel.employeeNumbers = [];
    this.agentModel.agentIds = [];
    this.batchValue = {};
  }

  /**
   * 打开批量配置员工工号、员工坐席号
   */
  private showBatchDialog(name) {
    this.dialog.batchEnter = true;
    this.batchValue.title = name === 'employee' ? '员工工号' : '员工坐席号';
    this.batchValue.type = name === 'employee' ? 'employeeNumberValue' : 'agentIdValue';
    this.batchValue.code = name === 'employee' ? 'employeeNumbers' : 'agentIds';
  }

  /**
   * 确认按钮校验
   */
  private batchEnterConfirm() {
    const list: any[] = this.batchValue.value.split('\n').filter(i => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    this.batchValue[this.batchValue.type] = ['批量数据'];
    this.agentModel[this.batchValue.code] = list.map(el => el.trim());
    this.agentModel[this.batchValue.code.replace('s', '')] = '';
    this.dialog.batchEnter = false;
    this.batchValue.value = '';
  }

  /**
   * 清除批量输入内容
   */
  private onComplexInpClear(name) {
    this.batchValue[name + 'Value'] = undefined;
    this.agentModel[name + 's'] = [];
    this.agentModel[name] = '';
    this.$forceUpdate();
  }

  /**
   * 员工工号、坐席号未匹配到的数据将弹窗
   */
  private noMatchDialog(data) {
    const { employeeNumbersNotFind, agentIdsNotFind } = data;
    if (!employeeNumbersNotFind?.length && !agentIdsNotFind?.length) return;
    const noMatchArray: string[] = [];
    if (employeeNumbersNotFind) noMatchArray.push(employeeNumbersNotFind);
    if (agentIdsNotFind) noMatchArray.push(agentIdsNotFind);
    this.$message.info({
      message: `如下数据未匹配：${noMatchArray.join(',')};`,
      duration: 5000,
      showClose: true
    });
  }
}
</script>

<style lang='less' scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/.myselect {
  .el-icon-arrow-up:before {
    content: none!important;
  }
  .el-select-dropdown {
    display: none!important;
  }
}
</style>
