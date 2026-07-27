<template>
  <div class="wrapper">
    <data-form @onSearch="searchTime"  @handleResetForm="reset" :model="formInline" class="demo-form-inline" :rules="rules" ref="form" :traceValues="traceValues">
      <template slot="inputs">
      <el-form-item label="交易结果：" v-if="refundShow">
        <el-select v-model="formInline.repayStatus" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="{ index, name, code } in $dict.getDictData('RepayStatus')" :key="index" :label="name" :value="code"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item  :label="timeName ? timeName + ':' : ' 操作时间:'">
        <el-date-picker  v-model="formInline.date" :clearable="!dateRequired" :picker-options="formModelOption && formInline[formModelOption['radio']] && formInline[formModelOption['radio']]==='2' ? pickerOptions : pickerOptions1" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item label="呼叫类型：" v-if="formModelOption&&formModelOption['callType']">
        <el-select v-model="formInline[formModelOption['callType']]" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="(item, index) in constantList" :key="index" :label="item.paramName" :value="item.paramValue"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="联系人姓名：" v-if="formModelOption&&formModelOption['contName']">
        <el-input :disabled="formInline[formModelOption['radio']]==='2'" v-model="formInline[formModelOption['contName']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="社会关系：" v-if="formModelOption&&formModelOption['relationShip']">
        <el-input :disabled="formInline[formModelOption['radio']]==='2'"  v-model="formInline[formModelOption['relationShip']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="短信模板标题：" v-if="formModelOption&&formModelOption['templateName']">
        <el-input :disabled="formInline[formModelOption['radio']]==='2'"  v-model="formInline[formModelOption['templateName']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="电话码：" v-if="formModelOption&&formModelOption['phoneCode']" >
        <el-input v-model="formInline[formModelOption['phoneCode']]" size="small"   ></el-input>
      </el-form-item>
      <el-form-item label="短信码：" v-if="formModelOption&&formModelOption['templateCode']">
        <el-input :disabled="formInline[formModelOption['radio']]==='2'" v-model="formInline[formModelOption['templateCode']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="类别：" v-if="formModelOption&&formModelOption['type']">
        <el-select filterable v-model="formInline[formModelOption['type']]" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="(item) in CDAC" :key="item.id" :label="item.contentLang1" :value="item.id"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="渠道：" v-if="formModelOption&&formModelOption['aiType']">
        <el-radio-group v-model="platform" @change="groupChange">
          <el-radio label="OLD">催收平台</el-radio>
          <el-radio label="NEW">智催平台</el-radio>
          <el-radio label="OLD_OUTTER">委外回传</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="类别：" v-if="formModelOption&&formModelOption['aiType']">
        <el-input :disabled="platform === 'NEW'" v-model="platform === 'NEW' ? '' : formInline[formModelOption['aiType']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="联络人：" v-if="formModelOption&&formModelOption['contactPersonName']">
        <el-input :disabled="platform === 'NEW'" v-model="platform === 'NEW' ? '' : formInline[formModelOption['contactPersonName']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="处理：" v-if="formModelOption&&formModelOption['handle']">
        <el-select filterable v-model="formInline[formModelOption['handle']]" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="(item) in COCA" :key="item.id" :label="item.contentLang1" :value="item.id"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="结果：" v-if="formModelOption&&formModelOption['collectionStatus']">
        <el-input v-if="platform !== 'NEW'" v-model="formInline[formModelOption['collectionStatus']]" size="small"></el-input>
         <el-select v-else v-model="formInline[formModelOption['collectionStatus']]" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="{ index, name, code } in aiCallRecordCommunicationResult" :key="index" :label="name" :value="code"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="类型：" v-if="show">
        <el-select v-model="formInline.stopCollectionCategory" placeholder="请选择" clearable size="small" @change="emitDate">
          <el-option v-for="{ index, name, code } in $dict.getDictData( 'StopCollectionCategory' )" :key="index" :label="name" :value="code"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="操作人：" v-if="formModelOption&&formModelOption['operatorRealName']">
        <el-input :disabled="formInline[formModelOption['radio']]==='2'"  v-model="formInline[formModelOption['operatorRealName']]" size="small"></el-input>
      </el-form-item>
      <el-form-item label="发送/回复：" v-if="formModelOption&&formModelOption['radio']">
      <el-radio-group v-model="formInline[formModelOption['radio']]" @change="handleChangeRadio">
          <el-radio label="1">发送</el-radio>
          <el-radio label="2">回复</el-radio>
      </el-radio-group>
      <el-form-item label="转入时间：" v-if="formModelOption&&formModelOption['transferTime']">
        <el-date-picker  v-model="formInline.date" :picker-options="pickerOptions" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item label="转出时间：" v-if="formModelOption&&formModelOption['transferOutTime']">
        <el-date-picker  v-model="formInline.date" :picker-options="pickerOptions" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      </el-form-item>
      <el-form-item label="发送/回复：" v-if="formModelOption&&formModelOption['radio_1']">
      <el-radio-group v-model="formInline[formModelOption['radio_1']]" @change="handleChangeRadio">
          <el-radio label="1">发送</el-radio>
      </el-radio-group>
      <el-form-item label="转入时间：" v-if="formModelOption&&formModelOption['transferTime']">
        <el-date-picker  v-model="formInline.date" :picker-options="pickerOptions" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      <el-form-item label="转出时间：" v-if="formModelOption&&formModelOption['transferOutTime']">
        <el-date-picker  v-model="formInline.date" :picker-options="pickerOptions" value-format="yyyy-MM-dd HH:mm:ss" type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期" size="small" @change="emitDate" :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>
      </el-form-item>
      </template>
    </data-form>
  </div>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Prop, Emit } from 'vue-property-decorator';
