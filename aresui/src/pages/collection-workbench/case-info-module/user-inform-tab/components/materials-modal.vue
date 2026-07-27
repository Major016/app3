<template>
  <div>
    <el-dialog
      :title="modalConfig === 'look' ? '材料详情' : '编辑'"
      :visible.sync="visible"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      @close="visible = false"
      append-to-body
      width="800px"
      :before-close="onBeforeClose"
      :data-area-id="traceValues.areaId"
      :data-area-attach-value="traceValues.areaValue"
    >
      <el-form ref="form" size="mini" :model="form">
        <el-form-item label="说明:" prop="supplementInfo">
          <el-input
            :disabled="modalConfig === 'look'"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 6 }"
            v-model="form.supplementInfo"
          />
        </el-form-item>
        <el-form-item label="附件:">
          <el-table
            :data="materialsModalData.list"
            height="350"
            size="small"
            class="out-table"
          >
            <el-table-column label="图片名称" prop="imageId" align="center" />
            <el-table-column label="类型" prop="imageTypeName" align="center" />
            <el-table-column label="操作" prop="name" align="center">
              <template slot-scope="{ row }">
                <el-button
                  type="text"
                  v-auth="auth"
                  @click="handleClickLookImage(row)"
                >
                  查看图片
                </el-button>
                <el-button
                  v-if="modalConfig === 'look'"
                  @click="handleSimilarityQuery(row)"
                  type="text"
                  size="small"
                  >相似度查询</el-button
                >
                <el-button
                  v-if="modalConfig === 'edit'"
                  type="text"
                  @click="handleClickDel(row)"
                >
                  删 除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button
          size="mini"
          @click="visible = false"
          class="bgf"
          :data-btn-id="traceValues.back"
        >
          返 回
        </el-button>
        <el-button
          v-if="modalConfig === 'edit'"
          size="mini"
          type="primary"
          @click="handleSubmitForm"
          :data-btn-id="traceValues.confirm"
        >
          确 定
        </el-button>
      </div>
      <el-image
        v-if="previewImg"
        ref="PreviewImageModal"
        class="hideImgDiv"
        :src="''"
        :preview-src-list="[previewImg]"
      />
    </el-dialog>
    <el-dialog
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      :visible.sync="similarityDialog"
      append-to-body
      title="相似度查询"
      width="700px"
      destroy-on-close
    >
      <similarity-query
        v-if="similarityDialog"
        :uid="uid"
        scene="影像资料查看"
        :uploadId="currRecord.imageId"
        :imageType="currRecord.imageType"
        @close="similarityDialog = false"
      />
    </el-dialog>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop, Watch, Ref } from "vue-property-decorator";
import { UserSupplement } from "~/services/collection-workbench/user-upliad-service";
import { Dependencies } from "~/core/decorator";
import watermark from "./watermark";
import { State } from "vuex-class";
import { DepartmentService } from "~/services/management-service/department.service";
import { CaseInfoSpaceService } from "~/services/collection-workbench/case-info-space.service";
import { PEMISSION_TYPE } from "~/config/enum.config";
import SimilarityQuery from "~/components/similarity-query/index.vue";

@Component({
  components: { SimilarityQuery },
})
export default class DeductMoneyForm extends Vue {
  @Dependencies(UserSupplement) private userSupplement: UserSupplement;
  @Dependencies(DepartmentService) private departmentService: DepartmentService;
  @Dependencies(CaseInfoSpaceService)
  private caseInfoSpaceService: CaseInfoSpaceService;

  @State private userData;
  @State private controlResource;
  @Prop({ type: String, default: "" }) private modalConfig;
  @Prop({ type: Object, default: () => {} }) private materialsModalData;
  @Ref("PreviewImageModal") private previewImageModal!: any;
  @Prop({ type: Object, default: () => ({}) })
  private traceValues: any;
  @Prop()
  private uid: any;
  private currRecord = {};
  private visible = false;
  private previewImg = "";
  private interval: ReturnType<typeof setInterval>;
  private imageVisible = false;
  private auth: any = getAuthBtn(this.$route.query.permission);
  private similarityDialog = false;

  private form = {
    supplementInfo: "",
  };

  private get caseNumber() {
    return this.$route.params.id;
  }

  private get typeAuth() {
    const type = this.$common.getUrlParam("type");
    let hasAuth;
    if (type === "OUTER") {
      hasAuth =
        (this.controlResource || []).findIndex((x) => x.id === 25156001042) >
        -1;
    } else {
      hasAuth =
        (this.controlResource || []).findIndex((x) => x.id === 25156001034) >
        -1;
    }
    return hasAuth;
  }

  @Watch("visible") private change(newVal, lodVal) {
    if (newVal) {
      document.oncontextmenu = () => {
        return false;
      };
    } else {
      document.oncontextmenu = () => {
        return true;
      };
    }
  }

  @Watch("materialsModalData.supplementInfo")
  private changeData(newVal, lodVal) {
    this.form.supplementInfo = this.materialsModalData.supplementInfo;
  }

