Option Explicit

Public Sub OrganizeFolderExcels()
    Dim rootPath As String
    Dim fso As Object
    Dim processed As Long
    Dim skipped As Long

    rootPath = InputBox("処理するフォルダのパスを入力してください", _
                        "Excel整理", _
                        "D:\SVN\日常作業\trunk\記録\マラソン日記")
    If Len(Trim$(rootPath)) = 0 Then Exit Sub

    Set fso = CreateObject("Scripting.FileSystemObject")
    If Not fso.FolderExists(rootPath) Then
        MsgBox "フォルダが見つかりません: " & rootPath, vbExclamation
        Exit Sub
    End If

    processed = 0
    skipped = 0

    Application.ScreenUpdating = False
    Application.DisplayAlerts = False
    Application.EnableEvents = False

    On Error GoTo CleanFail
    Call ProcessFolder(fso, fso.GetFolder(rootPath), processed, skipped)
    GoTo CleanExit

CleanFail:
    MsgBox "エラー: " & Err.Description, vbCritical

CleanExit:
    Application.EnableEvents = True
    Application.DisplayAlerts = True
    Application.ScreenUpdating = True
    MsgBox "完了" & vbCrLf & _
           "処理: " & processed & " 件" & vbCrLf & _
           "スキップ: " & skipped & " 件", vbInformation
End Sub

Private Sub ProcessFolder(ByVal fso As Object, ByVal folder As Object, _
                          ByRef processed As Long, ByRef skipped As Long)
    Dim fileItem As Object
    Dim subFolder As Object
    Dim ext As String
    Dim wb As Workbook
    Dim ws As Worksheet

    ' ★ このフォルダ直下のファイルを処理
    For Each fileItem In folder.Files
        ext = LCase$(fso.GetExtensionName(fileItem.Name))
        If ext = "xlsx" Or ext = "xlsm" Or ext = "xls" Then
            If LCase$(fileItem.Name) = "管理.xlsx" Then
                skipped = skipped + 1
            Else
                Set wb = Workbooks.Open(fileName:=fileItem.Path, UpdateLinks:=0, ReadOnly:=False)
                Call EnsureDaySheets(wb)
                For Each ws In wb.Worksheets
                    If IsMonthSheetName(ws.Name) Then
                        Call AlignMonthSheet(ws, wb)
                    ElseIf IsDaySheet(ws) Then
                        Call AlignDaySheet(ws)
                    End If
                Next ws
                wb.Close SaveChanges:=True
                processed = processed + 1
            End If
        End If
    Next fileItem

    ' サブフォルダも再帰処理
    For Each subFolder In folder.subFolders
        Call ProcessFolder(fso, subFolder, processed, skipped)
    Next subFolder
End Sub

' 日シートか（1月～12月などの月シートは対象外）
Private Function IsDaySheet(ByVal ws As Worksheet) As Boolean
    Dim lastCol As Long
    Dim colIndex As Long
    Dim label As String
    Dim sheetName As String

    IsDaySheet = False
    If ws.UsedRange.Cells.CountLarge = 0 Then Exit Function

    sheetName = Trim$(ws.Name)
    ' 先頭付近の 1月～12月（および N月）は対象外
    If IsMonthSheetName(sheetName) Then Exit Function
    ' 日シート名（数字 / N日 / 第N日）以外は対象外
    If Not IsDaySheetName(sheetName) Then Exit Function

    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    If lastCol < 1 Then Exit Function

    For colIndex = 1 To lastCol
        label = NormalizeHeaderLabel(SafeCellText(ws.Cells(1, colIndex)))
        If label = "番号" Then
            IsDaySheet = True
            Exit Function
        End If
    Next colIndex
End Function

' 月シート名か（例: 1月, 12月）
Private Function IsMonthSheetName(ByVal sheetName As String) As Boolean
    Dim normalized As String
    Dim body As String

    normalized = NormalizeSheetNameDigits(sheetName)
    IsMonthSheetName = False
    If Len(normalized) < 2 Then Exit Function
    If Right$(normalized, 1) <> "月" Then Exit Function

    body = Left$(normalized, Len(normalized) - 1)
    If Len(body) < 1 Or Len(body) > 2 Then Exit Function
    If Not IsDigitsOnly(body) Then Exit Function

    IsMonthSheetName = (CLng(body) >= 1 And CLng(body) <= 12)
End Function

' 日シート名か（数字のみ / N日 / 第N日）
Private Function IsDaySheetName(ByVal sheetName As String) As Boolean
    Dim normalized As String
    Dim body As String

    normalized = NormalizeSheetNameDigits(sheetName)
    IsDaySheetName = False
    If Len(normalized) = 0 Then Exit Function

    ' 数字のみ（例: 1, 31）
    If IsDigitsOnly(normalized) Then
        IsDaySheetName = True
        Exit Function
    End If

    ' N日（例: 1日, 31日）
    If Right$(normalized, 1) = "日" Then
        body = Left$(normalized, Len(normalized) - 1)
        If Left$(body, 1) = "第" Then
            body = Mid$(body, 2)
        End If
        If Len(body) > 0 And IsDigitsOnly(body) Then
            IsDaySheetName = True
        End If
    End If
End Function

Private Function IsDigitsOnly(ByVal text As String) As Boolean
    Dim i As Long
    Dim ch As String

    IsDigitsOnly = False
    If Len(text) = 0 Then Exit Function

    For i = 1 To Len(text)
        ch = Mid$(text, i, 1)
        If ch < "0" Or ch > "9" Then Exit Function
    Next i

    IsDigitsOnly = True
End Function

' 全角数字を半角へ
Private Function NormalizeSheetNameDigits(ByVal sheetName As String) As String
    Dim result As String
    Dim i As Long
    Dim ch As String
    Dim code As Long
    Dim built As String

    result = Trim$(sheetName)
    built = ""
    For i = 1 To Len(result)
        ch = Mid$(result, i, 1)
        code = AscW(ch)
        ' ０-９ (FF10-FF19) → 0-9
        If code >= &HFF10 And code <= &HFF19 Then
            built = built & Chr$(code - &HFF10 + Asc("0"))
        Else
            built = built & ch
        End If
    Next i

    NormalizeSheetNameDigits = built
