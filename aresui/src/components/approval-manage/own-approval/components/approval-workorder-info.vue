<template>
    <section class="workorder-apply">
        <el-form :model="model" ref="model" :rules="rules" label-width="105px" label-position="left" align="left">

            <el-row>
                <el-form-item label="审批结果：" prop="auditResult"  :required="true">
                    <el-radio-group v-model="model.auditResult" @change="changeResult" :disabled="disable">
                        <el-radio label="PASS">通过</el-radio>
                        <el-radio label="REJECT">拒绝</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-row>

            <el-row>
                <!-- :prop="auditRemark" -->
                <el-form-item
                    label="审批意见："
                    :required="model.auditResult === 'REJECT'"
                    >
                    <el-input
                        type="textarea"
                        v-model="model.auditRemark"
                        maxlength="200"
                        show-word-limit
                        :disabled="disable"
                    ></el-input>
                </el-form-item>

            </el-row>

        </el-form>
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Emit, Prop, Watch } from "vue-property-decorator";

@Component({
  components: {
  }
})

export default class WorkorderForm extends Vue {

    @Prop({ type: Boolean, default: false })
    private disable
    @Prop({ type: String, default: '' })
    private position
    /**
     * 被选中的工单信息
     */
    @Prop({ type: Object })
    private row;
    @Prop({ type: String, default: '' })
    private status;

    private model: any = {
        auditResult: 'PASS',
        auditRemark: null
    }
    private rules: any = {
        auditResult: { required: true, message: "请选择审批意见" },
        auditRemark: { required: this.model.auditResult === 'REJECT', message: "请输入审批意见" }
    };

    @Watch("row", { immediate: true })
    private init(val) {
        if (this.position === 'ownApproval' && this.status !== 'ONLY_READ') return;
        if(val) {
            this.model = {
                auditResult: val.auditStatus,
                auditRemark: val.auditRemark
            };
        }
    }
    private changeResult() {

    }
    private checkRule() {
        const form: any = this.$refs.model;
        if (!form) return false;
        if (this.model.auditResult === 'REJECT' && !this.model.auditRemark) {
            this.$message.error('请输入审批意见！')
            return false
        }
        let res = false
        form.validate(valid => {
            if (valid) res = this.model
        })
        // return null
        return res
    }

}

</script>
<style lang="less" scoped>
.workorder-apply {
    padding-left: 105px;
}



</style>
