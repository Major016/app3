<!-- 系统广播 -->
<template>
  <section class="page">
    <data-form :model="model" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="广播代码：" prop="id">
          <el-input v-model="model.id"></el-input>
        </el-form-item>
        <el-form-item label="发布内容：" prop="noticeContent">
          <el-input v-model="model.noticeContent"></el-input>
        </el-form-item>
        <el-form-item label="发布状态：" prop="publishStatus">
          <el-select v-model="model.publishStatus" clearable>
            <el-option label="未发布" value="NOT_PUBLISH"></el-option>
            <el-option label="发布中" value="PUBLISHING"></el-option>
            <el-option label="终止" value="INVALID"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间：" prop="time">
          <el-date-picker v-model="model.time" type="daterange" value-format="yyyy-MM-dd" start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="broadcastData" :page="pageService" @onPageChange="refreshData" hiddenIndex>
      <template slot="buttons">
        <el-button @click="updateMsg(false, 'add')" v-auth="701001">新增</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="广播代码" prop="id" show-overflow-tooltip></el-table-column>
        <el-table-column label="发布内容" prop="noticeContent" :min-width="$helper.getColumnWidth(10)" show-overflow-tooltip></el-table-column>
        <el-table-column label="发布状态" prop="publishStatus" :formatter="(row) => $filter.dictConvert(row.publishStatus, 'PublishStatus')" show-overflow-tooltip></el-table-column>
        <!-- <el-table-column label="操作人" prop="createdRealName" show-overflow-tooltip></el-table-column> -->
        <el-table-column label="修改人" prop="updateRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
        <el-table-column label="到期时间" prop="noticeDueTime" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button @click="updateMsg(scope.row, 'update')" type="text" v-if="scope.row.publishStatus === 'NOT_PUBLISH'">编辑</el-button>
            <el-button @click="listPublish(scope.row, 'PUBLISHING')" type="text" v-if="scope.row.publishStatus === 'NOT_PUBLISH' && scope.row.noticeDueTime" v-auth="701003">发布</el-button>
            <el-button @click="listPublish(scope.row, 'INVALID')" type="text" v-if="scope.row.publishStatus === 'PUBLISHING'" v-auth="701005">终止</el-button>
            <el-button @click="updateMsg(scope.row, 'view')" type="text" v-auth="701004">查看</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增、编辑、查看弹框 -->
    <el-dialog :title="dialogTitle" :visible.sync="updateFlag" @close="close" :center="true" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body width="750px">
      <el-form :model="dialogModel" :rules="rules" size="mini" label-width="100px" ref="update-form">
        <el-row>
          <el-col :span="12" v-if="dialogTitle !== '新增广播'">
            <el-form-item label="广播代码：" prop="id">
              <el-input v-model="dialogModel.id" :disabled="dialogTitle === '编辑广播' || dialogTitle === '查看广播'"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到期日期：" prop="noticeDueTime">
              <el-date-picker :picker-options="$common.datePickDisabledDate(1)" v-model="dialogModel.noticeDueTime" type="date"
                value-format="yyyy-MM-dd" placeholder="选择日期" clearable :disabled="dialogTitle === '查看广播'" style="width: 100%;"></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="内容：" prop="noticeContent">
          <el-input v-model="dialogModel.noticeContent" :disabled="dialogTitle === '查看广播'" type="textarea" show-word-limit :maxlength="500" :rows="5"></el-input>
        </el-form-item>
        <el-row v-if="dialogTitle !== '新增广播'">
          <el-col :span="8">
            <el-form-item label="发布状态：" prop="publishStatus">
              <span>{{$filter.dictConvert(dialogModel.publishStatus, 'PublishStatus')}}</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="操作人：" prop="createdRealName">
              <span>{{dialogModel.createdRealName}}</span>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="操作时间：" prop="createdAt">
              <span>{{dialogModel.createdAt}}</span>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button size="mini" @click="close">取消</el-button>
        <el-button size="mini" @click="update('NOT_PUBLISH')" v-if="dialogTitle !== '查看广播'">保存</el-button>
        <el-button size="mini" @click="update('PUBLISHING')" v-if="dialogTitle !== '查看广播'">发布</el-button>
      </span>
    </el-dialog>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { MessageService } from "~/services/common-service/message.service";