End Function

Private Function SafeCellText(ByVal cell As Range) As String
    Dim cellVal As Variant

    cellVal = cell.Value
    If IsError(cellVal) Then
        SafeCellText = ""
    ElseIf IsNull(cellVal) Then
        SafeCellText = ""
    Else
        SafeCellText = CStr(cellVal)
    End If
End Function

' 足りない日シートを既存シートのコピーで追加し、1～日数の順に並べる
Private Sub EnsureDaySheets(ByVal wb As Workbook)
    Dim templateWs As Worksheet
    Dim dayCount As Long
    Dim dayNumber As Long
    Dim nameStyle As Long
    Dim newName As String
    Dim newWs As Worksheet

    Set templateWs = FindAnyDaySheet(wb)
    If templateWs Is Nothing Then Exit Sub

    nameStyle = DetectDaySheetNameStyle(templateWs.Name)
    dayCount = ResolveDayCountForWorkbook(wb)

    For dayNumber = 1 To dayCount
        If Len(ResolveDaySheetName(wb, dayNumber)) > 0 Then GoTo ContinueCreate

        newName = FormatDaySheetName(dayNumber, nameStyle)
        templateWs.Copy After:=wb.Worksheets(wb.Worksheets.Count)
        Set newWs = wb.Worksheets(wb.Worksheets.Count)
        newWs.Name = newName
        Call ClearDaySheetDataRows(newWs)
ContinueCreate:
    Next dayNumber

    Call ReorderDaySheets(wb, dayCount)
End Sub

' 既存の日シートを1つ返す（位置は問わない）
Private Function FindAnyDaySheet(ByVal wb As Workbook) As Worksheet
    Dim ws As Worksheet
    Dim dayNumber As Long

    Set FindAnyDaySheet = Nothing
    For Each ws In wb.Worksheets
        If IsMonthSheetName(ws.Name) Then GoTo ContinueFind
        If Not IsDaySheetName(ws.Name) Then GoTo ContinueFind

        dayNumber = ParseDayNumberFromSheetName(ws.Name)
        If dayNumber >= 1 And dayNumber <= 31 Then
            Set FindAnyDaySheet = ws
            Exit Function
        End If
ContinueFind:
    Next ws
End Function

' シート名から日番号を取る（1～31。失敗時 0）
Private Function ParseDayNumberFromSheetName(ByVal sheetName As String) As Long
    Dim normalized As String
    Dim body As String
    Dim dayNumber As Long

    ParseDayNumberFromSheetName = 0
    normalized = NormalizeSheetNameDigits(sheetName)
    If Len(normalized) = 0 Then Exit Function

    If IsDigitsOnly(normalized) Then
        dayNumber = CLng(normalized)
    ElseIf Right$(normalized, 1) = "日" Then
        body = Left$(normalized, Len(normalized) - 1)
        If Left$(body, 1) = "第" Then
            body = Mid$(body, 2)
        End If
        If Len(body) = 0 Or Not IsDigitsOnly(body) Then Exit Function
        dayNumber = CLng(body)
    Else
        Exit Function
    End If

    If dayNumber >= 1 And dayNumber <= 31 Then
        ParseDayNumberFromSheetName = dayNumber
    End If
End Function

' 日シート名の様式（1=数字 / 2=N日 / 3=第N日）
Private Function DetectDaySheetNameStyle(ByVal sheetName As String) As Long
    Dim normalized As String
    Dim body As String

    DetectDaySheetNameStyle = 1
    normalized = NormalizeSheetNameDigits(sheetName)
    If Len(normalized) = 0 Then Exit Function

    If IsDigitsOnly(normalized) Then
        DetectDaySheetNameStyle = 1
        Exit Function
    End If

    If Right$(normalized, 1) = "日" Then
        body = Left$(normalized, Len(normalized) - 1)
        If Left$(body, 1) = "第" Then
            DetectDaySheetNameStyle = 3
        Else
            DetectDaySheetNameStyle = 2
        End If
    End If
End Function

Private Function FormatDaySheetName(ByVal dayNumber As Long, ByVal nameStyle As Long) As String
    Select Case nameStyle
        Case 2
            FormatDaySheetName = CStr(dayNumber) & "日"
        Case 3
            FormatDaySheetName = "第" & CStr(dayNumber) & "日"
        Case Else
            FormatDaySheetName = CStr(dayNumber)
    End Select
End Function

' 追加した日シートの2行目以降を消す（1行目ヘッダは残す）
Private Sub ClearDaySheetDataRows(ByVal ws As Worksheet)
    Dim lastRow As Long

    On Error Resume Next
    If ws.FilterMode Then
        ws.ShowAllData
    End If
    ws.AutoFilterMode = False
    On Error GoTo 0

    lastRow = ws.UsedRange.Row + ws.UsedRange.Rows.Count - 1
    If lastRow < 2 Then Exit Sub

    ws.Range(ws.Rows(2), ws.Rows(lastRow)).Clear
End Sub

' 月シートを先頭、続けて日シートを 1, 2, ... の順に並べる
Private Sub ReorderDaySheets(ByVal wb As Workbook, ByVal dayCount As Long)
    Dim monthNumber As Long
    Dim dayNumber As Long
    Dim sheetName As String
    Dim prevName As String
    Dim anchorName As String
    Dim ws As Worksheet

    ' 月シートを先頭へ（1月～12月の順）
    prevName = ""
    For monthNumber = 1 To 12
        sheetName = ResolveMonthSheetName(wb, monthNumber)
        If Len(sheetName) = 0 Then GoTo ContinueMonth

        Set ws = wb.Worksheets(sheetName)
        If Len(prevName) = 0 Then
            If ws.Index <> 1 Then
                ws.Move Before:=wb.Worksheets(1)
            End If
        ElseIf ws.Index <> wb.Worksheets(prevName).Index + 1 Then
            ws.Move After:=wb.Worksheets(prevName)
        End If
        prevName = sheetName
