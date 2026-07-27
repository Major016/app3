<!-- 数禾 - 试跑任务列表 -->
<template>
  <section class="page rules-code-config">
    <data-form :model="testRunModel" @onSearch="refreshData" :page="pageService" @handleResetForm="follFeedback">
      <template slot="inputs">
        <el-form-item label="任务ID：" prop="batchNo">
          <el-input v-model.trim="testRunModel.batchNo"></el-input>
        </el-form-item>
        <el-form-item label="任务状态：" prop="taskStatus">
          <el-select v-model="testRunModel.taskStatus" placeholder="请选择" clearable>
            <el-option v-for="item in selectList" :key='item.code' :label="item.name" :value="item.code"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间：" prop="time">
          <el-date-picker type="daterange" v-model="testRunModel.time" value-format="yyyy-MM-dd" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="dataSet" :page="pageService" @onPageChange="refreshData" hiddenIndex>
      <template slot="buttons">
        <el-button @click="addRulesCode" v-auth="25147001">新增试跑</el-button>
      </template>
      <template slot="columns">
        <el-table-column label="任务ID" prop="batchNo" show-overflow-tooltip></el-table-column>
        <el-table-column label="任务状态" prop="taskStatus" show-overflow-tooltip>
          <template slot-scope='scope'>
            {{replace(scope.row.taskStatus,selectList).name}}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createdAt" :formatter="row => $filter.dateTimeFormat(row.createdAt)" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建人" prop="createdRealName" show-overflow-tooltip></el-table-column>
        <el-table-column label="案件数量" prop="caseCount" show-overflow-tooltip></el-table-column>
        <el-table-column label="催收资源数量" prop="handleCount" show-overflow-tooltip> </el-table-column>

        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" :disabled="scope.row.taskStatus==='RUNNING'" @click="details(scope.row)" v-auth="25147002">进入</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>

    <!-- 新增/查看试跑 -->
    <el-dialog :visible.sync="isVisibleAddEdit" :custom-class="type" :title="editDialogTitle" @close="reset" :center="true" :close-on-click-modal="false" :close-on-press-escape="false" append-to-body width="600px" v-loading="addLoading">
      <el-form :model="addTestRun" :rules="editRules" label-width="100px" size="small" ref="edit">
        <el-form-item label="选择规则码" prop="ruleCodes" v-if="type==='ADD'">
          <el-select style="width:370px;margin-bottom:10px;" collapse-tags v-model="addTestRun.ruleCodes" multiple>
            <el-option :key="item.ruleCode" :label="item.ruleName" :value="item.ruleCode" v-for="item in rulesCodeList"></el-option>
          </el-select>
          <div style="color:#c3c3c3;margin-left:-83px;">提示：试跑对系统性能有一定影响，建议在非催收作业时间试跑</div>
        </el-form-item>
        <el-form-item label="选择规则码" prop="ruleCodes" v-if="type==='SEE'">
          <div class="tags">
            <div v-for="item in runStatus.ruleCodes">
              <div class="tag" v-if="rulesCodeList.find(tag => tag.ruleCode === item)">
                {{ rulesCodeList.find(tag => tag.ruleCode === item).ruleName }}
              </div>
            </div>
          </div>
          <!-- <el-select style="width:370px;margin-bottom:10px;max-height: 80px;overflow-y: auto;" v-model="runStatus.ruleCodes" multiple disabled>
            <el-option :key="item.ruleCode" :label="item.ruleName" :value="item.ruleCode" v-for="item in rulesCodeList"></el-option>
          </el-select> -->
          <el-row v-if="runStatus.taskStatus==='FAILURE'" style="position:relative">
            <el-form-item label="失败原因：" class="offsetLeft">
              <el-input type="textarea" :rows="5" v-model="runStatus.failReason" disabled>
              </el-input>
            </el-form-item>
          </el-row>
          <el-row v-else>
            <el-col>数据源文件：
              <el-button type="text" @click="downFile(runStatus.id,'试跑源文件')">试跑源文件.csv</el-button>
            </el-col>
            <el-col>催收资源文件：
              <el-button type="text" @click="downFile(runStatus.id,'催收资源文件')">催收资源文件.csv</el-button>
            </el-col>
            <el-col>试跑结果文件：
              <el-button type="text" @click="downFile(runStatus.id,'试跑结果文件')">试跑结果文件.csv</el-button>
            </el-col>
          </el-row>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="reset" size="small">取消</el-button>
        <el-button @click="saveRulesCode" size="small" v-if="type==='ADD'">试跑</el-button>
      </span>
    </el-dialog>

  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Auth, Dependencies, Layout } from "~/core/decorator";
import { PageService } from "~/utils/page.service";
import { AllocationResultService } from "~/services/division-service/allocation-result.service";
import { FileUploadService } from "~/services/file-service/file-upload.service"
import { RulesCodeConfigService } from "~/services/division-service/rules-code-config.service";
import { State } from "vuex-class";
import { Watch } from "vue-property-decorator";

