Option Explicit

' xlOpenXMLWorkbookMacroEnabled (.xlsm)
Private Const XL_OPEN_XML_WORKBOOK_MACRO_ENABLED As Long = 52

Public Sub ConvertXlsToXlsm()
    Dim rootPath As String
    Dim fso As Object
    Dim processed As Long
    Dim skipped As Long
    Dim failed As Long
    Dim foundXls As Long
    Dim foundXlsx As Long

    rootPath = PickFolderPath("D:\SVN\日常作業\trunk\記録\マラソン日記\2008年")
    If Len(Trim$(rootPath)) = 0 Then Exit Sub

    Set fso = CreateObject("Scripting.FileSystemObject")
    If Not fso.FolderExists(rootPath) Then
        MsgBox "フォルダが見つかりません: " & rootPath, vbExclamation
        Exit Sub
    End If

    processed = 0
    skipped = 0
    failed = 0
    foundXls = 0
    foundXlsx = 0

    Application.ScreenUpdating = False
    Application.DisplayAlerts = False
    Application.EnableEvents = False

    On Error GoTo CleanFail
    Call ProcessFolder(fso, rootPath, processed, skipped, failed, foundXls, foundXlsx)
    GoTo CleanExit

CleanFail:
    MsgBox "エラー: " & Err.Description & vbCrLf & _
           "パス: " & rootPath, vbCritical

CleanExit:
    Application.EnableEvents = True
    Application.DisplayAlerts = True
    Application.ScreenUpdating = True
    MsgBox "完了" & vbCrLf & _
           "対象フォルダ: " & rootPath & vbCrLf & _
           "発見 .xls: " & foundXls & " 件" & vbCrLf & _
           "発見 .xlsx: " & foundXlsx & " 件" & vbCrLf & _
           "変換: " & processed & " 件" & vbCrLf & _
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
        dlg.Title = "xls/xlsx を xlsm に変換するフォルダを選択"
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
                     "xls→xlsm変換", _
                     defaultPath)
    PickFolderPath = Trim$(typed)
End Function

Private Sub ProcessFolder(ByVal fso As Object, ByVal folderPath As String, _
                          ByRef processed As Long, ByRef skipped As Long, ByRef failed As Long, _
                          ByRef foundXls As Long, ByRef foundXlsx As Long)
    Dim fileNames() As String
    Dim fileCount As Long
    Dim i As Long
    Dim fileName As String
    Dim ext As String
    Dim sourcePath As String
    Dim destPath As String
    Dim subFolders() As String
    Dim subCount As Long
    Dim subName As String

    ' 先にファイル一覧を固定（変換中の削除で列挙が崩れないようにする）
    fileCount = 0
    fileName = Dir$(fso.BuildPath(folderPath, "*.*"))
    Do While Len(fileName) > 0
        If (GetAttr(fso.BuildPath(folderPath, fileName)) And vbDirectory) = 0 Then
            fileCount = fileCount + 1
            If fileCount = 1 Then
                ReDim fileNames(1 To 1)
            Else
                ReDim Preserve fileNames(1 To fileCount)
            End If
            fileNames(fileCount) = fileName
        End If
        fileName = Dir$()
    Loop

    If fileCount > 0 Then
        For i = 1 To fileCount
            fileName = fileNames(i)
            ext = LCase$(fso.GetExtensionName(fileName))

            If Left$(fileName, 2) = "~$" Then
                ' 一時ファイルは無視
            ElseIf ext = "xls" Then
                foundXls = foundXls + 1
                Call ConvertOneFile(fso, folderPath, fileName, processed, skipped, failed)
            ElseIf ext = "xlsx" Then
                foundXlsx = foundXlsx + 1
                Call ConvertOneFile(fso, folderPath, fileName, processed, skipped, failed)
            End If
        Next i
    End If

    ' サブフォルダ一覧も先に固定してから再帰
    subCount = 0
    subName = Dir$(fso.BuildPath(folderPath, "*.*"), vbDirectory)
    Do While Len(subName) > 0
        If subName <> "." And subName <> ".." Then
            If (GetAttr(fso.BuildPath(folderPath, subName)) And vbDirectory) <> 0 Then
                subCount = subCount + 1
                If subCount = 1 Then
                    ReDim subFolders(1 To 1)
                Else
                    ReDim Preserve subFolders(1 To subCount)
                End If
                subFolders(subCount) = subName
            End If
        End If
        subName = Dir$()
    Loop

    If subCount > 0 Then
        For i = 1 To subCount
            Call ProcessFolder(fso, fso.BuildPath(folderPath, subFolders(i)), _
                               processed, skipped, failed, foundXls, foundXlsx)
        Next i
    End If
End Sub

Private Sub ConvertOneFile(ByVal fso As Object, ByVal folderPath As String, _
                           ByVal fileName As String, _
                           ByRef processed As Long, ByRef skipped As Long, ByRef failed As Long)
    Dim sourcePath As String
    Dim destPath As String
    Dim wb As Workbook
    Dim errNum As Long
    Dim errDesc As String

    sourcePath = fso.BuildPath(folderPath, fileName)
    destPath = fso.BuildPath(folderPath, fso.GetBaseName(fileName) & ".xlsm")

    If fso.FileExists(destPath) Then
        skipped = skipped + 1
        Exit Sub
    End If

    On Error Resume Next
    Set wb = Workbooks.Open(Filename:=sourcePath, UpdateLinks:=0, ReadOnly:=False, IgnoreReadOnlyRecommended:=True)
    errNum = Err.Number
    errDesc = Err.Description
    On Error GoTo 0

    If errNum <> 0 Or wb Is Nothing Then
        failed = failed + 1
        Debug.Print "Open失敗: " & sourcePath & " / " & errDesc
        Exit Sub
    End If

    On Error Resume Next
    wb.SaveAs Filename:=destPath, FileFormat:=XL_OPEN_XML_WORKBOOK_MACRO_ENABLED
    errNum = Err.Number
    errDesc = Err.Description
    If errNum <> 0 Then
        wb.Close SaveChanges:=False
        failed = failed + 1
        Debug.Print "SaveAs失敗: " & sourcePath & " / " & errDesc
        On Error GoTo 0
        Exit Sub
    End If

    wb.Close SaveChanges:=False
    errNum = Err.Number
    On Error GoTo 0

    If errNum <> 0 Then
        failed = failed + 1
        Exit Sub
    End If

    On Error Resume Next
    fso.DeleteFile sourcePath, True
    errNum = Err.Number
    On Error GoTo 0

    If errNum <> 0 Then
        ' xlsm 保存済みだが元ファイル削除失敗 → 変換自体は成功扱い
        skipped = skipped + 1
        Debug.Print "Delete失敗: " & sourcePath
    End If

    processed = processed + 1
End Sub
