"use client";

import styles from "./FileHintPopup.module.css";

type FileHintPopupProps = {
  path: string;
  hintText: string | null;
};

/**
 * ファイル名に確認位置のポップを付ける。
 */
export function FileHintPopup(props: FileHintPopupProps) {
  const { path, hintText } = props;

  /* 確認文言があるか */
  if (hintText === null || hintText === "") {
    // 無い場合

    // パスだけ出す
    return <span>{path}</span>;
  }

  return (
    <span className={styles.wrap} tabIndex={0}>
      <span className={styles.path}>{path}</span>
      <span className={styles.popup} role="tooltip">
        {hintText}
      </span>
    </span>
  );
}
