<template>
  <section class="page outsource-commission">
    <data-form
      ref="data-formt"
      :model="faceModel"
      @onSearch="searchData"
      @handleResetForm="resetForm"
      :page="pageService"
    >
      <template slot="inputs">
        <el-form-item label="比对id：" prop="id">
          <el-select
            class="myselect"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="faceModel.idValue"
            v-if="faceModel.idValue && faceModel.idValue.length"
            @remove-tag="
              (faceModel.idValue = undefined),
                (faceModel.ids = undefined),
                (faceModel.id = ''),
                $forceUpdate()
            "
          >
          </el-select>
          <el-input v-model.trim="faceModel.id" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="onShowMoreIdDialog"
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="用户名：" prop="userName">
          <el-select
            class="myselect"
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="faceModel.userNameValue"
            v-if="faceModel.userNameValue && faceModel.userNameValue.length"
            @remove-tag="
              (faceModel.userNameValue = undefined),
                (faceModel.userNames = undefined),
                (faceModel.userName = ''),
                $forceUpdate()
            "
          >
          </el-select>
          <el-input v-model.trim="faceModel.userName" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="onShowMoreUserNameDialog"
            ></i>
          </el-input>
        </el-form-item>
        <el-form-item label="比对类型：" prop="comparisonType">
          <el-select
            clearable
            placeholder="请选择"
            v-model="faceModel.comparisonType"
          >
            <el-option
              :key="value"
              :label="label"
              :value="value"
              v-for="{ label, value } in comparisonTypeOpts"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="结果：" prop="result">
          <el-select clearable placeholder="请选择" v-model="faceModel.result">
            <el-option
              :key="value"
              :label="label"
              :value="value"
              v-for="{ label, value } in resultOpts"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="失败原因：" prop="messages" class="messages">
          <el-select
            placeholder="请选择"
            v-model="faceModel.messages"
            multiple
            collapse-tags
            :popper-append-to-body="true"
            filterable
          >
            <el-option
              :key="paramName"
              :label="paramName"
              :value="paramName"
              v-for="{ paramName } in faceFailReasonList"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间：" prop="createdAt">
          <el-date-picker
            clearable
            style="width: 350px"
            v-model="faceModel.createdAt"
            value-format="yyyy-MM-dd HH:mm:ss"
            type="datetimerange"
            unlink-panels
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            :default-time="['00:00:00', '23:59:59']"
            :picker-options="pickerOptions"
          />
        </el-form-item>
      </template>
    </data-form>

    <el-table :data="list" size="small" class="out-table">
      <el-table-column prop="step" label="序号" width="50px" />
      <el-table-column
        label="比对id"
        prop="id"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="用户名"
        prop="userName"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="比对类型"
        prop="comparisonTypeDesc"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="结果"
        prop="resultDesc"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="原因"
        prop="msg"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="活体分"
        prop="liveRate"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="人脸比对分"
        prop="similarity"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column
        label="时间"
        prop="createdAt"
        show-overflow-tooltip
      ></el-table-column>
      <el-table-column label="操作" fixed="right">
        <template slot-scope="scope">
          <el-button
            v-show="scope.row.showPhoto === '1'"
            type="text"
            @click="viewPhone(scope.row)"
            v-auth="1117"
            >查看照片</el-button
          >
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      :current-page="page"
      layout="total, sizes, prev, pager, next, jumper"
      :page-size="size"
      :page-sizes="pageSizeOpts"
      :total="total"
      @current-change="pageIndexChange"
      @size-change="pageSizeChange"
      size="small"
      style="margin: 10px 0; text-align: right"
    ></el-pagination>
    <el-dialog
      @close="(fitleValue.value = undefined), (countLimit = false)"
      :title="fitleValue.title"
      :center="true"
      :visible.sync="dialog.findMoreInfo"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div v-if="dialog.findMoreInfo">
        支持输入多条数据，每行一条，最多500条！
        <el-input
          type="textarea"
          :rows="5"
          v-model="fitleValue.value"
          @input="countLimit = false"
        ></el-input>
        <p v-if="countLimit" style="color: red">
          已输入{{
            this.fitleValue.value.split("\n")
              ? this.fitleValue.value.split("\n").length
              : ""
          }}条, 超出最大限制500条。
        </p>
        <div class="operate-buttons">
          <el-button
            @click="
              (dialog.findMoreInfo = false),
                (fitleValue.value = undefined)((countLimit = false))
            "
            class="bgf"
            >取消</el-button
          >
          <el-button @click="fitleValueConfirm">确定</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 查看照片 -->
    <el-dialog
      title="查看照片"
      v-if="viewPhotoVisible"
      :visible.sync="viewPhotoVisible"
      :close-on-click-modal="false"
      width="700px"
      destroy-on-close
    >
      <photo-model @close="viewPhotoVisible = false" :rowData="currRow">
      </photo-model>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Layout, Dependencies } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { FaceService } from "~/services/management-service/face.service";
