@echo off
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=adb"
for /f "skip=1 tokens=1,2" %%d in ('call "%ADB%" devices') do if "%%e"=="device" (
  for %%p in (3000 3001 3002) do "%ADB%" -s %%d reverse tcp:%%p tcp:%%p
  echo Connected: %%d
)
"%ADB%" devices
pause
