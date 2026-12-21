# Recreate the original 16x16 reference used for the styled imagegen item icon.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$taskRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$destination = Join-Path $PSScriptRoot 'pocket-trash-base.png'
$image = New-Object Drawing.Bitmap(16, 16)
$graphics = [Drawing.Graphics]::FromImage($image)
$graphics.Clear([Drawing.Color]::Transparent)
function PixelRect([int]$x, [int]$y, [int]$w, [int]$h, [string]$color) {
    $brush = New-Object Drawing.SolidBrush([Drawing.ColorTranslator]::FromHtml($color))
    try { $graphics.FillRectangle($brush, $x, $y, $w, $h) } finally { $brush.Dispose() }
}
try {
    PixelRect 5 0 6 4 '#17130e'
    PixelRect 6 1 4 2 '#d7b76d'
    PixelRect 2 3 12 3 '#17130e'
    PixelRect 3 6 10 8 '#17130e'
    PixelRect 4 14 8 2 '#17130e'
    PixelRect 3 4 10 1 '#f1dcaa'
    PixelRect 3 5 10 1 '#9a7437'
    PixelRect 4 6 8 8 '#9a7437'
    PixelRect 5 7 6 7 '#30271b'
    PixelRect 4 6 1 7 '#d7b76d'
    PixelRect 5 6 7 1 '#b4914c'
    PixelRect 6 8 1 5 '#b4914c'
    PixelRect 9 8 1 5 '#b4914c'
    PixelRect 11 7 1 7 '#624c29'
    PixelRect 5 14 6 1 '#624c29'
    PixelRect 4 4 2 1 '#fff0c8'
    $image.Save($destination, [Drawing.Imaging.ImageFormat]::Png)
} finally {
    $graphics.Dispose()
    $image.Dispose()
}
Write-Output $destination
