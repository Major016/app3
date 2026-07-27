<template>
  <!--云手机封卡测试 -->
  <section class="component"  data-area-id="525">
    <el-form label-width="50px" :model="testCardModalForm" ref="testCardForm">
      <el-form-item label=" " prop="reason">
        <span class="el-icon-warning"></span>
        <span>
          &nbsp;&nbsp;将发起测试，请选择测试内容，选择后点击确认后发起
        </span>
      </el-form-item>
      <el-row type="flex">
        <el-col :span="11">
          <el-form-item
            label=""
            prop="optType"
            :rules="[{ required: true, message: '请选择' }]"
          >
            <el-radio-group
              v-model="testCardModalForm.optType"
              @change="handleChangeRadio"
            >
              <el-radio label="SMS">短信</el-radio>
              <el-radio label="CALL">话务</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item
            v-if="testCardModalForm.optType === 'CALL'"
            label=""
            prop="phone"
            :rules="[
              {
                required: true,
                message: '请输入手机号',
                trigger: 'change',
              },
              {
                pattern: /^1[3-9]\d{9}$/,
                message: '请输入正确的手机号',
                trigger: 'change',
              },
            ]"
          >
            <el-input
              style="margin-left: 10px"
              v-model="testCardModalForm.phone"
              placeholder="请输入手机号"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <div class="confirm-button">
      <el-button class="bgf" @click="close" data-btn-id="526"> 取消 </el-button>
      <el-button @click="handleClickSealaCardForm" data-btn-id="527">确定</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { namespace, State, Getter } from "vuex-class";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { SoftphoneService } from "~/services/common-service/softphone.service";
import { CollectionWorkbenchService } from "~/services/collection-workbench/collection-workbench.service";
import { Emit, Prop, Watch } from "vue-property-decorator";
const WorkCall = namespace("workCall");
const SoftphoneModule = namespace("softphone");
@Component({
  components: {},
})
export default class CloudSmsTestDetail extends Vue {
  @WorkCall.State private isEnd;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;
  @Dependencies(SoftphoneService) private softphoneService: SoftphoneService;
  @SoftphoneModule.State private sessionId;
  @SoftphoneModule.State private isReady: any;
  @SoftphoneModule.State private isLogin: any;
  @SoftphoneModule.State private isAllowCall: any;

  private testCardModalForm = {
    optType: "SMS", // 短信话务
    phone: "", // 手机号
  };

  @Emit("close")
  public close() {} // 关闭弹窗

  private handleChangeRadio(value) {
    if (value === "SMS") {
      // 短信
      this.testCardModalForm.phone = ""; // 清空手机号
    }
  }

  private addCommonLog(content) {
    // 添加记录
    window.$logReport(content);
  }

  private handleClickSealaCardForm() {
    // 表单效验
    (this.$refs["testCardForm"] as any).validate((valid) => {
      if (valid) {
        console.log(this.isReady, this.isLogin, this.isAllowCall, "-----");
        // 话务
        if (this.testCardModalForm.optType === "CALL") {
          // 判断话务状态
          if (!(this.isReady && this.isLogin && this.isAllowCall)) {
            this.$message.error("不可拨号，请检查话务状态！");
            return;
          }
          //  获取话务相关信息
          this.caseFollowSpaceService
            .cloudPhoneCallSim({ phone: this.testCardModalForm.phone })
            .then((res) => {
              if (typeof res === "object" && res) {
                const { callId, callingNumber, businessCode, virtualCode } =
                  res;
                // 测试话务
                this.softphoneService
                  .callEncodedial(
                    {
                      userData: {
                        businessCode,
                        callId,
                        callingNumber,
                        contId: 0,
                        isNeedSendFlashLetter: "NO",
                        virtualCode,
                        inboundBusinessCode: businessCode,
                      },
                      isEncodeCustomer: 1,
                      tel: virtualCode,
                      extensions: { CPNDigits: callingNumber },
                    },
                    this.sessionId
                  )
                  .subscribe((res) => {
                    this.close(); // 关闭弹窗
                  });
              }
            });
        } else {
          // 测试短信
          this.caseFollowSpaceService.cloudPhoneSimSendSms({}).then((res) => {
            this.$message.success("操作成功"); // 提示
            this.close(); // 关闭弹窗
            (this.$refs["testCardForm"] as any).resetFields(); // 重置表单
          });
        }
      }
    });
  }
}
</script>

<style lang="less" scoped>
.el-icon-warning {
  color: #fa9227;
}
</style>