ContinueMonth:
    Next monthNumber

    anchorName = prevName

    ' 日シートは月シートの直後から 1, 2, ... の順
    For dayNumber = 1 To dayCount
        sheetName = ResolveDaySheetName(wb, dayNumber)
        If Len(sheetName) = 0 Then GoTo ContinueReorder

        Set ws = wb.Worksheets(sheetName)
        If dayNumber = 1 Then
            If Len(anchorName) = 0 Then
                If ws.Index <> 1 Then
                    ws.Move Before:=wb.Worksheets(1)
                End If
            ElseIf ws.Index <> wb.Worksheets(anchorName).Index + 1 Then
                ws.Move After:=wb.Worksheets(anchorName)
            End If
        Else
            prevName = ResolveDaySheetName(wb, dayNumber - 1)
            If Len(prevName) = 0 Then GoTo ContinueReorder
            If ws.Index <> wb.Worksheets(prevName).Index + 1 Then
                ws.Move After:=wb.Worksheets(prevName)
            End If
        End If
ContinueReorder:
    Next dayNumber
End Sub

' 月番号に対応する月シート名を解決する
Private Function ResolveMonthSheetName(ByVal wb As Workbook, ByVal monthNumber As Long) As String
    Dim ws As Worksheet

    ResolveMonthSheetName = ""
    If monthNumber < 1 Or monthNumber > 12 Then Exit Function

    For Each ws In wb.Worksheets
        If ParseMonthNumberFromSheetName(ws.Name) = monthNumber Then
            ResolveMonthSheetName = ws.Name
            Exit Function
        End If
    Next ws
End Function

' ブックの年・月から実日数を求める（うるう年対応）
Private Function ResolveDayCountForWorkbook(ByVal wb As Workbook) As Long
    Dim yearNumber As Long
    Dim months(1 To 12) As Boolean
    Dim hasMonth As Boolean
    Dim ws As Worksheet
    Dim monthNumber As Long
    Dim maxDays As Long
    Dim m As Long
    Dim daysInMonth As Long

    yearNumber = ResolveYearForWorkbook(wb)
    hasMonth = False

    For Each ws In wb.Worksheets
        monthNumber = ParseMonthNumberFromSheetName(ws.Name)
        If monthNumber >= 1 And monthNumber <= 12 Then
            months(monthNumber) = True
            hasMonth = True
        End If
    Next ws

    If Not hasMonth Then
        monthNumber = ParseMonthNumberFromPath(wb.FullName)
        If monthNumber >= 1 And monthNumber <= 12 Then
            months(monthNumber) = True
            hasMonth = True
        End If
    End If

    If Not hasMonth Then
        ResolveDayCountForWorkbook = 31
        Exit Function
    End If

    maxDays = 0
    For m = 1 To 12
        If months(m) Then
            daysInMonth = Day(DateSerial(yearNumber, m + 1, 0))
            If daysInMonth > maxDays Then maxDays = daysInMonth
        End If
    Next m

    ResolveDayCountForWorkbook = maxDays
End Function

' ブックの年を解決する
Private Function ResolveYearForWorkbook(ByVal wb As Workbook) As Long
    Dim ws As Worksheet
    Dim yearNumber As Long

    yearNumber = ParseYearFromPath(wb.FullName)
    If yearNumber > 0 Then
        ResolveYearForWorkbook = yearNumber
        Exit Function
    End If

    For Each ws In wb.Worksheets
        If IsMonthSheetName(ws.Name) Then
            yearNumber = ResolveYearForMonthSheet(wb, ws)
            If yearNumber > 0 Then
                ResolveYearForWorkbook = yearNumber
                Exit Function
            End If
        End If
    Next ws

    ResolveYearForWorkbook = Year(Date)
End Function

' パスの YYYY年 から年を取る（無ければ 0）
Private Function ParseYearFromPath(ByVal pathText As String) As Long
    Dim normalized As String
    Dim i As Long
    Dim chunk As String

    ParseYearFromPath = 0
    normalized = NormalizeSheetNameDigits(pathText)
    For i = 1 To Len(normalized) - 4
        chunk = Mid$(normalized, i, 5)
        If IsDigitsOnly(Left$(chunk, 4)) And Mid$(chunk, 5, 1) = "年" Then
            ParseYearFromPath = CLng(Left$(chunk, 4))
            Exit Function
        End If
    Next i
End Function

' パスの N月 から月を取る（無ければ 0）
Private Function ParseMonthNumberFromPath(ByVal pathText As String) As Long
    Dim normalized As String
    Dim i As Long
    Dim body As String
    Dim monthNumber As Long

    ParseMonthNumberFromPath = 0
    normalized = NormalizeSheetNameDigits(pathText)
    For i = 1 To Len(normalized)
        If Mid$(normalized, i, 1) <> "月" Then GoTo ContinueMonthPath

        body = ""
        If i >= 3 Then
            If IsDigitsOnly(Mid$(normalized, i - 2, 2)) Then
                body = Mid$(normalized, i - 2, 2)
            End If
        End If
        If Len(body) = 0 And i >= 2 Then
            If IsDigitsOnly(Mid$(normalized, i - 1, 1)) Then
                body = Mid$(normalized, i - 1, 1)
            End If
        End If
        If Len(body) = 0 Then GoTo ContinueMonthPath

        monthNumber = CLng(body)
        If monthNumber >= 1 And monthNumber <= 12 Then
            ParseMonthNumberFromPath = monthNumber
            Exit Function
        End If
ContinueMonthPath:
    Next i
End Function

