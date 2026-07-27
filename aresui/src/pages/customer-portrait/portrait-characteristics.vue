<!-- 客户画像 -->
<template>
  <section class="page outsource-company-manage" ref="companyManage">
    <data-form :model="blacklistModel" @onSearch="refreshData" :page="pageService">
      <template slot="inputs">
        <el-form-item label="特征代码：" prop="featureKey">
          <el-input v-model="blacklistModel.featureKey"></el-input>
        </el-form-item>
        <el-form-item label="特征名称：" prop="featureName">
          <el-input v-model.trim="blacklistModel.featureName" maxlength="50"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="blacklistModel.status" clearable>
            <el-option value="ENABLE" label="启用"></el-option>
            <el-option value="DISABLE" label="停用"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征场景：" prop="featureScene">
          <el-select v-model="blacklistModel.featureScene" clearable @change="onChangeBlacklistFeatureScene">
            <el-option value="cusProfileType" label="画像特征"></el-option>
            <el-option value="PhoneType" label="号码特征"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征类型：" prop="featureType">
          <el-select v-model="blacklistModel.featureType" clearable placeholder="请先选择特征场景">
            <el-option v-for="item in blacklistModel.featureTypes" :key="item.paramCode" :label="item.paramName"
              :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征来源：" prop="featureSource">
          <el-select v-model="blacklistModel.featureSource" clearable>
            <el-option label="系统自有" value="SYSTEM" key="SYSTEM"></el-option>
            <el-option label="特征平台" value="FEATURE_HUB" key="FEATURE_HUB"></el-option>
            <el-option label="魔方标签" value="MAGIC" key="MAGIC"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作人：" prop="updatedBy">
          <el-input v-model="blacklistModel.updatedBy"></el-input>
        </el-form-item>
        <el-form-item label="操作时间：" prop="orderCreateTime">
            <el-date-picker type="daterange" v-model="blacklistModel.orderCreateTime" placeholder="选择日期时间" clearable></el-date-picker>
        </el-form-item>
      </template>
    </data-form>
    <data-box :data="blacklist" :page="pageService" @onPageChange="refreshData" :multisort="true">
      <template slot="buttons">
        <el-button @click="onClickAdd" v-auth="2022092203">新增</el-button>
      </template>
      <template slot="columns" :default-sort = "{prop: 'date', order: 'descending'}">
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="特征代码" prop="featureKey" show-overflow-tooltip></el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="特征名称" prop="featureName" sortable='custom' show-overflow-tooltip>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="状态" sortable='custom' prop="status">
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="特征场景" sortable='custom' prop="featureScene">
          <template slot-scope="scope">
            <span>{{featureSceneMap[scope.row.featureScene]}}</span>
          </template>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="特征类型" sortable='custom' prop="featureType" show-overflow-tooltip>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="特征来源" prop="featureSource" show-overflow-tooltip>
        </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(3)" label="操作人" prop="updatedBy"></el-table-column>
        <!-- <el-table-column :min-width="$helper.getColumnWidth(3)" label="操作时间" prop="updatedAt"></el-table-column> -->
        <el-table-column prop="updatedAt" label="操作时间" :formatter="row => $filter.dateTimeFormat(row.updatedAt)" :min-width="$helper.getColumnWidth(3)" show-overflow-tooltip>
                </el-table-column>
        <el-table-column :min-width="$helper.getColumnWidth(5)" label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="update(scope.row)" v-auth="2022092204">编辑</el-button>
            <el-button type="text" @click="view(scope.row)" v-auth="2022092205">查看</el-button>
            <el-button type="text" @click="chstate(scope.row)" v-auth="2022092206">状态切换</el-button>
          </template>
        </el-table-column>
      </template>
    </data-box>
    <el-dialog :title="editTitle" :center="true" :visible.sync="states.editFlag" width="500px" @close="reset"
      :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false">
      <p>是否将当前画像特征由状态{{statuslist.stateleft}}切换为{{statuslist.stateright}}?</p>
      <div class="confirm-button">
        <el-button class="bgf" @click="states.editFlag = false">取消</el-button>
        <el-button @click="switchstate">确定</el-button>
      </div>
    </el-dialog>
    <!-- 新增 / 编辑 -->
    <el-dialog :title="editTitle" :center="true" :visible.sync="dialog.editFlag" width="500px" @close="reset"
      :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false">
      <el-form :model="editModel" :rules="rules" ref="tel-form" label-width="100px" :gutter="20">
        <el-form-item label="特征代码：" prop="featureKey" :span='6'>
          <el-input v-model="editModel.featureKey" type="text" :disabled="editTitle === '查看特征'"></el-input>
        </el-form-item>
        <el-form-item label="特征名称：" prop="featureName" :span='6'>
          <el-input v-model="editModel.featureName" maxlength="50" :disabled="editTitle === '查看特征'"></el-input>
        </el-form-item>
        <el-form-item label="状态：" prop="status" :span='6'>
          <el-select v-model="editModel.status" clearable :disabled="editTitle === '查看特征'">
            <el-option label="启用" value="ENABLE"></el-option>
            <el-option label="停用" value="DISABLE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征场景：" prop="featureScene" :span='6'>
          <el-select v-model="editModel.featureScene" clearable :disabled="['查看特征', '编辑特征'].includes(editTitle)" @change="onChangeEditFeatureScene">
            <el-option value="cusProfileType" label="画像特征"></el-option>
            <el-option value="PhoneType" label="号码特征"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征类型：" prop="featureType" :span='6'>
          <el-select v-model="editModel.featureType" clearable :disabled="editTitle === '查看特征'" placeholder="请先选择特征场景">
            <el-option v-for="item in editModel.featureTypes" :key="item.paramCode" :label="item.paramName"
              :value="item.paramCode"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征来源：" prop="featureSource" :span='6'>
          <el-select v-model="editModel.featureSource" clearable :disabled="editTitle === '查看特征'">
            <el-option label="系统自有" value="SYSTEM" key="SYSTEM"></el-option>
            <el-option label="特征平台" value="FEATURE_HUB" key="FEATURE_HUB"></el-option>
            <el-option label="魔方标签" value="MAGIC" key="MAGIC"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="特征说明" prop="featureState" :span='6'>
          <el-input v-model="editModel.featureState" type="textarea" :disabled="editTitle === '查看特征'" maxlength="300">
          </el-input>
        </el-form-item>
      </el-form>
      <div class="confirm-button">
        <el-button class="bgf" @click="dialogeditFlag">取消</el-button>
        <el-button v-show="editTitle !== '查看特征'" @click="save">确定</el-button>
      </div>
    </el-dialog>
  </section>
