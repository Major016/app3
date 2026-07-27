<template>
  <!--机构与用户管理-->
  <section class="page user-manage" data-area-id="600">
    <div class="row">
      <div class="col-span-2 org-tree">
        <div class="add-org">
          <el-input
            placeholder="请输入内容"
            v-model="deptNameKeyWork"
            @input="handleSearchKeywordDebounce"
          >
            <i
              slot="prefix"
              class="el-icon-refresh-right"
              @click="handleClickRefresh"
            ></i>
          </el-input>
          <el-button @click="onAdd({})" v-auth="13001">添加机构</el-button>
        </div>
        <div class="treeContent">
          <el-tree
            ref="tree2"
            :props="{
              children: 'children',
              label: 'deptName',
            }"
            :data="departmentData"
            :default-expanded-keys="openkeys"
            node-key="id"
            :expand-on-click-node="false"
            highlight-current
            @node-click="onChange"
            @node-expand="handleNodeExpand"
            @node-collapse="handleNodeCollapse"
          >
            <span class="custom-tree-node" slot-scope="{ node, data }">
              <span v-html="searchKeyword(node.label, data)"></span>
              <span>
                  <el-button type="text" size="mini" @click="onEdit(data)" v-auth="13003"
                  ><svg-icon iconName="xiugai"
                /></el-button>
                <el-button type="text" size="mini" @click="onAdd(data)" v-auth="13001"
                  ><svg-icon iconName="zengjia"
                /></el-button>
                <el-button type="text" size="mini" @click="onDelete(data)" v-auth="13004"
                  ><svg-icon iconName="guanbi"
                /></el-button>
              </span>
            </span>
          </el-tree>
        </div>
      </div>
      <div class="col-span-10">
        <data-form
          :model="userModel"
          @onSearch="refreshData"
          :page="pageService"
          :rules="rules"
          :showMaxCount="8"
          @handleResetForm="resetData"
        >
          <template slot="inputs">
            <el-row type="flex" :style="{ 'flex-wrap': 'wrap' }">
              <el-form-item label="姓名：" prop="realName">
                <el-select
                  class="myselect"
                  :popper-append-to-body="false"
                  collapse-tags
                  multiple
                  v-model="userModel.realNameValue"
                  v-if="
                    userModel.realNameValue && userModel.realNameValue.length
                  "
                  @remove-tag="
                    (fitleValue.realNameValue = undefined),
                      (userModel.realNameList = undefined),
                      (userModel.realName = ''),
                      $forceUpdate()
                  "
                >
                </el-select>
                <el-input v-model.trim="userModel.realName" v-else>
                  <i
                    class="el-icon-notebook-2"
                    slot="suffix"
                    @click="
                      (dialog.findMoreInfo = true),
                        (fitleValue.type = 'realNameValue'),
                        (fitleValue.title = '姓名'),
                        (fitleValue.code = 'realNameList')
                    "
                  ></i>
                </el-input>
              </el-form-item>
              <el-form-item label="用户名：" prop="userName">
                <el-select
                  class="myselect"
                  :popper-append-to-body="false"
                  collapse-tags
                  multiple
                  v-model="userModel.userNameValue"
                  v-if="
                    userModel.userNameValue && userModel.userNameValue.length
                  "
                  @remove-tag="
                    (fitleValue.userNameValue = undefined),
                      (userModel.userNameList = undefined),
                      (userModel.userName = ''),
                      $forceUpdate()
                  "
                >
                </el-select>
                <el-input v-model.trim="userModel.userName" v-else>
                  <i
                    class="el-icon-notebook-2"
                    slot="suffix"
                    @click="
                      (dialog.findMoreInfo = true),
                        (fitleValue.type = 'userNameValue'),
                        (fitleValue.title = '用户名'),
                        (fitleValue.code = 'userNameList')
                    "
                  ></i>
                </el-input>
              </el-form-item>
              <el-form-item label="工号：" prop="employeeNumber">
                <el-select
                  class="myselect"
                  :popper-append-to-body="false"
                  collapse-tags
                  multiple
                  v-model="userModel.employeeNumberValue"
                  v-if="
                    userModel.employeeNumberValue &&
                    userModel.employeeNumberValue.length
                  "
                  @remove-tag="
                    (fitleValue.employeeNumberValue = undefined),
                      (userModel.employeeNumberList = undefined),
                      (userModel.employeeNumber = ''),
                      $forceUpdate()
                  "
                >
                </el-select>
                <el-input v-model.trim="userModel.employeeNumber" v-else>
                  <i
                    class="el-icon-notebook-2"
                    slot="suffix"
                    @click="
                      (dialog.findMoreInfo = true),
                        (fitleValue.type = 'employeeNumberValue'),
                        (fitleValue.title = '工号'),
                        (fitleValue.code = 'employeeNumberList')
                    "
                  ></i>
                </el-input>
              </el-form-item>
              <el-form-item label="角色：" prop="roleIds">
                <el-select
                  v-model="userModel.roleIds"
                  filterable
                  multiple
                  collapse-tags
                  size="small"
                  clearable
                >
                  <el-option
                    v-for="(item, index) in roleDataSet"
                    :key="index"
                    :label="item.roleName"
                    :value="item.id"
                  >
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="人员类型：" prop="userTypes">
                <el-select
                  v-model="userModel.userTypes"
                  filterable
                  multiple
                  collapse-tags
                  size="small"
                  clearable
                >
                  <el-option
                    v-for="item in personnelType"
                    :key="item.paramCode"
                    :label="item.paramName"
                    :value="item.paramCode"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="状态：" prop="userStatus">
                <el-select
                  v-model="userModel.userStatus"
                  size="small"
                  clearable
                >
                  <el-option label="在职" value="ONTHEJOB"></el-option>
                  <el-option label="离职" value="DIMISSION"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="坐席辅助类型:" prop="callAssistTypeList">
                <el-select
                  v-model="userModel.callAssistTypeList"
                  size="small"
                  multiple
                  collapse-tags
                  clearable
                >
                  <el-option
                    v-for="{ index, name, code } in $dict.getDictData(
                      'CallAssistType'
                    )"
                    :key="index"
                    :label="name"
                    :value="code"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="登录方式:" prop="loginWay">
                <el-select v-model="userModel.loginWay" size="small" clearable>
                  <el-option
                    v-for="{ index, name, code } in $dict.getDictData(
                      'LoginWay'
                    )"
                    :key="index"
                    :label="name"
                    :value="code"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="分案开关：" prop="caseSwitch">
                <el-select
                  v-model="userModel.caseSwitch"
                  size="small"
                  clearable
                >
                  <el-option
                    v-for="{ index, name, code } in $dict.getDictData(
                      'SwitchState'
                    )"
                    :key="index"
                    :label="name"
                    :value="code"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="模块：" prop="modules">
                <el-select
                  v-model="userModel.modules"
                  filterable
                  multiple
                  collapse-tags
                  size="small"
                  clearable
                >
                  <el-option
                    v-for="item in module"
                    :key="item.paramCode"
                    :label="item.paramName"
                    :value="item.paramCode"
                  >
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="入职时间：" prop="entryTime">
                <el-date-picker
                  v-model.trim="userModel.entryTime"
                  type="date"
                  placeholder="选择日期"
                >
                </el-date-picker>
              </el-form-item>
            </el-row>
          </template>
        </data-form>
        <data-box
          :data="userDataSet"
          rowKey="id"
          :selectionList.sync="selectionList"
          @onPageChange="refreshData"
          :page="pageService"
          ref="data-box"
        >
          <template slot="buttons">
            <el-dropdown
              @command="dropdownClickHandle"
              style="margin-right: 10px"
            >
              <el-button type="primary">
                人员管理<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="takeBack('addUser')" v-auth="13005"
                  >新增用户</el-dropdown-item
                >
                <el-dropdown-item
                  command="takeBack('management')"
                  v-auth="13015"
                  >在职管理</el-dropdown-item
                >
              </el-dropdown-menu>
            </el-dropdown>
            <el-button @click="batchRoleClick" v-auth="13006"
              >批量分配角色</el-button
            >
            <el-button @click="resetClick(selectionList, 1)" v-auth="13007"
              >重置密码</el-button
            >
            <el-button @click="addTest" v-auth="1149" data-btn-id="593">添加考试</el-button>
            <el-button @click="batchImport" v-auth="13008">批量导入</el-button>
            <el-button @click="someWith" v-auth="13014">批量调整</el-button>
          </template>
          <template slot="columns">
            <el-table-column
              prop="employeeNumber"
              label="工号"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            ></el-table-column>
            <el-table-column
              prop="realName"
              label="姓名"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="userName"
              label="用户名"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="userType"
              label="人员类型"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
              <template slot-scope="scope">
                <span
                  v-if="
                    personnelType.find(
                      (v) => scope.row.userType === v.paramCode
                    )
                  "
                  >{{
                    personnelType.find(
                      (v) => scope.row.userType === v.paramCode
                    ).paramName
                  }}</span
                >
                <span v-else>{{ scope.row.userType }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="deptName"
              label="组织机构"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="module"
              label="模块"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
              <template slot-scope="scope">
                <span
                  v-if="module.find((v) => scope.row.module === v.paramCode)"
                  >{{
                    module.find((v) => scope.row.module === v.paramCode)
                      .paramName
                  }}</span
                >
                <span v-else>{{ scope.row.module }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="proportion"
              label="分案系数"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            ></el-table-column>
            <el-table-column
              prop="roleName"
              label="角色"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="userStatus"
              label="状态"
              :min-width="$helper.getColumnWidth(2)"
            >
              <template slot-scope="scope">
                <span>{{
                  scope.row.userStatus === "ONTHEJOB" ? "在职" : "离职"
                }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="callAssistType"
              label="坐席辅助类型"
              :min-width="$helper.getColumnWidth(6)"
            >
              <template slot-scope="scope">
                <span>{{
                  $dict.getDictName(scope.row.callAssistType, "CallAssistType")
                }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="loginWay"
              label="登录方式"
              :min-width="$helper.getColumnWidth(6)"
            >
              <template slot-scope="scope">
                <span>{{
                  $dict.getDictName(scope.row.loginWay, "LoginWay")
                }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="caseSwitch"
              label="分案开关"
              :min-width="$helper.getColumnWidth(4)"
              :formatter="
                (row) => $filter.dictConvert(row.caseSwitch, 'SwitchState')
              "
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="isAdmin"
              label="是否管理员"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
              <template slot-scope="scope">
                <span>{{ scope.row.isAdmin === 1 ? "是" : "否" }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="accountStatus"
              label="账号状态"
              :min-width="$helper.getColumnWidth(4)"
              :formatter="
                (row) => $filter.dictConvert(row.accountStatus, 'AccountStatus')
              "
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="operatorRealName"
              label="操作人"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            ></el-table-column>
            <el-table-column
              prop="updatedAt"
              label="更新时间"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              prop="entryTime"
              label="入职时间"
              :min-width="$helper.getColumnWidth(4)"
              show-overflow-tooltip
            >
            </el-table-column>
            <el-table-column
              label="操作"
              :min-width="$helper.getOperateWidth(4)"
              fixed="right"
            >
              <template slot-scope="scope">
                <el-button type="text" @click="edit(scope.row)" v-auth="13009"
                  >修改用户</el-button
                >
                <el-button
                  type="text"
                  @click="(dialog.roleAllot = true), (userObj = scope.row)"
                  v-auth="13010"
                  >分配角色
                </el-button>
                <el-button
                  type="text"
                  size="small"
                  @click="resetClick(scope, 0)"
                  v-auth="13011"
                  >重置密码</el-button
                >
                <el-button
                  type="text"
                  size="small"
                  @click="deleteUser(scope)"
                  v-auth="13012"
                  >删除</el-button
                >
                <el-button
                  type="text"
                  size="small"
                  v-auth="1148"
                  data-btn-id="594"
                  :data-btn-attach-value="scope.row.id"
                  @click="unlockUserDouble(scope)"
                  >解锁</el-button
                >
              </template>
            </el-table-column>
          </template>
        </data-box>
      </div>
    </div>
    <!-- 批量调整 -->
    <el-dialog
      title="批量调整"
      :center="true"
      :visible.sync="dialog.someWithFlag"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="600px"
    >
      <el-form :model="someWithModel" label-position="right">
        <el-form-item label="组织机构：" prop="deptId" labelWidth="220px">
          <el-cascader
            clearable
            v-model="someWithModel.deptId"
            :options="departmentData"
            :props="{ value: 'id', label: 'deptName', checkStrictly: true }"
            ref="deptId-item"
            :show-all-levels="true"
          >
          </el-cascader>
        </el-form-item>
        <el-form-item label="人员类型：" prop="userTypeCode" labelWidth="220px">
          <el-select
            v-model="someWithModel.userTypeCode"
            size="small"
            clearable
          >
            <el-option
              v-for="item in personnelType"
              :key="item.paramCode"
              :label="item.paramName"
              :value="item.paramCode"
            />
            <el-option label="清空内容" value="clear" />
          </el-select>
        </el-form-item>
        <el-form-item label="模块：" prop="moduleCode" labelWidth="220px">
          <el-select v-model="someWithModel.moduleCode" size="small" clearable>
            <el-option
              v-for="item in module"
              :key="item.paramCode"
              :label="item.paramName"
              :value="item.paramCode"
            />
            <el-option label="清空内容" value="clear" />
          </el-select>
        </el-form-item>
        <el-form-item label="分案开关：" prop="caseSwitch" labelWidth="220px">
          <el-select v-model="someWithModel.caseSwitch" size="small" clearable>
            <el-option label="开启" value="OPEN"></el-option>
            <el-option label="关闭" value="CLOSE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分案系数：" prop="proportion" labelWidth="220px">
          <el-input v-model="someWithModel.proportion"></el-input>
        </el-form-item>
        <el-form-item label="是否管理员：" prop="isAdmin" labelWidth="220px">
          <el-select v-model="someWithModel.isAdmin" size="small" clearable>
            <el-option label="是" :value="1"></el-option>
            <el-option label="否" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item
          label="坐席辅助类型:"
          prop="callAssistType"
          labelWidth="220px"
        >
          <el-select
            v-model="someWithModel.callAssistType"
            size="small"
            clearable
          >
            <el-option
              v-for="{ index, name, code } in $dict.getDictData(
                'CallAssistType'
              )"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="作业标签:" prop="jobLabel" labelWidth="220px">
          <el-select v-model="someWithModel.jobLabel" clearable filterable>
            <el-option
              v-for="v in jlbOptions"
              :key="v.paramCode"
              :label="v.paramName"
              :value="v.paramCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="登录方式：" prop="loginWay" labelWidth="220px">
          <el-select v-model="someWithModel.loginWay" clearable size="small">
            <el-option
              v-for="{ index, name, code } in $dict.getDictData('LoginWay')"
              :key="index"
              :label="name"
              :value="code"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="userStatus" labelWidth="220px">
          <el-select v-model="someWithModel.userStatus" size="small" clearable>
            <el-option
              v-for="item in jobStatusList"
              :key="item.code"
              :label="item.name"
              :value="item.code"
            >
            </el-option>
          </el-select>
        </el-form-item>
        <div class="operate-buttons">
          <el-button @click="dialog.someWithFlag = false" class="bgf"
            >取消</el-button
          >
          <el-button @click="commitSomeSet">确定</el-button>
        </div>
      </el-form>
    </el-dialog>
    <!--批量分配角色-->
    <el-dialog
      title="批量分配角色"
      :center="true"
      :visible.sync="dialog.batchRole"
      width="900px"
      @open="openBatchAllotRole"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <batch-allot-role
        v-if="dialog.batchRole"
        :companyCode="companyCode"
        :userList="selectionList"
        ref="batch-allot-role"
        @refreshList="refreshData"
        @close="dialog.batchRole = false"
      ></batch-allot-role>
    </el-dialog>
    <!--分配角色-->
    <el-dialog
      title="分配角色"
      :center="true"
      :visible.sync="dialog.roleAllot"
      width="900px"
      @open="openAllotRole"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <allot-role
        ref="allot-role"
        :companyCode="companyCode"
        :user="userObj"
        @refreshList="refreshData"
        @close="dialog.roleAllot = false"
      ></allot-role>
    </el-dialog>
    <!--设备管理-->
    <el-dialog
      title="设备管理"
      :center="true"
      :visible.sync="dialog.facility"
      width="60%"
      @open="$nextTick(() => $refs['facility-manage'].refresh(userObj))"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <facility-manage ref="facility-manage"></facility-manage>
    </el-dialog>
    <!-- 批量设备管理 -->
    <el-dialog
      title="批量设备管理"
      :center="true"
      :visible.sync="dialog.batchFacility"
      width="700px"
      @open="$nextTick(() => $refs['batch-facility'].refresh(selectionList))"
    >
      <batch-facility
        ref="batch-facility"
        @refreshList="refreshData"
      ></batch-facility>
    </el-dialog>
    <!--批量设置催收员等级-->
    <el-dialog
      title="批量设置催收员等级"
      :center="true"
      :visible.sync="dialog.batchLevel"
      width="20%"
      @open="$nextTick(() => $refs['batch-collector-level'].refresh())"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <batch-collector-level
        :userList="selectionList"
        @refreshList="refreshData"
        ref="batch-collector-level"
        @close="dialog.batchLevel = false"
      ></batch-collector-level>
    </el-dialog>
    <!--修改用户-->
    <el-dialog
      v-if="dialog.modify"
      title="修改用户"
      :center="true"
      width="700px"
      :visible.sync="dialog.modify"
      @open="$nextTick(() => $refs['add-user'].refreshData())"
      :close-on-click-modal="false"
      :show-close="true"
      :close-on-press-escape="false"
    >
      <add-user
        ref="add-user"
        @close="dialog.modify = false"
        :deptId="deptId"
        :userObj="userObj"
        @refreshData="refreshData"
        :departmentList="departmentList"
        :departmentData="departmentData"
        :operationType="operationType"
      ></add-user>
    </el-dialog>
    <!--新增用户-->
    <el-dialog
      title="新增用户"
      @close="dialog.addUser = false"
      :visible.sync="dialog.addUser"
      :close-on-click-modal="false"
      :show-close="true"
      :close-on-press-escape="false"
      width="700px"
      destroy-on-close
    >
      <add-user
        @close="dialog.addUser = false"
        @refreshData="refreshData"
        ref="dept"
        :deptId="deptId"
        :userObj="userObj"
        :departmentList="departmentList"
        :departmentData="departmentData"
        :password="userObj.password"
        :operationType="operationType"
      ></add-user>
    </el-dialog>
    <!--新增机构-->
    <el-dialog
      title="新增机构"
      @close="dialog.addOrganizeFlag = false"
      :visible.sync="dialog.addOrganizeFlag"
      :destroy-on-close="true"
      width="450px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="true"
    >
      <add-organize
        @close="closeAddOrg"
        @refresh="querySuDepartmentGet({ isFlush: 0, isNeedTree: 1 })"
        :parentList="parentList"
        :editData="editdata"
        :deptId="deptId"
        ref="add-dept"
      ></add-organize>
    </el-dialog>
    <!--修改机构-->
    <el-dialog
      title="修改机构"
      @open="getOragnize"
      @close="dialog.editOrganizeFlag = false"
      :visible.sync="dialog.editOrganizeFlag"
      width="450px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <modify-organize
        @close="closeModOrg"
        @refresh="querySuDepartmentGet({ isFlush: 0, isNeedTree: 1 })"
        ref="edit"
        :parentList="parentList"
        :editData="editdata"
        :departmentList="departmentList"
        :departmentData="departmentData"
      ></modify-organize>
    </el-dialog>
    <!-- 批量导入 -->
    <el-dialog
      title="批量导入"
      @close="dialog.batchImportFlag = false"
      :visible.sync="dialog.batchImportFlag"
      width="700px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <batch-import
        ref="import"
        @close="dialog.batchImportFlag = false"
        @success="refreshData"
        accept=".xls, .xlsx"
        :uploadUrl="uploadUrl"
        :downloadUrl="downloadUrl"
      ></batch-import>
    </el-dialog>
    <!-- 错误提醒 -->
    <el-dialog
      title="错误提醒"
      @close="dialog.errorInfoFlag = false"
      :visible.sync="dialog.errorInfoFlag"
      width="700px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div style="text-align: center">
        名单导入失败，{{ errorNum }}条信息错误，
        <el-button type="text" style="font-size: 14px"
          >下载查看错误信息</el-button
        >
      </div>
      <div style="margin-top: 20px; text-align: center">
        <el-button @click="backImport">返回</el-button>
      </div>
    </el-dialog>
    <el-dialog
      @close="(fitleValue.value = undefined), (countLimit = false)"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="dialog.findMoreInfo"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input
          type="textarea"
          :rows="5"
          v-model="fitleValue.value"
          @input="countLimit = false"
        >
        </el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{
            this.fitleValue.value.split("\n")
              ? this.fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button
            @click="
              (dialog.findMoreInfo = false),
                (fitleValue.value = undefined),
                (countLimit = false)
            "
            class="bgf"
            >取消
          </el-button>
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>
    <!--在职管理-->
    <el-dialog
      title="在职管理"
      :center="true"
      :visible.sync="managementDialog.modify"
      width="1200px"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @open="$nextTick(() => $refs['add-management'].refresh())"
      :destroy-on-close="true"
    >
      <add-management
        ref="add-management"
        @close="managementDialog.modify = false"
        :managementDialog="managementDialog"
        @refresh="refreshData()"
        :selectionList="this.selectionList"
      >
      </add-management>
    </el-dialog>
    <!--解锁确认弹窗-->
    <el-dialog
      title="解锁确认"
      :visible.sync="unlockDialog.visible"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :destroy-on-close="true"
    >
      <div>
        <span class="el-icon-warning"></span>&nbsp;是否将当前用户进行账户解锁？
      </div>
      <div>
        &nbsp;&nbsp;&nbsp;&nbsp;选择“<b>是</b>”：将对账户仅作解锁的操作；
      </div>
      <div>
        &nbsp;&nbsp;&nbsp;&nbsp;选择“<b>是，并取消考试</b>”：将解锁账户，并取消名下所有考试；
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="unlockDialog.visible = false" class="bg-c-white" data-btn-id="597"
          >取 消</el-button
        >
        <el-button type="primary" @click="unlockUserAndCancelExam('Y')" data-btn-id="598"
          >是，并取消考试</el-button
        >
        <el-button type="primary" @click="unlockUserAndCancelExam('N')" data-btn-id="599"
          >是</el-button
        >
      </span>
    </el-dialog>
    <!--添加考试弹窗-->
    <el-dialog
      title="添加考试"
      :visible.sync="addTestDialog.visible"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :destroy-on-close="true"
    >
      <add-test-dialog
        :userList="selectionList"
        @refreshList="refreshData()"
        @close="addTestDialog.visible = false"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import debounce from "lodash.debounce";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { Action } from "vuex-class";
import { DepartmentService } from "~/services/management-service/department.service";
import { UserService } from "~/services/management-service/user.service";
import { LoginService } from "~/services/management-service/login.service";
import BatchAllotRole from "~/components/system-manage/user-manage/batch-allot-role.vue";
import AllotRole from "~/components/system-manage/user-manage/allot-role.vue";
import BatchImport from "~/components/system-manage/user-manage/batch-import.vue";
import FacilityManage from "~/components/system-manage/user-manage/facility-manage.vue";
import DepartmentTree from "~/components/system-manage/department-tree.vue";
import AddUser from "~/components/system-manage/user-manage/add-user.vue"; // 新增/修改用户
import AddManagement from "~/components/system-manage/user-manage/add-management.vue"; // 在职管理
import AddOrganize from "~/components/system-manage/user-manage/add-organize.vue";
import ModifyOrganize from "~/components/system-manage/user-manage/modify-organize.vue";
import BatchCollectorLevel from "~/components/system-manage/user-manage/batch-collector-level.vue";
import BatchFacility from "~/components/system-manage/user-manage/batch-facility.vue";
import DataTree from "~/components/common/data-tree.vue";
import { OPERATION_TYPE, CALL_ASSIST_TYPE } from "~/config/enum.config";
import { NetService } from "~/utils/net.service";
import app from "~/config/app.config";
import { managementService, commonService } from "~/config/server";
import { RoleService } from "~/services/management-service/role.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { WorkforceService } from "~/services/management-service/workforce-manage.service";
import { jobStatusOptions } from "~/config/dictionaries/dictionaries.config";
import AddTestDialog from "~/pages/system-manage/components/add-test-modal.vue";

@Auth(13)
@Layout("workspace")
@Component({
  components: {
    DepartmentTree,
    FacilityManage,
    AllotRole,
    BatchAllotRole,
    BatchImport,
    AddUser,
    AddManagement,
    AddOrganize,
    ModifyOrganize,
    BatchCollectorLevel,
    BatchFacility,
    DataTree,
    AddTestDialog,
  },
})
export default class UserManage extends Vue {
  @Dependencies(WorkforceService) private workforceService: WorkforceService;
  @Dependencies(DepartmentService)
  private departmentService: DepartmentService;
  @Dependencies(UserService)
  private userService: UserService;
  @Dependencies(LoginService)
  private loginService: LoginService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Dependencies(RoleService)
  private roleService: RoleService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;
  @Action
  private getDepartmentList;
  @Action
  private getCompanyList;

  private jobStatusList = jobStatusOptions;
  private openkeys: any = [];
  private deptNameKeyWork = "";
  private jlbOptions: any = [];
  // 页面按钮类型
  private operationType: any = OPERATION_TYPE;
  private departmentData: any = [];
  private userDataSet: any[] = [];
  private countLimit: boolean = false;
  private fitleValue: any = {
    value: "",
    type: "",
    code: "",
  };
  private userModel: any = {
    userName: "",
    userNameValue: "",
    realNameValue: "",
    realName: "",
    employeeNumber: "",
    employeeNumberValue: "",
    roleIds: "",
    caseSwitch: "",
    callAssistTypeList: [],
    userStatus: "",
    deptCode: "",
    modules: "",
    userTypes: "",
    entryTime: "",
  };
  private rules: any = {
    userName: [{ required: false, message: "请输入登陆账号", trigger: "blur" }],
  };
  private userObj: any = {};
  private companyCode: any = "";
  private dialog: any = {
    modify: false,
    findMoreInfo: false,
    batchRole: false,
    roleAllot: false,
    facility: false,
    batchFacility: false,
    addUser: false,
    editOrganizeFlag: false,
    addOrganizeFlag: false,
    batchImportFlag: false,
    errorInfoFlag: false,
    someWithFlag: false,
  };
  private managementDialog: any = {
    modify: false,
  };
  private someWithModel: any = {
    someWithModel: "",
    deptId: undefined,
    userTypeCode: undefined,
    moduleCode: undefined,
    callAssistType: CALL_ASSIST_TYPE.NO_ASSIST,
    caseSwitch: undefined,
    proportion: undefined,
    jobLabel: "",
    loginWay: "",
  };
  private editdata: any = {};
  private selectionList: any[] = [];
  private userList: any = [];
  private deptId: string = "";
  private dept: any = "";
  private deptCode: any = "";
  private openModel: any = {
    userIds: [],
    caseSwitch: "",
  };
  private errorNum = 0;
  private parentList: any = [];
  private roleDataSet: any = [];
  private personnelType: any = [];
  private module: any = [];
  private departmentList: any = [];

  // 解锁弹窗对象
  private unlockDialog: any = {
    visible: false,
    currentScope: {},
  };

  // 添加考试弹窗对象
  private addTestDialog: any = {
    visible: false,
  };

  private handleSearchKeywordDebounce = debounce((value) => {
    this.handleSearchKeyword(value);
  }, 500);

  /**
   * 上传路径
   */
  private get uploadUrl() {
    const url = `${app.url.server}/${NetService.generateRequestUrl(
      managementService.userController.upload
    )}`;
    return url.replace(/\/\//g, "/");
  }

  /**
   * 下载路径
   */
  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.getFileByName,
        window.encodeURI(app.downloadFileName.userManage)
      ),
    ].join("/");
  }

  private resetData() {
    this.userModel = {
      userName: "",
      userNameValue: "",
      realNameValue: "",
      realName: "",
      employeeNumber: "",
      employeeNumberValue: "",
      callAssistTypeList: [],
      roleId: "",
      caseSwitch: "",
      userStatus: "",
      deptCode: this.userModel.deptCode,
      module: "",
      userType: "",
      entryTime: "",
    };
  }

  private handleClickRefresh() {
    this.querySuDepartmentGet({ isFlush: 1, isNeedTree: 1 });
  }

  private searchKeyword(text, data) {
    const reg = new RegExp(this.deptNameKeyWork, "i");
    const html = text.replace(
      reg,
      `<span style="background: #e79939;">${this.deptNameKeyWork}</span>`
    );
    return html + `（${data.deptUserCount}）`;
  }

  private handleSearchKeyword(value) {
    if (value !== "") {
      const data = this.searchTree(this.departmentData, this.deptNameKeyWork);
      this.openkeys = data;
    }
  }

  private searchTree(tree, keyword, path = []) {
    const results: any = [];

    tree.forEach((node, index) => {
      const currentNodePath: any = [...path, index];

      // 检查当前节点的属性值是否包含关键字
      if (
        typeof node.deptName === "string" &&
        node.deptName.includes(keyword)
      ) {
        results.push(node.id);
      }

      // 如果当前节点有子节点，递归搜索子节点
      if (Array.isArray(node.children)) {
        const childResults: any = this.searchTree(
          node.children,
          keyword,
          currentNodePath
        );
        results.push(...childResults);
      }
    });

    return results;
  }

  private someWith() {
    if (this.selectionList.length === 0) {
      this.$message.error("至少选择一个用户！");
      return;
    }
    this.someWithModel = {};
    this.dialog.someWithFlag = true;
  }

  private commitSomeSet() {
    const userIdList: number[] = [];
    const deptId: any = this.$refs["deptId-item"];

    this.someWithModel = Object.entries(this.someWithModel).reduce(
      (acc, item) => {
        const [key, val] = item;
        if (
          val === undefined ||
          val === null ||
          val === "" ||
          (Array.isArray(val) && val?.length === 0)
        ) {
          return acc;
        }
        acc[key] = val;
        return acc;
      },
      {}
    );

    if (Object.keys(this.someWithModel).length < 1) {
      this.$message.error("至少修改一项！");
      return;
    }
    const {
      deptId: departmentId,
      userTypeCode,
      moduleCode,
      caseSwitch,
      proportion,
      isAdmin,
      userStatus,
      callAssistType,
      jobLabel,
      loginWay,
    } = this.someWithModel;
    const tipsFeilds = [
      departmentId ? "组织机构 " : "",
      userTypeCode ? "人员类型 " : "",
      moduleCode ? "模块 " : "",
      caseSwitch ? "分案开关 " : "",
      proportion ? "分案系数 " : "",
      typeof isAdmin === "number" ? "是否管理员 " : "",
      userStatus ? "状态 " : "",
      callAssistType ? "坐席辅助类型" : "",
      jobLabel ? "作业标签" : "",
      loginWay ? "登录方式" : "",
    ];
    const tips = `是否确认批量修改:
    ${tipsFeilds.filter((item) => item).join()}`;
    this.$confirm(tips, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.selectionList.map((item) => {
        userIdList.push(item.id);
      });
      const params: any = {
        ...this.someWithModel,
        userIdList,
      };
      const [checkedNodes] = deptId.getCheckedNodes();
      if (checkedNodes) {
        params.deptId = checkedNodes.value;
      }
      this.workforceService.batchUpdateUsers(params).subscribe((res) => {
        if (!res) {
          this.$message.success("成功！");
          this.dialog.someWithFlag = false;
          this.refreshData();
          const ref: any = this.$refs["data-box"];
          ref.$refs["table"].clearSelection(); // 清空子组件table里的选中项
          this.$nextTick(() => {
            this.selectionList = [];
          });
          return;
        }
        this.$message.error("失败");
      });
    });
  }

  private created() {
    this.getRoleList();
    this.getJlbOptions();
  }

  private getJlbOptions() {
    this.constantConfigService
      .queryConstant({ parentParamCode: "jlb" })
      .subscribe((res) => {
        if (Array.isArray(res?.content)) {
          // 写死清空内容
          const item = {
            paramCode: "clear",
            paramName: "清空内容",
          };
          this.jlbOptions = [...res.content, item];
        }
      });
  }

  private openBatchAllotRole() {
    this.$nextTick(() => {
      const ref: any = this.$refs["batch-allot-role"];
      if (ref) {
        ref.refresh();
      }
    });
  }

  private openAllotRole() {
    this.$nextTick(() => {
      const allotRole: any = this.$refs["allot-role"];
      if (allotRole) {
        allotRole.refreshData();
        allotRole.refreshList();
      }
    });
  }

  private refresh(formName) {
    this.$nextTick(() => {
      const form: any = this.$refs[formName];
      form?.refresh();
    });
  }

  /**
   * 获取角色列表
   */
  private getRoleList() {
    this.roleService.getAllRolesList().subscribe((data) => {
      this.roleDataSet = Array.isArray(data) ? data : [];
    });
    this.constantConfigService
      .queryConstant({ parentParamCode: "personnelType", paramStatus: 1 })
      .subscribe((res) => {
        this.personnelType = Array.isArray(res.content) ? res.content : [];
      });
    this.constantConfigService
      .queryConstant({ parentParamCode: "module", paramStatus: 1 })
      .subscribe((res) => {
        this.module = Array.isArray(res.content) ? res.content : [];
      });
  }

  private closeAddOrg() {
    this.dialog.addOrganizeFlag = false;
    this.parentList = [];
  }

  private closeModOrg() {
    this.dialog.editOrganizeFlag = false;
    this.parentList = [];
  }
  /**
   * 修改用户
   */
  private edit(row) {
    this.operationType.DEFAULT = "OPERATION_EDIT";
    const expertiseAreas = row.expertiseAreas
      ? row.expertiseAreas?.split(",")
      : [];
    this.userObj = { ...row, expertiseAreas };
    this.dialog.modify = true;
  }
  /**
   * 修改机构open事件(获取机构)
   */
  private getOragnize() {
    this.$nextTick(() => {
      const edit: any = this.$refs["edit"];
      edit?.refresh();
    });
  }

  private dialogOpen(row) {
    this.$nextTick(() => {
      const addUser: any = this.$refs["add-dept"];
      addUser?.refresh(row);
    });
  }
  /**
   * 添加考试
   */
  private addTest() {
    if (this.selectionList.length === 0) {
      this.$message.error("至少选择一个在职用户！");
      return;
    }

    const isDimission = this.selectionList.some(
      (item) => item.userStatus === "DIMISSION"
    );
    if (isDimission) {
      this.$message.error("选择的用户不能包含离职用户");
      return;
    }

    const isOnJob = this.selectionList.some(
      (item) => item.userStatus === "ONTHEJOB"
    );
    if (!isOnJob) {
      this.$message.error("选择的用户，至少有一条是在职用户");
      return;
    }
    this.addTestDialog.visible = true;
  }
  /**
   * 重置密码
   */
  private resetClick(scope, type) {
    if (type === 1 && this.selectionList.length === 0) {
      this.$message("请选择要操作的用户");
      return;
    }
    const userIds =
      type === 0 ? [scope.row.id] : this.selectionList.map((item) => item.id);
    const msgText =
      type === 0
        ? `您确定要对用户${scope.row.userName}重置密码吗?`
        : "您确定对选中的用户重置密码吗?";
    this.$confirm(msgText, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.userService
          .modifyUserPassword({
            userIds,
          })
          .subscribe((data) => {
            this.$message.success("重置密码成功");
          });
      })
      .catch(() => {
        this.$message({
          type: "info",
          message: "已取消重置",
        });
      });
  }
  /**
   * 删除
   */
  private deleteUser(scope) {
    this.$confirm("您确定要执行该操作吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.userService.delUser(`${scope.row.id}`).subscribe((res) => {
          this.refreshData();
        });
      })
      .catch(() => {
        return false;
      });
  }
  /**
   * 解锁二次弹窗
   */
  private unlockUserDouble(scope) {
    this.unlockDialog.visible = true;
    this.unlockDialog.currentScope = scope.row;
  }
  /**
   * 解锁
   * cancelExam Y：解锁账号取消考试，N：只是解锁账号
   */
  private unlockUserAndCancelExam(cancelExam) {
    this.userService
      .unlockUser({ userId: this.unlockDialog.currentScope.id, cancelExam })
      .subscribe((data) => {
        if (typeof data !== "number") {
          this.$message.success("操作成功！");
          this.unlockDialog.visible = false;
          this.unlockDialog.currentScope = {};
          this.refreshData();
        }
      });
  }

  /**
   * 批量分配角色
   */
  private batchRoleClick() {
    if (this.selectionList.length === 0) {
      this.$alert("请选择要分配角色的用户", "提示", {
        confirmButtonText: "确定",
      });
    } else {
      this.dialog.batchRole = true;
    }
  }
  /**
   * 批量导入
   */
  private batchImport() {
    this.dialog.batchImportFlag = true;
  }
  /**
   * 批量设备管理
   */
  private batchDeviceManage() {
    if (this.selectionList.length === 0) {
      this.$message("请选择要操作的用户");
    } else {
      this.dialog.batchFacility = true;
    }
  }

  private onClickAdd() {
    this.dialog.addUser = true;
    this.operationType.DEFAULT = "OPERATION_ADD";
    this.$nextTick(() => {
      const add: any = this.$refs.dept;
      if (add) {
        add.easyParams.userStatus = "ONTHEJOB";
        add.easyParams.isAdmin = "0";
        add.easyParams.caseSwitch = "CLOSE";
        add.easyParams.callAssistType = CALL_ASSIST_TYPE.NO_ASSIST;
        add.easyParams.loginWay = "FACE";
        add.refresh();
      }
    });
  }

  private onClickManagement() {
    if (this.selectionList.length && this.selectionList.length > 0) {
      const res = this.selectionList.every(
        (item) => item.userStatus === "ONTHEJOB"
      );
      if (this.selectionList.length <= 50) {
        if (res) {
          this.managementDialog.modify = true;
        } else {
          this.$message.warning("所选用户中包含离职员工，不可进行在职管理。");
        }
      } else {
        this.$message.warning("选择用户不能大于50 !");
      }
    } else {
      this.$message.warning("请选择用户!");
    }
  }

  /**
   * 批量开启分案
   */
  private batchOpenClick() {
    if (this.selectionList.length === 0) {
      this.$alert("请选择要批量开启分案的用户", "提示", {
        confirmButtonText: "确定",
      });
    } else {
      this.openModel.userIds = this.selectionList.map((v) => v.id);
      this.openModel.caseSwitch = "OPEN";
      this.userService.batchCaseSwitch(this.openModel).subscribe((data) => {
        this.$message.success("开启成功!");
        this.refreshData();
      });
    }
  }
  /**
   * 批量关闭分案
   */
  private batchCloseClick() {
    if (this.selectionList.length === 0) {
      this.$alert("请选择要批量关闭分案的用户", "提示", {
        confirmButtonText: "确定",
      });
    } else {
      this.openModel.userIds = this.selectionList.map((v) => v.id);
      this.openModel.caseSwitch = "CLOSE";
      this.userService.batchCaseSwitch(this.openModel).subscribe((data) => {
        this.$message.success("关闭成功!");
        this.refreshData();
      });
    }
  }

  private querySuDepartmentGet(params) {
    this.departmentService.dataAuthTree(params).subscribe(
      (data) => {
        if (Array.isArray(data?.data)) {
          this.departmentList = data.data;
          const list = this.$common.generateTreeData(data.data || [], {
            keyName: "id",
            parentKeyName: "parentId",
          });

          const newList =
            list.length > 1
              ? list.map((item) => {
                  return {
                    ...item,
                    isRoot: true,
                  };
                })
              : list;
          this.departmentData = newList;
        }
      },
      (err) => console.log(err)
    );
  }

  private mounted() {
    this.querySuDepartmentGet({ isFlush: 0, isNeedTree: 1 });
    this.refreshData();
  }

  private refreshData() {
    this.selectionList = [];
    const params = {
      ...this.userModel,
      entryTime: this.userModel.entryTime
        ? new Date(this.userModel.entryTime)
            .toLocaleDateString()
            .replace(/\//g, "-")
        : "",
    };
    Object.keys(params).map((item) => {
      if ((params[item] && params[item].length === 0) || params[item] === "") {
        delete params[item];
      }
    });
    this.userService
      .getAllUsersData(params, this.pageService)
      .subscribe((data) => {
        if (Array.isArray(data)) {
          this.userDataSet = data;
          this.companyCode = data[0] ? data[0].companyCode : "";
        }
      });
  }

  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split("\n").filter((i) => i);
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    if (!list || !list.length) {
      return;
    }
    this.userModel[this.fitleValue.type] = ["批量数据"];
    this.userModel[this.fitleValue.code] = list;
    this.userModel[this.fitleValue.code.replace("List", "")] = "";
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = "";
  }

  /**
   * 点击获取机构id
   */
  private onChange(value) {
    this.userModel.deptCode = value.deptCode;
    this.deptId = value.id;
    this.dept = value;
    this.pageService.reset();
    this.refreshData();
  }

  private handleNodeExpand(data) {
    const arr: any = this.openkeys;
    arr.push(data.id);
    this.openkeys = Array.from(new Set(arr));
  }

  private handleNodeCollapse(data) {
    if (this.deptNameKeyWork !== "") {
      const item = this.findObjectById(this.departmentData, data.id);
      const ids = this.searchTree(item.children, this.deptNameKeyWork);
      const ids1 = [...ids, data.id];
      if (Array.isArray(ids1) && ids1.length > 0) {
        ids1.forEach((v) => {
          const index = this.openkeys.indexOf(v);
          if (index !== -1) {
            this.openkeys.splice(index, 1);
          }
        });
      } else {
        const index = this.openkeys.indexOf(data.id);
        if (index !== -1) {
          this.openkeys.splice(index, 1);
        }
      }
    } else {
      const index = this.openkeys.indexOf(data.id);
      if (index !== -1) {
        this.openkeys.splice(index, 1);
      }
    }
  }

  private findObjectById(tree, id) {
    for (const node of tree) {
      if (node.id === id) {
        return node;
      }

      if (Array.isArray(node.children)) {
        const foundInChildren = this.findObjectById(node.children, id);
        if (foundInChildren !== undefined) {
          return foundInChildren;
        }
      }
    }
    return undefined;
  }

  private onEdit(value) {
    this.getParents(this.departmentData);
    this.dialog.editOrganizeFlag = true;
    this.editdata = { ...value };
  }
  private onAdd(value) {
    this.userModel.deptCode = value.deptCode;
    this.deptId = value.id;
    if (Object.keys(value).length !== 0) {
      this.dept = value;
    }
    this.getParents(this.departmentData);
    this.dialogOpen(this.dept);
    this.dialog.addOrganizeFlag = true;
  }
  /**
   * 获取父级菜单
   */
  private getParents(arr) {
    for (const item of arr) {
      this.parentList.push({
        id: item.id,
        deptName: item.deptName,
        parentId: item.parentId,
        deptType: item.deptType,
      });
      if (item.children) {
        this.getParents(item.children);
      }
    }
  }
  /**
   * 移除机构
   */
  private onDelete(value) {
    this.$confirm("此操作将永久删除该组织机构, 是否继续?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.departmentService
          .deleteDepartment(`${value.id}`)
          .subscribe((data) => {
            this.dept = "";
            this.querySuDepartmentGet({ isFlush: 0, isNeedTree: 1 });
          });
      })
      .catch(() => {
        return false;
      });
  }
  /**
   * 错误提醒返回
   */
  private backImport() {
    this.dialog.errorInfoFlag = false;
  }

  private dropdownClickHandle(command) {
    switch (command) {
      case "takeBack('addUser')":
        this.userObj = {};
        this.onClickAdd();
        break;
      case "takeBack('management')":
        this.onClickManagement();
        break;
    }
  }
}
</script>

<style lang="less" scoped>
.el-icon-warning {
  color: #fa9227;
}
.dialog-footer {
  text-align: right;
  margin-top: 10px;
  .el-button {
    &.bg-c-white {
      background-color: #fff;
      color: #20a0ff;
    }
  }
}

.page.user-manage {
  .custom-tree-node {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 14px;
    padding-right: 8px;
  }

  .col-span-2 {
    padding: 0;
  }
  .add-org {
    display: flex;
    padding: 10px 5px;
    border-bottom: solid 1px #e4e4e4;

    button {
      margin-left: 10px;
    }
  }
  .org-tree {
    border: solid 1px #e4e4e4;
    height: 800px;
    overflow-y: scroll;
    .treeContent {
      width: 350px;
    }
  }
}
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none !important;
  }
  .el-select-dropdown {
    display: none !important;
  }
}
.el-icon-refresh-right {
  cursor: pointer;
  font-size: 18px;
  padding: 4px 1px 0 0;
}

.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
</style>