' 月シート（1月～12月）を日シート集計へ揃える
' 既存設定があっても一度白紙にしてから再設定する
Private Sub AlignMonthSheet(ByVal ws As Worksheet, ByVal wb As Workbook)
    Dim monthNumber As Long
    Dim yearNumber As Long
    Dim dayCount As Long
    Dim dayIndex As Long
    Dim rowIndex As Long
    Dim daySheetName As String
    Dim quotedName As String
    Dim statusColLetter As String

    monthNumber = ParseMonthNumberFromSheetName(ws.Name)
    If monthNumber < 1 Or monthNumber > 12 Then Exit Sub

    ' クリア前に年だけ既存日付から取る
    yearNumber = ResolveYearForMonthSheet(wb, ws)
    dayCount = Day(DateSerial(yearNumber, monthNumber + 1, 0))

    ' 既存内容・書式・フィルタをすべて消して真っ白にする
    Call ClearMonthSheetCompletely(ws)

    ' ヘッダ
    ws.Range("A1").Value = "番号"
    ws.Range("B1").Value = "日付"
    ws.Range("C1").Value = "個数"
    ws.Range("D1").Value = "合計時間"
    ws.Range("E1").Value = "チェック状態"
    ws.Range("F1").Value = "チェック状態残り"

    For dayIndex = 1 To dayCount
        rowIndex = dayIndex + 1
        daySheetName = ResolveDaySheetName(wb, dayIndex)
        statusColLetter = ResolveTicketStatusColumnLetter(wb, daySheetName)

        ws.Cells(rowIndex, 1).Value = dayIndex
        ws.Cells(rowIndex, 2).Value = DateSerial(yearNumber, monthNumber, dayIndex)
        ws.Cells(rowIndex, 2).numberFormat = "yyyy/m/d"

        If Len(daySheetName) = 0 Then
            ws.Cells(rowIndex, 3).Value = 0
            ws.Cells(rowIndex, 4).Value = 0
            ws.Cells(rowIndex, 5).Value = "未"
            ws.Cells(rowIndex, 6).Value = 0
        Else
            quotedName = QuoteSheetNameForFormula(daySheetName)
            ws.Cells(rowIndex, 3).Formula = "=IFERROR(MAX(0,COUNTA(" & quotedName & "!A:A)-1),0)"
            ws.Cells(rowIndex, 4).Formula = "=IFERROR(" & quotedName & "!K1*24,0)"
            ws.Cells(rowIndex, 5).Formula = "=IFERROR(IF(COUNTA(" & quotedName & "!" & statusColLetter & "2:" & _
                statusColLetter & "1048576)=0,""未"",IF(COUNTIF(" & quotedName & "!" & statusColLetter & "2:" & _
                statusColLetter & "1048576,""済み"")=COUNTA(" & quotedName & "!" & statusColLetter & "2:" & _
                statusColLetter & "1048576),""済み"",""未"")),""未"")"
            ws.Cells(rowIndex, 6).Formula = "=IFERROR(COUNTA(" & quotedName & "!" & statusColLetter & "2:" & _
                statusColLetter & "1048576)-COUNTIF(" & quotedName & "!" & statusColLetter & "2:" & _
                statusColLetter & "1048576,""済み""),0)"
        End If
    Next dayIndex

    ' 先頭行は黄色・太字・中央、全体に細罫線
    With ws.Range(ws.Cells(1, 1), ws.Cells(1, 6))
        .Font.Bold = True
        .HorizontalAlignment = xlCenter
        .Interior.Color = RGB(255, 255, 0)
        .Interior.Pattern = xlSolid
    End With
    Call ApplyThinBorders(ws.Range(ws.Cells(1, 1), ws.Cells(dayCount + 1, 6)))

    ws.Range(ws.Cells(2, 1), ws.Cells(dayCount + 1, 1)).HorizontalAlignment = xlRight
    ws.Range(ws.Cells(2, 2), ws.Cells(dayCount + 1, 2)).HorizontalAlignment = xlLeft
    ws.Range(ws.Cells(2, 3), ws.Cells(dayCount + 1, 4)).HorizontalAlignment = xlRight
    ws.Range(ws.Cells(2, 5), ws.Cells(dayCount + 1, 5)).HorizontalAlignment = xlLeft
    ws.Range(ws.Cells(2, 6), ws.Cells(dayCount + 1, 6)).HorizontalAlignment = xlRight
    ws.Range(ws.Cells(2, 4), ws.Cells(dayCount + 1, 4)).numberFormat = "0.00"
    ws.Range(ws.Cells(2, 3), ws.Cells(dayCount + 1, 3)).numberFormat = "0"
    ws.Range(ws.Cells(2, 6), ws.Cells(dayCount + 1, 6)).numberFormat = "0"

    ws.Columns("A:F").AutoFit
    Call FreezePanesAt(ws, "C2")
End Sub

' 指定セルでウィンドウ枠を固定する
Private Sub FreezePanesAt(ByVal ws As Worksheet, ByVal freezeCellAddress As String)
    ws.Activate
    With ActiveWindow
        .FreezePanes = False
        .SplitColumn = 0
        .SplitRow = 0
        ws.Range(freezeCellAddress).Select
        .FreezePanes = True
    End With
End Sub

' 月シートを値・書式・フィルタごと白紙にする
Private Sub ClearMonthSheetCompletely(ByVal ws As Worksheet)
    On Error Resume Next
    If ws.FilterMode Then
        ws.ShowAllData
    End If
    ws.AutoFilterMode = False
    On Error GoTo 0

    ws.Cells.Clear
End Sub

' シート名から月番号を取る（1～12。失敗時 0）
Private Function ParseMonthNumberFromSheetName(ByVal sheetName As String) As Long
    Dim normalized As String
    Dim body As String

    ParseMonthNumberFromSheetName = 0
    normalized = NormalizeSheetNameDigits(sheetName)
    If Len(normalized) < 2 Then Exit Function
    If Right$(normalized, 1) <> "月" Then Exit Function

    body = Left$(normalized, Len(normalized) - 1)
    If Not IsDigitsOnly(body) Then Exit Function
    ParseMonthNumberFromSheetName = CLng(body)
