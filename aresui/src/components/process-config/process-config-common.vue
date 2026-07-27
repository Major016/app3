<template>
  <!-- 审批管理-审批流程设置-审批流程设置公共组件 -->
  <section class="component process-config-common">
    <el-steps :active="flowNodeNameList.length + 2" align-center>
      <el-step title="发起人" description="催收员" icon="el-icon-d-arrow-right"></el-step>
      <el-step v-for="item of flowNodeNameList" :key="item.index" :title="`${stepChar(item.step)}级审批`" :description="item.name" icon="el-icon-edit-outline">
        <template v-slot:description>
          <el-tooltip v-if="item.name !== '请配置'" class="item" effect="light" :content="item.name" placement="top">
            <span>{{ item.name }}</span>
          </el-tooltip>
          <span v-else>{{ item.name }}</span>
        </template>
      </el-step>
    </el-steps>
    <el-row style="margin-top:30px">
      <el-form :model="saveModel" :rules="rules" label-width="130px" ref="form">
        <el-col :span="12">
          <el-form-item label="审批流程名称" prop="taskName">
            <el-input v-model="saveModel.taskName" maxlength="20" :disabled="type === 'see'"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="审批类型" prop="applyCategory">
           <el-select v-model="saveModel.applyCategory" placeholder="请选择" clearable :disabled="type === 'see'" @change="handleApplyCategoryChange">
              <el-option v-for="{code,name} in $dict.getDictData('ApplyCategory')" :key="code" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="commonState">
            <el-select v-model="saveModel.commonState" placeholder="请选择" clearable :disabled="type === 'see'">
              <el-option v-for="{code,name} in $dict.getDictData('CommonState')" :key="code" :label="name" :value="code">
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="过期时效" prop="overdueNum">
            <el-input v-model="saveModel.overdueNum" typr="number" placeholder="0及以上正整数" clearable :disabled="type === 'see'">
              <span slot="suffix">天</span>
            </el-input>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="saveModel.remark" type="textarea" clearable :disabled="type === 'see'" maxlength="100"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item>
            <el-button v-if="type !== 'see'" @click="addTaskNode()" >增加</el-button>
          </el-form-item>
        </el-col>
      </el-form>
    </el-row>
    <el-table :data="taskNodeList" class="role-table">
      <el-table-column label="当前步骤" width="200px">
        <template slot-scope="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="角色" show-overflow-tooltip>
        <template slot-scope="scope">
          <el-select
            v-if="type !== 'see'"
            v-model="scope.row.roleIds"
            placeholder="请选择角色名称"
            collapse-tags
            @change="roleChange(scope.row)"
            filterable
            multiple
            clearable
          >
            <el-option v-for="item in allRoleList" :key="item.id" :label="item.roleName" :value="item.id"></el-option>
          </el-select>
          <span v-else>{{ flowNodeNameList[scope.$index].name }}</span>
        </template>
      </el-table-column>
      <el-table-column label="审批权限">
        <template slot-scope="scope">
          <el-radio-group v-model="scope.row.applyAuth" class="radio-charactor">
            <el-radio :label="'DEPARTMENT'" :disabled="type === 'see'" v-if="!isSystemApprovalSelected(scope.row)">该角色所在组织机构</el-radio>
            <el-radio :label="'ROLE'" :disabled="type === 'see'">仅该角色</el-radio>
          </el-radio-group>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template slot-scope="scope">
          <el-button :disabled="scope.$index === 0" v-if="type !== 'see'" type="text" @click="move(0,scope.$index)">上移</el-button>
          <el-button :disabled="scope.$index === taskNodeList.length - 1" v-if="type !== 'see'" type="text" @click="move(1,scope.$index)">下移</el-button>
          <el-button @click="deleteNode(scope.$index)" type="text" :disabled="scope.$index===0" v-if="type !== 'see'">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-row type="flex" justify="center" style="margin-top:30px">
      <el-button @click="close"> {{ type === 'see' ? '关闭' : '取消' }}</el-button>
      <el-button @click="confirm" :loading="submitLoading" v-if="type !== 'see'">确定</el-button>
    </el-row>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies } from '~/core/decorator';
import { Emit, Watch, Prop } from 'vue-property-decorator';
import { RoleService } from '~/services/management-service/role.service';
import { UserService } from '~/services/management-service/user.service';
import { FlowTaskService } from '~/services/domain-service/flow-task.service';
import { Message } from 'element-ui';

enum option {
  // 操作选项
  UP = 0,
  DOWN = 1,
}

const numbreChars = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十'];

