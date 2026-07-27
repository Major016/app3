<template>
  <!-- 人员管理管理-人员变动规则配置-页面 -->
   <section class="page person-managment-rule-config">
        <!-- 条件区域  -->
        <data-form class="page own-person" :model="model" @onSearch="refreshData" @handleResetForm="handleResetForm" :page="pageService" ref="model">
            <template slot="inputs">
                <el-form-item label="规则名称：" prop="ruleName">
                    <el-input v-model.trim="model.ruleName" clearable></el-input>
                </el-form-item>
                <el-form-item label="调整类型：" prop="ruleConfigType">
                     <el-select v-model="model.ruleConfigType" size="small" clearable filterable>
                        <el-option v-for="(item,index) in TYPECONFIG" :key="index" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="状态：" prop="status">
                     <el-select v-model="model.status" size="small" clearable filterable>
                        <el-option v-for="(item,index) in STATUSCONFIG" :key="index" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="分类摘要1：" prop="bpmSecondCategory">
                    <el-select v-model="model.bpmSecondCategory" size="small" clearable filterable>
                        <el-option v-for="item in [...allListData.classifyOne,...allListData.classifySched]" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="分类摘要2：" prop="bpmThirdCategory">
                    <el-select v-model="model.bpmThirdCategory" size="small" clearable filterable>
                        <el-option v-for="item in allListData.classifyTwo" :key="item.code" :label="item.name" :value="item.code">
                        </el-option>
                    </el-select>
                </el-form-item>
            </template>
        </data-form>
        <!-- 表格区域  -->
        <data-box 
            :data="allListData.listData" 
            rowKey="id"
            @onPageChange="refreshData" 
            :page="pageService" 
            :selectionList.sync="selectionList"
            hiddenIndex
            >
            <template slot="buttons">
                <el-button @click="handleDialog(null,'ADD')" v-auth="1700601">新增</el-button>
                <el-button @click="handleBatchEdit" :disabled="selectionList.length === 0" v-auth="1700602">批量停用</el-button>
            </template>
            <template slot="columns">
                <el-table-column prop="ruleName" label="规则名称" show-overflow-tooltip></el-table-column>
                <el-table-column prop="ruleConfigType" label="调整类型" show-overflow-tooltip>
                    <template slot-scope="{ row }">
                        {{row.ruleConfigType === 'PERSON' ? '人员信息调整' : '排班信息调整'}}
                    </template>
                </el-table-column>
                <el-table-column prop="bpmSecondCategory" label="分类摘要1" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="bpmThirdCategory" label="分类摘要2" show-overflow-tooltip>
                </el-table-column>
                <el-table-column prop="replaceConfigStatus" label="开放替补配置" show-overflow-tooltip>
                    <template slot-scope="{ row }">
                        {{row.replaceConfigStatus === 'OPEN' ? '是' : '否'}}
                    </template>
                </el-table-column>
                <el-table-column prop="ruleDescription" label="规则说明" show-overflow-tooltip></el-table-column>
                <el-table-column prop="status" label="状态" show-overflow-tooltip>
                    <template slot-scope="{ row }">
                        {{row.status === 'OPEN' ? '启用' : '停用'}}
                    </template>
                </el-table-column>
                <el-table-column prop="bpmCode" label="审批流" show-overflow-tooltip :formatter="(row) => BPMCODECONFIGOBJ[row.bpmCode]">
                </el-table-column>
                <el-table-column prop="updatedBy" label="操作人" show-overflow-tooltip></el-table-column>
                <el-table-column :formatter="(row) => $filter.dateTimeFormat(row.updatedAt)" label="更新时间" prop="updatedAt" show-overflow-tooltip></el-table-column>
                <el-table-column label="操作" fixed="right">
                    <template slot-scope="{ row }">
                        <el-button type="text" size="small" @click="handleDialog(row,'VIEW')" v-auth="1700603">查看</el-button>
                        <el-button type="text" size="small" @click="handleDialog(row,'EDIT')" v-auth="1700604">编辑</el-button>
                        <el-popconfirm class="el-popconfirm" :title="handleMsgRender(row)" @confirm="handleDialog(row,'COPY')">
                            <template>
                                <el-button slot="reference" type="text" size="small" v-auth="1700605">复制</el-button>
                            </template>
                        </el-popconfirm>
                    </template>
                </el-table-column>
            </template>
        </data-box>

        <!-- 新增/编辑/复制/查看  -->
         <el-dialog
            :title="handleTitleRender(dialogInfo.isType)"
            :center="true"
            :visible.sync="dialogInfo.isVisible"
            width="1200px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
            @open="$nextTick(() => $refs['modify-dialog-config'].refresh())"
            :destroy-on-close="true"

        >
            <modify-dialog-config 
                ref="modify-dialog-config"
                :isType="dialogInfo.isType" 
                :selectRow="dialogInfo.selectRow" 
                @refreshData="refreshData" 
                @close="dialogInfo.isVisible = false"
                :allListData="allListData"
                :copySelectRow="dialogInfo.copySelectRow"
            >
            </modify-dialog-config>
        </el-dialog>
    </section>
</template>

<script lang="ts">
import Vue from 'vue';
import Component from 'vue-class-component';
import { Dependencies,Layout } from '~/core/decorator';
import { TYPECONFIG,STATUSCONFIG, BPMCODECONFIGOBJ } from './constant';
import { PageService } from "~/utils/page.service";
import ModifyDialogConfig from './components/modify-dialog-config.vue';
import { PersonService } from '~/services/person-service/person-management.service';
import { Watch } from "vue-property-decorator";
import clonedeep from 'lodash.clonedeep';

