Option Explicit

' フォーマット統一前の準備として、各シートの表示位置を A1 に揃える。
' ウィンドウ枠の固定がある場合はいったん解除し、A1 へスクロール／選択したあと元の固定位置へ戻す。

Public Sub FocusA1FolderExcels()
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
        dlg.Title = "A1 フォーカスするフォルダを選択"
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
                     "A1フォーカス", _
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
                    On Error Resume Next
                    Call FocusWorkbookToA1(wb)
                    errNum = Err.Number
                    errDesc = Err.Description
                    If errNum <> 0 Then
                        wb.Close SaveChanges:=False
                        failed = failed + 1
                        Debug.Print "Focus失敗: " & fileItem.Path & " / " & errDesc
                        On Error GoTo 0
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

' ブック内の全ワークシートを A1 フォーカスし、先頭シートをアクティブにする
Private Sub FocusWorkbookToA1(ByVal wb As Workbook)
    Dim ws As Worksheet
    Dim firstWs As Worksheet

    Set firstWs = Nothing
    For Each ws In wb.Worksheets
        If firstWs Is Nothing Then
            Set firstWs = ws
        End If
        Call FocusSheetToA1(ws)
    Next ws

    If Not firstWs Is Nothing Then
        firstWs.Activate
        Call FocusSheetToA1(firstWs)
    End If
End Sub

' ウィンドウ枠の固定を考慮して A1 にフォーカスする
Private Sub FocusSheetToA1(ByVal ws As Worksheet)
    Dim hadFreeze As Boolean
    Dim splitRow As Long
    Dim splitCol As Long

    ws.Activate
    With ActiveWindow
        hadFreeze = .FreezePanes
        splitRow = .SplitRow
        splitCol = .SplitColumn

        If hadFreeze Then
            .FreezePanes = False
            .SplitColumn = 0
            .SplitRow = 0
        End If

        .ScrollRow = 1
        .ScrollColumn = 1
        ws.Range("A1").Select

        If hadFreeze And (splitRow > 0 Or splitCol > 0) Then
            ' 元の固定位置を復元（SplitRow/SplitColumn は固定セルの直前行・列）
            ws.Cells(splitRow + 1, splitCol + 1).Select
            .FreezePanes = True
            ' 固定復元後も選択とスクロールを A1 起点へ戻す
            ws.Range("A1").Select
            .ScrollRow = 1
            .ScrollColumn = 1
        End If
    End With
End Sub