@Layout("workspace")
@Component({
  components: {}
})
export default class SystemBroadcast extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(MessageService) private messageService: MessageService;

  private model: any = {
    id: "",
    noticeContent: "",
    publishStatus: "",
    time: [this.$common.defaultDate("start", 90, true),this.$common.defaultDate("end", true)]
  };
  private broadcastData: any = [{}];
  private dialogTitle = "";
  private updateFlag = false;
  private dialogModel: any = {
    id: "",
    noticeDueTime: "",
    noticeContent: "",
    publishStatus: "",
    createdRealName: "",
    createdAt: ""
  };
  private rules: any = {
    noticeDueTime: [
      { required: true, message: "请选择到期日期", trigger: "change" }
    ],
    noticeContent: [
      { required: true, message: "请输入内容", trigger: "blur" }
    ]
  };

  private created() {
    this.refreshData();
  }

  private refreshData() {
    const params = { ...this.model }
    params.beginTime = this.$filter.dateRanageFormat(params.time).start;
    params.endTime = this.$filter.dateRanageFormat(params.time).end;
    delete params.time
    this.messageService.getSystemNotice(params, this.pageService).subscribe(res => {
      this.broadcastData = Array.isArray(res) ? res : [];
    })
  }

  private async updateMsg(row, type) {
    this.dialogModel = {
      id: "",
      noticeDueTime: "",
      noticeContent: "",
      publishStatus: "",
      createdRealName: "",
      createdAt: ""
    };
    if (type === "add") {
      this.dialogTitle = "新增广播";
    } else if (type === "update") {
      this.dialogTitle = "编辑广播";
      await this.getMsgInfo(row.id);
    } else if (type === "view") {
      this.dialogTitle = "查看广播";
      await this.getMsgInfo(row.id);
    }
    this.updateFlag = true;
  }

  private getMsgInfo(id) {
    return new Promise<void>(resolve => {
      this.messageService.getSystemNoticeById({ id }).subscribe(res => {
        this.dialogModel = res;
        resolve();
      })
    })
  }

  private updateFn(type) {
    const params = {
      id: this.dialogModel.id,
      noticeDueTime: this.dialogModel.noticeDueTime,
      noticeContent: this.dialogModel.noticeContent,
      publishStatus: type,
      createdRealName: this.dialogModel.createdRealName,
      createdAt: this.dialogModel.createdAt
    }
    this.messageService.saveSystemNotice(params).subscribe(res => {
      this.refreshData();
      this.close();
      this.updateFlag = false;
    })
  }

  private update(type) {
    const form: any = this.$refs["update-form"];
    // form.resetFields();
    if (type === "NOT_PUBLISH") {
      delete this.rules.noticeDueTime;
    } else {
      this.rules.noticeDueTime = [{ required: true, message: "请选择到期日期", trigger: "change" }];
    }
    form.validate(valid => {
      if (valid) {
        this.updateFn(type);
      }
    })
  }

  private listPublish(row, type) {
    const msg = type === "PUBLISHING" ? "确定要发布此条广播吗？" : "确定要终止此条广播吗？";
    this.$confirm(msg, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    }).then(() => {
      this.messageService.updateSystemNoticeStatus({ id: row.id, publishStatus: type }).subscribe(res => {
        this.refreshData();
      })
    }).catch(() => {
      return false;
    })
  }

  private close() {
    const form: any = this.$refs["update-form"];
    form.resetFields();
    this.updateFlag = false;
  }
}
</script>

<style lang="less" scoped>
</style>
