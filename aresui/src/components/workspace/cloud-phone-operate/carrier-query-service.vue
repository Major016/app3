<template>
  <!-- 运营商查询服务 -->
  <section class="component carrier-query-service">

    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- 电话查询 -->
      <el-tab-pane label="电话查询" name="call">
        <el-alert
          type="info"
          :closable="false"
          title="页面仅展示运营商名称，不展示具体服务号码；服务号码由系统配置读取。"
        />
        <el-form ref="callForm" :model="callForm" label-width="80px">
          <el-form-item
            label="运营商"
            prop="carrierCode"
            :rules="[{ required: true, message: '请选择运营商', trigger: 'change' }]"
          >
            <el-select
              v-model="callForm.carrierCode"
              placeholder="请选择运营商"
            >
              <el-option
                v-for="item in carrierCallList"
                :key="item.carrierCode"
                :label="item.carrierName"
                :value="item.carrierCode"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <div class="action-footer">
          <el-button
            type="primary"
            :disabled="callDisabled"
            :loading="callLoading"
            @click="handleCall"
          >
            发起外呼
          </el-button>
        </div>
      </el-tab-pane>

      <!-- 短信查询 -->
      <el-tab-pane label="短信查询" name="sms">
        <el-alert
          type="warning"
          :closable="false"
          title="页面不展示短信接收号码，号码由系统配置读取。"
        />
        <el-form ref="smsForm" :model="smsForm" label-width="80px">
          <el-form-item
            label="运营商"
            prop="carrierCode"
            :rules="[{ required: true, message: '请选择运营商', trigger: 'change' }]"
          >
            <el-select
              v-model="smsForm.carrierCode"
              placeholder="请选择运营商"
            >
              <el-option
                v-for="item in carrierSmsList"
                :key="item.carrierCode"
                :label="item.carrierName"
                :value="item.carrierCode"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            label="短信内容"
            prop="content"
            :rules="[{ required: true, message: '请输入短信内容', trigger: 'blur' }]"
          >
            <el-input
              type="textarea"
              v-model="smsForm.content"
              :rows="4"
              maxlength="200"
              show-word-limit
              placeholder="支持输入查询指令，如余额、话费、流量等运营商支持的指令内容。"
            />
          </el-form-item>
        </el-form>
        <div class="action-footer">
          <el-button
            type="primary"
            :disabled="smsDisabled"
            :loading="smsLoading"
            @click="handleSms"
          >
            发送短信
          </el-button>
        </div>
      </el-tab-pane>
    </el-tabs>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { Emit, Prop } from "vue-property-decorator";
import { ElForm } from "element-ui/types/form";

interface CarrierItem {
  carrierCode: string;
  carrierName: string;
}

@Component({
  components: {},
})
export default class CarrierQueryService extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;

  // 作业手机账号
  @Prop({ type: String, default: "" }) private workPhoneAccount: string;

  private activeTab = "call";
  private carrierCallList: CarrierItem[] = [];
  private carrierSmsList: CarrierItem[] = [];
  private callForm = { carrierCode: "" };
  private smsForm = { carrierCode: "", content: "" };
  private callLoading = false;
  private smsLoading = false;

  get callDisabled() {
    return !this.callForm.carrierCode;
  }

  get smsDisabled() {
    return !this.smsForm.carrierCode || !this.smsForm.content.trim();
  }

  @Emit("close")
  public close() {}

  public mounted() {
    window.$$TraceSdk?.trace?.({
      label: "运营商查询服务-弹出加载",
      xAreaId: 627,
      xBtnId: 627,
      xAreaAttachValue: 'carrier_service_page_view',
      workPhoneAccount: this.workPhoneAccount
    });
    this.fetchCarrierList("CALL");
  }

  private fetchCarrierList(channel: "CALL" | "SMS") {
    this.caseFollowSpaceService
      .getCarrierConfigs(channel)
      .then((list: CarrierItem[]) => {
        window.$logReport(`carrier_carrier_list channel: ${channel}, list: ${JSON.stringify(list)}`);
        if(!list || list.length === 0) {
          this.$message.warning(`暂无${channel === "CALL" ? "电话查询" : "短信查询"} 运营商配置，请联系管理员`);
        }
        if (channel === "CALL") {
          this.carrierCallList = list || [];
        } else {
          this.carrierSmsList = list || [];
        }
      })
      .catch(() => {
        if (channel === "CALL") {
          this.carrierCallList = [];
        } else {
          this.carrierSmsList = [];
        }
      });
  }

  private handleTabClick() {
    if (this.activeTab === "sms" && this.carrierSmsList.length === 0) {
      this.fetchCarrierList("SMS");
    }
  }

  private getCarrierName(list: CarrierItem[], carrierCode: string) {
    if(!Array.isArray(list)) return carrierCode
    const target = list.find((item) => item.carrierCode === carrierCode);
    return target ? target.carrierName : carrierCode;
  }

  private handleCall() {
    const carrierName = this.getCarrierName(this.carrierCallList, this.callForm.carrierCode);
    window.$$TraceSdk?.trace?.({
      label: "运营商查询服务-发起外呼",
      xAreaId: 627,
      xBtnId: 628,
      xAreaAttachValue: 'carrier_call_submit',
      carrierCode: this.callForm.carrierCode,
      carrierName
    });
    (this.$refs["callForm"] as ElForm).validate((valid: boolean) => {
      if (valid) {
        this.callLoading = true;
        this.caseFollowSpaceService
          .carrierCall({ carrierCode: this.callForm.carrierCode })
          .then(() => {
            this.callLoading = false;
            this.close();
          })
          .catch((res: any) => {
            this.$message.error((res && res.msg) || "操作失败");
            this.callLoading = false;
          });
      }
    });
  }

  private handleSms() {
    const carrierName = this.getCarrierName(this.carrierSmsList, this.smsForm.carrierCode);
    window.$$TraceSdk?.trace?.({
      label: "运营商查询服务-发起短信",
      xAreaId: 627,
      xBtnId: 629,
      xAreaAttachValue: 'carrier_sms_submit',
      carrierCode: this.smsForm.carrierCode,
      carrierName,
      contentLength: this.smsForm.content.length || 0,
    });
    (this.$refs["smsForm"] as ElForm).validate((valid: boolean) => {
      if (valid) {
        this.smsLoading = true;
        this.caseFollowSpaceService
          .carrierSms({
            carrierCode: this.smsForm.carrierCode,
            content: this.smsForm.content,
          })
          .then(() => {
            this.smsLoading = false;
            this.close();
          })
          .catch((res: any) => {
            this.$message.error((res && res.msg) || "操作失败");
            this.smsLoading = false;
          });
      }
    });
  }
}
</script>

<style lang="less" scoped>
.carrier-query-service {
  .info-card {
    border-left: 4px solid #409eff;
    background: #ecf5ff;
    padding: 12px 16px;
    border-radius: 4px;
    margin-bottom: 16px;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }
  .el-alert {
    margin-bottom: 16px;
  }
  .empty-tip {
    font-size: 12px;
    color: #e6a23c;
    margin-top: 4px;
  }
  .action-footer {
    text-align: right;
    padding-top: 8px;
  }
}
</style>
