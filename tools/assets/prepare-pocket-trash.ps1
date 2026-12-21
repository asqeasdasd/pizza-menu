# Normalize the imagegen edit for the Minecraft atlas without adding resampling blur.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$taskRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$source = [Drawing.Bitmap]::FromFile((Join-Path $PSScriptRoot 'pocket-trash-generated.png'))
$sprite = New-Object Drawing.Bitmap(64, 64)
try {
    for ($y = 0; $y -lt 64; $y++) {
        for ($x = 0; $x -lt 64; $x++) {
            $sx = [int][Math]::Floor(($x + .5) * $source.Width / 64)
            $sy = [int][Math]::Floor(($y + .5) * $source.Height / 64)
            $color = $source.GetPixel($sx, $sy)
            if ($color.A -ge 128) {
                $sprite.SetPixel($x, $y, [Drawing.Color]::FromArgb(255, $color.R, $color.G, $color.B))
            }
        }
    }
    $sprite.Save((Join-Path $taskRoot 'src/main/resources/assets/pizzamenu/textures/items/pocket_trash.png'), [Drawing.Imaging.ImageFormat]::Png)
} finally {
    $source.Dispose()
    $sprite.Dispose()
}