import { ConstantConfigService } from "~/services/management-service/constantconfig.service";
import PhotoModel from "./components/photo-model.vue";

@Layout("workspace")
@Component({
  components: {
    PhotoModel,
  },
})
export default class CloudPhoneAccount extends Vue {
  @Dependencies(FaceService)
  private faceService: FaceService;
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(ConstantConfigService)
  private constantConfigService: ConstantConfigService;

  private faceModel: any = {
    userName: "",
    userNameValue: "",
    userNames: undefined,
    messages: [],
    id: "",
    idValue: "",
    ids: undefined,
    comparisonType: "",
    result: "",
    createdAt: "",
  };

  private list: any = [];
  private page: any = 1;
  private size: any = 10;
  private total: any = 0;
  private pageSizeOpts: any[] = [10, 20, 30, 50];

  private viewPhotoVisible = false;
  private currRow = {};
  private faceFailReasonList = [];

  private comparisonTypeOpts: any[] = [
    {
      label: "有源",
      value: "HAS_SOURCE",
    },
    {
      label: "无源",
      value: "NO_SOURCE",
    },
  ];
  private resultOpts: any[] = [
    {
      label: "成功",
      value: "SUCCESS",
    },
    {
      label: "失败",
      value: "FAIL",
    },
  ];

  private pickerOptions = {
    disabledDate: (time: Date) => {
      // 获取一年前的日期（00:00:00）
      const halfYearAgo = new Date();
      halfYearAgo.setMonth(halfYearAgo.getMonth() - 12);
      halfYearAgo.setHours(0, 0, 0, 0);

      // 获取明天的日期（00:00:00）
      const tomorrow = new Date();
      tomorrow.setDate(tomorrow.getDate() + 1);
      tomorrow.setHours(0, 0, 0, 0);

      // 禁用一年前的日期和明天及以后的日期
      return (
        time.getTime() < halfYearAgo.getTime() ||
        time.getTime() >= tomorrow.getTime()
      );
    },
  };

  //结果:SUCCESS-成功,FAIL-失败
  // 比对类型:HAS_SOURCE-有源,NO_SOURCE-无源

  private dialog: any = {
    findMoreInfo: false,
  };

  // 输入多个时，是否有超出500
  private countLimit: boolean = false;

  private fitleValue: any = {
    value: "",
    type: "",
    code: "",
  };

  private setDate() {
    const nowTimes = new Date(Date.now());
    const getDate = (time, state) => {
      if (time) {
        const val = new Date(time);
        const Y = val.getFullYear();
        const M =
          val.getMonth() + 1 < 10
            ? "0" + (val.getMonth() + 1)
            : val.getMonth() + 1;
        const D = val.getDate() < 10 ? "0" + val.getDate() : val.getDate();
        return state === "old"
          ? Y + "-" + M + "-" + D + ` 00:00:00`
          : Y + "-" + M + "-" + D + ` 23:59:59`;
      }
    };
    const oldDate = getDate(nowTimes, "old");
    const nowDate = getDate(nowTimes, "now");
    this.$set(this.faceModel, "createdAt", [oldDate, nowDate]);
  }

