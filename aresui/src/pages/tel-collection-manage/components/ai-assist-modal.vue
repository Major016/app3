<template>
  <div class="ai-assist-modal">
    <el-dialog
      @close="visible = false"
      :title="modelName === 'MANUAL' ? 'AI辅助-手动选案' : 'AI辅助-策略选案'"
      :center="true"
      :visible.sync="visible"
      width="55%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <section class="component">
        <el-row>
          <el-form
            ref="modalForm"
            :rules="rule"
            :model="form"
            label-width="100px"
          >
            <el-col :span="12">
              <el-form-item label="号码类型:" prop="phoneType">
                <el-select
                  :disabled="modelName === 'STRATEGY' && loading"
                  filterable
                  class="select-tag"
                  v-model="form.phoneType"
                  clearable
                  @change="handleChangePhoneType"
                >
                  <el-option
                    v-for="item in modalInfo.phoneTypeOptions"
                    :key="item.phoneType"
                    :label="item.phoneTypeName"
                    :value="item.phoneType"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="AI辅助策略:" prop="strategyId">
                <el-select
                  :disabled="modelName === 'STRATEGY' && loading"
                  filterable
                  class="select-tag"
                  v-model="form.strategyId"
                  clearable
                  @change="handleChangeStrategyId"
                >
                  <el-option
                    v-for="item in modalInfo.strategyIdOptinos"
                    :key="item.strategyId"
                    :label="item.strategyName"
                    :value="item.strategyId"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="备注:" prop="remark">
                <el-input
                  disabled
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
          </el-form>
        </el-row>
        <el-divider></el-divider>
        <div
          v-if="(modelName === 'STRATEGY' && isTrial) || modelName === 'MANUAL'"
        >
          <h4>案件预览</h4>
          <div class="trial_later" v-if="modelName === 'STRATEGY'">
            预览结果非最终AI辅助外呼案件，请按实际为准！
          </div>
          <el-table
            :data="
              tableArr.slice(
                (pagination.current - 1) * pagination.pageSize,
                pagination.current * pagination.pageSize
              )
            "
            max-height="500"
            style="width: 100%"
            v-loading="loading"
            element-loading-text="正在预览中，请耐心等待"
            element-loading-spinner="el-icon-loading"
            element-loading-background="rgba(0, 0, 0, 0.5)"
          >
            <el-table-column
              prop="caseNumber"
              label="客户号"
              show-overflow-tooltip
            />
            <el-table-column prop="uid" label="UID" show-overflow-tooltip />
            <el-table-column prop="customerName" label="客户姓名" />
            <el-table-column prop="overdueDays" label="逾期天数" />
            <el-table-column
              prop="totalOverdueAmount"
              label="逾期总金额"
              :formatter="(row) => Number(row.totalOverdueAmount).toFixed(2)"
            />

            <el-table-column label="操作" v-if="modelName === 'MANUAL'">
              <template slot-scope="{ row }">
                <el-button
                  type="text"
                  size="small"
                  @click="handleClickTableDel(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="pagination.current"
            :page-sizes="[20, 40, 60, 100, 200]"
            :page-size="pagination.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
            size="small"
            style="text-align: right"
          />
        </div>
      </section>
      <div class="confirm-button">
        <el-button @click="visible = false" class="bgf" :loading="loading">
          取 消
        </el-button>
        <el-button
          v-if="this.modelName === 'STRATEGY'"
          @click="handleTrial"
          :loading="loading"
          :disabled="loading || !!trialArr.length"
        >
          预 览
        </el-button>
        <el-button
          @click="handleSubmitForm"
          :loading="loading"
          :disabled="loading"
        >
          确 定
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { AiParameterConfigurationConfig } from "~/services/traffic-settings/ai-parameter-configuration-config";

interface Ops {
  phoneType: string;
  phoneTypeName: string;
  strategyName: string;
  strategyId: string;
  remark: string;
}

interface Info {
  phoneTypeOptions: Array<{ phoneType: string; phoneTypeName: string }>;
  strategyIdOptinos: Ops[];
}

@Component
export default class AiAssistModal extends Vue {
  @Dependencies(AiParameterConfigurationConfig)
  private aiParameterConfigurationConfig: AiParameterConfigurationConfig;

  @Prop({ type: Array, default: () => [] }) private modalInfoRes;

