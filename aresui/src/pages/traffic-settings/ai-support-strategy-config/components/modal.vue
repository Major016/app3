<template>
  <div class="ai-modal">
    <el-dialog
      @close="visible = false"
      :title="modelName"
      :center="true"
      :visible.sync="visible"
      width="55%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <section class="component">
        <el-row>
          <el-form ref="form" :rules="rule" :model="form" label-width="110px">
            <el-col :span="12">
              <el-form-item label="AI辅助策略名称:" prop="name">
                <el-input
                  :disabled="modalTitle === 'look' || modalTitle === 'edit'"
                  clearable
                  v-model="form.name"
                  maxlength="20"
                  show-word-limit
                  placeholder="请输入"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="AI外呼模版代码:" prop="templateCode">
                <el-select
                  :disabled="modalTitle === 'look'"
                  v-model="form.templateCode"
                  @change="handleCodeChange"
                  placeholder="请选择"
                >
                  <el-option
                    v-for="item in templateCodeOptions"
                    :key="item.templateCode"
                    :label="item.templateCode"
                    :value="item.templateCode"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="AI外呼模版名称:" prop="templateName">
                <el-input
                  disabled
                  v-model="form.templateName"
                  placeholder="请输入"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="号码类型:" prop="phoneTypeDesc">
                <el-input
                  disabled
                  v-model="form.phoneTypeDesc"
                  placeholder="请输入"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="选案模式:" prop="mode">
                <el-radio-group
                  :disabled="modalTitle === 'look'"
                  v-model="form.mode"
                  @change="handleChangeRadio"
                >
                  <el-radio label="MANUAL">手动选案</el-radio>
                  <el-radio label="STRATEGY">策略选案</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态:" prop="status">
                <el-radio-group
                  :disabled="modalTitle === 'look'"
                  v-model="form.status"
                >
                  <el-radio label="ENABLE">启用</el-radio>
                  <el-radio label="DISABLE">停用</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="21">
              <el-form-item label="备注:" prop="remark">
                <el-input
                  :disabled="modalTitle === 'look'"
                  clearable
                  :rows="3"
                  type="textarea"
                  placeholder="请输入备注"
                  v-model="form.remark"
                  maxlength="100"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
            <template v-if="form.mode === 'STRATEGY'">
              <el-col :span="24">
                <el-form-item label="案件筛选策略:" prop="hengineCode">
                  <el-input
                    :disabled="modalTitle === 'look'"
                    clearable
                    v-model="form.hengineCode"
                    placeholder="请输入"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="拨打模式:" prop="callMode">
                  <el-radio-group
                    :disabled="modalTitle === 'look'"
                    v-model="form.callMode"
                    @change="handleChangeRadio1"
                  >
                    <el-radio label="STAT">立即拨打</el-radio>
                    <el-radio label="TMG">定时拨打</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <el-col :span="12" v-if="form.callMode === 'TMG'">
                <el-form-item label="定时拨打时间:" prop="callTime">
                  <el-time-select
                    :disabled="modalTitle === 'look'"
                    :picker-options="pickerOptions"
                    format="HH:mm"
                    value-format="HH:mm"
                    v-model="form.callTime"
                    placeholder="任意时间点"
                  />
                </el-form-item>
              </el-col>
            </template>
          </el-form>
        </el-row>
        <div class="confirm-button">
          <el-button
            v-if="modalTitle !== 'look'"
            @click="visible = false"
            class="bgf"
          >
            取 消
          </el-button>
          <el-button v-if="modalTitle !== 'look'" @click="handleSubmitForm">
            确 定
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { AiSupportStrategyConfigSericve } from "~/services/traffic-settings/ai-support-strategy-config";
import { Layout, Dependencies } from "~/core/decorator";

@Component
export default class AIModal extends Vue {
  @Dependencies(AiSupportStrategyConfigSericve)
  private aiSupportStrategyConfigSericve: AiSupportStrategyConfigSericve;

