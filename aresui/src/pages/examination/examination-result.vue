<template>
  <!--考试结果页-->
  <section class="examination-result-page fullScreen">
    <div class="examination-header">
      <div>60:00</div>
      <div>{{ paperTitle }}</div>
      <div>
        <span> {{ getPassOrFailText() }}</span>
      </div>
    </div>
    <div class="examination-content">
      <el-form
        ref="examForm"
        label-width="0"
        class="question-form"
        :model="examForm"
      >
        <div
          class="question-item"
          v-for="(question, index) in questions"
          :key="question.quNo"
        >
          <div
            class="question-title"
            :class="{
              'question-title-single': question.questionType === 'SINGLE',
              'question-title-multi': question.questionType === 'MULTIPLE',
            }"
          >
            <i
              class="el-icon-close icon-style"
              v-if="question.isCorrect == 'N'"
            ></i>
            <span v-else> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span>
            {{ index + 1 }}、【{{
              getQuestionTypeText(question.questionType)
            }}题】
            {{ question.title }}
            {{ question.costScore ? "（" + question.costScore + "分）" : "" }}
          </div>

          <el-form-item v-if="question.questionType === 'SINGLE'">
            <el-radio-group v-model="examForm.answers[index]">
              <el-radio
                v-for="option in question.opts"
                :key="option.optNo"
                :label="option.optCaption"
                class="option-item"
              >
                {{ option.optCaption }}.{{ option.optContent }}
              </el-radio>
            </el-radio-group>
            <div class="answer-text">
              正确答案：{{
                question.correctOptCaptions &&
                question.correctOptCaptions.join("、")
              }}
            </div>
            <div class="analysis-text">解析：</div>
            <div class="analysis-content">{{ question.analysis || "" }}</div>
          </el-form-item>

          <el-form-item v-if="question.questionType === 'MULTIPLE'">
            <el-checkbox-group v-model="examForm.answers[index]">
              <el-checkbox
                v-for="option in question.opts"
                :key="option.optNo"
                :label="option.optCaption"
                class="option-item"
              >
                {{ option.optCaption }}.{{ option.optContent }}
              </el-checkbox>
            </el-checkbox-group>
            <div class="answer-text">
              正确答案：{{
                question.correctOptCaptions &&
                question.correctOptCaptions.join("、")
              }}
            </div>
            <div class="analysis-text">解析：</div>
            <div class="analysis-content">{{ question.analysis || "" }}</div>
          </el-form-item>
          <el-divider v-if="index < questions.length - 1"></el-divider>
        </div>
      </el-form>
    </div>
    <div class="footer-button">
      <el-button class="bgf" @click="cancel">取消</el-button>
      <el-button v-if="result !== 'PASS'" @click="reExam">再次考试</el-button>
    </div>
  </section>
</template>

<script lang="ts">
import Vue from "vue";
import Component from "vue-class-component";
import { Dependencies } from "~/core/decorator";
import { LoginService } from "~/services/management-service/login.service";

@Component({
  components: {},
})
export default class Examination extends Vue {
  @Dependencies(LoginService) private loginService: LoginService;

  private earnedScore = 0;
  private result = "";
  private paperTitle = "";
  private type = ""; //考试类型  试类型:TEMP-临时小考、STANDARD-正式考试
  private questions: any[] = [];

  // 考试表单数据
  private examForm: any = {
    answers: [] as Array<string | string[]>, // 直接存储答案值
  };

  private getAnswerProp(index: number) {
    return `answers.${index}`;
  }

  private created() {
    const examUserObjStr = sessionStorage.getItem("examUserObj");
    if (examUserObjStr) {
      const { examToken } = JSON.parse(examUserObjStr);
      const examNoSession = sessionStorage.getItem("examNo");
      this.loginService
        .getExam({ examToken, examNo: examNoSession })
        .subscribe((res) => {
          if (typeof res === "number") {
            return;
          }
          const { paperTitle, earnedScore, questions, type, result } =
            res?.data;
          this.questions = questions || [];
          this.paperTitle = paperTitle;
          this.type = type;
          this.result = result;
          this.earnedScore = earnedScore;

          // 初始化答案数组
          this.examForm.answers = this.questions?.map(
            (q) =>
              q?.questionType === "SINGLE"
                ? q?.answerOptCaptions?.[0] || ""// 单选题答案为字符串
                : [...(q?.answerOptCaptions || [])] // 多选题答案为数组
          );
        });
    }
  }

