<!-- 电话码管理 -->
<template>
  <section class="page">
    <data-form :model="telCodeModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="是否联系到人：" prop="isCanContactPerson">
          <el-select v-model="telCodeModel.isCanContactPerson" clearable>
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="是否联系到本人：" prop="isCanContactSelf">
          <el-select v-model="telCodeModel.isCanContactSelf" clearable>
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态：" prop="enabledStatus">
          <el-select v-model="telCodeModel.enabledStatus" clearable>
            <el-option label="停用" value="DISABLED"></el-option>
            <el-option label="启用" value="ENABLED"></el-option>
          </el-select>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="telCodeList" @onPageChange="refreshData" :page="pageService" ref="data-box">
      <template slot="buttons">
        <el-button @click="add" v-auth="2511001">新增</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="电话码" prop="telephoneCode" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="电话码释义" prop="phoneCodeParaphrase" :show-overflow-tooltip="true"></el-table-column>
        <!-- <el-table-column label="行动码" prop="actionCode" :show-overflow-tooltip="true"></el-table-column> -->
        <el-table-column label="行动码释义" prop="actionCodeParaphrase" :show-overflow-tooltip="true">
          <!-- <template slot-scope="scope">
            <span>{{getActionCodeName(scope.row.actionCodeParaphrase)}}</span>
          </template> -->
        </el-table-column>
        <el-table-column label="是否联系到人" prop="isCanContactPerson" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            <span>{{scope.row.isCanContactPerson === "YES" ? "是" : scope.row.isCanContactPerson === "NO" ? "否" : ""}}</span>
          </template>
        </el-table-column>
        <el-table-column label="是否联系到本人" prop="isCanContactSelf" :show-overflow-tooltip="true" width="110px">
          <template slot-scope="scope">
            <span>{{scope.row.isCanContactSelf === "YES" ? "是" : scope.row.isCanContactSelf === "NO" ? "否" : ""}}</span>
          </template>
        </el-table-column>
        <el-table-column label="优先级" prop="priority" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="启用状态" prop="enabledStatus" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            <span>{{scope.row.enabledStatus === "DISABLED" ? "停用" : scope.row.enabledStatus === "ENABLED" ? "启用" : ""}}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作人" prop="operatorRealName" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作" :min-width="$helper.getColumnWidth(5)">
          <template slot-scope="scope">
            <el-button type="text" @click="edit(scope.row)" v-auth="2511002">编辑</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增 / 编辑电话码 -->
    <el-dialog :title="dialogTitle" :center="true" :visible.sync="isShowDialog" width="500px" @close="reset" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-radio-group v-model="telephoneMode" style="margin-bottom: 20px" size="mini" @change="telModeChange">
        <el-radio-button label="base">基本信息</el-radio-button>
        <el-radio-button label="custom">标准记录</el-radio-button>
      </el-radio-group>
      <el-form :model="editModel" :rules="rules" ref="tel-code-form" label-width="120px" class="tel-code-form">
        <el-form-item v-if="telephoneMode==='base'" label="电话码：" prop="telephoneCode">
          <el-input v-model="editModel.telephoneCode" :disabled="dialogTitle === '编辑电话码'" :maxlength="100" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="电话码释义：" prop="phoneCodeParaphrase">
          <el-input v-model.trim="editModel.phoneCodeParaphrase" :maxlength="100" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="行动码释义：" prop="actionCodeParaphrase">
          <el-select v-model="editModel.actionCodeParaphrase" class="select-wrapper">
            <el-option v-for="item in actionCodeParaphraseList" :key="item.paramCode" :label="item.paramName" :value="item.paramName" style="width: 90%;"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="总结方式：" prop="collectionType">
          <el-select clearable v-model="editModel.collectionType" multiple class="select-wrapper">
            <el-option label="电催" value="电催"></el-option>
            <el-option label="呼入处理" value="呼入处理"></el-option>
            <el-option label="预测外呼" value="预测外呼"></el-option>
            <el-option label="AI" value="AI"></el-option>
            <el-option label="调解" value="调解"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="是否联系到人：" prop="isCanContactPerson">
          <el-select v-model="editModel.isCanContactPerson" class="select-wrapper">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="是否联系到本人：" prop="isCanContactSelf">
          <el-select v-model="editModel.isCanContactSelf" class="select-wrapper">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="是否可见" prop="visible">
          <el-select v-model="editModel.visible" class="select-wrapper">
            <el-option label="是" :value="1"></el-option>
            <el-option label="否" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="优先级：" prop="priority">
          <el-input v-model="editModel.priority" type="number" :min="0" :max="99" style="width: 90%;"></el-input>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="启用状态：" prop="enabledStatus">
          <el-select v-model="editModel.enabledStatus" class="select-wrapper">
            <el-option label="停用" value="DISABLED"></el-option>
            <el-option label="启用" value="ENABLED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="承诺金额和复刻时间是否必填：" prop="moneyTimeRequire">
          <el-select v-model="editModel.moneyTimeRequire" class="select-wrapper">
            <el-option label="是" value="YES"></el-option>
            <el-option label="否" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="电话码性质：" prop="ptpStatus">
          <el-select v-model="editModel.ptpStatus" class="select-wrapper" clearable>
            <el-option label="PTP" value="YES"></el-option>
            <el-option label="NO" value="NO"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="telephoneMode==='base'" label="用途：" prop="purpose">
          <el-input type="textarea" v-model.trim="editModel.purpose" :maxlength="100" style="width: 90%;"></el-input>
        </el-form-item>
      </el-form>

      <el-table
        row-key="orderId"
        v-if="telephoneMode === 'custom'"
        :data="reminders"
        style="width: 100%">
        <el-table-column
          type="index"
          width="50">
        </el-table-column>
        <el-table-column
          prop="date"
          label="记录内容">
          <template slot-scope="scope">
            <el-input
              type="textarea"
              maxlength="100"
              v-model.trim="reminders[scope.$index].reminderContent"
              style="width: 90%; margin:5px auto;"
            ></el-input>
          </template>
        </el-table-column>
        <el-table-column
          prop="date"
          label="操作"
          width="100">
          <template slot-scope="scope">
            <span class="el-icon-circle-plus" @click="reminders[reminders.length - 1].reminderContent!==undefined ? reminders.push({ orderId: Math.random() }) : ''"></span>
            <span class="el-icon-remove" @click="reminders.length > 1 ? reminders.splice(scope.$index, 1) : reminders[0].reminderContent = undefined"></span>
          </template>
        </el-table-column>
      </el-table>
      <div class="confirm-button">
        <el-button class="bgf" @click="isShowDialog = false">取消</el-button>
        <el-button @click="save">确定</el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { TelCodeManageService } from "~/services/management-service/tel-code-manage.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import { Watch } from "vue-property-decorator";

