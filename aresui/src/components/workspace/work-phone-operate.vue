<template>
  <div class="work-phone-operate">
    <div class="work-phone-operate-svg">
      <el-dropdown @command="handleClickWorkPhone">
        <div>
          <svg-icon
            class="el-dropdown-link"
            v-if="
              isShutDownText.isSuspend === '1' ||
              isShutDownText.cloudIsSuspend === '1'
            "
            iconName="work-phone-forbiden"
          />
          <svg-icon
            v-else
            class="el-dropdown-link"
            iconName="work-phone-operate"
          />
        </div>
        <el-dropdown-menu class="work-phone-operate-select" slot="dropdown">
          <el-dropdown-item
            v-for="item in options"
            :key="item.key"
            :command="item.key"
            v-auth="item.id"
          >
            <span v-if="item.key === 'a'">
              手机号
              <svg-icon
                v-if="isShutDownText.isSuspend === '1'"
                class="minus-circle-fill-svg"
                iconName="minus-circle-fill"
              />：
              {{ item.name }}
            </span>
            <span v-else-if="item.key === 'b'">
              手机号(云)
              <svg-icon
                v-if="isShutDownText.cloudIsSuspend === '1'"
                class="minus-circle-fill-svg"
                iconName="minus-circle-fill"
              />
              ：
              {{ item.name }}
            </span>
            <span v-else>
              {{ item.name }}
            </span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>

    <el-dialog
      :title="(status === 'SHUTDOWN' ? '关机' : '重启') + '原因'"
      :visible.sync="modalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="500px"
      :data-area-id="modalTraceValues.areaId"
      :before-close="onBeforeClose"
    >
      <section class="component">
        <el-form :model="form" label-width="20px" ref="model" :rules="rules">
          <el-form-item label=" " prop="reason">
            <el-input
              type="textarea"
              :rows="5"
              placeholder="请输入内容"
              v-model="form.reason"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        <div class="confirm-button">
          <el-button
            class="bgf"
            @click="modalVisiable = false"
            :data-btn-id="modalTraceValues.cancel"
            >取消</el-button
          >
          <el-button
            @click="handleClickSubmit"
            :data-btn-id="modalTraceValues.confirm"
            >确定</el-button
          >
        </div>
      </section>
    </el-dialog>
    <!-- 工作手机状态 弹窗 -->
    <el-dialog
      title="工作手机状态"
      :visible.sync="statusModalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="500px"
    >
      <section class="component">
        <div class="phone-status-section">
          <div class="phone-status-section-title">当前使用卡槽信息</div>
          <el-form label-width="100px">
            <el-row>
              <el-col :span="12">
                <el-form-item label="SIM卡槽:">
                  卡槽{{ phoneStatusData.currentSimSlot }}
                  <el-button
                    type="text"
                    size="mini"
                    style="margin-left: 10px;"
                    @click="handleClickChangeSlot"
                  >更换卡槽</el-button>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="SIM卡号码:">
                  {{ phoneStatusData.currentSimPhone || '--' }}
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="12">
                <el-form-item>
                  <template slot="label"><span class="el-icon-warning"></span> 电话:</template>
                  {{ isShutDownText.isSuspend === "0" ? "--" : null }}
                  {{ isShutDownText.isSuspend === "1" && textErr("话务") ? "疑似封停" : "--" }}
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item>
                  <template slot="label"><span class="el-icon-warning"></span> 短信:</template>
                  {{ isShutDownText.isSuspend === "0" ? "--" : null }}
                  {{ isShutDownText.isSuspend === "1" && textErr("短信") ? "疑似封停" : "--" }}
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
        <div class="phone-status-section" style="margin-top: 16px;">
          <div class="phone-status-section-title">你的卡槽信息</div>
          <el-form label-width="100px">
            <el-row>
              <el-col :span="12">
                <el-form-item label="卡槽1:">
                  {{ phoneStatusData.sim1Phone || '--' }}
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="卡槽2:">
                  {{ phoneStatusData.sim2Phone || '--' }}
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
      </section>
    </el-dialog>
    <!-- 更换卡槽 二次确认弹窗 -->
    <el-dialog
      title="更换卡槽"
      :visible.sync="changeSlotConfirmVisible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="450px"
    >
      <section class="component">
        <p>确认从【卡槽{{ phoneStatusData.currentSimSlot }}】更换为【卡槽{{ targetSimSlot }}】嘛?</p>
        <p style="margin-top: 8px;">
           更换后，外呼、发短信、测试功能等均使用换绑后卡槽！！
        </p>
        <div class="confirm-button" style="margin-top: 16px;">
          <el-button class="bgf" @click="changeSlotConfirmVisible = false">取消</el-button>
          <el-button :loading="changeSlotLoading" @click="confirmChangeSlot">确认</el-button>
        </div>
      </section>
    </el-dialog>
    <!-- 封卡测试 弹窗 -->
    <el-dialog
      title="测试"
      :visible.sync="sealaCardModalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="500px"
    >
      <section class="component">
        <el-form
          label-width="50px"
          :model="sealaCardModalForm"
          ref="sealaCardForm"
        >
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
                  v-model="sealaCardModalForm.optType"
                  @change="handleChangeRadio"
                >
                  <el-radio label="SMS">短信</el-radio>
                  <el-radio label="CALL">话务</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item
                v-if="sealaCardModalForm.optType === 'CALL'"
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
                  v-model="sealaCardModalForm.phone"
                  placeholder="请输入手机号"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <div class="confirm-button">
          <el-button class="bgf" @click="sealaCardModalVisiable = false">
            取消
          </el-button>
          <el-button @click="handleClickSealaCardForm">确定</el-button>
        </div>
      </section>
    </el-dialog>
    <!-- 工作手机模版 弹窗 -->
    <el-dialog
      title="工作手机模版测试"
      :visible.sync="templateModalVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="800px"
    >
      <section class="component">
        <el-form
          label-width="50px"
          ref="templateForm"
          :model="templateModalForm"
        >
          <el-form-item label="" prop="tspType">
            <el-button
              class="test-detail"
              type="text"
              @click="handleClickTestDetail"
            >
              点击查看测试明细
            </el-button>
          </el-form-item>
          <el-form-item
            label="内容:"
            prop="content"
            :rules="[{ required: true, message: '请输入内容' }]"
          >
            <el-input
              type="textarea"
              :rows="5"
              placeholder="请输入内容"
              v-model="templateModalForm.content"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          <el-form-item>
            <p class="content-text">
              <span>
                {{ templateModalForm.content.length || 0 }}个字符，预计将按{{
                  (templateModalForm.content &&
                    Math.ceil(templateModalForm.content.length / 70)) ||
                  0
                }}条计费<br />
                说明：非行业短信话术后需要加“退订回T”<br />
                注：一条短信的容量为70个字符；大于70个字符，即为二条短信；大于140个字符<br />
                即为三条短信；以此类推<br />
              </span>
            </p>
          </el-form-item>
          <el-form-item
            label="场景:"
            prop="scene"
            :rules="[{ required: true, message: '请输入内容' }]"
          >
            <el-input
              type="text"
              placeholder="请输入内容"
              v-model="templateModalForm.scene"
              maxlength="20"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        <div class="confirm-button">
          <el-button class="bgf" @click="templateModalVisiable = false"
            >取消</el-button
          >
          <el-button @click="handleClickTemplateForm">确定</el-button>
        </div>
      </section>
    </el-dialog>
    <!-- 模板测试明细 -->
    <el-dialog
      title="今日测试明细"
      :visible.sync="testDetailVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="1000px"
    >
      <el-tabs v-model="activeName" @tab-click="handleClickTab">
        <el-tab-pane label="发送明细" name="first">
          <el-table :data="tableData1" style="width: 100%">
            <el-table-column prop="ani" label="发送对手机号" />
            <el-table-column prop="tspType" label="接收方运营商" />
            <el-table-column prop="dnis" label="接收方手机号" />
            <el-table-column
              prop="createdAt"
              :formatter="(row) => $filter.dateTimeFormat(row.createdAt)"
              label="发送时间"
            />
            <el-table-column
              prop="content"
              label="发送内容"
              show-overflow-tooltip
            />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="接收明细" name="second">
          <el-table :data="tableData2" style="width: 100%">
            <el-table-column prop="ani" label="发送方手机号" />
            <el-table-column prop="dnis" label="接收方手机号" />
            <el-table-column
              prop="receiveDate"
              :formatter="(row) => $filter.dateTimeFormat(row.receiveDate)"
              label="接收时间"
            />
            <el-table-column
              prop="content"
              label="接收内容"
              show-overflow-tooltip
            />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
    <!-- 云手机文案测试 -->
    <el-dialog
      title="云短信文案测试"
      :visible.sync="smsTemplateVisible"
      v-if="smsTemplateVisible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="800px"
    >
      <cloud-sms-template-test
        @close="smsTemplateVisible = false"
        @handleClickTestDetail="smsTemplateDetailVisible = true"
      ></cloud-sms-template-test>
    </el-dialog>
    <!-- 云手机文案测试详细 -->
    <el-dialog
      title="今日测试明细"
      :visible.sync="smsTemplateDetailVisible"
      v-if="smsTemplateDetailVisible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="1000px"
    >
      <cloud-sms-test-detail
        @close="smsTemplateDetailVisible = false"
        :smsTemplateDetailVisible="smsTemplateDetailVisible"
      >
      </cloud-sms-test-detail>
    </el-dialog>

    <!-- 云手机封卡测试 -->
    <el-dialog
      title="测试(云)"
      :visible.sync="cloudPhoneCardTestVisible"
      v-if="cloudPhoneCardTestVisible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="500px"
      destroy-on-close
    >
      <cloud-phone-card-test @close="cloudPhoneCardTestVisible = false">
      </cloud-phone-card-test>
    </el-dialog>

    <!-- 云手机重启 -->
    <el-dialog
      title="云重启原因"
      :visible.sync="cloudPhoneRestartVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :data-area-id="modalTraceValues.areaId"
      :before-close="onBeforeClose"
      append-to-body
      destroy-on-close
      width="500px"
    >
      <cloud-phone-restart
        @close="cloudPhoneRestartVisiable = false"
      ></cloud-phone-restart>
    </el-dialog>

    <!-- 云手机关机 -->
    <el-dialog
      title="云关机原因"
      :visible.sync="cloudPhoneShutDownVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      data-area-id="modalTraceValues.areaId"
      :before-close="onBeforeClose"
      append-to-body
      width="500px"
      destroy-on-close
    >
      <cloud-phone-down @close="cloudPhoneShutDownVisiable = false">
      </cloud-phone-down>
    </el-dialog>

    <!-- 云手机状态 -->
    <el-dialog
      title="云手机状态"
      :visible.sync="cloudPhoneStatusVisiable"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="500px"
      destroy-on-close
    >
      <cloud-phone-status
        @close="cloudPhoneStatusVisiable = false"
        :isShutDownText="isShutDownText"
      ></cloud-phone-status>
    </el-dialog>

    <!-- 运营商查询服务 -->
    <el-dialog
      title="运营商查询服务"
      :visible.sync="carrierQueryVisible"
      v-if="carrierQueryVisible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      append-to-body
      width="700px"
      destroy-on-close
    >
      <carrier-query-service
        :work-phone-account="workPhoneNumber"
        @close="carrierQueryVisible = false"
      />
    </el-dialog>
  </div>
