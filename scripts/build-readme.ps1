# Builds readme.docx and readme.pdf from docs\readme-content.txt using Word.
#
# The content file is plain UTF-8 with a one-letter tag at the start of each line:
#   T = title, S = subtitle, H = heading, P = paragraph, B = bullet,
#   N = numbered step, L = link placeholder, F = formula
#
# Keeping the words in their own file means the Hebrew never has to survive a trip
# through a PowerShell string literal.

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$contentPath = Join-Path $project 'docs\readme-content.txt'
$pdfPath = Join-Path $project 'docs\readme.pdf'

$wdAlignRight = 2
$wdAlignCenter = 1
$wdReadingOrderRtl = 0
$wdFormatPDF = 17
$wdStory = 6

# Built-in styles are referred to by their numeric ids rather than by name, because the
# installed copy of Word may well be localised and would not recognise "Title".
$wdStyleNormal = -1
$wdStyleHeading1 = -2
$wdStyleTitle = -63
$wdStyleSubtitle = -75
$wdStyleListParagraph = -180
$wdStyleIntenseQuote = -182

Remove-Item $pdfPath -Force -ErrorAction SilentlyContinue

$lines = Get-Content -Path $contentPath -Encoding UTF8

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

try {
    $document = $word.Documents.Add()
    $selection = $word.Selection

    foreach ($line in $lines) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }

        $tag = $line.Substring(0, 1)
        $text = $line.Substring(2)

        switch ($tag) {
            'T' {
                $selection.Style = $wdStyleTitle
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
            }
            'S' {
                $selection.Style = $wdStyleSubtitle
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
            }
            'H' {
                $selection.Style = $wdStyleHeading1
                $selection.ParagraphFormat.Alignment = $wdAlignRight
            }
            'B' {
                $selection.Style = $wdStyleListParagraph
                $selection.ParagraphFormat.Alignment = $wdAlignRight
                $text = [char]0x2022 + '  ' + $text
            }
            'N' {
                $selection.Style = $wdStyleListParagraph
                $selection.ParagraphFormat.Alignment = $wdAlignRight
            }
            'L' {
                $selection.Style = $wdStyleIntenseQuote
                $selection.ParagraphFormat.Alignment = $wdAlignRight
            }
            'F' {
                $selection.Style = $wdStyleNormal
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
                $selection.Font.Name = 'Consolas'
            }
            default {
                $selection.Style = $wdStyleNormal
                $selection.ParagraphFormat.Alignment = $wdAlignRight
            }
        }

        $selection.ParagraphFormat.ReadingOrder = $wdReadingOrderRtl
        $selection.TypeText($text)
        $selection.TypeParagraph()
        $selection.Font.Name = ''
    }

    # Word leaves one empty paragraph behind at the very end.
    $selection.EndKey($wdStory) | Out-Null
    $selection.TypeBackspace()

    $document.ExportAsFixedFormat([string]$pdfPath, $wdFormatPDF)
    $document.Close(0)

    Write-Output "readme.pdf  : $pdfPath"
}
finally {
    $word.Quit()
    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
}
