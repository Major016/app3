<template>
  <div class="duyan-telephone-traffic-form">
    <data-form
      ref="ruleForm"
      :model="formValues"
      @onSearch="handleClickSearch"
      @handleResetForm="handleResetForm"
      autoSearch
    >
      <template slot="inputs">
        <el-form-item label="员工姓名:" prop="status">
          <el-input clearable v-model.trim="formValues.realName" />
        </el-form-item>

        <el-form-item
          label="用户名:"
          :prop="
            formValues.userNameSel && formValues.userNameSel.length
              ? 'userNameSel'
              : 'userNames'
          "
        >
          <el-select
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="formValues.userNameSel"
            v-if="formValues.userNameSel && formValues.userNameSel.length"
            @remove-tag="handleTagRemove('userNames')"
          />
          <el-input v-model.trim="formValues.userNames" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="handleClickFormBatch('userNames')"
            ></i>
          </el-input>
        </el-form-item>

        <el-form-item
          label="度言账号:"
          :prop="
            formValues.accountIdSel && formValues.accountIdSel.length
              ? 'accountIdSel'
              : 'accountIds'
          "
        >
          <el-select
            :popper-append-to-body="false"
            collapse-tags
            multiple
            v-model="formValues.accountIdSel"
            v-if="formValues.accountIdSel && formValues.accountIdSel.length"
            @remove-tag="handleTagRemove('accountIds')"
          />
          <el-input v-model="formValues.accountIds" v-else>
            <i
              class="el-icon-notebook-2"
              slot="suffix"
              @click="handleClickFormBatch('accountIds')"
            ></i>
          </el-input>
        </el-form-item>
      </template>
    </data-form>
  </div>
</template>
<script lang="ts">
import { Vue, Component, Prop } from "vue-property-decorator";

interface Values {
  realName: string;
  userNames: "";
  userNameSel: string[];
  userNamesList: string[];
  accountIds: "";
  accountIdSel: string[];
  accountIdsList: string[];
}

@Component
export default class DuyanTelephoneTrafficForm extends Vue {
  private formValues: Values = {
    realName: "",
    userNames: "",
    userNameSel: [],
    userNamesList: [],
    accountIds: "",
    accountIdSel: [],
    accountIdsList: [],
  };

  private handleTagRemove(type) {
    if (type === "userNames") {
      this.formValues.userNamesList = [];
      this.formValues.userNameSel = [];
    } else if (type === "accountIds") {
      this.formValues.accountIdsList = [];
      this.formValues.accountIdSel = [];
    }
  }

  private handleClickFormBatch(type) {
    this.$emit("handleClickFormBatch", type);
  }

  private handleClickSearch() {
    this.$emit("handleClickSearch", this.formValues);
  }

  private handleResetForm() {
    this.formValues = {
      realName: "",
      userNames: "",
      userNameSel: [],
      userNamesList: [],
      accountIds: "",
      accountIdSel: [],
      accountIdsList: [],
    };
  }
}
</script>
  
<style lang="less" scoped>
.el-icon-notebook-2 {
  cursor: pointer;
  font-size: 18px;
  padding: 5px 1px 0 0;
  color: gray;
}
</style>