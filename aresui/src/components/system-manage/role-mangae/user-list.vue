<!--用户列表-弹窗-->
<template>
  <section class="component user-list">
    <data-form :model="model" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="用户名" prop="userNames">
          <el-input type="textarea" :rows="1" v-model="model.userNames"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="realNames">
          <el-input type="textarea" :rows="1" v-model="model.realNames"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="userStatus">
          <el-select v-model="model.userStatus">
            <el-option label="在职" value="ONTHEJOB"></el-option>
            <el-option label="离职" value="DIMISSION"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <div class="shuttleBox">
    <div>
      <el>未选择：</el>
      <data-box :data="dataSet" :selectionList.sync="selectionList" rowKey="id" @onPageChange="refreshData"
      :page="pageService" :style="{ width: '425px' }">
      <template slot="columns">
        <el-table-column label="用户名" prop="userName" width="77px" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="姓名" prop="realName" width="78px"  show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="所属机构" prop="deptName" width="78px" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="状态" prop="userStatus" width="77px">
          <template slot-scope="scope">
            <span>{{ scope.row.userStatus === "ONTHEJOB" ? "在职" : scope.row.userStatus === "DIMISSION" ? "离职" :
                ""
            }}</span>
          </template>
        </el-table-column>
      </template>
    </data-box>
    </div>
    <div class="buttontext">
      <el-button class="buttonprimary" type="text" size="mini" plain @click="addDelRole">添加 》</el-button>
      <el-button class="buttonprimary" size="mini" type="text" plain @click="batchDelRole">《 删除</el-button>
    </div>
    <div>
      <el>已选择：</el>
      <data-box :data="dataSets" :selectionList.sync="selectionLists" rowKey="id" @onPageChange="refreshData"
      :page="pageServices" :style="{ width: '425px' }">
      <template class="templatedata" slot="columns">
        <el-table-column label="用户名" prop="userName" width="77px" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="姓名" prop="realName" width="78px" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="所属机构" prop="deptName" width="78px" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
        </el-table-column>
        <el-table-column label="状态" prop="userStatus" width="77px" :min-width="$helper.getColumnWidth(2)">
          <template slot-scope="scope">
            <span>{{ scope.row.userStatus === "ONTHEJOB" ? "在职" : scope.row.userStatus === "DIMISSION" ? "离职" :
                ""
            }}</span>
          </template>
        </el-table-column>
      </template>
    </data-box>
    </div>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { StorageService } from "~/utils/storage.service";
import DataForm from "~/components/common/data-form.vue";
import DataBox from "~/components/common/shuttle-box.vue";
import { Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { PageServices } from "~/utils/page.services";
import { UserService } from '~/services/management-service/user.service';
import { RoleService } from '~/services/management-service/role.service';
import { Prop } from 'vue-property-decorator';

@Component({
  components: {
    DataBox
  }
})
export default class UserList extends Vue {
  public table: any;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(PageServices) private pageServices: PageServices;
  @Dependencies(UserService) private userService: UserService;
  @Dependencies(RoleService) private roleService: RoleService;

  @Prop({ required: true }) private roleId: string;

  private model: any = {
    roleId: '',
    userNames: '',
    realNames: '',
    userStatus: '',
    isHaveRole: false,
  };
  private isHaveRole: any = false;
  private dataSet: any[] = [];
  private dataSets: any[] = [];
  private selectionList: any = [];
  private selectionLists: any = [];
  private countLimit: boolean = false

  private refresh(id) {
    this.model = {
      ...this.model,
        isHaveRole:false,
        realNames: '',
        userNames: '',
        userStatus: '',
        roleId: id
      }
    this.selectionList = []
    this.selectionLists = []
    this.refreshData()
  }

  private refreshData() {
    let params: any = {};
    Object.keys(this.model).map((item) => {
      if (this.model[item] !== undefined && this.model[item].length !== 0 && this.model[item] !== '') {
        params[item] = this.model[item];
      }
    });
    if (params.userNames) {
      params = {
        ...params,
        isHaveRole:false,
        userNames: params.userNames.split("\n")
      }
    };
    if (params.realNames) {
      params = {
        ...params,
        isHaveRole:false,
        realNames: params.realNames.split("\n")
      }
    }
    this.userService.queryAllUsers(params, this.pageService).subscribe(data => {
      this.dataSet = data;
      const arr: any[] = []
      data.forEach(item => {
        if (item.isChosen === '1') {
          this.selectionList.push(item)
        }
      });
    })

    this.userService.queryAllUsers({...params,isHaveRole:true,}, this.pageServices).subscribe(data => {
      this.dataSets = data;
      const arr: any[] = []
      data.forEach(item => {
        if (item.isChosen === '1') {
          this.selectionLists.push(item)
        }
      });
    })

  }

  // 用户列表添加
  private addDelRole() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择要添加的用户");
    } else {
      const adduser = this.$createElement;
      this.$msgbox({
        title: '添加',
        message: adduser('p', [
          adduser('span', '确定添加所选择用户?')
        ]),
        showCancelButton: true,
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        beforeClose: (action, instance, done) => {
          if (action === 'confirm') {
            instance = {
              ...instance,
              confirmButtonLoading: true,
              confirmButtonText: '执行中...'
            }
            const userIds = this.selectionList.map(item => item.id);
            const params = {
              isHaveRole: this.isHaveRole,
              roleId: this.roleId,
              userIds,

            }

            this.roleService.addUserRole(params).subscribe(res => {
              instance.confirmButtonLoading = false;
              if (res === '') {
                this.refreshData()
                done();
                this.$message.success("添加成功");
                this.selectionList = []
              } else {
                this.refreshData()
                done();
                this.$message.error("添加失败");
              }
            })
          } else {
            done();
          }
        }
      }).catch(() => {
        return false
      })
    }
  }

  private batchDelRole() {
    if (this.selectionLists.length === 0) {
      this.$message.info("请选择要删除的用户");
    } else {
      this.$confirm("确定删除所选择的用户？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        const userIds = this.selectionLists.map(item => item.id);
        const params = {
          roleId: this.roleId,
          userIds:[...userIds]
        }

        this.roleService.delUserRole(params).subscribe(res => {
          if(res === ''){
            this.$message.success("删除成功");
            this.refreshData()
            this.selectionLists = []
          }
        })
      }).catch(() => {
        return false
      })
    }
  }
}

</script>

<style lang="less" scoped>
.addbutton {
  width: 40px;
  height: 26px;
  margin: auto;
  background-color: #3582fb;
  color: #ffffff;
  padding-top: 5px;
}
.shuttleBox{
  display: flex;
}
.buttontext{
  width: 85px;
  margin-top:50px;
  el-button{
    margin: 0;
  }
  .buttonprimary{
    width: 70px;
    margin-top: 30px;
    background: #b3d8ff;
    margin-left: 0px;
  }
}
</style>
