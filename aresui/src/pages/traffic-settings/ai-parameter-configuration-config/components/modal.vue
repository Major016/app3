<template>
  <div class="ai-parameter-configuration-config-modal">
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
          <el-form
            :disabled="modalTitle === 'look'"
            ref="modalForm"
            :rules="rule"
            :model="form"
            label-width="110px"
          >
            <el-col :span="24">
              <el-form-item label="队列:" prop="queueCodes">
                <el-select
                  filterable
                  class="select-multiple-tag"
                  v-model="form.queueCodes"
                  multiple
                  clearable
                >
                  <el-option
                    v-for="item in queueCodesOptions"
                    :key="item.queueCode"
                    :label="item.queueName"
                    :value="item.queueCode"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="并发数:" prop="occurs">
                <el-input
                  style="width: 100%"
                  clearable
                  v-model="form.occurs"
                  placeholder="请输入"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="任务发起时间:" prop="time">
                <el-time-picker
                  format="HH:mm"
                  value-format="HH:mm"
                  is-range
                  style="width: 100%"
                  size="mini"
                  v-model="form.time"
                  range-separator="-"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  placeholder="选择时间范围"
                >
                </el-time-picker>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="时间次数限制:" prop="limitHour">
                <el-input
                  style="width: 100%"
                  clearable
                  v-model="form.limitHour"
                  placeholder="请输入"
                />
              </el-form-item>
            </el-col>

            <el-col :span="12">
              <el-form-item
                class="limitnum-item"
                label-width="180px"
                label="小时内发起任务次数，不超过"
                prop="limitNum"
              >
                <el-input
                  style="width: 90%"
                  clearable
                  v-model="form.limitNum"
                  placeholder="请输入"
                />
                <span class="textSize">次</span>
              </el-form-item>
            </el-col>

            <el-col :span="12">
              <el-form-item label="状态:" prop="status">
                <el-radio-group v-model="form.status">
                  <el-radio label="ENABLE">启用</el-radio>
                  <el-radio label="DISABLE">停用</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="选案模式:" prop="mode">
                <el-checkbox-group
                  v-model="form.mode"
                  @change="handleChangeCheckBox"
                >
                  <el-checkbox label="MANUAL">手动选案</el-checkbox>
                  <el-checkbox label="STRATEGY">策略选案</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-col>
          </el-form>
        </el-row>
        <el-form
          ref="tableForm"
          :model="tableForm"
          :disabled="modalTitle === 'look'"
        >
          <div v-if="isShowTable1">
            <el-tag type="info" style="width: 100%" effect="dark">
              手动选案
            </el-tag>
            <el-table
              :data="tableForm.manuals"
              :max-height="heightMaxTable ? 113 : 276"
              stripe
              style="width: 100%"
            >
              <el-table-column label="号码类型">
                <template slot-scope="scope">
                  <el-form-item
                    :prop="'manuals.' + scope.$index + '.phoneType'"
                    :rules="{
                      required: true,
                      message: '请选择',
                      trigger: 'change',
                    }"
                  >
                    <el-select
                      v-model="scope.row.phoneType"
                      clearable
                      @change="handleChangeSelect('MANUAL', scope.row)"
                    >
                      <el-option
                        v-for="item in phoneTypeOptions"
                        :key="item.code"
                        :label="item.name"
                        :value="item.code"
                      />
                    </el-select>
                  </el-form-item>
                </template>
              </el-table-column>
              <el-table-column label="可选辅助AI策略">
                <template slot-scope="scope">
                  <el-form-item
                    :prop="'manuals.' + scope.$index + '.strategyId'"
                    :rules="{
                      required: true,
                      message: '请选择',
                      trigger: 'change',
                    }"
                  >
                    <el-select v-model="scope.row.strategyId" clearable>
                      <el-option
                        v-for="item in scope.row.sOps"
                        :key="item.strategyId"
                        :label="item.strategyName"
                        :value="item.strategyId"
                        :disabled="alreadyHasList.includes(item.strategyId)"
                      />
                    </el-select>
                  </el-form-item>
                </template>
              </el-table-column>
              <el-table-column label="操作">
                <template slot-scope="{ row }">
                  <el-button
                    v-if="modalTitle !== 'look'"
                    type="text"
                    size="small"
                    @click="handleClickDelTable('MANUAL', row)"
                    :disabled="tableForm.manuals.length === 1"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="table-footer" v-if="modalTitle !== 'look'">
              <el-button class="bgf" @click="handleClickAddTableData('MANUAL')">
                +添加策略
              </el-button>
            </div>
          </div>

          <div v-if="isShowTable2">
            <el-tag type="info" style="width: 100%" effect="dark">
              策略选案
            </el-tag>
            <el-table
              :data="tableForm.strategys"
              :max-height="heightMaxTable ? 113 : 276"
              stripe
              style="width: 100%"
            >
              <el-table-column label="号码类型">
                <template slot-scope="scope">
                  <el-form-item
                    :prop="'strategys.' + scope.$index + '.phoneType'"
                    :rules="{
                      required: true,
                      message: '请选择',
                      trigger: 'change',
                    }"
                  >
                    <el-select
                      v-model="scope.row.phoneType"
                      clearable
                      @change="handleChangeSelect('STRATEGY', scope.row)"
                    >
                      <el-option
                        v-for="item in phoneTypeOptions"
                        :key="item.code"
                        :label="item.name"
                        :value="item.code"
                      />
                    </el-select>
                  </el-form-item>
                </template>
              </el-table-column>
              <el-table-column label="可选辅助AI策略">
                <template slot-scope="scope">
                  <el-form-item
                    :prop="'strategys.' + scope.$index + '.strategyId'"
                    :rules="{
                      required: true,
                      message: '请选择',
                      trigger: 'change',
                    }"
                  >
                    <el-select v-model="scope.row.strategyId" clearable>
                      <el-option
                        v-for="item in scope.row.sOps"
                        :key="item.strategyId"
                        :label="item.strategyName"
                        :value="item.strategyId"
                        :disabled="alreadyHasList1.includes(item.strategyId)"
                      />
                    </el-select>
                  </el-form-item>
                </template>
              </el-table-column>
              <el-table-column label="操作">
                <template slot-scope="{ row }">
                  <el-button
                    v-if="modalTitle !== 'look'"
                    type="text"
                    size="small"
                    @click="handleClickDelTable('STRATEGY', row)"
                    :disabled="tableForm.strategys.length === 1"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="table-footer" v-if="modalTitle !== 'look'">
              <el-button
                class="bgf"
                @click="handleClickAddTableData('STRATEGY')"
              >
                +添加策略
              </el-button>
            </div>
          </div>
        </el-form>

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
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";
import { Dependencies } from "~/core/decorator";