// @Auth(2508)
@Layout("workspace")
@Component({
  components: {}
})
export default class TestRun extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(AllocationResultService)
  private allocationResultService: AllocationResultService;
  @Dependencies(RulesCodeConfigService)
  private rulesCodeConfigService: RulesCodeConfigService;
  @Dependencies(FileUploadService)
  private fileUploadService: FileUploadService;

  @State private userData

  private dataSet: any[] = [];
  private isVisibleAddEdit = false;
  private editDialogTitle = '';
  private type = ''
  private runStatus = {}
  private addLoading = false
  private rulesCodeList: any[] = []
  // 搜索项数据
  private testRunModel: any = {
    batchNo: '',
    taskStatus: '',
    time: [],
    taskType: 'TRY_TO_RUN'
  };
  private selectList: any = [
    { name: '处理中', code: 'RUNNING' },
    { name: '成功', code: 'SUCCESS' },
    { name: '失败', code: 'FAILURE' }
  ]

  private addTestRun: any = { ruleCodes: [] }; // 新增试跑数据

  private editRules: any = {
    ruleCodes: { required: true, message: '请输入规则码', trigger: 'blur' }
  };

  // 租户切换
  @Watch('userData.selectTenant.tenantName') private updateTenantName(newVal, oldVal) {
    if (!this.userData.selectTenant) return;
    this.follFeedback();
    this.pageService.reset();
    this.rulesCodeList = [];
    this.refreshData();
  }

  private mounted() {
    this.refreshData()
  }
  private refreshData() {
    const params = {
      startAt: this.testRunModel.time[0],
      endAt: this.testRunModel.time[1],
      ...this.testRunModel
    }
    delete params.time
    this.allocationResultService.getAllTestRunList(params, this.pageService).subscribe(res => {
      this.dataSet = Array.isArray(res) ? res : [];
    })
  }
  private addRulesCode() {
    this.select()
    .then(() => {
      this.editDialogTitle = '新增试跑';
      this.type = 'ADD';
      this.isVisibleAddEdit = true;
    })
  }
  private details(row) {
    this.select()
    .then(() => {
      row.ruleCodes = typeof row.ruleCodes === 'string' ? this.paseString(row.ruleCodes) : row.ruleCodes;
      this.editDialogTitle = '查看试跑';
      this.type = 'SEE';
      this.runStatus = row;
      this.isVisibleAddEdit = true;
    });
  }

  private paseString(str: string) {
    try {
      return JSON.parse(str);
    } catch(err) {
      return []
    }
  }

  private saveRulesCode() {
    this.$confirm('确定要试跑吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      // this.addLoading = true
      const params = this.addTestRun.ruleCodes.join(',')
      this.allocationResultService.tryToRunForAllotCase({ 'ruleCodes': params })
        .subscribe(res => {
          // this.addLoading = false
        }, err => {
          // this.addLoading = false
          this.$message.warning('试跑错误')
        })
      this.isVisibleAddEdit = false;
      this.refreshData()
    })
      .catch(() => {
        this.$message({
          type: 'info',
          message: '已取消试跑'
        });
      });
  }
  private downFile(id, name) {
    this.addLoading = true
    this.fileUploadService.getRunFileByName(id + name + '.csv')
      .subscribe(data => {
        this.addLoading = false
        this.$common.downloadFileByStream(data, name + '.csv')
      }, err => {
        this.addLoading = false
        this.$message.error('文件获取失败')
      })
  }
  private replace(data, arr) {
    return arr.find(v => data === v.code)
  }
  private select() {
    return new Promise<void>(resolve => {
      if (this.rulesCodeList.length) {
        resolve();
      } else {
        this.rulesCodeConfigService.getAllRulesCodeList().subscribe(data => {
          this.rulesCodeList = Array.isArray(data) ? data : [];
          resolve();
        });
      }
    });
  }
  private reset() {
    const form: any = this.$refs["edit"];
    form.resetFields();
    this.isVisibleAddEdit = false
  }

  private follFeedback() {
    this.testRunModel = {
      batchNo: '',
      taskStatus: '',
      time: [],
      taskType: 'TRY_TO_RUN'
    };
  }
}
</script>

<style lang='less' scoped>
.offsetLeft {
  position: absolute;
  top: 15px;
  width: 104%;
  left: -100px;
}
/deep/.el-dialog--center .el-dialog__body {
  height: 160px !important;
}
/deep/.SEE.el-dialog--center .el-dialog__body {
  padding-bottom: 100px !important;
}
/deep/.tags {
  display: flex;
  flex-wrap: wrap;
  width: 368px;
  height: 100px;
  padding: 5px;
  line-height: 1.5;
  overflow-y: auto;
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  background-color: #F5F7FA;
  border-color: #E4E7ED;
  color: #C0C4CC;
  cursor: not-allowed;
  box-sizing: border-box;
  margin-bottom: 20px;
  .tag {
    height: 20px;
    padding: 0 5px;
    line-height: 19px;
    font-size: 12px;
    border-width: 1px;
    border-style: solid;
    border-radius: 4px;
    background-color: #f4f4f5;
    border-color: #e9e9eb;
    color: #909399;
    white-space: nowrap;
    margin: 2px 0 2px 6px;
  }
}
</style>
