import { Config } from '@stencil/core';

export const config: Config = {
  namespace: 'leave-flow-ui',
  outputTargets: [
    {
      type: 'dist',
      esmLoaderPath: '../loader',
    },
    {
      // Tree-shakable custom elements, consumed by the React app through a bundler (Vite)
      type: 'dist-custom-elements',
      customElementsExportBehavior: 'single-export-module',
      externalRuntime: false,
      generateTypeDeclarations: true,
    },
    {
      type: 'docs-readme',
    },
  ],
  testing: {
    browserHeadless: 'shell',
  },
};