End Function

' 月シート用の年を解決する
Private Function ResolveYearForMonthSheet(ByVal wb As Workbook, ByVal ws As Worksheet) As Long
    Dim rowIndex As Long
    Dim cellVal As Variant
    Dim pathText As String
    Dim i As Long
    Dim chunk As String

    ' 1) 既存 B 列の日付
    For rowIndex = 2 To 32
        cellVal = ws.Cells(rowIndex, 2).Value
        If IsDate(cellVal) Then
            ResolveYearForMonthSheet = Year(CDate(cellVal))
            Exit Function
        End If
    Next rowIndex

    ' 2) パスの YYYY年
    pathText = wb.FullName
    For i = 1 To Len(pathText) - 4
        chunk = Mid$(pathText, i, 5)
        If Len(chunk) = 5 Then
            If IsDigitsOnly(Left$(chunk, 4)) And Mid$(chunk, 5, 1) = "年" Then
                ResolveYearForMonthSheet = CLng(Left$(chunk, 4))
                Exit Function
            End If
        End If
    Next i

    ' 3) 実行時の年
    ResolveYearForMonthSheet = Year(Date)
End Function

' 日番号に対応する日シート名を解決する
Private Function ResolveDaySheetName(ByVal wb As Workbook, ByVal dayNumber As Long) As String
    Dim candidates(1 To 3) As String
    Dim i As Long

    candidates(1) = CStr(dayNumber)
    candidates(2) = CStr(dayNumber) & "日"
    candidates(3) = "第" & CStr(dayNumber) & "日"

    ResolveDaySheetName = ""
    For i = 1 To 3
        If WorksheetExists(wb, candidates(i)) Then
            ResolveDaySheetName = candidates(i)
            Exit Function
        End If
    Next i
End Function

Private Function WorksheetExists(ByVal wb As Workbook, ByVal sheetName As String) As Boolean
    Dim ws As Worksheet

    WorksheetExists = False
    On Error Resume Next
    Set ws = wb.Worksheets(sheetName)
    WorksheetExists = Not ws Is Nothing
    On Error GoTo 0
End Function

' 数式用にシート名をクォートする
Private Function QuoteSheetNameForFormula(ByVal sheetName As String) As String
    QuoteSheetNameForFormula = "'" & Replace(sheetName, "'", "''") & "'"
End Function

' 日シートのチケット状態列記号を返す（無ければ I）
Private Function ResolveTicketStatusColumnLetter(ByVal wb As Workbook, ByVal daySheetName As String) As String
    Dim ws As Worksheet
    Dim lastCol As Long
    Dim colIndex As Long
    Dim label As String

    ResolveTicketStatusColumnLetter = "I"
    If Len(daySheetName) = 0 Then Exit Function
    If Not WorksheetExists(wb, daySheetName) Then Exit Function

    Set ws = wb.Worksheets(daySheetName)
    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    For colIndex = 1 To lastCol
        label = NormalizeHeaderLabel(SafeCellText(ws.Cells(1, colIndex)))
        If label = "チケット状態" Then
            ResolveTicketStatusColumnLetter = ColumnIndexToLetter(colIndex)
            Exit Function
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

' 日記シートを正規書式・フィルタ・初期値へ揃える
Private Sub AlignDaySheet(ByVal ws As Worksheet)
    Dim lastRow As Long
    Dim lastCol As Long
    Dim filterLastCol As Long

    ws.Activate
    ActiveWindow.DisplayGridlines = False

    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    If lastCol < 1 Then Exit Sub

    lastRow = FindLastDataRow(ws, lastCol)
    If lastRow < 1 Then lastRow = 1

    Call NormalizeHeaderRow(ws, lastCol)

    ' 空白だけのデータ行を削除
    Call DeleteBlankDataRows(ws)

    lastRow = FindLastDataRow(ws, lastCol)
    If lastRow < 1 Then lastRow = 1

    ' 先に行数式を入れ、その後に合計
    Call EnsureRowInitialFormulas(ws, lastRow)
    Call EnsureSummaryInitialValues(ws, lastCol, lastRow)

    ' 合計数式の追記で列が増える場合があるため再取得
    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    lastRow = FindLastDataRow(ws, lastCol)
    If lastRow < 1 Then lastRow = 1

    Call ApplyCanonicalStyles(ws, lastRow, lastCol)

    filterLastCol = FindAutoFilterLastColumn(ws, lastCol)
    Call ApplyDataAutoFilter(ws, lastRow, FindAutoFilterFirstColumn(ws, lastCol), filterLastCol)

    ws.Columns("A:M").AutoFit
    Call FreezePanesAt(ws, "F2")
End Sub

Private Function FindLastDataRow(ByVal ws As Worksheet, ByVal lastCol As Long) As Long
    Dim colIndex As Long
    Dim colLast As Long
    Dim result As Long

    result = 1
    For colIndex = 1 To lastCol
        colLast = ws.Cells(ws.Rows.Count, colIndex).End(xlUp).Row
        If colLast > result Then result = colLast
    Next colIndex

    FindLastDataRow = result
End Function

' 行全体が空白のデータ行を下から削除する（1行目ヘッダは残す）
' 書式だけ残った末尾行も UsedRange 基準で拾う
Private Sub DeleteBlankDataRows(ByVal ws As Worksheet)
    Dim lastCol As Long
    Dim lastRow As Long
    Dim headerLastCol As Long
    Dim rowIndex As Long
    Dim used As Range

    On Error Resume Next
    If ws.FilterMode Then
        ws.ShowAllData
    End If
    On Error GoTo 0

    Set used = ws.UsedRange
    If used Is Nothing Then Exit Sub

    headerLastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    lastCol = used.Column + used.Columns.Count - 1
    If headerLastCol > lastCol Then lastCol = headerLastCol
    If lastCol < 1 Then Exit Sub

    lastRow = used.Row + used.Rows.Count - 1
    If lastRow < 2 Then Exit Sub

    For rowIndex = lastRow To 2 Step -1
        If IsBlankDataRow(ws, rowIndex, lastCol) Then
            ws.Rows(rowIndex).Delete
        End If
    Next rowIndex
