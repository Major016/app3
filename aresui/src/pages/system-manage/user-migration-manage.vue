<template>
  <!--递补规则管理页面-->
  <section class="page user-migration-manage">
    <el-form :model="migrateDataModel" :rules="rules" label-position="left" ref="migrate-data" label-width="90px">
      <el-row>
        <el-col :span="10" :offset="2">
          <el-form-item label="主办人:" prop="sourceUserName">
            <el-input v-model="migrateDataModel.sourceUserName"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="10">
          <el-form-item label="递补人:" prop="targetUserName">
            <el-input v-model="migrateDataModel.targetUserName"></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="3" :offset="8">
          <el-button @click="confirm">确认</el-button>
        </el-col>
        <el-col :span="3">
          <el-button @click="reset">重置</el-button>
        </el-col>
      </el-row>
    </el-form>
  </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Layout, Dependencies } from '~/core/decorator';
import { UserMigrationManageService } from '~/services/management-service/user-migration-manage.service';

@Layout('workspace')
@Component({
  components: {}
})
export default class UserMigrationManage extends Vue {
  @Dependencies(UserMigrationManageService) private userMigrationManageService: UserMigrationManageService;

  private migrateDataModel: any = {
    sourceUserName: "", // 主办人
    targetUserName: ""  // 递补人
  };

  private rules: any = {
    sourceUserName: [
      {
        required: true, message: '请输入主办人'
      }
    ],
    targetUserName: [
      {
        required: true, message: '请输入递补人'
      }
    ],
  };

  private confirm() {
    const form: any = this.$refs["migrate-data"];
    form.validate(valid => {
      if (valid) {
        const params = this.migrateDataModel;
        this.userMigrationManageService.migrateUserData({
          ...params
        }).subscribe(res => {
          console.log('res:', res);
          if (res && res.code === 200) { // 成功
            this.$message.success('操作成功');
          }
        });
      }
    });
  }

  private reset() {
    const form: any = this.$refs["migrate-data"];
    form.resetFields();
  }
}
</script>

<style lang="less" scoped>
.page.user-migration-manage {
  padding-top: 60px;
}
</style>