@Component({
  components: {},
})
export default class ProcessConfigCommon1 extends Vue {
  @Dependencies(UserService)
  private userService: UserService;
  @Dependencies(RoleService)
  private roleService: RoleService;
  @Dependencies(FlowTaskService)
  private flowTaskService: FlowTaskService;
  @Prop()
  private modifyData: any;
  @Prop()
  private type: string;

  private allRoleList: any[] = [];
  private saveModel: any = {
    flowNodeModels: [],
    taskName: '',
    commonState: 'ENABLED',
    applyCategory: '',
    overdueNum: '',
    remark: ''
  };
  private rules: any = {
    taskName: [{ required: true, message: '请输入审批流程名称' }],
    commonState: [{ required: true, message: '请选择状态' }],
    applyCategory: [{ required: true, message: '请选择审批类型' }],
    overdueNum: [
      { required: true, message: '请输入过期时效' },
      { pattern: /^(0|[1-9][0-9]*)$/, message: "请输入0及以上正整数" }
    ],
  };
  private taskNodeList: any = [];
  private submitLoading: boolean = false;

  @Emit('close')
  private close() {
    this.reset();
  }
  private success() {
    this.close();
  }

  @Watch('modifyData', { immediate: true })
  private onIdChange(val) {
    if (!val.id) return;
    if (val) this.revertData(val);
  }

  private isSystemApprovalSelected(row): boolean {
       return row?.roleIds && row?.roleIds?.includes('__sysytem__approval');
  }

  private created() {
    this.getAllRoleList(this.saveModel.applyCategory);
  }



  private handleApplyCategoryChange(value) {
    // 清空并重置 taskNodeList
    this.taskNodeList = [];

    // 重新获取角色列表（根据审批类型决定是否包含系统角色）
    this.getAllRoleList(value);

    // 添加一个默认节点
    this.addTaskNode();
  }

  // 角色变化取审批人列表
  private roleChange(row) {
    if(row?.roleIds?.includes('__sysytem__approval')){
       row.applyAuth = 'ROLE';
       // 当前行只保留 __sysytem__approval 角色
       row.roleIds = ['__sysytem__approval'];
    }
  }

  // 数据反显
  private revertData(val) {
    this.flowTaskService.getFlowTask({ id: val.id }).subscribe((data) => {
      if (data.flowNodes) {
        this.saveModel.taskName = data.taskName;
        this.saveModel.commonState = data.commonState;
        this.saveModel.applyCategory = data.applyCategory;
        this.saveModel.id = data.id;
        this.$set(this.saveModel, 'overdueNum', data.overdueNum);
        this.$set(this.saveModel, 'remark', data.remark);
        const a: any[] = data.flowNodes.map(
          (v, index) => {
            return {
              step: v.step - 1,
              roleIds: v.type === 'SYSTEM' ? ['__sysytem__approval']: v.roleIds,
              applyAuth: v.applyAuth,
              type: v.type,
            };
          },
        );
        this.taskNodeList = a;
        this.sort(this.taskNodeList);
        this.getAllRoleList(data.applyCategory);
      }
    });
  }

  /**
   * 获取当前步数
   */
  private stepChar(step) {
    const index = Number(step).valueOf();
    if (step > 9) return numbreChars[9] + numbreChars[index - 10]
    return numbreChars[index];
  }
  /**
   * 获取所有角色
   */
  private getAllRoleList(value) {
     this.roleService.getAllRolesList().subscribe((data) => {
        // 只有当审批类型为CASE_STOP时才添加系统角色
        if (value === 'CASE_STOP' && Array.isArray(data)) {
          this.allRoleList = [...data, { id:'__sysytem__approval',roleName:'系统system'}];
        } else if (Array.isArray(data)) {
          // 移除已存在的系统角色后再赋值
          this.allRoleList = data.filter(item => item.id !== '__sysytem__approval');
        }
  });
  }

  // 节点移动
  private move(type, index) {
    if (type === option.UP) {
      this.taskNodeList[index].step = this.taskNodeList[index].step - 1;
      this.taskNodeList[index - 1].step = this.taskNodeList[index - 1].step + 1;
    } else {
      this.taskNodeList[index].step = this.taskNodeList[index].step + 1;
      this.taskNodeList[index + 1].step = this.taskNodeList[index + 1].step - 1;
    }
    this.sort(this.taskNodeList);
  }

  //sort on operate in up or down
  private sort(flowNodeModels: any[]) {
    this.taskNodeList = flowNodeModels.sort((a, b) => a.step - b.step);
  }

  /**
   * 删除节点
   */
  private deleteNode(index) {
    this.taskNodeList.splice(index, 1);
    this.taskNodeList.forEach((v, index) => {
      v.step = index
    })
  }

