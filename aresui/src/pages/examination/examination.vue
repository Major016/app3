<template>
  <!-- 考试页 -->
  <section class="examination-page fullScreen">
    <div class="examination-header">
      <div>{{ timeStr }}</div>
      <div>{{ paperTitle }}</div>
      <div>
        <span> {{ getPassOrFailText() }}</span>
      </div>
    </div>
    <div class="examination-content">
      <el-form
        :model="examForm"
        ref="examForm"
        label-width="0"
        class="question-form"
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
            {{ index + 1 }}、【{{
              getQuestionTypeText(question.questionType)
            }}题】
            {{ question.title }}
            {{ question.costScore ? "（" + question.costScore + "分）" : "" }}
          </div>

          <el-form-item
            v-if="question.questionType === 'SINGLE'"
            :prop="'answers.' + index + '.value'"
          >
            <el-radio-group v-model="examForm.answers[index].value">
              <el-radio
                v-for="option in question.opts"
                :key="option.optNo"
                :label="question.quNo + '_' + option.optCaption"
                class="option-item"
              >
                {{ option.optCaption }}.{{ option.optContent }}
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item
            v-if="question.questionType === 'MULTIPLE'"
            :prop="'answers.' + index + '.value'"
          >
            <el-checkbox-group v-model="examForm.answers[index].value">
              <el-checkbox
                v-for="option in question.opts"
                :key="option.optNo"
                :label="question.quNo + '_' + option.optCaption"
                class="option-item"
              >
                {{ option.optCaption }}.{{ option.optContent }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-divider v-if="index < questions.length - 1"></el-divider>
        </div>
      </el-form>
    </div>
    <div class="footer-button">
      <div>
        <el-button class="bgf" @click="cancel">取消</el-button>
        <el-button v-if="questions.length > 0" @click="submitExamBefore"
          >提交</el-button
        >
      </div>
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

  private totalExamTime = 3600; // 考试总时长（秒）- 30分钟
  private remainingSeconds = 0;
  private timerInterval: any = null;
  private examStartTime: any = null;
  private timeStr = "";
  private passMark = 0;
  private type = ""; //考试类型  试类型:TEMP-临时小考、STANDARD-正式考试
  private paperTitle = "";
  private questions: any[] = [];

  // 考试表单数据
  private examForm: any = {
    answers: [] as Array<{ value: string }>, // 单选题答案
  };

  private created() {
    const examUserObjStr = sessionStorage.getItem("examUserObj");
    if (examUserObjStr) {
      const { examToken } = JSON.parse(examUserObjStr);
      const examNoSession = sessionStorage.getItem("examNo");
      if (examNoSession) {
        this.loginService
          .getExam({ examToken, examNo: examNoSession })
          .subscribe((res) => {
            if (typeof res === "number") {
              return;
            }
            const { paperTitle, passMark, questions, type } = res?.data;
            this.questions = questions || [];
            this.paperTitle = paperTitle;
            this.passMark = passMark;
            this.type = type;
            this.examForm.answers = this.questions.map((q) => ({
              value: q.questionType === "SINGLE" ? "" : [],
            }));
            this.initializeExamTimer();
          });
      } else {
        this.loginService.startExam({ examToken }).subscribe((res) => {
          if (typeof res === "number") {
            return;
          }

          const { examNo, paperTitle, passMark, questions, type } = res?.data;
          this.questions = questions || [];
          this.examForm.answers = this.questions.map((q) => ({
            value: q.questionType === "SINGLE" ? "" : [],
          }));
          this.type = type;
          this.paperTitle = paperTitle;
          this.passMark = passMark;
          sessionStorage.setItem("examNo", examNo);
          this.initializeExamTimer();
        });
      }
    }

    window.addEventListener("beforeunload", this.handleBeforeUnload);
  }

  private showFiveMinuteWarning() {
    this.$message({
      message: "考试还剩5分钟，请抓紧时间完成答题！",
      type: "warning",
      duration: 5000,
      showClose: true,
    });
  }

  private getQuestionTypeText(type: string) {
    return type === "SINGLE" ? "单选" : "多选";
  }

  private getPassOrFailText() {
    if (this.type === "TEMP") {
      return "所有问题答对即为合格！";
    }
    return `合格分：${this.passMark}分`;
  }

  private handleBeforeUnload(event) {
    if (window.performance && window.performance.navigation.type === 1) {
      //刷新
    } else {
      // 关闭浏览器时的操作
      sessionStorage.removeItem("examNo");
      this.clearTimer();
    }
  }

  private formattedTime() {
    // 直接计算分钟和秒
    const minutes = Math.floor(this.remainingSeconds / 60);
    const seconds = this.remainingSeconds % 60;
    this.timeStr = `${minutes.toString().padStart(2, "0")}:${seconds
      .toString()
      .padStart(2, "0")}`;
  }

  private initializeExamTimer() {
    // 从localStorage获取保存的计时器状态
    const savedTime = sessionStorage.getItem("examTimer");
    const startTime = sessionStorage.getItem("examStartTime");
    let elapsedSeconds = 0;
    if (savedTime && startTime) {
      // 如果存在保存的时间，计算从开始到现在经过的秒数
      const now = Math.floor(Date.now() / 1000);
      const storedStart = parseInt(startTime);
      elapsedSeconds = Math.min(now - storedStart, this.totalExamTime);
      // 如果考试已经超时，自动提交
      const hasAutoSubmit = sessionStorage.getItem(
        "ares-exam-has-auto-submitted"
      );
      if (elapsedSeconds >= this.totalExamTime && !hasAutoSubmit) {
        sessionStorage.setItem("ares-exam-has-auto-submitted", "true");
        this.submitExam(true);
        return;
      }
    } else {
      // 如果没有保存的时间，记录新的开始时间
      this.examStartTime = Math.floor(Date.now() / 1000);
      sessionStorage.setItem("examStartTime", this.examStartTime.toString());
    }
    // 设置剩余时间
    this.remainingSeconds = this.totalExamTime - elapsedSeconds;
    this.formattedTime();
    // 启动计时器
    this.startTimer();
  }

  private startTimer() {
    // 清除已有计时器
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
    }
    // 每秒更新计时器
    this.timerInterval = setInterval(() => {
      this.remainingSeconds--;
      // 检查剩余时间是否为5分钟（300秒）
      const hasPrompted = sessionStorage.getItem("ares-exam-has-prompted");
      if (this.remainingSeconds <= 300 && !hasPrompted) {
        this.showFiveMinuteWarning();
        sessionStorage.setItem("ares-exam-has-prompted", "true");
      }
      // 保存当前剩余时间到sessionStorage
      sessionStorage.setItem("examTimer", this.remainingSeconds.toString());
      this.formattedTime();
      // 考试时间结束
      const hasAutoSubmit = sessionStorage.getItem(
        "ares-exam-has-auto-submitted"
      );
      if (this.remainingSeconds <= 0 && !hasAutoSubmit) {
        clearInterval(this.timerInterval);
        if (!hasAutoSubmit) {
          sessionStorage.setItem("ares-exam-has-auto-submitted", "true");
          this.submitExam(true);
        }
      }
    }, 1000);
  }

  private cancel() {
    this.$confirm("是否放弃考试？", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        // 清除现有计时器
        this.clearTimer();
        this.$router.push(`/login`);
      })
      .catch(() => {});
  }

  private submitExam(isAuto) {
    if (isAuto) {
      this.$message({
        message: "时间到，将自动交卷！",
        type: "info",
        duration: 5000,
        showClose: true,
      });
    }
    const answerItems: any = [];
    this.examForm.answers?.forEach((answer) => {
      const { value } = answer;
      if (!value) return;
      if (Array.isArray(value)) {
        // 多选题
        let quNo = "";
        const answerOptCaptions: any = [];
        value?.forEach((item) => {
          const arr = item.split("_");
          quNo = arr[0];
          answerOptCaptions.push(arr[1]);
        });
        answerItems.push({
          quNo,
          answerOptCaptions,
        });
      } else if (value) {
        //单选题
        const arr = value.split("_");
        answerItems.push({
          quNo: arr[0],
          answerOptCaptions: [arr[1]],
        });
      }
    });
    if (answerItems.length === 0) {
      answerItems.push({
        quNo: "",
        answerOptCaptions: [],
      });
    }
    const examUserObjStr = sessionStorage.getItem("examUserObj");
    if (examUserObjStr) {
      const { examToken } = JSON.parse(examUserObjStr);
      const examNoSession = sessionStorage.getItem("examNo");
      this.loginService
        .submitExam({ examToken, examNo: examNoSession, answerItems })
        .subscribe((res) => {
          if (typeof res === "number") {
            return;
          }
          // 清除现有计时器
          this.clearTimer();
          this.$router.push(`/examination-result`);
        });
    }
  }

  private submitExamBefore() {
    this.$confirm("是否交卷？", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        this.submitExam(false);
      })
      .catch(() => {});
  }

  private clearTimer() {
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
      this.timerInterval = null;
    }
    sessionStorage.removeItem("examTimer");
    sessionStorage.removeItem("examStartTime");
    sessionStorage.removeItem("ares-exam-has-auto-submitted");
    sessionStorage.removeItem("ares-exam-has-prompted");
  }
}
</script>

<style lang="less" scoped>
.examination-page {
  background: #f7f8f9;
  display: flex;
  flex-direction: column;
  height: 100vh; // 确保全屏高度
  .examination-header {
    background: #fff;
    flex-shrink: 0; // 禁止收缩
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
    flex: 1; // 占据剩余空间
    overflow-y: auto; // 启用滚动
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
