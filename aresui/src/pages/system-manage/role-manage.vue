<template>
  <!--角色管理-->
  <section class="page role-manage">
    <data-form :model="roleModel" @onSearch="refreshData" @handleResetForm="handleResetForm" :page="pageService">
      <template slot="inputs">
        <el-form-item label="角色名称：" prop="roleNames">
          <el-select
          :popper-append-to-body="false"
          collapse-tags
          multiple
          v-model.trim="roleModel.roleNamesSel"
          v-if="roleModel.roleNamesSel && roleModel.roleNamesSel.length"
          @remove-tag="handleTagRemove('roleNames')"
        />
        <el-input v-model.trim="roleModel.roleNames" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="handleClickFormBatch('roleNames')"
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="角色状态：" prop="roleStatus">
          <el-select v-model="roleModel.roleStatus" placeholder="请选择" clearable>
            <el-option v-for="{index,name,code} in $dict.getDictData('CommonState')" :key="index" :label="name" :value="code"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="roleDataSet" :selectionList.sync="selectionList" rowKey="id" @onPageChange="refreshData" :page="pageService">
      <template slot="buttons">
        <el-button @click="roleObj = {},dialog.modify = true" v-auth="12001">新增角色</el-button>
        <el-button @click="handleClickBatchAdjust" :disabled="this.selectionList.length === 0" v-auth="25147001074">批量调整</el-button>
      </template>
      <template slot="columns">
        <!--数据列区域-->
        <el-table-column label="操作" :min-width="$helper.getOperateWidth(3)">
          <template slot-scope="scope">
            <el-button type="text" @click="roleObj = {...scope.row},dialog.modify = true" v-auth="12002">修改</el-button>
            <el-button type="text" @click="openModule(scope.row)" v-auth="12005">设置权限</el-button>
            <el-button type="text" @click="roleObj = {...scope.row},dialog.list = true" v-auth="12003">用户列表</el-button>
            <el-button type="text" @click="handleClickCopy(scope.row)" v-auth="25147001073">复制</el-button>
            <el-button type="text" @click="delRole(scope.row)" v-auth="12004">删除</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="roleName" label="角色名称" :min-width="$helper.getColumnWidth(4)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="description" label="角色描述" :min-width="$helper.getColumnWidth(5)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="roleStatus" label="状态" :formatter="(row) => $filter.dictConvert(row.roleStatus,'CommonState')" :min-width="$helper.getColumnWidth(2)">
        </el-table-column>
        <el-table-column prop="operatorRealName" label="创建人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" :formatter="(row) => $filter.dateTimeFormat(row.createTime)" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
        <el-table-column prop="updateRealName" label="更新人" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" :formatter="(row) => $filter.dateTimeFormat(row.updateTime)" :min-width="$helper.getColumnWidth(6)">
        </el-table-column>
      </template>
    </data-box>

    <el-dialog
      :visible.sync="dialog.noMatch"
      width="500px"
      @close="dialog.noMatch = false"
    >
      <span>筛选未匹配角色名称：{{ noMatchRule }}</span>
      <span slot="footer" class="dialog-footer">
        <el-button type="primary" @click="dialog.noMatch = false">确 定</el-button>
      </span>
    </el-dialog>

    <batch-config-modal
      ref="batchConfigModal"
      @handleBatchConfigConfirm="handleBatchConfigConfirm"
    />

    <!-- 复制弹窗 -->
    <copy-modal
      ref="copy-modal"
      :sourceRoleId="roleObj.id"
      @handleCopyModalConfirm="handleCopyModalConfirm"
    />

    <!--用户列表弹框-->
    <el-dialog title="用户列表" :center="true" :visible.sync="dialog.list" height="540px" width="1010px" @open="$nextTick(()=>$refs['user-list'].refresh(roleObj.id))">
      <user-list ref="user-list" :roleId="roleObj.id"></user-list>
    </el-dialog>

    <!--新增/修改角色弹出框-->
    <el-dialog :title="Object.keys(roleObj).length !== 0?'修改角色':'新增角色'" :visible.sync="dialog.modify" width="500px" @open="$nextTick(() => $refs['modify-role'].refresh())">
      <modify-role :roleData="roleObj" @close="dialog.modify = false" @refreshList="refreshData" ref="modify-role"></modify-role>
    </el-dialog>

    <!--角色模块权限弹出框-->
    <el-dialog
      :title="
        isBatchAdjustModal
          ? '批量调整'
          : '【' + roleObj.roleName + '】' + '角色模块权限'
      "
      :center="true"
      :visible.sync="dialog.module"
      width="1000px"
      :close-on-press-escape="false"
      @close="closeDialog"
    >
      <module-permission
        v-if="dialog.module"
        ref="module-permission"
        :roleId="isBatchAdjustModal ? undefined : roleObj.id"
        :selectionList="this.selectionList"
        :authType="authType"
        :configText="configText"
        :isBatchAdjustModal="isBatchAdjustModal"
        @emitSubmitSuccess="() => refreshData()"
        @close="dialog.module = false"
      />
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Ref, Watch } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import { RoleService } from '~/services/management-service/role.service';
import { PageService } from '~/utils/page.service';
import { CommonService } from "~/utils/common.service";
import BatchConfigModal from "~/components/batch-config-modal/index.vue";
import ModifyRole from '~/components/system-manage/role-mangae/modify-role.vue';
import ModulePermission, { rootMenuIds } from '~/components/system-manage/role-mangae/module-permission.vue';
import UserList from '~/components/system-manage/role-mangae/user-list.vue';
import copyModal from '~/components/system-manage/role-mangae/components/copy-modal.vue'
import { namespace } from 'vuex-class';
import { PageServices } from "~/utils/page.services";


