<template>
  <!--北森信息-->
  <div class="page">
    <el-form :model="easyModel" ref="easy-form-list" label-width="100px" align="left">
      <el-row>
        <el-col :span="12">
          <el-form-item label="user_id：" prop="userUid">
            <el-input :disabled="true" v-model.trim="easyModel.userUid" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用户名：" prop="userName">
            <el-input :disabled="true" v-model.trim="easyModel.userName" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="姓名：" prop="realName">
            <el-input :disabled="true" v-model.trim="easyModel.realName" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工号：" prop="employeeNumber">
            <el-input :disabled="true" v-model.trim="easyModel.employeeNumber" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="性别：" prop="sex">
            <el-input v-if="easyModel.sex === '0'" :disabled="true" v-model.trim="easyModel.sex === '0' ? '男' : ''" size="small" ></el-input>
            <el-input v-else-if="easyModel.sex === '1'" :disabled="true" v-model.trim="easyModel.sex === '1' ? '女' : ''" size="small" ></el-input>
            <el-input v-else :disabled="true" v-model.trim="easyModel.sex === '2' ? '保密' : ''" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱：" prop="email">
            <el-input :disabled="true" v-model.trim="easyModel.email" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="工作城市：" prop="city">
            <el-input :disabled="true" v-model.trim="easyModel.city" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态：" prop="active">
            <el-input v-if="typeof easyModel.active === 'number'" :disabled="true" v-model.trim="easyModel.active === 0 ? '离职' : '在职'" size="small" ></el-input>
            <el-input v-else :disabled="true" v-model.trim="easyModel.active" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="入职时间：" prop="entryTime">
            <el-input :disabled="true" v-model.trim="easyModel.entryTime" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="部门：" prop="dept">
            <el-input :disabled="true" v-model.trim="easyModel.dept" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="12">
          <el-form-item label="是否二次入职：" prop="secondEntry">
            <el-input v-if="easyModel.secondEntry || easyModel.secondEntry===0" :disabled="true" v-model.trim="easyModel.secondEntry === 0 ? '否' : '是'" size="small" ></el-input>
            <el-input v-else :disabled="true" v-model.trim="easyModel.secondEntry" size="small" ></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="离职日期：" prop="resignationTime">
            <el-input :disabled="true" v-model.trim="easyModel.resignationTime" size="small" ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>
<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Emit, Prop, Watch } from "vue-property-decorator";


@Component({
  components: {}
})
export default class AddUserOrbinfo extends Vue {
  @Prop() private easyModel;

  private statusList: any = {
    1: '待入职',
    2: '试用',
    3: '正式',
    4: '调出',
    5: '待调入',
    6: '退休',
    8: '离职',
    12: '非正式',
  }
  private created() {

  }
}
</script>
<style lang="less" scoped>

</style>

