<!-- 红警名单管理 -->
<template>
  <section class="page">
    <data-form :model="blacklistModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="电话号码：" prop="contValue">
          <el-input v-model="blacklistModel.contValue" type="number"></el-input>
        </el-form-item>
        <el-form-item label="单位名称：" prop="unitName">
          <el-input v-model.trim="blacklistModel.unitName" :maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="敏感类型：" prop="agilityType">
          <el-select v-model="blacklistModel.agilityType" clearable>
            <el-option v-for="item in agilityTypeList" :key="item.id" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="数据来源：" prop="fromSource">
          <el-select v-model="blacklistModel.fromSource" clearable>
            <el-option v-for="item in fromSourceList" :key="item.id" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="blacklist" :selectionList.sync="selectionList" @onPageChange="refreshData" :page="pageService" rowKey="id" ref="data-box">
      <template slot="buttons">
        <el-button @click="add" v-auth="2512001">新增</el-button>
        <el-button @click="del(selectionList)" v-auth="2512004">全选删除</el-button>
        <el-button @click="dialog.importFlag = true" v-auth="2512005">批量导入</el-button>
      </template>
      <template slot="columns">
        <el-table-column prop="contValue" label="电话号码" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="unitName" label="单位名称" :min-width="$helper.getColumnWidth(4)" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="agilityType" label="敏感类型" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            <span>{{getAgilityType(scope.row.agilityType)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fromSource" label="数据来源" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            <span>{{getFromSource(scope.row.fromSource)}}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdRealName" label="操作人" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="update(scope.row)" v-auth="2512002">编辑</el-button>
            <el-button type="text" @click="del([scope.row])" v-auth="2512003">删除</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增 / 编辑电话号码 -->
    <el-dialog :title="editTitle" :center="true" :visible.sync="dialog.editFlag" width="500px" @close="reset" :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false">
      <el-form :model="editModel" :rules="rules" ref="tel-form" label-width="100px">
        <el-form-item label="电话号码：" prop="contValue">
          <el-input v-model="editModel.contValue" type="number" :disabled="editTitle === '编辑电话号码'"></el-input>
        </el-form-item>
        <el-form-item label="单位名称：" prop="unitName">
          <el-input v-model.trim="editModel.unitName"></el-input>
        </el-form-item>
        <el-form-item label="敏感类型：" prop="agilityType">
          <el-select v-model="editModel.agilityType">
            <el-option v-for="item in agilityTypeList" :key="item.id" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="数据来源：" prop="fromSource">
          <el-select v-model="editModel.fromSource">
            <el-option v-for="item in fromSourceList" :key="item.id" :label="item.paramName" :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button class="bgf" @click="dialog.editFlag = false">取消</el-button>
        <el-button @click="save">确定</el-button>
      </div>
    </el-dialog>

    <!-- 批量导入 -->
    <el-dialog title="批量导入" :center="true" :visible.sync="dialog.importFlag" width="700px" :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false">
      <batch-import ref="import" @close="dialog.importFlag = false" @success="refreshData" accept=".xls, .xlsx" :uploadUrl="uploadUrl" :downloadUrl="downloadUrl" :showMsg="true"></batch-import>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { BlacklistService } from "~/services/management-service/blacklist-manage.service";
import { managementService, commonService } from "~/config/server";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { getAgentStatus } from "~/utils/call-center/call-help";
import BatchImport from "~/components/system-manage/user-manage/batch-import.vue";
import { NetService } from "~/utils/net.service";
import app from "~/config/app.config";

@Auth(2512)
@Layout("workspace")
@Component({
  components: {
    BatchImport
  }
})
export default class BlacklistManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(BlacklistService) private blacklistService: BlacklistService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;

  private blacklistModel: any = {
    contValue: "",
    unitName: "",
    agilityType: "",
    fromSource: ""
  };
  private agilityTypeList: any = [];
  private fromSourceList: any = [];
  private blacklist: any = [];
  private selectionList: any = [];
  private editTitle = "";
  private dialog = {
    editFlag: false,
    importFlag: false
  };
  private editModel = {
    contValue: "",
    unitName: "",
    agilityType: "",
    fromSource: ""
  };
  private rules = {
    contValue: [
      { required: true, message: "请输入电话号码" },
      { validator: this.$validator.phoneNumber, trigger: "blur" }
    ],
    unitName: [
      { required: true, message: "请输入公司名称", trigger: "blur" }
    ],
    agilityType: [
      { required: true, message: "请选择敏感类型", trigger: "change" }
    ],
    fromSource: [
      { required: true, message: "请选择数据来源", trigger: "change" }
    ]
  };
  private editId: any = "";

  /**
   * 上传路径
   */
  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(managementService.blacklistManageController.batchImport)
    ].join("/");
  }

  /**
   * 下载路径
   */
  private get downloadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(commonService.uploadFileController.getFileByName, window.encodeURI(app.downloadFileName.blackList))
    ].join("/");
  }

  /**
   * 获取敏感类型
   */
  private get getAgilityType() {
    return agilityType => {
      const idx = this.agilityTypeList.findIndex(item => item.paramCode === agilityType);
      return idx > -1 ? this.agilityTypeList[idx].paramName : "";
    }
  }

  /**
   * 获取数据来源
   */
  private get getFromSource() {
    return fromSource => {
      const idx = this.fromSourceList.findIndex(item => item.paramCode === fromSource);
      return idx > -1 ? this.fromSourceList[idx].paramName : "";
    }
  }

  private async created() {
    await this.getConstant();
    this.refreshData();
  }

  private refreshData() {
    this.blacklistService.queryBlacklist(this.blacklistModel, this.pageService).subscribe(res => {
      this.blacklist = Array.isArray(res) ? res : [];
    })
  }

  private getConstant() {
    return new Promise<void>(resolve => {
      const queryAgilityType = this.constantConfigService.queryConstant({ parentParamCode: "agilityType", paramStatus: 1 });
      const queryFromSource = this.constantConfigService.queryConstant({ parentParamCode: "fromSource", paramStatus: 1 });
      Promise.all([queryAgilityType, queryFromSource]).then(values => {
        values.forEach((value, index) => {
          value.subscribe(res => {
            if (index === 0) {
              this.agilityTypeList = Array.isArray(res.content) ? res.content : [];
            } else if (index === 1) {
              this.fromSourceList = Array.isArray(res.content) ? res.content : [];
            }
          })
        })
        resolve()
      })
    })
  }

  private add() {
    this.editTitle = "新增电话号码";
    this.dialog.editFlag = true;
  }

  private update(row) {
    this.editTitle = "编辑电话号码";
    this.editModel.contValue = row.contValue;
    this.editModel.unitName = row.unitName;
    this.editModel.agilityType = row.agilityType;
    this.editModel.fromSource = row.fromSource;

    this.dialog.editFlag = true;
    this.editId = row.id;
  }

  private save() {
    const form: any = this.$refs['tel-form'];
    form.validate(valid => {
      if (valid) {
        if (this.editTitle === "新增电话号码") {
          this.blacklistService.addBlacklist(this.editModel).subscribe(res => {
            this.refreshData();
            this.$message.success("新增成功");
            this.dialog.editFlag = false;
            this.reset();
          })
        } else if (this.editTitle === "编辑电话号码") {
          this.blacklistService.updateBlacklist({ id: this.editId, ...this.editModel }).subscribe(res => {
            this.refreshData();
            this.$message.success("编辑成功");
            this.dialog.editFlag = false;
            this.reset();
          })
        }
      }
    })
  }

  private reset() {
    const form: any = this.$refs['tel-form'];
    form.resetFields();
  }

  private del(list) {
    if (list.length === 0) {
      this.$message.info("请选择要删除的电话");
      return
    }
    this.$confirm("确定删除该记录吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      const ids = list.map(item => item.id).join(",");
      this.blacklistService.delBlacklist({ ids }).subscribe(res => {
        this.refreshData();
        this.$message.success("删除成功");
      })
    }).catch(() => {
      return false;
    })
  }
}
</script>

<style lang='less' scoped>
</style>
