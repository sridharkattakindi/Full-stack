# Test bootRun
$projectPath = "C:\Users\sande\OneDrive\Documents\FSD Projects\book-producer-service"
Set-Location $projectPath

Write-Host "Starting bootRun with 40 second timeout..."
$startTime = Get-Date
$timeout = 40

# Start the process
$process = Start-Process -FilePath ".\gradlew.bat" -ArgumentList "bootRun" -NoNewWindow -PassThru -RedirectStandardOutput "boot_test.log" -RedirectStandardError "boot_test_error.log"

# Wait or timeout
while ($process -and -not $process.HasExited) {
    $elapsed = (Get-Date) - $startTime
    if ($elapsed.TotalSeconds -gt $timeout) {
        Write-Host "Timeout reached, terminating process..."
        Stop-Process -InputObject $process -Force -ErrorAction SilentlyContinue
        break
    }
    Start-Sleep -Seconds 2
}

Write-Host "Boot process completed. Checking logs..."
Write-Host ""
Write-Host "=== Last 50 lines of output ==="
Get-Content "boot_test.log" | Select-Object -Last 50
Write-Host ""
Write-Host "=== Errors (if any) ==="
Get-Content "boot_test_error.log" | Select-Object -Last 20