interface TableForm {
  manuals: Array<{
    phoneType: string;
    strategyId: string;
    index: string;
    sOps: Array<[]>;
  }>;

  strategys: Array<{
    phoneType: string;
    strategyId: string;
    index: string;
    sOps: Array<[]>;
  }>;
}

@Component
export default class AIModal extends Vue {
  @Dependencies(AiSupportStrategyConfigSericve)
  private aiSupportStrategyConfigSericve: AiSupportStrategyConfigSericve;

  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;

  @Prop({
    type: Array,
    default: () => [],
  })
  private phoneTypeOptions;

  @Prop({ type: Object, default: () => {} }) private modalInfo;

  @Prop({ type: Array, default: () => [] }) private queueCodesOptions;

  @Prop({ type: Array, default: () => [] }) private tableOptions;

  private visible = false;

  private modalTitle = "";

  private alreadyHasList: any = [];

  private alreadyHasList1: any = [];

  private form: any = {
    queueCodes: "",
    occurs: "",
    limitHour: "",
    limitNum: "",
    time: "",
    mode: [],
    status: "ENABLE",
    phoneType: "",
  };

  private tableForm: TableForm = {
    manuals: [
      {
        phoneType: "",
        strategyId: "",
        index: "sdsd",
        sOps: [],
      },
    ],
    strategys: [
      {
        phoneType: "",
        strategyId: "",
        index: "sdcsw",
        sOps: [],
      },
    ],
  };

  private rule = {
    queueCodes: [{ required: true, message: "请选择", trigger: "change" }],
    occurs: [
      { required: true, message: "请输入", trigger: "change" },
      {
        pattern: /^[1-9]\d*$/,
        message: "请输入大于0的整数",
        trigger: "change",
      },
    ],
    time: [{ required: true, message: "请选择", trigger: "change" }],
    limitHour: [
      { required: true, message: "请输入", trigger: "change" },
      {
        pattern: /^[1-9]\d*$/,
        message: "请输入大于0的整数",
        trigger: "change",
      },
    ],
    limitNum: [
      { required: true, message: "请输入", trigger: "change" },
      {
        pattern: /^[1-9]\d*$/,
        message: "请输入大于0的整数",
        trigger: "change",
      },
    ],
    status: [{ required: true, message: "请选择", trigger: "change" }],
    mode: [{ required: true, message: "请选择", trigger: "change" }],
  };

  private get modelName() {
    switch (this.modalTitle) {
      case "add":
        return "新增-AI辅助参数配置";
      case "look":
        return "查看-AI辅助参数配置";
      case "edit":
        return "编辑-AI辅助参数配置";
      case "copy":
        return "复制-AI辅助参数配置";
      default:
        break;
    }
  }

  private get isShowTable1() {
    return this.form.mode.includes("MANUAL");
  }

  private get isShowTable2() {
    return this.form.mode.includes("STRATEGY");
  }

  private get heightMaxTable() {
    return (
      this.form.mode.includes("STRATEGY") && this.form.mode.includes("MANUAL")
    );
  }

  @Watch("tableForm.manuals", { deep: true }) private changeStrategyId(value) {
    this.alreadyHasList = value.map((v) => v.strategyId);
  }