  @Prop({ type: Array, default: () => [] }) private selectionList;

  private modalInfo: Info = {
    phoneTypeOptions: [],
    strategyIdOptinos: [],
  };

  private loading = false;

  private tableData: any = [];

  private trialArr: any = [];

  private isTrial = false;

  private visible = false;

  private modelName = "";

  private pagination = {
    current: 1,
    pageSize: 20,
    total: 0,
  };

  private form = {
    phoneType: "",
    strategyId: "",
    remark: "",
  };

  private rule = {
    phoneType: [{ required: true, message: "请选择", trigger: "change" }],
    strategyId: [{ required: true, message: "请选择", trigger: "change" }],
  };

  private get tableArr() {
    if (this.modelName === "MANUAL") {
      this.pagination.total = this.tableData.length;
      return this.tableData;
    } else {
      this.pagination.total = this.trialArr.length;
      return this.trialArr;
    }
  }

  @Watch("visible") private changeVisible(value) {
    if (!value) {
      this.isTrial = false;
      this.modelName = "";
      this.loading = false;
      this.trialArr = [];
      this.tableData = [];
      this.form = {
        phoneType: "",
        strategyId: "",
        remark: "",
      };
      this.modalInfo = {
        phoneTypeOptions: [],
        strategyIdOptinos: [],
      };
      this.pagination = {
        current: 1,
        pageSize: 20,
        total: 0,
      };
      (this.$refs["modalForm"] as HTMLFormElement).resetFields();
    } else {
      this.tableData = this.selectionList;
    }
  }

  @Watch("form.strategyId") private changeStrategyId(value) {
    if (!value) {
      this.form.remark = "";
    }
  }

  private handleClickTableDel(row) {
    const arr = this.tableData.filter((v) => v.caseNumber !== row.caseNumber);
    this.tableData = arr;
  }

  private handleSizeChange(pageSize) {
    this.pagination.pageSize = pageSize;
  }

  private handleCurrentChange(current) {
    this.pagination.current = current;
  }

  private handleChangePhoneType(value) {
    const arr = this.modalInfoRes.filter((item) => item.phoneType === value);
    this.modalInfo.strategyIdOptinos = arr;
    this.form.strategyId = "";
    if (this.modelName === "STRATEGY") {
      this.trialArr = [];
      this.isTrial = false;
    }
  }

  private handleChangeStrategyId(value) {
    const obj = this.modalInfoRes.find((item) => item.strategyId === value);
    if (obj?.remark) {
      this.form.remark = obj.remark;
    }
    if (this.modelName === "STRATEGY") {
      this.trialArr = [];
      this.isTrial = false;
    }
  }

  private async handleTrial() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      ).validate();
      if (valid) {
        this.isTrial = true;
        this.loading = true;
        const params = {
          strategyId: this.form.strategyId,
        };
        this.aiParameterConfigurationConfig
          .aiassistOperateStrategyTry(params)
          .subscribe((res: any) => {
            this.loading = false;
            this.trialArr = Array.isArray(res) ? res : [];
          });
      }
    } catch (error) {
      console.log(error);
    }
  }

  private async handleSubmitForm() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      ).validate();

      if (valid) {
        if (this.modelName === "MANUAL") {
          const params = {
            strategyId: this.form.strategyId,
            numbers: this.tableData.map((item) => item.caseNumber),
          };
          this.aiParameterConfigurationConfig
            .aiassistOperateManualSubmit(params)
            .subscribe((res) => {
              if (res !== 422 && res !== 400 && res !== 500) {
                this.$notify({
                  title: "任务发起成功",
                  message: res,
                  type: "success",
                  duration: 0,
                });
                this.visible = false;
              }
            });
        } else {
          const params = {
            strategyId: this.form.strategyId,
          };
          this.aiParameterConfigurationConfig
            .aiassistOperateStrategySubmit(params)
            .subscribe((res) => {
              if (res !== 422 && res !== 400 && res !== 500) {
                this.$notify({
                  title: "任务发起成功",
                  message: res,
                  type: "success",
                  duration: 0,
                });
                this.visible = false;
              }
            });
        }
      }
    } catch (error) {
      console.log(error);
    }
  }
}
</script>
  
<style lang="less" scoped>
.trial_later {
  margin-bottom: 10px;
}
</style>