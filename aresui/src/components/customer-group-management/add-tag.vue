<template>
  <section class="component add-tag">
    <el-form :model="model" :rules="rules" label-width="100px" ref="model">
      <el-row>
        <el-col :span="8">
          <el-form-item label="标签代码" prop="code">
            <el-input v-model.trim="model.code" :disabled="isDetail" :maxlength="100"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="标签名称" prop="description">
            <el-input v-model.trim="model.description" :disabled="isDetail" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item label="状态" prop="tagStatus">
            <el-select clearable placeholder="请选择" v-model="model.tagStatus" :disabled="isDetail">
              <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData(
                  'CommonState'
                )"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="8">
          <el-form-item label="标签性质" prop="property">
            <el-select clearable placeholder="请选择" v-model="model.property" :disabled="isDetail || model.tagSource !== TAG_SOURCE_ENUM.SYSTEM">
              <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('ShowOrNot')"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="过期日" prop="expireType">
            <el-select clearable placeholder="请选择" v-model="model.expireType" @change="expireTypeChange" :disabled="isDetail || model.tagSource !== TAG_SOURCE_ENUM.SYSTEM">
              <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('ExpireType')"></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item prop="expirationDate" label="" v-if="model.expireType === 'DATE'">
            <el-date-picker v-model="model.expirationDate" type="date" placeholder="选择日期" :disabled="isDetail" :picker-options="$common.datePickDisabledDate(1)"></el-date-picker>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item prop="expirationMonth" label="" v-if="model.expireType === 'MONTH'">
            <el-input v-model="model.expirationMonth" class="expiration-month" :disabled="isDetail" style="width: 100px;"></el-input>个月
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="8">
          <el-form-item label="标签优先级" prop="priority">
            <el-select clearable placeholder="请选择" v-model="model.priority" :disabled="isDetail">
              <el-option key="high" label="高" :value="1"></el-option>
              <el-option key="middle" label="中" :value="2"></el-option>
              <el-option key="low" label="低" :value="3"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="标签来源" prop="tagSource">
            <el-select clearable placeholder="请选择" v-model="model.tagSource" @change="onTagSourceChange" :disabled="isDetail">
              <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData('TagSourceCategory')"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="model.tagSource !== TAG_SOURCE_ENUM.SYSTEM">
          <el-form-item label="特征值性质" prop="visible">
            <el-select clearable placeholder="请选择" v-model="model.visible" :disabled="isDetail">
              <el-option key="high" label="可见" :value="1"></el-option>
              <el-option key="middle" label="不可见" :value="0"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="标签注记" prop="note">
        <el-input v-model.trim="model.note" type="textarea" :rows="5" :disabled="isDetail" :maxlength="300" show-word-limit></el-input>
      </el-form-item>
    </el-form>

    <div class="confirm-button">
      <el-button @click="emitClose">{{!isDetail ? "取消" : "关闭"}}</el-button>
      <el-button @click="onClickCommit" v-if="!isDetail">保存</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Emit, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";

