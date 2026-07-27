import Vue from 'vue'
import { Message } from 'element-ui'

export default {
  install() {
    Vue.prototype.$message = Message;
  }
}