const systemModule = namespace('system-manage')

@Auth(12)
@Layout('workspace')
@Component({
  components: {
    copyModal,
    ModulePermission,
    ModifyRole,
    UserList,
    BatchConfigModal,
  },
})
export default class RoleManage extends Vue {
  @Dependencies(RoleService) private roleService: RoleService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(PageServices) private pageServices: PageServices;

  @systemModule.Getter private systemMenus: any[];
  @systemModule.Action private updateResource: () => void;

  @Ref("copy-modal") private copyModal!: any;
  @Ref("module-permission") private modulePermissionRef!: any;
  @Ref("batchConfigModal") private batchConfigModal!: any;


  private noMatchRule = '';
  private selectionList: any = [];
  private treeData: any = [];
  private roleModel: any = {
    roleNamesList: [],
    roleNamesSel: [],
    roleNames: '',
    roleStatus: '',
  };
  private roleDataSet: any[] = [];
  private roleObj: any = {};
  private dialog: any = {
    modify: false,
    module: false,
    list: false,
    noMatch: false,
  };
  private isBatchAdjustModal = false;
  private authType = "";
  private configText = "";

  @Watch("dialog.module") private changeModalVisible(newVal) {
    if (newVal) {
      this.getConfig();
    }
  }

  @Watch("dialog.list") private changeVisible(newVal) {
    if (!newVal) {
      this.pageServices.reset();
    }
  }

  private handleResetForm() {
    this.roleModel = {
      roleNamesList: [],
      roleNamesSel: [],
      roleNames: '',
      roleStatus: '',
    }
  }

  /**
   * 获取角色列表
   */
  private refreshData() {
    const params = {
      roleName: this.roleModel.roleNames,
      roleNames: this.roleModel.roleNamesList?.length ? this.roleModel.roleNamesList?.map((item)=> item.trim()) : [],
      roleStatus: this.roleModel.roleStatus,
    }
    this.roleService.getAllRoles(params, this.pageService)
    .subscribe(res => {
      const { data } = res;
      this.pageService.total = data.totalElements
        this.roleDataSet = Array.isArray(data.content) ? data.content : [];
        if (typeof res === 'object' && this.roleModel.roleNameList?.length) this.noMatchDialog(res);
      }
    );
  }

  private noMatchDialog(data) {
    const { roleNamesNotFind } = data;
    if (!roleNamesNotFind?.length) return;
    const noMatchArray: string[] = [];
    if (roleNamesNotFind) noMatchArray.push(roleNamesNotFind);
    this.noMatchRule = [...noMatchArray].join(',')
    this.dialog.noMatch = true;
  }

  private closeDialog() {
    this.modulePermissionRef.activeName = "buttonResource";
  }

  private getConfig() {
    this.roleService.getConfig("dataAuthSupport").subscribe((res) => {
      this.configText = res.data;
    });
  }

  private handleTagRemove(name) {
    this.roleModel.roleNamesList = [];
    this.roleModel.roleNamesSel = [];
  }

  private handleClickFormBatch(name) {
    this.batchConfigModal.batchConfigVisible = true;
    this.batchConfigModal.fitleValue.type = `${name}Sel`;
    this.batchConfigModal.fitleValue.title = "角色名称";
    this.batchConfigModal.fitleValue.code = `${name}List`;
  }