End Sub

' 指定行の 1～lastCol がすべて空白か（表示値が空なら空白扱い）
Private Function IsBlankDataRow(ByVal ws As Worksheet, ByVal rowIndex As Long, ByVal lastCol As Long) As Boolean
    Dim colIndex As Long
    Dim cellVal As Variant

    IsBlankDataRow = True
    For colIndex = 1 To lastCol
        cellVal = ws.Cells(rowIndex, colIndex).Value
        If IsError(cellVal) Then
            IsBlankDataRow = False
            Exit Function
        End If
        If Not IsEmpty(cellVal) And Len(Trim$(CStr(cellVal))) > 0 Then
            IsBlankDataRow = False
            Exit Function
        End If
    Next colIndex
End Function

Private Function NormalizeHeaderLabel(ByVal raw As String) As String
    Dim trimmed As String

    trimmed = Trim$(raw)
    Select Case trimmed
        Case "初め", "始め"
            NormalizeHeaderLabel = "開始"
        Case "終わり"
            NormalizeHeaderLabel = "終了"
        Case "合計"
            NormalizeHeaderLabel = "合計時間"
        Case "合計項目数"
            NormalizeHeaderLabel = "合計数"
        Case "チケット", "チケット状況"
            NormalizeHeaderLabel = "チケット状態"
        Case Else
            NormalizeHeaderLabel = trimmed
    End Select
End Function

Private Sub NormalizeHeaderRow(ByVal ws As Worksheet, ByVal lastCol As Long)
    Dim colIndex As Long
    Dim cell As Range
    Dim raw As String
    Dim normalized As String

    For colIndex = 1 To lastCol
        Set cell = ws.Cells(1, colIndex)
        If cell.HasFormula Then GoTo ContinueLoop

        raw = CStr(cell.Value)
        If Len(Trim$(raw)) = 0 Then GoTo ContinueLoop

        normalized = NormalizeHeaderLabel(raw)
        If normalized <> raw Then
            cell.Value = normalized
        End If
ContinueLoop:
    Next colIndex
End Sub

' 合計時間 / 合計数 の初期値を補完
Private Sub EnsureSummaryInitialValues(ByVal ws As Worksheet, ByVal lastCol As Long, ByVal lastRow As Long)
    Dim colIndex As Long
    Dim label As String
    Dim cellVal As Variant
    Dim dataLastRow As Long
    Dim sumFormula As String
    Dim countFormula As String

    dataLastRow = lastRow
    If dataLastRow < 2 Then dataLastRow = 2

    ' 合計時間はエラー行を 0 扱い。合計数は A 列の数値件数のみ
    sumFormula = "IFERROR(SUM(D2:D" & dataLastRow & "),0)"
    countFormula = "COUNT(A:A)"

    For colIndex = 1 To lastCol
        cellVal = ws.Cells(1, colIndex).Value
        If ws.Cells(1, colIndex).HasFormula Then GoTo ContinueLoop
        If IsError(cellVal) Then GoTo ContinueLoop

        label = NormalizeHeaderLabel(CStr(cellVal))
        If label = "合計時間" Then
            Call ForceAdjacentFormula(ws, colIndex + 1, sumFormula, "[h]:mm:ss")
        ElseIf label = "合計数" Then
            Call ForceAdjacentFormula(ws, colIndex + 1, countFormula, "0.00")
        End If
ContinueLoop:
    Next colIndex
End Sub

' 合計用の隣接セルへ数式を必ず書き込む（連番など既存ラベルは上書きしない）
Private Sub ForceAdjacentFormula(ByVal ws As Worksheet, ByVal formulaCol As Long, _
                                 ByVal expectedFormula As String, ByVal numberFormat As String)
    Dim cell As Range
    Dim existing As String

    If formulaCol < 1 Or formulaCol > ws.Columns.Count Then Exit Sub

    Set cell = ws.Cells(1, formulaCol)
    If Not cell.HasFormula Then
        If Not IsError(cell.Value) Then
            existing = NormalizeHeaderLabel(CStr(cell.Value))
            If Len(existing) > 0 And Not IsFormulaLikeLabel(existing) Then
                ' 連番・内容などのラベル列を合計数式で潰さない
                Exit Sub
            End If
        End If
    End If

    cell.Formula = "=" & expectedFormula
    cell.numberFormat = numberFormat
End Sub

Private Function IsFormulaLikeLabel(ByVal text As String) As Boolean
    Dim upper As String
    upper = UCase$(Trim$(text))
    IsFormulaLikeLabel = (Left$(upper, 4) = "SUM(" Or Left$(upper, 6) = "COUNT(" _
        Or Left$(upper, 7) = "COUNTA(" Or Left$(upper, 10) = "AGGREGATE(" _
        Or Left$(upper, 8) = "IFERROR(")
End Function

