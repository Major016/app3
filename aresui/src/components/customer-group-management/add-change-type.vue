<template>
  <section class="component add-change-type">
    <el-form :model="model" :rules="rules" label-width="100px" ref="model">
      <el-row>
        <el-col :span="12">
          <el-form-item label="类型名称" prop="name">
            <el-input v-model.trim="model.name" :disabled="isDetail || isEdit" :maxlength="20"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select clearable placeholder="请选择" v-model="model.status" :disabled="isDetail">
              <el-option :key="index" :label="name" :value="code" v-for="{ index, name, code } in $dict.getDictData(
                  'CommonState'
                )"></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- <div class="title">AT调整</div> -->
      <div class="first-title">选择需联动的标签字段</div>
      <el-form-item label="添加" prop="atAddTag">
        <el-tooltip effect="dark" :content="atTagNameContent" placement="top-start" :disabled="!atTagNameContent">
          <el-select v-if="!isDetail" v-model="model.atAddTag" filterable multiple :placeholder="isDetail ? '': '请选择'" class="select-style-multiple-filterable" :disabled="isDetail" @change="atChange">
            <el-option v-for="item in allTagList" :key="item.id" :label="item.description" :value="item.id" />
          </el-select>
          <el-select v-else v-model="row.at" filterable multiple :placeholder="isDetail ? '': '请选择'" class="select-style-multiple-filterable" :disabled="isDetail" @change="atChange">
            <el-option  v-for="item in row.at" :key="item" :label="item" :value="item" />
          </el-select>
        </el-tooltip>
      </el-form-item>
      <el-form-item label="删除" prop="atDeleteTag">
        <el-tooltip effect="dark" :content="atDelTagNameContent" placement="top-start" :disabled="!atDelTagNameContent">
          <el-select v-if="!isDetail" v-model="model.atDeleteTag" filterable multiple :placeholder="isDetail ? '': '请选择'" class="select-style-multiple-filterable" :disabled="isDetail" @change="atDelChange">
            <el-option v-for="item in allTagList" :key="item.id" :label="item.description" :value="item.id" />
          </el-select>
          <el-select v-else v-model="row.delAt" filterable multiple :placeholder="isDetail ? '': '请选择'" class="select-style-multiple-filterable" :disabled="isDetail" @change="atDelChange">
            <el-option v-for="item in row.delAt" :key="item" :label="item" :value="item" />
          </el-select>
        </el-tooltip>
      </el-form-item>
      <el-form-item label="注记" prop="note">
        <el-input type="textarea" v-model.trim="model.note" :rows="5" :disabled="isDetail" :maxlength="300" show-word-limit></el-input>
      </el-form-item>
    </el-form>

    <div class="confirm-button">
      <el-button @click="emitClose" v-if="isDetail">关闭</el-button>
      <el-button @click="emitClose" v-if="!isDetail">取消</el-button>
      <el-button @click="onClickCommit" v-if="!isDetail">保存 </el-button>
    </div>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Emit, Prop } from "vue-property-decorator";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { Dependencies, Layout } from "~/core/decorator";
// import { CaseApplyRecordService } from "~/services//domain-service/case-apply-record.service.ts";
import { PageService } from "~/utils/page.service";

@Component({
  components: {}
})
export default class AddChangeType extends Vue {
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  // @Dependencies(CaseApplyRecordService)
  // private caseApplyRecordService: CaseApplyRecordService;
  @Dependencies(PageService)
  private pageService: PageService;
  @Prop() private row;
  @Prop() private isEdit;
  @Prop() private isDetail;
  @Prop() private isApply;
  @Prop() private allTagList;
  private model: any = {
    name: "",
    atAddTag: [],
    note: "",
    atDeleteTag: [],
    status: ""
  };
  private atTagList: any = [];
  private ctTagList: any = [];
  private atTagNameContent: string = "";
  private ctTagNameContent: string = "";
  private atDelTagNameContent: string = "";
  private ctDelTagNameContent: string = "";
  private rules: any = {
    name: { required: true, message: "请填写类型名称", trigger: "blur" },
    note: { required: true, message: "请填写调整注记", trigger: "blur" },
    status: { required: true, message: "请填选择状态", trigger: "change" }
  };
  private dataSet: any = [];
  private dataDetailSet: any = [];

  @Emit("close") private emitClose() {
    this.atTagNameContent = "";
    this.atDelTagNameContent = "";
    this.ctTagNameContent = "";
    this.ctDelTagNameContent = "";
  }
  @Emit("refreshData") private emitRefreshData() { }

  /**
   * 提交
   */
  private onClickCommit() {
    const form: any = this.$refs.model;
    form.validate(valid => {
      if (!valid) return;
      if (
        !this.model.atAddTag.length &&
        !this.model.atDeleteTag.length
      )
        return this.$message.error("请选择需联动的标签字段！");

      const atHasTag = this.model.atAddTag.map(v => {
        if (this.model.atDeleteTag.includes(v)) return true;
      });

      if (atHasTag[0])
        return this.$message.error(
          "AT调整的添加和删除有相同的标签，请重新选择"
        );
      const params: any = {
        name: this.model.name,
        tagIds: this.model.atAddTag,
        note: this.model.note,
        delTagIds: this.model.atDeleteTag,
        status: this.model.status
      };
      if (!this.row.id) {
        delete params.id;
        this.addHandler(params);
      } else {
        params.id = this.row.id;
        this.editHandler(params);
      }
    });
  }

