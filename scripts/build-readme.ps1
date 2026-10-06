# Builds readme.pdf from docs\readme-content.txt using Word.
#
# The content file is plain UTF-8 with a one-letter tag at the start of each line:
#   T = title, S = subtitle, H = heading, P = paragraph, B = bullet,
#   N = numbered step, L = link placeholder, F = formula
#
# Compact layout: target is two to three pages.

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$contentPath = Join-Path $project 'docs\readme-content.txt'
$pdfPath = Join-Path $project 'docs\readme.pdf'

$wdAlignRight = 2
$wdAlignCenter = 1
$wdAlignLeft = 0
$wdReadingOrderRtl = 0
$wdReadingOrderLtr = 1
$wdFormatPDF = 17
$wdStory = 6
$wdStatisticPages = 2
$wdStyleNormal = -1
$wdLineSpaceExactly = 4

Remove-Item $pdfPath -Force -ErrorAction SilentlyContinue

$lines = Get-Content -Path $contentPath -Encoding UTF8

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

try {
    $document = $word.Documents.Add()
    $document.PageSetup.TopMargin = 42
    $document.PageSetup.BottomMargin = 42
    $document.PageSetup.RightMargin = 50
    $document.PageSetup.LeftMargin = 50
    $selection = $word.Selection

    foreach ($line in $lines) {
        if ([string]::IsNullOrWhiteSpace($line)) { continue }

        $tag = $line.Substring(0, 1)
        $text = $line.Substring(2)

        $selection.Style = $wdStyleNormal
        $selection.Font.Bold = $false
        $selection.Font.Name = 'David'
        $selection.Font.Size = 11
        $selection.ParagraphFormat.SpaceBefore = 0
        $selection.ParagraphFormat.SpaceAfter = 4
        $selection.ParagraphFormat.LineSpacingRule = $wdLineSpaceExactly
        $selection.ParagraphFormat.LineSpacing = 14
        $selection.ParagraphFormat.Alignment = $wdAlignRight
        $readingOrder = $wdReadingOrderRtl

        switch ($tag) {
            'K' {
                $selection.InsertBreak(7)
                continue
            }
            'T' {
                $selection.Font.Size = 18
                $selection.Font.Bold = $true
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
                $selection.ParagraphFormat.SpaceAfter = 2
                $readingOrder = $wdReadingOrderLtr
            }
            'S' {
                $selection.Font.Size = 11
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
                $selection.ParagraphFormat.SpaceAfter = 8
            }
            'H' {
                $selection.Font.Size = 13
                $selection.Font.Bold = $true
                $selection.ParagraphFormat.SpaceBefore = 8
                $selection.ParagraphFormat.SpaceAfter = 3
            }
            'B' {
                $text = [char]0x2022 + '  ' + $text
            }
            'N' {
                $selection.ParagraphFormat.LeftIndent = 12
            }
            'L' {
                $selection.Font.Name = 'Consolas'
                $selection.Font.Size = 10
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
                $readingOrder = $wdReadingOrderLtr
            }
            'F' {
                $selection.ParagraphFormat.Alignment = $wdAlignCenter
                $selection.Font.Name = 'Consolas'
                $readingOrder = $wdReadingOrderLtr
            }
        }

        $selection.ParagraphFormat.ReadingOrder = $readingOrder
        $githubUrl = 'https://github.com/barisraelov/guess-market'
        if ($tag -eq 'L' -and $text -eq $githubUrl) {
            $missing = [Type]::Missing
            $link = $document.Hyperlinks.Add($selection.Range, $githubUrl, $missing, $missing, $githubUrl)
            $link.Range.Font.Name = 'Consolas'
            $link.Range.Font.Size = 10
            $link.Range.Font.Bold = $false
            $link.Range.Select()
            $selection.Collapse(0)
        } else {
            $selection.TypeText($text)
        }
        $selection.TypeParagraph()
        $selection.Font.Bold = $false
        $selection.Font.Name = 'David'
        $selection.Font.Size = 11
    }

    $selection.EndKey($wdStory) | Out-Null
    $selection.TypeBackspace()

    $pages = $document.ComputeStatistics($wdStatisticPages)
    $document.ExportAsFixedFormat([string]$pdfPath, $wdFormatPDF)
    $document.Close(0)

    Write-Output "readme.pdf  : $pdfPath"
    Write-Output "page count  : $pages"
    if ($pages -gt 3) {
        throw "readme.pdf is $pages pages; the course limit is 3."
    }
}
finally {
    $word.Quit()
    [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
}
