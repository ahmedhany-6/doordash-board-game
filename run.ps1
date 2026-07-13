$jdk = "C:\Program Files\BellSoft\LibericaJDK-8-Full"
$jfx = "$jdk\jre\lib\ext\jfxrt.jar"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path

Set-Location $here

if (-not (Test-Path "$here\bin\game\gui\GameApp.class")) {
    $sources = Get-ChildItem "$here\src\game" -Recurse -Filter "*.java" |
        Where-Object { $_.FullName -notmatch "\\tests\\" } |
        ForEach-Object { $_.FullName }
    & "$jdk\bin\javac.exe" -encoding UTF-8 -cp $jfx -d "$here\bin" $sources
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

& "$jdk\bin\java.exe" -cp "bin;$jfx" game.gui.GameApp