' 時間・連番の初期数式をデータ行へ補完（列はヘッダ名で解決。旧形式の G=SUM を連番扱いしない）
Private Sub EnsureRowInitialFormulas(ByVal ws As Worksheet, ByVal lastRow As Long)
    Dim rowIndex As Long
    Dim durationCol As Long
    Dim sequenceCol As Long
    Dim startCol As Long
    Dim endCol As Long
    Dim categoryCol As Long
    Dim contentCol As Long
    Dim durationCell As Range
    Dim sequenceCell As Range
    Dim startLetter As String
    Dim endLetter As String
    Dim categoryLetter As String

    If lastRow < 2 Then Exit Sub

    durationCol = FindHeaderColumn(ws, "時間")
    sequenceCol = FindHeaderColumn(ws, "連番")
    startCol = FindHeaderColumn(ws, "開始")
    endCol = FindHeaderColumn(ws, "終了")
    categoryCol = FindHeaderColumn(ws, "カテゴリ")
    contentCol = FindHeaderColumn(ws, "内容")

    If startCol > 0 Then startLetter = ColumnIndexToLetter(startCol)
    If endCol > 0 Then endLetter = ColumnIndexToLetter(endCol)
    If categoryCol > 0 Then categoryLetter = ColumnIndexToLetter(categoryCol)

    For rowIndex = 2 To lastRow
        If Not HasDiaryData(ws, rowIndex, contentCol) Then GoTo ContinueLoop

        If durationCol > 0 And startCol > 0 And endCol > 0 Then
            Set durationCell = ws.Cells(rowIndex, durationCol)
            If ShouldFillInitialFormula(durationCell) Then
                ' 文字列時刻でも #VALUE! にならないよう IFERROR で保護
                durationCell.Formula = "=IF(" & endLetter & rowIndex & "="""","""",IFERROR(" & _
                    endLetter & rowIndex & "-" & startLetter & rowIndex & _
                    ",IFERROR(TIMEVALUE(" & endLetter & rowIndex & ")-TIMEVALUE(" & startLetter & rowIndex & "),0)))"
            End If
        End If

        ' 連番ヘッダがある列だけ。合計の SUM 列（旧 G）へは書かない
        If sequenceCol > 0 And categoryCol > 0 Then
            Set sequenceCell = ws.Cells(rowIndex, sequenceCol)
            If ShouldFillInitialFormula(sequenceCell) Then
                sequenceCell.Formula = "=COUNTIF(" & categoryLetter & "$2:" & categoryLetter & rowIndex & _
                    "," & categoryLetter & rowIndex & ")"
            End If
        End If
ContinueLoop:
    Next rowIndex
End Sub

' 1 行目から正規化ラベルの列番号を返す（無ければ 0）
Private Function FindHeaderColumn(ByVal ws As Worksheet, ByVal expectedLabel As String) As Long
    Dim lastCol As Long
    Dim colIndex As Long
    Dim cell As Range
    Dim label As String

    FindHeaderColumn = 0
    lastCol = ws.Cells(1, ws.Columns.Count).End(xlToLeft).Column
    If lastCol < 1 Then Exit Function

    For colIndex = 1 To lastCol
        Set cell = ws.Cells(1, colIndex)
        If cell.HasFormula Then GoTo ContinueFind
        If IsError(cell.Value) Then GoTo ContinueFind
        label = NormalizeHeaderLabel(CStr(cell.Value))
        If label = expectedLabel Then
            FindHeaderColumn = colIndex
            Exit Function
        End If
ContinueFind:
    Next colIndex
End Function

Private Function HasDiaryData(ByVal ws As Worksheet, ByVal rowIndex As Long, ByVal contentCol As Long) As Boolean
    HasDiaryData = Len(Trim$(CStr(ws.Cells(rowIndex, 1).Value))) > 0 _
                Or Len(Trim$(CStr(ws.Cells(rowIndex, 2).Value))) > 0 _
                Or Len(Trim$(CStr(ws.Cells(rowIndex, 3).Value))) > 0
    If contentCol > 0 Then
        HasDiaryData = HasDiaryData Or Len(Trim$(CStr(ws.Cells(rowIndex, contentCol).Value))) > 0
    End If
End Function

