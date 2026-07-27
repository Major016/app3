const PredictiveOutboundCallStrategy = () =>
  import("~/pages/traffic-settings/predictive-outbound-call-strategy.vue");

const DuyanTelephoneTraffic = () =>
  import("~/pages/traffic-settings/duyan-telephone-traffic/index.vue");

const AiSupportStrategyConfig = () =>
  import("~/pages/traffic-settings/ai-support-strategy-config/index.vue");

const AiParameterConfigurationConfig = () =>
  import(
    "~/pages/traffic-settings/ai-parameter-configuration-config/index.vue"
  );

export default [
  {
    path: "/traffic-settings/ai-parameter-configuration-config",
    name: "ai-parameter-configuration-config",
    component: AiParameterConfigurationConfig
  },
  {
    path: "/traffic-settings/ai-support-strategy-config",
    name: "ai-support-strategy-config",
    component: AiSupportStrategyConfig
  },
  {
    path: "/traffic-settings/predictive-outbound",
    name: "predictive-outbound-call-strategy",
    component: PredictiveOutboundCallStrategy
  },
  {
    path: "/traffic-settings/duyan-telephone-traffic",
    name: "duyan-telephone-traffic",
    component: DuyanTelephoneTraffic
  },

];