@Component({
  components: {}
})
export default class AddTag extends Vue {
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  @Prop() private isEdit;
  @Prop() private row;
  @Prop() private isDetail;
  @Prop({ default: false }) private isApply;
  private model: any = {
    code: "",
    description: "",
    isMaintain: "",
    property: "",
    tagLevel: "",
    expireType: "",
    expirationDate: "",
    expirationMonth: "",
    note: "",
    // systemGroup: "MANUAL",
    tagStatus: "",
    priority: null,
    tagSource: "SYSTEM",
    visible: 1
  };
  private dataSet: any = [];
  private dataDetailSet: any = [];
  private rules: any = {
    code: [
      { required: true, message: "请填写代码编号" },
      { pattern: this.$validator.regex.numAndEn, message: '只能是数字和字母!' }
    ],
    description: { required: true, message: "请填写代码描述" },
    isMaintain: { required: true, message: "请选择状态", trigger: "change" },
    property: { required: true, message: "请选择标签性质", trigger: "change" },
    tagLevel: { required: true, message: "请选择所属层级", trigger: "change" },
    expireType: { required: true, message: "请选择过期日", trigger: "change" },
    expirationDate: {
      required: true,
      message: "请选择日期",
      trigger: "change"
    },
    expirationMonth: [
      { required: true, message: "请输入", trigger: "change" },
      { pattern: this.$validator.regex.isNumber, message: "请输入正整数" }
    ],
    note: { required: true, message: "请输入标签注记" },
    tagStatus: { required: true, message: "请选择状态" },
    priority: { required: true, message: "请选择优先级", trigger: "blur" },
    tagSource: { required: true, message: "请选择标签来源", trigger: "blur" },
  };
  private PRIORITY_ENUM: any = {
    HIGH: 1,
    MIDDLE: 2,
    LOW: 3
  };
  private TAG_SOURCE_ENUM: any = {
    SYSTEM: 'SYSTEM',
    FETURE_HUB: 'FETURE_HUB',
    MAGIC: 'MAGIC'
  };
  private PROPERTY_ENUM: any = {
    VISIBLE: 'YES',
    HIDDEN: 'NO'
  }
  private EXPIRE_TYPE_ENUM: any = {
    FOREVER: 'FOREVER',
    MONTH: 'MONTH',
    DATE: 'DATE'
  };

  @Emit("close") private emitClose() { }
  @Emit("refreshData") private emitRefreshData() { }

  @Watch('model.code') private noBlank(newVal) {
    this.model.code = newVal.replace(/\s/g, '')
  }

  private dataHandler() {
    const form: any = this.$refs.model;
    form.resetFields();
    if (this.isEdit || this.isDetail) {
      this.model = { ...this.row };
    }
  }

  private onTagSourceChange(val: string) {
    if (!val) {
      return;
    }

    if (val !== this.TAG_SOURCE_ENUM.SYSTEM) {
      this.model.property = this.PROPERTY_ENUM.VISIBLE;
      this.model.expireType = this.EXPIRE_TYPE_ENUM.FOREVER
      this.model.expirationDate = '';
      this.model.expirationMonth = '';
    }
  }

  private getApplyData() {
    this.dataSet = [];
    this.customerGroupManageService
      .getTagCaseApplyRecordHistory({
        id: this.row.id
        // applyCategory: "TAG_CREATE"
      })
      .subscribe(data => {
        this.dataSet = data;
      });
  }

  private applyDetailHistory() {
    this.dataHandler();
    this.getApplyData();
  }

  /**
   * 提交
   */
  private onClickCommit() {
    const form: any = this.$refs.model;
    form.validate(valid => {
      if (!valid) return;
      const params = { ...this.model, isMaintain: "YES" };
      if (this.model.expirationDate) {
        params.expirationDate = this.$filter.dateFormat(
          this.model.expirationDate
        );
      } else {
        params.expirationDate = ''
      }
      if (!params.expirationMonth) {
        params.expirationMonth = ''
      }
      if (!this.isEdit) this.addHandler(params);
      else this.editHandler({...params, systemGroup: 'MANUAL'});
    });
  }

  private addHandler(params) {
    this.customerGroupManageService.addTag(params).subscribe(data => {
      this.successhandler(data);
    });
  }

  private editHandler(params) {
    this.customerGroupManageService.modifyTag(params).subscribe(data => {
      this.successhandler(data);
    });
  }

  private tagDetailHandler() { }

  private successhandler(data) {
    if (!data)
      this.$message.success("操作成功！");
    this.emitClose();
    this.emitRefreshData();
  }

  private expireTypeChange(value) {
    if (value === "MONTH") {
      this.model.expirationDate = "";
    } else if (value === "DATE") {
      this.model.expirationMonth = "";
    } else {
      this.model.expirationDate = "";
      this.model.expirationMonth = "";
    }
  }
}
</script>
<style lang="less" scoped>
.component.add-tag {
  .expiration-month {
    width: 100px;
    margin-right: 10px;
  }
  .box-no-padding {
    padding: 0;
  }
}
</style>