  private getQuestionTypeText(type: string) {
    return type === "SINGLE" ? "单选" : "多选";
  }

  private getPassOrFailText() {
    const passStr = `${this?.result === "PASS" ? "通过" : "未通过"}`;
    if (this?.type === "TEMP") {
      return passStr;
    }
    return `得分：${this.earnedScore}分 ${passStr}`;
  }

  private cancel() {
    this.$router.push(`/login`);
  }

  private reExam() {
    sessionStorage.removeItem("examNo");
    this.$router.push(`/examination`);
  }
}
</script>
<style lang="less" scoped>
.examination-result-page {
  background: #f7f8f9;
  display: flex;
  flex-direction: column;
  height: 100vh; // 确保全屏高度
  .examination-header {
    flex-shrink: 0; // 禁止收缩
    background: #fff;
    display: flex;
    justify-content: space-between; // 左中右分布
    align-items: center; // 垂直居中
    width: 100%;
    padding: 10px 20px;
    box-sizing: border-box;
    margin-bottom: 10px;

    > div {
      &:first-child {
        text-align: left; // 左对齐
        flex: 1; // 可分配空间
        color: red;
      }

      &:nth-child(2) {
        flex: 3; // 中间最大
        text-align: center; // 居中
        font-size: 1.2em; // 强调效果
        font-size: 16px;
        font-weight: 600;
      }

      &:last-child {
        text-align: right; // 右对齐
        flex: 1; // 可分配空间
        color: red;
      }
    }
  }
  .examination-content {
    // min-height: 500px; // 设置最小高度
    // max-height: calc(100vh - 120px); // 设置最大高度（视口高度减去头部高度）
    flex: 1;
    overflow-y: auto; // 垂直滚动条
    min-height: 0; // 修复flex滚动问题
    padding: 20px; // 内边距
    background: #fff; // 背景色
    border-radius: 4px; // 可选圆角

    // 美化滚动条（可选）
    &::-webkit-scrollbar {
      width: 6px;
    }
    &::-webkit-scrollbar-thumb {
      background-color: #c1c1c1;
      border-radius: 3px;
    }

    .question-form {
      .question-item {
        .el-form-item {
          margin-bottom: 0;
        }
        .el-checkbox-group {
          line-height: 30px;
        }
        .answer-text {
          margin-top: 10px;
        }
        .analysis-text {
          white-space: pre-wrap;
        }

        .answer-text,
        .analysis-text {
          font-weight: 500;
          line-height: 30px;
          margin-left: 60px;
        }
        .analysis-content {
          font-weight: 500;
          line-height: 30px;
          margin-left: 92px;
          white-space: pre-wrap;
        }
      }
      .el-divider {
        margin: 12px 0;
      }

      // 单选按钮样式
      .el-radio-group {
        display: flex;
        flex-direction: column;
        gap: 12px; // 选项间距
        margin-left: 34px;

        .el-radio {
          margin-right: 0 !important; // 清除默认边距
          /deep/ .el-radio__label {
            font-size: 15px;
          }
        }
      }

      // 多选按钮样式
      .el-checkbox-group {
        display: flex;
        flex-direction: column;
        gap: 0px; // 选项间距
        margin-left: 34px;

        .el-checkbox {
          margin-right: 0 !important; // 清除默认边距
          /deep/ .el-checkbox__label {
            font-size: 15px;
          }
        }
      }

      // 题目样式
      .question-title {
        font-size: 16px;
        font-weight: bold;
        color: #333;
      }
      .question-title-single {
        margin-bottom: 16px;
      }
      .question-title-multi {
        margin-bottom: 10px;
      }
    }
  }
  .footer-button {
    text-align: center;
    margin-top: 20px;
    padding: 15px 0;
    background: #fff;
    flex-shrink: 0; // 禁止收缩
    position: sticky;
    bottom: 0;
    z-index: 10;
  }
  .icon-style {
    color: red;
    font-size: 17px;
    font-weight: 900;
  }
}
</style>
