Add-Type -AssemblyName System.Drawing

$workspace = "C:\Users\rafae\Downloads\wildlegacy-template-26.4.1"
$patternPath = "C:\Users\rafae\.codex\generated_images\01a29089-46cf-72a1-b7f0-078d13049ec3\exec-8494370f-e728-4ecb-9097-89cb89db5687.png"
$iconPath = "C:\Users\rafae\.codex\generated_images\01a29089-46cf-72a1-b7f0-078d13049ec3\exec-c75be09d-b58f-412a-ac2c-8f5f34d0e595.png"
$baseTexturePath = Join-Path $workspace "src\main\resources\assets\wildlegacy\textures\entity\elephant.png"
$blanketTexturePath = Join-Path $workspace "src\main\resources\assets\wildlegacy\textures\entity\elephant_blanket.png"
$itemTexturePath = Join-Path $workspace "src\main\resources\assets\wildlegacy\textures\item\elephant_blanket.png"

$iconSource = [System.Drawing.Bitmap]::FromFile($iconPath)
$icon = New-Object System.Drawing.Bitmap 16, 16, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$iconGraphics = [System.Drawing.Graphics]::FromImage($icon)
$iconGraphics.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
$iconGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$iconGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$iconGraphics.DrawImage($iconSource, 0, 0, 16, 16)
$icon.Save($itemTexturePath, [System.Drawing.Imaging.ImageFormat]::Png)
$iconGraphics.Dispose()
$icon.Dispose()
$iconSource.Dispose()

$baseTexture = [System.Drawing.Bitmap]::FromFile($baseTexturePath)
$blanketTexture = New-Object System.Drawing.Bitmap $baseTexture
$pattern = [System.Drawing.Bitmap]::FromFile($patternPath)
$textureGraphics = [System.Drawing.Graphics]::FromImage($blanketTexture)
$textureGraphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$textureGraphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$textureGraphics.DrawImage($pattern, 0, 128, 128, 128)
$textureGraphics.DrawImage($pattern, 128, 128, 128, 128)
$blanketTexture.Save($blanketTexturePath, [System.Drawing.Imaging.ImageFormat]::Png)
$textureGraphics.Dispose()
$pattern.Dispose()
$blanketTexture.Dispose()
$baseTexture.Dispose()
