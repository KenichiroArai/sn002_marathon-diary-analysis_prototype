import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";
import nextTs from "eslint-config-next/typescript";

// 依存の向きは app -> features -> shared の一方向だけを許可する
const noAppImport = {
  group: ["@/app", "@/app/*"],
  message: "app/ はルーティング専用です。app/ 以外から import しないでください。",
};
const noFeaturesImport = {
  group: ["@/features", "@/features/*"],
  message: "shared/・config/ から features/ に依存しないでください。",
};
const noFeaturesInternalImport = {
  group: ["@/features/*/*"],
  message:
    "機能の内部を直接 import せず、features/<機能名>/index.ts を経由してください（同じ機能の中では相対パスを使います）。",
};

export default defineConfig([
  ...nextVitals,
  ...nextTs,
  {
    // 戻り値 result は先頭で let 宣言してから代入する（コーディングルール）。prefer-const と衝突するため無効化する
    rules: {
      "prefer-const": "off",
    },
  },
  {
    files: ["src/app/**/*.{ts,tsx}"],
    rules: {
      "no-restricted-imports": ["error", { patterns: [noFeaturesInternalImport] }],
    },
  },
  {
    files: ["src/features/**/*.{ts,tsx}"],
    rules: {
      "no-restricted-imports": ["error", { patterns: [noAppImport, noFeaturesInternalImport] }],
    },
  },
  {
    files: ["src/shared/**/*.{ts,tsx}", "src/config/**/*.{ts,tsx}"],
    rules: {
      "no-restricted-imports": ["error", { patterns: [noAppImport, noFeaturesImport] }],
    },
  },
  globalIgnores([".next/**", "out/**", "node/**", "next-env.d.ts"]),
]);