@Layout('workspace')
@Component({
  components: {
    ModifyDialogConfig,
  },
})
export default class PersonManageMentRuleConfig extends Vue {
    @Dependencies(PersonService)
    private PersonService: PersonService;
    @Dependencies(PageService)
    private pageService: PageService;

    // 固定枚举
    private TYPECONFIG: any = TYPECONFIG; //类型枚举
    private STATUSCONFIG: any = STATUSCONFIG; //状态枚举
    private BPMCODECONFIGOBJ: any = BPMCODECONFIGOBJ; //审批流枚举

    

    private selectionList: any = []; //批量数据

    private allListData: any = {
        classifyOne:[], //分类1
        classifyTwo:[], //分类2
        moduleData:[], //模块数据
        personData:[], //人员数据
        listData:[], //表格数据
        classifySched:[],
    }

    
    //弹框信息
    private dialogInfo: any = {//弹框信息
        isVisible: false,
        isType:'',
        selectRow: null,
        copySelectRow: null,
    };


    private model: any = {
        ruleName: "",
        ruleConfigType: "",
        status: "OPEN",
        bpmSecondCategory: "",
        bpmThirdCategory: "",
    };

    private created() {
        this.refreshData();
        this.initData();
    }

    private initData() {
        this.PersonService
        .constantQuery({parentParamCode:'personMgrSum', paramStatus: 1})
        .subscribe((res) => {
           if (Array.isArray(res)) {
                const resData = JSON.stringify(res)
                .replace(/"paramName":/g, '"name":')
                .replace(/"paramCode":/g, '"code":')
                this.allListData.classifyOne = JSON.parse(resData);
            }
        });
        this.PersonService
        .constantQuery({parentParamCode:'schedMgrSum', paramStatus: 1})
        .subscribe((res) => {
           if (Array.isArray(res)) {
                const resData = JSON.stringify(res)
                .replace(/"paramName":/g, '"name":')
                .replace(/"paramCode":/g, '"code":')
                this.allListData.classifySched = JSON.parse(resData);
            }
        });
        this.PersonService
        .constantQuery({parentParamCode:'personnelType', paramStatus: 1})
        .subscribe((res) => {
           if (Array.isArray(res)) {
                const resData = JSON.stringify(res)
                .replace(/"paramName":/g, '"name":')
                .replace(/"paramCode":/g, '"code":')
                this.allListData.personData = JSON.parse(resData);
            }
        });
        this.PersonService
        .constantQuery({parentParamCode:'module', paramStatus: 1})
        .subscribe((res) => {
           if (Array.isArray(res)) {
                const resData = JSON.stringify(res)
                .replace(/"paramName":/g, '"name":')
                .replace(/"paramCode":/g, '"code":')
                this.allListData.moduleData = JSON.parse(resData);
            }
        });

    }

    private refreshData() {
        this.selectionList = [];
        this.PersonService
        .query(
            this.model,
            this.pageService,
        ).subscribe((res) => {
            if (Array.isArray(res)) {
              this.allListData.listData = res;
            }
        });
    }

    private handleResetForm() {
        this.refreshData();
    }

    private handleMsgRender = (value) => `是否复制${value?.ruleName}规则?`;
    private handleTitleRender = (type) => {
        switch(type) {
            case 'ADD':
            return '新增规则';
            case 'EDIT':
            return '编辑规则';
            case 'VIEW':
            return '查看规则';
            case 'COPY':
            return '复制规则';
        }
    }
    private handleBatchEdit(row) {
        this.$confirm("是否将选中数据批量停用", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
        }).then(() => {
        const ruleConfiglist = this.selectionList.map(v => v.id);
        this.PersonService.batchStop({ruleConfiglist}).subscribe(res => {
            if(!res) {
                this.$message.success('操作成功!');
                this.refreshData();
                this.selectionList = [];
            }
            
        })
        }).catch(() => {
            return false;
        })
    }

    @Watch("model.bpmSecondCategory") 
    private change(val) {
        this.model.bpmThirdCategory = '';
        this.allListData.classifyTwo = [];
        const res = [...this.allListData.classifyOne,...this.allListData.classifySched].find(item => item.code === val);
        if(res) {
            this.PersonService
            .constantQuery({ parentParamCode: res.code, paramStatus: 1 })
            .subscribe((res) => {
                if (Array.isArray(res)) {
                    const resData = JSON.stringify(res)
                    .replace(/"paramName":/g, '"name":')
                    .replace(/"paramCode":/g, '"code":')
                    this.allListData.classifyTwo = JSON.parse(resData);
                }
            });
        }
    }

    private handleDialog(row,type) {
        switch(type) {
            case 'ADD':
                this.dialogInfo.selectRow = null;
                this.dialogInfo.isVisible = true;
                this.dialogInfo.isType = type
                break;
            case 'VIEW':
                this.dialogInfo.selectRow = row;
                this.dialogInfo.copySelectRow = clonedeep(row);
                this.dialogInfo.isVisible = true;
                this.dialogInfo.isType = type
                break;
            case 'EDIT':
                this.dialogInfo.selectRow = row;
                this.dialogInfo.copySelectRow = clonedeep(row);
                this.dialogInfo.isVisible = true;
                this.dialogInfo.isType = type;
                break;
            case 'COPY':
                this.dialogInfo.selectRow = row;
                this.dialogInfo.copySelectRow = clonedeep(row);
                this.dialogInfo.isVisible = true;
                this.dialogInfo.isType = type;
                break;
        }
        return '';
    }
}
</script>

<style lang="less">
.el-popconfirm {
    padding: 0 4px;
}
</style>