  // 增加节点
  private addTaskNode() {
    const newIndex = this.taskNodeList.length;
    if (newIndex > 14) {
      Message('最多增加十五级审批');
      return;
    }
    this.taskNodeList.push({
      step: newIndex,
      // userIds: [],
      // userList: [],
      roleIds: [],
      applyAuth: 'DEPARTMENT'
    });
  }
  private add() {
    this.taskNodeList = []
    this.addTaskNode()
  }

  private get flowNodeNameList() {
    return this.taskNodeList.map((v) => {
      const roleName: any = []
      v.roleIds.forEach(el => {
        roleName.push(this.allRoleList.find((x) => x.id === el)?.roleName)
      })
      const name = roleName.length ? roleName.join(',') : '请配置';
      return {
        step: v.step,
        name,
      };
    });
  }
  /**
   * 提交表单
   */
  private confirm() {
    // form表单检测
    const dataForm: any = this.$refs['form'];
    dataForm?.validate((val) => {
      if (!val) return;
      // 任务节中含有空数据或者表单验证不通过
      if (this.checkError()) {
        return;
      }
      this.submitLoading = true;
      const taskList: any = [];
      this.taskNodeList.forEach((v, index) => {

        taskList[index] = {
          step: v.step + 1,
          roleIds: v.roleIds?.includes('__sysytem__approval') ? [] : v.roleIds,
          applyAuth: v.applyAuth,
          type: v?.roleIds?.includes('__sysytem__approval') ? 'SYSTEM' : 'ROLE',
        };
      });
      this.saveModel.flowNodeModels = taskList;
      // 如果saveModel存在id则为修改，不存则为新增
      if (!this.saveModel.id) {
        this.flowTaskService.addFlowTask(this.saveModel).subscribe((data) => {
          this.result(data, '新增成功')
        });
      } else {
        this.flowTaskService.updateFlowTask(this.saveModel).subscribe((data) => {
          this.result(data, '修改成功')
        })
      }
    });
  }
  private result(data, name) {
    if (data.result === '200') {
      Message.success(name)
      this.success();
    } else {
      if (data.description) {
        Message.error(data.description);
      }
    }
    this.submitLoading = false;
  }
  // 检测错误
  private checkError() {
    let hasError = false;
    for (let i = 0; i < this.taskNodeList.length; i++) {
      if (!this.taskNodeList[i].roleIds.length) {
        Message.warning(`请选择第${i + 1}步的角色`);
        hasError = true;
        break;
      }
    }
     // 如果没有基础错误，继续检查系统角色相关规则
      if (!hasError && this.saveModel?.applyCategory === 'CASE_STOP') {
        let systemRoleCount = 0;
        let systemRoleIndex = -1;

        // 统计系统角色数量和位置
        for (let i = 0; i < this.taskNodeList?.length; i++) {
          if (this.taskNodeList[i]?.roleIds?.includes('__sysytem__approval')) {
            systemRoleCount++;
            systemRoleIndex = i;
          }
        }

        // 如果有系统角色，必须只有一个且必须在第一步
        if (systemRoleCount > 0) {
          if (systemRoleCount > 1) {
            Message.warning('客户停催审批中"系统system"角色必须在第一步');
            hasError = true;
          } else if (systemRoleIndex !== 0) {
            Message.warning('客户停催审批中"系统system"角色必须在第一步');
            hasError = true;
          }
        }
      }
    return hasError;
  }

  private reset() {
    this.taskNodeList = [];
    this.submitLoading = false;
    const form: any = this.$refs['form'];
    form.resetFields();
    this.saveModel = {
      flowNodeModels: [],
      taskName: '',
      commonState: 'ENABLED',
      applyCategory: '',
      id: '',
    };
  }
}
</script>

<style lang="less" scoped>
.component.process-config-common {
  /deep/.el-steps {
    .el-step__description {
      span {
        display: inline-block;
        height: 28px;
        max-width: 80px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        border-bottom: 0;
      }
    }
  }
  .role-table {
    /deep/.el-select {
      margin: 2px 0;
      .el-input__inner {
        width: 300px;
        height: 28px !important;
        line-height: 28px;
      }
      .el-select__tags {
        height: 28px;
        max-width: 100px;
        white-space: nowrap;
        overflow: hidden;
        flex-wrap: nowrap;
        .el-select__tags-text {
          display: inline-block;
          max-width: 170px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
        .el-tag {
          margin: 3px 0 1px 6px;
          .el-tag__close {
            top: -6px;
          }
        }
      }
    }
  }
  .radio-charactor {
    display: inline-flex;
    align-items: center;
    overflow: hidden;
  }
}
</style>
