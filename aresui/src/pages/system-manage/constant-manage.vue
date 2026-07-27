<!-- 常量配置管理 -->
<template>
  <section class="page constant">
    <data-form :model="constantModel" @onSearch="search">
      <template slot="inputs">
        <el-form-item label="常量代码：" prop="paramCode">
          <el-input v-model="constantModel.paramCode"></el-input>
        </el-form-item>
        <el-form-item label="常量名称：" prop="paramName">
          <el-input v-model.trim="constantModel.paramName"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="constantList" rowKey="id" :selectionList.sync="selectionList" @onPageChange="refreshData" :page="pageService" ref="data-box">
      <template slot="buttons">
        <el-button @click="addConstant()" v-auth="2514001">新增</el-button>
        <el-button @click="batchDelete()" v-auth="2514005">批量删除</el-button>
        <el-button v-show="constantHistory.length > 0" @click="backSup()">返回上级</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="常量代码" prop="paramCode" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="常量名称" prop="paramName" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="常量值" prop="paramValue" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="备注" prop="description" :min-width="$helper.getColumnWidth(4)" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作人" prop="operatorRealName" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作" :min-width="$helper.getOperateWidth(1)">
          <template slot-scope="scope">
            <el-button type="text" @click="updateConstant(scope.row)" v-auth="2514002">编辑</el-button>
            <el-button type="text" @click="deleteConstant([scope.row])" v-auth="2514003">删除</el-button>
            <el-button type="text" @click="querySubConstant(scope.row)" v-auth="2514004">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增 / 编辑常量 -->
    <el-dialog :title="dialogTitle" :center="true" :visible.sync="visibleDialog" width="500px" @close="clsoeDialog" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-form :model="constantForm" :rules="rules" ref="constant-form" label-width="100px">
        <el-form-item label="父级常量：" prop="parentParamCode" v-show="constantHistory.length > 0">
          <el-input v-model="constantForm.parentParamCode" :disabled="true" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item label="常量代码：" prop="paramCode">
          <el-input v-model="constantForm.paramCode" :disabled="isUpdate" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item label="常量名称：" prop="paramName">
          <el-input v-model.trim="constantForm.paramName" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item label="常量值：" prop="paramValue">
          <el-input v-model="constantForm.paramValue" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item label="备注：" prop="description">
          <el-input v-model.trim="constantForm.description" type="textarea" :rows="5" style="width: 90%;"></el-input>
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button class="bgf" @click="clsoeDialog">取消</el-button>
        <el-button @click="save">确定</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Watch } from "vue-property-decorator";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";

@Auth(2514)
@Layout("workspace")
@Component({
  components: {}
})
export default class ConstantManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;

  private constantModel: any = {
    paramCode: "",
    paramName: ""
  };
  private constantList: any = [];
  private selectionList: any = [];
  private dialogTitle = "";
  private visibleDialog = false;
  private constantForm: any = {
    id: "",
    parentParamCode: "",
    paramCode: "",
    paramName: "",
    paramValue: "",
    description: ""
  };
  private rules: any = {
    paramCode: [
      { required: true, message: "请输入常量代码", trigger: "blur" }
    ],
    paramName: [
      { required: true, message: "请输入常量名称", trigger: "blur" }
    ],
    paramValue: [
      { required: true, message: "请输入常量值", trigger: "blur" }
    ]
  };
  private isUpdate = false;
  private constantHistory: any = [];

  @Watch('constantModel.paramCode') private noBlankCode(newVal) {
    this.constantModel.paramCode = newVal.replace(/\s/g, '')
  }
  @Watch('constantForm.paramCode') private noBlankNewCode(newVal) {
    this.constantForm.paramCode = newVal.replace(/\s/g, '')
  }
  @Watch('constantForm.paramValue') private noBlankValue(newVal) {
    this.constantForm.paramValue = newVal.replace(/\s/g, '')
  }

  private created() {
    this.refreshData();
  }

  private search() {
    this.pageService.reset();
    this.refreshData();
  }

  private refreshData() {
    const params = {
      ...this.constantModel,
      parentParamCode: this.getParentCode()
    }
    this.constantConfigService.queryConstant(params, this.pageService).subscribe(res => {
      this.constantList = Array.isArray(res) ? res : [];
    })
    this.$nextTick(() => {
      const app: any = document.getElementById("app");
      if (app) {
        app.scrollTo({ top: 0, behavior: 'smooth' });
      }
    })
  }

  private querySubConstant(row) {
    this.constantHistory.push(row);
    this.constantModel = {
      paramCode: "",
      paramName: ""
    };
    this.pageService.reset();
    this.refreshData();
  }

  private getParentCode() {
    return this.constantHistory.length > 0 ? this.constantHistory[this.constantHistory.length - 1].paramCode : "";
  }

  private addConstant() {
    this.dialogTitle = "新增常量";
    this.isUpdate = false;
    this.visibleDialog = true;

    this.constantForm.parentParamCode = this.getParentCode();
  }

  private updateConstant(row) {
    this.dialogTitle = "编辑常量";
    this.isUpdate = true;
    this.visibleDialog = true;

    this.$nextTick(() => {
      this.constantForm.parentParamCode = this.getParentCode();
      this.constantForm.id = row.id;
      this.constantForm.paramCode = row.paramCode;
      this.constantForm.paramName = row.paramName;
      this.constantForm.paramValue = row.paramValue;
      this.constantForm.description = row.description;
    })
  }

  private backSup() {
    this.constantHistory.pop();
    this.pageService.reset();
    this.refreshData();
  }

  private batchDelete() {
    if (this.selectionList.length === 0) {
      this.$message.info("请选择要删除的常量");
    } else {
      this.deleteConstant(this.selectionList);
    }
  }

  private deleteConstant(list) {
    const msg = list.length > 1 ? `确定删除所选的常量吗？` : `确定删除常量 ${list[0].paramCode} 吗？`;
    this.$confirm(msg, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      const idArr = list.map(item => item.id).join(",");
      this.constantConfigService.delConstant({ idArr }).subscribe(res => {
        this.refreshData();
        if (Array.isArray(res)) {
          if (res.length && res.join) {
            this.$message.info(`${res.join("、")}存在下级常量，无法删除`);
          } else {
            this.$message.success("删除成功");
          }
        }
      })
    }).catch(() => {
      return false
    })
  }

  private save() {
    const form: any = this.$refs['constant-form'];
    form.validate(valid => {
      if (!valid) {
        return
      }
      if (this.isUpdate) {
        const parmas = {
          id: this.constantForm.id,
          paramName: this.constantForm.paramName,
          paramValue: this.constantForm.paramValue,
          description: this.constantForm.description
        }
        this.constantConfigService.updateConstant(parmas).subscribe(res => {
          this.clsoeDialog();
          this.refreshData();
        })
      } else {
        this.constantConfigService.addConstant(this.constantForm).subscribe(res => {
          this.clsoeDialog();
          this.refreshData();
        })
      }
    })
  }

  private clsoeDialog() {
    const form: any = this.$refs['constant-form'];
    form.resetFields();
    this.constantForm.id = '';
    this.visibleDialog = false;
  }
}
</script>

<style lang='less' scoped>
</style>
