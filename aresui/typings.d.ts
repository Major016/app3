declare const BenzAMRRecorder: () => any;

declare class TraceSdk {
  constructor(appId: string, appName: string, debug?: boolean, autoCapture?: boolean);
  init(): void;
  trace(data: { label?: string; [key: string]: any }): void;
  static version?: string;
}

declare interface Window {
  readonly rcrai: any;
  DYSDK: any;
  $$TraceSdk: TraceSdk;
  $logReport: (label: string, extraData?: Record<string, any>) => void;
}

declare var DYSDK: any;

declare module '@shuhejs/tracesdk' {
  export default TraceSdk;
}

declare module '*.png'
declare module '*.svg'
