$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (!(Test-Path .env)) { throw "Create the private .env from .env.example first." }
./gradlew.bat -p microservices --include-build ../istad-common :order-service:order-service-main:bootJar :customer-service:customer-service-main:bootJar :business-service:bootJar :iam-service:bootJar --console=plain
if ($LASTEXITCODE -ne 0) { throw "Spring build failed" }
$java=Join-Path $env:JAVA_HOME 'bin/java.exe'
$apps=@{iam='iam-service';business='business-service';customer='customer-service/customer-service-main';order='order-service/order-service-main'}
New-Item -ItemType Directory -Path 'build/checkout' -Force | Out-Null
foreach ($name in $apps.Keys) {
  $jar=Get-ChildItem "microservices/$($apps[$name])/build/libs/*.jar" | Where-Object Name -notlike '*plain*' | Select-Object -First 1
  $argsList=@('-jar', $jar.FullName,'--spring.profiles.active=checkout','--spring.cloud.consul.enabled=false','--spring.cloud.consul.discovery.enabled=false','--spring.cloud.consul.config.enabled=false','--server.address=127.0.0.1')
  $job=Start-Process -FilePath $java -ArgumentList $argsList -WindowStyle Hidden -PassThru -WorkingDirectory (Get-Location).Path -RedirectStandardOutput "build/checkout/$name.log" -RedirectStandardError "build/checkout/$name.err"
  Set-Content -Path "build/checkout/$name.pid" -Value $job.Id
  "$name started $($job.Id)"
}