<template>
  <div class="tab-wrapper" ref="user-inform-tab" data-area-id="279" :data-area-attach-value="caseNumber">
    <h4>默认展示客户近30天内，因减免，对公等需要，由本人或三方提供的影像资料。</h4>
    <el-button class="look-all" v-auth="lookAllAuth" size="small" @click="handleClickLookAll">
      查看全部
    </el-button>
    <el-table :data="tableList" height="300" size="small" class="out-table">
      <el-table-column label="流水号" prop="bizSerial" align="center" />
      <el-table-column label="手机号" prop="mobile" align="center" />
      <el-table-column label="事项" prop="matter" align="center" />
      <el-table-column
        label="接收者类型"
        prop="contactRelation"
        align="center"
      />
      <el-table-column label="提交时间" prop="submitTime" align="center" />
      <el-table-column label="操作" prop="name" align="center">
        <template slot-scope="{ row }">
          <el-button type="text" @click="handleClickLook(row)" data-btn-id="280" :data-btn-attach-value="row.bizSerial">
            查看
          </el-button>
          <el-button
            v-auth="auth.telecineEdit"
            type="text"
            @click="handleClickEdit(row)"
            data-btn-id="284"
            :data-btn-attach-value="row.bizSerial"
          >
            影像资料-编辑
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.current"
      :page-sizes="[10, 20, 40, 60]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total"
      size="small"
      style="text-align: right"
    />
    <materials-modal
      ref="materialsModal"
      :uid="uid"
      :modalConfig="modalConfig"
      :materialsModalData="materialsModalData"
      @handleSubmitForm="handleSubmitForm"
      @requestModalData="requestModalData"
      :traceValues="materialsTraceValues"
    />
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Ref } from "vue-property-decorator";
import { UserSupplement } from "~/services/collection-workbench/user-upliad-service";
import { Dependencies } from "~/core/decorator";

@Component({
  components: {
    MaterialsModal: () => import("./components/materials-modal.vue"),
  },
})
export default class UserInformTab extends Vue {
  @Dependencies(UserSupplement)
  private userSupplement: UserSupplement;
  @Prop({ type: String, default: "" }) private uid;
  @Prop({ type: Object, default: () => {} }) private auth;
  @Prop({ type: Object, default: {} }) private readInfo;
  @Ref("materialsModal") private materialsModal!: any;

  private modalConfig = "look";
  private tableList = [];
  private rowBizSerial = "";
  private queryType = "";
  private pagination = {
    current: 1,
    pageSize: 10,
    total: 0,
  };

  private materialsModalData = {
    supplementInfo: "",
    list: [],
  };

  private materialsTraceValues = {}

  private get caseNumber() {
    return (
      this.$route.params.id ||
      this.readInfo.caseNumber
    );
  }

  private get lookAllAuth() {
    const type = this.$common.getUrlParam("type");
    if (type === "OUTER") {
      return 251560010287;
    } else {
      return 251560010288;
    }
  }

  private get getUid() {
    return this.uid || this.$route.query.uid || this.readInfo.uid;
  }

  private created() {
    this.requestList();
  }

  private handleClickLookAll() {
    this.queryType = "ALL";
    this.requestList();
  }

  private requestList() {
    this.userSupplement
      .userSupplementList({
        caseNumber: this.caseNumber,
        page: this.pagination.current,
        size: this.pagination.pageSize,
        queryType: this.queryType,
      })
      .subscribe((res) => {
        this.tableList = res.content;
        this.pagination.total = res.totalElements;
      });
  }

  private requestModalData() {
    this.userSupplement
      .querySupplementInfo({
        uid: this.getUid,
        bizSerial: this.rowBizSerial,
      })
      .subscribe((res) => {
        if (res !== 400 && res !== 422 && res !== 500) {
          this.materialsModalData.supplementInfo = res.supplementInfo;
          this.materialsModalData.list = res.images;
          this.materialsModal.visible = true;
        }
      });
  }

  private handleSizeChange(pageSize) {
    this.pagination.current = 1;
    this.pagination.pageSize = pageSize;
    this.requestList();
  }

  private handleCurrentChange(current) {
    this.pagination.current = current;
    this.requestList();
  }

  private handleClickLook(row) {
    this.modalConfig = "look";
    this.rowBizSerial = row.bizSerial;
    this.requestModalData();
    this.materialsTraceValues = {
      areaId: 281,
      areaValue: row.bizSerial,
      back: 282,
      close: 283,
    }
  }

  private handleClickEdit(row) {
    this.modalConfig = "edit";
    this.rowBizSerial = row.bizSerial;
    this.requestModalData();
    this.materialsTraceValues = {
      areaId: 285,
      areaValue: row.bizSerial,
      confirm: 286,
      back: 287,
      close: 288,
    }
  }

  private handleSubmitForm(supplementInfo) {
    this.userSupplement
      .updateSupplementData({ supplementInfo, bizSerial: this.rowBizSerial })
      .subscribe((res) => {
        if (res !== 400 && res !== 422 && res !== 500) {
          this.materialsModal.visible = false;
          this.$message.success("操作成功");
        }
      });
  }
}
</script>

<style lang="less" scoped>
.look-all{
  margin-bottom: 10px;
}
</style>