  @Watch("tableForm.strategys", { deep: true }) private changeStrategyId1(
    value
  ) {
    this.alreadyHasList1 = value.map((v) => v.strategyId);
  }

  @Watch("form.phoneType") private changePhoneType(value) {
    if (value) {
      const data = this.phoneTypeOptions.find(
        (item) => item.code === this.form.phoneType
      );

      this.form.phoneType = data?.name ? data?.name : this.form.phoneType;
    }
  }

  @Watch("visible") private changeVisible(value) {
    if (!value) {
      this.form = {
        queueCodes: "",
        occurs: "",
        limitHour: "",
        limitNum: "",
        time: "",
        mode: [],
        status: "ENABLE",
        phoneType: "",
      };
      this.modalTitle = "";
      this.tableForm = {
        manuals: [
          {
            phoneType: "",
            strategyId: "",
            index: "sdsd",
            sOps: [],
          },
        ],
        strategys: [
          {
            phoneType: "",
            strategyId: "",
            index: "sdcsw",
            sOps: [],
          },
        ],
      };
      this.alreadyHasList = [];
      this.alreadyHasList1 = [];
      (this.$refs["modalForm"] as HTMLFormElement).resetFields();
    } else {
      if (this.modalTitle !== "add") {
        this.form = {
          ...this.modalInfo,
          queueCodes: this.modalInfo?.queueCodes?.split(","),
          time: [this.modalInfo?.applyStartTime, this.modalInfo?.applyEndTime],
          mode: this.modalInfo?.mode?.split(","),
        };
        this.tableForm.manuals =
          this.form.manuals.length === 0
            ? this.tableForm.manuals
            : this.form.manuals;
        this.tableForm.strategys =
          this.form.strategys.length === 0
            ? this.tableForm.strategys
            : this.form.strategys;

        // 过滤出不存在的tag队列
        const ops = this.queueCodesOptions.filter((item) =>
          this.modalInfo?.queueCodes?.split(",").includes(item.queueCode)
        );
        this.form.queueCodes = ops.map((v) => v.queueCode);
      }
    }
  }

  private handleChangeCheckBox(value) {
    if (value?.includes("MANUAL") && !value?.includes("STRATEGY")) {
      this.tableForm.strategys = [
        {
          phoneType: "",
          strategyId: "",
          index: this.$common.uuid4(),
          sOps: [],
        },
      ];
    }
    if (value?.includes("STRATEGY") && !value?.includes("MANUAL")) {
      this.tableForm.manuals = [
        {
          phoneType: "",
          strategyId: "",
          index: this.$common.uuid4(),
          sOps: [],
        },
      ];
    }
  }

  private handleChangeSelect(mode, row) {
    if (mode === "MANUAL") {
      const findObj: any = this.tableForm.manuals.find(
        (v) => v.index === row.index
      );
      const arr = this.tableOptions.filter(
        (item) => item.mode === mode && item.phoneType === row.phoneType
      );
      this.$set(findObj, "sOps", arr);
    } else {
      const findObj: any = this.tableForm.strategys.find(
        (v) => v.index === row.index
      );
      const arr = this.tableOptions.filter(
        (item) => item.mode === mode && item.phoneType === row.phoneType
      );
      this.$set(findObj, "sOps", arr);
    }
  }

  private handleClickAddTableData(type) {
    if (type === "MANUAL") {
      this.tableForm.manuals.push({
        phoneType: "",
        strategyId: "",
        index: this.$common.uuid4(),
        sOps: [],
      });
    } else if (type === "STRATEGY") {
      this.tableForm.strategys.push({
        phoneType: "",
        strategyId: "",
        index: this.$common.uuid4(),
        sOps: [],
      });
    }
  }

  private handleClickDelTable(type, row) {
    if (type === "MANUAL") {
      const fData = this.tableForm.manuals.filter((v) => v.index !== row.index);
      this.tableForm.manuals = fData;
    } else if (type === "STRATEGY") {
      const fData = this.tableForm.strategys.filter(
        (v) => v.index !== row.index
      );
      this.tableForm.strategys = fData;
    }
  }

  private async handleSubmitForm() {
    try {
      const valid = await Promise.all([
        (this.$refs["modalForm"] as HTMLFormElement).validate(),
        (this.$refs["tableForm"] as HTMLFormElement).validate(),
      ]);
      if (valid) {
        this.$emit(
          "handleSubmitForm",
          { ...this.form, ...this.tableForm },
          this.modalTitle
        );
      }
    } catch (error) {
      console.log(error);
    }
  }
}
</script>
  
<style lang="less">
.select-multiple-tag {
  width: 100%;
  .el-input {
    width: 100% !important;
  }
}

.textSize {
  font-size: 12px;
}

.table-footer {
  margin: 10px 0;
  display: flex;
  justify-content: center;
}

.limitnum-item {
  .el-form-item__label::before {
    display: none !important;
  }
}
</style>



