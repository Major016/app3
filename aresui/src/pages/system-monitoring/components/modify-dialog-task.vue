<template>
  <!--机构与用户 人员管理明细-->
  <section class="component modify-dialog-task" v-loading="addLoading">
    <!-- 基本信息 -->
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>基本信息</span>
      </div>
      <div>
        <div style="display:flex;flex-wrap:wrap;padding:20px;">
          <div
            v-for="item in model.ruleConfigType === '人员信息调整'
              ? showData.personData
              : showData.scheduleData"
            :style="{
              width: `${item.value === 'ruleDescription' ? '100%' : '50%'}`,
              display: 'flex',
              alignItems: `${item.value === 'ruleDescription' ? 'none' : 'center'}`,
              margin: '15px 0'
            }"
          >
            <span style="width:100px;text-align:right;flex-shrink:0">{{ item.title }}</span
            >&emsp;
            <template v-if="item.value === 'changePeople'">
              <el-tooltip placement="top">
                <div slot="content">
                  {{
                    model[item.value].length &&
                      model[item.value].map(item => item).join("、")
                  }}
                </div>
                <p
                  round
                  >{{
                    model[item.value].slice(0, 10).join("、") +
                      `${model[item.value].length > 10 ? "..." : ""}`
                  }}</p
                >
              </el-tooltip>
            </template>
            <template v-else-if="item.value === 'attachUrl' && model[item.value]">
              <el-button type="text" @click=handleClickDownload(model[item.value])>点击下载</el-button>
            </template>
            <template v-else-if="item.value === 'ruleDescription' || item.value === 'applyReason'">
              <pre style="height:auto;margin:0;font-size:14px;display:inline;font-family: inherit;">{{ model[item.value] }}</pre>
            </template>
            <template v-else-if="item.value === 'createdAt'">
              {{ $filter.dateTimeFormat(model[item.value]) }}
            </template>
            <template v-else>
              {{ model[item.value] }}
            </template>
          </div>
        </div>
      </div>
    </el-card>
    <br />
    <!-- 人员信息 -->
    <template v-if="Object.keys(model).length !== 0">
      <template v-if="model.ruleConfigType === '人员信息调整'">
        <el-card class="box-card" v-if="isShowData.replaceData.length > 0">
          <div slot="header" class="clearfix">
            <span>替补执行项</span>
          </div>
          <div>
            <div style="padding:20px">
              <div
                style="display:flex;align-items:center;margin: 15px 0"
                v-if="model.replaceUserName && model.replaceUserName !== ''"
              >
                &emsp;
                <span style="width:120px;text-align:right;margin-left:40px"
                  >替补人:</span
                >
                &emsp;
                {{ model.replaceUserName }}
              </div>

              <template v-for="item in model.executionResultDetail">
                <div
                  v-if="item.itemGroup === 'REPLACE'"
                  style="display:flex;align-items:center;margin: 15px 0"
                >
                  <template v-if="item.status === 'FAIL'">
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ item.errorMessage }}
                      </div>
                      <span
                        :style="{
                          width: '40px',
                          fontSize: '24px',
                          color: handleColor(item.status)
                        }"
                      >
                        <i :class="handleStatus(item.status)"></i>
                      </span>
                    </el-tooltip>
                  </template>
                  <template v-else>
                    <span
                      :style="{
                        width: '40px',
                        fontSize: '24px',
                        color: handleColor(item.status)
                      }"
                    >
                      <i :class="handleStatus(item.status)"></i>
                    </span>
                  </template>
                  &emsp;
                  <span style="width:120px;text-align:right">{{
                    item.itemName + ":"
                  }}</span
                  >&emsp;
                  <template v-if="item.itemCode === 'REPLACE_SCHEDULE_ADJUST'">
                    <el-button
                      @click="handleClickExecuteValue(item)"
                      type="text"
                      >点击下载</el-button
                    >
                  </template>
                  <template v-else>
                    <span>是</span>
                  </template>
                </div>
              </template>
            </div>
          </div>
        </el-card>
        <br />
        <el-card class="box-card" v-if="isShowData.personData.length > 0">
          <div slot="header" class="clearfix">
            <span>人员信息执行项</span>
          </div>
          <div>
            <div style="padding:20px">
              <template v-for="item in model.executionResultDetail">
                <div
                  v-if="item.itemGroup === 'PERSON'"
                  style="display:flex;align-items:center;margin: 15px 0"
                >
                  <template v-if="item.status === 'FAIL'">
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ item.errorMessage }}
                      </div>
                      <span
                        :style="{
                          width: '40px',
                          fontSize: '24px',
                          color: handleColor(item.status)
                        }"
                      >
                        <i :class="handleStatus(item.status)"></i>
                      </span>
                    </el-tooltip>
                  </template>
                  <template v-else>
                    <span
                      :style="{
                        width: '40px',
                        fontSize: '24px',
                        color: handleColor(item.status)
                      }"
                    >
                      <i :class="handleStatus(item.status)"></i>
                    </span>
                  </template>
                  &emsp;
                  <span style="width:120px;text-align:right">{{
                    item.itemName + ":"
                  }}</span
                  >&emsp;
                  {{ handleRenderShow(item) }}
                </div>
              </template>
            </div>
          </div>
        </el-card>
        <br />
        <el-card class="box-card" v-if="isShowData.otherData.length > 0">
          <div slot="header" class="clearfix">
            <span>其他执行项</span>
          </div>
          <div>
            <div style="padding:20px">
              <template v-for="item in model.executionResultDetail">
                <div
                  v-if="item.itemGroup === 'OTHER'"
                  style="display:flex;align-items:center;margin: 15px 0"
                >
                  <template v-if="item.status === 'FAIL'">
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ item.errorMessage }}
                      </div>
                      <span
                        :style="{
                          width: '40px',
                          fontSize: '24px',
                          color: handleColor(item.status)
                        }"
                      >
                        <i :class="handleStatus(item.status)"></i>
                      </span>
                    </el-tooltip>
                  </template>
                  <template v-else>
                    <span
                      :style="{
                        width: '40px',
                        fontSize: '24px',
                        color: handleColor(item.status)
                      }"
                    >
                      <i :class="handleStatus(item.status)"></i>
                    </span>
                  </template>
                  &emsp;
                  <span style="width:120px;text-align:right">{{
                    item.itemName + ":"
                  }}</span
                  >&emsp;
                  <template
                    v-if="
                      item.itemCode === 'PERSON_INFO_SCHEDULE_ADJUST' &&
                        item.executeValue.operationType === 'SCHEDULE'
                    "
                  >
                    <el-button
                      @click="handleClickExecuteValue(item)"
                      type="text"
                      >点击下载</el-button
                    >
                  </template>
                  <template
                    v-else-if="
                      item.itemCode === 'PERSON_INFO_SCHEDULE_ADJUST' &&
                        item.executeValue.operationType === 'DIMISSION'
                    "
                  >
                    <span>离职调整</span>
                  </template>
                  <template v-else>
                    {{ handleRenderShow(item) }}
                  </template>
                </div>
              </template>
            </div>
          </div>
        </el-card>
      </template>

      <template v-else>
        <el-card class="box-card">
          <div slot="header" class="clearfix">
            <span>班表执行项</span>
          </div>
          <div>
            <div style="padding:20px">
              <template>
                <div style="display:flex;align-items:center;margin: 15px 0 15px 40px"">
                  &emsp;
                  <span style="width:100px;display:inline-bock;text-align:right">调整方式:</span
                  >&emsp;
                  {{
                    model.executionResultDetail && model.executionResultDetail.length &&
                      model.executionResultDetail[0].adjustmentMode
                  }}
                </div>
                <div style="display:flex;align-items:center;margin: 15px 0">
                  <template
                    v-if="model.executionResultDetail[0].status === 'FAIL'"
                  >
                    <el-tooltip placement="top">
                      <div slot="content">
                        {{ model.executionResultDetail && model.executionResultDetail.length && model.executionResultDetail[0].errorMessage }}
                      </div>
                      <span
                        :style="{
                          width: '40px',
                          fontSize: '24px',
                          color: handleColor(
                            model.executionResultDetail && model.executionResultDetail.length &&
                              model.executionResultDetail[0].status
                          )
                        }"
                      >
                        <i
                          :class="
                            handleStatus(
                              model.executionResultDetail && model.executionResultDetail.length &&
                                model.executionResultDetail[0].status
                            )
                          "
                        ></i>
                      </span>
                    </el-tooltip>
                  </template>
                  <template v-else>
                    <span
                      :style="{
                        width: '40px',
                        fontSize: '24px',
                        color: handleColor(
                          model.executionResultDetail && model.executionResultDetail.length && model.executionResultDetail[0].status
                        )
                      }"
                    >
                      <i
                        :class="
                          handleStatus(
                            model.executionResultDetail && model.executionResultDetail.length &&
                              model.executionResultDetail[0].status
                          )
                        "
                      ></i>
                    </span>
                  </template>

                  &emsp;
                  <span style="width:100px;display:inline-bock;text-align:right">班表调整场景:</span>&emsp;
                  {{
                    model.executionResultDetail &&
                      model.executionResultDetail[0].itemName
                  }}
                </div>
                <div
                  style="display:flex;margin: 15px 0 15px 40px"
                >
                  &emsp;
                  <span style="width:100px;display:inline-bock;text-align:right">班表调整内容:</span>&emsp;
                  <el-table
                    height="250"
                    :data="
                      model.executionResultDetail && model.executionResultDetail.length &&
                        model.executionResultDetail[0].excelModel
                    "
                  >
                    <el-table-column
                      prop="firstPerson"
                      label="人员1"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="firstSchedulingDate"
                      label="日期1"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="firstHalfDay"
                      label="上下半天1"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="secondPerson"
                      label="人员2"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="secondSchedulingDate"
                      label="日期2"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="secondHalfDay"
                      label="上下半天2"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="secondScheduleStatus"
                      label="排班状态"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                    <el-table-column
                      prop="secondPartScheduling"
                      label="是否参与分案"
                      show-overflow-tooltip
                    >
                    </el-table-column>
                  </el-table>
                </div>
              </template>
            </div>
          </div>
        </el-card>
      </template>
    </template>
    <!-- 排班信息 -->
    <br />
    <!-- 执行结果 -->
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>执行结果</span>
      </div>
      <div>
        <div style="padding:20px">
          <div
            v-for="item in showData.takeEffectTimeData"
            style="display:flex;align-items:center;margin: 30px 0"
          >
            <span style="width:100px;text-align:right">{{ item.title }}</span
            >&emsp;
              {{
                item.value === "effectiveTime" ||
                item.value === "bpmApprovalTime"
                  ? $filter.dateTimeFormat(model[item.value])
                  : model[item.value]
              }}
          </div>
        </div>
      </div>
    </el-card>

    <div class="operate-buttons">
      <el-button @click="close" class="bgf">关闭</el-button>
    </div>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies, Layout } from "~/core/decorator";
