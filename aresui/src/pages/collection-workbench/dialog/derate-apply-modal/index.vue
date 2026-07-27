<template>
  <div class="derate-apply-modal">
    <el-dialog
      title="减免申请"
      :visible.sync="modalVisible"
      width="62%"
      v-dialogDrag
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :before-close="onBeforeClose"
      append-to-body
      data-area-id="188"
      :data-area-attach-value="modalInfo.uid"
    >
      <section class="component">
        <el-descriptions>
          <template slot="title">
            <template>最高减免金额：</template>
            <template>
              <span style="color: red">
                <template v-if="modalInfo.reductionMaxAmount">
                  {{ modalInfo.reductionMaxAmount }}
                  元
                </template>
                <template v-else> 不可减免 </template>
              </span>
            </template>
          </template>
          <template slot="title">
            <div class="reason-wrapper" v-if="!modalInfo.reductionMaxAmount && modalInfo.reason" >
              原因：
              <template>
                <span style="color: red">
                  <template>
                    {{ modalInfo.reason }}
                  </template>
                </span>
              </template>
            </div>
          </template>
        </el-descriptions>
        <el-row :gutter="20"  class="row-spacing">
          <el-col :span="12" >
              <span class="second-font-size">您当月剩余可用减免额度：</span>
              <span style="color: red" class="second-font-size" >
                  {{
                      (modalInfo.userLargestReductionAmount !== undefined &&
                      modalInfo.userLargestReductionAmount !== null
                        ? modalInfo.userLargestReductionAmount
                        : "-") + " 元"
                    }}
               </span>
          </el-col>
          <el-col :span="12">
            <span class="second-font-size">客户最高减免金额：</span>
            <span style="color: red" class="second-font-size">
              {{
                (modalInfo.customerLargestReductionAmount !== undefined &&
                modalInfo.customerLargestReductionAmount !== null
                  ? modalInfo.customerLargestReductionAmount
                  : "-") + " 元"
              }}
            </span>
          </el-col>
        </el-row>
        <el-row :gutter="20" class="row-spacing">
          <el-col :span="12">
            <span>客户姓名:</span>
            {{ modalInfo.customerName }}
          </el-col>
          <el-col :span="12">
            <span>uid:</span>
            {{ modalInfo.uid }}
          </el-col>
        </el-row>
        <el-descriptions>
          <template slot="title"> 减免操作 </template>
        </el-descriptions>
        <el-form
          ref="modalForm"
          label-width="90px"
          :inline="true"
          :model="modalForm"
          :rules="rules"
        >
          <el-form-item prop="adjustExceed" label="减免范围：">
            <el-select
              clearable
              v-model="modalForm.adjustExceed"
              @change="handleChangeAdjustExceed"
              placeholder="请选择"
            >
              <el-option
                v-for="(v, i) in adjustScopeOptions"
                :key="i"
                :label="v.label"
                :value="v.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item prop="adjustType" label="减免分类：">
            <el-select
              clearable
              v-model="modalForm.adjustType"
              @change="handleChangeAdjustType"
              placeholder="请选择"
            >
              <el-option
                v-for="(v, i) in optionsInfo"
                :key="i"
                :label="v.adjustGroupName"
                :value="v.adjustGroupCode"
              />
            </el-select>
          </el-form-item>

          <el-form-item prop="adjustReason" label="减免原因：">
            <el-select
              clearable
              v-model="modalForm.adjustReason"
              placeholder="请选择"
            >
              <el-option
                v-for="(v, i) in adjustReasonOp"
                :key="i"
                :label="v.adjustReasonName"
                :value="v.adjustReasonCode"
              />
            </el-select>
          </el-form-item>

          <el-form-item
            label-width="110px"
            prop="adjustTotalAmount"
            label="减免申请金额："
          >
            <el-input
              clearable
              v-model="modalForm.adjustTotalAmount"
              placeholder="请输入"
            >
              <i slot="suffix">元</i>
            </el-input>
          </el-form-item>

          <el-form-item label="">
            <el-button
              type="primary"
              @click="handleClickTrial"
              data-btn-id="192"
              :disabled="canTrial"
            >
              试算
            </el-button>
            <div v-show="isRedraw" style="color: red">(请重新试算)</div>
          </el-form-item>
        </el-form>
        <el-checkbox
          v-auth="authControlMethod.isShowJmcheckBoxText"
          class="checkbox_checked"
          :disabled="!isDisabledCheck"
          v-model="checked"
        >
          需签署赋强公证
        </el-checkbox>
        <el-form
          ref="modalForm1"
          label-width="100px"
          :rules="isUploadRule"
          :model="modalForm"
        >
          <el-form-item label="试算结果：" prop="afterTrialArr">
            <el-table :data="modalForm.afterTrialArr" style="width: 100%">
              <el-table-column
                prop="orderNo"
                show-overflow-tooltip
                label="订单号"
              />
              <el-table-column prop="bankName" label="资金方" />
              <el-table-column
                prop="assetId"
                show-overflow-tooltip
                label="资金包"
              />
              <el-table-column prop="orderOverDueStatus" label="逾期状态" />
              <el-table-column prop="totalLeftPrincipal" label="剩余未还本金" />
              <el-table-column prop="feeTotal" label="剩余未还总息费" />
              <el-table-column prop="adjustAmount" label="减免金额" />
              <el-table-column
                label="是否赋强公证"
                v-if="!!isCheckBox && checked"
              >
                <template slot-scope="{ row }">
                  {{
                    row.supportNotary === "YES" && row.inNotary === "NO"
                      ? "√"
                      : ""
                  }}
                </template>
              </el-table-column>
            </el-table>
          </el-form-item>
          <el-form-item prop="description" label="减免说明：">
            <el-input
              v-model="modalForm.description"
              type="textarea"
              :rows="4"
              placeholder="请输入"
              clearable
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="附件来源：" prop="fileSource">
            <el-select
              clearable
              v-model="modalForm.fileSource"
              placeholder="请选择"
            >
              <el-option
                v-for="(v, i) in accessoryOptions"
                :key="i"
                :label="v.label"
                :value="v.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="上传附件：" prop="fileId">
            <el-upload
              ref="uploadRef"
              class="replenish-upload-modal"
              multiple
              :headers="headers"
              :action="uploadUrl"
              :data="{ fileSource: modalForm.fileSource }"
              :on-progress="handleProgress"
              :on-success="handleSuccess"
              :on-change="handleBeforeUpload"
              :on-error="handleError"
              :file-list="fileList"
              :limit="100"
              :auto-upload="false"
            >
              <el-button
                slot="trigger"
                size="small"
                type="primary"
                :disabled="loading"
                :loading="loading"
                data-btn-id="193"
              >
                选取文件
              </el-button>
              <el-button
                plain
                :disabled="fileList.length === 0 || !!modalForm.fileId"
                :loading="loading"
                style="margin-left: 10px"
                @click="submitUpload"
                data-btn-id="194"
              >
                点击上传
              </el-button>
              <div slot="tip" class="el-upload__tip">
                支持.zip、.jpg、.jpeg、.png、.pdf，大小限制 ≤ 20M
              </div>
            </el-upload>
            <CommonUpload v-if="fileList.length>0" :fileList="fileList" @handleDelete="handleDelete" :uid="modalInfo.uid" />
          </el-form-item>
        </el-form>

        <div style="color: red; margin-left: 25px">
          注：客户
          <span>
            {{
              modalInfo.expireDayAutoAdjust !== undefined &&
              modalInfo.expireDayAutoAdjust !== null
                ? modalInfo.expireDayAutoAdjust
                : " - "
            }}
          </span>
          日内未按约定还款本次减免将被自动取消
        </div>
        <div class="confirm-button">
          <el-button
            @click="modalVisible = false"
            :loading="loading"
            data-btn-id="190"
          >
            取 消
          </el-button>
          <el-button
            @click="handleSubmitForm"
            :disabled="canTrial"
            :loading="loading"
            data-btn-id="189"
          >
            确 定
          </el-button>
        </div>
      </section>
    </el-dialog>
  </div>
