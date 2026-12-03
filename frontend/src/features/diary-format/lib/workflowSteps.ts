/** ワークフロー手順 ID */
export type WorkflowStepId =
  | "survey"
  | "select"
  | "dryRun"
  | "backup"
  | "apply"
  | "resSurvey";

/** 手順の表示定義 */
export type WorkflowStepDefinition = {
  id: WorkflowStepId;
  number: number;
  title: string;
};

/** 手順一覧 */
export const WORKFLOW_STEPS: WorkflowStepDefinition[] = [
  { id: "survey", number: 1, title: "判別" },
  { id: "select", number: 2, title: "対象選択" },
  { id: "dryRun", number: 3, title: "予定確認" },
  { id: "backup", number: 4, title: "バックアップ" },
  { id: "apply", number: 5, title: "適用" },
  { id: "resSurvey", number: 6, title: "再判別" },
];

/**
 * 手順 ID から定義を返す。
 */
export function findWorkflowStep(stepId: WorkflowStepId): WorkflowStepDefinition {
  let result: WorkflowStepDefinition;
  const found = WORKFLOW_STEPS.find((step) => step.id === stepId);

  /* 見つかったか */
  if (found === undefined) {
    // 無い場合

    // 先頭を返す
    result = WORKFLOW_STEPS[0];
  } else {
    // ある場合

    // その手順
    result = found;
  }

  return result;
}

/**
 * 前後の手順 ID を返す。
 */
export function adjacentWorkflowStep(
  stepId: WorkflowStepId,
  direction: -1 | 1,
): WorkflowStepId | null {
  let result: WorkflowStepId | null;
  const index = WORKFLOW_STEPS.findIndex((step) => step.id === stepId);

  /* 見つからないか */
  if (index < 0) {
    // 見つからない場合

    // なし
    result = null;
    return result;
  }

  const nextIndex = index + direction;

  /* 範囲外か */
  if (nextIndex < 0 || nextIndex >= WORKFLOW_STEPS.length) {
    // 範囲外の場合

    // なし
    result = null;
  } else {
    // 範囲内の場合

    // 隣の手順
    result = WORKFLOW_STEPS[nextIndex].id;
  }

  return result;
}