const validNumber = (rule, value, callback) => {
  if (/^\d\d?$/.test(value)) {
    callback();
  } else {
    callback(new Error("请输入0-99的整数"));
  }
}

@Auth(2511)
@Layout("workspace")
@Component({
  components: {}
})
export default class TelCodeManage extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(TelCodeManageService) private telCodeManageService: TelCodeManageService;
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;

  private telCodeModel: any = {
    isCanContactPerson: "",
    isCanContactSelf: "",
    enabledStatus: ""
  };
  private telCodeList: any = [];
  private reminders: any = [{ orderId: 1 }];
  private dialogTitle = "";
  private telephoneMode: string = "base";
  private editModel: any = {
    visible: "",
    telephoneCode: "",
    phoneCodeParaphrase: "",
    actionCodeParaphrase: "",
    collectionType: [],
    purpose: "",
    isCanContactPerson: "",
    isCanContactSelf: "",
    priority: "",
    enabledStatus: "",
    moneyTimeRequire: "",
    ptpStatus: "NO"
  };
  private rules = {
    visible: [
      { required: true, message: "请选择是否可见" },
    ],
    telephoneCode: [
      { required: true, message: "请输入电话码" },
      { validator: this.$validator.ruleCode, trigger: "blur" }
    ],
    phoneCodeParaphrase: [
      { required: true, message: "请输入电话码释义", trigger: "blur" }
    ],
    actionCodeParaphrase: [
      { required: true, message: "请输入行动码释义", trigger: "change" }
    ],
    collectionType: [
      { required: true, message: "请选择总结方式", trigger: "change" }
    ],
    isCanContactPerson: [
      { required: true, message: "请选择是否联系到人", trigger: "change" }
    ],
    isCanContactSelf: [
      { required: true, message: "请选择是否联系到本人", trigger: "change" }
    ],
    priority: [
      { required: true, message: "请输入优先级" },
      { validator: validNumber, trigger: "blur" }
    ],
    enabledStatus: [
      { required: true, message: "请选择启用状态", trigger: "change" }
    ],
    moneyTimeRequire: [
      { required: true, message: "请选择承诺金额和复刻时间是否必填", trigger: "change" }
    ]
  };
  private isShowDialog = false;
  private actionCodeParaphraseList: any = [];
  private id: any = "";

  @Watch('editModel.telephoneCode') private noBlank(newVal) {
    this.editModel.telephoneCode = newVal.replace(/\s/g, '')
  }

  private get getActionCodeName() {
    return (code) => {
      const idx = this.actionCodeParaphraseList.findIndex(item => item.paramCode === code);
      return idx > -1 ? this.actionCodeParaphraseList[idx].paramName : "";
    }
  }

  private created() {
    this.refreshData();
  }

  private telModeChange(e) {
    console.log(e, 'eeee')
}

  private refreshData() {
    this.telCodeManageService.getTelCodeList(this.telCodeModel, this.pageService).subscribe(res => {
      this.telCodeList = Array.isArray(res) ? res : [];
    })
  }

  private getActionCodeParaphrase() {
    return new Promise<void>(resolve => {
      if (this.actionCodeParaphraseList.length) {
        resolve()
      } else {
        this.constantConfigService.queryConstant({ parentParamCode: "actionCode" }).subscribe(res => {
          this.actionCodeParaphraseList = Array.isArray(res.content) ? res.content : [];
          resolve();
        })
      }
    })
  }

  private add() {
    this.telephoneMode = 'base';
    this.reminders = [{
      orderId: 1
    }]
    this.getActionCodeParaphrase()
    .then(() => {
      this.dialogTitle = "新增电话码";
      this.isShowDialog = true;
    });
  }

  private edit(row) {
    this.telCodeManageService.queryReminder({ phoneCodeId: row.telephoneCode }).subscribe(res => {
      this.reminders = Array.isArray(res) && res.length ? res : [{id: 1}];
    })
    this.getActionCodeParaphrase()
    .then(() => {
      this.telephoneMode = 'base';
      this.editModel = {
        telephoneCode: row.telephoneCode,
        phoneCodeParaphrase: row.phoneCodeParaphrase,
        actionCodeParaphrase: row.actionCodeParaphrase,
        collectionType: row.collectionType ?.split(','),
        purpose: row.purpose,
        isCanContactPerson: row.isCanContactPerson,
        isCanContactSelf: row.isCanContactSelf,
        priority: row.priority,
        enabledStatus: row.enabledStatus,
        moneyTimeRequire: row.moneyTimeRequire,
        ptpStatus: row.ptpStatus,
        visible: row.visible
      };
      this.id = row.id;
      this.dialogTitle = "编辑电话码";
      this.isShowDialog = true;
    });
  }

  private save() {
    const form: any = this.$refs['tel-code-form'];
    this.telephoneMode = 'base';

    this.$nextTick(() => {
      form.validate(valid => {
        if (valid) {
          const list: any = [...this.reminders].filter(i => i.reminderContent !== undefined);
          list.map((i, index) => { i.orderId = index + 1 });
          const reminders: any = list.length ? list : null;
          const params = this.editModel;
          const idx = this.actionCodeParaphraseList.findIndex(item => item.paramName === this.editModel.actionCodeParaphrase);
          params.actionCode = idx > -1 ? this.actionCodeParaphraseList[idx].paramCode : "";
          if (this.dialogTitle === "编辑电话码") {
            params.id = this.id;
          }
          params.ptpStatus = params.ptpStatus ? params.ptpStatus : "NO";
          this.telCodeManageService.updateTelCode({...params, collectionType: params.collectionType.join(','), reminders}).subscribe(res => {
            if (res !== 500 && res !== 422) {
              this.$message.success("操作成功");
              this.isShowDialog = false;
              this.refreshData();
            }
          })
        } else {
          this.telephoneMode = 'base';
        }
      })
    })

  }

  private reset() {
    this.editModel = {
      telephoneCode: "",
      phoneCodeParaphrase: "",
      actionCodeParaphrase: "",
      collectionType: [],
      purpose: "",
      isCanContactPerson: "",
      isCanContactSelf: "",
      priority: "",
      enabledStatus: "",
      moneyTimeRequire: "",
      ptpStatus: "NO"
    };
    const form: any = this.$refs['tel-code-form'];
    form.resetFields();
  }
}
</script>

<style lang='less' scoped>
.select-wrapper {
  width: 90%;
}
.select-wrapper /deep/ .el-input {
  width: 100% !important;
}
.el-icon-circle-plus {
  font-size: 20px;
  margin-right: 10px;
  cursor: pointer;
}
.el-icon-remove {
  font-size: 20px;
  cursor: pointer;
}
</style>
