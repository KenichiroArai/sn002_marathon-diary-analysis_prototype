Option Explicit

' 各日シートの「連番」列の 2 行目以降へ =COUNTIF(カテゴリ$2:カテゴリ行,カテゴリ行) を設定する。
' 列はヘッダ名（連番・カテゴリ）で解決する。
' 数式があるセルは上書きしない。値が数値または空のセルは COUNTIF 式で上書きする（文字列など他の値は変更しない）。
' 変更があったブックだけ保存する（SVN の無用な差分を避ける）。

Public Sub FillSequenceCountif()
    Dim rootPath As String
    Dim fso As Object
    Dim processed As Long
    Dim skipped As Long
    Dim failed As Long

    rootPath = PickFolderPath("D:\SVN\日常作業\trunk\記録\マラソン日記")
    If Len(Trim$(rootPath)) = 0 Then Exit Sub

    Set fso = CreateObject("Scripting.FileSystemObject")
    If Not fso.FolderExists(rootPath) Then
        MsgBox "フォルダが見つかりません: " & rootPath, vbExclamation
        Exit Sub
    End If

    processed = 0
    skipped = 0
    failed = 0

    Application.ScreenUpdating = False
    Application.DisplayAlerts = False
    Application.EnableEvents = False

    On Error GoTo CleanFail
    Call ProcessFolder(fso, fso.GetFolder(rootPath), processed, skipped, failed)
    GoTo CleanExit

CleanFail:
    MsgBox "エラー: " & Err.Description, vbCritical

CleanExit:
    Application.EnableEvents = True
    Application.DisplayAlerts = True
    Application.ScreenUpdating = True
    MsgBox "完了" & vbCrLf & _
           "対象フォルダ: " & rootPath & vbCrLf & _
           "処理: " & processed & " 件" & vbCrLf & _
           "スキップ: " & skipped & " 件" & vbCrLf & _
           "失敗: " & failed & " 件", vbInformation
End Sub

Private Function PickFolderPath(ByVal defaultPath As String) As String
    Dim dlg As FileDialog
    Dim typed As String

    On Error Resume Next
    ' msoFileDialogFolderPicker = 4
    Set dlg = Application.FileDialog(4)
    On Error GoTo 0

    If Not dlg Is Nothing Then
        dlg.Title = "連番に COUNTIF を設定するフォルダを選択"
        dlg.AllowMultiSelect = False
        If Len(Dir$(defaultPath, vbDirectory)) > 0 Then
            dlg.InitialFileName = defaultPath
        End If
        If dlg.Show = -1 Then
            PickFolderPath = dlg.SelectedItems(1)
            Exit Function
        End If
        ' キャンセル時は手動入力へ
    End If

    typed = InputBox("処理するフォルダのパスを入力してください", _
                     "連番COUNTIF設定", _
                     defaultPath)
    PickFolderPath = Trim$(typed)
End Function

Private Sub ProcessFolder(ByVal fso As Object, ByVal folder As Object, _
                          ByRef processed As Long, ByRef skipped As Long, ByRef failed As Long)
    Dim fileItem As Object
    Dim subFolder As Object
    Dim ext As String
    Dim wb As Workbook
    Dim errNum As Long
    Dim errDesc As String
    Dim changedCells As Long

    ' ★ このフォルダ直下のファイルを処理
    For Each fileItem In folder.Files
        ext = LCase$(fso.GetExtensionName(fileItem.Name))
        If Left$(fileItem.Name, 2) = "~$" Then
            ' 一時ファイルは無視
        ElseIf ext = "xlsx" Or ext = "xlsm" Or ext = "xls" Then
            If LCase$(fileItem.Name) = "管理.xlsx" Then
                skipped = skipped + 1
            ElseIf IsSelfWorkbookPath(fso, fileItem.Path) Then
                ' マクロ実行中の自身のブックは対象外
                skipped = skipped + 1
            Else
                Set wb = Nothing
                On Error Resume Next
                Set wb = Workbooks.Open(fileName:=fileItem.Path, UpdateLinks:=0, ReadOnly:=False, _
                                        IgnoreReadOnlyRecommended:=True)
                errNum = Err.Number
                errDesc = Err.Description
                On Error GoTo 0

                If errNum <> 0 Or wb Is Nothing Then
                    failed = failed + 1
                    Debug.Print "Open失敗: " & fileItem.Path & " / " & errDesc
                Else
                    changedCells = 0
                    On Error Resume Next
                    changedCells = FillWorkbookSequence(wb)
                    errNum = Err.Number
                    errDesc = Err.Description
                    If errNum <> 0 Then
                        wb.Close SaveChanges:=False
                        failed = failed + 1
                        Debug.Print "設定失敗: " & fileItem.Path & " / " & errDesc
                        On Error GoTo 0
                    ElseIf changedCells = 0 Then
                        ' 変更なし（SVN に差分を出さないよう保存せず閉じる）
                        wb.Close SaveChanges:=False
                        On Error GoTo 0
                        skipped = skipped + 1
                    Else
                        wb.Close SaveChanges:=True
                        errNum = Err.Number
                        On Error GoTo 0
                        If errNum <> 0 Then
                            failed = failed + 1
                            Debug.Print "Close失敗: " & fileItem.Path
                        Else
                            processed = processed + 1
                        End If
                    End If
                End If
                Set wb = Nothing
            End If
        End If
    Next fileItem

    ' サブフォルダも再帰処理
    For Each subFolder In folder.subFolders
        Call ProcessFolder(fso, subFolder, processed, skipped, failed)
    Next subFolder
