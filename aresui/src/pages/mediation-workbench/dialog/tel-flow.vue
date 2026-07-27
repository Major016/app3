<!-- 电话码流水 -->
<template>
  <section class="component">
    <data-box :data="dataSet" class="box-table">
      <template slot="columns">
        <el-table-column label="操作时间" prop="operatorTime" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column prop="callTypeDesc" label="呼叫类型" width="100" align="center" :show-overflow-tooltip="true" />
        <el-table-column label="电话码" prop="phoneCode" :show-overflow-tooltip="true">
          <template slot-scope="scope">
            <span>{{getTelCodeName(scope.row.phoneCode)}}</span>
          </template>
        </el-table-column>
          <el-table-column label="电话码(AI识别)" prop="aiPhoneCode"  width="120" :show-overflow-tooltip="true">
        </el-table-column>
        <el-table-column label="操作人" prop="operatorRealName" :min-width="$helper.getColumnWidth(5)" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="催记" prop="followContent" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="催记(AI识别)" prop="aiCollectionRecord"  width="120" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="操作" width="320px">
          <template slot-scope="scope">
            <el-button v-auth="auth.a" v-if="curPlayIdx != scope.$index && scope.row.recordFileUrl === 'Y' && scope.row.isPlay" type="text" @click="playRecord(scope.$index, scope)" data-btn-id="417" :data-btn-attach-value="scope.row.recordFileUrlId">播放录音</el-button>
            <audios v-auth="auth.a" ref="audio-el" v-if="curPlayIdx === scope.$index && scope.row.recordFileUrl === 'Y'" />
            <el-button v-auth="auth.b" v-if="scope.row.recordFileUrl === 'Y' && scope.row.isPlay" type="text" @click="handleClickAudioText(scope.row)" data-btn-id="418" :data-btn-attach-value="scope.row.recordFileUrlId">查看文本</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-pagination @current-change="pageIndexChange" class="paginn" :current-page="page" :page-size="5" layout="total, prev, pager, next, jumper" :total="total"></el-pagination>
    <div class="confirm-button">
      <el-button @click="emitClose" data-btn-id="419">关闭</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Prop, Emit } from "vue-property-decorator";
import { Dependencies } from "~/core/decorator";
import { MedCaseFollowSpaceController } from "~/services/mediation-workbench/case-follow-space.service";
import { State } from "vuex-class";
import { FOLLOWUP_CALL_TYPE } from "~/config/enum.config";
import app from "~/config/app.config";
import { StorageService } from "~/utils/storage.service";
import Audios from "~/components/component-audio/audios.vue";
import clonedeep from 'lodash.clonedeep';
import { getMediaAuthBtn } from '~/utils/case-pool';
import { CommonService } from "~/utils/common.service";

@Component({
  components: {
    Audios
  }
})
export default class TelFlow extends Vue {
  @Dependencies(MedCaseFollowSpaceController) private caseFollowSpaceController: MedCaseFollowSpaceController;
  @Prop() private telObj;
  @State private telCodeList;
  @State(state => state.softphone)
  private softphone;

  private curPlayIdx = -1;
  private dataSet: any = [];
  private page: any = 1;
  private total: any = 0;
  private auth: any = getMediaAuthBtn(this.$route.query.from);

  private get getTelCodeName() {
    return code => {
      if (!Array.isArray(this.telCodeList)) return '';
      const idx = this.telCodeList.findIndex(item => item.telephoneCode === code);
      return idx > -1 ? this.telCodeList[idx].phoneCodeParaphrase : "";
    }
  }

  private getRecordFile(id) {
    const self: any = this.$refs;
    const xhr: any = new XMLHttpRequest();
    const getResponse: any = this.getResponse;
    const token = StorageService.getItem("userToken", StorageService.session) || "";
    //配置请求方式、请求地址以及是否同步

    xhr.open('post', `${app.url.server}api/PlcCallRecordController/getCallRecordFile`, true);
    //设置请求结果类型为blob
    xhr.setRequestHeader("Content-Type", "application/json; charset=utf-8");
    xhr.setRequestHeader("X-UserToken", token);
    xhr.responseType = 'blob';
    const data: any = {
      id
    };
    xhr.send(
      JSON.stringify(data)
    );
    //请求成功回调函数
    xhr.onload = function (e) {
      if (this.status === 200) {//请求成功
        //获取blob对象地址，并把值赋给容器
        // (self['audio'] as HTMLAudioElement).src = URL.createObjectURL(this.response);
        getResponse(this.response);
      }
    };
  }

  private getResponse(res) {
    const el: any = this.$refs['audio-el'];
    if (el) {
      el.initSound(res, true);
    }
  }

  @Emit("close") private emitClose() {}

  private created() {
    this.refreshData();
  }

  private refreshData() {
    const defaultDateRange = CommonService.getDefaultDateRange();
    const params = {
      contId: this.telObj.id,
      caseNumber:  this.$route.params.id,
      page: this.page - 1,
      size: 5,
      ...defaultDateRange
    }
    this.caseFollowSpaceController.querySumming(params).subscribe(res => {
      if (res && typeof res === 'object') {
        const data = clonedeep(res);
        this.dataSet = data.content;
        this.total = +data.totalElements;
      }
    })
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private playRecord(index, scope) {
    this.curPlayIdx = index;
    this.getRecordFile(scope.row.recordFileUrlId);
  }

  private handleClickAudioText(row) {
    this.$emit("handleClickAudioText", row);
  }

  private reset() {
    this.dataSet = []
  }
}
</script>

<style lang='less' scoped>
.paginn {
  margin-top: 20px;
  margin-right: 5px;
  text-align: right;
}
audio::-webkit-media-controls {
  overflow: hidden !important
}
audio::-webkit-media-controls-enclosure {
  width: calc(100% + 32px);
  margin-left: auto;
}
</style>
