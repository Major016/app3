import * as Sentry from "@sentry/vue";
import { Integrations } from "@sentry/tracing";

const enabled = process.env.VUE_APP_SENTRY_ENABLED === 'true' &&
  (process.env.NODE_ENV !== 'development' && process.env.VUE_APP_UI_RUNTIME_ENV !== 'dev');

/**
 * 自定义过滤逻辑
 * @param exception
 * @param hint
 * @returns
 */
const getNeedIgnore = (exception, hint) => {
  const stack = hint?.originalException?.stack || '';
  const frames = exception?.stacktrace?.frames || [];
  const firstFrameFilename = frames[0]?.filename || '';

  const NEED_IGNORE_PATH_LIST = ["aresui_rcrai"];
  const existStack = NEED_IGNORE_PATH_LIST.some(path => stack.includes(path));
  const existFrame = NEED_IGNORE_PATH_LIST.some(path => firstFrameFilename.includes(path));

  return existStack || existFrame;
}

const initSentry = (Vue, router) => {

  // console.log(`process.env.VUE_APP_UI_RUNTIME_ENV: ${process.env.VUE_APP_UI_RUNTIME_ENV}`)

  if (process.env.NODE_ENV === 'development' || process.env.VUE_APP_UI_RUNTIME_ENV === 'dev') {
    return;
  }

  Sentry.init({
    Vue,
    dsn: 'https://c75355daa1ca4620b598dc68a1b3ce81@sentry.api.lattebank.com/17',
    environment: process.env.VUE_APP_UI_RUNTIME_ENV || 'temp',
    enabled,
    release: process.env.VUE_APP_SENTRY_SOURCEMAP_VERSION_ENV,
    integrations: [
      new Integrations.BrowserTracing({
        routingInstrumentation: Sentry.vueRouterInstrumentation(router),
        tracingOrigins: ["localhost", /^\//],
      }),
    ],
    tracesSampleRate: Number(process.env.SENTRY_TRACES_SAMPLE_RATE || 1.0),
    ignoreErrors: ["Request failed", "Non-Error", "ResizeObserver loop", "ChunkLoadError"],
    beforeSend: (event, hint) => {
      const exceptionValues = event?.exception?.values || [];
      const exception = exceptionValues[0];

      if (getNeedIgnore(exception, hint)) {
        return null;
      }

      // 上报埋点
      const traceData = {
        eventType: '$exception',
        type: "jsException",
        timestamp: event.timestamp,
        eventId: event.event_id,
        errorType: exception?.type,
        errorMessage: exception?.value,
      };
      window.$logReport(JSON.stringify(traceData));
      return event;
    },
  });
}

export default initSentry;