</template>

  <script lang="ts">
import { Loading } from "element-ui";
import { Vue, Component, Prop, Watch } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { DerateApplyModalService } from "~/services/collection-workbench/derate-apply-modal.service";
import app from "~/config/app.config";
import { NetService } from "~/utils/net.service";
import { commonService } from "~/config/server";
import { StorageService } from "~/utils/storage.service";
import { authControl } from "~/utils/authControl";
import { State } from "vuex-class";

interface OptionItem {
  adjustGroupCode: string;
  adjustGroupName: string;
  reasonBoList: [];
}

@Component({
  components: {
    CommonUpload: () => import("~/components/upload-list/index.vue"),
  },
})
export default class LifecyclePressureModal extends Vue {
  @Dependencies(DerateApplyModalService)
  private derateApplyModalService: DerateApplyModalService;

  @State private controlResource;

  @Prop({ type: String, default: "" }) private uid;
  @Prop({ type: Object }) private auth;

  private loading = false;
  private checked = true;
  private modalVisible = false;
  private isClickAfterTrial = false;
  private fileList: any[] = [];

  // 保存试算后的值 用来对比试算后是否做过修改
  private afterTrial = {
    adjustExceed: "",
    adjustType: "",
    adjustReason: "",
    adjustTotalAmount: "",
  };

