import Link from "next/link";

import styles from "./HomeMenu.module.css";

/**
 * トップ画面の機能メニュー。
 */
export function HomeMenu() {
  return (
    <nav className={styles.nav} aria-label="機能メニュー">
      <ul className={styles.list}>
        <li>
          <Link className={styles.link} href="/diary/format/">
            日記フォーマット揃え
          </Link>
          <p className={styles.description}>
            タイプ判別と、最新フォーマットへの揃えを手順どおりに実行します。
          </p>
        </li>
      </ul>
    </nav>
  );
}
