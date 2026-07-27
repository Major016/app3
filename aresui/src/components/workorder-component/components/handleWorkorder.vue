<template>
    <section class="workorder-form">
        <el-form :model="model" ref="model" :rules="rules" label-width="105px" label-position="left" align="left">
            <template v-if="data.row.orderType !== 'COMPLAINT_APPEASEMENT'">
                <el-row>
                    <el-form-item label="沟通结果：" prop="contactResult" :required="true">
                        <el-radio-group v-model="model.contactResult">
                            <el-radio label="联系到客户">联系到客户</el-radio>
                            <el-radio label="未联系上">未联系上</el-radio>
                            <el-radio label="咨询">咨询</el-radio>
                        </el-radio-group>
                    </el-form-item>
                </el-row>

                <el-row>
                    <el-form-item label="联络号码：" prop="contactPhone" :required="true">
                        <el-input v-model="model.contactPhone"></el-input>
                    </el-form-item>
                </el-row>
            </template>
            <template v-else>
                <el-row>
                 <el-col :span="8">
                    <el-form-item label="沟通结果：" prop="contactResult" :required="true">
                        <el-select clearable placeholder="请选择" v-model="model.contactResult">
                            <el-option v-for="item in taskResultOption" :key="item.value" :label="item.label" :value="item.value">
                            </el-option>
                        </el-select>
                    </el-form-item>
                 </el-col>
                  <el-col :span="16">
                    <el-form-item prop="handleType" v-if="data.status === 'handle'">
                        <el-checkbox v-model="model.handleType">回复申请</el-checkbox>
                    </el-form-item>
                 </el-col>
                </el-row>
            </template>

            <el-row>
                <el-form-item label="备注：" prop="remark" :rules="{ required: model.contactResult === '安抚失败' || model.contactResult === '咨询', message: '请输入备注' }">
                    <el-input type="textarea" v-model="model.remark" show-word-limit :maxlength="data.row.orderType === 'COMPLAINT_APPEASEMENT' ? 500 : 200"></el-input>
                </el-form-item>
            </el-row>

        </el-form>
    </section>
</template>

<script lang="ts">
import Vue from 'vue'
import Component from "vue-class-component";
import { Emit, Prop } from "vue-property-decorator";

@Component({
  components: {
  }
})

export default class WorkorderForm extends Vue {
  
    @Prop({type: Object, default: {}}) private data;

    private model: any = {
        handleType: false,
        contactResult: null,
        contactPhone: null,
        remark: '',
    }

    private taskResultOption = [
        {
            label:"联系到客户",
            value:"联系到客户"
        },
        {
            label:"未联系上",
            value:"未联系上"
        },
        {
            label:"咨询",
            value:"咨询"
        },
        {
            label:"已停催",
            value:"已停催"
        },
        {
            label:"敏感信息已备注",
            value:"敏感信息已备注"
        },
        {
            label:"安抚成功",
            value:"安抚成功"
        },
        {
            label:"安抚失败",
            value:"安抚失败"
        }
    ]


    private rules: any = {
        contactResult: { required: true, message: "请选择沟通结果" },
        contactPhone: [
            { required: true, message: "请输入联络号码" },
            { pattern:  /^.{0,20}$/,
              message: "请输入20个字以内的内容！",
              trigger: "change",
            }]
    };

    private checkFrom () {
        const form: any = this.$refs.model;
        if (!form) return false;
        let res: any = false
        form.validate(valid => {
            if (valid) res = { ...this.model, handleType: this.model.handleType ? 'REPLY_APPLY' : 'HANDLE_ORDER' }
        })
        return res
    }


}

</script>
<style lang="less" scoped>
.workorder-form {
    padding-left: 100px;
}


</style>