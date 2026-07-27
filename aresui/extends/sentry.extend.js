const path = require('path');
const { sentryWebpackPlugin } = require('@sentry/webpack-plugin');
const pkg = require('../package.json');
const __DEV__ = process.env.NODE_ENV === 'development'

const enabled = process.env.SENTRY_ENABLED === 'true' &&
  (process.env.NODE_ENV !== 'development' && process.env.UI_RUNTIME_ENV !== 'dev');
const sourceMapEnabled = process.env.SENTRY_SOURCE_MAP_ENABLED === 'true' &&
    (process.env.NODE_ENV !== 'development' && process.env.UI_RUNTIME_ENV !== 'dev');
const commitVersion =
  process.env.SENTRY_BUILD_VERSION || process.env.productVersion || '';
const release = `${pkg.name}_${pkg.version}_${commitVersion}`;

const pushSentryPlugin = () => {
  const dsn = 'https://c75355daa1ca4620b598dc68a1b3ce81@sentry.api.lattebank.com/17';
  const APP_VERSION = pkg.version || '0.0.0';
  const PRODUCT_VERSION = process.env.PRODUCT_VERSION || '0.0.0';
  const BUILD_VERSION = `${APP_VERSION}_${PRODUCT_VERSION}`;
  const publicPath = __DEV__ ? '/' : `/aresui/${BUILD_VERSION}/`;

  const plugins = [];
  if (sourceMapEnabled) {
    const plugin = sentryWebpackPlugin({
      authToken: process.env.SENTRY_API_KEY,
      org: process.env.SENTRY_ORGANIZATION || 'shuhe',
      project: pkg.name,
      url: (new URL(process.env.SENTRY_BASE_SENTRY_URL || dsn)).origin,
      sourcemaps: {
        filesToDeleteAfterUpload: '**/*.map'
      },
      release: {
        name: release,
        // 配置 uploadLegacySourcemaps 字段是为了解决如下问题：https://github.com/getsentry/sentry-javascript-bundler-plugins/issues/289
        uploadLegacySourcemaps: {
          paths: ['dist'],
          urlPrefix: '~/aresui/'
        }
      },
      errorHandler: (err) => {
        console.error(`\n【Sentry error】调用 @sentry/webpack-plugin 上传 Sentry sourcemaps 出错，错误信息：${err}\n`);
      }
    });

    plugins.push(
      plugin
    );
  }
  return plugins;
}

const addProcessEnv = (config) => {
  if (enabled) {
    config.plugin('define').tap(args => {
      args[0]['process.env'].VUE_APP_UI_RUNTIME_ENV = JSON.stringify(process.env.UI_RUNTIME_ENV)
      args[0]['process.env'].VUE_APP_SENTRY_SOURCEMAP_VERSION_ENV = JSON.stringify(release)
      args[0]['process.env'].VUE_APP_SENTRY_ENABLED = JSON.stringify(process.env.SENTRY_ENABLED)
      return args
    });
  }
}

module.exports = {
  pushSentryPlugin,
  addProcessEnv
}