  private modalForm: any = {
    adjustExceed: "O",
    adjustType: "",
    adjustReason: "",
    adjustTotalAmount: "",
    description: "",
    fileId: "",
    afterTrialArr: [],
  };

  // 定时器
  private interval: any = null;
  private interCount: number = 0;
  private interMaxPollingAttempts: number = 120;
  private interPollingIntervalDuration: number = 1000;
  //  全局loading
  private fullScreenLoading: any = null;

  private modalInfo: any = {};
  private acceptType = [".zip", ".jpg", ".jpeg", ".png", ".pdf"];

  private adjustScopeOptions = [
    {
      label: "只查询逾期的分期",
      value: "O",
    },
    {
      label: "逾期计划及M0当期",
      value: "U",
    },
    {
      label: "全部",
      value: "A",
    },
  ];

  private accessoryOptions = [
    {
      label: "邮箱",
      value: "邮箱",
    },
    {
      label: "微信",
      value: "微信",
    },
    {
      label: "IB",
      value: "IB",
    },
    {
      label: "APP",
      value: "APP",
    },
    {
      label: "工单",
      value: "工单",
    },
    {
      label: "其他",
      value: "其他",
    },
  ];

  private optionsInfo: OptionItem[] = [];

  private rules = {
    adjustExceed: [
      { required: true, message: "请选择减免范围", trigger: "change" },
    ],
    adjustType: [
      { required: true, message: "请选择减免分类", trigger: "change" },
    ],
    adjustReason: [
      { required: true, message: "请选择减免原因", trigger: "change" },
    ],
    adjustTotalAmount: [
      {
        required: true,
        validator: this.adjustTotalAmountValidator,
        trigger: "change",
      },
    ],
  };

  private rules1 = {
    afterTrialArr: [
      {
        required: true,
        message: "请试算结果",
        trigger: "change",
      },
    ],
    description: [
      {
        required: true,
        message: "请输入减免说明",
        trigger: "change",
      },
    ],
  };

  private rules2 = {
    afterTrialArr: [
      {
        required: true,
        message: "请试算结果",
        trigger: "change",
      },
    ],
    description: [
      {
        required: true,
        message: "请输入减免说明",
        trigger: "change",
      },
    ],
    fileSource: [
      {
        required: true,
        message: "请选择附件来源",
        trigger: "change",
      },
    ],
    fileId: [{ required: true, message: "请上传附件", trigger: "change" }],
  };

  // 是否可试算
  // 减免分类为账损减免时，不可试算，也不可提交减免申请
  get canTrial() {
    if ("账损减免" === this.modalForm.adjustType) {
      return true;
    } else {
      return false;
    }
  }

  get authControlMethod() {
    return authControl(this.$route.query.from);
  }

  get isCheckBox() {
    return (
      (this.controlResource || []).findIndex(
        (x) => x.id === authControl(this.$route.query.from).isShowJmcheckBoxText
      ) > -1
    );
  }