End Sub

' マクロ実行中の自身のブックか（パス比較。未保存時は False）
Private Function IsSelfWorkbookPath(ByVal fso As Object, ByVal filePath As String) As Boolean
    Dim selfPath As String

    IsSelfWorkbookPath = False
    On Error Resume Next
    selfPath = ThisWorkbook.FullName
    On Error GoTo 0

    If Len(Trim$(selfPath)) = 0 Then Exit Function
    If InStr(selfPath, "\") = 0 And InStr(selfPath, "/") = 0 Then Exit Function

    IsSelfWorkbookPath = (StrComp(fso.GetAbsolutePathName(filePath), _
                                  fso.GetAbsolutePathName(selfPath), _
                                  vbTextCompare) = 0)
End Function

' ブック内の全ワークシートを処理し、変更したセル数を返す
Private Function FillWorkbookSequence(ByVal wb As Workbook) As Long
    Dim ws As Worksheet
    Dim count As Long

    count = 0
    For Each ws In wb.Worksheets
        count = count + FillSheetSequence(ws)
    Next ws
    FillWorkbookSequence = count
End Function

' 連番・カテゴリのヘッダがあるシートのみ、連番列 2 行目以降の未設定セルへ COUNTIF 式を設定する。
' 数式があるセルは変更しない。値が数値または空のセルは上書きする。変更したセル数を返す。
Private Function FillSheetSequence(ByVal ws As Worksheet) As Long
    Dim sequenceCol As Long
    Dim categoryCol As Long
    Dim lastRow As Long
    Dim rowIndex As Long
    Dim categoryLetter As String
    Dim cell As Range
    Dim changed As Long

    FillSheetSequence = 0
    If ws.UsedRange.Cells.CountLarge = 0 Then Exit Function

    sequenceCol = FindHeaderColumn(ws, "連番")
    categoryCol = FindHeaderColumn(ws, "カテゴリ")
    If sequenceCol = 0 Or categoryCol = 0 Then Exit Function

    lastRow = ResolveLastRow(ws)
    If lastRow < 2 Then Exit Function

    categoryLetter = ColumnIndexToLetter(categoryCol)
    changed = 0

    For rowIndex = 2 To lastRow
        Set cell = ws.Cells(rowIndex, sequenceCol)
        If IsCellUnset(cell) Then
            cell.Formula = "=COUNTIF(" & categoryLetter & "$2:" & categoryLetter & rowIndex & _
                "," & categoryLetter & rowIndex & ")"
            changed = changed + 1
        End If
    Next rowIndex

    FillSheetSequence = changed
End Function

' セルへ COUNTIF を設定してよいか。
' 数式がある場合は False（上書きしない）。数式がなく、値が空または数値の場合は True。
' 文字列・日付・エラー値などその他の値は False（上書きしない）。
Private Function IsCellUnset(ByVal cell As Range) As Boolean
    Dim cellVal As Variant

    IsCellUnset = False
    If cell.HasFormula Then Exit Function

    cellVal = cell.Value
    If IsError(cellVal) Then Exit Function
    If IsNull(cellVal) Then Exit Function

    Select Case VarType(cellVal)
        Case vbEmpty
            IsCellUnset = True
        Case vbDouble, vbSingle, vbInteger, vbLong, vbCurrency, vbDecimal
            ' 数値は上書き対象
            IsCellUnset = True
        Case vbString
            ' 空文字のみ未設定として扱う
            If Len(cellVal) = 0 Then IsCellUnset = True
    End Select
End Function

' 最終行: A 列（番号）の最終行と UsedRange 最終行の大きい方
Private Function ResolveLastRow(ByVal ws As Worksheet) As Long
    Dim lastRowA As Long
    Dim lastRowUsed As Long

    lastRowA = ws.Cells(ws.Rows.Count, 1).End(xlUp).Row
    With ws.UsedRange
        lastRowUsed = .Row + .Rows.Count - 1
    End With

    If lastRowA > lastRowUsed Then
        ResolveLastRow = lastRowA
    Else
        ResolveLastRow = lastRowUsed
    End If
End Function

' 1 行目から指定ラベルの列番号を返す（無ければ 0）
Private Function FindHeaderColumn(ByVal ws As Worksheet, ByVal expectedLabel As String) As Long
    Dim lastCol As Long
    Dim colIndex As Long
    Dim cell As Range

    FindHeaderColumn = 0
    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    If lastCol < 1 Then Exit Function

    For colIndex = 1 To lastCol
        Set cell = ws.Cells(1, colIndex)
        If Not cell.HasFormula Then
            If Not IsError(cell.Value) Then
                If Trim$(CStr(cell.Value)) = expectedLabel Then
                    FindHeaderColumn = colIndex
                    Exit Function
                End If
            End If
        End If
    Next colIndex
End Function

Private Function ColumnIndexToLetter(ByVal colIndex As Long) As String
    Dim dividend As Long
    Dim modulo As Long
    Dim result As String

    dividend = colIndex
    result = ""
    Do While dividend > 0
        modulo = (dividend - 1) Mod 26
        result = Chr$(65 + modulo) & result
        dividend = (dividend - modulo) \ 26
    Loop
    ColumnIndexToLetter = result
End Function
