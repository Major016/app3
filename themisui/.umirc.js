const path = require('path');
import { defineConfig } from '@umijs/max';
import pkg from './package.json';
import { routes } from './src/routes';
import { theme } from './src/theme';

const proxyEnv = 'dev';
const {
  UI_RUNTIME_ENV = proxyEnv,
  NODE_ENV,
  TRACE_SWITCH = true,
  PRODUCT_VERSION = '00000',
  SENTRY_ENABLED = true,
  ARMS_ENABLED = true,
} = process.env;
const UI_NAME = pkg.name;
const isDev = NODE_ENV === 'development';
const APP_VERSION = pkg.version || '0.0.0';
const BUILD_VERSION = `${APP_VERSION}_${PRODUCT_VERSION}`;
const publicPath = isDev ? '/' : `/${UI_NAME}/${BUILD_VERSION}/`;
const outputPath = `dist/${BUILD_VERSION}/`;
const faviconUrl = isDev ? `/favicon.ico` : `${publicPath}favicon.ico`;
const CONTEXT_PATH = isDev ? '/themis/' : '/themisui/themis/';

process.env.PUBLIC_PATH = publicPath;

let headScripts = [];
const buildVersionCode = `window.buildVersion_${UI_NAME} = '${BUILD_VERSION}'`;
headScripts.push({
  content: buildVersionCode,
  charset: 'utf-8',
});
const CONTEXT_PATH_CODE = `window.CONTEXT_PATH = '${CONTEXT_PATH}'`;
headScripts.push({
  content: CONTEXT_PATH_CODE,
  charset: 'utf-8',
});

if (TRACE_SWITCH) {
  const tracesdkUrl = `/staticui/tracesdk/tracesdk.umd.cjs`;
  const tracesdkCode = `const TraceSdk = window.$$TraceSdk;
      if (TraceSdk) {
        const ins = new TraceSdk("${UI_NAME}", 'ares', true, true);
        console.log('tracesdkVersion===>', TraceSdk.version);
        ins.init();
      }`;
  headScripts.push({
    src: tracesdkUrl,
  });
  headScripts.push({
    content: tracesdkCode,
    charset: 'utf-8',
  });
}

export default defineConfig({
  outputPath,
  publicPath,
  headScripts,
  base: `/${UI_NAME}/`,
  title: 'Themis管理系统',
  favicons: [faviconUrl],
  proxy: {
    '/staticui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/themis/': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/themisui/`,
      // target: `http://192.168.1.110:8080/`,
      changeOrigin: true,
    },
  },
  define: {
    UI_RUNTIME_ENV,
    CONTEXT_PATH,
    UI_NAME,
    SENTRY_ENABLED,
    ARMS_ENABLED,
    NODE_ENV: NODE_ENV || 'production',
  },
  // antd: {},
  theme,
  dva: {},
  access: {},
  model: {},
  history: {
    type: 'browser',
  },
  hash: true,
  initialState: {},
  request: {},
  routes,
  locale: {
    default: 'zh-CN',
    antd: false,
    title: false,
    baseNavigator: true,
    baseSeparator: '-',
  },
  npmClient: 'npm',
  mfsu: false,
  plugins: [
    '@shuhejs/umi-plugin-keep-alive',
    '@shuhejs/umi-plugin-arms',
    '@shuhejs/umi-plugin-sentry',
  ],
  sentry: {
    dsn: 'http://5d70026984ca4044abdde5c8fd3f23b7@sentry.api.lattebank.com/56',
  },
  arms: {
    appName: 'themisui',
    pid: 'ewawjsgsdv@02a40a19513679c',
    endpoint:
      'https://proj-xtrace-9a46be5b10ec99cfb1b081d556acc879-cn-hangzhou.cn-hangzhou.log.aliyuncs.com/rum/web/v2?workspace=default-cms-1512969405742003-cn-hangzhou&service_id=ewawjsgsdv@6a9da2bc0d8f6a8948f9f',
    env: UI_RUNTIME_ENV || 'temp',
    filters: {
      exception: [
        /^(\[mobx-state-tree\] Cannot modify)(.)+(the object is protected and can only be modified by using an action\.)$/,
      ],
    },
    sessionConfig: {
      // 采样率（后续可从环境变量读取）
      sampleRate: 1,
      maxDuration: 86400000, // Session最大持续时间，24小时
      overtime: 3600000, // Session超时时间，1小时
      storage: 'localStorage', // Session存储方式localStorage
    },
  },
  esbuildMinifyIIFE: true,
});