</template>
<script lang="ts">
import { Vue, Component, Watch } from 'vue-property-decorator'
import { PageService } from "~/utils/page.service";
import { Auth, Layout, Dependencies } from "~/core/decorator";
import DataPortrait from '../../components/common/data-portrait.vue'
import { SortService } from "~/utils/sort.service";
import { UserSupplement } from "~/services/collection-workbench/user-upliad-service";
import { CustomerPortraitService } from '~/services/common-service/customer-portrait.service'
import { namespace, State } from "vuex-class";
const Sort = namespace('sort');
@Auth(2022092201)
@Layout("workspace")
@Component({
  components: {

  }
})

export default class LegalAdmin extends Vue {
  @Dependencies(PageService) private pageService: PageService;
  @Dependencies(SortService) private sortService: SortService;
  @Dependencies(UserSupplement) private userSupplement: UserSupplement;
  @Dependencies(CustomerPortraitService) private customerPortraitService: CustomerPortraitService;
  @Sort.State private multiSort;
  @State private userData
  private editTitle = "";
  private featureTypes: any[] = []
  private statuslist = {
    stateleft:'',
    stateright:''
  }
  private states = {
    editFlag: false,
    importFlag: false
  };
  private dialog = {
    editFlag: false,
    importFlag: false
  };
  private blacklist: any = [];
  private editId: any = "";
  private blacklistModel: any = {
    operationTimeBegin: "",
    operationTimeEnd:"",
    orderCreateTime:[],
    featureKey: "",
    featureName: "",
    status: 'ENABLE',
    featureScene: "",
    featureType: "",
    featureSource: "",
    updatedBy: "",
    operationTime: "",
    featureTypes: [],
  };
  private statesModel: any = {
    id: '',
    status: ''
  }
  private editModel: any = {
    featureKey: "",
    featureName: "",
    status: "ENABLE",
    featureScene: "",
    featureType: "",
    featureSource: "",
    featureState: "",
    tatesModelstatus: '',
    featureTypes: []
  }