  @Prop({ type: Object, default: () => {} }) private modalInfo;

  @Prop({ type: Array, default: () => [] }) private phoneTypeOptions;

  private visible = false;

  private modalTitle = "";

  private pickerOptions = {
    start: "",
    step: "00:01",
    end: "",
  };

  private templateCodeOptions: any[] = [];

  private form: any = {
    name: "",
    templateCode: "",
    templateName: "",
    phoneType: "",
    phoneTypeDesc: "",
    mode: "MANUAL",
    status: "ENABLE",
    remark: "",
    hengineCode: "",
    callMode: "STAT",
    callTime: "",
  };

  private rule = {
    name: [{ required: true, message: "请输入", trigger: "change" }],
    templateCode: [{ required: true, message: "请选择", trigger: "change" }],
    mode: [{ required: true, message: "请选择", trigger: "change" }],
    status: [{ required: true, message: "请选择", trigger: "change" }],
    hengineCode: [{ required: true, message: "请输入", trigger: "change" }],
    callMode: [{ required: true, message: "请选择", trigger: "change" }],
    callTime: [{ required: true, message: "请选择", trigger: "change" }],
  };

  private get modelName() {
    switch (this.modalTitle) {
      case "add":
        return "新增-AI辅助策略";
      case "look":
        return "查看-AI辅助策略";
      case "edit":
        return "编辑-AI辅助策略";
      case "copy":
        return "复制-AI辅助策略";
      default:
        break;
    }
  }

  @Watch("form.callMode") private changeCallMode(value) {
    if (value === "TMG") {
      this.aiSupportStrategyConfigSericve
        .getSystemParamByParamCode({
          paramCode: "callTimeAiAssist",
        })
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            const arr = res.split("-");
            if (arr.length !== 0) {
              this.pickerOptions.start = arr[0];
              this.pickerOptions.end = arr[1];
            }
          }
        });
    }
  }

  @Watch("form.phoneType") private changePhoneType(value) {
    if (value) {
      const data = this.phoneTypeOptions.find(
        (item) => item.code === this.form.phoneType
      );
      this.form.phoneTypeDesc = data?.name ? data?.name : this.form.phoneType;
    }
  }

  @Watch("visible") private changeVisible(value) {
    if (!value) {
      (this.$refs["form"] as HTMLFormElement).resetFields();
      this.form = {
        name: "",
        templateCode: "",
        templateName: "",
        phoneType: "",
        phoneTypeDesc: "",
        mode: "MANUAL",
        status: "ENABLE",
        remark: "",
        hengineCode: "",
        callMode: "STAT",
        callTime: "",
      };
      this.templateCodeOptions = [];
      this.modalTitle = "";
    } else {
      this.aiSupportStrategyConfigSericve
        .aiassistStrategyGetAiTemplate({})
        .subscribe((res) => {
          if (res !== 422 && res !== 500) {
            this.templateCodeOptions = res;
          }
        });
      if (this.modalTitle !== "add") {
        this.form = {
          ...this.modalInfo,
        };
      }
    }
  }

  private handleChangeRadio(value) {
    if (value === "MANUAL") {
      this.form.hengineCode = "";
      this.form.callMode = "STAT";
      this.form.callTime = "";
    }
  }

  private handleChangeRadio1(value) {
    if (value === "STAT") {
      this.form.callTime = "";
    }
  }

  private handleCodeChange(value) {
    const findObj = this.templateCodeOptions.find(
      (v) => v.templateCode === value
    );

    this.form.templateName = findObj.templateName;
    this.form.phoneType = findObj.phoneType;
  }

  private async handleSubmitForm() {
    try {
      const value = await (this.$refs["form"] as HTMLFormElement).validate();
      if (value) {
        this.$emit("handleSubmitForm", this.form, this.modalTitle);
      }
    } catch (error) {
      console.log(error);
    }
  }
}
</script>
  
<style lang="less" scoped>
</style>