  private handleBatchConfigConfirm(list) {
    this.batchConfigModal.batchConfigVisible = false;
    this.roleModel[this.batchConfigModal.fitleValue.type] = [
      "批量数据",
    ];
    this.roleModel[this.batchConfigModal.fitleValue.code] =
      list;
    this.roleModel[
      this.batchConfigModal.fitleValue.code.replace("List", "")
    ] = "";
    this.batchConfigModal.fitleValue.value = "";
  }

  private openModule(row) {
    this.isBatchAdjustModal = false;
    this.roleObj = { ...row };
    this.refreshDate()
    .then((res: any) => {
      this.authType = res.dataAuth;
      this.dialog.module = true;
      this.$nextTick(() => {
        this.modulePermissionRef.checkedMenuIds = res.checkedMenuIds;
        this.modulePermissionRef.controlCheckedIds = res.controlCheckedIds;
        this.modulePermissionRef.quarantineIds = res.quarantineIds
      });
    }).catch(err => console.log(err));
  }

  private delRole(row) {
    this.$confirm("确定删除此角色吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.roleService.deleteRole({ id: row.id }).subscribe(res => {
        this.refreshData();
        this.updateResource();
      })
    }).catch(() => {
      return false
    })
  }

  private handleClickCopy(row) {
    this.copyModal.copyModalVisible = true;
    this.roleObj = { ...row };
  }

  private handleCopyModalConfirm(formValues) {
    this.roleService.roleCopy({ ...formValues }).subscribe((res) => {
      if (res !== 422 && res !== 500) {
        this.$message.success("操作成功");
        this.copyModal.copyModalVisible = false;
        this.refreshData();
      }
    });
  }

  private handleClickBatchAdjust() {
    if (this.selectionList.length === 0) {
      return this.$message("请勾选至少一个角色进行批量调整！");
    }
    this.isBatchAdjustModal = true;
    this.dialog.module = true;
  }

  private getAllTreeData() {
    const option = {
      keyName: "id",
      parentKeyName: "parent",
      sortKey: "resoSort"
    };
    return CommonService.generateTreeData(this.systemMenus, option);
  }

  private getRoleTreeData(data) {
    const option = {
      keyName: "id",
      parentKeyName: "parent",
      sortKey: "resoSort"
    };
    return this.$common.generateTreeData(data, option);
  }

  private refreshDate() {
    const res: Record<string, any> = {
      checkedMenuIds: [],
      controlCheckedIds: [],
      quarantineIds: [],
      dataAuth: '',
    };
    return new Promise<Record<string, any>>((resolve, reject) => {
      if (!this.roleObj.id) return reject();
      // 全部菜单数据
      this.treeData = this.getAllTreeData() || [];
      this.roleService.getAuth(this.roleObj.id).subscribe(
        (data) => {
          if (Array.isArray(data.resources)) {
            res.dataAuth = data.dataAuth;
            res.checkedMenuIds = data.resources
              .filter((x) => x.type !== "CONTROL" && x.type !== "BUTTON")
              .map((x) => x.id);

            res.controlCheckedIds = data.resources
              .filter((x) => x.type === "CONTROL")
              .map((x) => x.id);
            res.quarantineIds = data.resources
              .filter((x) => x.type === "BUTTON")
              .map((x) => x.id);

            // 用户权限菜单数据
            const tree = this.getRoleTreeData(data.resources) || [];
            const treeWithFirstMenu = tree?.reduce((p, c) => {
              if (rootMenuIds.includes(c?.id)) {
                return [...p, ...(c.children || [])]
              }
              return p
            }, tree);
            const treeDataWithFirstMenu = this.treeData.reduce((p, c) => [...p, ...(c.children || [])], this.treeData)
            // 当菜单的子级没有全部选择时，去掉父级的ID，避免选中父级
            treeWithFirstMenu.forEach((v) => {
              const obj = treeDataWithFirstMenu.find((i) => i.id === v.id);
              const bol = (obj?.children && v?.children && obj.children.length !== v.children.length) || rootMenuIds.includes(obj?.id);
              if (bol) {
                const index = res.checkedMenuIds.findIndex((c) => c === v.id);
                res.checkedMenuIds.splice(index, 1);
              }
            });
            resolve(res);
          } else {
            reject();
          }
        },
        () => reject()
      );
    });
  }

  private mounted() {
    this.refreshData();
    this.updateResource()
  }
}
</script>

<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
</style>