Private Function ShouldFillInitialFormula(ByVal cell As Range) As Boolean
    If cell.HasFormula Then
        ShouldFillInitialFormula = False
        Exit Function
    End If

    If Len(Trim$(CStr(cell.Value))) = 0 Then
        ShouldFillInitialFormula = True
        Exit Function
    End If

    ' 定数 0 は初期プレースホルダとして数式へ置き換える
    If IsNumeric(cell.Value) Then
        ShouldFillInitialFormula = (CDbl(cell.Value) = 0#)
        Exit Function
    End If

    ShouldFillInitialFormula = False
End Function

Private Sub ApplyCanonicalStyles(ByVal ws As Worksheet, ByVal lastRow As Long, ByVal lastCol As Long)
    Dim colIndex As Long
    Dim headerLabel As String
    Dim dataRange As Range
    Dim headerCell As Range
    Dim styleLastCol As Long
    Dim summaryStartCol As Long

    ' 合計時間以降は書式・罫線なし（数式セルの数値書式のみ別途）
    summaryStartCol = FindSummaryStartColumn(ws, lastCol)
    If summaryStartCol > 0 Then
        styleLastCol = summaryStartCol - 1
        Call ClearSummaryAreaStyle(ws, summaryStartCol, lastCol, lastRow)
        Call ApplySummaryNumberFormats(ws, summaryStartCol, lastCol)
    Else
        styleLastCol = lastCol
    End If

    If styleLastCol < 1 Then Exit Sub

    For colIndex = 1 To styleLastCol
        Set headerCell = ws.Cells(1, colIndex)
        Call ApplyHeaderStyle(headerCell)
        headerLabel = NormalizeHeaderLabel(CStr(headerCell.Value))

        If lastRow >= 2 Then
            Set dataRange = ws.Range(ws.Cells(2, colIndex), ws.Cells(lastRow, colIndex))
            Call ApplyThinBorders(dataRange)

            If IsNumericRightAlignedLabel(headerLabel) Then
                ' 番号・開始・終了・時間・連番は数値の右揃え
                dataRange.HorizontalAlignment = xlRight
                If headerLabel = "開始" Or headerLabel = "終了" Or headerLabel = "時間" Then
                    dataRange.numberFormat = "h:mm"
                End If
            Else
                ' それ以外は文字列の左揃え
                dataRange.HorizontalAlignment = xlLeft
            End If
        End If
    Next colIndex

    Call ApplyThinBorders(ws.Range(ws.Cells(1, 1), ws.Cells(1, styleLastCol)))
End Sub

' 合計時間（または合計数式）以降の開始列
Private Function FindSummaryStartColumn(ByVal ws As Worksheet, ByVal lastCol As Long) As Long
    Dim colIndex As Long
    Dim label As String

    FindSummaryStartColumn = -1
    For colIndex = 1 To lastCol
        If ws.Cells(1, colIndex).HasFormula Then
            FindSummaryStartColumn = colIndex
            Exit Function
        End If

        label = NormalizeHeaderLabel(CStr(ws.Cells(1, colIndex).Value))
        If label = "合計時間" Or label = "合計数" Or IsFormulaLikeLabel(label) Then
            FindSummaryStartColumn = colIndex
            Exit Function
        End If
    Next colIndex
End Function

' 合計時間以降の書式・罫線を外す
Private Sub ClearSummaryAreaStyle(ByVal ws As Worksheet, ByVal startCol As Long, _
                                  ByVal lastCol As Long, ByVal lastRow As Long)
    Dim target As Range
    Dim endRow As Long

    If startCol < 1 Or lastCol < startCol Then Exit Sub

    endRow = lastRow
    If endRow < 1 Then endRow = 1

    Set target = ws.Range(ws.Cells(1, startCol), ws.Cells(endRow, lastCol))
    target.Interior.Pattern = xlNone
    target.Font.Bold = False
    target.Borders.LineStyle = xlNone
    target.HorizontalAlignment = xlGeneral
End Sub

' K1(SUM)・M1(COUNT) など合計の数式セルだけ数値書式を付ける
Private Sub ApplySummaryNumberFormats(ByVal ws As Worksheet, ByVal startCol As Long, ByVal lastCol As Long)
    Dim colIndex As Long
    Dim cell As Range
    Dim formulaText As String

    For colIndex = startCol To lastCol
        Set cell = ws.Cells(1, colIndex)
        If Not cell.HasFormula Then GoTo ContinueLoop

        formulaText = UCase$(Replace(cell.Formula, "$", ""))
        If InStr(formulaText, "SUM(") > 0 Then
            cell.numberFormat = "[h]:mm:ss"
        ElseIf InStr(formulaText, "COUNT(") > 0 Or InStr(formulaText, "COUNTA(") > 0 Then
            cell.numberFormat = "0.00"
        End If
ContinueLoop:
    Next colIndex
End Sub

' 数値として右揃えする列か
Private Function IsNumericRightAlignedLabel(ByVal label As String) As Boolean
    Select Case label
        Case "番号", "開始", "終了", "時間", "連番"
            IsNumericRightAlignedLabel = True
        Case Else
            IsNumericRightAlignedLabel = False
    End Select
End Function

' フィルタ不要列か（番号・開始・終了・時間）
Private Function IsFilterExcludedLabel(ByVal label As String) As Boolean
    Select Case label
        Case "番号", "開始", "終了", "時間"
            IsFilterExcludedLabel = True
        Case Else
            IsFilterExcludedLabel = False
    End Select
End Function

Private Sub ApplyHeaderStyle(ByVal cell As Range)
    With cell
        .Font.Bold = True
        .HorizontalAlignment = xlCenter
        .Interior.Color = RGB(255, 255, 0)
        .Interior.Pattern = xlSolid
    End With
    Call ApplyThinBorders(cell)
End Sub

Private Sub ApplyThinBorders(ByVal target As Range)
    With target.Borders
        .LineStyle = xlContinuous
        .Weight = xlThin
        .ColorIndex = xlColorIndexAutomatic
    End With
End Sub

' フィルタ開始列（番号・開始・終了・時間の直後）
Private Function FindAutoFilterFirstColumn(ByVal ws As Worksheet, ByVal lastCol As Long) As Long
    Dim colIndex As Long
    Dim label As String
    Dim result As Long

    result = -1
    For colIndex = 1 To lastCol
        If ws.Cells(1, colIndex).HasFormula Then Exit For

        label = NormalizeHeaderLabel(CStr(ws.Cells(1, colIndex).Value))
        If IsFormulaLikeLabel(label) Then Exit For
        If label = "合計時間" Or label = "合計数" Then Exit For

        If Not IsFilterExcludedLabel(label) Then
            result = colIndex
            Exit For
        End If
    Next colIndex

    FindAutoFilterFirstColumn = result
End Function

' 合計系・数式ヘッダの手前までをフィルタ対象にする
Private Function FindAutoFilterLastColumn(ByVal ws As Worksheet, ByVal lastCol As Long) As Long
    Dim colIndex As Long
    Dim label As String
    Dim result As Long

    result = -1
    For colIndex = 1 To lastCol
        If ws.Cells(1, colIndex).HasFormula Then
            Exit For
        End If

        label = NormalizeHeaderLabel(CStr(ws.Cells(1, colIndex).Value))
        If IsFormulaLikeLabel(label) Then
            Exit For
        End If
        If label = "合計時間" Or label = "合計数" Or label = "プロジェクト" Then
            If label = "プロジェクト" Then
                result = colIndex
            End If
            Exit For
        End If

        If Not IsFilterExcludedLabel(label) Then
            result = colIndex
        End If
    Next colIndex

    FindAutoFilterLastColumn = result
End Function

Private Sub ApplyDataAutoFilter(ByVal ws As Worksheet, ByVal lastRow As Long, _
                                ByVal filterFirstCol As Long, ByVal filterLastCol As Long)
    If filterFirstCol < 1 Or filterLastCol < filterFirstCol Then Exit Sub
    If lastRow < 1 Then lastRow = 1

    If ws.AutoFilterMode Then
        ws.AutoFilterMode = False
    End If

    ' 番号?時間は除外し、チケット番号?チケット状態（またはプロジェクト）だけにフィルタ
    ws.Range(ws.Cells(1, filterFirstCol), ws.Cells(lastRow, filterLastCol)).AutoFilter
End Sub