  get isDisabledCheck() {
    return (
      (this.controlResource || []).findIndex(
        (x) => x.id === authControl(this.$route.query.from).isShowJmcheckBox
      ) > -1
    );
  }

  get isRedraw() {
    if (
      this.afterTrial.adjustExceed === this.modalForm.adjustExceed &&
      this.afterTrial.adjustType === this.modalForm.adjustType &&
      this.afterTrial.adjustTotalAmount === this.modalForm.adjustTotalAmount
    ) {
      return false;
    } else if (!this.isClickAfterTrial) {
      return false;
    } else {
      return true;
    }
  }

  get adjustReasonOp() {
    const findOp = this.optionsInfo.find(
      (v) => v.adjustGroupCode === this.modalForm.adjustType
    );
    return findOp?.reasonBoList || [];
  }

  get isUploadRule() {
    if (this.modalForm.adjustType === "普通减免") {
      return this.rules1;
    } else if (this.modalForm.adjustType === "特殊减免") {
      return this.rules2;
    } else if (this.modalForm.adjustType === "账损减免") {
      return {};
    }
    return this.rules1;
  }

  // 获取上传文件头部信息
  private get headers() {
    const token =
      StorageService.getItem("userToken", StorageService.session) || "";
    return {
      "X-UserToken": token,
    };
  }

  private get uploadUrl() {
    return [
      app.url.server,
      NetService.generateRequestUrl(
        commonService.uploadFileController.uploadFile
      ),
    ].join("/");
  }

  @Watch("modalInfo", { deep: true }) private changeUserType(newVal, lodVal) {
      this.rules.adjustTotalAmount = [
        {
          required: true,
          validator: this.adjustTotalAmountValidator2,
          trigger: "change",
        },
      ];
  }

