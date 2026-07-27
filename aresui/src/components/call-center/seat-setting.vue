<template>
  <section class="components seat-setting">
    <data-grid :totalSpan="12" contentAlign="left" labelAlign="center">
      <data-grid-item :span="6" label="分机号码：">
        <el-input v-model="userInfo.agentNo" class="origin-input agent-no" />
        <el-button @click="login" v-if="!loginStatus">登录</el-button>
      </data-grid-item>
      <data-grid-item :span="6" label="座席状态：">{{
        status.agent | agentStatus
      }}</data-grid-item>
      <data-grid-item :span="6" label="用户状态：">
        <el-switch
          :disabled="!loginStatus"
          active-color="#13ce66"
          inactive-color="#ff4949"
          active-text="空闲"
          inactive-text="忙碌"
          v-model="status.line"
          @change="onLineStatusChange"
        />
      </data-grid-item>
      <data-grid-item :span="6" label="外呼:">
        <el-input v-model="phoneNum" class="origin-input" />
        <template>
          <el-button
            class="call-button"
            icon="el-icon-phone-outline"
            type="success"
            @click="callOut"
            :disabled="!loginStatus || status.agent !== '2'"
            v-if="!status.call"
          />
          <el-button
            class="call-button hang-up"
            icon="el-icon-phone"
            type="danger"
            @click="hangUp"
            v-else
          />
        </template>
      </data-grid-item>
    </data-grid>
  </section>
</template>

<script lang="ts">
import { Vue, Component } from "vue-property-decorator";
import CallOperation from "~/utils/call-center/call-operation";
import {
  getAgentStatus,
  getOtherEventTypeName
} from "~/utils/call-center/call-help";
import DataGrid from "~/components/data-layout/data-grid";
import DataGridItem from "~/components/data-layout/data-grid-item";
import { namespace } from "vuex-class";

const callCenterStore = namespace("call-center");

@Component({
  name: "seat-setting",
  filters: {
    agentStatus: getAgentStatus
  },
  components: {
    DataGrid,
    DataGridItem
  }
})
export default class SeatSetting extends Vue {
  private callOperator = new CallOperation();
  @callCenterStore.State private loginStatus!: boolean;
  @callCenterStore.Mutation private updateLogin!: (status: boolean) => void;

  private userInfo = {
    agentNo: ""
  };

  private status = {
    agent: "1",
    line: false,
    call: false
  };

  private phoneNum = "";
  private callId = "";

  public mounted() {
    this.callOperator.onAgentEvent().subscribe(data => {
      this.status.agent = data.agentStatus;
      switch (data.agentStatus) {
        case "2":
          this.status.line = true;
          this.status.call = false;
          break;
        case "3":
          this.status.line = false;
          break;
      }
    });

    this.callOperator.onOtherEvent().subscribe(data => {
      this.$message(getOtherEventTypeName(data.eventType));
    });

    // 坐席这个地方不需要记录通话信息
    this.callOperator.onMediaEvent().subscribe(data => {
      if (data.eventType === "1" && data.state === "2") {
        // 保存通话信息
        // data.filename
      }
    });
  }

  private login() {
    this.callOperator.login(this.userInfo.agentNo).subscribe(data => {
      if (data.handle) {
        this.updateLogin(true);
        this.callOperator.setUserStatus(false);
      } else {
        this.login();
      }
    });
  }

  private onLineStatusChange() {
    this.callOperator.setUserStatus(!this.status.line);
  }

  private callOut() {
    if (!this.phoneNum) {
      return;
    }
    this.callOperator.callOut(this.phoneNum).subscribe(data => {
      if (!data) {
        this.$message("请操作软电话");
      } else {
        this.status.call = true;
        this.callId = data.sessionId;
      }
    });
  }

  private hangUp() {
    this.callOperator.hangUp().subscribe(x => {
      this.status.call = false;
    });
  }
}
</script>

<style lang="less" scoped>
.components.seat-setting {
  .origin-input {
    width: auto;
    &.agent-no {
      width: 120px;
    }
  }

  .call-button {
    min-width: unset !important;
    padding: 0 10px !important;
    line-height: 24px;
  }
}
</style>