import { Prop, Emit, Watch } from "vue-property-decorator";
import { PageService } from "~/utils/page.service";
import { Form } from "element-ui";
import { PersonService } from "~/services/person-service/person-management.service";
import app from "~/config/app.config";
import {
  ROLECONFIG,
  ISSWITCH,
  ISSEACONFIG,
  CASECONFIG,
  SUBSTITUTIONCONFIG,
  SEATNUMBERCONFIG,
  REGULARCODECONFIG
} from "~/pages/person-management/constant";
import { NetService } from "~/utils/net.service";
import { managementService, commonService } from "~/config/server";
import { State } from "vuex-class";

@Layout("workspace")
@Component({
  components: {}
})
export default class ModifyDialogTask extends Vue {
  @Dependencies(PersonService)
  private PersonService: PersonService;
  @State private userData;

  @Prop() private isShow;
  @Prop() private selectRow;

  private model: any = {};
  private addLoading: boolean = false;

  private isShowData: any = {
    replaceData: [],
    personData: [],
    otherData: []
  };

  private allListData: any = {
    roleData: [],
    ruleData: []
  };

  private showData: any = {
    personData: [
      {
        title: "发起人:",
        value: "createdBy"
      },
      {
        title: "发起时间:",
        value: "createdAt"
      },
      {
        title: "任务编号:",
        value: "id"
      },
      {
        title: "规则名称:",
        value: "ruleName"
      },
      {
        title: "调整类型:",
        value: "ruleConfigType"
      },
      {
        title: "分类摘要1:",
        value: "bpmSecondCategory"
      },
      {
        title: "分类摘要2:",
        value: "bpmThirdCategory"
      },
      {
        title: "规则说明:",
        value: "ruleDescription"
      },
      {
        title: "变更人数:",
        value: "changeCount"
      },
      {
        title: "变更人员:",
        value: "changePeople"
      },
      {
        title: "理由:",
        value: "applyReason"
      },
      {
        title: "其他附件:",
        value: "attachUrl"
      }
    ],
    scheduleData: [
      {
        title: "发起人:",
        value: "createdBy"
      },
      {
        title: "发起时间:",
        value: "createdAt"
      },
      {
        title: "任务编号:",
        value: "id"
      },
      {
        title: "规则名称:",
        value: "ruleName"
      },
      {
        title: "调整类型:",
        value: "ruleConfigType"
      },
      {
        title: "分类摘要1:",
        value: "bpmSecondCategory"
      },
      {
        title: "分类摘要2:",
        value: "bpmThirdCategory"
      },
      {
        title: "规则说明:",
        value: "ruleDescription"
      },

      {
        title: "理由:",
        value: "applyReason"
      }
    ],
    takeEffectTimeData: [
      {
        title: "生效时间:",
        value: "effectiveTime"
      },
      {
        title: "单据编号:",
        value: "bpmOrderNo"
      },
      {
        title: "审批结果:",
        value: "bpmResult"
      },
      {
        title: "审批时间:",
        value: "bpmApprovalTime"
      },
      {
        title: "执行状态:",
        value: "status"
      },
      {
        title: "失败原因:",
        value: "errorMessage"
      }
    ]
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') 
  private updateTenantName(newMessage) {
      if (!this.userData.selectTenant) return;
      this.handleData();
  };

  @Emit("close")
  private close() {}

  private refresh() {
    this.PersonService.getAllDataRoles().subscribe(res => {
      if (Array.isArray(res)) {
        const resData = JSON.stringify(res)
          .replace(/"roleName":/g, '"name":')
          .replace(/"id":/g, '"code":');
        this.allListData.roleData = JSON.parse(resData);
      }
    });
    this.handleData()
    this.PersonService.detail({ taskId: this.selectRow.id }).subscribe(res => {
      if (res) {
        this.model = res;
        this.isShowData.replaceData = res.executionResultDetail?.filter(
          item => item.itemGroup === "REPLACE"
        );
        this.isShowData.personData = res.executionResultDetail?.filter(
          item => item.itemGroup === "PERSON"
        );
        this.isShowData.otherData = res.executionResultDetail?.filter(
          item => item.itemGroup === "OTHER"
        );
      }
    });
  }

  private handleClickDownload(item) {
    window.open(item)
  }

  private handleClickExecuteValue(item) {
    window.open(item?.executeValue?.fileUrl)
  }

  private handleData() {
    this.PersonService.getEnableRule().subscribe(res => {
      if (Array.isArray(res?.content)) {
        const resData = JSON.stringify(res.content)
          .replace(/"ruleName":/g, '"name":')
          .replace(/"ruleCode":/g, '"code":');
        this.allListData.ruleData = JSON.parse(resData);
      }
    });
  }

  private handleColor(val) {
    switch (val) {
      case "RUNNING":
        return "rgb(92,165,222)";
      case "SUCCESS":
        return "rgb(108,192,57)";
      case "FAIL":
        return "rgb(219,71,42)";
    }
    return "";
  }

  private handleStatus(val) {
    switch (val) {
      case "RUNNING":
        return "el-icon-loading";
      case "SUCCESS":
        return "el-icon-success";
      case "FAIL":
        return "el-icon-error";
    }
    return "";
  }

  private handleParams(data, val) {
    return data?.find(item => item.code === val)?.name;
  }

  private handleRoleString(arr1: any[], arr2, ROLECONFIG) {
    const result: any[] = [];
    for (const item1 of arr1) {
      for (const item2 of arr2.value) {
        if (item1.code === item2) {
          result.push(item1.name);
        }
      }
    }
    return `${result?.join(", ")} (${this.handleParams(
      ROLECONFIG,
      arr2?.operationType
    )})`;
  }

  private handleRuleData(arr1: any[], arr2) {
    const result: any[] = [];

    for (const item1 of arr1) {
      for (const item2 of arr2.value) {
        if (item1.code === item2) {
          result.push(item1.name);
        }
      }
    }

    return `${result?.join(", ")}`;
  }

  private handleRuleString(data, val, rulesData) {
    if (val.operationType === "REMOVE") {
      return data?.find(item => item.code === val.operationType)?.name;
    } else {
      return `${val?.value} (追加)`;
    }
  }

  /**
   * 模板下载
   */
  private downloadTemplate(type, file) {
    this.addLoading = true;
    this.PersonService.getImportFile({ ...type }).subscribe(
      res => {
        this.addLoading = false;
        if (res !== 500) {
          this.$common.downloadFileByStream(
            res,
            `${file}_${this.$common.formatDate("yyyymmddHHMMSS", new Date())}` +
              ".xlsx"
          );
        }
      },
      err => {
        this.addLoading = false;
        this.$message.error("文件获取失败");
      }
    );
  }

  private handleRenderShow(val) {
    switch (val.itemCode) {
      case "PERSON_INFO_CASE_SWITCH":
        return this.handleParams(ISSWITCH, val.executeValue.value);
      case "PERSON_INFO_ADMIN":
        return this.handleParams(SUBSTITUTIONCONFIG, val.executeValue.value);
      case "PERSON_INFO_ASSIST":
        return this.handleParams(ISSEACONFIG, val.executeValue.value);
      case "PERSON_INFO_CASE_ADJUST":
        return this.handleParams(CASECONFIG, val.executeValue.value);
      case "PERSON_INFO_AGENT_ADJUST":
        return this.handleParams(SEATNUMBERCONFIG, val.executeValue.value);
      case "PERSON_INFO_ROLE":
        return this.handleRoleString(
          this.allListData.roleData,
          val.executeValue,
          ROLECONFIG
        );
      case "PERSON_INFO_RULE_ADJUST":
        return this.handleRuleString(
          REGULARCODECONFIG,
          val.executeValue,
          this.allListData.ruleData
        );
      case "REPLACE_RULE_CODE":
      case "PERSON_INFO_MOBILE_ADJUST":
        return "是";
    }
    return val.executeValue.value;
  }
}
</script>

<style lang="less" scoped>
.modify-dialog-task .box-card span{
  font-weight:bold
}
</style>