  private rules = {
    featureKey: [
      { required: true, message: "请输入特征代码", trigger: "blur" },
    ],
    featureName: [
      { required: true, message: "请输入特征名称", trigger: "blur" }
    ],
    status: [
      { required: true, message: "请选择状态", trigger: "blur" }
    ],
    featureScene: [
      { required: true, message: "请选择特征场景", trigger: "blur" }
    ],
    featureType: [
      { required: true, message: "请选择特征类型", trigger: "blur" }
    ],
    featureSource: [
      { required: true, message: "请选择特征来源", trigger: "blur" }
    ]
  };

  private featureSceneMap = {
    cusProfileType: '画像特征',
    PhoneType: '号码特征',
  }

  @Watch('blacklistModel.featureScene')
  private searchFeatureSceneChange(newVal) {
    if (!newVal) {
      this.blacklistModel.featureTypes = []
      this.blacklistModel.featureType = ''
    } else {
      this.queryListByParentParamCode(newVal, (list) => {
        this.blacklistModel.featureTypes = [...list]
      })
    }
  }

  @Watch('editModel.featureScene', { deep: true })
  private dialogFeatureSceneChange(newVal) {
    if (!newVal) {
      this.editModel.featureTypes = []
      this.editModel.featureType = ''
    } else {
      this.queryListByParentParamCode(newVal, (list) => {
        this.editModel.featureTypes = [...list]
      })
    }
  }

    // 租户切换
  @Watch('userData.selectTenant.tenantName')
  private updateTenantName() {
    this.featureTypeList()
    this.refreshData()
  }
/**
 * 查询列表
 * @param parentParamCode 父级参数代码
 * @param resovle 回调函数
 */
  private queryListByParentParamCode(parentParamCode, resovle) {
    this.userSupplement
      .queryListByParentParamCode({ parentParamCode, loading: false })
      .subscribe((res) => {
        if (Array.isArray(res.data)) {
          resovle(res.data)
        }
      });
  }
/**
 * 初始化
 */
  private created() {
    this.featureTypeList()
    this.refreshData()
  }

  //新增
  private onClickAdd(row) {
    this.editModel = {
      status:'ENABLE',
      featureKey: "",
      featureName: "",
      featureScene: "",
      featureType: "",
      featureSource: "",
      featureState: "",
      tatesModelstatus: '',
      featureTypes: []
    }
    this.editTitle = "新增特征";
    this.dialog.editFlag = true;
    this.editId = row.id;
  }

  private onChangeBlacklistFeatureScene() {
    this.blacklistModel.featureType = ''
  }

  private onChangeEditFeatureScene() {
    this.editModel.featureType = ''
  }

