import type { NextConfig } from "next";

const isDev = process.env.NODE_ENV === "development";

/** 開発時に /api/** を転送する Spring Boot の URL */
const backendUrl = process.env.BACKEND_URL ?? "http://localhost:8080";

// rewrites と output: "export" は同時に使えないため、開発時と本番ビルド時で切り替える
const nextConfig: NextConfig = isDev
  ? {
      // Excel 全件走査が 30 秒を超えるため、既定の rewrite プロキシ切断を延長する
      experimental: {
        proxyTimeout: 300_000,
      },
      async rewrites() {
        return [
          {
            source: "/api/:path*",
            destination: `${backendUrl}/api/:path*`,
          },
        ];
      },
    }
  : {
      output: "export",
      trailingSlash: true,
      images: { unoptimized: true },
    };

export default nextConfig;