</template>

<script lang="ts">
import { Vue, Component, Watch, Prop, Ref } from "vue-property-decorator";
import { State } from "vuex-class";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { CloudWechatService } from '~/services/common-service/cloud-wechat.service';
import { LoginService } from "~/services/management-service/login.service";
import { Dependencies } from "~/core/decorator";
import cloneDeep from "lodash.clonedeep";
import CloudSmsTemplateTest from "./cloud-phone-operate/cloud-sms-template-test.vue";
import CloudSmsTestDetail from "./cloud-phone-operate/cloud-sms-test-detail.vue";
import CloudPhoneCardTest from "./cloud-phone-operate/cloud-phone-card-test.vue";
import CloudPhoneRestart from "./cloud-phone-operate/cloud-phone-restart.vue";
import CloudPhoneDown from "./cloud-phone-operate/cloud-phone-down.vue";
import CloudPhoneStatus from "./cloud-phone-operate/cloud-phone-status.vue";
import CarrierQueryService from "./cloud-phone-operate/carrier-query-service.vue";

interface OptionsItem {
  key: string;
  name: string;
  id: number | string;
}

@Component({
  components: {
    CloudSmsTemplateTest,
    CloudSmsTestDetail,
    CloudPhoneCardTest,
    CloudPhoneDown,
    CloudPhoneRestart,
    CloudPhoneStatus,
    CarrierQueryService,
  },
})
export default class WorkPhoneOperate extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;
  @Dependencies(CloudWechatService) private cloudWechatService: CloudWechatService;
  @Dependencies(LoginService) private loginService: LoginService;

  @State private userData: any;
  @State private userToken: string;


  @Prop({ type: String, default: "" }) private workPhoneNumber;
  @Prop({ type: String, default: "" }) private cloudPhoneUser;
  @Ref("model") private model: any;

  // 云短信文案测试
  private smsTemplateVisible = false;
  // 云短信文案测试详细
  private smsTemplateDetailVisible = false;
  // 云手机封卡测试
  private cloudPhoneCardTestVisible = false;
  // 云手机重启
  private cloudPhoneRestartVisiable = false;
  // 云手机关机
  private cloudPhoneShutDownVisiable = false;
  // 云手机状态
  private cloudPhoneStatusVisiable = false;

  // 运营商查询服务
  private carrierQueryVisible = false;

  private testDetailVisiable = false;

  private templateModalVisiable = false;

  private sealaCardModalVisiable = false;

  private modalVisiable = false;

  private statusModalVisiable = false;

  private changeSlotConfirmVisible = false;
  private changeSlotLoading = false;

  private get phoneStatusData() {
    const data = this.userData || {};
    return {
      currentSimSlot: data.currentSimSlot || 1,
      sim1Phone: data.sim1Phone || '',
      sim2Phone: data.sim2Phone || '',
      currentSimPhone: data.currentSimPhone || ''
    };
  }

  private status = "SHUTDOWN";

  private activeName = "first";

  private interValTime: any = null;

  private tableData1: any[] = [];

  private tableData2: any[] = [];

  private isShutDownText: any = {
    isSuspend: "",
    msg: "",
    cloudIsSuspend: "",
    cloudMsg: [],
  };

  private form = {
    reason: "",
  };

  private sealaCardModalForm = {
    optType: "SMS",
    phone: "",
  };

  private templateModalForm = {
    tspType: "CU",
    content: "",
    scene: "",
  };

  private rules = {
    reason: [{ required: true, message: "请输入审批意见" }],
  };

  // 全量选项数据
  private allOptions: OptionsItem[] = [
    {
      key: "a",
      name: "",
      id: "",
    },
    {
      key: "b",
      name: "",
      id: "",
    },
    {
      key: "SEAL_A_CARD_TEXT",
      name: "封卡测试",
      id: 251560010291,
    },
    {
      key: "TEMPLATE_TEXT",
      name: "模版测试",
      id: 251560010292,
    },
    {
      key: "RESTART",
      name: "重启",
      id: 251560010293,
    },
    {
      key: "SHUTDOWN",
      name: "关机",
      id: 251560010294,
    },
    {
      key: "CLOUD_PHONE_SEAL_A_CARD_TEXT", // 封卡测试(云)
      name: "封卡测试(云)",
      id: 251560010352,
    },
    {
      key: "CLOUD_PHONE_TEMPLATE_TEXT", //云短信文案测试
      name: "云短信文案测试",
      id: 251560010351,
    },
    {
      key: "CARRIER_QUERY_SERVICE",
      name: "运营商查询服务",
      id: 251560012264,
    },
    {
      key: "CLOUD_PHONE_RESTART", // 重启(云)
      name: "重启(云)",
      id: 251560010339,
    },
    {
      key: "CLOUD_PHONE_SHUTDOWN", // 关机(云)
      name: "关机(云)",
      id: 251560010340,
    },
  ];

  // options 为全量数据的深拷贝
  private options: OptionsItem[] = cloneDeep(this.allOptions);

  // 没有手机号时需要隐藏的选项 key
  private hiddenOptionKeys = [
    "SEAL_A_CARD_TEXT",
    "TEMPLATE_TEXT",
    "RESTART",
    "SHUTDOWN",
    "CARRIER_QUERY_SERVICE",
  ];

  // 没有手机号的时候隐藏的菜单（从全量数据获取）
  private get hiddenOption(): OptionsItem[] {
    return this.allOptions.filter(item => this.hiddenOptionKeys.includes(item.key));
  }

  get modalTraceValues() {
    const map = {
      RESTART: {
        // 重启
        areaId: 486,
        confirm: 487,
        cancel: 488,
        close: 489,
      },
      SHUTDOWN: {
        // 关机
        areaId: 491,
        confirm: 492,
        cancel: 493,
        close: 494,
      },
      CLOUD_PHONE_RESTART: {
        // 重启(云)
        areaId: 535,
        confirm: 536,
        cancel: 537,
        close: 538,
      },
      CLOUD_PHONE_SHUTDOWN: {
        // 关机(云)
        areaId: 539,
        confirm: 540,
        cancel: 541,
        close: 542,
      },
    };
    return map[this.status] || {};
  }

  private textErr(str) {
    return this.isShutDownText.msg.includes(str);
  }

  private get canChangeSlot(): boolean {
    const { currentSimSlot, sim1Phone, sim2Phone } = this.phoneStatusData;
    return currentSimSlot === 1 ? !!sim2Phone : !!sim1Phone;
  }

  private get targetSimSlot(): number {
    return this.phoneStatusData.currentSimSlot === 1 ? 2 : 1;
  }

  private handleClickChangeSlot() {
    this.changeSlotConfirmVisible = true;
  }

  private confirmChangeSlot() {
    this.changeSlotLoading = true;
    this.caseFollowSpaceService.changeSimSlot(this.targetSimSlot).then(() => {
      this.$message.success('切换成功');
      this.changeSlotConfirmVisible = false;
      // 刷新 Store，触发 @Watch('workPhoneNumber') 并更新 phoneStatusData
      this.loginService.getUserByToken(this.userToken).subscribe((user) => {
        if (typeof user === 'object') {
          this.$store.dispatch('updateUserLoginData', user);
        }
      });
      // 立即刷新封停状态
      this.workPhoneIsSuspendReq();
    }).finally(() => {
      this.changeSlotLoading = false;
    });
  }

  @Watch("testDetailVisiable") private changeTestDetailVisiable(
    newVal,
    lodVal
  ) {
    if (newVal) {
      if (this.activeName === "first") {
        this.caseFollowSpaceService.workPhoneTmpltSendList().then((res) => {
          if (Array.isArray(res)) {
            this.tableData1 = res;
          }
        });
      }
    }
  }

  @Watch("modalVisiable") private changeVisble(newVal, lodVal) {
    if (!newVal) {
      this.model.resetFields();
    }
  }

  @Watch("sealaCardModalVisiable") private changeSealaCardModalVisiable(
    newVal,
    lodVal
  ) {
    if (!newVal) {
      (this.$refs["sealaCardForm"] as any).resetFields();
    }
  }

  @Watch("templateModalVisiable") private changeTemplateModalVisiable(
    newVal,
    lodVal
  ) {
    if (!newVal) {
      (this.$refs["templateForm"] as any).resetFields();
    }
  }

  @Watch("workPhoneNumber", { immediate: true }) private change(
    newVal,
    lodVal
  ) {
    if (newVal) {
      // 手机号码
      const Item: any = this.options.find((item) => item.key === "a");
      Item["name"] = `${newVal}`;
      // 解决问题： 在没有手机号的时候会把这些选项删除，加回手机号的时候要把这些选项添加回来
      // 检查 hiddenOption 中的元素是否存在于 options 中，不存在则添加到指定位置
      this.hiddenOption.forEach((hiddenItem, index) => {
        const existsInOptions = this.options.some(
          (option) => option.key === hiddenItem.key
        );
        if (!existsInOptions) {
          // 第一个添加到索引2的位置，第二个添加到索引3的位置，以此类推
          const insertIndex = 2 + index;
          this.options.splice(insertIndex, 0, hiddenItem);
        }
      });

      this.isShutDown();
    } else {
      const otherOptions = this.options.filter(
        (item) =>
          ![
            "a",
            ...this.hiddenOptionKeys
          ].includes(item.key)
      );
      this.options = [{ key: "a", name: "无", id: "" }, ...otherOptions];
    }
  }

  @Watch("cloudPhoneUser", { immediate: true }) private changeCloudPhone(
    newVal,
    oldVal
  ) {
    if (newVal) {
      // 云手机号码
      const Item: any = this.options.find((item) => item.key === "b");
      Item["name"] = `${newVal}`;
      this.isShutDown();
    } else {
      const otherOptions = this.options.filter(
        (item) =>
          ![
            "a",
            "b",
          ].includes(item.key)
      );
      const aOptions = this.options.filter((item) => ["a"].includes(item.key));
      this.options = [
        ...aOptions,
        { key: "b", name: "无", id: "" },
        ...otherOptions,
      ];
    }
  }

  private mounted() {
    if (this.workPhoneNumber || this.cloudPhoneUser) {
      // 获取手机状态
      this.workPhoneIsSuspendReq();
    }
  }

  private beforeDestroy() {
    // 销毁时清除定时器
    clearInterval(this.interValTime);
  }

  private isShutDown() {
    this.interValTime = setInterval(() => {
      this.workPhoneIsSuspendReq(); // 获取手机状态
    }, 300000);
  }

  private handleChangeRadio(value) {
    if (value === "SMS") {
      // 短信
      this.sealaCardModalForm.phone = ""; // 清空手机号
    }
  }

  private workPhoneIsSuspendReq() {
    // 获取手机状态
    this.caseFollowSpaceService.workPhoneIsSuspend().then((res) => {
      this.isShutDownText = {
        isSuspend: res?.isSuspend !== undefined ? res.isSuspend : "", // 手机状态
        msg: res?.msg !== undefined ? res.msg : "",
        cloudIsSuspend:
          res?.cloudIsSuspend !== undefined ? res.cloudIsSuspend : "", // 云手机状态
        cloudMsg: res?.cloudMsg !== undefined ? res.cloudMsg : [],
      };
    });
  }

  private handleClickTab(tab) {
    if (tab.name === "first") {
      this.caseFollowSpaceService.workPhoneTmpltSendList().then((res) => {
        if (Array.isArray(res)) {
          this.tableData1 = res; // 发送明细数据
        }
      });
    }
    if (tab.name === "second") {
      this.caseFollowSpaceService.workPhoneTmpltReceiveList().then((res) => {
        if (Array.isArray(res)) {
          this.tableData2 = res; // 接收明细数据
        }
      });
    }
  }

  private workPhoneOperate(params) {
    this.caseFollowSpaceService.workPhoneOperate(params).subscribe((res) => {
      if (res !== 422 && res !== 500 && res.msg) {
        this.modalVisiable = false;
        this.model.resetFields();
        this.$message.success(
          `申请号：${res.msg}；申请成功！请至我的申请查看审批进度。`
        );
      }
    });
  }

  private handleClickTestDetail() {
    this.testDetailVisiable = true;
  }

  private handelStatusModal(info){
    // 只要卡槽1或者卡槽2配置了一个就允许打开弹出框，否则提示未配置
    if(info.sim2Phone || info.sim1Phone){
         this.statusModalVisiable = true;
    }else {
      this.$message.warning('未配置手机号，请先配置')
    }
  }

  private handleClickWorkPhone(command) {
    switch (command) {
      case "a": // 手机号
          if (!this.userData?.currentSimSlot) {
            // 没有卡槽信息时，先调用 getUserByToken 更新 userData
            this.loginService.getUserByToken(this.userToken).subscribe((user) => {
              if (typeof user === 'object') {
                this.handelStatusModal(user)
                this.$store.dispatch('updateUserLoginData', user);
              }

            });
          } else {
            this.handelStatusModal(this.userData)
          }
        break;
      case "b":
        if (this.cloudPhoneUser) this.cloudPhoneStatusVisiable = true; // 云手机号状态弹窗
        break;
      case "SEAL_A_CARD_TEXT": // 封卡测试
        this.sealaCardModalVisiable = true;
        break;
      case "TEMPLATE_TEXT": // 模版测试
        this.templateModalVisiable = true;
        break;
      case "RESTART":
        this.status = "RESTART";
        this.modalVisiable = true; //  重启弹窗
        window.$$TraceSdk?.trace?.({
          label: "重启",
          xAreaId: 421,
          xBtnId: 485,
        });
        break;
      case "SHUTDOWN":
        this.status = "SHUTDOWN";
        this.modalVisiable = true; // 关机弹窗
        window.$$TraceSdk?.trace?.({
          label: "关机",
          xAreaId: 421,
          xBtnId: 490,
        });
        break;
      case "CLOUD_PHONE_SEAL_A_CARD_TEXT": // 封卡测试(云)
        this.cloudPhoneCardTestVisible = true;
        window.$$TraceSdk?.trace?.({
          label: "封卡测试(云)",
          xAreaId: 421,
          xBtnId: 532,
        });
        break;
      case "CLOUD_PHONE_TEMPLATE_TEXT": // 云短信文案测试
        window.$$TraceSdk?.trace?.({
          label: "云短信文案测试",
          xAreaId: 421,
          xBtnId: 531,
        });
        this.smsTemplateVisible = true;
        break;
      case "CLOUD_PHONE_RESTART": // 重启(云)
        this.status = "CLOUD_PHONE_RESTART";
        window.$$TraceSdk?.trace?.({
          label: "重启(云)",
          xAreaId: 421,
          xBtnId: 533,
        });
        this.cloudWechatService.queryMobileAccountByUser().subscribe((res) => {
          if (![500, 422, 404].includes(res) && res) {
              this.cloudPhoneRestartVisiable = true;
          }else{
             this.$message.error('未绑定云手机账号，请联系运营')
          }
        });
        break;
      case "CLOUD_PHONE_SHUTDOWN": // 关机(云)
        this.status = "CLOUD_PHONE_SHUTDOWN";
        window.$$TraceSdk?.trace?.({
          label: "关机(云)",
          xAreaId: 421,
          xBtnId: 534,
        });
         this.cloudWechatService.queryMobileAccountByUser().subscribe((res) => {
          if (![500, 422, 404].includes(res) && res) {
              this.cloudPhoneShutDownVisiable = true; // 关机(云)弹窗
          }else{
            this.$message.error('未绑定云手机账号，请联系运营')
          }
        });
        break;
      case "CARRIER_QUERY_SERVICE":
        this.carrierQueryVisible = true;
        break;
      default:
        break;
    }
  }

  private handleClickSealaCardForm() {
    (this.$refs["sealaCardForm"] as any).validate((valid) => {
      if (valid) {
        const params = {
          optType: this.sealaCardModalForm.optType,
          phone:
            this.sealaCardModalForm.optType === "SMS"
              ? undefined
              : this.sealaCardModalForm.phone,
        };
        this.caseFollowSpaceService.workPhoneSimSendMsg(params).then((res) => {
          this.$message.success("操作成功");
          this.sealaCardModalVisiable = false;
          (this.$refs["sealaCardForm"] as any).resetFields();
        });
      }
    });
  }

  private handleClickTemplateForm() {
    (this.$refs["templateForm"] as any).validate((valid) => {
      if (valid) {
        this.caseFollowSpaceService
          .workPhoneTmpltSendMsg({ ...this.templateModalForm })
          .then((res) => {
            this.$message.success("操作成功");
            this.templateModalVisiable = false;
            (this.$refs["templateForm"] as any).resetFields();
          });
      }
    });
  }

  private handleClickSubmit() {
    this.model.validate((valid) => {
      if (valid) {
        switch (this.status) {
          case "RESTART": // 重启
            this.workPhoneOperate({
              reason: this.form.reason,
              workPhoneOpType: this.status,
              workPhoneNumber: this.workPhoneNumber,
            });
            break;
          case "SHUTDOWN": // 关机
            this.workPhoneOperate({
              reason: this.form.reason,
              workPhoneOpType: this.status,
              workPhoneNumber: this.workPhoneNumber,
            });
            break;
          default:
            break;
        }
      }
    });
  }

  private onBeforeClose(done) {
    done(); // 埋点
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: this.modalTraceValues.areaId,
      xBtnId: this.modalTraceValues.close,
    });
  }
}
</script>

<style lang="less" scoped>
.work-phone-operate {
  width: 25px;
  height: 25px;

  .work-phone-operate-svg {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;

    .item {
      border: none;
    }
  }

  .svg-icon {
    font-size: 29px !important;
  }

  .el-dropdown-link {
    cursor: pointer;
  }
}
.minus-circle-fill-svg {
  cursor: pointer;
  font-size: 12px !important;
}

.work-phone-operate-select {
  .el-dropdown-menu__item {
    text-align: center;
  }
}
.form-context {
  display: flex;
  > span {
    margin-top: 5px;
  }
}
.el-icon-warning {
  color: #fa9227;
}
.test-detail {
  float: right;
}
.content-text {
  color: rgb(146, 146, 146);
}
.phone-status-section {
  .phone-status-section-title {
    font-weight: bold;
    font-size: 14px;
    margin-bottom: 12px;
  }
}
</style>
