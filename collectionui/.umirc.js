const path = require('path');
const { modifyConfig } = require('./src/.qiankunsdk/building-config');
import { defineConfig } from '@umijs/max';
import pkg from './package.json';
import { routes } from './src/routes';
import { theme } from './src/theme';

const proxyEnv = 'sit';
const {
  UI_RUNTIME_ENV = proxyEnv,
  NODE_ENV,
  TRACE_SWITCH = true,
  PRODUCT_VERSION = '00000',
} = process.env;
const UI_NAME = pkg.name;
const isDev = NODE_ENV === 'development';
const APP_VERSION = pkg.version || '0.0.0';
const BUILD_VERSION = `${APP_VERSION}_${PRODUCT_VERSION}`;
const publicPath = isDev ? '/' : `/${UI_NAME}/${BUILD_VERSION}/`;
const outputPath = `dist/${BUILD_VERSION}/`;
const faviconUrl = isDev ? `/favicon.ico` : `${publicPath}favicon.ico`;

process.env.PUBLIC_PATH = publicPath;

// let headScripts = [];
// const buildVersionCode = `window.buildVersion_${UI_NAME} = '${BUILD_VERSION}'`;
// headScripts.push({
//   content: buildVersionCode,
//   charset: 'utf-8',
// });

// if (TRACE_SWITCH) {
//   const tracesdkUrl = `/staticui/tracesdk/tracesdk.umd.cjs`;
//   const tracesdkCode = `const TraceSdk = window.$$TraceSdk;
//       if (TraceSdk) {
//         const ins = new TraceSdk("${UI_NAME}", 'italent', true, true);
//         console.log('tracesdkVersion===>', TraceSdk.version);
//         ins.init();
//       }`;
//   headScripts.push({
//     src: tracesdkUrl,
//   });
//   headScripts.push({
//     content: tracesdkCode,
//     charset: 'utf-8',
//   });
// }

// headScripts.push({
//   src: '/staticui/omenus/antd-plus-umd-amis-antd@4.js',
// });

const originConfig = {
  // headScripts,
  outputPath,
  publicPath,
  title: 'O系统',
  favicons: [faviconUrl],
  styles: ['/staticui/omenus/antd-plus-umd-amis-antd@4.css'],
  proxy: {
    '/midwareopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/registryopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/collectionui-sub': {
      target: `http://localhost:8000/`,
      changeOrigin: true,
      pathRewrite: {
        '/collectionui-sub/0.0.1_00000': '',
        '/collectionui-sub': '',
      },
    },
    '/collectionui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
      pathRewrite: { '^/collectionui': '/mainui' },
    },
    '/mainui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/infraopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/idaasui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/idaasui-sub': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/idaasopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/campaignopr': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/staticui': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
    '/collectionmeasure': {
      target: `http://moka.dmz.${proxyEnv}.caijj.net/`,
      changeOrigin: true,
    },
  },
  define: {
    UI_RUNTIME_ENV: UI_RUNTIME_ENV,
    CONTEXT_PATH: '/',
    UI_NAME: UI_NAME,
    NODE_ENV: NODE_ENV || 'production',
  },
  antd: false,
  dva: {},
  access: {},
  model: {},
  history: {
    type: 'hash',
  },
  hash: true,
  initialState: {},
  request: {},
  theme,
  routes,
  locale: {
    default: 'zh-CN',
    antd: false,
    title: false,
    baseNavigator: true,
    baseSeparator: '-',
  },
  npmClient: 'npm',
  plugins: ['@shuhejs/umi-plugin-sentry'],
  sentry: {
    dsn: 'http://f695367a397547beab91b862b9425127@sentry.api.lattebank.com/67',
  },
  esbuildMinifyIIFE: true,
};

export default defineConfig(modifyConfig(originConfig, {}));