import {Dependencies} from "~/core/decorator";
import {ConstantConfigService} from "~/services/management-service/constantconfig.service";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import app from "~/config/app.config";
import axios from "axios";

@Component({
  components: {}
})
export default class TimeSearch extends Vue {
  @Dependencies(ConstantConfigService) private constantConfigService: ConstantConfigService;
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceController: CaseFollowSpaceController;

  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;
  @Prop({ type: Function }) private searchTime;
  @Prop()
  private rules: any;
  @Prop() private formModelOption;
  @Prop() private timeName;
  @Prop({ default: false })
  private show;
  @Prop({ default: false })
  private refundShow;
  @Prop({ default: false })
  private isInformCentre;
  @Prop({ default: false })
  private dateRequired; // 是否必填
  @Prop({ default: 0 })
  private defaultDateRange; // 默认日期范围（天数）

  private constantList: any = [];
  private CDAC: any = [];
  private COCA: any = [];
  private platform: string = ''
  private aiCallRecordCommunicationResult: any = [];

  private formInline:any = {
    date: [],
    date1: [],
    stopCollectionCategory: '',
    callType: '', // 呼叫类型
    contName: '', // 联系人姓名
    relationShip: '', // 社会关系
    templateName: '', // 社会关系
    phoneCode: '', // 电话码
    operatorRealName: '', // 操作人
    templateCode: '', // 短信码
    type: '', // 类别
    aiType: '', // 类别
    contactPersonName: '', // 联络人
    handle: '', // 处理
    collectionStatus: '', // 结果
    repayStatus: '',
    radio: "1",
  }

  private get pickerOptions() {
    return {
      disabledDate(time) {
      // 设置今天之前的日期不可选
      return time.getTime() < Date.now() - 40 * 24 * 3600 * 1000;
    },
    };
  }

  private pickerOptions1={
      disabledDate(time) {  // 设置今天之前的日期不可选
        return null
      }
  };

  @Emit('searchDate') private emitDate() {
    return this.formInline
  }
  @Emit('checkboxReset') private checkboxReset() {}
  @Emit('resetTurnProperty') private resetTurnProperty() {}

  private handleChangeRadio(value) {
    this.formInline.date = [];
    this.formInline.date1 = [];
    this.formInline[this.formModelOption['contName']] = '';
    this.formInline[this.formModelOption['relationShip']] = '';
    this.formInline[this.formModelOption['templateName']] = '';
    this.formInline[this.formModelOption['templateCode']] = '';
    this.formInline[this.formModelOption['operatorRealName']] = '';
    this.$emit("handleChangeRadio", value);
  }

  private reset() {
    this.resetTurnProperty();

    // 如果有默认日期范围，重置到默认值
    let defaultDate: string[] = [];
    if (this.defaultDateRange > 0) {
      const endDate = new Date();
      const startDate = new Date();
      startDate.setDate(endDate.getDate() - this.defaultDateRange + 1);

      const formatDate = (date: Date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      };

      defaultDate = [
        `${formatDate(startDate)} 00:00:00`,
        `${formatDate(endDate)} 23:59:59`
      ];
    }

    this.formInline = {
      date: defaultDate,
      date1: [],
      stopCollectionCategory: '',
      callType: '', // 呼叫类型
      contName: '', // 联系人姓名
      relationShip: '', // 社会关系
      templateName: '', // 社会关系
      phoneCode: '', // 电话码
      operatorRealName: '', // 操作人
      templateCode: '', // 短信码
      type: '', // 类别
      aiType: '', // 类别
      contactPersonName: '', // 联络人
      handle: '', // 处理
      collectionStatus: '', // 结果
      repayStatus: '',
      radio: "1",
    }
    this.checkboxReset()
    this.emitDate()
    this.$emit("handleReset")
  }

  private created() {
    this.caseFollowSpaceController.getConfig().subscribe(res => {
        const data = res.data || {}
        const list: any = []
        Object.keys(data).forEach((key) => {
          list.push({code: key, name: data[key]})
        })
        this.aiCallRecordCommunicationResult = list
    });
  }

  private mounted() {
    // 设置默认日期范围
    if (this.defaultDateRange > 0) {
      const endDate = new Date();
      const startDate = new Date();
      startDate.setDate(endDate.getDate() - this.defaultDateRange + 1);

      const formatDate = (date: Date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        return `${year}-${month}-${day}`;
      };

      this.formInline.date = [
        `${formatDate(startDate)} 00:00:00`,
        `${formatDate(endDate)} 23:59:59`
      ];
    }

    if (this.formModelOption?.callType) {
      this.constantConfigService.getCallType().subscribe(res => {
        this.constantList = Array.isArray(res) ? res : [];
      })
    }
    if(this.formModelOption?.aiType) {
      this.platform = 'OLD'
    }
    if (this.formModelOption?.type) {
      axios({
        url: `${app.url.collection}amque/code/sysCode?codeCategory=CDAC`,
        method: 'get',
      }).then(res => {
        this.CDAC = Array.isArray(res.data) ? res.data : [];
      });
    }
    if (this.formModelOption?.handle) {
      axios({
        url: `${app.url.collection}amque/code/sysCode?codeCategory=COCA`,
        method: 'get',
      }).then(res => {
        this.COCA = Array.isArray(res.data) ? res.data : [];
      });
    }
  }


  private groupChange() {
    this.formInline['collectionStatus'] = ''
    this.emitDate()
  }
}
</script>

