<template>
    <section class="contact-list">
        <el-table
            ref="multipleTable"
            :data="tableData"
            tooltip-effect="dark"
            style="width: 100%"
            row-key="id"
            @selection-change="handleSelectionChange">
                <el-table-column
                    type="selection"
                    :selectable="selectableFun"
                    width="55">
                </el-table-column>
                <el-table-column
                    label="客户号"
                    prop="caseNumber"
                    width="120">
                </el-table-column>
                <el-table-column
                    prop="customerName"
                    label="客户姓名"
                    width="120">
                </el-table-column>
                <el-table-column
                    prop="contactRelation"
                    label="关系"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="contValue"
                    label="电话号码"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="pauseType"
                    label="停催类型"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="pauseDueDate"
                    label="停催到期日"
                    show-overflow-tooltip>
                </el-table-column>
        </el-table>
        <div class="button-group">
            <el-button class="cancelButton" plain @click="emitCancelSelectUser">取消</el-button>
            <el-button @click="selectUsers">确认</el-button>
        </div>
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Auth, Layout, Dependencies } from '~/core/decorator';
import { Emit, Prop, Watch } from "vue-property-decorator";
import { CaseWorkorderPageService } from '~/services/domain-service/case-workorder-page.service' ;

@Component({
  components: {
  }
})

export default class IntroTitle extends Vue {
    @Dependencies(CaseWorkorderPageService)
    private caseWorkorderPageService: CaseWorkorderPageService;
    
    @Prop({ type: String, default: '' })
    private bpmNo;

    @Prop({ type: Object, default: null })
    private row;

    @Prop({ type: Array, default: null })
    private stopMobileArr;
    

    private tableData = []
    private multipleSelection = []

    @Emit("selectUsers") private emitSelectUsers() {
        // 未被勾选直接返回
        if (this.multipleSelection.length === 0) return false
        
        const params = {
            bpmNo: this.bpmNo,
            // uid: this.row.uid,
            // stopType: this.row.stopType,
            stopMobileContId: null,
            stopMobileContId2: null,
            stopMobileContId3: null,
            stopMobileContId4: null,
            stopMobileContId5: null,
        }
        
        let  selectionIndex= 0
        for (let i = 0; i < 5; i++) {
            const indexSelectItem: any = this.multipleSelection[selectionIndex]
            if (!this.stopMobileArr[i] && indexSelectItem) {
                params['stopMobileContId' + (i > 0 ? i + 1 : '')] = indexSelectItem.id
                selectionIndex ++ 
            }
        }
        let returnArr: any = null
        returnArr = this.multipleSelection
        this.caseWorkorderPageService
            .editWorkOrder(params)
            .subscribe(data => {
                returnArr = this.multipleSelection
                this.multipleSelection = []
            });
        return returnArr
    }
    

    @Emit("emitCancelSelectUser") private emitCancelSelectUser() {
        
    }

    private selectUsers () {
        if (this.multipleSelection.length + this.stopMobileArr.length > 5) {
            this.$message.error('停催号码数量最多为5条！')
            return false
        } 
        this.emitSelectUsers()
    }

    private init () {
        this.caseWorkorderPageService
            .queryContactPerson({bpmNo: this.bpmNo})
            .subscribe(data => {
                if (data) {
                    this.tableData = data
                } 
            });
    }

    private handleSelectionChange (val) {
        this.multipleSelection = val
    }

    private selectableFun(row, index) {
        return !row.exist
    }

    

    private mounted() {
        this.init()
    }
}

</script>
<style lang="less" scoped>
.button-group {
    padding: 30px 0;
    text-align: center;
}
.cancelButton {
    background: #fff !important;
    color: black !important;
}
</style>