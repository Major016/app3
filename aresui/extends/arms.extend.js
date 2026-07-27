/*
 * @Author: xudandan xudandan@lattebank.com
 * @Date: 2026-02-26 15:42:47
 * @LastEditors: xudandan xudandan@lattebank.com
 * @LastEditTime: 2026-03-04 17:14:18
 * @FilePath: /aresui/extends/arms.extend.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
const { RumWebpackPlugin } = require('@arms/rum-webpack-plugin');

// 导出工厂函数，延迟读取 process.env，确保 vue.config.js 已完成环境变量赋值
const createArmsPlugins = () => {
  const {
    ARMS_ACCESS_KEY_ID,
    ARMS_ACCESS_KEY_SECRET,
    VUE_APP_BUILD_VERSION
  } = process.env;

  return [
    new RumWebpackPlugin({
      pid: "ewawjsgsdv@4388477a792e5f1",
      accessKeyId: ARMS_ACCESS_KEY_ID,
      accessKeySecret: ARMS_ACCESS_KEY_SECRET,
      version: VUE_APP_BUILD_VERSION,
      region: "cn-hangzhou",
      clearSourceMap: true,
      debug: true,
      prefix: 'ARMS LOG:'
    })
  ];
};

module.exports = createArmsPlugins;
