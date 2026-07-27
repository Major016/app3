<template>
  <!--云短信文案测试的查看明细-->
  <el-tabs v-model="activeName">
    <el-tab-pane label="发送明细" name="first">
      <el-table :data="tableData1" style="width: 100%">
        <el-table-column prop="ani" label="发送方手机号" />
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
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { State, Getter } from "vuex-class";
import { CaseFollowSpaceController } from "~/services/collection-workbench/case-follow-space.service";
import { Emit, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {},
})
export default class CloudSmsTestDetail extends Vue {
  @Dependencies(CaseFollowSpaceController)
  private caseFollowSpaceService: CaseFollowSpaceController;

  // @Prop({ required: true, type: Boolean })
  // private smsTemplateDetailVisible!: boolean;

  private activeName = "first"; // 默认选中的标签页
  private templateModalForm = {}; // 短信模板表单
  private tableData1: any[] = []; // 发送明细
  private tableData2: any[] = []; // 接收明细

  @Emit("close")
  public close() {} // 关闭弹窗

  private mounted() {
    this.caseFollowSpaceService.cloudPhoneTmpltSendList().then((res) => {
      if (Array.isArray(res)) {
        this.tableData1 = res; // 发送明细数据
      }
    });
    this.caseFollowSpaceService.cloudPhoneTmpltReceiveList().then((res) => {
      if (Array.isArray(res)) {
        this.tableData2 = res; // 接收明细数据
      }
    });
  }

  private handleClickTemplateForm() {
    // 提交表单
    (this.$refs["templateForm"] as any).validate((valid) => {
      if (valid) {
        this.caseFollowSpaceService
          .cloudPhoneTmpltSendMsg({ ...this.templateModalForm })
          .then((res) => {
            // 提示
            this.$message.success("操作成功");
            // 关闭弹窗
            this.close();
            // 重置表单
            (this.$refs["templateForm"] as any).resetFields();
          });
      }
    });
  }
}
</script>

<style lang="less" scoped>
</style>