  private created() {
    this.setDate();
    this.constantConfigService
      .queryConstant({ parentParamCode: "faceFailReason", paramStatus: 1 })
      .subscribe((res) => {
        this.faceFailReasonList = Array.isArray(res.content) ? res.content : [];
      });
  }

  private onShowMoreUserNameDialog() {
    this.dialog.findMoreInfo = true;
    this.fitleValue.type = "userNameValue";
    this.fitleValue.title = "用户名";
    this.fitleValue.code = "userNames";
  }

  private onShowMoreIdDialog() {
    this.dialog.findMoreInfo = true;
    this.fitleValue.type = "idValue";
    this.fitleValue.title = "比对id";
    this.fitleValue.code = "ids";
  }

  // 批量搜索
  private fitleValueConfirm() {
    const list: any[] = this.fitleValue?.value?.split("\n").filter((i) => i);
    if (!list || !list.length) {
      return;
    }
    if (list.length > 500) {
      this.countLimit = true;
      return;
    }
    if (this.fitleValue.type === "idValue") {
      const bool = list.some((item) => {
        const nonNumericRegex = /\D/;
        return nonNumericRegex.test(item);
      });
      if (bool) {
        this.$message.error("比对id只能输入数字");
        return;
      }
    }
    this.faceModel[this.fitleValue.type] = ["批量数据"];
    this.faceModel[this.fitleValue.code] = list;
    this.faceModel[this.fitleValue.code.slice(0, -1)] = "";
    this.dialog.findMoreInfo = false;
    this.fitleValue.value = "";
  }

  private pageSizeChange(val) {
    this.size = val;
    this.page = 1;
    this.refreshData();
  }

  private pageIndexChange(val) {
    this.page = val;
    this.refreshData();
  }

  private searchData() {
    this.page = 1;
    this.refreshData();
  }
  /**
   * 刷新数据
   */
  private refreshData() {
    const {
      id,
      ids,
      userName,
      userNames,
      comparisonType,
      result,
      createdAt,
      messages,
    } = this.faceModel;
    const reqObj: any = { comparisonType, result, messages };
    if (createdAt) {
      reqObj.createdAtStart = createdAt[0];
      reqObj.createdAtEnd = createdAt[1];
    }
    if (id) {
      reqObj.ids = [id];
    } else if (ids?.length > 0) {
      reqObj.ids = ids;
    }

    if (reqObj.ids) {
      reqObj.ids = reqObj?.ids?.map((item) => parseInt(item, 10)) || [];
    }

    if (userName) {
      reqObj.userNames = [userName];
    } else if (userNames?.length > 0) {
      reqObj.userNames = userNames;
    }

    this.faceService
      .getFaceRecordList({
        ...reqObj,
        size: this.size,
        page: this.page,
      })
      .subscribe((res) => {
        if (res && res.content) {
          this.total = res.totalElements;
          this.list =
            res.content.map((item, index) => {
              return { step: index + 1, ...item };
            }) || [];
        } else {
          this.list = [];
        }
      });
  }

  /**
   * 重置输入表单
   */
  private resetForm() {
    this.faceModel = {
      userName: "",
      userNameValue: "",
      userNames: undefined,
      messages: [],
      id: "",
      idValue: "",
      ids: undefined,
      comparisonType: "",
      result: "",
      createdAt: "",
    };
    this.setDate();
    this.page = 1;
  }

  private viewPhone(row) {
    this.currRow = row;
    this.viewPhotoVisible = true;
  }
}
</script>

<style lang="less" scoped>
.messages {
  /deep/ .el-select__tags {
    max-width: 100% !important;
    .el-select__tags-text {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      max-width: 70px;
    }

  }
  /deep/ .el-input__inner {
      height: 26px !important;
   }
}
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
/deep/ .myselect {
  .el-icon-arrow-up:before {
    content: none !important;
  }
  .el-select-dropdown {
    display: none !important;
  }
}
</style>