  /**
   * 保存
   */
  private save() {
    const form: any = this.$refs['tel-form'];
    form.validate(valid => {
      if (valid) {
        //新增
        if (this.editTitle === "新增特征") {
          this.customerPortraitService.add(this.editModel).subscribe(res => {
            if (res.code === 200) {
              this.refreshData();
              this.$message.success("新增成功");
              this.dialog.editFlag = false;
              this.reset();
            } else {
              // this.$message.success("新增失败");
              this.dialog.editFlag = true;
            }
          })
          //编辑
        } else if (this.editTitle === "编辑特征") {
          const promise = {
            id:this.editId,
            featureKey:this.editModel.featureKey,
            featureName:this.editModel.featureName,
            status:this.editModel.status,
            featureScene: this.editModel.featureScene,
            featureType:this.editModel.featureType,
            featureSource:this.editModel.featureSource,
            featureState:this.editModel.featureState,
          }
          this.customerPortraitService.update(promise).subscribe(res => {
            if (res.code === 200) {
              this.refreshData();
              this.$message.success("编辑成功");
              this.dialog.editFlag = false;
              this.reset();
            } else {
              // this.$message.error("编辑失败");
              this.dialog.editFlag = true;
            }
          })
          //查看
        } else if (this.editTitle === "查看特征") {
          // this.customerPortraitService.queryPortrait({id: this.editId}).subscribe(res => {
          this.dialog.editFlag = false;
          // })
        }
      }
    })
  }
  /**
   * 切换状态
   * @param row 行数据
   */
  private chstate(row) {
    this.statuslist.stateleft = row.status;
    if(this.statuslist.stateleft ==='启用'){
      this.statuslist = {
        stateleft :' 启用 ',
        stateright:' 停用 ',
      }
    } else if(this.statuslist.stateleft ==='停用'){
      this.statuslist = {
        stateleft :' 停用 ',
        stateright:' 启用 ',
      }
    }
    this.editTitle = "切换状态";
    if (this.statesModel.status === 'ENABLE') {
      this.statesModel.tatesModelstatus = 'DISABLE'
    } else if (this.statesModel.status === 'DISABLE') {
      this.statesModel.tatesModelstatus = 'ENABLE'
    }
    this.states.editFlag = true
    this.statesModel.id = row.id
    this.statesModel.status = row.status
  }
  private switchstate(row) {
    this.editId = this.statesModel.id;
    if (this.statesModel.status === '启用') {
      this.statesModel.status = 'DISABLE'
    } else if (this.statesModel.status === '停用') {
      this.statesModel.status = 'ENABLE'
    }
    this.customerPortraitService.updateStatus({ status: this.statesModel.status, id: this.editId }).subscribe(res => {
      if (res.code === 200) {
        this.refreshData();
        this.$message.success("状态切换成功");
        this.states.editFlag = false;
        this.reset();
      }else {
        this.states.editFlag = true;
      }
    })
  }
  //获取列表数据
  private refreshData() {
    const tableData: any = []
        this.blacklistModel.operationTimeBegin = this.$filter.dateRanageFormat(this.blacklistModel.orderCreateTime).start;
        this.blacklistModel.operationTimeEnd = this.$filter.dateRanageFormat(this.blacklistModel.orderCreateTime).end;

        // delete this.blacklistModel.orderCreateTime//点击搜索清空操作时间
        const oldSort = this.multiSort[this.$route.path]
    this.customerPortraitService.list(this.blacklistModel, this.pageService, oldSort).subscribe(res => {
      res.forEach(item => {
        if(item.status === "ENABLE"){
          item.status = "启用"
        }else if(item.status === "DISABLE"){
          item.status = "停用"
        }
        if(item.featureSource === "SYSTEM"){
          item.featureSource = "系统自有"
        }else if(item.featureSource === "FEATURE_HUB"){
          item.featureSource = "特征平台"
        }else if(item.featureSource === "MAGIC"){
          item.featureSource = "魔方标签"
        }
        tableData.push(item)
      })
      this.blacklist = tableData
    })

  }
  //编辑
  private update(row) {
    this.editTitle = "编辑特征";
    this.editModel = {
      ...this.editModel,
      ...row,
    }
    this.dialog.editFlag = true;
    this.editId = row.id;
    const promise = {
      id:this.editId
    }
    this.customerPortraitService.queryPortrait(promise).subscribe((res = {}) => {
      // this.editModel = res.data
      this.editModel = { ...this.editModel, ...res.data}
    })
  }
  //查看
  private view(row) {
    // this.reset();
    this.editTitle = "查看特征";
    this.editModel = {
      ...row,
    }
    this.dialog.editFlag = true;
    this.editId = row.id;
  }
  private dialogeditFlag(){
    this.dialog.editFlag = false;
    this.reset()
  }
  private reset() {
    const form: any = this.$refs['tel-form'];
    form.resetFields();
  }
  private featureTypeList() {
    this.customerPortraitService.queryFeatureTypeList().subscribe(res => {
      res.data.forEach(item => {
        this.featureTypes = [...this.featureTypes, item]
      })
    })
  }
}
</script>
<style lang="less">

</style>