  private timeFormate() {
    const date = new Date();
    const Y: any = date.getFullYear();
    const M =
      date.getMonth() + 1 < 10
        ? "0" + (date.getMonth() + 1)
        : date.getMonth() + 1;
    const D = date.getDate() < 10 ? "0" + date.getDate() : date.getDate();
    return Y + M + D;
  }

  private delete(imgId) {
    this.$confirm("您确定删除改文件吗?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(() => {
      this.userSupplement.updateImgStatus({ imgId }).subscribe((res) => {
        if (res !== 400 && res !== 500 && res !== 422) {
          this.$message.success("操作成功");
          this.$emit("requestModalData");
        }
      });
    });
  }

  private saveOperationLog(row) {
    this.departmentService
      .saveOperationLog({
        caseNumber: this.caseNumber,
        eventType: "影像查看",
        eventDetail: `查看${this.caseNumber}客户影像信息:{${row.imageId}}`,
      })
      .subscribe();
  }

  private getQueryPlainTextUrl(permission) {
    if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
      //从电催个人案件池页面进入
      return "tel/personal/";
    } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
      //从电催团队案件池页面进入
      return "tel/team/";
    } else if (permission === PEMISSION_TYPE.TEL_ALL) {
      //从电催全部案件池页面进入
      return "tel/all/";
    } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
      //从委外个人案件池页面进入
      return "outer/personal/";
    } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
      //从委外团队案件池页面进入
      return "outer/team/";
    } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
      //从综合查询进入
      return "synthesize/";
    } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
      //从进线列表进入
      return "inbound/";
    } else if (permission === PEMISSION_TYPE.OUT_CASE) {
      //从出催案件进入
      return "tel/out/";
    } else {
      return "";
    }
  }

  private handleClickLookImage(row) {
    this.saveOperationLog(row);
    const permission: any = this.$route.query.permission;
    const append = this.getQueryPlainTextUrl(permission);
    if (!append) {
      this.$message.info("您暂无权限！");
      return;
    }
    this.caseInfoSpaceService
      .queryPlainText(
        {
          imgId: row.imageId,
          imageType: row.imageType,
          // 信安安全检测，接口存在明文，前端配合改造 需求：https://wiki.caijj.net/pages/viewpage.action?pageId=427081291
          casenumber: this.caseNumber,
        },
        `${append}supplementImg/get`
      )
      .subscribe((res) => {
        if (typeof res === "number") return;
        this.previewImg = "data:image/png;base64," + res.img;
        // 修复：使用 $nextTick 确保 DOM 更新后再访问 ref
        this.$nextTick(() => {
          // 添加检查确保 previewImageModal 存在
          if (this.previewImageModal && typeof this.previewImageModal.clickHandler === 'function') {
            this.previewImageModal.clickHandler();
            this.imageVisible = this.previewImageModal.showViewer;
            if (this.typeAuth) {
              watermark.set(
                `${
                  this.userData.realName + this.userData.handCode
                }-${this.timeFormate()}`,
                { color: "red" }
              );
            }
          } else {
            console.error('PreviewImageModal is not available or clickHandler is not a function');
          }
        });

      });
  }

  private handleClickDel(row) {
    this.delete(row.imageId);
  }

  private handleSimilarityQuery(row) {
    this.currRecord = row;
    this.similarityDialog = true;
  }

  private handleSubmitForm() {
    this.$emit("handleSubmitForm", this.form.supplementInfo);
  }

  private onBeforeClose(done) {
    done();
    window.$$TraceSdk?.trace?.({
      label: "关闭icon",
      xAreaId: this.traceValues.areaId,
      xBtnId: this.traceValues.close,
      xAreaAttachValue: this.traceValues.areaValue,
    });
  }
}

function getAuthBtn(permission) {
  if (permission === PEMISSION_TYPE.TEL_PERSONAL) {
    //从电催个人案件池页面进入
    return 1141;
  } else if (permission === PEMISSION_TYPE.TEL_TEAM) {
    //从电催团队案件池页面进入
    return 1142;
  } else if (permission === PEMISSION_TYPE.TEL_ALL) {
    //从电催全部案件池页面进入
    return 1144;
  } else if (permission === PEMISSION_TYPE.OUTER_PERSONAL) {
    //从委外个人案件池页面进入
    return 1145;
  } else if (permission === PEMISSION_TYPE.OUTER_TEAM) {
    //从委外团队案件池页面进入
    return 1146;
  } else if (permission === PEMISSION_TYPE.COMPREHENSIVE_QUERY) {
    //从综合查询进入
    return 1140;
  } else if (permission === PEMISSION_TYPE.INBOUND_LIST) {
    //从进线列表进入
    return 1139;
  } else if (permission === PEMISSION_TYPE.OUT_CASE) {
    //从出催案件进入
    return 1143;
  } else {
    return -999999;
  }
}
</script>

<style lang="less">
.el-image__error {
  display: none !important;
}
.hideImgDiv{
    visibility: hidden;
}
</style>