  private dataHandler() {
    this.$nextTick(() => {
      const form: any = this.$refs["model"];
      form.resetFields();
      if (this.row.id) {
        this.refreshModelData();
      }
    })
  }

  private refreshModelData() {
    this.model.name = this.row.name;
    this.model.note = this.row.note;
    this.model.status = this.row.status;
    const findItem = (v) => {
      const item = this.allTagList.find(f => f.description === v)
      if (item) {
        return item.id;
      }
      return;
    };
    if (this.allTagList.length) {
      this.row.at.forEach(v => {
        const conversion = findItem(v);
        if (conversion) {
          this.model.atAddTag.push(conversion)
        }
      })
      this.row.delAt.forEach(v => {
        const conversion = findItem(v);
        if (conversion) {
          this.model.atDeleteTag.push(conversion);
        }
      })
    }
    // this.model.atDeleteTag = this.row.delAt
    // this.atAndCtHandler();
    // this.atTagNameContent = this.isApply ? this.row.at : this.row.at.join("，");
    // this.atDelTagNameContent = this.isApply
    //   ? this.row.delAt
    //   : this.row.delAt.join("，");
    // this.ctTagNameContent = this.isApply ? this.row.ct : this.row.ct.join("，");
    // this.ctDelTagNameContent = this.isApply
    //   ? this.row.delCt
    //   : this.row.delCt.join("，");
  }

  private atAndCtHandler() {
    const at = this.isApply
      ? this.row.at
        ? this.row.at.split(",")
        : []
      : this.row.at;
    const delAt = this.isApply
      ? this.row.delAt
        ? this.row.delAt.split(",")
        : []
      : this.row.delAt;
    const ct = this.isApply
      ? this.row.ct
        ? this.row.ct.split(",")
        : []
      : this.row.ct;
    const delCt = this.isApply
      ? this.row.delCt
        ? this.row.delCt.split(",")
        : []
      : this.row.delCt;

    this.model.atAddTag = [];
    this.model.atDeleteTag = [];
    this.atTagList.map(v => {
      if (at.includes(v.description)) {
        this.model.atAddTag.push(v.id);
      }
      if (delAt.includes(v.description)) {
        this.model.atDeleteTag.push(v.id);
      }
    });

    this.model.ctAddTag = [];
    this.model.ctDeleteTag = [];
    this.ctTagList.map(v => {
      if (ct.includes(v.description)) {
        this.model.ctAddTag.push(v.id);
      }
      if (delCt.includes(v.description)) {
        this.model.ctDeleteTag.push(v.id);
      }
    });
  }

  private getHistoryNote() {
    this.dataDetailSet = [];
    this.customerGroupManageService
      .findCaseAdjustTypeLogs({ id: this.row.id }, this.pageService)
      .subscribe(data => {
        this.dataDetailSet = data;
      });
  }

  private addHandler(params) {
    this.customerGroupManageService.addAdjustType(params).subscribe(data => {
      this.successHandler(data);
    });
  }

  private editHandler(params) {
    this.customerGroupManageService.modifyAdjustType(params).subscribe(data => {
      this.successHandler(data);
    });
  }

  private successHandler(data) {
    if (data === '') {
      this.$message.success("操作成功！");
      this.emitRefreshData();
      this.emitClose();
    } else {
      this.$message.error("操作失败！");
    }
  }

  private getAddTagName(tagList, tags) {
    const arr: any = [];
    tagList.forEach(v => {
      if (tags.includes(v.id)) arr.push(v.description);
    });
    return arr.join("，");
  }

  private atChange(val) {
    this.atTagNameContent = this.getAddTagName(this.atTagList, val);
  }

  private atDelChange(val) {
    this.atDelTagNameContent = this.getAddTagName(this.atTagList, val);
  }

  private ctChange(val) {
    this.ctTagNameContent = this.getAddTagName(this.ctTagList, val);
  }

  private ctDelChange(val) {
    this.ctDelTagNameContent = this.getAddTagName(this.ctTagList, val);
  }

  // private getTagApplyHistory() {
  //   this.caseApplyRecordService
  //     .recordHistoryByTaskId({
  //       caseTaskId: this.row.id,
  //       applyCategory: "CASE_CREATE_ADJUSTMENT"
  //     })
  //     .subscribe(data => {
  //       this.dataSet = data;
  //     });
  // }
}
</script>
<style lang="less" scoped>
.component.add-change-type {
  .title {
    font-size: 12px;
    margin-left: 30px;
  }
  .first-title {
    margin: 0 0 20px 20px;
    font-weight: bold;
  }
}
</style>