  @Watch("fileList") private changeFileList(newVal) {
    if (newVal.length && this.modalForm.adjustType === "特殊减免") {
      this.rules1["fileId"] = [
        { required: true, message: "请上传附件", trigger: "change" },
      ];
    }
    if (!newVal.length && this.modalForm.adjustType === "普通减免") {
      this.rules1 = {
        afterTrialArr: [
          {
            required: true,
            message: "请试算结果",
            trigger: "change",
          },
        ],
        description: [
          {
            required: true,
            message: "请输入减免说明",
            trigger: "change",
          },
        ],
      };
    }
    if (!newVal.length) {
      (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate("fileId");
      (this.$refs["uploadRef"] as HTMLFormElement)?.clearFiles();
      this.modalForm.fileId = "";
    }
  }

  @Watch("modalVisible") private changeVisiable(newVal, lodVal) {
    if (newVal) {
      this.getOptions();
      this.$nextTick(() => {
        (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate(
          "afterTrialArr"
        );
        (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate(
          "description"
        );
      });
    } else {
      this.checked = true;
      this.fileList = [];
      this.isClickAfterTrial = false;
      this.optionsInfo = [];
      this.modalInfo = {};
      this.modalForm = {
        adjustExceed: "O",
        adjustType: "",
        adjustReason: "",
        adjustTotalAmount: "",
        description: "",
        fileId: "",
        afterTrialArr: [],
      };
      this.afterTrial = {
        adjustExceed: "",
        adjustType: "",
        adjustReason: "",
        adjustTotalAmount: "",
      };
      this.rules = {
        adjustExceed: [
          { required: true, message: "请选择减免范围", trigger: "change" },
        ],
        adjustType: [
          { required: true, message: "请选择减免分类", trigger: "change" },
        ],
        adjustReason: [
          { required: true, message: "请选择减免原因", trigger: "change" },
        ],
        adjustTotalAmount: [
          {
            required: true,
            validator: this.adjustTotalAmountValidator,
            trigger: "change",
          },
        ],
      };

      this.rules1 = {
        afterTrialArr: [
          {
            required: true,
            message: "请试算结果",
            trigger: "change",
          },
        ],
        description: [
          {
            required: true,
            message: "请输入减免说明",
            trigger: "change",
          },
        ],
      };

      this.rules2 = {
        afterTrialArr: [
          {
            required: true,
            message: "请试算结果",
            trigger: "change",
          },
        ],
        description: [
          {
            required: true,
            message: "请输入减免说明",
            trigger: "change",
          },
        ],
        fileSource: [
          {
            required: true,
            message: "请选择附件来源",
            trigger: "change",
          },
        ],
        fileId: [{ required: true, message: "请上传附件", trigger: "change" }],
      };
      (this.$refs["uploadRef"] as HTMLFormElement)?.clearFiles();
      (this.$refs["modalForm"] as HTMLFormElement)?.resetFields();
      (this.$refs["modalForm1"] as HTMLFormElement)?.resetFields();
    }
  }

  private adjustTotalAmountValidator(rule, value, callback) {
    const reductionMaxAmount =
      this.modalInfo?.reductionMaxAmount != null
        ? this.modalInfo?.reductionMaxAmount
        : 0;

    if (!value || value === "" || value === null) {
      callback(new Error("请输入减免申请金额！"));
    } else if (Number(value) > Number(reductionMaxAmount)) {
      callback(new Error("减免金额超出最高减免金额，请重新填写！"));
    } else if (!/^\d+(\.\d{1,2})?$/.test(value)) {
      callback(new Error("输入不合法，请重新输入！"));
    } else if (Number(value) <= 0) {
      callback(new Error("请输入大于0的数"));
    } else {
      callback();
    }
  }

  private adjustTotalAmountValidator2(rule, value, callback) {
    const reductionMaxAmount =
      this.modalInfo?.reductionMaxAmount !== undefined &&
      this.modalInfo?.reductionMaxAmount !== null
        ? this.modalInfo?.reductionMaxAmount
        : 0;

    if (!value || value === "" || value === null) {
      callback(new Error("请输入减免申请金额！"));
    } else if (Number(value) > Number(reductionMaxAmount)) {
      callback(new Error("减免金额超出最高减免金额，请重新填写！"));
    } else if (!/^\d+(\.\d{1,2})?$/.test(value)) {
      callback(new Error("输入不合法，请重新输入！"));
    } else if (Number(value) <= 0) {
      callback(new Error("请输入大于0的数"));
    } else {
      callback();
    }
  }

  private clearInter() {
    clearInterval(this.interval);
    this.interval = null;
    this.interCount = 0;
    this.fullScreenLoading?.close();
  }

  private getInfoResult(requestSerial) {
    this.derateApplyModalService
      .getAmountResult({
        requestSerial,
      })
      .subscribe((res) => {
         if (typeof res === "number") {
             this.clearInter();
        }else if (res?.code !== 10000015) {
          if (res?.data?.message) {
            this.$notify.error({
              title: "",
              message: `${res?.data?.message}`,
              customClass: "derate-apply-new-notify",
            });
          }
          this.modalInfo = { ...res.data };
          this.modalForm.adjustTotalAmount = "";
          this.clearInter();
        }
      });
  }
  private getInfo() {
    this.fullScreenLoading = Loading.service({
      fullscreen: true,
      lock: true,
      text: "",
    });
    this.derateApplyModalService
      .getAmount({
        uid: this.uid,
        adjustType: this.modalForm.adjustType,
        adjustExceed: this.modalForm.adjustExceed,
      })
      .subscribe((res) => {
        if (res?.code === 200) {
          this.interval = setInterval(() => {
            if (this.interCount >= this.interMaxPollingAttempts) {
               this.$notify.error("系统请求超时，请稍后再试");
              this.clearInter();
              return;
            }
            this.getInfoResult(res?.data?.requestSerial);
            this.interCount++;
          }, this.interPollingIntervalDuration);
        } else {
          this.fullScreenLoading?.close();
        }
      });
  }


  private getAuth(id) {
      return  (this.controlResource || []).findIndex(
          (x) => x.id === id
        ) > -1
  }


  private getOptions() {
    this.derateApplyModalService.getEnumConfig({}).subscribe((res) => {
      if (res !== 500 && res !== 422) {
        let defaultAdjustType = "";
        if(this.getAuth(this.auth?.generalDeduction)){
              defaultAdjustType = "普通减免";
        }else if(this.getAuth(this.auth?.particularDeduction)){
              defaultAdjustType = "特殊减免";
        }else if(this.getAuth(this.auth?.badDebtRelief)){
              defaultAdjustType = "账损减免";
        }

        const newList:any = [];
        res?.data?.forEach(item => {
          if(this.getAuth(this.auth?.generalDeduction) && item?.adjustGroupName === '普通减免'){
            newList.push(item)
          }else if(this.getAuth(this.auth?.particularDeduction) && item?.adjustGroupName === '特殊减免'){
            newList.push(item)
          }else if(this.getAuth(this.auth?.badDebtRelief) && item?.adjustGroupName === '账损减免'){
            newList.push(item)
          }
        })
        this.optionsInfo = newList;
        this.modalForm.adjustType = defaultAdjustType || "";
      }
    });
  }

  private handleChangeAdjustExceed(value) {
    if (value && this.modalForm.adjustType) {
      this.getInfo();
    }
  }

  private handleChangeAdjustType(value) {
    this.modalForm.adjustReason = "";
    if (value === "普通减免") {
      (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate("fileSource");
      (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate("fileId");
      this.rules.adjustTotalAmount = [
        {
          required: true,
          validator: this.adjustTotalAmountValidator,
          trigger: "change",
        },
      ];
    } else if (value === "特殊减免") {
      this.rules.adjustTotalAmount = [
        {
          required: true,
          validator: this.adjustTotalAmountValidator2,
          trigger: "change",
        },
      ];
    }

    if (value && this.modalForm.adjustExceed) {
      this.getInfo();
    }
  }

  private handleBeforeUpload(file) {
    const fileName = file.name.substring(file.name.lastIndexOf("."));
    const lowerFileName = fileName.toLowerCase?.();

    if (!this.acceptType.includes(lowerFileName)) {
      this.$message.error("文件类型错误，请重新上传");
      return false;
    }
    const isLt20M = file.size / 1024 / 1024 < 20;
    if (!isLt20M) {
      this.$message.error("上传文件大小不能超过 20MB!");
      return false;
    }
    if (file.status === "ready") {
      this.fileList.push({ ...file });
      this.modalForm.fileId = "";
      const obj = {};
      this.fileList = this.fileList.reduce((a, b) => {
        if (!obj[b.name] && b.status === "ready") {
          obj[b.name] = true && a.push(b);
        }
        return a;
      }, []);
    }
  }

  private handleProgress(event, file, fileList) {
    this.loading = true;
  }

  private handleSuccess(response, file, fileList) {
    this.loading = false;
    this.modalForm.fileId = response.data.fileId;
    (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate("fileId");
    this.fileList = fileList;
  }

  private handleDelete(file) {
    this.fileList = this.fileList.filter((item) => item.uid !== file.uid);
  }

  private handleError(error, file, fileList) {
    this.loading = false;
    const err = JSON.parse(error.message);
    if (err.message) {
      this.$notify.error(err.message);
    }
    if (file.status === "fail") {
      this.fileList = this.fileList.filter((item) => item.uid !== file.uid);
      this.fileList.push({ ...file });
    }
  }

  private submitUpload() {
    (this.$refs["uploadRef"] as HTMLFormElement)?.submit();
  }

  private trialResult(requestSerial) {
    this.derateApplyModalService
      .trialResult({
        requestSerial,
      })
      .subscribe((res) => {
         if (typeof res === "number") {
             this.clearInter();
        }else if (res?.code !== 10000015) {
          this.isClickAfterTrial = true;
          this.afterTrial = {
            ...this.modalForm,
          };
          this.modalForm.afterTrialArr = res.data;
          (this.$refs["modalForm1"] as HTMLFormElement)?.clearValidate(
            "afterTrialArr"
          );
          this.clearInter();
        }
      });
  }

  private async handleClickTrial() {
    try {
      const valid = await (
        this.$refs["modalForm"] as HTMLFormElement
      )?.validate();

      if (valid) {
        const params = {
          uid: this.uid,
          adjustExceed: this.modalForm.adjustExceed,
          adjustType: this.modalForm.adjustType,
          adjustTotalAmount: this.modalForm.adjustTotalAmount,
          availableAdjustAmount: this.modalInfo.availableAdjustAmount,
        };
        this.modalForm.afterTrialArr = [];
        this.fullScreenLoading = Loading.service({
          fullscreen: true,
          lock: true,
          text: "",
        });
        this.derateApplyModalService.trial({ ...params }).subscribe((res) => {
          if (res?.code === 200) {
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.trialResult(res?.data?.requestSerial);
              this.interCount++;
            }, this.interPollingIntervalDuration);
          } else {
            this.fullScreenLoading?.close();
          }
        });
      }
    } catch (error) {
      console.log("error", error);
    }
  }

  private submitResult(requestSerial) {
    this.derateApplyModalService
      .applyResult({
        requestSerial,
      })
      .subscribe((res) => {
        if (typeof res === "number") {
          this.clearInter();
        }else if (res?.code !== 10000015) {
          this.$message.success("操作成功");
          this.modalVisible = false;
          this.clearInter();
        }
      });
  }

  private async handleSubmitForm() {
    try {
      const valid = await Promise.all([
        (this.$refs["modalForm"] as HTMLFormElement)?.validate(),
        (this.$refs["modalForm1"] as HTMLFormElement)?.validate(),
      ]);
      if (valid && !this.isRedraw && this.modalForm.afterTrialArr.length > 0) {
        const files = this.fileList?.map((v) => v?.response?.data?.fileId);
        const params = {
          uid: this.uid,
          customerName: this.modalInfo.customerName,
          adjustExceed: this.modalForm.adjustExceed,
          adjustType: this.modalForm.adjustType,
          adjustReason: this.modalForm.adjustReason,
          adjustTotalAmount: this.modalForm.adjustTotalAmount,
          availableAdjustAmount: this.modalInfo.availableAdjustAmount,
          fileIdList: files[0] ? files : undefined,
          uidMaxAdjustAmount: this.modalInfo.reductionMaxAmount,
          description: this.modalForm.description,
          needNotary: !!this.isCheckBox && this.checked ? "YES" : "NO",
        };

        const isfqgz = this.modalForm.afterTrialArr.some(
          (v) => v.supportNotary === "YES" && v.inNotary === "NO"
        );

        if (!!this.isCheckBox && this.checked && !isfqgz) {
          this.$message.warning("该客户无【可赋强公证】的减免订单");
        }
        this.fullScreenLoading = Loading.service({
          fullscreen: true,
          lock: true,
          text: "",
        });
        this.derateApplyModalService.apply({ ...params }).subscribe((res) => {
          if (res?.code === 200) {
            this.interval = setInterval(() => {
              if (this.interCount >= this.interMaxPollingAttempts) {
                this.$notify.error("系统请求超时，请稍后再试");
                this.clearInter();
                return;
              }
              this.submitResult(res?.data?.requestSerial);
              this.interCount++;
            }, this.interPollingIntervalDuration);
          } else {
            this.fullScreenLoading?.close();
          }
        });
      }
    } catch (error) {
      console.log(error);
    }
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: 188,
      xBtnId: 191,
      xAreaAttachValue: this.uid,
    });
  }

   private beforeDestroy() {
      if(this.interval){
       clearInterval(this.interval);
      }
  }

}

</script>

<style lang="less">
.replenish-upload-modal {
  .el-upload-list.el-upload-list--text {
    display: none;
  }
}
.checkbox_checked {
  margin-bottom: 20px;
  .el-checkbox__label {
    color: #606266 !important;
  }
}
</style>
<style lang='less' scoped>
.reason-wrapper {
  display: inline-block;
  margin-left: 112px;
}
.row-spacing {
  margin-bottom: 20px;
}

.second-font-size {
  font-size: 14px;
  font-weight: 700;
  color: rgb(48, 49, 51);
}

.second-font-size-val {
  font-size: 14px;
  font-weight: 700;
  color: red;
}
</style>
