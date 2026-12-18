"use client";

import Link from "next/link";
import { useMemo, useRef, useState } from "react";

import { postDiaryFormatAlign } from "../../api/postDiaryFormatAlign";
import { useDiaryTypes } from "../../hooks/useDiaryTypes";
import { chunkPaths } from "../../lib/chunkPaths";
import { isDiffType, listDiffFiles } from "../../lib/compareToBaseline";
import { findFileHint, formatFileHint } from "../../lib/formatFileHint";
import {
  adjacentWorkflowStep,
  WORKFLOW_STEPS,
  type WorkflowStepId,
} from "../../lib/workflowSteps";
import type { DiaryFormatAlignFileResult } from "../../model/diaryFormatAlign";
import { DiaryTypeSurvey } from "../DiaryTypeSurvey";
import { FileHintPopup } from "../FileHintPopup";

import styles from "./DiaryFormatWorkflow.module.css";

const CHUNK_SIZE = 1;

/**
 * 判別とフォーマット揃えの手順ワークフロー画面。
 */
export function DiaryFormatWorkflow() {
  const { data, error, loading, runSurvey } = useDiaryTypes();
  const [stepId, setStepId] = useState<WorkflowStepId>("survey");
  const [useCache, setUseCache] = useState<boolean>(true);
  const [selectedPaths, setSelectedPaths] = useState<string[]>([]);
  const [dryRunResults, setDryRunResults] = useState<DiaryFormatAlignFileResult[]>([]);
  const [applyResults, setApplyResults] = useState<DiaryFormatAlignFileResult[]>([]);
  const [backupPath, setBackupPath] = useState<string | null>(null);
  const [backupDone, setBackupDone] = useState<boolean>(false);
  const [busy, setBusy] = useState<boolean>(false);
  const [progressDone, setProgressDone] = useState<number>(0);
  const [progressTotal, setProgressTotal] = useState<number>(0);
  const [currentPath, setCurrentPath] = useState<string>("");
  const [actionError, setActionError] = useState<string | null>(null);
  const abortRef = useRef<boolean>(false);

  const baselineTypeId = data?.baseline?.typeId ?? null;
  const diffTypes = useMemo(() => {
    let result: NonNullable<typeof data>["types"];

    /* データが無いか */
    if (data === null) {
      // 無い場合

      // 空
      result = [];
      return result;
    }

    result = data.types.filter((type) => isDiffType(type, baselineTypeId));
    return result;
  }, [baselineTypeId, data]);

  const selectedSet = useMemo(() => new Set(selectedPaths), [selectedPaths]);

  /**
   * 進捗表示を初期化する。
   */
  const resetProgress = () => {
    setProgressDone(0);
    setProgressTotal(0);
    setCurrentPath("");
  };

  /**
   * 選択・バックアップ・結果・進捗など手順横断の状態を初期化する。
   */
  const resetWorkflowExtras = () => {
    setSelectedPaths([]);
    setDryRunResults([]);
    setApplyResults([]);
    setBackupPath(null);
    setBackupDone(false);
    resetProgress();
    setActionError(null);
  };

  /**
   * 手順1へ戻し、横断状態をクリアする。
   */
  const returnToSurvey = () => {
    resetWorkflowExtras();
    setStepId("survey");
  };

  /**
   * 判別を実行する。
   */
  const handleSurvey = async (refresh: boolean) => {
    setActionError(null);
    await runSurvey(refresh);

    /* 再判別手順か */
    if (stepId === "resSurvey") {
      // 再判別の場合

      // 差分が変わるため選択を捨てる
      setSelectedPaths([]);
    }
  };

  /**
   * タイプ配下の全ファイルを選択／解除する。
   */
  const toggleTypeFiles = (paths: string[], checked: boolean) => {
    setSelectedPaths((current) => {
      let result: string[];
      const next = new Set(current);

      /* 選択するか */
      if (checked) {
        // する場合

        // 追加する
        for (const path of paths) {
          next.add(path);
        }
      } else {
        // しない場合

        // 外す
        for (const path of paths) {
          next.delete(path);
        }
      }

      result = Array.from(next);
      return result;
    });
  };

  /**
   * 1 ファイルの選択を切り替える。
   */
  const toggleFile = (path: string, checked: boolean) => {
    setSelectedPaths((current) => {
      let result: string[];

      /* 選択するか */
      if (checked) {
        // する場合

        // 無ければ追加
        result = current.includes(path) ? current : [...current, path];
      } else {
        // しない場合

        // 除外
        result = current.filter((item) => item !== path);
      }

      return result;
    });
  };

  /**
   * 差分ファイルを全選択する。
   */
  const selectAllDiffFiles = () => {
    const allPaths = diffTypes.flatMap((type) => listDiffFiles(type, baselineTypeId));
    setSelectedPaths(allPaths);
  };

  /**
   * 選択をクリアする。
   */
  const clearSelection = () => {
    setSelectedPaths([]);
  };

  /**
   * dry-run または適用をチャンク実行する。
   */
  const runAlignChunks = async (dryRun: boolean, backup: boolean) => {
    let result: DiaryFormatAlignFileResult[];
    abortRef.current = false;
    setBusy(true);
    setActionError(null);
    setProgressDone(0);
    setProgressTotal(selectedPaths.length);
    setCurrentPath("");

    const collected: DiaryFormatAlignFileResult[] = [];
    const chunks = chunkPaths(selectedPaths, CHUNK_SIZE);
    let firstChunk = true;

    try {
      for (const chunk of chunks) {
        /* 中断されたか */
        if (abortRef.current) {
          // された場合

          // 打ち切る
          break;
        }

        setCurrentPath(chunk[0] ?? "");
        const response = await postDiaryFormatAlign({
          dryRun,
          backup: backup && firstChunk,
          paths: chunk,
          typeIds: [],
        });
        firstChunk = false;

        /* バックアップパスがあるか */
        if (response.backupPath !== null) {
          // ある場合

          // 保持する
          setBackupPath(response.backupPath);
          setBackupDone(true);
        }

        collected.push(...response.results);
        setProgressDone(collected.length);

        /* dry-run か */
        if (dryRun) {
          // の場合

          // dry-run 結果を更新
          setDryRunResults([...collected]);
        } else {
          // 適用の場合

          // 適用結果を更新
          setApplyResults([...collected]);
        }
      }

      result = collected;
    } catch (caught: unknown) {
      const message = caught instanceof Error ? caught.message : String(caught);
      setActionError(message);
      result = collected;
    } finally {
      setBusy(false);
      setCurrentPath("");
    }

    return result;
  };

  /**
   * 前の手順へ戻る。
   */
  const goBack = () => {
    const previous = adjacentWorkflowStep(stepId, -1);

    /* 前があるか */
    if (previous !== null) {
      // ある場合

      // 進捗の持ち越しを防ぐ
      resetProgress();
      setStepId(previous);
    }
  };

  /**
   * 次の手順へ進む。
   */
  const goNext = () => {
    const next = adjacentWorkflowStep(stepId, 1);

    /* 次があるか */
    if (next !== null) {
      // ある場合

      // 進捗の持ち越しを防ぐ
      resetProgress();

      /* 適用手順へ入るか */
      if (next === "apply") {
        // 入る場合

        // 前回の適用結果を捨てて未実行にする
        setApplyResults([]);
      }

      setStepId(next);
    }
  };

  const progressPercent =
    progressTotal === 0 ? 0 : Math.round((progressDone / progressTotal) * 100);
  const currentStepNumber =
    WORKFLOW_STEPS.find((item) => item.id === stepId)?.number ?? 1;

  return (
    <section>
      <Link className={styles.backLink} href="/">
        ← トップへ
      </Link>
      <h1>日記フォーマット揃え</h1>

      <ol className={styles.steps}>
        {WORKFLOW_STEPS.map((step) => {
          const current = step.id === stepId;
          const done = step.number < currentStepNumber;
          const className = current
            ? `${styles.stepItem} ${styles.stepCurrent}`
            : done
              ? `${styles.stepItem} ${styles.stepDone}`
              : styles.stepItem;

          return (
            <li key={step.id} className={className}>
              <span className={styles.stepNumber} aria-hidden="true">
                {done ? "✓" : String(step.number)}
              </span>
              <span className={styles.stepTitle}>{step.title}</span>
            </li>
          );
        })}
      </ol>

      {actionError !== null ? <p className={styles.warn}>{actionError}</p> : null}

      {stepId === "survey" ? (
        <div className={styles.panel}>
          <div className={styles.actions}>
            <label className={styles.cacheOption}>
              <input
                type="checkbox"
                checked={useCache}
                disabled={loading || busy}
                onChange={(event) => {
                  setUseCache(event.target.checked);
                }}
              />
              キャッシュを使う
            </label>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={loading || busy}
              onClick={() => {
                void handleSurvey(!useCache);
              }}
            >
              判別する
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={data === null || loading || busy}
              onClick={goNext}
            >
              次へ（対象選択）
            </button>
          </div>
          {data !== null ? (
            <p className={styles.cacheBadgeRow}>
              <span
                className={
                  data.fromCache ? styles.cacheBadgeCached : styles.cacheBadgeFresh
                }
              >
                {data.fromCache ? "キャッシュ返却" : "再走査済み"}
              </span>
            </p>
          ) : null}
          {loading ? (
            <p className={styles.status}>
              読み込み中...（Excel が多い場合は初回に1分程度かかることがあります）
            </p>
          ) : null}
          {error !== null ? <p className={styles.warn}>{error}</p> : null}
          {data !== null ? <DiaryTypeSurvey data={data} /> : null}
        </div>
      ) : null}

      {stepId === "select" ? (
        <div className={styles.panel}>
          <p className={styles.status}>
            差があるタイプ／ファイルを選びます。選択中: {String(selectedPaths.length)} 件
          </p>
          <p className={styles.status}>ファイル名にカーソルを置くと確認シートが出ます</p>
          <div className={styles.selectAllRow}>
            <button type="button" className={styles.button} onClick={selectAllDiffFiles}>
              差分を全選択
            </button>
            <button type="button" className={styles.button} onClick={clearSelection}>
              選択解除
            </button>
          </div>
          {diffTypes.map((type) => {
            const filePaths = listDiffFiles(type, baselineTypeId);
            const typeChecked = filePaths.every((path) => selectedSet.has(path));

            return (
              <div key={type.id} className={styles.typeBlock}>
                <h2 className={styles.typeTitle}>
                  <label>
                    <input
                      type="checkbox"
                      checked={typeChecked && filePaths.length > 0}
                      onChange={(event) => {
                        toggleTypeFiles(filePaths, event.target.checked);
                      }}
                    />{" "}
                    {type.id}（{String(filePaths.length)} ファイル）
                  </label>
                </h2>
                <ul className={styles.fileList}>
                  {filePaths.map((path) => {
                    const hint = findFileHint(type.fileHints, path);
                    const hintText = hint === null ? null : formatFileHint(hint);

                    return (
                      <li key={path} className={styles.fileItem}>
                        <label>
                          <input
                            type="checkbox"
                            checked={selectedSet.has(path)}
                            onChange={(event) => {
                              toggleFile(path, event.target.checked);
                            }}
                          />{" "}
                          <FileHintPopup path={path} hintText={hintText} />
                        </label>
                      </li>
                    );
                  })}
                </ul>
              </div>
            );
          })}
          <div className={styles.actions}>
            <button type="button" className={styles.button} onClick={goBack}>
              戻る
            </button>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={selectedPaths.length === 0}
              onClick={goNext}
            >
              次へ（予定確認）
            </button>
          </div>
        </div>
      ) : null}

      {stepId === "dryRun" ? (
        <div className={styles.panel}>
          <p className={styles.status}>選択 {String(selectedPaths.length)} 件の変更予定を確認します。</p>
          <div className={styles.actions}>
            <button type="button" className={styles.button} disabled={busy} onClick={goBack}>
              戻る
            </button>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={busy || selectedPaths.length === 0}
              onClick={() => {
                void runAlignChunks(true, false);
              }}
            >
              予定を確認（dry-run）
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={busy}
              onClick={() => {
                abortRef.current = true;
              }}
            >
              中断
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={busy || dryRunResults.length === 0}
              onClick={goNext}
            >
              次へ（バックアップ）
            </button>
          </div>
          {busy ? (
            <div className={styles.progress}>
              <p className={styles.progressLabel}>
                予定確認の進行: {String(progressDone)} / {String(progressTotal)}
                {currentPath !== "" ? `（${currentPath}）` : ""}
              </p>
              <div className={styles.progressBar}>
                <div className={styles.progressFill} style={{ width: `${String(progressPercent)}%` }} />
              </div>
            </div>
          ) : null}
          {dryRunResults.length > 0 ? (
            <ul className={styles.logList}>
              {dryRunResults.map((item) => (
                <li key={`dry-${item.path}`}>
                  [{item.status}] {item.path}: {item.message}
                </li>
              ))}
            </ul>
          ) : null}
        </div>
      ) : null}

      {stepId === "backup" ? (
        <div className={styles.panel}>
          <p className={styles.status}>
            適用前にルート一式のバックアップが必須です。サーバ側でコピーを作成します。
          </p>
          {backupPath !== null ? (
            <p className={styles.status}>バックアップ先: {backupPath}</p>
          ) : null}
          <div className={styles.actions}>
            <button type="button" className={styles.button} disabled={busy} onClick={goBack}>
              戻る
            </button>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={busy}
              onClick={() => {
                void (async () => {
                  setBusy(true);
                  setActionError(null);

                  try {
                    const response = await postDiaryFormatAlign({
                      dryRun: true,
                      backup: true,
                      paths: [],
                      typeIds: [],
                    });

                    /* バックアップパスがあるか */
                    if (response.backupPath !== null) {
                      // ある場合

                      // 完了にする
                      setBackupPath(response.backupPath);
                      setBackupDone(true);
                    } else {
                      // 無い場合

                      // エラー
                      setActionError("バックアップパスが返りませんでした");
                    }
                  } catch (caught: unknown) {
                    const message = caught instanceof Error ? caught.message : String(caught);
                    setActionError(message);
                  } finally {
                    setBusy(false);
                  }
                })();
              }}
            >
              バックアップを実行
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={!backupDone || busy}
              onClick={goNext}
            >
              次へ（適用）
            </button>
          </div>
        </div>
      ) : null}

      {stepId === "apply" ? (
        <div className={styles.panel}>
          <p className={styles.status}>
            選択 {String(selectedPaths.length)} 件を原本へ適用します。破壊的操作です。
          </p>
          <div className={styles.actions}>
            <button type="button" className={styles.button} disabled={busy} onClick={goBack}>
              戻る
            </button>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={busy || !backupDone || selectedPaths.length === 0}
              onClick={() => {
                void runAlignChunks(false, false);
              }}
            >
              適用する
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={busy}
              onClick={() => {
                abortRef.current = true;
              }}
            >
              中断
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={busy || applyResults.length === 0}
              onClick={goNext}
            >
              次へ（再判別）
            </button>
          </div>
          {busy || (applyResults.length > 0 && progressTotal > 0) ? (
            <div className={styles.progress}>
              <p className={styles.progressLabel}>
                適用の進行: {String(progressDone)} / {String(progressTotal)}
                {currentPath !== "" ? `（${currentPath}）` : ""}
              </p>
              <div className={styles.progressBar}>
                <div className={styles.progressFill} style={{ width: `${String(progressPercent)}%` }} />
              </div>
            </div>
          ) : null}
          {applyResults.length > 0 ? (
            <ul className={styles.logList}>
              {applyResults.map((item) => (
                <li key={`apply-${item.path}`}>
                  [{item.status}] {item.path}: {item.message}
                </li>
              ))}
            </ul>
          ) : null}
        </div>
      ) : null}

      {stepId === "resSurvey" ? (
        <div className={styles.panel}>
          <div className={styles.actions}>
            <button type="button" className={styles.button} disabled={loading || busy} onClick={goBack}>
              戻る
            </button>
            <button
              type="button"
              className={`${styles.button} ${styles.buttonPrimary}`}
              disabled={loading || busy}
              onClick={() => {
                void handleSurvey(true);
              }}
            >
              再判別する
            </button>
            <button
              type="button"
              className={styles.button}
              disabled={loading || busy}
              onClick={returnToSurvey}
            >
              手順1へ戻る
            </button>
          </div>
          {data !== null ? (
            <p className={styles.cacheBadgeRow}>
              <span
                className={
                  data.fromCache ? styles.cacheBadgeCached : styles.cacheBadgeFresh
                }
              >
                {data.fromCache ? "キャッシュ返却" : "再走査済み"}
              </span>
            </p>
          ) : null}
          {loading ? <p className={styles.status}>再判別中...</p> : null}
          {error !== null ? <p className={styles.warn}>{error}</p> : null}
          {data !== null ? <DiaryTypeSurvey data={data} /> : null}
        </div>
      ) : null}
    </section>
  );
}
