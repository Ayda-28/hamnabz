# Run from the project root while the app and MySQL are running:
#   powershell -ExecutionPolicy Bypass -File .\run_load_tests.ps1
# Disk space figures for section 10-6:
#   jar : .\mvnw.cmd -DskipTests package ; Get-Item target\*.jar
#   db  : SELECT ROUND(SUM(data_length+index_length)/1024/1024,2) AS MB
#         FROM information_schema.tables WHERE table_schema='hamnabz';
$base = "http://localhost:8080"
foreach ($u in 1,5,20) {
    py tests/load/seed_slots.py --base-url $base --users 20 --days 5
    if ($LASTEXITCODE -ne 0) { Write-Host "Seeding failed"; exit 1 }
    if ($u -eq 20) { Read-Host "Screenshot Task Manager (IDLE), then press Enter; take the LOAD one after about 1 minute" }
    else { Read-Host "Press Enter to start the run with $u user(s)" }
    locust -f tests/load/locustfile.py --headless -u $u -r 5 -t 2m --host $base --csv=docs/performance/u$u
}
Read-Host "Wait 1 minute, take the AFTER-LOAD Task Manager screenshot, then press Enter"
