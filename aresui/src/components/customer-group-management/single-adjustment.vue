<!-- 单笔调整弹窗 -->
<template>
  <section class="component single-adjustment">
    <data-form :model="searchModel" @onSearch="refresh">
      <template slot="inputs">
        <el-form-item label="客户号" prop="caseNumber">
          <el-input v-model.trim="searchModel.caseNumber"></el-input>
        </el-form-item>
      </template>
    </data-form>
    <el-form :model="model" :rules="rules" label-width="100px" ref="model" v-if="!isShow">
      <!-- <el-form-item label="账户号" prop="caseNumber" v-if="this.tagType === 'AT' && row.caseNumber">
        {{ row.caseNumber }}
      </el-form-item>
      <el-form-item label="客户ID" prop="personalId" v-else-if="this.tagType === 'CT' && row.personalId">
        {{ row.personalId }}
      </el-form-item> -->
      <el-form-item label="选择需调整的标签字段" prop="name" label-width="150px" ref="model">
        <el-checkbox-group v-model="model.tag" v-if="tagList.length">
          <el-checkbox :label="item" v-for="item in tagList" :key="item">
            {{ item }}
          </el-checkbox>
        </el-checkbox-group>
        <div v-else>暂无数据</div>
      </el-form-item>
      <el-form-item label="调整原因" prop="note">
        <el-input type="textarea" v-model.trim="model.note" :rows="5" :maxlength="300" show-word-limit></el-input>
      </el-form-item>
    </el-form>

    <div class="confirm-button">
      <el-button @click="emitClose">取消</el-button>
      <el-button @click="onClickCommit" :disabled="submitDisabled">提交审批</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import { Vue, Component, Emit, Prop } from "vue-property-decorator";
import { CustomerGroupManageService } from "~/services/domain-service/customer-group-manage.service";
import { Dependencies } from "~/core/decorator";
import throttle from 'lodash.throttle';

@Component({
  components: {}
})
export default class SingleAdjustment extends Vue {
  @Dependencies(CustomerGroupManageService)
  private customerGroupManageService: CustomerGroupManageService;
  @Prop() private row;
  private model: any = {
    tag: [],
    note: ""
  };
  private rules: any = {
    note: { required: true, message: "请填写调整理由" }
  };
  private searchModel: any = {
    personalId: "",
    caseNumber: ""
  };
  private isShow: boolean = false;
  private tagList: any = [];
  private allTagList: any = [];
  private hasTagList: any = [];
  private submitDisabled: boolean = true;
  private refresh = throttle(() => {
    this.atParamsHandler(this.searchModel.caseNumber);
  }, 500);
  @Emit("close") private emitClose() { this.model.tag = [] }
  @Emit("refreshData") private emitRefreshData() { }
  /**
   * 提交
   */
  private onClickCommit() {
    if (!this.searchModel.caseNumber) {
      this.$message("请输入客户号");
      return
    }
    const form: any = this.$refs.model;
    if (!form) return;
    form.validate(valid => {
      if (!valid) return;

      // 用户选择的和客户原有的相同的数据去掉后，
      // 用户选择的剩下的就是新增的tag，
      // 客户原有的剩下的就是删除的tag
      const tagCopy: any = [...this.model.tag];
      const hasTagListCopy: any = [...this.hasTagList];

      this.hasTagList.forEach(v => {
        if (this.model.tag.includes(v.description)) {
          const addIndex = tagCopy.findIndex(i => i === v.description);
          tagCopy.splice(addIndex, 1);
          const delIndex = hasTagListCopy.findIndex(i => i.id === v.id);
          hasTagListCopy.splice(delIndex, 1);
        }
      });

      const addTags: any = [];
      this.allTagList.forEach(v => {
        if (tagCopy.includes(v.description)) {
          addTags.push({
            tagId: v.id,
            tagName: v.description
          });
        }
      });

      const delTags = hasTagListCopy.map(v => {
        return {
          tagId: v.id,
          tagName: v.description.replace("(现有)", "")
        };
      });

      const params = {
        addTags,
        delTags,
        note: this.model.note,
        personalId: this.searchModel.personalId,
        caseNumber: this.searchModel.caseNumber
      };
      this.accountCommit(params);
    });
  }

  private accountCommit(params) {
    delete params.personalId;

    this.customerGroupManageService
      .caseSingleAdjustment(params)
      .subscribe(data => {
        this.successhandler(data);
      });
  }

  private successhandler(data) {
    if (data === 422 || data === 403 || data === 500) {
      return;
    }
    this.$message.success("操作成功！");
    this.emitClose();
    this.emitRefreshData();
  }

  private atParamsHandler(caseNumber) {
    this.customerGroupManageService
      .getCaseTags({ caseNumber })
      .subscribe(data => {
        this.dataHandler(Array.isArray(data) ? data : []);
        if (Array.isArray(data)) this.submitDisabled = false;
      }, err => {
        this.submitDisabled = true;
      });
  }

  private dataHandler(data) {
    this.getAllCTList(true)
    // this.isShow = true;
    this.hasTagList = data;
    // 已有标签展示现有
    this.allTagList.forEach(i => {
      this.hasTagList.forEach(v => {
        if (v.description === i.description) {
          i.description = `${i.description}(现有)`;
          v.description = `${v.description}(现有)`;
        }
      });
    });
    this.tagList = this.allTagList.map(v => v.description);
    const arr = data.map(v => v.description);
    this.model.tag = [...arr];
  }

  private getAllCTList(flag) {
    this.customerGroupManageService
      .getEffectTags({
        property: 'YES'
      })
      .subscribe(data => {
        if (Array.isArray(data)) {
          // 只对来源为'系统自有'的标签进行调整
          this.allTagList = data;
          if (!flag) {
            this.tagList = data.map(v => v.description);
          }
        }
      });
  }
}
</script>
